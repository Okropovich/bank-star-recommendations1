package com.bank.recommendations.dto;

public class ServiceInfoResponse {

    private String name;
    private String version;

    public ServiceInfoResponse(String name, String version) {
        this.name = name;
        this.version = version;
    }

    public String getName() { return name; }
    public String getVersion() { return version; }
}