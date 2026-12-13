package com.securepay.payment;

import com.securepay.entities.Payment;
import com.securepay.entities.PaymentStatus;
import com.securepay.exception.BusinessRuleException;
import com.securepay.repository.PaymentRepository;
import com.securepay.services.PaymentServices;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    PaymentRepository repository;
    @InjectMocks
    PaymentServices service;   // gets the mocks above injected

    @Test
    void refund_capturedPayment_becomesRefunded() {
        // Arrange
        UUID id = UUID.randomUUID();
        Payment payment = new Payment();
        payment.setStatus(PaymentStatus.CAPTURED);
        when(repository.findById(id)).thenReturn(Optional.of(payment));
        when(repository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        service.refund(id);

        // Assert
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        verify(repository).save(payment);
    }

    @Test
    void refund_alreadyRefunded_throwsInvalidState() {
        UUID id = UUID.randomUUID();
        Payment payment = new Payment();
        payment.setStatus(PaymentStatus.REFUNDED);
        when(repository.findById(id)).thenReturn(Optional.of(payment));

        assertThatThrownBy(() -> service.refund(id))
                .isInstanceOf(BusinessRuleException.InvalidStateException.class)
                .hasMessage("Payment already refunded");

        verify(repository, never()).save(any());
    }

    @Test
    void refund_unknownId_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.refund(id))
                .isInstanceOf(BusinessRuleException.ResourceNotFoundException.class);
    }
}