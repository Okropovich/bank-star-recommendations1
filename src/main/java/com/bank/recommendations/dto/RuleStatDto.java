package com.bank.recommendations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public class RuleStatDto {

    @JsonProperty("rule_id")
    private UUID ruleId;

    @JsonProperty("count")
    private long count;

    public RuleStatDto(UUID ruleId, long count) {
        this.ruleId = ruleId;
        this.count = count;
    }

    public UUID getRuleId() { return ruleId; }
    public long getCount() { return count; }
}