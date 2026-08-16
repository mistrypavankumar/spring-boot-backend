package com.bank.app;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final Map<String, Double> accounts = Map.of(
            "A100", 5000.0,
            "A2000", 6000.0,
            "A3000", 500.0
    );

    @GetMapping("/{accountId}/balance")
    public Double getBalance(@PathVariable String accountId){
        return accounts.getOrDefault(accountId, 0.0);
    }

}
