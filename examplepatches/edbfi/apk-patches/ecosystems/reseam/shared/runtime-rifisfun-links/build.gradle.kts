// SPDX-License-Identifier: AGPL-3.0-or-later

// Shared Android runtime from runtime/rifisfun/links, compiled into this edition. Extensions that call it take it
// compileOnly; rif's patch module adds it once to reseamExtensions.
val runtime = rootDir.resolve("../../runtime/rifisfun/links")
the<SourceSetContainer>().named("main") { java.srcDir(runtime.resolve("src/main/java")) }

dependencies {
    compileOnly(project(":shared:behaviour-reddit-links"))
    compileOnly(project(":shared:runtime-net-http"))
}
