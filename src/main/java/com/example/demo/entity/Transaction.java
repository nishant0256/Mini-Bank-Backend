package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Transaction   {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "txn_seq"
    )
    @SequenceGenerator(
            name = "txn_seq",
            sequenceName = "TXN_SEQ",
            allocationSize = 1
    )
    private Long id;


    private BigDecimal amount;

    private String type;  //deposit, withdraw, transfer

    private LocalDateTime timestamp;

    @ManyToOne
    private Account account;
}
