// SPDX-License-Identifier: AGPL-3.0-or-later

// Shared Android runtime from runtime/syncforreddit/imageserver, compiled into this edition with its tests. Extensions
// that call it take it compileOnly; Sync's patch module adds it once to reseamExtensions.
val runtime = rootDir.resolve("../../runtime/syncforreddit/imageserver")
the<SourceSetContainer>().named("main") { java.srcDir(runtime.resolve("src/main/java")) }
the<SourceSetContainer>().named("test") { java.srcDir(runtime.resolve("src/test/java")) }

dependencies {
    // Sync bundles OkHttp, so the runtime calls the app's copy.
    compileOnly(libs.okhttp)
}
