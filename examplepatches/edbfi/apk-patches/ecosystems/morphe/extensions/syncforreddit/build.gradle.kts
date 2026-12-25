// SPDX-License-Identifier: AGPL-3.0-or-later
extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
    // Sync's own minSdk.
    defaultConfig.minSdk = 23
    // Lets unit tests reach code that logs with android.util.Log.
    testOptions.unitTests.isReturnDefaultValues = true
    // What the patches' hooks call and the code behind it, shared with Reseam, with its tests. Lint checks it against
    // this app's minSdk. Smali calls only this extension's own classes, so R8 keeps what they use.
    for (root in listOf(
        "facades/syncforreddit",
        "behaviour/app/common",
        "behaviour/app/syncforreddit",
        "runtime/common",
        "runtime/syncforreddit",
    )) {
        val source = rootDir.resolve("../../$root/src")
        sourceSets.getByName("main").java.srcDir(source.resolve("main/java"))
        // rif's extension runs the common tests.
        if (!root.endsWith("/common")) sourceSets.getByName("test").java.srcDir(source.resolve("test/java"))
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
