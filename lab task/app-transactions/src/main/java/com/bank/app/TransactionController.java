package com.bank.app;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientException;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {

    private final AccountClient accountClient;

    public TransactionController(AccountClient accountClient) {
        this.accountClient = accountClient;
    }

    @PostMapping("/process")
    public String processTransaction(@RequestParam String accountId, @RequestParam Double amount) {
        try{
            Double balance = accountClient.getBalance(accountId);

            if(balance >= amount) {
                return "Transaction Approved: " + amount + " debited from account " + accountId;
            }else{
                return "Transaction Rejected: " + amount + " debited from account " + accountId;
            }
        }catch (WebClientException e){
            return "Transaction Rejected: " + e.getMessage();
        }
    }
}
