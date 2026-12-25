package com.example.ArticalManagementSystem.controllers;

import com.example.ArticalManagementSystem.Services.JwtService;
import com.example.ArticalManagementSystem.Services.UserService;
import com.example.ArticalManagementSystem.config.SecurityConfig;
import com.example.ArticalManagementSystem.dtos.request.AuthRequest;
import com.example.ArticalManagementSystem.dtos.request.UserDto;

import com.example.ArticalManagementSystem.entities.Roles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtService  jwtService;
    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/add")
    public Boolean addUser(@RequestBody UserDto userDto) {
        return userService.addUser(userDto);
    }


    @PostMapping("/auth")
    public String auth(@RequestBody AuthRequest authRequest) {
         Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                 authRequest.username(), authRequest.password()
         ));

         if(authentication.isAuthenticated()) {
             String role = authentication.getAuthorities()
                     .iterator()
                     .next()
                     .getAuthority()
                     .replaceFirst("^ROLE_", "");

             return jwtService.generateToken(
                     authRequest.username(),
                     role
             );
         }
         return null;
    }

}
