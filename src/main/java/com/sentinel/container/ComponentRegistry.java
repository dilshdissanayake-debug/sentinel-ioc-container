package com.sentinel.container;

import com.sentinel.annotations.SentinelComponent;

import java.util.*;

public class ComponentRegistry {

    private final Set<Class<?>> components =
            new LinkedHashSet<>();

    public void register(Class<?> componentClass) {

        if (componentClass == null) {
            throw new IllegalArgumentException(
                    "Component class cannot be null."
            );
        }

        if (!componentClass.isAnnotationPresent(
                SentinelComponent.class)) {

            throw new IllegalArgumentException(
                    componentClass.getName()
                            + " is not annotated with @SentinelComponent."
            );
        }

        if (!components.add(componentClass)) {
            throw new IllegalStateException(
                    "Component already registered: "
                            + componentClass.getName()
            );
        }

        System.out.println(
                "[SENTINEL] Registered: "
                        + componentClass.getSimpleName()
        );
    }

    public List<Class<?>> getComponents() {

        return Collections.unmodifiableList(
                new ArrayList<>(components)
        );
    }

    public List<Class<?>> getImplementations(
            Class<?> dependencyType) {

        List<Class<?>> implementations = new ArrayList<>();

        for (Class<?> component : components) {

            if (dependencyType.isAssignableFrom(component)) {
                implementations.add(component);
            }
        }

        return implementations;
    }

    public boolean contains(Class<?> componentClass) {
        return components.contains(componentClass);
    }

    public int size() {
        return components.size();
    }
}