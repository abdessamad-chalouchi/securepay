package com.securepay.controllers;

import com.securepay.DTO.request.CreatePaymentRequest;
import com.securepay.DTO.response.PaymentResponse;
import com.securepay.entities.Payment;
import com.securepay.repository.PaymentRepository;
import com.securepay.services.PaymentServices;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController("/payements")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentServices paymentServices;
    @PostMapping("")
    public Map<String,UUID> pay(@RequestBody CreatePaymentRequest paymentRequest) {
        return Map.of("id",paymentServices.save(paymentRequest));
    }
    @GetMapping("/payments/{id}")
    public PaymentResponse getPayments(@PathVariable UUID id) {
        Payment payment = paymentServices.findByPaymentId(id);
        return new PaymentResponse(payment.getId(), payment.getAmount(), payment.getCurrency(), payment.getStatus(), payment.getCreatedAt());
    }
    @GetMapping("/refund/{id}")
    public Payment refund(@PathVariable UUID id) {
        return paymentServices.refund(id);

    }
}
