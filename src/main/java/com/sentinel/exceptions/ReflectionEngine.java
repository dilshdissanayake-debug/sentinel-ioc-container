
package com.sentinel.container;

import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelInject;
import com.sentinel.exceptions.ComponentInstantiationException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

public class ReflectionEngine {

    private final ComponentRegistry registry;

    public ReflectionEngine(ComponentRegistry registry) {
        this.registry = registry;
    }

    public <T> T instantiate(
            Class<T> componentClass,
            Object... dependencies) {

        if (!registry.contains(componentClass)) {
            throw new ComponentInstantiationException(
                    "Component is not registered: "
                            + componentClass.getName()
            );
        }

        if (!componentClass.isAnnotationPresent(
                SentinelComponent.class)) {
            throw new ComponentInstantiationException(
                    "Class is not a SENTINEL component: "
                            + componentClass.getName()
            );
        }

        if (componentClass.isInterface()
                || Modifier.isAbstract(
                componentClass.getModifiers())) {
            throw new ComponentInstantiationException(
                    "Cannot instantiate interface or abstract class: "
                            + componentClass.getName()
            );
        }

        try {
            Constructor<?>[] constructors =
                    componentClass.getDeclaredConstructors();

            Constructor<?> selectedConstructor = null;

            for (Constructor<?> constructor : constructors) {

                if (constructor.isAnnotationPresent(
                        SentinelInject.class)) {

                    if (selectedConstructor != null) {
                        throw new ComponentInstantiationException(
                                "Multiple @SentinelInject constructors in "
                                        + componentClass.getName()
                        );
                    }

                    selectedConstructor = constructor;
                }
            }

            if (selectedConstructor == null) {

                try {
                    selectedConstructor =
                            componentClass.getDeclaredConstructor();

                } catch (NoSuchMethodException exception) {

                    throw new ComponentInstantiationException(
                            "No default constructor found. "
                                    + "Use @SentinelInject for "
                                    + "parameterized constructors: "
                                    + componentClass.getName(),
                            exception
                    );
                }

                if (dependencies.length > 0) {
                    throw new ComponentInstantiationException(
                            "Dependencies supplied but no "
                                    + "@SentinelInject constructor found: "
                                    + componentClass.getName()
                    );
                }
            }

            Class<?>[] parameterTypes =
                    selectedConstructor.getParameterTypes();

            if (parameterTypes.length != dependencies.length) {
                throw new ComponentInstantiationException(
                        "Incorrect number of constructor dependencies for: "
                                + componentClass.getName()
                );
            }

            for (int i = 0; i < parameterTypes.length; i++) {

                if (dependencies[i] == null
                        || !parameterTypes[i].isInstance(dependencies[i])) {

                    throw new ComponentInstantiationException(
                            "Invalid dependency at constructor parameter "
                                    + i + " of "
                                    + componentClass.getName()
                    );
                }
            }

            selectedConstructor.setAccessible(true);

            @SuppressWarnings("unchecked")
            T instance = (T) selectedConstructor.newInstance(
                    dependencies
            );

            System.out.println(
                    "[SENTINEL] Instantiated: "
                            + componentClass.getSimpleName()
            );

            return instance;

        } catch (ComponentInstantiationException exception) {

            throw exception;

        } catch (ReflectiveOperationException
                 | IllegalArgumentException exception) {

            throw new ComponentInstantiationException(
                    "Failed to instantiate component: "
                            + componentClass.getName(),
                    exception
            );
        }
    }
}
