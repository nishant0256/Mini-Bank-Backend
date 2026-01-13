package com.example.demo.controller;

import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.User;
import com.example.demo.repository.TransactionRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AccountService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final UserRepository userRepository;
    private final AccountService accountService;
    private final TransactionRepository transactionRepository;

    public TransactionController(UserRepository userRepository,
                                 AccountService accountService,
                                 TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.accountService = accountService;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping
    public List<Transaction> myTransactions(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow();
        Account account = accountService.getAccountByUser(user);

        return transactionRepository.findByAccountId(account.getId());
    }
}
