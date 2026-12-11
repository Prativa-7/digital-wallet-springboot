package com.prativa.digital_wallet_api.dto;

import com.prativa.digital_wallet_api.entity.WalletStatus;
import jakarta.validation.constraints.NotNull;
public record WalletStatusRequest(@NotNull WalletStatus status) {}