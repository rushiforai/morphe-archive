// SPDX-License-Identifier: AGPL-3.0-or-later

// Shared Android runtime from runtime/syncforreddit/links, compiled into this edition. Extensions that call it take it
// compileOnly; Sync's patch module adds it once to reseamExtensions.
val runtime = rootDir.resolve("../../runtime/syncforreddit/links")
the<SourceSetContainer>().named("main") { java.srcDir(runtime.resolve("src/main/java")) }

dependencies {
    compileOnly(project(":shared:behaviour-reddit-links"))
    compileOnly(project(":shared:runtime-net-http"))
}
