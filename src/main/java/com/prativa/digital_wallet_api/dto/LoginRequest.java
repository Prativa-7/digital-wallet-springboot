package com.prativa.digital_wallet_api.dto;

import jakarta.validation.constraints.*;
public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}