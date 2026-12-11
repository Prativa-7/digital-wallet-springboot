package com.prativa.digital_wallet_api.dto;

import com.prativa.digital_wallet_api.entity.Role;
public record AuthResponse(String token, Long userId, String fullName, String email, Role role) {}
