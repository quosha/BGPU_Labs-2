package ru.bgpu.lk.ref;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface AppConfig {
    String value(); 
}