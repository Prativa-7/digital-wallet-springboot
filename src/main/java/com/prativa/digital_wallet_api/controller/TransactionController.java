package com.prativa.digital_wallet_api.controller;

import com.prativa.digital_wallet_api.dto.TransactionResponse;
import com.prativa.digital_wallet_api.entity.*;
import com.prativa.digital_wallet_api.service.WalletService;
import org.springframework.data.web.PagedModel;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
public class TransactionController {
    private final WalletService service;
    public TransactionController(WalletService service) { this.service = service; }

    @GetMapping("/api/transactions")
    public PagedModel<TransactionResponse> list(Authentication auth,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestParam(required = false) TransactionType type,
                                                @RequestParam(required = false) TransactionStatus status) {
        return new PagedModel<>(service.history(auth.getName(), type, status, page, size));
    }
}