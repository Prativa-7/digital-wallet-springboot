package com.prativa.digital_wallet_api.repository;

import com.prativa.digital_wallet_api.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByIdempotencyKey(String key);

    @Query("""
        select t from Transaction t left join t.senderWallet s left join t.receiverWallet r
        where (s.id = :walletId or r.id = :walletId)
        and (:type is null or t.type = :type)
        and (:status is null or t.status = :status)""")
    Page<Transaction> search(@Param("walletId") Long walletId, @Param("type") TransactionType type,
                             @Param("status") TransactionStatus status, Pageable pageable);
}