package com.bank.recommendations.service;

import com.bank.recommendations.dto.RecommendationResponse;

import java.util.UUID;

public interface RecommendationService {
    RecommendationResponse getRecommendations(UUID userId);
}