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

/**
 * Creates options for a factory class with a {@code create} method that preserves only explicit ids.
 *
 * @param packageName the package of the generated class
 * @param className the simple name of the generated class
 * @return the options
 */
    public static JavaExportOptions defaults(String packageName, String className) {
        return new JavaExportOptions(
                packageName, className, "create", IdPolicy.EXPLICIT_ONLY, OutputStyle.FACTORY, null);
    }

/**
 * Returns a copy that exports a component subclass instead of a factory.
 *
 * @return the changed copy; these options are not modified
 */
    public JavaExportOptions asComponent() {
        return new JavaExportOptions(
                packageName, className, methodName, idPolicy, OutputStyle.COMPONENT_SUBCLASS, moduleName);
    }

/**
 * Returns a copy that also writes a module-info.java with the given module name.
 *
 * @param name the module name, or null for none
 * @return the changed copy; these options are not modified
 */
    public JavaExportOptions withModule(String name) {
        return new JavaExportOptions(packageName, className, methodName, idPolicy, outputStyle, name);
    }

/**
 * Returns a copy with another id policy.
 *
 * @param policy whether only explicit ids or all ids are preserved
 * @return the changed copy; these options are not modified
 */
    public JavaExportOptions withIds(IdPolicy policy) {
        return new JavaExportOptions(packageName, className, methodName, policy, outputStyle, moduleName);
    }
}
