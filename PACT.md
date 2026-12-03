# Client contract

Define Java source configurations, annotations, internal capture records, and plugin mapping contracts without depending on the generator or concrete JWebMP component implementation. Preserve child ordering and immutable records. Keep explicit source contributions separate from component values. No source emission, file writing, or Git operations. JavaSourceExporter offers component and JSON entrypoints; its default JSON reader uses the existing client reconstruction contract, while the runtime generator configures the concrete core Jackson module.

Keep public design changes versioned. Adapters belong to the library that understands custom constructors/state. Generated Java must not require this client module.

Do not commit, revert, or run Maven clean. See [rules](RULES.md) and [integration map](docs/architecture/integration-map.md).
