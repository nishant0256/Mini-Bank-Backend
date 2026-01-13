package com.example.demo.controller;

import com.example.demo.dto.AmountRequest;
import com.example.demo.dto.TransferRequest;
import com.example.demo.entity.Account;
import com.example.demo.entity.User;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AccountService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/account")
public class AccountController {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;

    public AccountController(UserRepository userRepository,
                             AccountRepository accountRepository,
                             AccountService accountService) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.accountService = accountService;
    }

    @PostMapping("/create")
    public Account createAccount(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow();
        return accountService.createAccount(user);
    }

    @GetMapping("/me")
    public Account myAccount(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow();
        return accountService.getAccountByUser(user);
    }

    @PostMapping("/deposit")
    public String deposit(@AuthenticationPrincipal UserDetails userDetails,
                          @RequestBody AmountRequest request) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow();
        Account account = accountService.getAccountByUser(user);
        accountService.deposit(account, request.getAmount());
        return "Amount deposited successfully";
    }

    @PostMapping("/withdraw")
    public String withdraw(@AuthenticationPrincipal UserDetails userDetails,
                           @RequestBody AmountRequest request) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow();
        Account account = accountService.getAccountByUser(user);
        accountService.withdraw(account, request.getAmount());
        return "Amount withdrawn successfully";
    }

    @PostMapping("/transfer")
    public String transfer(@AuthenticationPrincipal UserDetails userDetails,
                           @RequestBody TransferRequest request) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow();
        Account from = accountService.getAccountByUser(user);

        Account to = accountRepository.findByAccountNumber(
                request.getToAccountNumber()).orElseThrow();

        accountService.transfer(from, to, request.getAmount());
        return "Transfer successful";
    }
}
