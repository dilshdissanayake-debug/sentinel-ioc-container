
package com.sentinel.container;

import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelInject;
import com.sentinel.exceptions.ComponentInstantiationException;
import com.sentinel.exceptions.ConfigurationException;

import java.lang.reflect.Constructor;
import java.util.*;

public class SentinelContainer {

    private final ComponentRegistry registry;
    private final ReflectionEngine reflectionEngine;

    // Singleton instances managed by the container
    private final Map<Class<?>, Object> instances =
            new HashMap<>();

    public SentinelContainer(ComponentRegistry registry) {

        this.registry = Objects.requireNonNull(
                registry,
                "ComponentRegistry cannot be null."
        );

        this.reflectionEngine = new ReflectionEngine(registry);
    }

    // Main client API
    public <T> T getComponent(Class<T> componentType) {

        Objects.requireNonNull(
                componentType,
                "Requested component type cannot be null."
        );

        Object instance = resolve(
                componentType,
                new LinkedHashSet<>()
        );

        return componentType.cast(instance);
    }

    private Object resolve(
            Class<?> dependencyType,
            LinkedHashSet<Class<?>> resolutionPath) {

        // Find all registered implementations
        List<Class<?>> candidates =
                registry.getImplementations(dependencyType);

        if (candidates.isEmpty()) {
            throw new ConfigurationException(
                    "No registered implementation found for: "
                            + dependencyType.getName()
            );
        }

        // Step 6 will implement intelligent selection.
        if (candidates.size() > 1) {
            throw new ConfigurationException(
                    "Multiple implementations found for "
                            + dependencyType.getName()
                            + ". Implementation selection "
                            + "will be handled by the NFR engine."
            );
        }

        Class<?> implementation = candidates.get(0);

        // Return existing singleton instance
        if (instances.containsKey(implementation)) {
            return instances.get(implementation);
        }

        // Detect circular dependencies
        if (resolutionPath.contains(implementation)) {

            List<String> cycle = new ArrayList<>();

            for (Class<?> item : resolutionPath) {
                cycle.add(item.getSimpleName());
            }

            cycle.add(implementation.getSimpleName());

            throw new ConfigurationException(
                    "Circular dependency detected: "
                            + String.join(" -> ", cycle)
            );
        }

        resolutionPath.add(implementation);

        try {

            Constructor<?> constructor =
                    selectConstructor(implementation);

            Class<?>[] parameterTypes =
                    constructor.getParameterTypes();

            Object[] dependencies =
                    new Object[parameterTypes.length];

            // Resolve every constructor dependency recursively
            for (int i = 0; i < parameterTypes.length; i++) {

                dependencies[i] = resolve(
                        parameterTypes[i],
                        resolutionPath
                );
            }

            Object instance = reflectionEngine.instantiate(
                    implementation,
                    dependencies
            );

            instances.put(implementation, instance);

            return instance;

        } finally {

            // Always remove the component from the current path
            resolutionPath.remove(implementation);
        }
    }

    private Constructor<?> selectConstructor(
            Class<?> componentClass) {

        Constructor<?> selected = null;

        for (Constructor<?> constructor :
                componentClass.getDeclaredConstructors()) {

            if (constructor.isAnnotationPresent(
                    SentinelInject.class)) {

                if (selected != null) {
                    throw new ConfigurationException(
                            "Multiple @SentinelInject constructors found in "
                                    + componentClass.getName()
                    );
                }

                selected = constructor;
            }
        }

        if (selected != null) {
            return selected;
        }

        // Without @SentinelInject, require a no-argument constructor
        try {
            return componentClass.getDeclaredConstructor();

        } catch (NoSuchMethodException exception) {

            throw new ComponentInstantiationException(
                    "No default constructor or "
                            + "@SentinelInject constructor found in "
                            + componentClass.getName(),
                    exception
            );
        }
    }

    public int getManagedInstanceCount() {
        return instances.size();
    }
}
