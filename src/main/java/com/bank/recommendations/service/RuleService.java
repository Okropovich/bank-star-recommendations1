package com.bank.recommendations.service;

import com.bank.recommendations.dto.QueryDto;
import com.bank.recommendations.dto.RuleRequest;
import com.bank.recommendations.dto.RuleResponse;
import com.bank.recommendations.model.RuleEntity;
import com.bank.recommendations.repository.RuleRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RuleService {

    private final RuleRepository ruleRepository;
    private final ObjectMapper objectMapper;
    private final RuleStatService ruleStatService;

    public RuleService(RuleRepository ruleRepository, ObjectMapper objectMapper, RuleStatService ruleStatService) {
        this.ruleRepository = ruleRepository;
        this.objectMapper = objectMapper;
        this.ruleStatService = ruleStatService;
    }
    public RuleResponse saveRule(RuleRequest request) {
        try {
            String ruleJson = objectMapper.writeValueAsString(request.getRule());
            RuleEntity entity = new RuleEntity(
                    request.getProductName(),
                    request.getProductId(),
                    request.getProductText(),
                    ruleJson
            );
            RuleEntity saved = ruleRepository.save(entity);

            return new RuleResponse(
                    saved.getId(),
                    saved.getProductName(),
                    saved.getProductId(),
                    saved.getProductText(),
                    request.getRule()
            );

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize rule", e);
        }
    }

    public List<RuleResponse> getAllRules() {
        List<RuleEntity> entities = ruleRepository.findAll();
        return entities.stream().map(entity -> {
            try {
                List<QueryDto> queries = objectMapper.readValue(
                        entity.getRuleJson(),
                        new TypeReference<List<QueryDto>>() {}
                );
                return new RuleResponse(
                        entity.getId(),
                        entity.getProductName(),
                        entity.getProductId(),
                        entity.getProductText(),
                        queries
                );
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to deserialize rule", e);
            }
        }).collect(Collectors.toList());
    }

    public void deleteRule(UUID id) {
        // Сначала удаляем статистику
        ruleStatService.deleteStatByRuleId(id);
        // Потом удаляем правило
        ruleRepository.deleteById(id);
    }
}