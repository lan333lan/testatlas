package com.testatlas.auth.dto;

public record LoginResponse(String token, UserView user) {
}
