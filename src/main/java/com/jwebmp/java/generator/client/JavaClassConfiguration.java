package com.jwebmp.java.generator.client;

import com.jwebmp.java.generator.client.annotations.*;
import com.jwebmp.java.generator.client.model.JavaNames;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Explicit source contributions. These are Java code, distinct from literal component data. */
public record JavaClassConfiguration(
        List<String> imports,
        List<String> annotations,
        List<String> interfaces,
        List<String> fields,
        List<String> methods,
        List<String> body,
        List<String> requiredModules) {
    public JavaClassConfiguration {
        imports = copy(imports);
        annotations = copy(annotations);
        interfaces = copy(interfaces);
        fields = copy(fields);
        methods = copy(methods);
        body = copy(body);
        requiredModules = copy(requiredModules);
        imports.forEach(JavaNames::qualified);
        interfaces.forEach(JavaNames::qualified);
        requiredModules.forEach(JavaNames::qualified);
    }

/**
 * Returns a configuration with no contributions.
 *
 * @return the empty configuration
 */
    public static JavaClassConfiguration empty() {
        return new JavaClassConfiguration(null, null, null, null, null, null, null);
    }

/**
 * Appends the contributions of another configuration after this one.
 *
 * @param other the configuration whose entries follow this one
 * @return the merged configuration; neither input is modified
 */
    public JavaClassConfiguration merge(JavaClassConfiguration other) {
        Objects.requireNonNull(other);
        return new JavaClassConfiguration(
                join(imports, other.imports),
                join(annotations, other.annotations),
                join(interfaces, other.interfaces),
                join(fields, other.fields),
                join(methods, other.methods),
                join(body, other.body),
                join(requiredModules, other.requiredModules));
    }
    /** Declared repeatable annotations, base class first, without duplicate inherited annotations. */
    public static JavaClassConfiguration from(Class<?> componentType) {
        List<Class<?>> hierarchy = new ArrayList<>();
        for (Class<?> type = componentType; type != null; type = type.getSuperclass()) hierarchy.add(type);
        Collections.reverse(hierarchy);
        List<String> imports = new ArrayList<>(), annotations = new ArrayList<>(), interfaces = new ArrayList<>();
        List<String> fields = new ArrayList<>(),
                methods = new ArrayList<>(),
                body = new ArrayList<>(),
                modules = new ArrayList<>();
        for (Class<?> type : hierarchy) {
            for (JavaImport value : type.getDeclaredAnnotationsByType(JavaImport.class)) imports.add(value.value());
            for (JavaClassAnnotation value : type.getDeclaredAnnotationsByType(JavaClassAnnotation.class))
                annotations.add(value.value());
            for (JavaImplements value : type.getDeclaredAnnotationsByType(JavaImplements.class))
                interfaces.add(value.value());
            for (JavaField value : type.getDeclaredAnnotationsByType(JavaField.class)) fields.add(value.value());
            for (JavaMethod value : type.getDeclaredAnnotationsByType(JavaMethod.class)) methods.add(value.value());
            for (JavaBody value : type.getDeclaredAnnotationsByType(JavaBody.class)) body.add(value.value());
            for (JavaModule value : type.getDeclaredAnnotationsByType(JavaModule.class)) modules.add(value.value());
        }
        return new JavaClassConfiguration(imports, annotations, interfaces, fields, methods, body, modules);
    }

    private static List<String> copy(List<String> values) {
        return values == null ? List.of() : List.copyOf(values);
    }

    private static List<String> join(List<String> first, List<String> second) {
        List<String> result = new ArrayList<>(first);
        result.addAll(second);
        return result;
    }
}
