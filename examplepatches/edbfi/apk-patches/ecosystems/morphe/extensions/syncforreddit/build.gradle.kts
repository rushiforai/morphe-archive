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
}

// Real OkHttp for the tests, which need it ahead of the stub's okhttp3 stand-ins. It needs kotlin-stdlib.
val okhttp = configurations.create("okhttp") { isCanBeConsumed = false }

// AGP's built-in Kotlin adds kotlin-stdlib to every Android module; this one is plain Java.
configurations.matching { it != okhttp }.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}

// AGP sets the test tasks' classpaths when it creates them, after this script.
afterEvaluate {
    tasks.withType<JavaCompile>().matching { "UnitTest" in it.name }.configureEach {
        classpath = okhttp + classpath
    }
    tasks.withType<Test>().configureEach {
        classpath = okhttp + classpath
    }
}

dependencies {
    compileOnly(project(":extensions:syncforreddit:stub"))
    // Lets tests load extension classes that implement the app's types; they never call the stubs.
    testImplementation(project(":extensions:syncforreddit:stub"))
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    okhttp(libs.okhttp)
}

extension {
    // Not the plugin's default, extensions/syncforreddit.mpe: another bundle could have a file there, and bundles
    // loaded together share one class loader. ExtensionPatch.kt reads it from this path.
    name = "extensions/edbfi/syncforreddit.mpe"
}
