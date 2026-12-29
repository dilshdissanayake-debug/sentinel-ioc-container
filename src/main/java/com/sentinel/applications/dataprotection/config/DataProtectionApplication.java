package com.sentinel.applications.dataprotection.config;

import com.sentinel.applications.dataprotection.agent.DataProtectionAgent;
import com.sentinel.applications.dataprotection.processor.PrivateDataProcessor;
import com.sentinel.applications.dataprotection.processor.StandardDataProcessor;
import com.sentinel.container.ComponentRegistry;
import com.sentinel.container.SentinelContainer;

public class DataProtectionApplication {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println(" SENTINEL - PERSONAL DATA PROTECTION");
        System.out.println("==========================================");

        ComponentRegistry registry = new ComponentRegistry();

        registry.register(StandardDataProcessor.class);
        registry.register(PrivateDataProcessor.class);
        registry.register(DataProtectionAgent.class);

        SentinelContainer container = new SentinelContainer(registry);

        DataProtectionAgent agent =
                container.getComponent(DataProtectionAgent.class);

        String personalData =
                "John Silva|john@example.com|+40 712 345 678";

        System.out.println("\nOriginal personal data:");
        System.out.println(personalData);

        System.out.println("\nProtected result:");
        System.out.println(agent.protectPersonalData(personalData));

        System.out.println("\nManaged components:");
        System.out.println(container.getManagedInstanceCount());

        System.out.println("\nData protection execution completed.");
    }
}