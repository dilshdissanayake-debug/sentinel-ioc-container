
package com.sentinel.container;

import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelInject;
import com.sentinel.exceptions.ComponentInstantiationException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReflectionEngineTest {

    @SentinelComponent
    static class SimpleComponent {
        String getMessage() {
            return "SENTINEL is working!";
        }
    }

    @SentinelComponent
    static class ConstructorComponent {

        private final String message;

        @SentinelInject
        ConstructorComponent(String message) {
            this.message = message;
        }

        String getMessage() {
            return message;
        }
    }

    @SentinelComponent
    static class MissingConstructorComponent {

        MissingConstructorComponent(String value) {
        }
    }

    @Test
    void shouldInstantiateComponent() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(SimpleComponent.class);

        ReflectionEngine engine =
                new ReflectionEngine(registry);

        SimpleComponent component =
                engine.instantiate(SimpleComponent.class);

        assertNotNull(component);

        assertEquals(
                "SENTINEL is working!",
                component.getMessage()
        );
    }

    @Test
    void shouldInstantiateUsingAnnotatedConstructor() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(ConstructorComponent.class);

        ReflectionEngine engine =
                new ReflectionEngine(registry);

        ConstructorComponent component =
                engine.instantiate(
                        ConstructorComponent.class,
                        "Reflection injection successful"
                );

        assertEquals(
                "Reflection injection successful",
                component.getMessage()
        );
    }

    @Test
    void shouldRejectUnregisteredComponent() {

        ComponentRegistry registry = new ComponentRegistry();

        ReflectionEngine engine =
                new ReflectionEngine(registry);

        assertThrows(
                ComponentInstantiationException.class,
                () -> engine.instantiate(SimpleComponent.class)
        );
    }

    @Test
    void shouldRejectMissingConstructor() {

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(MissingConstructorComponent.class);

        ReflectionEngine engine =
                new ReflectionEngine(registry);

        assertThrows(
                ComponentInstantiationException.class,
                () -> engine.instantiate(
                        MissingConstructorComponent.class
                )
        );
    }
}
