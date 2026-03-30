package com.Scalable.E_Commerce.Platform.Product.Catalog.Service.controller;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/product")
@RefreshScope
public class MessageConroller {

    @Value("${spring.boot.message}")
    private String message ;

    @GetMapping("/message")
    public String getMessage() {
        System.out.println("API CALllllllllllllllll");
    return message;
}
}
