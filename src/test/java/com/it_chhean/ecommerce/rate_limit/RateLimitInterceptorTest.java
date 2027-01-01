package com.it_chhean.ecommerce.rate_limit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitInterceptorTest {

    @Test
    void rejectsRequestsAfterClientBucketIsEmptyWithRetryHeadersAndJson() throws Exception {
        RateLimitService service = new RateLimitService(1, Duration.ofMinutes(1));
        RateLimitInterceptor interceptor = new RateLimitInterceptor(service);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/products");
        request.setRemoteAddr("192.0.2.10");
        request.addHeader("X-API-KEY", "caller-controlled-value");
        MockHttpServletResponse allowedResponse = new MockHttpServletResponse();
        MockHttpServletResponse rejectedResponse = new MockHttpServletResponse();

        assertTrue(interceptor.preHandle(request, allowedResponse, new Object()));
        assertFalse(interceptor.preHandle(request, rejectedResponse, new Object()));

        org.junit.jupiter.api.Assertions.assertEquals(200, allowedResponse.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals("1", allowedResponse.getHeader("X-RateLimit-Limit"));
        org.junit.jupiter.api.Assertions.assertEquals("0", allowedResponse.getHeader("X-RateLimit-Remaining"));
        org.junit.jupiter.api.Assertions.assertEquals(429, rejectedResponse.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals("60", rejectedResponse.getHeader("Retry-After"));
        org.junit.jupiter.api.Assertions.assertTrue(rejectedResponse.getContentType().startsWith("application/json"));
        org.junit.jupiter.api.Assertions.assertEquals("{\"error\":\"Too many requests\"}",
                rejectedResponse.getContentAsString());

    }
}