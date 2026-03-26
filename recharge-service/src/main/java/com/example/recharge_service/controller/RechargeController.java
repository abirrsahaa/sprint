package com.example.recharge_service.controller;

import com.example.recharge_service.dto.RechargeRequest;
import com.example.recharge_service.dto.RechargeResponse;
import com.example.recharge_service.service.RechargeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recharges")
@Tag(name = "Recharge API", description = "APIs for handling mobile recharge operations")
public class RechargeController {

    private static final Logger log = LogManager.getLogger(RechargeController.class);

    private final RechargeService rechargeService;

    public RechargeController(RechargeService rechargeService) {
        this.rechargeService = rechargeService;
    }

    // 🔥 Initiate Recharge
    @Operation(
        summary = "Initiate Recharge",
        description = "Creates a new recharge request and processes payment using user ID from header"
    )
    @ApiResponse(responseCode = "200", description = "Recharge successful")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PostMapping
    public ResponseEntity<?> initiateRecharge(

            @Parameter(description = "User ID from header", required = true)
            @RequestHeader(value = "X-User-Id", required = false) Long userId,

            @Valid @RequestBody RechargeRequest request) {

        log.info("📥 Incoming recharge request: userId={}, request={}", userId, request);

        // 🚨 Explicit check (better than silent 400)
        if (userId == null) {
            log.error("❌ Missing X-User-Id header (Gateway issue)");
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Missing X-User-Id header. Ensure request passes through API Gateway.");
        }

        try {
            RechargeResponse response = rechargeService.initiateRecharge(userId, request);

            log.info("✅ Recharge initiated: rechargeId={}, userId={} (PENDING)",
                    response.getId(), userId);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Error during recharge: {}", e.getMessage(), e);

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Recharge failed: " + e.getMessage());
        }
    }

    // 🔥 Get Recharge by ID
    @Operation(
        summary = "Get Recharge by ID",
        description = "Fetch recharge details using recharge ID"
    )
    @ApiResponse(responseCode = "200", description = "Recharge found")
    @ApiResponse(responseCode = "404", description = "Recharge not found")
    @GetMapping("/{id}")
    public ResponseEntity<?> getRechargeById(
            @PathVariable @Min(1) Long id) {

        log.info("📥 Fetch recharge request id={}", id);

        try {
            RechargeResponse response = rechargeService.getRechargeById(id);

            log.info("✅ Recharge fetched id={}", id);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Recharge not found id={}", id);

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Recharge not found with id: " + id);
        }
    }

    // 🔥 Get Recharges by User ID
    @Operation(
        summary = "Get Recharges by User",
        description = "Fetch all recharge records for a specific user"
    )
    @ApiResponse(responseCode = "200", description = "Recharges fetched successfully")
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getRechargesByUserId(
            @PathVariable @Min(1) Long userId) {

        log.info("📥 Fetch recharges for userId={}", userId);

        try {
            List<RechargeResponse> responses = rechargeService.getRechargesByUserId(userId);

            log.info("✅ Found {} recharges for userId={}", responses.size(), userId);

            return ResponseEntity.ok(responses);

        } catch (Exception e) {
            log.error("❌ Error fetching recharges for userId={}", userId);

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching recharges");
        }
    }
}