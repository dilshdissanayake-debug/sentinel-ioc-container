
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

        System.out.println("\n[SENTINEL] Starting NFR selection");
        System.out.println("[SENTINEL] Requested interface: "
                + dependencyType.getSimpleName());
        System.out.println("[SENTINEL] Required security: "
                + requiredSecurity);
        System.out.println("[SENTINEL] Required performance: "
                + requiredPerformance);

        if (candidates == null || candidates.isEmpty()) {
            throw new ConfigurationException(
                    "No implementation candidates found for: "
                            + dependencyType.getName());
        }

        List<Class<?>> eligible = new ArrayList<>();

        System.out.println("\n[SENTINEL] Evaluating candidates:");

        for (Class<?> candidate : candidates) {

            SentinelCapability capability =
                    candidate.getAnnotation(SentinelCapability.class);

            SecurityLevel security = capability == null
                    ? SecurityLevel.LOW : capability.security();

            PerformanceLevel performance = capability == null
                    ? PerformanceLevel.MEDIUM : capability.performance();

            boolean securitySatisfied =
                    security.ordinal() >= requiredSecurity.ordinal();

            boolean performanceSatisfied =
                    performance.ordinal() >= requiredPerformance.ordinal();

            System.out.println("\n  Component: "
                    + candidate.getSimpleName());

            System.out.println("  Security capability: " + security);
            System.out.println("  Performance capability: " + performance);

            if (securitySatisfied && performanceSatisfied) {

                eligible.add(candidate);

                System.out.println("  Result: ELIGIBLE");

            } else {

                System.out.println("  Result: REJECTED");

                if (!securitySatisfied) {
                    System.out.println(
                            "  Reason: Security requirement not satisfied.");
                }

                if (!performanceSatisfied) {
                    System.out.println(
                            "  Reason: Performance requirement not satisfied.");
                }
            }
        }

        if (eligible.isEmpty()) {
            throw new ConfigurationException(
                    "No implementation of " + dependencyType.getName()
                            + " satisfies security=" + requiredSecurity
                            + " and performance=" + requiredPerformance);
        }

        // An explicitly marked primary implementation wins
        // among eligible candidates.
        List<Class<?>> primaryCandidates = eligible.stream()
                .filter(candidate ->
                        candidate.isAnnotationPresent(SentinelPrimary.class))
                .toList();

        if (primaryCandidates.size() == 1) {
            return reportSelection(primaryCandidates.get(0));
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
            return reportSelection(highestPriorityCandidates.get(0));
        }

        throw new ConfigurationException(
                "Ambiguous implementations for " + dependencyType.getName()
                        + ". Multiple eligible candidates have priority "
                        + highestPriority);
    }

    private Class<?> reportSelection(Class<?> selected) {

        System.out.println("\n[SENTINEL] Selection completed.");
        System.out.println("[SENTINEL] Selected implementation: "
                + selected.getSimpleName());

        return selected;
    }
}
