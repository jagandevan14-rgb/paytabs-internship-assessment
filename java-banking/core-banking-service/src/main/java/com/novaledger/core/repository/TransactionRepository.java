package com.novaledger.core.repository;

import com.novaledger.core.model.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository
        extends JpaRepository<TransactionRecord, String> {

    List<TransactionRecord> findAllByOrderByTimestampDesc();

    List<TransactionRecord>
        findByCardIdOrderByTimestampDesc(Long cardId);

    long countByStatus(String status);
}
