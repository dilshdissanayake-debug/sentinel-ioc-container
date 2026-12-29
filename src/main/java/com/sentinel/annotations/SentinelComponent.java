package com.sentinel.annotations;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface SentinelComponent {

    String value() default "";

    int priority() default 0;
}