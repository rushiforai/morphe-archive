// SPDX-License-Identifier: AGPL-3.0-or-later
extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
    // rif is fun's own minSdk.
    defaultConfig.minSdk = 21
    // Lets unit tests reach code that logs with android.util.Log.
    testOptions.unitTests.isReturnDefaultValues = true
    // Shared behaviour, compiled in from behaviour/ with its tests; lint checks it against this app's minSdk.
    for (leaf in listOf("reddit/api", "reddit/media", "reddit/links", "imgur/api", "redgifs/api")) {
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
        "rifisfun/api",
        "rifisfun/imgur",
        "rifisfun/links",
        "rifisfun/media",
    )
    for (leaf in runtimeLeaves) {
        val runtime = rootDir.resolve("../../runtime/$leaf")
        sourceSets.getByName("main").java.srcDir(runtime.resolve("src/main/java"))
        sourceSets.getByName("test").java.srcDir(runtime.resolve("src/test/java"))
    }
}

// Keep the Java extension free of Kotlin on every classpath: rif ships no Kotlin, and unlike Sync's extension this one
// compiles against nothing that needs kotlin-stdlib, so a stray kotlin.* reference fails the build, not the app.
configurations.named("implementation") {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}

dependencies {
    compileOnly(project(":extensions:rifisfun:stub"))
    // Lets tests load extension classes that implement the app's types; they never call the stubs.
    testImplementation(project(":extensions:rifisfun:stub"))
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
}

extension {
    // Not the plugin's default, extensions/rifisfun.mpe: another bundle could have a file there, and bundles loaded
    // together share one class loader. ExtensionPatch.kt reads it from this path.
    name = "extensions/edbfi/rifisfun.mpe"
}
