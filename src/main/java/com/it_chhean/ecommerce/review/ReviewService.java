package com.it_chhean.ecommerce.review;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.it_chhean.ecommerce.common.exception.ConflictException;
import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import com.it_chhean.ecommerce.constants.OrderStatus;
import com.it_chhean.ecommerce.identity.infrastructure.persistence.SpringDataUserRepository;
import com.it_chhean.ecommerce.order.OrderItem;
import com.it_chhean.ecommerce.order.OrderItemRepository;
import com.it_chhean.ecommerce.product.Product;
import com.it_chhean.ecommerce.product.ProductRepository;
import com.it_chhean.ecommerce.review.dto.request.ReviewRequest;
import com.it_chhean.ecommerce.review.dto.request.ReviewUpdateRequest;
import com.it_chhean.ecommerce.review.dto.response.ReviewResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final SpringDataUserRepository userRepository;
    private final ReviewMapper reviewMapper;

    @Transactional(readOnly = true)
    public List<ReviewResponse> getProductReviews(Long productId) {
        return reviewRepository.findAllByProduct_IdOrderByCreatedAtDesc(productId).stream()
                .map(reviewMapper::toResponse)
                .toList();
    }

    @Transactional
    public ReviewResponse createReview(Long userId, ReviewRequest request) {
        OrderItem orderItem = findReviewableOrderItem(userId, request.orderItemId());
        if (reviewRepository.existsByOrderItem_Id(orderItem.getId())) {
            throw new ConflictException("This order item has already been reviewed");
        }

        Review review = new Review();
        review.setUser(userRepository.getReferenceById(userId));
        review.setOrderItem(orderItem);
        review.setProduct(orderItem.getVariant().getProduct());
        review.setRating(request.rating());
        review.setComment(normalizeComment(request.comment()));

        Review saved = reviewRepository.save(review);
        refreshProductRating(saved.getProduct());
        return reviewMapper.toResponse(saved);
    }

    @Transactional
    public ReviewResponse updateReview(Long userId, Long reviewId, ReviewUpdateRequest request) {
        Review review = findOwnedReview(userId, reviewId);
        review.setRating(request.rating());
        review.setComment(normalizeComment(request.comment()));
        refreshProductRating(review.getProduct());
        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(Long userId, Long reviewId) {
        Review review = findOwnedReview(userId, reviewId);
        Product product = review.getProduct();
        reviewRepository.delete(review);
        reviewRepository.flush();
        refreshProductRating(product);
    }

    private OrderItem findReviewableOrderItem(Long userId, Long orderItemId) {
        OrderItem orderItem = orderItemRepository.findByIdAndOrder_User_Id(orderItemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found"));
        if (orderItem.getOrder().getStatus() != OrderStatus.DELIVERED) {
            throw new ConflictException("You can review an item after its order is delivered");
        }
        return orderItem;
    }

    private Review findOwnedReview(Long userId, Long reviewId) {
        return reviewRepository.findByIdAndUser_Id(reviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
    }

    private void refreshProductRating(Product product) {
        long count = reviewRepository.countByProduct_Id(product.getId());
        Double average = reviewRepository.findAverageRatingByProductId(product.getId());
        product.setReviewCount(Math.toIntExact(count));
        product.setRating(average == null ? BigDecimal.ZERO
                : BigDecimal.valueOf(average).setScale(1, RoundingMode.HALF_UP));
        productRepository.save(product);
    }

    private String normalizeComment(String comment) {
        if (comment == null || comment.isBlank()) {
            return null;
        }
        return comment.trim();
    }
}
