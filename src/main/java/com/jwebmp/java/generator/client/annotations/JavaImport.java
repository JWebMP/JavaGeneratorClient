package com.jwebmp.java.generator.client.annotations;

import java.lang.annotation.*;

/** Explicit Java source configuration, copied into the exported class. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Repeatable(JavaImport.List.class)
public @interface JavaImport {
    String value();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface List {
        JavaImport[] value();
    }
}
