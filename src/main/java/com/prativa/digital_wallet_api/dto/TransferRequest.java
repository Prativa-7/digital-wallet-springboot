package com.prativa.digital_wallet_api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record TransferRequest(@NotBlank @Email String receiverEmail,
                              @NotNull @DecimalMin("1.00") @Digits(integer = 10, fraction = 2) BigDecimal amount,
                              @Size(max = 255) String remarks) {}