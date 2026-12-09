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

/**
 * Creates a design with an empty class configuration.
 *
 * @param version the design version, which must be {@link #CURRENT_VERSION}
 * @param root the root component
 * @param annotations the class annotations
 * @param referencedComponents components referenced from outside the child tree
 */
    public JavaDesign(
            int version,
            ComponentDesign root,
            List<JavaAnnotation> annotations,
            List<ComponentDesign> referencedComponents) {
        this(version, root, annotations, referencedComponents, JavaClassConfiguration.empty());
    }

/**
 * Creates a design without referenced components.
 *
 * @param version the design version, which must be {@link #CURRENT_VERSION}
 * @param root the root component
 * @param annotations the class annotations
 */
    public JavaDesign(int version, ComponentDesign root, List<JavaAnnotation> annotations) {
        this(version, root, annotations, List.of());
    }

/**
 * Creates a current version design for a root component without annotations.
 *
 * @param root the root component
 */
    public JavaDesign(ComponentDesign root) {
        this(CURRENT_VERSION, root, List.of());
    }

/**
 * Returns a copy of this design with another class configuration.
 *
 * @param configuration the explicit source contributions, or null for none
 * @return the changed copy; this design is not modified
 */
    public JavaDesign withConfiguration(JavaClassConfiguration configuration) {
        return new JavaDesign(version, root, annotations, referencedComponents, configuration);
    }
}
