package com.bank.recommendations.repository;

import com.bank.recommendations.model.RuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RuleRepository extends JpaRepository<RuleEntity, UUID> {
}