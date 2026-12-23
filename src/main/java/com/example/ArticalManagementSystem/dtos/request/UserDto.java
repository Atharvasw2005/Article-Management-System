package com.example.ArticalManagementSystem.dtos.request;

import lombok.Builder;

public record UserDto(String username, String password, Boolean enable) {
}
