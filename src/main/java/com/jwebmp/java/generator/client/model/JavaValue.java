package com.jwebmp.java.generator.client.model;

import java.util.List;
import java.util.Objects;

/** A structured component value. Explicit source contributions use JavaClassConfiguration separately. */
public record JavaValue(
        Kind kind,
        String type,
        String text,
        List<JavaValue> values,
        List<Entry> entries,
        List<JavaMutation> mutations) {
    public enum Kind {
        NULL,
        STRING,
        BOOLEAN,
        BYTE,
        SHORT,
        INTEGER,
        LONG,
        FLOAT,
        DOUBLE,
        CHARACTER,
        ENUM,
        CLASS,
        ARRAY,
        LIST,
        SET,
        MAP,
        CONSTRUCT,
        STATIC_CALL,
        REFERENCE,
        ANNOTATION,
        ACCESSOR
    }

    public record Entry(JavaValue key, JavaValue value) {
        public Entry {
            Objects.requireNonNull(key);
            Objects.requireNonNull(value);
        }
    }

    public JavaValue {
        Objects.requireNonNull(kind, "kind");
        values = values == null ? List.of() : List.copyOf(values);
        entries = entries == null ? List.of() : List.copyOf(entries);
        mutations = mutations == null ? List.of() : List.copyOf(mutations);
        if (type != null) JavaNames.type(type);
        if (kind == Kind.REFERENCE || kind == Kind.ENUM || kind == Kind.STATIC_CALL || kind == Kind.ACCESSOR)
            JavaNames.identifier(text);
        if (kind == Kind.CONSTRUCT
                || kind == Kind.STATIC_CALL
                || kind == Kind.ENUM
                || kind == Kind.ARRAY
                || kind == Kind.CLASS
                || kind == Kind.ANNOTATION
                || kind == Kind.ACCESSOR) Objects.requireNonNull(type, "type");
        if (java.util.Set.of(
                        Kind.STRING,
                        Kind.BOOLEAN,
                        Kind.BYTE,
                        Kind.SHORT,
                        Kind.INTEGER,
                        Kind.LONG,
                        Kind.FLOAT,
                        Kind.DOUBLE,
                        Kind.CHARACTER)
                .contains(kind)) Objects.requireNonNull(text, "literal text");
        if (!java.util.Set.of(Kind.ARRAY, Kind.LIST, Kind.SET, Kind.CONSTRUCT, Kind.STATIC_CALL, Kind.ACCESSOR)
                        .contains(kind)
                && !values.isEmpty()) throw new IllegalArgumentException("Unexpected argument values for " + kind);
        if (kind != Kind.MAP && kind != Kind.ANNOTATION && !entries.isEmpty())
            throw new IllegalArgumentException("Unexpected map entries for " + kind);
        if (kind != Kind.CONSTRUCT && kind != Kind.ACCESSOR && !mutations.isEmpty())
            throw new IllegalArgumentException("Unexpected mutations for " + kind);
        if (kind == Kind.ACCESSOR && values.size() != 1)
            throw new IllegalArgumentException("An accessor requires exactly one receiver");
    }

    public static JavaValue nil() {
        return scalar(Kind.NULL, null);
    }

    public static JavaValue typedNull(String type) {
        return new JavaValue(Kind.NULL, type, null, null, null, null);
    }

    public static JavaValue string(String value) {
        return value == null ? nil() : scalar(Kind.STRING, value);
    }

    public static JavaValue bool(boolean value) {
        return scalar(Kind.BOOLEAN, Boolean.toString(value));
    }

    public static JavaValue integer(int value) {
        return scalar(Kind.INTEGER, Integer.toString(value));
    }

    public static JavaValue scalar(Kind kind, String text) {
        return new JavaValue(kind, null, text, null, null, null);
    }

    public static JavaValue reference(String id) {
        return new JavaValue(Kind.REFERENCE, null, id, null, null, null);
    }

    public static JavaValue construct(String type, JavaValue... arguments) {
        return object(type, List.of(arguments), List.of());
    }

    public static JavaValue object(String type, List<JavaValue> arguments, List<JavaMutation> mutations) {
        return new JavaValue(Kind.CONSTRUCT, type, null, arguments, null, mutations);
    }

    public static JavaValue staticCall(String type, String method, JavaValue... arguments) {
        return new JavaValue(Kind.STATIC_CALL, type, method, List.of(arguments), null, null);
    }

    public static JavaValue accessor(String type, JavaValue receiver, String method) {
        return new JavaValue(Kind.ACCESSOR, type, method, List.of(receiver), null, null);
    }

    public static JavaValue sequence(Kind kind, String type, List<JavaValue> values) {
        return new JavaValue(kind, type, null, values, null, null);
    }

    public static JavaValue map(List<Entry> entries) {
        return new JavaValue(Kind.MAP, null, null, null, entries, null);
    }
}
