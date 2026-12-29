package com.sentinel.annotations;

import com.sentinel.nfr.PerformanceLevel;
import com.sentinel.nfr.SecurityLevel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface SentinelCapability {
    SecurityLevel security() default SecurityLevel.LOW;
    PerformanceLevel performance() default PerformanceLevel.MEDIUM;
}