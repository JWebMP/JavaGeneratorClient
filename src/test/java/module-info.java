module com.jwebmp.java.generator.client.test {
    requires com.jwebmp.java.generator.client;
    requires org.junit.jupiter.api;

    opens com.jwebmp.java.generator.client.test to
            org.junit.platform.commons;
}
