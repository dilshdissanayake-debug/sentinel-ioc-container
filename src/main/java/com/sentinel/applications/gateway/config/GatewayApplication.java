
package com.sentinel.applications.gateway.config;

import com.sentinel.applications.gateway.tools.ToolService;
import com.sentinel.applications.gateway.tools.SecureToolService;
import com.sentinel.applications.gateway.tools.StandardToolService;
import com.sentinel.container.ComponentRegistry;
import com.sentinel.container.SentinelContainer;
import com.sentinel.exceptions.ConfigurationException;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

public class GatewayApplication {

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println(" SENTINEL - NFR SELECTION DEMO");
        System.out.println("==================================");

        // 1. Register available implementations
        ComponentRegistry registry = new ComponentRegistry();

        registry.register(StandardToolService.class);
        registry.register(SecureToolService.class);

        SentinelContainer container = new SentinelContainer(registry);

        // 2. Client specifies its requirements
        SecurityLevel requiredSecurity = SecurityLevel.HIGH;
        PerformanceLevel requiredPerformance = PerformanceLevel.HIGH;

        System.out.println("\nClient Requirements:");
        System.out.println("Interface: ToolService");
        System.out.println("Security: " + requiredSecurity);
        System.out.println("Performance: " + requiredPerformance);

        // 3. Ask SENTINEL for a suitable implementation
        try {
            ToolService tool = container.getComponent(
                    ToolService.class,
                    requiredSecurity,
                    requiredPerformance
            );

            System.out.println("\nSENTINEL Selection:");
            System.out.println("Selected: " + tool.getClass().getSimpleName());

            String result = tool.execute(
                    "Read confidential customer information"
            );

            System.out.println("\nExecution Result:");
            System.out.println(result);

        } catch (ConfigurationException exception) {

            System.out.println("\nSENTINEL Selection Failed:");
            System.out.println(exception.getMessage());
        }

        System.out.println("\nManaged Components: "
                + container.getManagedInstanceCount());

        System.out.println("\nDemonstration completed.");
    }
}
