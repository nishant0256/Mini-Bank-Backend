package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.User;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AccountService {

    // ❌ WAS UNUSED but NOT REMOVED
    private final TransactionService transactionService;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    // 🔧 FIX: constructor mismatch (TransactionService added)
    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transactionService = transactionService;
    }

    public Account createAccount(User user) {
        Account account = new Account();
        account.setAccountNumber(UUID.randomUUID().toString());
        account.setBalance(BigDecimal.ZERO);
        account.setUser(user);
        return accountRepository.save(account);
    }

    // 🔧 FIX: null safety
    public Account getAccountByUser(User user) {
        return accountRepository.findAll().stream()
                .filter(a -> a.getUser() != null
                        && a.getUser().getId().equals(user.getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    // 🔧 FIX: validation + transaction safety
    @Transactional
    public void deposit(Account account, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid deposit amount");
        }

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        saveTransaction(account, amount, "DEPOSIT");
    }

    // 🔧 FIX: validation + transaction safety
    @Transactional
    public void withdraw(Account account, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid withdrawal amount");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        saveTransaction(account, amount, "WITHDRAW");
    }

    // 🔧 FIX: atomic transfer
    @Transactional
    public void transfer(Account from, Account to, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid transfer amount");
        }

        if (from.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        accountRepository.save(from);
        accountRepository.save(to);

        saveTransaction(from, amount, "TRANSFER_OUT");
        saveTransaction(to, amount, "TRANSFER_IN");
    }

    // ✅ EXISTING METHOD — NOT REMOVED
    private void saveTransaction(Account account,
                                 BigDecimal amount,
                                 String type) {
        Transaction tx = new Transaction();
        tx.setAccount(account);
        tx.setAmount(amount);
        tx.setType(type);
        tx.setTimestamp(java.time.LocalDateTime.now());
        transactionRepository.save(tx);
    }
}
