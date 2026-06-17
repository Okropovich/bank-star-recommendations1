package com.bank.recommendations.controller;

import com.bank.recommendations.dto.RuleRequest;
import com.bank.recommendations.model.RuleEntity;
import com.bank.recommendations.service.RuleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/rule")
public class RuleController {

    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @PostMapping
    public ResponseEntity<RuleEntity> createRule(@RequestBody RuleRequest request) {
        RuleEntity saved = ruleService.saveRule(request);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<Map<String, List<RuleEntity>>> getAllRules() {
        Map<String, List<RuleEntity>> response = new HashMap<>();
        response.put("data", ruleService.getAllRules());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable UUID id) {
        ruleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }
}