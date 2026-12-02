package com.novaledger.core.config;

import com.novaledger.core.model.Card;
import com.novaledger.core.repository.CardRepository;
import com.novaledger.core.security.CryptoService;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DemoData {

    @Bean
    CommandLineRunner initializeCards(
            CardRepository cards,
            CryptoService crypto) {

        return args -> {

            if (cards.count() == 0) {

                cards.save(new Card(
                    crypto.cardToken("4111000000001001"),
                    "1001",
                    "Arjun",
                    crypto.hashPin("2468"),
                    new BigDecimal("5000.00")
                ));

                cards.save(new Card(
                    crypto.cardToken("4222000000002002"),
                    "2002",
                    "Meera",
                    crypto.hashPin("1357"),
                    new BigDecimal("7500.00")
                ));

                System.out.println(
                    "NovaLedger demo accounts initialized");
            }
        };
    }
}
