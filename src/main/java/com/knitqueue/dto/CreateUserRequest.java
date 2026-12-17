package com.knitqueue.dto;

public record CreateUserRequest(
        String email,
        String password,
        String firstName
) {}
