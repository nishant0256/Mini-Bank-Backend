package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }


    // 🔹 Save transaction (used internally)
    public void saveTransaction(Account account,
                                BigDecimal amount,
                                String type) {

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(amount);
        transaction.setType(type); // DEPOSIT, WITHDRAW, TRANSFER
        transaction.setTimestamp(LocalDateTime.now());

        transactionRepository.save(transaction);
    }

    // 🔹 Get transactions by account
    public List<Transaction> getTransactionsByAccount(Account account) {
        return transactionRepository.findByAccountId(account.getId());
    }

    // 🔹 Get all transactions (Admin)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}
