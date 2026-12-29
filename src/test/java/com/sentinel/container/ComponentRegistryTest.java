package com.sentinel.container;

import com.sentinel.annotations.SentinelComponent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComponentRegistryTest {

    interface FileService {
    }

    @SentinelComponent
    static class SecureFileService implements FileService {
    }

    @SentinelComponent
    static class StandardFileService implements FileService {
    }

    static class InvalidComponent {
    }

    @Test
    void shouldRegisterComponent() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(SecureFileService.class);

        assertEquals(1, registry.size());
    }

    @Test
    void shouldFindImplementations() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(SecureFileService.class);
        registry.register(StandardFileService.class);

        assertEquals(
                2,
                registry.getImplementations(FileService.class).size()
        );
    }

    @Test
    void shouldRejectUnannotatedClass() {

        ComponentRegistry registry = new ComponentRegistry();

        assertThrows(
                IllegalArgumentException.class,
                () -> registry.register(InvalidComponent.class)
        );
    }

    @Test
    void shouldRejectDuplicateRegistration() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(SecureFileService.class);

        assertThrows(
                IllegalStateException.class,
                () -> registry.register(SecureFileService.class)
        );
    }
}