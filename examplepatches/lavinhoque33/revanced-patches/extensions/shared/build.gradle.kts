plugins {
    alias(libs.plugins.protobuf)
}

extension {
    name = "extensions/shared.mpe"
}

// The plugin renames every DEX to shared.mpe. Preserve secondary DEX files separately
// so the patcher can merge each one using its existing single-DEX extension API.
tasks.named<Sync>("syncExtension") {
    eachFile {
        val suffix = file.name.removePrefix("classes").removeSuffix(".dex")
        path = "shared$suffix.mpe"
    }
}

// The optional Downloads extension compiles against the same two ABI classes we ship here.
val offlinePlaybackAbi by configurations.creating {
    isCanBeConsumed = true
    isCanBeResolved = false
}
val offlinePlaybackAbiJar by tasks.registering(Jar::class) {
    archiveClassifier.set("offline-playback-abi")
    from(tasks.named<JavaCompile>("compileReleaseJavaWithJavac").flatMap { it.destinationDirectory }) {
        include("**/OfflinePlaybackEngine.class", "**/OfflinePlaybackEngine\$Listener.class")
    }
}
artifacts.add(offlinePlaybackAbi.name, offlinePlaybackAbiJar)

android {
    namespace = "app.morphe.extension"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        // The caption tests run code that logs through android.util.Log.
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("net.bytebuddy:byte-buddy:1.18.2")
    // UI regression tests execute the same Litho host checks as the extension.
    testImplementation(project(":extensions:shared:stub"))
    // The Android SDK has only stubs of org.json, which the caption translator tests need to run.
    testImplementation("net.sf.kxml:kxml2:2.3.0")
    testImplementation("org.json:json:20240303")
    compileOnly(libs.annotation)
    compileOnly(libs.preference)

    implementation(libs.androidx.javascriptengine)
    implementation(libs.androidx.webkit)
    implementation(libs.collections4)
    implementation(libs.gson)
    implementation(libs.lang3)
    implementation(libs.okhttp3)

    implementation(libs.nanohttpd)
    implementation(libs.protobuf.javalite)

    implementation(libs.hiddenapi)

    coreLibraryDesugaring(libs.desugar.jdk.libs)
    compileOnly(project(":extensions:shared:stub"))
}

protobuf {
    protoc {
        artifact = libs.protobuf.protoc.get().toString()
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("java") {
                    option("lite")
                }
            }
        }
    }
}
