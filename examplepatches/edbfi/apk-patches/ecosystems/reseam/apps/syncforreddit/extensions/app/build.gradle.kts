// SPDX-License-Identifier: AGPL-3.0-or-later

// Everything the patches add to Sync beyond :shared:common, in one DEX file: this edition's hooks and the behaviour/
// and runtime/ leaves only Sync uses, with their tests.
for (leaf in listOf(
    "behaviour/app/mlkit/messages",
    "behaviour/app/tenor/api",
    "behaviour/app/web/previews",
    "runtime/syncforreddit/gfycat",
    "runtime/syncforreddit/links",
    "runtime/syncforreddit/mlkit",
    "runtime/syncforreddit/network",
    "runtime/syncforreddit/imageserver",
    "runtime/syncforreddit/settingssearch",
    "runtime/syncforreddit/tenor",
    "runtime/syncforreddit/websitepreviews",
    // Tests only (no main sources): ImageClientTest, the image client as both editions' hooks build it.
    "runtime/syncforreddit/imageclient",
)) {
    val source = rootDir.resolve("../../$leaf")
    the<SourceSetContainer>().named("main") { java.srcDir(source.resolve("src/main/java")) }
    the<SourceSetContainer>().named("test") { java.srcDir(source.resolve("src/test/java")) }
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
