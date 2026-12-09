package com.jwebmp.java.generator.client;

import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.core.base.interfaces.IComponentBase;
import com.jwebmp.java.generator.client.model.JavaDesign;

public interface JavaSourceExporter {
/**
 * Captures the state of a component tree as an editable design without generating source.
 *
 * @param component the root component
 * @param options the export options
 * @return the captured design
 */
    JavaDesign capture(IComponentHierarchyBase<?, ?> component, JavaExportOptions options);

/**
 * Generates source files from a design.
 *
 * @param design the design to write
 * @param options the export options
 * @return the generated files and required modules
 */
    JavaExportResult generate(JavaDesign design, JavaExportOptions options);

/**
 * Captures a component tree and generates source for it.
 *
 * @param component the root component
 * @param options the export options
 * @return the generated files and required modules
 */
    default JavaExportResult export(IComponentHierarchyBase<?, ?> component, JavaExportOptions options) {
        return generate(capture(component, options), options);
    }
    /** Uses JWebMP's configured JSON mapper and concrete componentClass discriminator. */
    default JavaExportResult exportJson(String componentJson, JavaExportOptions options) {
        return exportJson(componentJson, options, JavaClassConfiguration.empty());
    }

/**
 * Reads component JSON and exports it with extra explicit source contributions.
 *
 * @param componentJson JWebMP component JSON with a {@code componentClass} on every node
 * @param options the export options
 * @param configuration contributions merged after those captured from the component
 * @return the generated files and required modules
 * @throws JavaExportException when the JSON does not describe a hierarchy component
 */
    default JavaExportResult exportJson(
            String componentJson, JavaExportOptions options, JavaClassConfiguration configuration) {
        Object component = IComponentBase.from(componentJson);
        if (!(component instanceof IComponentHierarchyBase<?, ?> hierarchy))
            throw new JavaExportException("componentClass", "The component must implement IComponentHierarchyBase");
        return export(hierarchy, options, configuration);
    }

/**
 * Captures a component tree and generates source for it with extra explicit source contributions.
 *
 * @param component the root component
 * @param options the export options
 * @param configuration contributions merged after those captured from the component
 * @return the generated files and required modules
 */
    default JavaExportResult export(
            IComponentHierarchyBase<?, ?> component, JavaExportOptions options, JavaClassConfiguration configuration) {
        JavaDesign design = capture(component, options);
        return generate(design.withConfiguration(design.configuration().merge(configuration)), options);
    }
}
