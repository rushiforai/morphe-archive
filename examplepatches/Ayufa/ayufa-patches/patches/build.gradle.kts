group = "app.ayufa"

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

patches {
    about {
        name = "Ayufa Patches"
        description = "Custom Morphe patches by Ayufa for various apps (Simeji, Yahoo! Transit, KakaoTalk and Twitch: in-app settings with runtime toggles, Turbo playlist proxy, ad and promotion removal, VIP utilities and more)"
        source = "git@github.com:Ayufa/ayufa-patches.git"
        author = "Ayufa"
        contact = "https://github.com/Ayufa/ayufa-patches/issues"
        website = "https://github.com/Ayufa/ayufa-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    // Used by JsonGenerator.
    implementation(libs.gson)
    implementation(kotlin("metadata-jvm"))

    // Required due to smali, or build fails. Can be removed once smali is bumped.
    implementation(libs.guava)

    implementation(libs.morphe.patches.library) {
        // The patcher-provided classpath supplies the matching Smali revision.
        exclude(group = "com.github.MorpheApp.smali")
    }

    implementation(libs.apksig)

    // ELF symbol lookup for native patches.
    implementation(libs.jelf)

    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
