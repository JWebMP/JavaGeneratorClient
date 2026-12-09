package com.jwebmp.java.generator.client;

/** Export failed at a specific design path; no partial result is returned. */
public class JavaExportException extends IllegalArgumentException {
    private final String path;

/**
 * Creates an exception for a failure at a design path.
 *
 * @param path the design path that failed, for example {@code root.children[2]}
 * @param message what failed
 */
    public JavaExportException(String path, String message) {
        super(path + ": " + message);
        this.path = path;
    }

/**
 * Creates an exception for a failure at a design path with its cause.
 *
 * @param path the design path that failed, for example {@code root.children[2]}
 * @param message what failed
 * @param cause the underlying failure
 */
    public JavaExportException(String path, String message, Throwable cause) {
        super(path + ": " + message, cause);
        this.path = path;
    }

/**
 * Returns the design path at which the export failed.
 *
 * @return the path
 */
    public String path() {
        return path;
    }
}
