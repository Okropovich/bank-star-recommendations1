package com.bank.recommendations.repository;

import com.bank.recommendations.model.RuleStatEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

public interface RuleStatRepository extends JpaRepository<RuleStatEntity, UUID> {

    Optional<RuleStatEntity> findByRuleId(UUID ruleId);

    @Modifying
    @Transactional
    @Query("DELETE FROM RuleStatEntity rs WHERE rs.rule.id = :ruleId")
    void deleteByRuleId(@Param("ruleId") UUID ruleId);
}