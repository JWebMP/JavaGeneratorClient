package com.jwebmp.java.generator.client;

import com.jwebmp.java.generator.client.model.JavaDesign;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Immutable source files, discovered JPMS dependencies, and the captured design. */
public record JavaExportResult(JavaDesign design, Map<String, String> files, List<String> requiredModules) {
    public JavaExportResult {
        files = Collections.unmodifiableMap(new TreeMap<>(files));
        requiredModules = requiredModules.stream().distinct().sorted().toList();
    }

/**
 * Returns the first generated Java source file, ignoring module-info.java.
 *
 * @return the source text
 * @throws java.util.NoSuchElementException when no Java source was generated
 */
    public String javaSource() {
        return files.entrySet().stream()
                .filter(e -> e.getKey().endsWith(".java") && !e.getKey().equals("module-info.java"))
                .findFirst()
                .orElseThrow()
                .getValue();
    }
}
