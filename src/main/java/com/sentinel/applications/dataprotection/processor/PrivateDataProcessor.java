package com.sentinel.applications.dataprotection.processor;

import com.sentinel.annotations.SentinelCapability;
import com.sentinel.annotations.SentinelComponent;
import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

@SentinelComponent(priority = 10)
@SentinelCapability(
        security = SecurityLevel.HIGH,
        performance = PerformanceLevel.MEDIUM
)
public class PrivateDataProcessor implements DataProcessor {

    @Override
    public String process(String personalData) {

        String[] parts = personalData.split("\\|", -1);

        if (parts.length != 3) {
            return "Invalid personal data format.";
        }

        return "Privacy-protected processing:\n"
                + "Name: " + maskName(parts[0]) + "\n"
                + "Email: " + maskEmail(parts[1]) + "\n"
                + "Phone: " + maskPhone(parts[2]);
    }

    private String maskName(String name) {
        String[] words = name.trim().split("\\s+");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (result.length() > 0) {
                result.append(" ");
            }

            result.append(word.charAt(0));

            if (word.length() > 1) {
                result.append("*".repeat(word.length() - 1));
            }
        }

        return result.toString();
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf('@');

        if (atIndex <= 0 || atIndex == email.length() - 1) {
            return "***";
        }

        String username = email.substring(0, atIndex);
        String domain = email.substring(atIndex);

        return username.charAt(0) + "***" + domain;
    }

    private String maskPhone(String phone) {
        String digits = phone.replaceAll("\\D", "");

        if (digits.length() < 4) {
            return "***";
        }

        return "+*** ****** " + digits.substring(digits.length() - 3);
    }
}