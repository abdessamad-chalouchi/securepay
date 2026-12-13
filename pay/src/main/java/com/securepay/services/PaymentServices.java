package com.securepay.services;

import com.securepay.DTO.request.CreatePaymentRequest;
import com.securepay.entities.Payment;
import com.securepay.entities.PaymentStatus;
import com.securepay.exception.BusinessRuleException;
import com.securepay.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServices {
    private final PaymentRepository paymentRepository;

    public Payment findByPaymentId(UUID paymentId){
        return paymentRepository.findById(paymentId)
                .orElseThrow(()->new BusinessRuleException.ResourceNotFoundException("payment",paymentId));
    }
    public UUID save(CreatePaymentRequest paymentRequest){
        if (paymentRequest.amount().longValue() < 0){
            throw new BusinessRuleException
                    .InvalidStateException("Amount must be greater than or equal to 0");
        }
        return paymentRepository.save(
                Payment.builder()
                        .amount(paymentRequest.amount())
                        .currency(paymentRequest.currency())
                        .build()
        ).getId();
    }
    public Payment refund(UUID id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new BusinessRuleException.ResourceNotFoundException("Payment", id));

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            throw new BusinessRuleException.InvalidStateException("Payment already refunded");
        }
        if (payment.getStatus() != PaymentStatus.CAPTURED) {
            throw new BusinessRuleException("Only captured payments can be refunded");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        return paymentRepository.save(payment);
    }
}
