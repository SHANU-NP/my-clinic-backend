package com.myclinic.backend.billing;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TransactionLogRepoHandler {

    private final TransactionLogRepository repository;

    public TransactionLogRepoHandler(TransactionLogRepository repository) {
        this.repository = repository;
    }

    public TransactionLog save(TransactionLog transactionLog) {
        return repository.save(transactionLog);
    }

    public Optional<TransactionLog> findById(Long serialNum) {
        return repository.findById(serialNum);
    }

    public List<TransactionLog> findAll() {
        return repository.findAll();
    }
}
