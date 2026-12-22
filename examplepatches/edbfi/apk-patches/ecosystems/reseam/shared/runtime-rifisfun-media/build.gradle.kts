// SPDX-License-Identifier: AGPL-3.0-or-later

// Shared Android runtime from runtime/rifisfun/media, compiled into this edition with its tests. Extensions that call
// it take it compileOnly; rif's patch module adds it once to reseamExtensions.
val runtime = rootDir.resolve("../../runtime/rifisfun/media")
the<SourceSetContainer>().named("main") { java.srcDir(runtime.resolve("src/main/java")) }
the<SourceSetContainer>().named("test") { java.srcDir(runtime.resolve("src/test/java")) }
// The app classes both editions compile against, never dexed.
the<SourceSetContainer>().named("stubs") { java.srcDir(rootDir.resolve("../../runtime/stubs/rifisfun/src/main/java")) }

dependencies {
    compileOnly(project(":shared:behaviour-reddit-media"))
    compileOnly(project(":shared:runtime-net-http"))
    testImplementation(project(":shared:behaviour-reddit-media"))
    testImplementation(project(":shared:runtime-net-http"))
}
