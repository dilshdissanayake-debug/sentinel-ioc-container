package com.sentinel.applications.gateway.tools;

import com.sentinel.annotations.SentinelCapability;
import com.sentinel.annotations.SentinelComponent;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

@SentinelComponent
@SentinelCapability(
        security = SecurityLevel.LOW,
        performance = PerformanceLevel.HIGH
)
public class StandardToolService implements ToolService {

    @Override
    public String execute(String input) {
        return "Standard tool processed: " + input;
    }
}