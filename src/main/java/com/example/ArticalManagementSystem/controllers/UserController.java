package com.example.ArticalManagementSystem.controllers;

import com.example.ArticalManagementSystem.Services.UserService;
import com.example.ArticalManagementSystem.dtos.request.UserDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/add")
    public Boolean addUser(@RequestBody UserDto userDto) {
        return userService.addUser(userDto);
    }
}
