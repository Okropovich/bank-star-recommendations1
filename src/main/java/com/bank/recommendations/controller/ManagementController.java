package com.bank.recommendations.controller;

import com.bank.recommendations.dto.ServiceInfoResponse;
import com.bank.recommendations.service.CacheService;
import com.bank.recommendations.service.RuleStatService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/management")
public class ManagementController {

    private final CacheService cacheService;
    private final String serviceName;
    private final String serviceVersion;

    public ManagementController(CacheService cacheService,
                                @Value("${spring.application.name:recommendations-service}") String serviceName,
                                @Value("${info.build.version:1.0-SNAPSHOT}") String serviceVersion) {
        this.cacheService = cacheService;
        this.serviceName = serviceName;
        this.serviceVersion = serviceVersion;
    }

    @GetMapping("/info")
    public ResponseEntity<ServiceInfoResponse> getInfo() {
        return ResponseEntity.ok(new ServiceInfoResponse(serviceName, serviceVersion));
    }

    @PostMapping("/clear-caches")
    public ResponseEntity<Void> clearCaches() {
        cacheService.clearAllCaches();
        return ResponseEntity.ok().build();
    }
}