# JWebMP Java Generator Client

Java source configuration, annotations, internal capture records, and extension contracts for JWebMP Java source export. This module depends on JWebMP client contracts and contains no generator implementation or filesystem workflow.

- JavaDesign / ComponentDesign: versioned, immutable, ordered editable designs.
- JavaValue / JavaMutation / JavaAnnotation: structured constructors, state calls, references, values, and metadata.
- JavaSourceExporter / JavaExportOptions / JavaExportResult: public export boundary.
- JavaTypeAdapter / JavaCaptureContext: plugin-owned constructor and state mappings.
- JavaClassConfiguration and repeatable JavaImport / JavaField / JavaMethod / JavaBody / JavaClassAnnotation / JavaImplements / JavaModule: explicit source contributions.

See [rules](RULES.md), [contract](PACT.md), [guide](GUIDES.md), [implementation](IMPLEMENTATION.md), [glossary](GLOSSARY.md), and [integration map](docs/architecture/integration-map.md). Runtime generation is implemented by the sibling java-generator module. Java 25+, Maven 4; module com.jwebmp.java.generator.client; artifact com.jwebmp.plugins:java-generator-client.
