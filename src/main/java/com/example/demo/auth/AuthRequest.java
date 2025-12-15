package com.example.demo.auth;

public record AuthRequest(
        String username,
        String password
) {}
