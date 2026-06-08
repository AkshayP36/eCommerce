package com.akshay.product.services.payment;

import com.akshay.product.exceptions.PaymentException;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentLink;
import com.stripe.model.Price;
import com.stripe.param.PaymentLinkCreateParams;
import com.stripe.param.PriceCreateParams;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class StripePaymentGateway implements PaymentService {

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    @Override
    @Retry(
            name = "stripePaymentRetry",
            fallbackMethod = "paymentFallback"
    )
    @CircuitBreaker(
            name = "stripeCircuitBreaker",
            fallbackMethod = "paymentFallback"
    )

    public String makePayment(String orderId, Long amount, String currency) throws StripeException, PaymentException {
        // 1. Create PriceCreateParam Object
        // INR, amount, orderId
        log.info("Calling Stripe API for order={}", orderId);


        try {
//            Stripe.apiKey = "abcd";
            Stripe.apiKey = stripeSecretKey;

            PriceCreateParams params =
                    PriceCreateParams.builder()
                            .setCurrency(currency)
                            .setUnitAmount(amount)
                            .setProductData(
                                    PriceCreateParams.ProductData.builder().setName(orderId).build()
                            )
                            .build();

            Price price = Price.create(params);

            //2. Creating the payment link
            PaymentLinkCreateParams linkParams =
                    PaymentLinkCreateParams.builder()
                            .addLineItem(
                                    PaymentLinkCreateParams.LineItem.builder()
                                            .setPrice(price.getId())
                                            .setQuantity(1L)
                                            .build()
                            )
                            .setAfterCompletion(
                                    PaymentLinkCreateParams.AfterCompletion.builder()
                                            .setType(PaymentLinkCreateParams.AfterCompletion.Type.REDIRECT)
                                            .setRedirect(
                                                    PaymentLinkCreateParams.AfterCompletion.Redirect.builder()
                                                            .setUrl("https://www.google.com")
                                                            .build()
                                            )
                                            .build()
                            )
                            .build();

            PaymentLink paymentLink = PaymentLink.create(linkParams);

            return paymentLink.getUrl();
        } catch (StripeException e) {
            throw new PaymentException("Payment provider unavailable");
        }
    }

    public String paymentFallback(String orderId, Long amount, String currency, Exception e){
//        Order order = orderRepository.findByOrderId(orderId);
//
//        order.setPaymentStatus("PAYMENT_PENDING");
//
//        orderRepository.save(order);

        return "Order placed successfully. Payment pending.";
    }
}
