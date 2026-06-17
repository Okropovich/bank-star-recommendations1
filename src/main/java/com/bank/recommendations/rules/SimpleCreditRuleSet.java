package com.bank.recommendations.rules;

import com.bank.recommendations.dto.ProductDto;
import com.bank.recommendations.repository.RecommendationsRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public class SimpleCreditRuleSet implements RecommendationRuleSet {

    private static final UUID PRODUCT_ID = UUID.fromString("ab138afb-f3ba-4a93-b74f-0fcee86d447f");
    private final RecommendationsRepository repository;

    public SimpleCreditRuleSet(RecommendationsRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ProductDto> getRecommendation(UUID userId) {
        boolean hasCredit = repository.hasProductType(userId, "CREDIT");
        BigDecimal debitDeposits = repository.getDepositSumByType(userId, "DEBIT");
        BigDecimal debitWithdrawals = repository.getWithdrawalSumByType(userId, "DEBIT");

        boolean condition1 = debitDeposits.compareTo(debitWithdrawals) > 0;
        boolean condition2 = debitWithdrawals.compareTo(BigDecimal.valueOf(100000)) > 0;

        if (!hasCredit && condition1 && condition2) {
            return Optional.of(new ProductDto(
                    PRODUCT_ID,
                    "Простой кредит",
                    "Откройте мир выгодных кредитов с нами! Ищете способ быстро и без лишних хлопот получить нужную сумму? Тогда наш выгодный кредит — именно то, что вам нужно! Мы предлагаем низкие процентные ставки, гибкие условия и индивидуальный подход к каждому клиенту. Почему выбирают нас: Быстрое рассмотрение заявки. Мы ценим ваше время, поэтому процесс рассмотрения заявки занимает всего несколько часов. Удобное оформление. Подать заявку на кредит можно онлайн на нашем сайте или в мобильном приложении. Широкий выбор кредитных продуктов. Мы предлагаем кредиты на различные цели: покупку недвижимости, автомобиля, образование, лечение и многое другое. Не упустите возможность воспользоваться выгодными условиями кредитования от нашей компании!"
            ));
        }
        return Optional.empty();
    }
}