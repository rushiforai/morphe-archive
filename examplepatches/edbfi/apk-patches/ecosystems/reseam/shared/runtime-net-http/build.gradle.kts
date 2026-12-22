// SPDX-License-Identifier: AGPL-3.0-or-later

// Shared Android runtime from runtime/net/http, compiled into this edition with its tests. Extensions that call it
// take it compileOnly; each app's patch module adds it once to reseamExtensions.
val runtime = rootDir.resolve("../../runtime/net/http")
the<SourceSetContainer>().named("main") { java.srcDir(runtime.resolve("src/main/java")) }
the<SourceSetContainer>().named("test") { java.srcDir(runtime.resolve("src/test/java")) }
