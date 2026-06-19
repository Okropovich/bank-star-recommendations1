package com.bank.recommendations.service;

import com.bank.recommendations.dto.ProductDto;
import com.bank.recommendations.dto.QueryDto;
import com.bank.recommendations.dto.RecommendationResponse;
import com.bank.recommendations.model.RuleEntity;
import com.bank.recommendations.repository.RecommendationsRepository;
import com.bank.recommendations.repository.RuleRepository;
import com.bank.recommendations.rules.RecommendationRuleSet;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    private final List<RecommendationRuleSet> ruleSets;
    private final RuleRepository ruleRepository;
    private final RecommendationsRepository recommendationsRepository;
    private final ObjectMapper objectMapper;
    private final RuleStatService ruleStatService;

    public RecommendationServiceImpl(List<RecommendationRuleSet> ruleSets,
                                     RuleRepository ruleRepository,
                                     RecommendationsRepository recommendationsRepository,
                                     ObjectMapper objectMapper,
                                     RuleStatService ruleStatService) {
        this.ruleSets = ruleSets;
        this.ruleRepository = ruleRepository;
        this.recommendationsRepository = recommendationsRepository;
        this.objectMapper = objectMapper;
        this.ruleStatService = ruleStatService;
    }

    @Override
    public RecommendationResponse getRecommendations(UUID userId) {
        List<ProductDto> recommendations = new ArrayList<>();
        List<UUID> addedProductIds = new ArrayList<>();

        // 1. Фиксированные правила
        for (RecommendationRuleSet ruleSet : ruleSets) {
            ruleSet.getRecommendation(userId).ifPresent(product -> {
                if (!addedProductIds.contains(product.getId())) {
                    recommendations.add(product);
                    addedProductIds.add(product.getId());
                }
            });
        }

        // 2. Динамические правила из PostgreSQL + СТАТИСТИКА!
        List<RuleEntity> rules = ruleRepository.findAll();
        for (RuleEntity rule : rules) {
            if (evaluateRule(userId, rule)) {
                // Увеличиваем счетчик срабатываний
                ruleStatService.incrementStat(rule.getId());

                ProductDto product = new ProductDto(
                        rule.getProductId(),
                        rule.getProductName(),
                        rule.getProductText()
                );
                if (!addedProductIds.contains(product.getId())) {
                    recommendations.add(product);
                    addedProductIds.add(product.getId());
                }
            }
        }

        return new RecommendationResponse(userId, recommendations);
    }

    // Остальные методы без изменений...
    private boolean evaluateRule(UUID userId, RuleEntity rule) {
        try {
            List<QueryDto> queries = objectMapper.readValue(
                    rule.getRuleJson(),
                    new TypeReference<List<QueryDto>>() {}
            );

            for (QueryDto query : queries) {
                boolean result = evaluateQuery(userId, query);
                if (!result) return false;
            }
            return true;

        } catch (JsonProcessingException e) {
            return false;
        }
    }

    private boolean evaluateQuery(UUID userId, QueryDto query) {
        boolean result = switch (query.getQuery()) {
            case "USER_OF" -> recommendationsRepository.hasProductType(userId, query.getArguments().get(0));
            case "ACTIVE_USER_OF" -> recommendationsRepository.hasActiveProductType(userId, query.getArguments().get(0));
            case "TRANSACTION_SUM_COMPARE" -> {
                String productType = query.getArguments().get(0);
                String txType = query.getArguments().get(1);
                String operator = query.getArguments().get(2);
                int constant = Integer.parseInt(query.getArguments().get(3));
                BigDecimal sum = recommendationsRepository.getTransactionSumByType(userId, productType, txType);
                yield compare(sum, operator, BigDecimal.valueOf(constant));
            }
            case "TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW" -> {
                String productType = query.getArguments().get(0);
                String operator = query.getArguments().get(1);
                BigDecimal deposit = recommendationsRepository.getDepositSumByType(userId, productType);
                BigDecimal withdraw = recommendationsRepository.getWithdrawalSumByType(userId, productType);
                yield compare(deposit, operator, withdraw);
            }
            default -> false;
        };

        return query.isNegate() ? !result : result;
    }

    private boolean compare(BigDecimal a, String operator, BigDecimal b) {
        return switch (operator) {
            case ">" -> a.compareTo(b) > 0;
            case "<" -> a.compareTo(b) < 0;
            case "=" -> a.compareTo(b) == 0;
            case ">=" -> a.compareTo(b) >= 0;
            case "<=" -> a.compareTo(b) <= 0;
            default -> false;
        };
    }
}