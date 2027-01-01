package com.it_chhean.ecommerce.product;

import java.util.List;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

import com.it_chhean.ecommerce.common.PageResponse;
import com.it_chhean.ecommerce.product.dto.ProductFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.it_chhean.ecommerce.category.Category;
import com.it_chhean.ecommerce.category.CategoryRepository;
import com.it_chhean.ecommerce.common.exception.ConflictException;
import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import com.it_chhean.ecommerce.common.exception.InvalidSortException;
import com.it_chhean.ecommerce.common.exception.VariantNotFoundException;
import com.it_chhean.ecommerce.constants.ProductStatus;
import com.it_chhean.ecommerce.product.dto.request.CreateProductRequest;
import com.it_chhean.ecommerce.product.dto.request.UpdateProductRequest;
import com.it_chhean.ecommerce.product.dto.request.VariantRequest;
import com.it_chhean.ecommerce.product.dto.response.ProductResponse;
import com.it_chhean.ecommerce.product.dto.response.VariantResponse;
import com.it_chhean.ecommerce.product.mapper.ProductMapper;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
public class ProductService {


    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    private static final Set<String> SORTABLE = Set.of("id", "name", "price", "createdAt");

    public ProductService(
            ProductRepository productRepository,
            ProductVariantRepository productVariantRepository,
            CategoryRepository categoryRepository,
            ProductMapper productMapper
    ) {
        this.productVariantRepository = productVariantRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(
            CreateProductRequest request
    ) {
        String slug = request.slug().trim();
        if (productRepository.existsBySlug(slug)) {
            throw new ConflictException("Product slug already exists");
        }

        Category category = categoryRepository
                .findByIdAndActiveTrue(request.categoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found")
                );

        if (request.variants() != null) {
            Set<String> skus = new HashSet<>();
            for (var variant : request.variants()) {
                String sku = variant.sku().trim();
                if (!skus.add(sku) || productRepository.existsByVariantsSku(sku)) {
                    throw new ConflictException("Variant SKU already exists: " + sku);
                }
            }
        }

        Product product = new Product();

        product.setName(request.name().trim());
        product.setBrand(request.brand() == null ? null : request.brand().trim());
        product.setSlug(slug);
        product.setTagline(request.tagline());
        product.setDescription(request.description());
        product.setPrice(request.price());

        product.setCurrency(request.currency() == null
                ? "USD"
                : request.currency().toUpperCase(Locale.ROOT));

        product.setLayout(request.layout());
        product.setSwitchType(request.switchType());
        product.setCategory(category);
        product.setFeatured(request.featured());
        product.setBadge(request.badge());
        product.setStatus(request.status() == null
                ? ProductStatus.DRAFT
                : request.status());

        if (request.highlights() != null) {
            product.setHighlights(request.highlights().stream()
                    .map(String::trim)
                    .filter(highlight -> !highlight.isEmpty())
                    .toList());
        }

        if (request.specs() != null) {
            List<ProductSpec> specs = request.specs()
                    .stream()
                    .map(item -> {
                        ProductSpec spec = new ProductSpec();
                        spec.setLabel(item.label().trim());
                        spec.setValue(item.value());
                        return spec;
                    })
                    .toList();

            product.setSpecs(specs);
        }

        if (request.variants() != null) {
            List<ProductVariant> variants = request.variants()
                    .stream()
                    .map(item -> {
                        ProductVariant variant = new ProductVariant();

                        variant.setName(item.name().trim());
                        variant.setColor(item.color());
                        variant.setImageUrl(item.imageUrl());
                        variant.setSku(item.sku().trim());
                        variant.setStockQuantity(
                                item.stockQuantity()
                        );
                        variant.setPrice(product.getPrice());
                        variant.setCurrency(product.getCurrency());
                        variant.setLayout(product.getLayout());
                        variant.setSwitchType(product.getSwitchType());
                        variant.setProduct(product);

                        return variant;
                    })
                    .toList();

            product.setVariants(variants);
        }

        if (request.images() != null) {
            List<ProductImage> images = request.images().stream()
                    .map(String::trim)
                    .filter(imageUrl -> !imageUrl.isEmpty())
                    .map(imageUrl -> {
                        ProductImage image = new ProductImage();
                        image.setImageUrl(imageUrl);
                        image.setProduct(product);
                        return image;
                    })
                    .toList();
            for (int i = 0; i < images.size(); i++) {
                images.get(i).setDisplayOrder(i);
            }
            product.setImages(images);
        }

        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }

    public Page<ProductResponse> getProducts(Pageable pageable) {
        return productRepository.findByStatus(ProductStatus.ACTIVE, pageable)
                .map(productMapper::toResponse);
    }

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(productMapper::toResponse);
    }

    public ProductResponse getProduct(String slug) {
        Product product = productRepository.findBySlugAndStatus(slug, ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return productMapper.toResponse(product);
    }

    public ProductResponse getProductById(Long productId) {
        return productMapper.toResponse(findProductById(productId));
    }

    public Page<VariantResponse> getProductVariants(Long productId, Pageable pageable) {
        findProductById(productId);
        return productVariantRepository.findAllByProduct_Id(productId, pageable)
                .map(productMapper::toVariantResponse);
    }

    public VariantResponse getProductVariant(Long productId, Long variantId) {
        return productMapper.toVariantResponse(productVariantRepository
                .findByIdAndProduct_Id(variantId, productId)
                .orElseThrow(() -> new VariantNotFoundException(variantId)));
    }

    @Transactional
    public ProductResponse updateProduct(Long productId, UpdateProductRequest request) {
        Product product = findProductById(productId);
        String slug = request.slug().trim();
        if (!product.getSlug().equals(slug) && productRepository.existsBySlugAndIdNot(slug, productId)) {
            throw new ConflictException("Product slug already exists");
        }

        Category category = categoryRepository.findByIdAndActiveTrue(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        product.setName(request.name().trim());
        product.setBrand(request.brand() == null ? null : request.brand().trim());
        product.setSlug(slug);
        product.setTagline(request.tagline());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCurrency(request.currency() == null
                ? "USD" : request.currency().trim().toUpperCase(Locale.ROOT));
        product.setLayout(request.layout());
        product.setSwitchType(request.switchType());
        product.setCategory(category);
        product.setFeatured(request.featured());
        product.setBadge(request.badge());
        product.setStatus(request.status());
        product.setHighlights(request.highlights() == null ? List.of() : request.highlights().stream()
                .map(String::trim).filter(value -> !value.isEmpty()).toList());

        List<ProductSpec> specs = request.specs() == null ? List.of() : request.specs().stream()
                .map(item -> {
                    ProductSpec spec = new ProductSpec();
                    spec.setLabel(item.label().trim());
                    spec.setValue(item.value().trim());
                    return spec;
                }).toList();
        product.setSpecs(specs);

        List<ProductImage> images = request.images() == null ? List.of() : request.images().stream()
                .map(String::trim).filter(value -> !value.isEmpty())
                .map(imageUrl -> {
                    ProductImage image = new ProductImage();
                    image.setImageUrl(imageUrl);
                    image.setProduct(product);
                    return image;
                }).toList();
        for (int i = 0; i < images.size(); i++) {
            images.get(i).setDisplayOrder(i);
        }
        product.setImages(images);

        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Cannot delete. Product not found with ID: " + productId);
        }
        productRepository.deleteById(productId);
    }

    @Transactional
    public VariantResponse addVariant(Long productId, VariantRequest request) {
        Product product = this.findProductById(productId);
        String sku = request.sku().trim();

        if (productRepository.existsByVariantsSku(sku)) {
            throw new ConflictException("Variant SKU already exists");
        }

        ProductVariant variant = productMapper.toVariant(request);
        variant.setSku(sku);
        variant.setName(request.name() != null && !request.name().isBlank()
                ? request.name().trim()
                : request.color() == null || request.color().isBlank() ? sku : request.color().trim());
        variant.setCurrency(request.currency() == null
                ? "USD" : request.currency().trim().toUpperCase(Locale.ROOT));

        variant.setProduct(product);
        variant.setActive(true);
        variant.setReserved(0);

        product.getVariants().add(variant);

        productRepository.save(product);
        return productMapper.toVariantResponse(variant);
    }

    @Transactional
    public VariantResponse updateVariant(Long productId, Long variantId, VariantRequest request) {

        Product product = this.findProductById(productId);

        ProductVariant variant = product.getVariants().stream()
            .filter(v -> v.getId().equals(variantId))
            .findFirst()
            .orElseThrow(() -> new VariantNotFoundException(variantId));

        String sku = request.sku().trim();
        if (!variant.getSku().equals(sku)
               && productRepository.existsByVariantsSku(sku)) {
            throw new ConflictException("Variant SKU already exists");
        }
        if (request.stock() < variant.getReserved()) {
            throw new ConflictException("Stock quantity cannot be lower than reserved quantity");
        }

        variant.setSku(sku);
        if (request.name() != null && !request.name().isBlank()) {
            variant.setName(request.name().trim());
        }
        variant.setColor(request.color());
        variant.setImageUrl(request.imageUrl());
        variant.setLayout(request.keyboardLayout());
        variant.setSwitchType(request.switchType());
        variant.setPrice(request.price());
        variant.setCurrency(request.currency() == null
                ? "USD" : request.currency().trim().toUpperCase(Locale.ROOT));
        variant.setStockQuantity(request.stock());

        Product savedProduct = productRepository.save(product);

        return productMapper.toVariantResponse(
                savedProduct.getVariants().stream()
                .filter(v -> v.getId().equals(variantId))
                .findFirst()
                .orElseThrow()
        );
    }

    @Transactional
    public void deactivateVariant(Long productId, Long variantId) {

        Product product = this.findProductById(productId);

        ProductVariant variant = product.getVariants().stream()
            .filter(v -> v.getId().equals(variantId))
            .findFirst()
            .orElseThrow(() -> new VariantNotFoundException(variantId));

        variant.setActive(false);
        productRepository.save(product);
    }

    public PageResponse<ProductResponse> search(ProductFilter filter, Pageable pageable) {
        Page<ProductResponse> page = productRepository
                .findAll(ProductSpecifications.matching(filter), sanitize(pageable))
                .map(ProductResponse::from);
        return PageResponse.from(page);
    }

    private Pageable sanitize(Pageable pageable) {
        Sort sort = pageable.getSort();
        for (Sort.Order order : sort) {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new InvalidSortException(order.getProperty());
            }
        }

        if (sort.getOrderFor("id") == null) {
            sort = sort.and(Sort.by("id"));
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }

    private Product findProductById(Long productId) {
        return productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }



}
