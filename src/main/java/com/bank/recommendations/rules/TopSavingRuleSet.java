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
                    "Откройте свою собственную «Копилку» с нашим банком! «Копилка» — это уникальный банковский инструмент, который поможет вам легко и удобно накапливать деньги на важные цели. Больше никаких забытых чеков и потерянных квитанций — всё под контролем! Преимущества «Копилки»: Накопление средств на конкретные цели. Установите лимит и срок накопления, и банк будет автоматически переводить определенную сумму на ваш счет. Прозрачность и контроль. Отслеживайте свои доходы и расходы, контролируйте процесс накопления и корректируйте стратегию при необходимости. Безопасность и надежность. Ваши средства находятся под защитой банка, а доступ к ним возможен только через мобильное приложение или интернет-банкинг. Начните использовать «Копилку» уже сегодня и станьте ближе к своим финансовым целям!"
            ));
        }
        return Optional.empty();
    }
}