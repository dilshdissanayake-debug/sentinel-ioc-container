package com.sentinel.container;

import com.sentinel.annotations.SentinelInject;
import com.sentinel.annotations.SentinelRequires;
import com.sentinel.exceptions.ComponentInstantiationException;
import com.sentinel.exceptions.ConfigurationException;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.util.*;

public class SentinelContainer {

    private final ComponentRegistry registry;
    private final ReflectionEngine reflectionEngine;
    private final NfrSelector nfrSelector;
    private final Map<Class<?>, Object> instances = new HashMap<>();

    public SentinelContainer(ComponentRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "Registry cannot be null");
        this.reflectionEngine = new ReflectionEngine(registry);
        this.nfrSelector = new NfrSelector();
    }

    public <T> T getComponent(Class<T> componentType) {
        Objects.requireNonNull(componentType, "Component type cannot be null");

        Object instance = resolve(
                componentType,
                SecurityLevel.LOW,
                PerformanceLevel.MEDIUM,
                new LinkedHashSet<>()
        );

        return componentType.cast(instance);
    }
    public <T> T getComponent(
            Class<T> componentType,
            SecurityLevel requiredSecurity,
            PerformanceLevel requiredPerformance) {

        Objects.requireNonNull(componentType, "Component type cannot be null");
        Objects.requireNonNull(requiredSecurity, "Security level cannot be null");
        Objects.requireNonNull(requiredPerformance, "Performance level cannot be null");

        Object instance = resolve(
                componentType,
                requiredSecurity,
                requiredPerformance,
                new LinkedHashSet<>()
        );

        return componentType.cast(instance);
    }

    private Object resolve(
            Class<?> dependencyType,
            SecurityLevel requiredSecurity,
            PerformanceLevel requiredPerformance,
            LinkedHashSet<Class<?>> resolutionPath) {

        List<Class<?>> candidates = registry.getImplementations(dependencyType);

        Class<?> implementation = nfrSelector.select(
                dependencyType,
                candidates,
                requiredSecurity,
                requiredPerformance
        );

        if (instances.containsKey(implementation)) {
            return instances.get(implementation);
        }

        if (resolutionPath.contains(implementation)) {
            List<String> chain = new ArrayList<>();
            for (Class<?> item : resolutionPath) {
                chain.add(item.getSimpleName());
            }
            chain.add(implementation.getSimpleName());

            throw new ConfigurationException(
                    "Circular dependency detected: " + String.join(" -> ", chain));
        }

        resolutionPath.add(implementation);

        try {
            Constructor<?> constructor = selectConstructor(implementation);
            Parameter[] parameters = constructor.getParameters();
            Object[] dependencies = new Object[parameters.length];

            for (int i = 0; i < parameters.length; i++) {
                SentinelRequires requirements =
                        parameters[i].getAnnotation(SentinelRequires.class);

                SecurityLevel security = requirements == null
                        ? SecurityLevel.LOW : requirements.security();

                PerformanceLevel performance = requirements == null
                        ? PerformanceLevel.MEDIUM : requirements.performance();

                dependencies[i] = resolve(
                        parameters[i].getType(),
                        security,
                        performance,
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
            resolutionPath.remove(implementation);
        }
    }

    private Constructor<?> selectConstructor(Class<?> componentClass) {
        Constructor<?> selected = null;

        for (Constructor<?> constructor : componentClass.getDeclaredConstructors()) {
            if (constructor.isAnnotationPresent(SentinelInject.class)) {
                if (selected != null) {
                    throw new ConfigurationException(
                            "Multiple @SentinelInject constructors found in: "
                                    + componentClass.getName());
                }
                selected = constructor;
            }
        }

        if (selected != null) {
            return selected;
        }

        try {
            return componentClass.getDeclaredConstructor();
        } catch (NoSuchMethodException exception) {
            throw new ComponentInstantiationException(
                    "No default constructor or @SentinelInject constructor found in: "
                            + componentClass.getName(),
                    exception
            );
        }
    }

    public int getManagedInstanceCount() {
        return instances.size();
    }
}