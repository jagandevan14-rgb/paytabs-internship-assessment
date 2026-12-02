package com.novaledger.gateway.security;

import com.novaledger.gateway.config.SecurityConfig;
import com.novaledger.gateway.controller.AdminController;
import com.novaledger.gateway.controller.AuthController;
import com.novaledger.gateway.controller.CustomerController;
import com.novaledger.gateway.controller.TransactionController;
import com.novaledger.gateway.client.CustomerClient;
import com.novaledger.gateway.service.TransactionRouter;
import com.novaledger.gateway.dto.TransactionResponse;
import com.novaledger.gateway.dto.TransactionRequest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
    AdminController.class,
    CustomerController.class,
    AuthController.class,
    TransactionController.class
})
@Import(SecurityConfig.class)
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BankAuthenticationProvider provider;

    @MockitoBean
    private CustomerClient customerClient;

    @MockitoBean
    private TransactionRouter router;

    @Test
    void anonymousCustomerAccessRejected() throws Exception {
        mvc.perform(get("/api/customer/account"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousAdminAccessRejected() throws Exception {
        mvc.perform(get("/api/admin/transactions"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerCannotAccessAdminApi() throws Exception {
        mvc.perform(get("/api/admin/transactions"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCannotAccessCustomerApi() throws Exception {
        mvc.perform(get("/api/customer/account"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void authorizedAdminCanAccessTransactions() throws Exception {
        when(customerClient.getAllTransactions())
            .thenReturn(List.of());

        mvc.perform(get("/api/admin/transactions"))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    @Test
    void loginWithoutCsrfRejected() throws Exception {
        mvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .param("username", "admin")
            .param("password", "test-password"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void logoutWithoutCsrfRejected() throws Exception {
        mvc.perform(post("/api/auth/logout"))
            .andExpect(status().isForbidden());
    }

    @Test
    void publicHealthEndpointAccessible() throws Exception {
        mvc.perform(get("/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void csrfTokenEndpointAccessible() throws Exception {
        mvc.perform(get("/api/auth/csrf"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.headerName").isNotEmpty());
    }

    @Test
    void publicTransactionEndpointAccessible() throws Exception {
        when(router.route(any(TransactionRequest.class)))
            .thenReturn(new TransactionResponse(
                "security-test-reference",
                "SUCCESS",
                "00",
                "Transaction successful",
                new BigDecimal("4900.00")
            ));

        mvc.perform(post("/transaction")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "card_number": "4111000000001001",
                  "pin": "2468",
                  "amount": 100,
                  "type": "withdraw"
                }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.respCode").value("00"));
    }
}
