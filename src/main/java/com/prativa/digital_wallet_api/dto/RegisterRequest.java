package com.prativa.digital_wallet_api.dto;

import com.prativa.digital_wallet_api.entity.Role;
import jakarta.validation.constraints.*;
public record RegisterRequest(@NotBlank @Size(max = 100) String fullName, @NotBlank @Email String email,
                              @NotBlank @Size(min = 8, max = 72) String password, Role role) {}