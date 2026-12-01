import java.nio.charset.StandardCharsets

extension {
    name = "extensions/rambler-custom-endpoint.rve"
}

android {
    namespace = "dev.zioyre.ramblercustomendpoint"

    defaultConfig {
        minSdk = 26
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        checkOnly += "NewApi"
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = false
            isReturnDefaultValues = false
        }
    }
}

// AGP 9 built-in Kotlin adds kotlin-stdlib to every Android module. This extension is pure Java,
// so keep the stdlib out of the shipped dex (it would add ~2 MB and duplicate Gboard's own copy).
configurations.configureEach {
    if (name.endsWith("RuntimeClasspath") && !name.contains("UnitTest")) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains", module = "annotations")
    }
}

dependencies {
    // Zero runtime dependencies: pure Android SDK + java.* so the .rve stays small and immune
    // to Gboard's own R8-obfuscated AndroidX / OkHttp copies.
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}

tasks.withType<Test>().configureEach {
    systemProperty("robolectric.offline", System.getProperty("robolectric.offline") ?: "false")
    // Robolectric's native-runtime shims reflect into JDK internals on JDK 17+.
    jvmArgs(
        "--add-opens=java.base/java.io=ALL-UNNAMED",
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/java.util=ALL-UNNAMED",
        "--add-opens=java.base/java.net=ALL-UNNAMED",
        "--add-opens=java.base/java.nio=ALL-UNNAMED",
        "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
        "--add-exports=java.base/jdk.internal.access=ALL-UNNAMED",
    )
}

tasks.named("syncExtension") {
    dependsOn("lintDebug")
    doLast {
        val extensionDex = layout.buildDirectory.file(
            "morphe/extensions/rambler-custom-endpoint.rve",
        ).get().asFile
        check(extensionDex.isFile) {
            "Morphe extension dex was not generated: $extensionDex"
        }
        val dexText = String(extensionDex.readBytes(), StandardCharsets.ISO_8859_1)
        listOf(
            "Ldev/zioyre/ramblercustomendpoint/CustomEndpointConfig;",
            "Ldev/zioyre/ramblercustomendpoint/CustomEndpointRuntime;",
            "Ldev/zioyre/ramblercustomendpoint/CustomEndpointPreferenceLauncher;",
            "Ldev/zioyre/ramblercustomendpoint/CustomEndpointSettingsActivity;",
            "Ldev/zioyre/ramblercustomendpoint/ws/WebSocketClient;",
            "Ldev/zioyre/ramblercustomendpoint/audio/AudioStreamer;",
        ).forEach { descriptor ->
            check(dexText.contains(descriptor)) {
                "Morphe extension dex is missing required type: $descriptor"
            }
        }
        listOf("Landroidx/", "Lokhttp3/", "Lkotlin/").forEach { forbidden ->
            check(!dexText.contains(forbidden)) {
                "Morphe extension dex must stay dependency-free but references $forbidden"
            }
        }
    }
}
