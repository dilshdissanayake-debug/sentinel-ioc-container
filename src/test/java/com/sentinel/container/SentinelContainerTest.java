
package com.sentinel.container;

import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelInject;
import com.sentinel.exceptions.ConfigurationException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SentinelContainerTest {

    // Three-level dependency example

    @SentinelComponent
    static class SecurityService {

        String check() {
            return "Security verified";
        }
    }

    @SentinelComponent
    static class ToolService {

        private final SecurityService securityService;

        @SentinelInject
        ToolService(SecurityService securityService) {
            this.securityService = securityService;
        }

        String execute() {
            return securityService.check();
        }
    }

    @SentinelComponent
    static class SecureAgent {

        private final ToolService toolService;

        @SentinelInject
        SecureAgent(ToolService toolService) {
            this.toolService = toolService;
        }

        String run() {
            return toolService.execute();
        }
    }

    // Missing dependency example

    interface MissingService {
    }

    @SentinelComponent
    static class ComponentWithMissingDependency {

        @SentinelInject
        ComponentWithMissingDependency(
                MissingService missingService) {
        }
    }

    // Circular dependency example

    @SentinelComponent
    static class ComponentA {

        @SentinelInject
        ComponentA(ComponentB componentB) {
        }
    }

    @SentinelComponent
    static class ComponentB {

        @SentinelInject
        ComponentB(ComponentA componentA) {
        }
    }

    @Test
    void shouldInjectTransitiveDependencies() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(SecurityService.class);
        registry.register(ToolService.class);
        registry.register(SecureAgent.class);

        SentinelContainer container =
                new SentinelContainer(registry);

        SecureAgent agent =
                container.getComponent(SecureAgent.class);

        assertNotNull(agent);

        assertEquals(
                "Security verified",
                agent.run()
        );

        assertEquals(3, container.getManagedInstanceCount());
    }

    @Test
    void shouldReuseSingletonInstances() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(SecurityService.class);

        SentinelContainer container =
                new SentinelContainer(registry);

        SecurityService first =
                container.getComponent(SecurityService.class);

        SecurityService second =
                container.getComponent(SecurityService.class);

        assertSame(first, second);
    }

    @Test
    void shouldReportMissingDependency() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(
                ComponentWithMissingDependency.class
        );

        SentinelContainer container =
                new SentinelContainer(registry);

        assertThrows(
                ConfigurationException.class,
                () -> container.getComponent(
                        ComponentWithMissingDependency.class
                )
        );
    }

    @Test
    void shouldDetectCircularDependency() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(ComponentA.class);
        registry.register(ComponentB.class);

        SentinelContainer container =
                new SentinelContainer(registry);

        ConfigurationException exception = assertThrows(
                ConfigurationException.class,
                () -> container.getComponent(ComponentA.class)
        );

        assertTrue(
                exception.getMessage().contains(
                        "Circular dependency detected"
                )
        );
    }
}
