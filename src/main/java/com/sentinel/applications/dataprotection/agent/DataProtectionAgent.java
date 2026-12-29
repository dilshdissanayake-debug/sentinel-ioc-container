package com.sentinel.applications.dataprotection.agent;

import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelInject;
import com.sentinel.annotations.SentinelRequires;
import com.sentinel.applications.dataprotection.processor.DataProcessor;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

@SentinelComponent
public class DataProtectionAgent {

    private final DataProcessor dataProcessor;

    @SentinelInject
    public DataProtectionAgent(
            @SentinelRequires(
                    security = SecurityLevel.HIGH,
                    performance = PerformanceLevel.MEDIUM
            )
            DataProcessor dataProcessor) {

        this.dataProcessor = dataProcessor;
    }

    public String protectPersonalData(String personalData) {
        return dataProcessor.process(personalData);
    }
}