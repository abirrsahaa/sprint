package com.example.operator_service.service;

import com.example.operator_service.dto.OperatorDto;
import com.example.operator_service.dto.PlanDto;
import com.example.operator_service.entity.Operator;
import com.example.operator_service.entity.Plan;
import com.example.operator_service.repository.OperatorRepository;
import com.example.operator_service.repository.PlanRepository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OperatorService {

    private static final Logger log = LogManager.getLogger(OperatorService.class);

    @Autowired
    private OperatorRepository operatorRepository;

    @Autowired
    private PlanRepository planRepository;

    // 🔥 Get all operators
    public List<OperatorDto> getAllOperators() {

        log.info("🚀 Fetching all operators");

        List<OperatorDto> result = operatorRepository.findAll()
                .stream()
                .map(this::mapToOperatorDto)
                .collect(Collectors.toList());

        log.info("✅ Found {} operators", result.size());

        return result;
    }

    // 🔥 Get operator by ID
    public OperatorDto getOperatorById(Long id) {

        log.info("🔍 Fetching operator by id={}", id);

        Operator operator = operatorRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ Operator not found id={}", id);
                    return new RuntimeException("Operator not found");
                });

        log.info("✅ Operator found id={}", id);

        return mapToOperatorDto(operator);
    }

    // 🔥 Get plan by ID
    public PlanDto getPlanById(Long id) {

        log.info("🔍 Fetching plan by id={}", id);

        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ Plan not found id={}", id);
                    return new RuntimeException("Plan not found");
                });

        log.info("✅ Plan found id={}", id);

        return mapToPlanDto(plan);
    }

    // 🔧 Convert Operator → DTO
    private OperatorDto mapToOperatorDto(Operator operator) {

        OperatorDto dto = new OperatorDto();

        dto.setId(operator.getId());
        dto.setName(operator.getName());
        dto.setType(operator.getType());
        dto.setCircle(operator.getCircle());

        if (operator.getPlans() != null) {
            List<PlanDto> planDtos = operator.getPlans()
                    .stream()
                    .map(this::mapToPlanDto)
                    .collect(Collectors.toList());

            dto.setPlans(planDtos);
        }

        return dto;
    }

    // 🔧 Convert Plan → DTO
    private PlanDto mapToPlanDto(Plan plan) {

        PlanDto dto = new PlanDto();

        dto.setId(plan.getId());
        dto.setOperatorId(
                plan.getOperator() != null ? plan.getOperator().getId() : null
        );
        dto.setAmount(plan.getAmount());
        dto.setValidity(plan.getValidity());
        dto.setDescription(plan.getDescription());

        return dto;
    }

    // 🔥 Create Operator
    public OperatorDto createOperator(OperatorDto operatorDto) {

        log.info("📥 Creating operator: {}", operatorDto);

        Operator operator = new Operator();
        operator.setName(operatorDto.getName());
        operator.setType(operatorDto.getType());
        operator.setCircle(operatorDto.getCircle());

        Operator savedOperator = operatorRepository.save(operator);

        log.info("✅ Operator created with id={}", savedOperator.getId());

        return mapToOperatorDto(savedOperator);
    }

    // 🔥 Update Operator
    public OperatorDto updateOperator(Long id, OperatorDto operatorDto) {

        log.info("📥 Updating operator id={}", id);

        Operator operator = operatorRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ Operator not found id={}", id);
                    return new RuntimeException("Operator not found");
                });

        operator.setName(operatorDto.getName());
        operator.setType(operatorDto.getType());
        operator.setCircle(operatorDto.getCircle());

        Operator updatedOperator = operatorRepository.save(operator);

        log.info("✅ Operator updated id={}", id);

        return mapToOperatorDto(updatedOperator);
    }

    // 🔥 Delete Operator
    public void deleteOperator(Long id) {

        log.info("📥 Deleting operator id={}", id);

        Operator operator = operatorRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ Operator not found id={}", id);
                    return new RuntimeException("Operator not found");
                });

        operatorRepository.delete(operator);

        log.info("✅ Operator deleted id={}", id);
    }

    // 🔥 Create Plan
    public PlanDto createPlan(Long operatorId, PlanDto planDto) {

        log.info("📥 Creating plan for operatorId={}", operatorId);

        Operator operator = operatorRepository.findById(operatorId)
                .orElseThrow(() -> {
                    log.error("❌ Operator not found id={}", operatorId);
                    return new RuntimeException("Operator not found");
                });

        Plan plan = new Plan();
        plan.setAmount(planDto.getAmount());
        plan.setValidity(planDto.getValidity());
        plan.setDescription(planDto.getDescription());
        plan.setOperator(operator);

        Plan savedPlan = planRepository.save(plan);

        log.info("✅ Plan created with id={}", savedPlan.getId());

        return mapToPlanDto(savedPlan);
    }

    // 🔥 Update Plan
    public PlanDto updatePlan(Long planId, PlanDto planDto) {

        log.info("📥 Updating plan id={}", planId);

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> {
                    log.error("❌ Plan not found id={}", planId);
                    return new RuntimeException("Plan not found");
                });

        plan.setAmount(planDto.getAmount());
        plan.setValidity(planDto.getValidity());
        plan.setDescription(planDto.getDescription());

        Plan updatedPlan = planRepository.save(plan);

        log.info("✅ Plan updated id={}", planId);

        return mapToPlanDto(updatedPlan);
    }

    // 🔥 Delete Plan
    public void deletePlan(Long planId) {

        log.info("📥 Deleting plan id={}", planId);

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> {
                    log.error("❌ Plan not found id={}", planId);
                    return new RuntimeException("Plan not found");
                });

        planRepository.delete(plan);

        log.info("✅ Plan deleted id={}", planId);
    }
}