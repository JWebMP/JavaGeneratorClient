package com.jwebmp.java.generator.client.annotations;

import java.lang.annotation.*;

/** Explicit Java source configuration, copied into the exported class. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Repeatable(JavaBody.List.class)
public @interface JavaBody {
    String value();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface List {
        JavaBody[] value();
    }
}
