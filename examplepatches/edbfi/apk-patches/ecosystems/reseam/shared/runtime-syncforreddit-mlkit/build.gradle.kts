// SPDX-License-Identifier: AGPL-3.0-or-later

// Shared Android runtime from runtime/syncforreddit/mlkit, compiled into this edition. Extensions that call it take it
// compileOnly; Sync's patch module adds it once to reseamExtensions.
val runtime = rootDir.resolve("../../runtime/syncforreddit/mlkit")
the<SourceSetContainer>().named("main") { java.srcDir(runtime.resolve("src/main/java")) }
// The app classes both editions compile against, never dexed.
the<SourceSetContainer>().named("stubs") { java.srcDir(rootDir.resolve("../../runtime/stubs/syncforreddit/src/main/java")) }

dependencies {
    compileOnly(project(":shared:behaviour-mlkit-messages"))
}
