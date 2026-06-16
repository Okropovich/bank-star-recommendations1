package com.bank.recommendations.service;

import com.bank.recommendations.dto.ProductDto;
import com.bank.recommendations.dto.RecommendationResponse;
import com.bank.recommendations.rules.RecommendationRuleSet;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    private final List<RecommendationRuleSet> ruleSets;

    public RecommendationServiceImpl(List<RecommendationRuleSet> ruleSets) {
        this.ruleSets = ruleSets;
    }

    @Override
    public RecommendationResponse getRecommendations(UUID userId) {
        List<ProductDto> recommendations = new ArrayList<>();

        for (RecommendationRuleSet ruleSet : ruleSets) {
            ruleSet.getRecommendation(userId).ifPresent(recommendations::add);
        }

        return new RecommendationResponse(userId, recommendations);
    }
}