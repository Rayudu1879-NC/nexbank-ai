package com.nexbank.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedRequestShouldReturn401() throws Exception {

        mockMvc.perform(
                        get("/api/accounts/2")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isUnauthorized());
    }

//    @Test
//    void authenticatedRequestShouldReturn200() throws Exception {
//
//        String token = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJpc3MiOiJuZXhiYW5rLWFpIiwiY3VzdG9tZXJJZCI6Miwic3ViIjoicmVjZWl2ZXIwMSIsImV4cCI6MTc5ODQ0NjA2MywiaWF0IjoxNzk4NDQ1MTYzfQ.TF80qWyRf8io0KdqonjXh-DNSXw6N_owl_tchfdrxic";
//
//        mockMvc.perform(
//                        get("/api/accounts/2")
//                                .header("Authorization", "Bearer " + token)
//                                .accept(MediaType.APPLICATION_JSON)
//                )
//                .andExpect(status().isOk());
//    }

    @Test
    void invalidTokenShouldReturn401() throws Exception {

        mockMvc.perform(
                        get("/api/accounts/2")
                                .header("Authorization", "Bearer invalid.jwt.token")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isUnauthorized());
    }

//    @Test
//    void customerCannotAccessAnotherCustomersAccount() throws Exception {
//
//        String token = "PASTE_CUSTOMER_1_VALID_JWT_HERE";
//
//        mockMvc.perform(
//                        get("/api/accounts/2")
//                                .header("Authorization", "Bearer " + token)
//                                .accept(MediaType.APPLICATION_JSON)
//                )
//                .andExpect(status().isForbidden());
//    }

}