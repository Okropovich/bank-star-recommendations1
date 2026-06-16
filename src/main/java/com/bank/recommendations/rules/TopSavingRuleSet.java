package com.bank.recommendations.rules;

import com.bank.recommendations.dto.ProductDto;
import com.bank.recommendations.repository.RecommendationsRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public class TopSavingRuleSet implements RecommendationRuleSet {

    private static final UUID PRODUCT_ID = UUID.fromString("59efc529-2fff-41af-baff-90ccd7402925");
    private final RecommendationsRepository repository;

    public TopSavingRuleSet(RecommendationsRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ProductDto> getRecommendation(UUID userId) {
        boolean hasDebit = repository.hasProductType(userId, "DEBIT");
        BigDecimal debitDeposits = repository.getDepositSumByType(userId, "DEBIT");
        BigDecimal savingDeposits = repository.getDepositSumByType(userId, "SAVING");
        BigDecimal debitWithdrawals = repository.getWithdrawalSumByType(userId, "DEBIT");

        boolean condition1 = debitDeposits.compareTo(BigDecimal.valueOf(50000)) >= 0 ||
                             savingDeposits.compareTo(BigDecimal.valueOf(50000)) >= 0;
        boolean condition2 = debitDeposits.compareTo(debitWithdrawals) > 0;

        if (hasDebit && condition1 && condition2) {
            return Optional.of(new ProductDto(
                    PRODUCT_ID,
                    "Top Saving",
                    "Откройте свою собственную «Копилку» с нашим банком!"
            ));
        }
        return Optional.empty();
    }
}