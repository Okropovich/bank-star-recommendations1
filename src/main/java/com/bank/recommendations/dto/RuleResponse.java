package com.bank.recommendations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;

public class RuleResponse {

    private UUID id;

    @JsonProperty("product_name")
    private String productName;

    @JsonProperty("product_id")
    private UUID productId;

    @JsonProperty("product_text")
    private String productText;

    @JsonProperty("rule")
    private List<QueryDto> rule;

    public RuleResponse(UUID id, String productName, UUID productId, String productText, List<QueryDto> rule) {
        this.id = id;
        this.productName = productName;
        this.productId = productId;
        this.productText = productText;
        this.rule = rule;
    }

    public UUID getId() { return id; }
    public String getProductName() { return productName; }
    public UUID getProductId() { return productId; }
    public String getProductText() { return productText; }
    public List<QueryDto> getRule() { return rule; }
}