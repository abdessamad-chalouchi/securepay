package com.securepay.payment;

import com.securepay.DTO.response.PaymentResponse;
import com.securepay.controllers.PaymentController;
import com.securepay.entities.PaymentStatus;
import com.securepay.exception.BusinessRuleException;
import com.securepay.services.PaymentServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean
    PaymentServices service;

    @Test
    void create_validRequest_returnsPayment() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.save(any())).thenReturn(id);

        mockMvc.perform(post("/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 100.00, "currency": "MAD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
//                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void pay_negativeAmount_returns409() throws Exception {
        when(service.save(any()))   // use the real method name of your service
                .thenThrow(new BusinessRuleException.InvalidStateException("Amount must be greater than or equal to 0"));

        mockMvc.perform(post("/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"amount": -54.23, "currency": "MAD"}
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Amount must be greater than or equal to 0"));
    }

//    @Test
//    void create_invalidCurrency_returns400() throws Exception {
//        mockMvc.perform(post("/")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("""
//                                {"amount": 10, "currency": "dirham"}
//                                """))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.errors.currency").exists());
//    }

    @Test
    void getById_unknownId_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.findByPaymentId(id)).thenThrow(new BusinessRuleException.ResourceNotFoundException("Payment", id));

        mockMvc.perform(get("/payments/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Payment not found: " + id));
    }
}