// SPDX-License-Identifier: AGPL-3.0-or-later
extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
    // Sync's own minSdk.
    defaultConfig.minSdk = 23
    // Lets unit tests reach code that logs with android.util.Log.
    testOptions.unitTests.isReturnDefaultValues = true
    // Shared behaviour, compiled in from behaviour/ with its tests; lint checks it against this app's minSdk.
    for (leaf in listOf("reddit/api", "reddit/media", "reddit/links", "imgur/api", "redgifs/api", "tenor/api", "web/previews", "mlkit/messages")) {
        val behaviour = rootDir.resolve("../../behaviour/app/$leaf")
        sourceSets.getByName("main").java.srcDir(behaviour.resolve("src/main/java"))
        sourceSets.getByName("test").java.srcDir(behaviour.resolve("src/test/java"))
    }
    // Shared Android runtime, compiled in from runtime/ with its tests. Smali calls only this extension's classes,
    // so R8 keeps the runtime classes they use.
    val runtimeLeaves = listOf(
        "net/http",
        "reddit/api",
        "reddit/media",
        "redgifs/api",
        "syncforreddit/gfycat",
        "syncforreddit/links",
        "syncforreddit/mlkit",
        "syncforreddit/network",
        "syncforreddit/imageserver",
        "syncforreddit/settingssearch",
        "syncforreddit/tenor",
        "syncforreddit/websitepreviews",
        // Tests only (no main sources): ImageClientTest, the image client as both editions' hooks build it.
        "syncforreddit/imageclient",
    )
    for (leaf in runtimeLeaves) {
        val runtime = rootDir.resolve("../../runtime/$leaf")
        sourceSets.getByName("main").java.srcDir(runtime.resolve("src/main/java"))
        sourceSets.getByName("test").java.srcDir(runtime.resolve("src/test/java"))
    }
}

// Keep the Java extension's DEX free of Kotlin. Excluding kotlin-stdlib only from the variants' runtime classpaths
// leaves it on the compile, test and Android lint classpaths, where OkHttp's signatures need it. Extension code must
// not use kotlin.* itself: Sync's own Kotlin is shrunk, so such a reference would fail at runtime.
extensions.configure<com.android.build.api.variant.ApplicationAndroidComponentsExtension> {
    onVariants { variant ->
        variant.runtimeConfiguration.exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    }
}

dependencies {
    compileOnly(project(":extensions:syncforreddit:stub"))
    // Sync bundles OkHttp, so the extension calls the app's copy.
    compileOnly(libs.okhttp)
    // Lets tests load extension classes that implement the app's types; they never call the stubs.
    testImplementation(project(":extensions:syncforreddit:stub"))
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    testImplementation(libs.okhttp)
}

extension {
    // Not the plugin's default, extensions/syncforreddit.mpe: another bundle could have a file there, and bundles
    // loaded together share one class loader. ExtensionPatch.kt reads it from this path.
    name = "extensions/edbfi/syncforreddit.mpe"
}
