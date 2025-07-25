package com.example.service;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.example.entity.Account;
import com.example.repository.AccountRepository;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;
    
    public ResponseEntity<?> register(Account account) {
    if (account.getUsername() == null || account.getUsername().isBlank()
            || account.getPassword() == null || account.getPassword().length() < 4) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        // bad request = 400
    }

    if (accountRepository.findByUsername(account.getUsername()).isPresent()) {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
        // conflict = 409
    }

    Account saved = accountRepository.save(account);
    return ResponseEntity.ok(saved);
}
public ResponseEntity<?> login(Account account) {
    if (account.getUsername() == null || account.getPassword() == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    Optional<Account> existing = accountRepository.findByUsername(account.getUsername());
    if (existing.isPresent() && existing.get().getPassword().equals(account.getPassword())) {
        return ResponseEntity.ok(existing.get());
    }

    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    // unauthorized = 401 status code
    // build for empty response body
}

    
}
