package com.prativa.digital_wallet_api.service;

import com.prativa.digital_wallet_api.dto.*;
import com.prativa.digital_wallet_api.entity.*;
import com.prativa.digital_wallet_api.exception.*;
import com.prativa.digital_wallet_api.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WalletService {
    private final WalletRepository wallets;
    private final TransactionRepository transactions;
    public WalletService(WalletRepository wallets, TransactionRepository transactions) {
        this.wallets = wallets; this.transactions = transactions;
    }

    @Transactional(readOnly = true)
    public WalletResponse me(String email) {
        return WalletResponse.from(wallets.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found")));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TransactionResponse topUp(String email, TopUpRequest req, String key) {
        var wallet = lock(idOf(email));
        var scopedKey = scope(wallet, key == null ? UUID.randomUUID().toString() : key);
        var previous = transactions.findByIdempotencyKey(scopedKey);
        if (previous.isPresent()) return replay(previous.get(), wallet, req.amount(), TransactionType.TOP_UP);
        requireActive(wallet);
        wallet.setBalance(wallet.getBalance().add(req.amount()));
        return record(null, wallet, req.amount(), TransactionType.TOP_UP, req.remarks(), scopedKey);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TransactionResponse transfer(String email, TransferRequest req, String key) {
        Long senderId = idOf(email), receiverId = idOf(req.receiverEmail().toLowerCase());
        if (senderId.equals(receiverId)) throw new IllegalArgumentException("Cannot transfer to yourself");
        // Lock in ID order so two opposite transfers cannot deadlock
        var first = lock(Math.min(senderId, receiverId));
        var second = lock(Math.max(senderId, receiverId));
        var sender = first.getId().equals(senderId) ? first : second;
        var receiver = sender == first ? second : first;
        var type = receiver.getUser().getRole() == Role.ROLE_MERCHANT
                ? TransactionType.MERCHANT_PAYMENT : TransactionType.TRANSFER;
        var scopedKey = scope(sender, key);
        var previous = transactions.findByIdempotencyKey(scopedKey);
        if (previous.isPresent()) return replay(previous.get(), receiver, req.amount(), type);
        requireActive(sender);
        requireActive(receiver);
        if (sender.getBalance().compareTo(req.amount()) < 0)
            throw new InsufficientBalanceException("Insufficient balance");
        sender.setBalance(sender.getBalance().subtract(req.amount()));
        receiver.setBalance(receiver.getBalance().add(req.amount()));
        return record(sender, receiver, req.amount(), type, req.remarks(), scopedKey);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> history(String email, TransactionType type, TransactionStatus status,
                                             int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return transactions.search(idOf(email), type, status, pageable).map(TransactionResponse::from);
    }

    private Long idOf(String email) {
        return wallets.findIdByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
    }
    private Wallet lock(Long id) {
        return wallets.lockById(id).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
    }
    private String scope(Wallet wallet, String key) {
        if (key.isBlank() || key.length() > 64) throw new IllegalArgumentException("Invalid Idempotency-Key");
        return wallet.getId() + ":" + key;
    }
    private void requireActive(Wallet wallet) {
        if (wallet.getStatus() != WalletStatus.ACTIVE) throw new WalletFrozenException("Wallet is frozen");
    }
    private TransactionResponse replay(Transaction t, Wallet receiver, BigDecimal amount, TransactionType type) {
        if (t.getType() != type || t.getAmount().compareTo(amount) != 0
                || !t.getReceiverWallet().getId().equals(receiver.getId()))
            throw new DuplicateTransactionException("Idempotency-Key already used for a different request");
        return TransactionResponse.from(t);
    }
    private TransactionResponse record(Wallet sender, Wallet receiver, BigDecimal amount,
                                       TransactionType type, String remarks, String key) {
        var t = new Transaction();
        t.setReferenceCode("TXN-" + UUID.randomUUID().toString().replace("-", "").toUpperCase());
        t.setIdempotencyKey(key);
        t.setSenderWallet(sender);
        t.setReceiverWallet(receiver);
        t.setAmount(amount);
        t.setType(type);
        t.setStatus(TransactionStatus.COMPLETED);
        t.setRemarks(remarks);
        return TransactionResponse.from(transactions.save(t));
    }
}