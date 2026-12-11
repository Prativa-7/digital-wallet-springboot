package com.prativa.digital_wallet_api.dto;

import com.prativa.digital_wallet_api.entity.*;
import java.math.BigDecimal;
public record WalletResponse(Long id, String ownerName, String email, Role role,
                             BigDecimal balance, String currency, WalletStatus status) {
    public static WalletResponse from(Wallet w) {
        var u = w.getUser();
        return new WalletResponse(w.getId(), u.getFullName(), u.getEmail(), u.getRole(),
                w.getBalance(), w.getCurrency(), w.getStatus());
    }
}