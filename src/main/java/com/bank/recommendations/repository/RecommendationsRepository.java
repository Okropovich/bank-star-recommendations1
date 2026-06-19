package com.bank.recommendations.repository;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

@Repository
public class RecommendationsRepository {

    private final JdbcTemplate jdbcTemplate;

    // Кеш для проверки наличия продукта у пользователя
    private final Cache<String, Boolean> hasProductCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofHours(1))
            .maximumSize(1000)
            .build();

    // Кеш для сумм транзакций
    private final Cache<String, BigDecimal> sumCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofHours(1))
            .maximumSize(1000)
            .build();

    public RecommendationsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Проверяет, есть ли у пользователя хотя бы одна транзакция
     * по продукту указанного типа
     */
    public boolean hasProductType(UUID userId, String productType) {
        String key = userId + "_" + productType;
        return hasProductCache.get(key, k -> {
            String sql = """
                    SELECT COUNT(*) > 0
                    FROM transactions t
                    JOIN products p ON t.product_id = p.id
                    WHERE t.user_id = ? AND p.type = ?
                    """;
            return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, userId, productType));
        });
    }

    /**
     * Проверяет, является ли пользователь активным пользователем продукта
     * (минимум 5 транзакций по продуктам данного типа)
     */
    public boolean hasActiveProductType(UUID userId, String productType) {
        String key = userId + "_active_" + productType;
        return hasProductCache.get(key, k -> {
            String sql = """
                    SELECT COUNT(*) >= 5
                    FROM transactions t
                    JOIN products p ON t.product_id = p.id
                    WHERE t.user_id = ? AND p.type = ?
                    """;
            return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, userId, productType));
        });
    }

    /**
     * Возвращает сумму всех пополнений (DEPOSIT) по продуктам указанного типа
     */
    public BigDecimal getDepositSumByType(UUID userId, String productType) {
        String key = userId + "_deposit_" + productType;
        return sumCache.get(key, k -> {
            String sql = """
                    SELECT COALESCE(SUM(t.amount), 0)
                    FROM transactions t
                    JOIN products p ON t.product_id = p.id
                    WHERE t.user_id = ? AND p.type = ? AND t.type = 'DEPOSIT'
                    """;
            return jdbcTemplate.queryForObject(sql, BigDecimal.class, userId, productType);
        });
    }

    /**
     * Возвращает сумму всех списаний (WITHDRAW) по продуктам указанного типа
     */
    public BigDecimal getWithdrawalSumByType(UUID userId, String productType) {
        String key = userId + "_withdraw_" + productType;
        return sumCache.get(key, k -> {
            String sql = """
                    SELECT COALESCE(SUM(t.amount), 0)
                    FROM transactions t
                    JOIN products p ON t.product_id = p.id
                    WHERE t.user_id = ? AND p.type = ? AND t.type = 'WITHDRAW'
                    """;
            return jdbcTemplate.queryForObject(sql, BigDecimal.class, userId, productType);
        });
    }

    /**
     * Возвращает сумму транзакций указанного типа по продуктам указанного типа
     * (обобщённый метод для TRANSACTION_SUM_COMPARE)
     */
    public BigDecimal getTransactionSumByType(UUID userId, String productType, String txType) {
        String key = userId + "_" + productType + "_" + txType;
        return sumCache.get(key, k -> {
            String sql = """
                    SELECT COALESCE(SUM(t.amount), 0)
                    FROM transactions t
                    JOIN products p ON t.product_id = p.id
                    WHERE t.user_id = ? AND p.type = ? AND t.type = ?
                    """;
            return jdbcTemplate.queryForObject(sql, BigDecimal.class, userId, productType, txType);
        });
    }

    /**
     * Возвращает сумму пополнений и списаний по продуктам указанного типа
     * (для TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW)
     */
    public DepositWithdrawPair getDepositWithdrawSumByType(UUID userId, String productType) {
        BigDecimal deposit = getDepositSumByType(userId, productType);
        BigDecimal withdraw = getWithdrawalSumByType(userId, productType);
        return new DepositWithdrawPair(deposit, withdraw);
    }

    /**
     * Вспомогательный класс для хранения пары сумм
     */
    public static class DepositWithdrawPair {
        private final BigDecimal deposit;
        private final BigDecimal withdraw;

        public DepositWithdrawPair(BigDecimal deposit, BigDecimal withdraw) {
            this.deposit = deposit;
            this.withdraw = withdraw;
        }

        public BigDecimal getDeposit() { return deposit; }
        public BigDecimal getWithdraw() { return withdraw; }
    }
    public void clearAllCaches() {
        hasProductCache.invalidateAll();
        sumCache.invalidateAll();
    }
}