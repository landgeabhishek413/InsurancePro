package com.example.miniproject.entity;

public enum UserRole {
    AGENT("Agent"),
    CUSTOMER("Customer");
    
    private final String displayName;
    
    UserRole(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
