package com.bank.app;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/accounts")
public interface AccountClient {

    @GetExchange("/{accountId}/balance")
    Double getBalance(@PathVariable String accountId);
}
