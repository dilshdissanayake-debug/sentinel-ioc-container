
package com.sentinel.applications.gateway.config;

import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelInject;
import com.sentinel.container.ComponentRegistry;
import com.sentinel.container.SentinelContainer;

public class DependencyInjectionDemo {

    @SentinelComponent
    public static class SecurityService {

        public String check() {
            return "Security verification completed";
        }
    }

    @SentinelComponent
    public static class ToolService {

        private final SecurityService securityService;

        @SentinelInject
        public ToolService(SecurityService securityService) {
            this.securityService = securityService;
        }

        public String execute() {
            return securityService.check()
                    + " -> Tool executed";
        }
    }

    @SentinelComponent
    public static class SecureAgent {

        private final ToolService toolService;

        @SentinelInject
        public SecureAgent(ToolService toolService) {
            this.toolService = toolService;
        }

        public String run() {
            return toolService.execute();
        }
    }

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println(" SENTINEL - DEPENDENCY INJECTION");
        System.out.println("==================================");

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(SecurityService.class);
        registry.register(ToolService.class);
        registry.register(SecureAgent.class);

        SentinelContainer container = new SentinelContainer(registry);

        System.out.println("\nRequesting only SecureAgent...");

        SecureAgent agent =
                container.getComponent(SecureAgent.class);

        System.out.println("\nExecution result:");
        System.out.println(agent.run());

        System.out.println("\nAutomatically managed components:");
        System.out.println(container.getManagedInstanceCount());

        System.out.println("\nDependency injection completed.");
    }
}
