package com.jwebmp.java.generator.client.test;

import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.java.generator.client.JavaClassConfiguration;
import com.jwebmp.java.generator.client.JavaExportException;
import com.jwebmp.java.generator.client.JavaExportOptions;
import com.jwebmp.java.generator.client.JavaExportResult;
import com.jwebmp.java.generator.client.JavaSourceExporter;
import com.jwebmp.java.generator.client.model.ComponentDesign;
import com.jwebmp.java.generator.client.model.JavaAnnotation;
import com.jwebmp.java.generator.client.model.JavaDesign;
import com.jwebmp.java.generator.client.model.JavaMutation;
import com.jwebmp.java.generator.client.model.JavaNames;
import com.jwebmp.java.generator.client.model.JavaValue;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class ModelContractTest {

    // ---- names

    @Test
    void identifiersMustBeLegalJavaNamesThatAreNotKeywordsOrRestrictedWords() {
        assertEquals("panel", JavaNames.identifier("panel"));
        assertEquals("$value_2", JavaNames.identifier("$value_2"));
        for (String bad : new String[]{null, "", "1abc", "has space", "class", "_", "var", "yield", "record", "sealed", "permits", "a-b", "a;b"}) {
            assertThrows(IllegalArgumentException.class, () -> JavaNames.identifier(bad), String.valueOf(bad));
        }
    }

    @Test
    void qualifiedNamesRejectEmptySegmentsAndBlankInput() {
        assertEquals("com.example.Panel", JavaNames.qualified("com.example.Panel"));
        for (String bad : new String[]{null, "  ", "com..Panel", ".Panel", "com.example.", "com.class.Panel"}) {
            assertThrows(IllegalArgumentException.class, () -> JavaNames.qualified(bad), String.valueOf(bad));
        }
    }

    @Test
    void typesAcceptPrimitivesVoidAndArraysOfTheseOrQualifiedNames() {
        for (String ok : new String[]{"int", "boolean", "void", "double", "int[]", "java.lang.String", "java.lang.String[][]"}) {
            assertEquals(ok, JavaNames.type(ok));
        }
        assertThrows(IllegalArgumentException.class, () -> JavaNames.type(null));
        assertThrows(IllegalArgumentException.class, () -> JavaNames.type("java.lang.String; drop"));
        assertThrows(IllegalArgumentException.class, () -> JavaNames.type("[]"));
    }

    // ---- mutations

    @Test
    void aMutationCallsAMethodAfterAnOptionalAccessorChain() {
        JavaMutation direct = JavaMutation.call("setText", JavaValue.string("hi"));
        JavaMutation nested = JavaMutation.on("getOptions", "setSpeed", JavaValue.integer(5));

        assertEquals(List.of(), direct.accessors());
        assertEquals("setText", direct.method());
        assertEquals(List.of("getOptions"), nested.accessors());
        assertEquals(1, nested.arguments().size());
        assertEquals(JavaValue.Kind.INTEGER, nested.arguments().get(0).kind());
        assertEquals("5", nested.arguments().get(0).text());
    }

    @Test
    void aMutationRejectsInjectionInAccessorsAndMethodNames() {
        assertThrows(IllegalArgumentException.class, () -> JavaMutation.on("get(); x", "set"));
        assertThrows(IllegalArgumentException.class, () -> JavaMutation.call("a.b"));
        assertThrows(IllegalArgumentException.class, () -> new JavaMutation(null, null, null));
    }

    @Test
    void aMutationCopiesItsLists() {
        List<JavaValue> arguments = new ArrayList<>(List.of(JavaValue.bool(true)));
        JavaMutation mutation = new JavaMutation(null, "setFlag", arguments);
        arguments.clear();

        assertEquals(1, mutation.arguments().size());
        assertThrows(UnsupportedOperationException.class, () -> mutation.arguments().add(JavaValue.nil()));
    }

    // ---- values

    @Test
    void nullStringsBecomeAnExplicitNullValueAndScalarsKeepTheirTextAndKind() {
        assertEquals(JavaValue.Kind.NULL, JavaValue.string(null).kind());
        assertEquals(JavaValue.Kind.STRING, JavaValue.string("a\"b").kind());
        assertEquals("a\"b", JavaValue.string("a\"b").text());
        assertEquals("true", JavaValue.bool(true).text());
        assertEquals("-7", JavaValue.integer(-7).text());
        assertEquals("java.lang.String", JavaValue.typedNull("java.lang.String").type());
    }

    @Test
    void literalKindsRequireTheirText() {
        for (JavaValue.Kind kind : new JavaValue.Kind[]{JavaValue.Kind.STRING, JavaValue.Kind.BOOLEAN, JavaValue.Kind.INTEGER,
                JavaValue.Kind.LONG, JavaValue.Kind.DOUBLE, JavaValue.Kind.CHARACTER}) {
            assertThrows(NullPointerException.class, () -> JavaValue.scalar(kind, null), kind.name());
        }
    }

    @Test
    void referencesEnumsAndCallsNeedLegalIdentifiersAndTypesWhereRequired() {
        assertEquals("button1", JavaValue.reference("button1").text());
        assertThrows(IllegalArgumentException.class, () -> JavaValue.reference("button 1"));
        assertThrows(IllegalArgumentException.class, () -> JavaValue.reference(null));
        assertThrows(NullPointerException.class, () -> new JavaValue(JavaValue.Kind.ENUM, null, "RED", null, null, null));
        assertThrows(NullPointerException.class, () -> new JavaValue(JavaValue.Kind.CONSTRUCT, null, null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> JavaValue.staticCall("com.example.Util", "do it"));
        assertThrows(IllegalArgumentException.class, () -> JavaValue.construct("com.example.Panel;"));
    }

    @Test
    void onlyConstructionsAndAccessorsMayCarryMutationsAndOnlyCallablesCarryArguments() {
        JavaMutation mutation = JavaMutation.call("setText", JavaValue.string("x"));

        assertEquals(1, JavaValue.object("com.example.Panel", List.of(), List.of(mutation)).mutations().size());
        assertThrows(IllegalArgumentException.class,
                () -> new JavaValue(JavaValue.Kind.STRING, null, "x", null, null, List.of(mutation)));
        assertThrows(IllegalArgumentException.class,
                () -> new JavaValue(JavaValue.Kind.STRING, null, "x", List.of(JavaValue.nil()), null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new JavaValue(JavaValue.Kind.LIST, null, null, null, List.of(new JavaValue.Entry(JavaValue.nil(), JavaValue.nil())), null));
    }

    @Test
    void anAccessorNeedsExactlyOneReceiver() {
        JavaValue receiver = JavaValue.reference("panel");
        JavaValue accessor = JavaValue.accessor("com.example.Options", receiver, "getOptions");

        assertEquals(JavaValue.Kind.ACCESSOR, accessor.kind());
        assertEquals(List.of(receiver), accessor.values());
        assertThrows(IllegalArgumentException.class,
                () -> new JavaValue(JavaValue.Kind.ACCESSOR, "com.example.Options", "getOptions", List.of(), null, null));
    }

    @Test
    void mapEntriesNeedBothAKeyAndAValueAndKeepTheirOrder() {
        assertThrows(NullPointerException.class, () -> new JavaValue.Entry(null, JavaValue.nil()));
        assertThrows(NullPointerException.class, () -> new JavaValue.Entry(JavaValue.nil(), null));

        JavaValue map = JavaValue.map(List.of(
                new JavaValue.Entry(JavaValue.string("b"), JavaValue.integer(2)),
                new JavaValue.Entry(JavaValue.string("a"), JavaValue.integer(1))));

        assertEquals("b", map.entries().get(0).key().text());
        assertEquals("a", map.entries().get(1).key().text());
    }

    @Test
    void sequencesKeepTheirElementsAndAreImmutable() {
        JavaValue list = JavaValue.sequence(JavaValue.Kind.LIST, "java.lang.String", List.of(JavaValue.string("x")));

        assertEquals(1, list.values().size());
        assertThrows(UnsupportedOperationException.class, () -> list.values().add(JavaValue.nil()));
    }

    // ---- annotations and designs

    @Test
    void annotationMembersAreSortedByNameAndValidated() {
        Map<String, JavaValue> members = new LinkedHashMap<>();
        members.put("value", JavaValue.string("v"));
        members.put("alpha", JavaValue.integer(1));

        JavaAnnotation annotation = new JavaAnnotation("com.example.Marker", members);

        assertEquals(List.of("alpha", "value"), List.copyOf(annotation.members().keySet()));
        assertThrows(UnsupportedOperationException.class, () -> annotation.members().clear());
        assertEquals(0, new JavaAnnotation("com.example.Marker", null).members().size());
        assertThrows(IllegalArgumentException.class, () -> new JavaAnnotation("com.example.Marker", Map.of("bad name", JavaValue.nil())));
        assertThrows(IllegalArgumentException.class, () -> new JavaAnnotation("Marker;", null));
    }

    @Test
    void aComponentConstructionMustBeAConstructOrAccessorWithoutOwnMutations() {
        assertThrows(IllegalArgumentException.class, () -> new ComponentDesign("root", JavaValue.string("x"), null, null));
        assertThrows(IllegalArgumentException.class, () -> new ComponentDesign("bad id", JavaValue.construct("com.example.Panel"), null, null));
        assertThrows(IllegalArgumentException.class, () -> new ComponentDesign("root",
                JavaValue.object("com.example.Panel", List.of(), List.of(JavaMutation.call("setText"))), null, null));
        assertThrows(NullPointerException.class, () -> new ComponentDesign("root", null, null, null));

        ComponentDesign ok = new ComponentDesign("root", JavaValue.construct("com.example.Panel"), null, null);
        assertEquals(List.of(), ok.children());
        assertEquals(List.of(), ok.mutations());
    }

    @Test
    void aDesignDefaultsToTheCurrentVersionAndAnEmptyConfiguration() {
        ComponentDesign root = new ComponentDesign("root", JavaValue.construct("com.example.Panel"), null, null);

        JavaDesign design = new JavaDesign(root);

        assertEquals(JavaDesign.CURRENT_VERSION, design.version());
        assertEquals(List.of(), design.annotations());
        assertEquals(List.of(), design.referencedComponents());
        assertEquals(JavaClassConfiguration.empty(), design.configuration());
        assertThrows(NullPointerException.class, () -> new JavaDesign(JavaDesign.CURRENT_VERSION, null, null));
        assertThrows(IllegalArgumentException.class, () -> new JavaDesign(0, root, null));
    }

    @Test
    void replacingTheConfigurationLeavesTheOriginalDesignUntouched() {
        JavaDesign design = new JavaDesign(new ComponentDesign("root", JavaValue.construct("com.example.Panel"), null, null));
        JavaClassConfiguration configuration = new JavaClassConfiguration(List.of("java.util.List"), null, null, null, null, null, null);

        JavaDesign changed = design.withConfiguration(configuration);

        assertEquals(List.of("java.util.List"), changed.configuration().imports());
        assertEquals(List.of(), design.configuration().imports());
        assertSame(design.root(), changed.root());
    }

    // ---- export options, result, exception

    @Test
    void defaultOptionsProduceAFactoryNamedCreateWithExplicitIdsOnly() {
        JavaExportOptions options = JavaExportOptions.defaults("com.example.gen", "Panel");

        assertEquals("create", options.methodName());
        assertEquals(JavaExportOptions.OutputStyle.FACTORY, options.outputStyle());
        assertEquals(JavaExportOptions.IdPolicy.EXPLICIT_ONLY, options.idPolicy());
        assertNull(options.moduleName());
    }

    @Test
    void optionsAreChangedThroughCopiesAndKeepEverythingElse() {
        JavaExportOptions base = JavaExportOptions.defaults("com.example.gen", "Panel");

        JavaExportOptions changed = base.asComponent().withModule("com.example.gen").withIds(JavaExportOptions.IdPolicy.PRESERVE_ALL);

        assertEquals(JavaExportOptions.OutputStyle.COMPONENT_SUBCLASS, changed.outputStyle());
        assertEquals("com.example.gen", changed.moduleName());
        assertEquals(JavaExportOptions.IdPolicy.PRESERVE_ALL, changed.idPolicy());
        assertEquals("Panel", changed.className());
        assertEquals(JavaExportOptions.OutputStyle.FACTORY, base.outputStyle(), "the original is unchanged");
    }

    @Test
    void optionsValidateEveryNameAndRequirePolicies() {
        assertThrows(IllegalArgumentException.class, () -> JavaExportOptions.defaults("com.example", "class"));
        assertThrows(IllegalArgumentException.class, () -> JavaExportOptions.defaults("com.example", "Panel").withModule("bad module"));
        assertThrows(IllegalArgumentException.class, () -> new JavaExportOptions("com.example", "Panel", "1create",
                JavaExportOptions.IdPolicy.EXPLICIT_ONLY, JavaExportOptions.OutputStyle.FACTORY, null));
        assertThrows(NullPointerException.class, () -> new JavaExportOptions("com.example", "Panel", "create", null,
                JavaExportOptions.OutputStyle.FACTORY, null));
    }

    @Test
    void aResultSortsItsFilesDedupesAndSortsTheRequiredModulesAndIsImmutable() {
        Map<String, String> files = new LinkedHashMap<>();
        files.put("z/Last.java", "last");
        files.put("a/First.java", "first");
        files.put("module-info.java", "module");
        JavaDesign design = new JavaDesign(new ComponentDesign("root", JavaValue.construct("com.example.Panel"), null, null));

        JavaExportResult result = new JavaExportResult(design, files, List.of("b.mod", "a.mod", "b.mod"));

        assertEquals(List.of("a/First.java", "module-info.java", "z/Last.java"), List.copyOf(result.files().keySet()));
        assertEquals(List.of("a.mod", "b.mod"), result.requiredModules());
        assertEquals("first", result.javaSource(), "the first source file, never module-info.java");
        assertThrows(UnsupportedOperationException.class, () -> result.files().clear());
    }

    @Test
    void aResultWithoutAnyJavaSourceHasNoPrimarySource() {
        JavaDesign design = new JavaDesign(new ComponentDesign("root", JavaValue.construct("com.example.Panel"), null, null));
        JavaExportResult result = new JavaExportResult(design, Map.of("module-info.java", "m", "notes.txt", "t"), List.of());

        assertThrows(NoSuchElementException.class, result::javaSource);
    }

    @Test
    void anExportExceptionNamesTheDesignPathInItsMessageAndKeepsTheCause() {
        RuntimeException cause = new RuntimeException("boom");

        JavaExportException failure = new JavaExportException("root.children[2]", "cannot construct", cause);

        assertEquals("root.children[2]", failure.path());
        assertEquals("root.children[2]: cannot construct", failure.getMessage());
        assertSame(cause, failure.getCause());
        assertInstanceOf(IllegalArgumentException.class, failure);
    }

    // ---- the exporter contract

    private static IComponentHierarchyBase<?, ?> component() {
        return (IComponentHierarchyBase<?, ?>) Proxy.newProxyInstance(
                ModelContractTest.class.getClassLoader(), new Class<?>[]{IComponentHierarchyBase.class}, (proxy, method, args) -> {
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    @Test
    void exportCapturesThenGeneratesAndMergesTheExtraConfigurationAfterTheCapturedOne() {
        JavaExportOptions options = JavaExportOptions.defaults("com.example", "Panel");
        JavaClassConfiguration captured = new JavaClassConfiguration(List.of("a.A"), null, null, null, null, List.of("first();"), null);
        JavaDesign design = new JavaDesign(new ComponentDesign("root", JavaValue.construct("com.example.Panel"), null, null))
                .withConfiguration(captured);
        List<JavaDesign> generated = new ArrayList<>();
        JavaSourceExporter exporter = new JavaSourceExporter() {
            @Override
            public JavaDesign capture(IComponentHierarchyBase<?, ?> component, JavaExportOptions opts) {
                return design;
            }

            @Override
            public JavaExportResult generate(JavaDesign d, JavaExportOptions opts) {
                generated.add(d);
                return new JavaExportResult(d, Map.of("Panel.java", "source"), List.of());
            }
        };
        JavaClassConfiguration extra = new JavaClassConfiguration(List.of("b.B"), null, null, null, null, List.of("second();"), null);

        JavaExportResult plain = exporter.export(component(), options);
        JavaExportResult merged = exporter.export(component(), options, extra);

        assertEquals("source", plain.javaSource());
        assertSame(design, generated.get(0), "the plain export generates exactly the captured design");
        assertEquals(List.of("a.A", "b.B"), merged.design().configuration().imports());
        assertEquals(List.of("first();", "second();"), merged.design().configuration().body());
        assertSame(design.root(), merged.design().root());
    }

    @Test
    void configurationValidatesImportsInterfacesAndModulesAndMergesEmptyConfigurationsToEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new JavaClassConfiguration(null, null, List.of("not valid"), null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new JavaClassConfiguration(null, null, null, null, null, null, List.of("a b")));
        assertEquals(JavaClassConfiguration.empty(), JavaClassConfiguration.empty().merge(JavaClassConfiguration.empty()));
        assertThrows(NullPointerException.class, () -> JavaClassConfiguration.empty().merge(null));
    }
}
