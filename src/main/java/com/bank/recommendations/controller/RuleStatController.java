package com.bank.recommendations.controller;

import com.bank.recommendations.dto.RuleStatDto;
import com.bank.recommendations.dto.RuleStatsResponse;
import com.bank.recommendations.service.RuleStatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/rule")
public class RuleStatController {

    private final RuleStatService ruleStatService;

    public RuleStatController(RuleStatService ruleStatService) {
        this.ruleStatService = ruleStatService;
    }

    @GetMapping("/stats")
    public ResponseEntity<RuleStatsResponse> getStats() {
        List<RuleStatDto> stats = ruleStatService.getAllStats();
        return ResponseEntity.ok(new RuleStatsResponse(stats));
    }
}