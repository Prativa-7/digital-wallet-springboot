package com.prativa.digital_wallet_api.controller;

import com.prativa.digital_wallet_api.dto.*;
import com.prativa.digital_wallet_api.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/wallets")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {
    private final AdminService service;
    public AdminController(AdminService service) { this.service = service; }

    @GetMapping
    public List<WalletResponse> wallets() { return service.wallets(); }

    @PatchMapping("/{walletId}/status")
    public WalletResponse status(@PathVariable Long walletId, @Valid @RequestBody WalletStatusRequest req) {
        return service.setStatus(walletId, req.status());
    }
}
