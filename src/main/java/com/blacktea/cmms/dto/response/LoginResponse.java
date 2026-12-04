package com.blacktea.cmms.dto.response;

public record LoginResponse(String token, Integer userId, String name, String userName, String role, String phone) {
}
