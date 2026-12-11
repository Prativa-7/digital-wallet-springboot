package com.prativa.digital_wallet_api.dto;

import com.prativa.digital_wallet_api.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
public record TransactionResponse(String referenceCode, Long senderWalletId, String senderName,
                                  Long receiverWalletId, String receiverName, BigDecimal amount, TransactionType type,
                                  TransactionStatus status, String remarks, Instant createdAt) {
    public static TransactionResponse from(Transaction t) {
        Wallet s = t.getSenderWallet(), r = t.getReceiverWallet();
        return new TransactionResponse(t.getReferenceCode(),
                s == null ? null : s.getId(), s == null ? null : s.getUser().getFullName(),
                r == null ? null : r.getId(), r == null ? null : r.getUser().getFullName(),
                t.getAmount(), t.getType(), t.getStatus(), t.getRemarks(), t.getCreatedAt());
    }
}