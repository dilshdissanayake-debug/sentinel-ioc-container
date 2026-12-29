package com.sentinel.applications.gateway.agent;

import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelInject;
import com.sentinel.annotations.SentinelRequires;
import com.sentinel.applications.gateway.tools.ToolService;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

@SentinelComponent
public class AiAgent {

    private final ToolService toolService;

    @SentinelInject
    public AiAgent(
            @SentinelRequires(
                    security = SecurityLevel.HIGH,
                    performance = PerformanceLevel.MEDIUM
            )
            ToolService toolService) {
        this.toolService = toolService;
    }

    public String processRequest(String request) {
        return toolService.execute(request);
    }
}