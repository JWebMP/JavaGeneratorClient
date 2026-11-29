package com.jwebmp.java.generator.client.model;

import javax.lang.model.SourceVersion;

/** Validation shared by design builders and output writers. */
public final class JavaNames {
    private JavaNames() {}

    public static String identifier(String value) {
        if (value == null
                || !SourceVersion.isIdentifier(value)
                || SourceVersion.isKeyword(value)
                || value.equals("_")
                || value.equals("var")
                || value.equals("yield")
                || value.equals("record")
                || value.equals("sealed")
                || value.equals("permits")) {
            throw new IllegalArgumentException("Invalid Java identifier: " + value);
        }
        return value;
    }

    public static String qualified(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("A qualified Java name is required");
        for (String part : value.split("\\.", -1)) identifier(part);
        return value;
    }

    public static String type(String value) {
        if (value == null) throw new IllegalArgumentException("A Java type is required");
        String base = value;
        while (base.endsWith("[]")) base = base.substring(0, base.length() - 2);
        if (!java.util.Set.of("boolean", "byte", "short", "int", "long", "float", "double", "char", "void")
                .contains(base)) qualified(base);
        return value;
    }
}
