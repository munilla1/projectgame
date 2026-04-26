package com.model;

public record PaymentRequest(
        String productoId,
        String paymentMethodId,
        String stripeEmail
) {}