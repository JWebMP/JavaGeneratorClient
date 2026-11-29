package com.jwebmp.java.generator.client.test;

import com.jwebmp.java.generator.client.JavaExportOptions;
import com.jwebmp.java.generator.client.JavaClassConfiguration;
import com.jwebmp.java.generator.client.annotations.JavaBody;
import com.jwebmp.java.generator.client.model.*;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DesignContractTest {
    @Test
    void rejectsInvalidNamesAndUnknownVersions() {
        assertThrows(IllegalArgumentException.class, () -> JavaExportOptions.defaults("../escape", "Panel"));
        assertThrows(
                IllegalArgumentException.class, () -> JavaMutation.call("setText(); malicious", JavaValue.string("x")));
        assertThrows(
                IllegalArgumentException.class,
                () -> new JavaDesign(
                        2,
                        new ComponentDesign("root", JavaValue.construct("com.example.Panel"), List.of(), List.of()),
                        List.of()));
    }

    @Test
    void freezesOrderedChildrenAndMutations() {
        var mutations = new ArrayList<>(List.of(JavaMutation.call("setText", JavaValue.string("hello"))));
        var root = new ComponentDesign("root", JavaValue.construct("com.example.Panel"), mutations, List.of());
        mutations.clear();
        assertEquals(1, root.mutations().size());
        assertThrows(UnsupportedOperationException.class, () -> root.mutations().clear());
    }

    @Test
    void freezesConfigurationAndMergesAnnotationBodiesBaseFirst() {
        var bodies = new ArrayList<>(List.of("component.setText(\"caller\");"));
        var config = new JavaClassConfiguration(null, null, null, null, null, bodies, null);
        bodies.clear();
        assertEquals(
                List.of("base();", "childOne();", "childTwo();", "component.setText(\"caller\");"),
                JavaClassConfiguration.from(Child.class).merge(config).body());
        assertThrows(UnsupportedOperationException.class, () -> config.body().clear());
        assertThrows(
                IllegalArgumentException.class,
                () -> new JavaClassConfiguration(List.of("java.util.*"), null, null, null, null, null, null));
    }

    @JavaBody("base();")
    static class Base {}

    @JavaBody("childOne();")
    @JavaBody("childTwo();")
    static class Child extends Base {}
}
