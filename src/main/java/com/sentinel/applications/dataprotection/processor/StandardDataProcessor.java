package com.sentinel.applications.dataprotection.processor;

import com.sentinel.annotations.SentinelCapability;
import com.sentinel.annotations.SentinelComponent;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

@SentinelComponent
@SentinelCapability(
        security = SecurityLevel.LOW,
        performance = PerformanceLevel.HIGH
)
public class StandardDataProcessor implements DataProcessor {

    @Override
    public String process(String personalData) {
        return "Standard processing: " + personalData;
    }
}