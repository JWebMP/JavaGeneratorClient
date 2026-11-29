package com.jwebmp.java.generator.client.spi;

import com.jwebmp.java.generator.client.model.JavaValue;

/** Adapter access to nested values and component references. */
public interface JavaCaptureContext {
    JavaValue value(Object value, String path);

    JavaValue reference(Object component, String path);
    /** Read already existing state without invoking lazy accessors. Uses host serialization opens. */
    Object field(Object source, String name, String path);
}
