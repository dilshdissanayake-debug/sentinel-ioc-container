package com.sentinel.applications.gateway.config;

import com.sentinel.applications.gateway.agent.AiAgent;
import com.sentinel.applications.gateway.tools.SecureToolService;
import com.sentinel.applications.gateway.tools.StandardToolService;
import com.sentinel.container.ComponentRegistry;
import com.sentinel.container.SentinelContainer;

public class GatewayApplication {

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println(" SENTINEL - SECURE AI TOOL GATEWAY");
        System.out.println("==================================");

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(StandardToolService.class);
        registry.register(SecureToolService.class);
        registry.register(AiAgent.class);

        SentinelContainer container = new SentinelContainer(registry);

        AiAgent agent = container.getComponent(AiAgent.class);

        String result = agent.processRequest(
                "Read confidential customer information"
        );

        System.out.println("\nAI Agent Request:");
        System.out.println("Read confidential customer information");

        System.out.println("\nSelected Tool Result:");
        System.out.println(result);

        System.out.println("\nManaged Components:");
        System.out.println(container.getManagedInstanceCount());

        System.out.println("\nGateway execution completed.");
    }
}