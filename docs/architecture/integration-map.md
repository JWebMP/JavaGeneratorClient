# Client integration map

```mermaid
flowchart LR
    Builder[Frontend editor / host] --> API[JavaSourceExporter / options / result]
    Config[Java annotations / class configuration] --> Generator
    Generator[Sibling java-generator] --> Model[Internal immutable capture records]
    Plugins[Plugin-owned adapters] --> SPI[JavaTypeAdapter / JavaCaptureContext]
    API --> ComponentJSON[JWebMP component JSON]
    Generator --> SPI
    API --> Model
    Model --> JWebMP[JWebMP client contracts]
```

The client owns portable contracts. The generator owns capture, source emission, JSON IO, and explicit filesystem output. Plugin libraries provide adapters without pulling in the exporter implementation.
