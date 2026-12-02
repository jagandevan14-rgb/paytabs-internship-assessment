package com.novaledger.gateway.client;

import com.novaledger.gateway.dto.AccountResponse;
import com.novaledger.gateway.dto.LoginRequest;
import com.novaledger.gateway.dto.HistoryResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.Optional;

@Component
public class CustomerClient {

    private final RestClient client;

    public CustomerClient(
            @Value("${bank.core.url}") String coreUrl,
            @Value("${BANK_INTERNAL_KEY}") String internalKey) {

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

    public Optional<AccountResponse> authenticate(
            LoginRequest request) {

        try {

            AccountResponse account = client.post()
                .uri("/internal/authenticate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AccountResponse.class);

            return Optional.ofNullable(account);

        } catch (HttpClientErrorException.Unauthorized exception) {
            return Optional.empty();
        }
    }

    public AccountResponse getAccount(Long customerId) {

        return client.get()
            .uri("/internal/customers/{id}", customerId)
            .retrieve()
            .body(AccountResponse.class);
    }

    public List<HistoryResponse> getHistory(Long customerId) {

        return client.get()
            .uri("/internal/customers/{id}/history", customerId)
            .retrieve()
            .body(new ParameterizedTypeReference<
                List<HistoryResponse>>() {});
    }

    public List<HistoryResponse> getAllTransactions() {

        return client.get()
            .uri("/internal/transactions")
            .retrieve()
            .body(new ParameterizedTypeReference<
                List<HistoryResponse>>() {});
    }
}
