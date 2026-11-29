package com.jwebmp.java.generator.client.spi;

import com.jwebmp.java.generator.client.model.JavaMutation;
import com.jwebmp.java.generator.client.model.JavaValue;
import java.util.List;
import java.util.Set;

/** Trusted source mapping for a custom constructor or non-bean state. Highest priority wins. */
public interface JavaTypeAdapter {
    boolean supports(Class<?> type);

    JavaValue construction(Object value, JavaCaptureContext context, String path);

    default List<JavaMutation> mutations(Object value, JavaCaptureContext context, String path) {
        return List.of();
    }
    /** Fields already represented by the adapter. All others still undergo standard state capture. */
    default Set<String> handledProperties() {
        return Set.of();
    }

    default int priority() {
        return 0;
    }
}
