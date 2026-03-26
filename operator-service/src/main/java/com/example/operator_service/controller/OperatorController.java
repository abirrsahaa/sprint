/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : OperatorController
 * DESCRIPTION:
 *   REST controller for the Operator Service.
 *   Exposes APIs for managing operators and recharge plans including
 *   CRUD operations for both operators and their associated plans.
 *   Delegates all business logic to OperatorService.
 *   Swagger annotations are applied for API documentation.
 * ================================================================ */
package com.example.operator_service.controller;

import com.example.operator_service.dto.OperatorDto;
import com.example.operator_service.dto.PlanDto;
import com.example.operator_service.service.OperatorService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/operators")   // ✅ BASE PATH
public class OperatorController {

    private static final Logger logger = LogManager.getLogger(OperatorController.class);

    @Autowired
    private OperatorService operatorService;

    // ✅ GET ALL OPERATORS
    @GetMapping
    public ResponseEntity<List<OperatorDto>> getAllOperators() {
        logger.info("Request received: getAllOperators");
        List<OperatorDto> response = operatorService.getAllOperators();
        logger.info("Returned {} operators", response.size());
        return ResponseEntity.ok(response);
    }

    // ✅ GET OPERATOR BY ID
    @GetMapping("/{id}")
    public ResponseEntity<OperatorDto> getOperatorById(@PathVariable Long id) {
        logger.info("Request received: getOperatorById id={}", id);
        OperatorDto response = operatorService.getOperatorById(id);
        return ResponseEntity.ok(response);
    }

    // ✅ GET PLAN BY ID
    @GetMapping("/plans/{id}")
    public ResponseEntity<PlanDto> getPlanById(@PathVariable Long id) {
        logger.info("Request received: getPlanById id={}", id);
        PlanDto response = operatorService.getPlanById(id);
        return ResponseEntity.ok(response);
    }

    // ✅ CREATE OPERATOR
    @PostMapping
    public ResponseEntity<OperatorDto> createOperator(@RequestBody OperatorDto operatorDto) {
        logger.info("Creating operator");
        OperatorDto response = operatorService.createOperator(operatorDto);
        return ResponseEntity.ok(response);
    }

    // ✅ UPDATE OPERATOR
    @PutMapping("/{id}")
    public ResponseEntity<OperatorDto> updateOperator(@PathVariable Long id,
                                                      @RequestBody OperatorDto operatorDto) {
        logger.info("Updating operator id={}", id);
        OperatorDto response = operatorService.updateOperator(id, operatorDto);
        return ResponseEntity.ok(response);
    }

    // ✅ DELETE OPERATOR
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOperator(@PathVariable Long id) {
        logger.info("Deleting operator id={}", id);
        operatorService.deleteOperator(id);
        return ResponseEntity.noContent().build();
    }

    // ✅ CREATE PLAN
    @PostMapping("/{operatorId}/plans")
    public ResponseEntity<PlanDto> createPlan(@PathVariable Long operatorId,
                                             @RequestBody PlanDto planDto) {
        logger.info("Creating plan for operatorId={}", operatorId);
        PlanDto response = operatorService.createPlan(operatorId, planDto);
        return ResponseEntity.ok(response);
    }

    // ✅ UPDATE PLAN
    @PutMapping("/plans/{id}")
    public ResponseEntity<PlanDto> updatePlan(@PathVariable Long id,
                                              @RequestBody PlanDto planDto) {
        logger.info("Updating plan id={}", id);
        PlanDto response = operatorService.updatePlan(id, planDto);
        return ResponseEntity.ok(response);
    }

    // ✅ DELETE PLAN
    @DeleteMapping("/plans/{id}")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        logger.info("Deleting plan id={}", id);
        operatorService.deletePlan(id);
        return ResponseEntity.noContent().build();
    }
}