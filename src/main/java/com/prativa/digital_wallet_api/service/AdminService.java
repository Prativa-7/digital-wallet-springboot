package com.prativa.digital_wallet_api.service;

import com.prativa.digital_wallet_api.dto.WalletResponse;
import com.prativa.digital_wallet_api.entity.WalletStatus;
import com.prativa.digital_wallet_api.exception.ResourceNotFoundException;
import com.prativa.digital_wallet_api.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AdminService {
    private final WalletRepository wallets;
    public AdminService(WalletRepository wallets) { this.wallets = wallets; }

    @Transactional(readOnly = true)
    public List<WalletResponse> wallets() {
        return wallets.findAll().stream().map(WalletResponse::from).toList();
    }
    @Transactional
    public WalletResponse setStatus(Long id, WalletStatus status) {
        var wallet = wallets.lockById(id).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        wallet.setStatus(status);
        return WalletResponse.from(wallet);
    }
}