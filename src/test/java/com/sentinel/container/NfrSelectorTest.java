package com.sentinel.container;

import com.sentinel.annotations.SentinelCapability;
import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelPrimary;
import com.sentinel.exceptions.ConfigurationException;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NfrSelectorTest {

    interface FileService {
        String name();
    }

    @SentinelComponent
    @SentinelCapability(
            security = SecurityLevel.LOW,
            performance = PerformanceLevel.HIGH
    )
    static class FastFileService implements FileService {
        public String name() {
            return "Fast";
        }
    }

    @SentinelComponent
    @SentinelCapability(
            security = SecurityLevel.HIGH,
            performance = PerformanceLevel.MEDIUM
    )
    static class SecureFileService implements FileService {
        public String name() {
            return "Secure";
        }
    }

    @SentinelComponent(priority = 10)
    @SentinelCapability(
            security = SecurityLevel.HIGH,
            performance = PerformanceLevel.HIGH
    )
    static class HighPriorityFileService implements FileService {
        public String name() {
            return "High priority";
        }
    }

    @SentinelComponent
    @SentinelCapability(
            security = SecurityLevel.HIGH,
            performance = PerformanceLevel.HIGH
    )
    @SentinelPrimary
    static class PrimaryFileService implements FileService {
        public String name() {
            return "Primary";
        }
    }

    @SentinelComponent
    @SentinelCapability(
            security = SecurityLevel.HIGH,
            performance = PerformanceLevel.HIGH
    )
    static class AnotherSecureService implements FileService {
        public String name() {
            return "Another";
        }
    }

    private final NfrSelector selector = new NfrSelector();

    @Test
    void shouldSelectImplementationThatMeetsRequirements() {
        Class<?> selected = selector.select(
                FileService.class,
                List.of(FastFileService.class, SecureFileService.class),
                SecurityLevel.HIGH,
                PerformanceLevel.MEDIUM
        );

        assertEquals(SecureFileService.class, selected);
    }

    @Test
    void shouldSelectHighestPriorityWhenNoPrimaryExists() {
        Class<?> selected = selector.select(
                FileService.class,
                List.of(SecureFileService.class, HighPriorityFileService.class),
                SecurityLevel.HIGH,
                PerformanceLevel.MEDIUM
        );

        assertEquals(HighPriorityFileService.class, selected);
    }

    @Test
    void shouldPreferPrimaryAmongEligibleImplementations() {
        Class<?> selected = selector.select(
                FileService.class,
                List.of(HighPriorityFileService.class, PrimaryFileService.class),
                SecurityLevel.HIGH,
                PerformanceLevel.HIGH
        );

        assertEquals(PrimaryFileService.class, selected);
    }

    @Test
    void shouldFailWhenNoImplementationMeetsRequirements() {
        assertThrows(ConfigurationException.class, () ->
                selector.select(
                        FileService.class,
                        List.of(FastFileService.class, SecureFileService.class),
                        SecurityLevel.CRITICAL,
                        PerformanceLevel.HIGH
                )
        );
    }

    @Test
    void shouldFailWhenSelectionIsAmbiguous() {
        assertThrows(ConfigurationException.class, () ->
                selector.select(
                        FileService.class,
                        List.of(SecureFileService.class, AnotherSecureService.class),
                        SecurityLevel.HIGH,
                        PerformanceLevel.MEDIUM
                )
        );
    }
}