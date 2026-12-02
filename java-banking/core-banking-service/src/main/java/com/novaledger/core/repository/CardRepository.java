package com.novaledger.core.repository;

import com.novaledger.core.model.Card;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface CardRepository
        extends JpaRepository<Card, Long> {

    Optional<Card> findByCardToken(String cardToken);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Card c WHERE c.cardToken = :token")
    Optional<Card> findForUpdate(@Param("token") String token);
}
