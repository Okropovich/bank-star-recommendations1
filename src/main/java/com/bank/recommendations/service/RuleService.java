package com.bank.recommendations.service;

import com.bank.recommendations.dto.RuleRequest;
import com.bank.recommendations.model.RuleEntity;
import com.bank.recommendations.repository.RuleRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RuleService {

    private final RuleRepository ruleRepository;
    private final ObjectMapper objectMapper;

    public RuleService(RuleRepository ruleRepository, ObjectMapper objectMapper) {
        this.ruleRepository = ruleRepository;
        this.objectMapper = objectMapper;
    }

    public RuleEntity saveRule(RuleRequest request) {
        try {
            String ruleJson = objectMapper.writeValueAsString(request.getRule());
            RuleEntity entity = new RuleEntity(
                    request.getProductName(),
                    request.getProductId(),
                    request.getProductText(),
                    ruleJson
            );
            return ruleRepository.save(entity);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize rule", e);
        }
    }

    public List<RuleEntity> getAllRules() {
        return ruleRepository.findAll();
    }

    public void deleteRule(UUID id) {
        ruleRepository.deleteById(id);
    }
}