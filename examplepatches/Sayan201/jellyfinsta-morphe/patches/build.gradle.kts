plugins {
    id("ru.vyarus.animalsniffer")
}

group = "app.jellyfinsta"

// Gradle orders smali's commit hashes as versions, so older transitive revisions can win.
val smaliRevision = libs.versions.smali.get()
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "com.github.MorpheApp.smali") useVersion(smaliRevision)
    }
}

patches {
    about {
        name = "Jellyfinsta"
        description = "Jellyfinsta Morphe patches for Instagram featuring Liquid Glass navigation dock and essentials"
        source = "git@github.com:Sayan201/jellyfinsta-morphe.git"
        author = "Sayan201"
        contact = ""
        website = "https://github.com/Sayan201/jellyfinsta-morphe"
        license = "GNU General Public License v3.0"
    }
}

dependencies {
    // Patch code runs inside Morphe Manager on Android 29+ (API 29 + D8 backports).
    add("signature", "com.toasttab.android:gummy-bears-api-29:0.15.0@signature")

    compileOnly("com.github.REAndroid:ARSCLib:a28c6fb2a7")

    // Used by JsonGenerator.
    implementation(libs.gson)

    implementation(libs.morphe.patches.library)

    testImplementation(kotlin("test"))
}

tasks {
    matching { it.name == "check" || it.name == "buildAndroid" || it.name == "jar" }.configureEach {
        dependsOn("animalsnifferMain")
    }

    register<JavaExec>("checkStringResources") {
        description = "Checks resource strings for invalid formatting"

        dependsOn(compileKotlin)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.resource.CheckStringKt")
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }
    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
