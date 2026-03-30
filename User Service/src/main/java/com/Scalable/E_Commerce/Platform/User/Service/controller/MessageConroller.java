package com.Scalable.E_Commerce.Platform.User.Service.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/users")
@RefreshScope
public class MessageConroller {

    @Value("${spring.boot.message}")
    private String message ;

    @GetMapping("message")
    public String getMessage() {
    return "Message from Spring Boot " + message;
}
}
