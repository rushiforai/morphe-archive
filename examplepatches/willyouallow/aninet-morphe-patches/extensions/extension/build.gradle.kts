extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.aninetmod.extension"
    buildFeatures {
        buildConfig = false
        resValues = false
    }
    sourceSets.getByName("main") {
        res.setSrcDirs(emptyList<String>())
        manifest.srcFile("src/main/AndroidManifest.xml")
    }
}

// AAPT2 is an x86-64-only binary and cannot execute on arm64 Termux / Android.
// The extension carries no resources, so tasks that need it are disabled.
tasks.configureEach {
    if (name.startsWith("processReleaseResources") ||
        name.startsWith("mergeReleaseResources") ||
        name.startsWith("linkReleaseResources")
    ) {
        enabled = false
    }
}

// Make whatever consumes the resource output tolerate the missing artefact.
tasks.withType<com.android.build.gradle.tasks.ProcessAndroidResources>().configureEach {
    isEnabled = false
}

// AAPT2 would normally emit aapt_rules.txt for R8. Since it cannot run here, supply it.
tasks.matching { it.name == "minifyReleaseWithR8" }.configureEach {
    doFirst {
        val f = layout.buildDirectory
            .file("intermediates/aapt_proguard_file/release/processReleaseResources/aapt_rules.txt")
            .get().asFile
        f.parentFile.mkdirs()
        if (!f.exists()) f.writeText("# no resources\n")
    }
}
