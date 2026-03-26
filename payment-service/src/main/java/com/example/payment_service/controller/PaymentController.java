package com.example.payment_service.controller;

import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.service.PaymentService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LogManager.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    // 🔥 Create Payment
    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {

        log.info("📥 Received payment request: {}", request);

        PaymentResponse response = paymentService.processPayment(request);

        log.info("✅ Payment processed successfully: {}", response);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 🔥 Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long id) {

        log.info("🔍 Fetching payment by ID: {}", id);

        PaymentResponse response = paymentService.getPaymentById(id);

        log.info("✅ Payment fetched: {}", response);

        return ResponseEntity.ok(response);
    }

    // 🔥 Get by User ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByUserId(@PathVariable Long userId) {

        log.info("🔍 Fetching payments for userId: {}", userId);

        List<PaymentResponse> responses = paymentService.getPaymentsByUserId(userId);

        log.info("✅ Payments fetched count: {}", responses.size());

        return ResponseEntity.ok(responses);
    }

    // 🔥 Get by Recharge ID
    @GetMapping("/recharge/{id}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByRechargeId(@PathVariable Long id) {

        log.info("🔍 Fetching payments for rechargeId: {}", id);

        List<PaymentResponse> responses = paymentService.getPaymentsByRechargeId(id);

        log.info("✅ Payments fetched count: {}", responses.size());

        return ResponseEntity.ok(responses);
    }
}