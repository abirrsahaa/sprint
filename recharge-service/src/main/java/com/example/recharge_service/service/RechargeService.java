package com.example.recharge_service.service;

import com.example.recharge_service.client.*;
import com.example.recharge_service.dto.*;
import com.example.recharge_service.entity.Recharge;
import com.example.recharge_service.repository.RechargeRepository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RechargeService {

    private static final Logger log = LogManager.getLogger(RechargeService.class);

    private final RechargeRepository rechargeRepository;
    private final UserClient userClient;
    private final OperatorClient operatorClient;
    private final PaymentClient paymentClient;
    private final TransactionTemplate transactionTemplate;

    public RechargeService(RechargeRepository rechargeRepository,
                           UserClient userClient,
                           OperatorClient operatorClient,
                           PaymentClient paymentClient,
                           TransactionTemplate transactionTemplate) {
        this.rechargeRepository = rechargeRepository;
        this.userClient = userClient;
        this.operatorClient = operatorClient;
        this.paymentClient = paymentClient;
        this.transactionTemplate = transactionTemplate;
        this.transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    // 🔥 MAIN FLOW (NO TRANSACTION HERE)
    public RechargeResponse initiateRecharge(Long userId, RechargeRequest request) {

        log.info("🚀 Starting recharge userId={}, operatorId={}, planId={}",
                userId, request.getOperatorId(), request.getPlanId());

        // ✅ 1. Validate User
        UserDto user = userClient.getUserById(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        // ✅ 2. Validate Operator & Plan
        OperatorDto operator = operatorClient.getOperatorById(request.getOperatorId());
        PlanDto plan = operatorClient.getPlanById(request.getPlanId());

        if (operator == null || plan == null ||
                !plan.getOperatorId().equals(operator.getId())) {
            throw new RuntimeException("Invalid Operator or Plan");
        }

        // ✅ 3. Save recharge (NEW TRANSACTION via TransactionTemplate)
        Recharge recharge = transactionTemplate.execute(status -> {
            Recharge r = new Recharge(
                userId,
                operator.getId(),
                plan.getId(),
                request.getMobileNumber(),
                plan.getAmount(),
                "PENDING"
            );
            return rechargeRepository.saveAndFlush(r);
        });

        log.info("💾 Recharge created id={} status=PENDING (COMMITTED)", recharge.getId());

        // ✅ 4. Call Payment Service (Trigger only)
        try {
            log.info("📤 Triggering payment service for rechargeId={}", recharge.getId());

            paymentClient.processPayment(
                    new PaymentRequest(
                            recharge.getId(),
                            userId,
                            plan.getAmount(),
                            request.getPaymentMethod()
                    )
            );

            // 🚀 ASYNC DESIGN: The status update happens in PaymentResultListener
            return mapToResponse(recharge, "Recharge initiated (PENDING)");

        } catch (Exception e) {
            log.error("❌ Failed to initiate payment for rechargeId={} error={}",
                    recharge.getId(), e.getMessage());

            // If the initial trigger fails, we mark it FAILED immediately
            updateRechargeStatusFromListener(recharge.getId(), "FAILED");

            return mapToResponse(recharge, "Recharge initiation failed: " + e.getMessage());
        }
    }

    // 🔐 Transactional Helper: Update (Called by Listener or local error)
    public Recharge updateRechargeStatusFromListener(Long rechargeId, String status) {
        return transactionTemplate.execute(txStatus -> {
            log.info("🔄 Updating recharge id={} status={} (NEW TRANSACTION)", rechargeId, status);
            Recharge r = rechargeRepository.findById(rechargeId)
                    .orElseThrow(() -> new RuntimeException("Recharge not found"));
            r.setStatus(status);
            return rechargeRepository.saveAndFlush(r);
        });
    }

    // 🔥 Get Recharge by ID
    public RechargeResponse getRechargeById(Long id) {

        Recharge recharge = rechargeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recharge not found"));

        return mapToResponse(recharge, "Success");
    }

    // 🔥 Get Recharges by User ID
    public List<RechargeResponse> getRechargesByUserId(Long userId) {

        return rechargeRepository.findByUserId(userId).stream()
                .map(r -> mapToResponse(r, "Success"))
                .collect(Collectors.toList());
    }

    // 🔧 Mapper
    private RechargeResponse mapToResponse(Recharge recharge, String message) {
        return new RechargeResponse(
                recharge.getId(),
                recharge.getUserId(),
                recharge.getOperatorId(),
                recharge.getPlanId(),
                recharge.getMobileNumber(),
                recharge.getAmount(),
                recharge.getStatus(),
                recharge.getCreatedAt(),
                message
        );
    }
}