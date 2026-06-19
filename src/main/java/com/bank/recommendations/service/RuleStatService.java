package com.bank.recommendations.service;

import com.bank.recommendations.dto.RuleStatDto;
import com.bank.recommendations.model.RuleEntity;
import com.bank.recommendations.model.RuleStatEntity;
import com.bank.recommendations.repository.RuleRepository;
import com.bank.recommendations.repository.RuleStatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RuleStatService {

    private final RuleStatRepository ruleStatRepository;
    private final RuleRepository ruleRepository;

    public RuleStatService(RuleStatRepository ruleStatRepository, RuleRepository ruleRepository) {
        this.ruleStatRepository = ruleStatRepository;
        this.ruleRepository = ruleRepository;
    }

    @Transactional
    public void incrementStat(UUID ruleId) {
        RuleStatEntity stat = ruleStatRepository.findByRuleId(ruleId)
                .orElseGet(() -> {
                    RuleEntity rule = ruleRepository.findById(ruleId)
                            .orElseThrow(() -> new RuntimeException("Rule not found: " + ruleId));
                    return new RuleStatEntity(rule);
                });
        stat.incrementCount();
        ruleStatRepository.save(stat);
    }

    public List<RuleStatDto> getAllStats() {
        List<RuleEntity> allRules = ruleRepository.findAll();

        return allRules.stream()
                .map(rule -> {
                    long count = ruleStatRepository.findByRuleId(rule.getId())
                            .map(RuleStatEntity::getCount)
                            .orElse(0L);
                    return new RuleStatDto(rule.getId(), count);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteStatByRuleId(UUID ruleId) {
        ruleStatRepository.deleteByRuleId(ruleId);
    }
}