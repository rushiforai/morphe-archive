// SPDX-License-Identifier: AGPL-3.0-or-later

// Shared Android runtime from runtime/syncforreddit/websitepreviews, compiled into this edition with its tests.
// Extensions that call it take it compileOnly; Sync's patch module adds it once to reseamExtensions.
val runtime = rootDir.resolve("../../runtime/syncforreddit/websitepreviews")
the<SourceSetContainer>().named("main") { java.srcDir(runtime.resolve("src/main/java")) }
the<SourceSetContainer>().named("test") { java.srcDir(runtime.resolve("src/test/java")) }

dependencies {
    compileOnly(project(":shared:behaviour-web-previews"))
    compileOnly(project(":shared:behaviour-tenor-api"))
    compileOnly(project(":shared:runtime-net-http"))
    compileOnly(project(":shared:runtime-syncforreddit-imageserver"))
    // Sync bundles OkHttp, so the runtime calls the app's copy.
    compileOnly(libs.okhttp)
    testImplementation(project(":shared:behaviour-web-previews"))
    testImplementation(project(":shared:behaviour-tenor-api"))
    testImplementation(project(":shared:runtime-net-http"))
    testImplementation(project(":shared:runtime-syncforreddit-imageserver"))
    testImplementation(libs.okhttp)
}
