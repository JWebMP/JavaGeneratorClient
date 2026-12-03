# Client guide

Depend on com.jwebmp.plugins:java-generator-client when annotating component definitions, configuring source contributions, or implementing adapters. Require com.jwebmp.java.generator.client in module-info.java. JavaDesign is the internal capture model; the frontend uses ordinary component JSON through JavaSourceExporter.exportJson().

Use repeatable JavaImport, JavaClassAnnotation, JavaImplements, JavaField, JavaMethod, JavaBody, and JavaModule annotations on a component class. JavaClassConfiguration supplies the same contributions programmatically and is merged after annotation contributions. Body statements use the alias component for the reconstructed root. These are explicit Java code; JavaValue strings remain literals. See the generator guide for complete examples and factory/subclass semantics.

Use JavaValue.string(), integer(), bool(), construct(), reference(), map(), sequence(), and typedNull() to represent data. Use JavaMutation.call() for setters and on() for mutable collection accessors. Reference IDs must resolve to components in the same design.

Implement JavaTypeAdapter for non-default constructors or private state without public setters. Return structured construction, list handledProperties(), and use JavaCaptureContext to recurse into values and component references. Register it in both module-info.java and META-INF/services, or pass it explicitly to the runtime generator.

See the sibling [generator guide](../java-generator/GUIDES.md) for source generation, JSON persistence, CLI use, and safe file writing.
