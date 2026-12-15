# Contributing

Use the `dev` branch for changes. Preserve exact build compatibility and fail closed if a bytecode or resource target changes. Reuse existing helpers instead of duplicating implementations; remove superseded code. Keep patch names stable, descriptions concise and categories ordered. The U+200B prefixes on non-General category names intentionally control Manager's category ordering without adding visual indentation.

Build with JDK 21 and the checked-in wrapper. Do not commit original APKs, extracted resources, signing keys, tokens, camera logs or local Gradle configuration. Add reproducible tests and describe the device/app build actually tested. A successful MPP compilation is not a runtime test.

Use conventional commits (`fix:`, `feat:`, `chore:`). After testing a pre-release, merge dev to main without squashing release history. Use the upstream Morphe template release automation. Generated metadata and release changelogs are managed by that automation.

By contributing, you agree to license your contribution under GPL-3.0. Only contribute code or material you have rights to distribute.
