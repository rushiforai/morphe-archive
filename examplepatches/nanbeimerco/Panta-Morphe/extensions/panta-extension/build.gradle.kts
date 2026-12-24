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

dependencies {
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
