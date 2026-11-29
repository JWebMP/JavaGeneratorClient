module com.jwebmp.java.generator.client {
    requires java.compiler;
    requires org.apache.logging.log4j;
    requires transitive com.jwebmp.client;

    exports com.jwebmp.java.generator.client;
    exports com.jwebmp.java.generator.client.model;
    exports com.jwebmp.java.generator.client.spi;
    exports com.jwebmp.java.generator.client.annotations;

    opens com.jwebmp.java.generator.client to
            tools.jackson.databind;
    opens com.jwebmp.java.generator.client.model to
            tools.jackson.databind;
}
