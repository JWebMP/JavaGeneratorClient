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

/**
 * Creates the untyped Java {@code null} value.
 *
 * @return a NULL value
 */
    public static JavaValue nil() {
        return scalar(Kind.NULL, null);
    }

/**
 * Creates a {@code null} value that keeps its declared type, for example to choose an overload.
 *
 * @param type the Java type of the null, such as {@code java.lang.String}
 * @return a NULL value of that type
 */
    public static JavaValue typedNull(String type) {
        return new JavaValue(Kind.NULL, type, null, null, null, null);
    }

/**
 * Creates a string literal; the generator escapes it when writing source.
 *
 * @param value the text, or null for a null value
 * @return a STRING value, or a NULL value when the text is null
 */
    public static JavaValue string(String value) {
        return value == null ? nil() : scalar(Kind.STRING, value);
    }

/**
 * Creates a boolean literal.
 *
 * @param value the value
 * @return a BOOLEAN value
 */
    public static JavaValue bool(boolean value) {
        return scalar(Kind.BOOLEAN, Boolean.toString(value));
    }

/**
 * Creates an int literal.
 *
 * @param value the value
 * @return an INTEGER value
 */
    public static JavaValue integer(int value) {
        return scalar(Kind.INTEGER, Integer.toString(value));
    }

/**
 * Creates a literal of any scalar kind from its source text.
 *
 * @param kind the literal kind
 * @param text the literal text; required for string, boolean and numeric kinds
 * @return the value
 */
    public static JavaValue scalar(Kind kind, String text) {
        return new JavaValue(kind, null, text, null, null, null);
    }

/**
 * Creates a reference to another component of the design by its id.
 *
 * @param id the legal Java identifier of the referenced component
 * @return a REFERENCE value
 */
    public static JavaValue reference(String id) {
        return new JavaValue(Kind.REFERENCE, null, id, null, null, null);
    }

/**
 * Creates a constructor call.
 *
 * @param type the fully qualified type to construct
 * @param arguments the constructor arguments, in order
 * @return a CONSTRUCT value
 */
    public static JavaValue construct(String type, JavaValue... arguments) {
        return object(type, List.of(arguments), List.of());
    }

/**
 * Creates a constructor call followed by mutations applied to the new object.
 *
 * @param type the fully qualified type to construct
 * @param arguments the constructor arguments, in order
 * @param mutations the calls applied after construction, in order
 * @return a CONSTRUCT value
 */
    public static JavaValue object(String type, List<JavaValue> arguments, List<JavaMutation> mutations) {
        return new JavaValue(Kind.CONSTRUCT, type, null, arguments, null, mutations);
    }

/**
 * Creates a call of a static factory method.
 *
 * @param type the fully qualified declaring type
 * @param method the static method name
 * @param arguments the method arguments, in order
 * @return a STATIC_CALL value
 */
    public static JavaValue staticCall(String type, String method, JavaValue... arguments) {
        return new JavaValue(Kind.STATIC_CALL, type, method, List.of(arguments), null, null);
    }

/**
 * Creates a zero-argument accessor call on a receiver value.
 *
 * @param type the fully qualified type returned by the accessor
 * @param receiver the value the accessor is called on
 * @param method the accessor method name
 * @return an ACCESSOR value
 */
    public static JavaValue accessor(String type, JavaValue receiver, String method) {
        return new JavaValue(Kind.ACCESSOR, type, method, List.of(receiver), null, null);
    }

/**
 * Creates an array, list or set value.
 *
 * @param kind ARRAY, LIST or SET
 * @param type the element type for arrays; may be null for lists and sets
 * @param values the elements, in order
 * @return the sequence value
 */
    public static JavaValue sequence(Kind kind, String type, List<JavaValue> values) {
        return new JavaValue(kind, type, null, values, null, null);
    }

/**
 * Creates a map value that preserves the order of its entries.
 *
 * @param entries the key and value pairs, in order
 * @return a MAP value
 */
    public static JavaValue map(List<Entry> entries) {
        return new JavaValue(Kind.MAP, null, null, null, entries, null);
    }
}
