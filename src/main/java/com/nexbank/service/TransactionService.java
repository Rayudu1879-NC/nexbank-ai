package com.nexbank.service;

import com.nexbank.dto.TransactionResponse;
import com.nexbank.dto.TransferRequest;
import com.nexbank.dto.TransferResponse;
import com.nexbank.entity.Account;
import com.nexbank.entity.Transaction;
import com.nexbank.entity.Transfer;
import com.nexbank.repository.AccountRepository;
import com.nexbank.repository.TransactionRepository;
import com.nexbank.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class TransactionService {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionService.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransferRepository transferRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public TransactionService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            TransferRepository transferRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public TransferResponse transfer(
            TransferRequest request, Long customerId) {

        log.info("Money transfer initiated");

        Long senderId = request.senderAccountId();
        Long receiverId = request.receiverAccountId();
        BigDecimal amount = request.amount();
        String idempotencyKey = request.idempotencyKey();

// Verify that the authenticated customer owns the sender account.
        Account senderAccount = accountRepository
                .findByIdWithCustomer(senderId)
                .orElseThrow(() ->
                        new RuntimeException("Sender account not found"));

        if (!senderAccount.getCustomer().getId().equals(customerId)) {
            throw new AccessDeniedException(
                    "You are not authorized to transfer money from this account");
        }

        acquireIdempotencyLock(idempotencyKey);


        Transfer existingTransfer = transferRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);

        if (existingTransfer != null) {

            boolean sameRequest =
                    existingTransfer.getSenderAccount().getId().equals(senderId)
                            && existingTransfer.getReceiverAccount().getId().equals(receiverId)
                            && existingTransfer.getAmount().compareTo(amount) == 0;

            if (!sameRequest) {
                throw new RuntimeException(
                        "Idempotency key already used for a different transfer"
                );
            }

            return new TransferResponse(
                    existingTransfer.getReferenceNumber(),
                    existingTransfer.getSenderAccount().getId(),
                    existingTransfer.getReceiverAccount().getId(),
                    existingTransfer.getAmount(),
                    existingTransfer.getStatus(),
                    existingTransfer.getCreatedAt()
            );
        }


        if (senderId.equals(receiverId)) {
            throw new RuntimeException("Sender and receiver accounts cannot be the same");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Transfer amount must be greater than zero");
        }

        // Lock accounts in ascending ID order to reduce deadlock risk.
        Account sender;
        Account receiver;

        if (senderId < receiverId) {
            sender = accountRepository.findByIdForUpdate(senderId)
                    .orElseThrow(() -> new RuntimeException("Sender account not found"));

            receiver = accountRepository.findByIdForUpdate(receiverId)
                    .orElseThrow(() -> new RuntimeException("Receiver account not found"));
        } else {
            receiver = accountRepository.findByIdForUpdate(receiverId)
                    .orElseThrow(() -> new RuntimeException("Receiver account not found"));

            sender = accountRepository.findByIdForUpdate(senderId)
                    .orElseThrow(() -> new RuntimeException("Sender account not found"));
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // Create transfer record.
        Transfer transfer = new Transfer();
        transfer.setSenderAccount(sender);
        transfer.setReceiverAccount(receiver);
        transfer.setAmount(amount);
        transfer.setIdempotencyKey(idempotencyKey);
        transfer.setStatus("SUCCESS");


        Transfer savedTransfer = transferRepository.save(transfer);

        // Update account balances.
        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        // Create DEBIT ledger entry.
        Transaction debit = new Transaction();
        debit.setAccount(sender);
        debit.setTransfer(savedTransfer);
        debit.setEntryType("DEBIT");
        debit.setAmount(amount);

        // Create CREDIT ledger entry.
        Transaction credit = new Transaction();
        credit.setAccount(receiver);
        credit.setTransfer(savedTransfer);
        credit.setEntryType("CREDIT");
        credit.setAmount(amount);

        transactionRepository.saveAll(List.of(debit, credit));

        log.info("Money transfer completed successfully");
        return new TransferResponse(
                savedTransfer.getReferenceNumber(),
                sender.getId(),
                receiver.getId(),
                savedTransfer.getAmount(),
                savedTransfer.getStatus(),
                savedTransfer.getCreatedAt()
        );
    }

    private void acquireIdempotencyLock(String idempotencyKey) {

        entityManager.createNativeQuery(
                        "SELECT pg_advisory_xact_lock(hashtextextended(:key, 0))"
                )
                .setParameter("key", idempotencyKey)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionHistory(
            Long accountId, Long customerId) {

        log.debug("Transaction history retrieval started");

        Account account = accountRepository
                .findByIdWithCustomer(accountId)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));

        // Verify that the logged-in customer owns this account
        if (!account.getCustomer().getId().equals(customerId)) {
            throw new AccessDeniedException(
                    "You are not authorized to access this account's transactions");
        }

        log.info("Transaction history retrieved successfully");
        return transactionRepository
                .findByAccount_IdOrderByCreatedAtDesc(accountId)
                .stream()
                .map(transaction -> new TransactionResponse(
                        transaction.getId(),
                        transaction.getAccount().getId(),
                        transaction.getTransfer().getReferenceNumber(),
                        transaction.getEntryType(),
                        transaction.getAmount(),
                        transaction.getCreatedAt()
                ))
                .toList();
    }
}