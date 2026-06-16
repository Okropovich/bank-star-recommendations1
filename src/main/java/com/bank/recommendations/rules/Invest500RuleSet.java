package com.bank.recommendations.rules;

import com.bank.recommendations.dto.ProductDto;
import com.bank.recommendations.repository.RecommendationsRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public class Invest500RuleSet implements RecommendationRuleSet {

    private static final UUID PRODUCT_ID = UUID.fromString("147f6a0f-3b91-413b-ab99-87f081d60d5a");
    private final RecommendationsRepository repository;

    public Invest500RuleSet(RecommendationsRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ProductDto> getRecommendation(UUID userId) {
        boolean hasDebit = repository.hasProductType(userId, "DEBIT");
        boolean hasInvest = repository.hasProductType(userId, "INVEST");
        BigDecimal savingDeposits = repository.getDepositSumByType(userId, "SAVING");

        if (hasDebit && !hasInvest && savingDeposits.compareTo(BigDecimal.valueOf(1000)) > 0) {
            return Optional.of(new ProductDto(
                    PRODUCT_ID,
                    "Invest 500",
                    "Откройте свой путь к успеху с индивидуальным инвестиционным счетом (ИИС) от нашего банка!"
            ));
        }
        return Optional.empty();
    }
}