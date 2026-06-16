package com.bank.recommendations.dto;

import java.util.List;
import java.util.UUID;

public class RecommendationResponse {
    private UUID userId;
    private List<ProductDto> recommendations;

    public RecommendationResponse(UUID userId, List<ProductDto> recommendations) {
        this.userId = userId;
        this.recommendations = recommendations;
    }

    public UUID getUserId() {
        return userId;
    }

    public List<ProductDto> getRecommendations() {
        return recommendations;
    }
}