package com.sentinel.container;

import com.sentinel.annotations.SentinelCapability;
import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelInject;
import com.sentinel.annotations.SentinelRequires;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NfrContainerIntegrationTest {

    interface FileService {
        String getServiceName();
    }

    @SentinelComponent
    @SentinelCapability(
            security = SecurityLevel.LOW,
            performance = PerformanceLevel.HIGH
    )
    static class FastFileService implements FileService {
        @Override
        public String getServiceName() {
            return "Fast implementation";
        }
    }

    @SentinelComponent
    @SentinelCapability(
            security = SecurityLevel.HIGH,
            performance = PerformanceLevel.MEDIUM
    )
    static class SecureFileService implements FileService {
        @Override
        public String getServiceName() {
            return "Secure implementation";
        }
    }

    @SentinelComponent
    static class FileAgent {

        private final FileService fileService;

        @SentinelInject
        FileAgent(
                @SentinelRequires(
                        security = SecurityLevel.HIGH,
                        performance = PerformanceLevel.MEDIUM
                )
                FileService fileService) {
            this.fileService = fileService;
        }

        String run() {
            return fileService.getServiceName();
        }
    }

    @Test
    void shouldInjectImplementationThatMeetsDeclaredRequirements() {
        ComponentRegistry registry = new ComponentRegistry();

        registry.register(FastFileService.class);
        registry.register(SecureFileService.class);
        registry.register(FileAgent.class);

        SentinelContainer container = new SentinelContainer(registry);

        FileAgent agent = container.getComponent(FileAgent.class);

        assertEquals("Secure implementation", agent.run());
    }
}