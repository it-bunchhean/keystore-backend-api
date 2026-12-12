package com.it_chhean.ecommerce.identity.infrastructure.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "OK\n";
    }

    @GetMapping
    public String getMessage() {
        return "Application is running on port:8080";
    }

}
