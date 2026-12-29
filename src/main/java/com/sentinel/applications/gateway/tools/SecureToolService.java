package com.sentinel.applications.gateway.tools;

import com.sentinel.annotations.SentinelCapability;
import com.sentinel.annotations.SentinelComponent;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

@SentinelComponent(priority = 10)
@SentinelCapability(
        security = SecurityLevel.HIGH,
        performance = PerformanceLevel.MEDIUM
)
public class SecureToolService implements ToolService {

    @Override
    public String execute(String input) {
        return "Secure tool processed: " + input;
    }
}