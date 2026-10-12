package com.jwebmp.java.generator.client;

import com.guicedee.client.IGuiceContext;
import com.guicedee.client.utils.LogUtils;
import org.apache.logging.log4j.Level;

/** Optional GuicedEE host bootstrap; design records do not require bootstrap. */
public final class JavaGeneratorClientBootstrap {
    private JavaGeneratorClientBootstrap() { }
    public static void main(String[] args) {
        LogUtils.addHighlightedConsoleLogger(Level.DEBUG);
        IGuiceContext.registerModule("com.jwebmp.java.generator.client");
        IGuiceContext.instance().inject();
    }
}
