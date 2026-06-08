package com.akshay.product.controllers.payment;

import com.akshay.product.dtos.errors.ErrorDTO;
import com.akshay.product.dtos.payment.PaymentRequestDTO;
import com.akshay.product.exceptions.PaymentException;
import com.akshay.product.services.payment.PaymentService;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("v1/ecommerce/payment")
public class PaymentController_DB {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/")
    public String getPaymentLink(@RequestBody PaymentRequestDTO paymentRequestDTO) throws StripeException, PaymentException {
        return paymentService.makePayment(paymentRequestDTO.getOrderId(), paymentRequestDTO.getAmount(), paymentRequestDTO.getCurrency());
    }

    @PostMapping("/webhook")
    public void handleWebhook(){
        System.out.println("Webhook received here!!");
        return;
    }

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ErrorDTO> paymentExceptionHandler(Exception e){
        ErrorDTO errorDTO = new ErrorDTO();
        errorDTO.setMessage(e.getMessage());
        ResponseEntity<ErrorDTO> response = new ResponseEntity<>(errorDTO, HttpStatus.BAD_REQUEST);
        return response;
    }

}
