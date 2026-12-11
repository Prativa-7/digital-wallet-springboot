package com.prativa.digital_wallet_api.controller;

import com.prativa.digital_wallet_api.dto.*;
import com.prativa.digital_wallet_api.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {
    private final WalletService service;
    public WalletController(WalletService service) { this.service = service; }

    @GetMapping("/me")
    public WalletResponse me(Authentication auth) {
        return service.me(auth.getName());
    }

    @PostMapping("/top-up")
    public TransactionResponse topUp(Authentication auth,
                                     @Valid @RequestBody TopUpRequest req,
                                     @RequestHeader(value = "Idempotency-Key", required = false) String key) {
        return service.topUp(auth.getName(), req, key);
    }

    @PostMapping("/transfer")
    public TransactionResponse transfer(Authentication auth,
                                        @Valid @RequestBody TransferRequest req,
                                        @RequestHeader("Idempotency-Key") String key) {
        return service.transfer(auth.getName(), req, key);
    }
}