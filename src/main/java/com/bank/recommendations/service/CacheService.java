package com.bank.recommendations.service;

import com.bank.recommendations.repository.RecommendationsRepository;
import org.springframework.stereotype.Service;

@Service
public class CacheService {

    private final RecommendationsRepository recommendationsRepository;

    public CacheService(RecommendationsRepository recommendationsRepository) {
        this.recommendationsRepository = recommendationsRepository;
    }

    public void clearAllCaches() {
        recommendationsRepository.clearAllCaches();
    }
}