import java.nio.charset.StandardCharsets

extension {
    name = "extensions/panta-mozkey.rve"
}

android {
    namespace = "dev.mozkey.bridge"

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    testOptions {
        unitTests.all {
            it.maxHeapSize = "2g"
        }
    }

    lint {
        abortOnError = false
    }
}

// Gboard's settings page, only to compile FitSettingsFragment against (see src/stubs).
val androidJar = files(
    provider {
        project.extensions
            .getByType(com.android.build.api.variant.AndroidComponentsExtension::class.java)
            .sdkComponents.bootClasspath.get()
    },
)
val compileStubs = tasks.register<JavaCompile>("compileStubs") {
    source = fileTree("src/stubs/java")
    classpath = androidJar
    destinationDirectory = layout.buildDirectory.dir("stubs/classes")
    sourceCompatibility = "11"
    targetCompatibility = "11"
}
val stubsJar = tasks.register<Jar>("stubsJar") {
    from(compileStubs.flatMap { it.destinationDirectory })
    include("com/google/**")
    archiveFileName = "stubs.jar"
    destinationDirectory = layout.buildDirectory.dir("stubs")
}

dependencies {
    compileOnly(files(stubsJar))
    // Gboard's own copy is used: TypoStatusPreference is a Preference.
    compileOnly("androidx.preference:preference:1.2.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

tasks.named("syncExtension") {
    doLast {
        val extensionDex = layout.buildDirectory.asFileTree.matching {
            include("**/extensions/panta-mozkey.rve")
        }.singleOrNull() ?: throw GradleException("Panta Mozkey extension dex was not generated")
        val dexText = String(extensionDex.readBytes(), StandardCharsets.ISO_8859_1)
        check(!dexText.contains("Lcom/android/tools/r8/RecordTag;")) {
            "Panta extension dex contains record classes without the required D8 global synthetic"
        }
    }
}
