package com.jwebmp.java.generator.client.annotations;

import java.lang.annotation.*;

/** Explicit Java source configuration, copied into the exported class. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Repeatable(JavaMethod.List.class)
public @interface JavaMethod {
    String value();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface List {
        JavaMethod[] value();
    }
}
