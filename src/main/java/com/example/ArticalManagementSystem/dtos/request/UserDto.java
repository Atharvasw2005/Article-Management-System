package com.example.ArticalManagementSystem.dtos.request;

import com.example.ArticalManagementSystem.entities.Roles;
import lombok.Builder;

public record UserDto(String username, String password,String email, Boolean enable, Roles roles) {
}
