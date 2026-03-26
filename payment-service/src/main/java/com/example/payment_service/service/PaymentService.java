package com.example.payment_service.service;

import com.example.payment_service.config.RabbitMQConfig;
import com.example.payment_service.dto.PaymentEvent;
import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.entity.Transaction;
import com.example.payment_service.repository.TransactionRepository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private static final Logger log = LogManager.getLogger(PaymentService.class);

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    // 🔥 Process Payment
    public PaymentResponse processPayment(PaymentRequest request) {

        log.info("🚀 Starting payment processing for userId={}, rechargeId={}",
                request.getUserId(), request.getRechargeId());

        // For simplicity
        String status = "SUCCESS";

        Transaction transaction = new Transaction();
        transaction.setRechargeId(request.getRechargeId());
        transaction.setUserId(request.getUserId());
        transaction.setAmount(request.getAmount());
        transaction.setPaymentMethod(request.getPaymentMethod());
        transaction.setStatus(status);
        transaction.setTransactionTime(LocalDateTime.now());

        transaction = transactionRepository.save(transaction);

        log.info("💾 Transaction saved with id={}", transaction.getId());

        // Publish event to RabbitMQ
        PaymentEvent event = new PaymentEvent(
                transaction.getId(),
                transaction.getRechargeId(),
                transaction.getUserId(),
                transaction.getStatus()
        );

        log.info("📤 Sending event to RabbitMQ for transactionId={}", transaction.getId());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                event
        );

        log.info("✅ Event published successfully for transactionId={}", transaction.getId());

        return mapToResponse(transaction);
    }

    // 🔥 Get by ID
    public PaymentResponse getPaymentById(Long id) {

        log.info("🔍 Fetching transaction by id={}", id);

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ Transaction not found for id={}", id);
                    return new RuntimeException("Transaction not found");
                });

        log.info("✅ Transaction found for id={}", id);

        return mapToResponse(transaction);
    }

    // 🔥 Get by User ID
    public List<PaymentResponse> getPaymentsByUserId(Long userId) {

        log.info("🔍 Fetching transactions for userId={}", userId);

        List<PaymentResponse> responses = transactionRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        log.info("✅ Found {} transactions for userId={}", responses.size(), userId);

        return responses;
    }

    // 🔥 Get by Recharge ID
    public List<PaymentResponse> getPaymentsByRechargeId(Long rechargeId) {

        log.info("🔍 Fetching transactions for rechargeId={}", rechargeId);

        List<PaymentResponse> responses = transactionRepository.findByRechargeId(rechargeId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        log.info("✅ Found {} transactions for rechargeId={}", responses.size(), rechargeId);

        return responses;
    }

    // 🔧 Mapper
    private PaymentResponse mapToResponse(Transaction transaction) {
        PaymentResponse response = new PaymentResponse();
        response.setId(transaction.getId());
        response.setRechargeId(transaction.getRechargeId());
        response.setUserId(transaction.getUserId());
        response.setAmount(transaction.getAmount());
        response.setPaymentMethod(transaction.getPaymentMethod());
        response.setStatus(transaction.getStatus());
        response.setTransactionTime(transaction.getTransactionTime());
        return response;
    }
}