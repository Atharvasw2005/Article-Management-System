package com.example.ArticalManagementSystem.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2")
public class DemoController {

    @GetMapping("/hello")
    public String index() {
        return "Hello World";
    }

    @GetMapping("/hi")
    public String hi() {
        return "Hi World";
    }

    @GetMapping("/no")
    public String no() {
        return "No World";
    }


}
