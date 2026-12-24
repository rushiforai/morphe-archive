// SPDX-License-Identifier: AGPL-3.0-or-later

// Everything the patches add to Sync beyond :shared:common, in one DEX file: the facades the hooks call and what only Sync
// uses of behaviour/ and runtime/, with the tests.
for (root in listOf("facades/syncforreddit", "behaviour/app/syncforreddit", "runtime/syncforreddit")) {
    val source = rootDir.resolve("../../$root/src")
    the<SourceSetContainer>().named("main") { java.srcDir(source.resolve("main/java")) }
    the<SourceSetContainer>().named("test") { java.srcDir(source.resolve("test/java")) }
}
// The app classes both editions compile against, never dexed.
the<SourceSetContainer>().named("stubs") { java.srcDir(rootDir.resolve("../../runtime/stubs/syncforreddit/src/main/java")) }

dependencies {
    compileOnly(project(":shared:common"))
    // Sync bundles OkHttp, so the extension calls the app's copy.
    compileOnly(libs.okhttp)
    // Sync added OkHttp's Call to its copy of Volley's Request.
    "stubsCompileOnly"(libs.okhttp)
    testImplementation(project(":shared:common"))
    testImplementation(libs.okhttp)
    testImplementation(libs.org.json)
}
