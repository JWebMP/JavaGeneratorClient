package com.jwebmp.java.generator.client.model;

import java.util.List;

/** Calls zero-argument accessors, then a method, on an already constructed object. */
public record JavaMutation(List<String> accessors, String method, List<JavaValue> arguments) {
    public JavaMutation {
        accessors = accessors == null ? List.of() : List.copyOf(accessors);
        accessors.forEach(JavaNames::identifier);
        JavaNames.identifier(method);
        arguments = arguments == null ? List.of() : List.copyOf(arguments);
    }

/**
 * Creates a call of a method on the component itself.
 *
 * @param method the method name
 * @param arguments the arguments, in order
 * @return the mutation
 */
    public static JavaMutation call(String method, JavaValue... arguments) {
        return new JavaMutation(List.of(), method, List.of(arguments));
    }

/**
 * Creates a call of a method on the result of a zero-argument accessor of the component.
 *
 * @param accessor the accessor method name, for example {@code getOptions}
 * @param method the method called on the accessor result
 * @param arguments the arguments, in order
 * @return the mutation
 */
    public static JavaMutation on(String accessor, String method, JavaValue... arguments) {
        return new JavaMutation(List.of(accessor), method, List.of(arguments));
    }
}
