package com.jwebmp.java.generator.client;

import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.core.base.interfaces.IComponentBase;
import com.jwebmp.java.generator.client.model.JavaDesign;

public interface JavaSourceExporter {
    JavaDesign capture(IComponentHierarchyBase<?, ?> component, JavaExportOptions options);

    JavaExportResult generate(JavaDesign design, JavaExportOptions options);

    default JavaExportResult export(IComponentHierarchyBase<?, ?> component, JavaExportOptions options) {
        return generate(capture(component, options), options);
    }
    /** Uses JWebMP's configured JSON mapper and concrete componentClass discriminator. */
    default JavaExportResult exportJson(String componentJson, JavaExportOptions options) {
        return exportJson(componentJson, options, JavaClassConfiguration.empty());
    }

    default JavaExportResult exportJson(
            String componentJson, JavaExportOptions options, JavaClassConfiguration configuration) {
        Object component = IComponentBase.from(componentJson);
        if (!(component instanceof IComponentHierarchyBase<?, ?> hierarchy))
            throw new JavaExportException("componentClass", "The component must implement IComponentHierarchyBase");
        return export(hierarchy, options, configuration);
    }

    default JavaExportResult export(
            IComponentHierarchyBase<?, ?> component, JavaExportOptions options, JavaClassConfiguration configuration) {
        JavaDesign design = capture(component, options);
        return generate(design.withConfiguration(design.configuration().merge(configuration)), options);
    }
}
