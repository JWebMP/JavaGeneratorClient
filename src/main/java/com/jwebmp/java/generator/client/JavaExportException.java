package com.jwebmp.java.generator.client;

/** Export failed at a specific design path; no partial result is returned. */
public class JavaExportException extends IllegalArgumentException {
    private final String path;

    public JavaExportException(String path, String message) {
        super(path + ": " + message);
        this.path = path;
    }

    public JavaExportException(String path, String message, Throwable cause) {
        super(path + ": " + message, cause);
        this.path = path;
    }

    public String path() {
        return path;
    }
}
