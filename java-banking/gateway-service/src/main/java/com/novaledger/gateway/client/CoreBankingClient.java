package com.novaledger.gateway.client;

import com.novaledger.gateway.dto.TransactionRequest;
import com.novaledger.gateway.dto.TransactionResponse;
import com.novaledger.gateway.dto.DeclineRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CoreBankingClient {

    private final RestClient client;

    public CoreBankingClient(
            @Value("${bank.core.url}") String coreUrl,
            @Value("${BANK_INTERNAL_KEY}") String internalKey) {

        if (internalKey.length() < 32) {
            throw new IllegalArgumentException(
                "Internal authentication key is too short"
            );
        }

        SimpleClientHttpRequestFactory factory =
            new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(5000);
        factory.setReadTimeout(15000);

        this.client = RestClient.builder()
            .baseUrl(coreUrl)
            .requestFactory(factory)
            .defaultHeaders(headers ->
                headers.setBasicAuth("gateway", internalKey))
            .build();
    }

    public TransactionResponse process(
            TransactionRequest request) {

        return client.post()
            .uri("/process")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .body(TransactionResponse.class);
    }

    public TransactionResponse recordDecline(
            DeclineRequest request) {

        return client.post()
            .uri("/internal/declines")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .body(TransactionResponse.class);
    }
}
