package com.jwebmp.java.generator.client.model;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public record JavaAnnotation(String type, Map<String, JavaValue> members) {
    public JavaAnnotation {
        JavaNames.qualified(type);
        TreeMap<String, JavaValue> sorted = new TreeMap<>(members == null ? Map.of() : members);
        sorted.keySet().forEach(JavaNames::identifier);
        members = Collections.unmodifiableMap(sorted);
    }
}
