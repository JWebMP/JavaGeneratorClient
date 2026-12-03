# Client rules

1. Keep dependencies directed toward JWebMP client contracts; never depend on java-generator, core, Angular, or WebAwesome implementations.
2. Use immutable records and copy all input lists/maps. Ordered children/mutations remain ordered.
3. Validate Java names at model boundaries. JavaValue holds structured component data and never treats literals as source. Explicit JavaClassConfiguration and Java source annotations hold author-supplied code separately.
4. Reject unsupported design versions. Preserve null values through typed NULL JavaValue records rather than null list entries.
5. Component IDs identify references inside a design, not a user, tenant, permission, or runtime capability.
6. Adapters must declare constructor-managed fields. Register ServiceLoader adapters in both JPMS provides and META-INF/services. Give overlapping adapters distinct priorities.
7. Keep main/test packages separate and open design model packages to tools.jackson.databind for record persistence. Keep optional host bootstrap separate from all model APIs.
8. Verify model invariants with focused contract tests. Do not commit, revert, or run Maven clean.
