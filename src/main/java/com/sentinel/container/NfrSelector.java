package com.sentinel.container;

import com.sentinel.annotations.SentinelCapability;
import com.sentinel.annotations.SentinelComponent;
import com.sentinel.annotations.SentinelPrimary;
import com.sentinel.exceptions.ConfigurationException;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

import java.util.ArrayList;
import java.util.List;

public class NfrSelector {

    public Class<?> select(
            Class<?> dependencyType,
            List<Class<?>> candidates,
            SecurityLevel requiredSecurity,
            PerformanceLevel requiredPerformance) {

        if (candidates == null || candidates.isEmpty()) {
            throw new ConfigurationException(
                    "No implementation candidates found for: "
                            + dependencyType.getName());
        }

        List<Class<?>> eligible = new ArrayList<>();

        for (Class<?> candidate : candidates) {
            SentinelCapability capability =
                    candidate.getAnnotation(SentinelCapability.class);

            // Components without an explicit capability use conservative defaults.
            SecurityLevel security = capability == null
                    ? SecurityLevel.LOW : capability.security();

            PerformanceLevel performance = capability == null
                    ? PerformanceLevel.MEDIUM : capability.performance();

            if (security.ordinal() >= requiredSecurity.ordinal()
                    && performance.ordinal() >= requiredPerformance.ordinal()) {
                eligible.add(candidate);
            }
        }

        if (eligible.isEmpty()) {
            throw new ConfigurationException(
                    "No implementation of " + dependencyType.getName()
                            + " satisfies security=" + requiredSecurity
                            + " and performance=" + requiredPerformance);
        }

        // An explicitly marked primary implementation wins among eligible candidates.
        List<Class<?>> primaryCandidates = eligible.stream()
                .filter(candidate ->
                        candidate.isAnnotationPresent(SentinelPrimary.class))
                .toList();

        if (primaryCandidates.size() == 1) {
            return primaryCandidates.get(0);
        }

        if (primaryCandidates.size() > 1) {
            throw new ConfigurationException(
                    "Multiple eligible primary implementations found for: "
                            + dependencyType.getName());
        }

        // Otherwise, use the highest @SentinelComponent priority.
        int highestPriority = eligible.stream()
                .mapToInt(candidate -> {
                    SentinelComponent annotation =
                            candidate.getAnnotation(SentinelComponent.class);
                    return annotation == null ? 0 : annotation.priority();
                })
                .max()
                .orElse(0);

        List<Class<?>> highestPriorityCandidates = eligible.stream()
                .filter(candidate -> {
                    SentinelComponent annotation =
                            candidate.getAnnotation(SentinelComponent.class);
                    int priority = annotation == null ? 0 : annotation.priority();
                    return priority == highestPriority;
                })
                .toList();

        if (highestPriorityCandidates.size() == 1) {
            return highestPriorityCandidates.get(0);
        }

        throw new ConfigurationException(
                "Ambiguous implementations for " + dependencyType.getName()
                        + ". Multiple eligible candidates have priority "
                        + highestPriority);
    }
}