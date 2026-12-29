package com.sentinel.annotations;

import java.lang.annotation.*;

import com.sentinel.nfr.SecurityLevel;
import com.sentinel.nfr.PerformanceLevel;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface SentinelRequires {

    SecurityLevel security() default SecurityLevel.LOW;

    PerformanceLevel performance() default PerformanceLevel.MEDIUM;
}