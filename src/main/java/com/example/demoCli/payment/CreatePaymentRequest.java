package com.example.demoCli.payment;

import java.math.BigDecimal;

public record CreatePaymentRequest(
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String reference) {
}
