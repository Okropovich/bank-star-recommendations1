package com.bank.recommendations.dto;

import java.util.UUID;

public class ProductDto {
    private UUID id;
    private String name;
    private String text;

    public ProductDto(UUID id, String name, String text) {
        this.id = id;
        this.name = name;
        this.text = text;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getText() {
        return text;
    }
}