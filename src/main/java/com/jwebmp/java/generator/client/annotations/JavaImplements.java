package com.jwebmp.java.generator.client.annotations;

import java.lang.annotation.*;

/** Explicit Java source configuration, copied into the exported class. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Repeatable(JavaImplements.List.class)
public @interface JavaImplements {
    String value();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface List {
        JavaImplements[] value();
    }
}
