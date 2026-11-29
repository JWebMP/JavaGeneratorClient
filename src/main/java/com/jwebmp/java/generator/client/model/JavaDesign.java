package com.jwebmp.java.generator.client.model;

import java.util.List;
import java.util.Objects;
import com.jwebmp.java.generator.client.JavaClassConfiguration;

/** Versioned design document. Reading this document does not instantiate components. */
public record JavaDesign(
        int version,
        ComponentDesign root,
        List<JavaAnnotation> annotations,
        List<ComponentDesign> referencedComponents,
        JavaClassConfiguration configuration) {
    public static final int CURRENT_VERSION = 1;

    public JavaDesign {
        if (version != CURRENT_VERSION)
            throw new IllegalArgumentException("Unsupported Java design version: " + version);
        Objects.requireNonNull(root, "root");
        annotations = annotations == null ? List.of() : List.copyOf(annotations);
        referencedComponents = referencedComponents == null ? List.of() : List.copyOf(referencedComponents);
        configuration = configuration == null ? JavaClassConfiguration.empty() : configuration;
    }

    public JavaDesign(
            int version,
            ComponentDesign root,
            List<JavaAnnotation> annotations,
            List<ComponentDesign> referencedComponents) {
        this(version, root, annotations, referencedComponents, JavaClassConfiguration.empty());
    }

    public JavaDesign(int version, ComponentDesign root, List<JavaAnnotation> annotations) {
        this(version, root, annotations, List.of());
    }

    public JavaDesign(ComponentDesign root) {
        this(CURRENT_VERSION, root, List.of());
    }

    public JavaDesign withConfiguration(JavaClassConfiguration configuration) {
        return new JavaDesign(version, root, annotations, referencedComponents, configuration);
    }
}
