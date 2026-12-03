# Client ownership

model/ owns the internal document grammar, name validation, immutable collection copying, structured annotations, constructor/accessor values, mutations, and component references. The root package owns exporter options/results/errors/contracts and JavaClassConfiguration. annotations/ owns repeatable source contribution annotations. spi/ owns custom construction/state capture contracts.

The client does not capture component state, discover providers, generate source, or write files. The exporter contract's default JSON method delegates to IComponentBase.from, which constructs components. JavaGeneratorClientBootstrap is an optional explicit GuicedEE entrypoint required by the module baseline; model APIs do not call it.

Main module: com.jwebmp.java.generator.client. Test module: com.jwebmp.java.generator.client.test. Tests cover invalid names/versions and immutable design collections. Both new artifacts are managed by the JWebMP BOM and included in DevSuite's jwebmp profile.
