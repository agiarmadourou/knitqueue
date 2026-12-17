package com.knitqueue.dto;

public record UserResponse(
        int userId,
        String email,
        String firstName
) {}
