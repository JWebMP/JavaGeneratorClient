package com.jwebmp.java.generator.client.model;

import javax.lang.model.SourceVersion;

/** Validation shared by design builders and output writers. */
public final class JavaNames {
    private JavaNames() {}

/**
 * Validates a Java identifier, rejecting keywords and restricted type names.
 *
 * @param value the candidate identifier
 * @return the same value when it is valid
 * @throws IllegalArgumentException when the value is not a usable identifier
 */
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

/**
 * Validates a dot separated qualified name where every segment is a legal identifier.
 *
 * @param value the candidate name
 * @return the same value when it is valid
 * @throws IllegalArgumentException when the value is blank or has an invalid segment
 */
    public static String qualified(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("A qualified Java name is required");
        for (String part : value.split("\\.", -1)) identifier(part);
        return value;
    }

/**
 * Validates a Java type: a primitive, {@code void}, or a qualified name, optionally followed by array brackets.
 *
 * @param value the candidate type
 * @return the same value when it is valid
 * @throws IllegalArgumentException when the value is not a valid type
 */
    public static String type(String value) {
        if (value == null) throw new IllegalArgumentException("A Java type is required");
        String base = value;
        while (base.endsWith("[]")) base = base.substring(0, base.length() - 2);
        if (!java.util.Set.of("boolean", "byte", "short", "int", "long", "float", "double", "char", "void")
                .contains(base)) qualified(base);
        return value;
    }
}
