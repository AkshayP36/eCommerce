package com.akshay.product.services.payment;

import com.akshay.product.exceptions.PaymentException;
import com.stripe.exception.StripeException;

public interface PaymentService {
    public String makePayment(String orderId, Long amount, String currency) throws StripeException, PaymentException;
}
