package com.jwebmp.java.generator.client.model;

import java.util.List;
import java.util.Objects;

/** An editable component definition with ordered children and explicit construction. */
public record ComponentDesign(String id, JavaValue construction, List<JavaMutation> mutations,
                              List<ComponentDesign> children) {
    public ComponentDesign {
        JavaNames.identifier(id);
        Objects.requireNonNull(construction, "construction");
        if (construction.kind() != JavaValue.Kind.CONSTRUCT && construction.kind() != JavaValue.Kind.ACCESSOR)
            throw new IllegalArgumentException("Component construction must be a CONSTRUCT or ACCESSOR value");
        if (!construction.mutations().isEmpty())
            throw new IllegalArgumentException("Component mutations belong on the component, not its constructor");
        mutations = mutations == null ? List.of() : List.copyOf(mutations);
        children = children == null ? List.of() : List.copyOf(children);
    }
}
