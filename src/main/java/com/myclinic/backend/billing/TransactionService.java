package com.myclinic.backend.billing;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {


    private final TransactionLogRepoHandler transactionLogRepoHandler;

    public TransactionService(TransactionLogRepoHandler transactionLogRepoHandler) {
        this.transactionLogRepoHandler = transactionLogRepoHandler;
    }



    public TransactionLog insertTransaction(TransactionLog transactionLog) {
        return transactionLogRepoHandler.save(transactionLog);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public TransactionLog insertFailureTransaction(TransactionLog transactionLog) {
        return transactionLogRepoHandler.save(transactionLog);
    }


}
