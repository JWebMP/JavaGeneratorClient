package com.jwebmp.java.generator.client;

import com.jwebmp.java.generator.client.model.JavaNames;
import java.util.Objects;

public record JavaExportOptions(
        String packageName,
        String className,
        String methodName,
        IdPolicy idPolicy,
        OutputStyle outputStyle,
        String moduleName) {
    public enum IdPolicy {
        EXPLICIT_ONLY,
        PRESERVE_ALL
    }

    public enum OutputStyle {
        FACTORY,
        COMPONENT_SUBCLASS
    }

    public JavaExportOptions {
        JavaNames.qualified(packageName);
        JavaNames.identifier(className);
        JavaNames.identifier(methodName);
        Objects.requireNonNull(idPolicy);
        Objects.requireNonNull(outputStyle);
        if (moduleName != null) JavaNames.qualified(moduleName);
    }

    public static JavaExportOptions defaults(String packageName, String className) {
        return new JavaExportOptions(
                packageName, className, "create", IdPolicy.EXPLICIT_ONLY, OutputStyle.FACTORY, null);
    }

    public JavaExportOptions asComponent() {
        return new JavaExportOptions(
                packageName, className, methodName, idPolicy, OutputStyle.COMPONENT_SUBCLASS, moduleName);
    }

    public JavaExportOptions withModule(String name) {
        return new JavaExportOptions(packageName, className, methodName, idPolicy, outputStyle, name);
    }

    public JavaExportOptions withIds(IdPolicy policy) {
        return new JavaExportOptions(packageName, className, methodName, policy, outputStyle, moduleName);
    }
}
