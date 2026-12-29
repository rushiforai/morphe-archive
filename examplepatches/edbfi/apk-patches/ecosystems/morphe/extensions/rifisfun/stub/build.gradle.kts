// SPDX-License-Identifier: AGPL-3.0-or-later
// Compile-only stand-ins for the app's classes the extension calls, some of which take Android's types.
plugins {
    id("com.android.library")
}

android {
    namespace = "app.edbfi.extension.rifisfun.stub"
    compileSdk = 34
    // The stubs both editions compile against, in runtime/stubs/, and the annotation Reseam reads the facades by.
    sourceSets.getByName("main").java.setSrcDirs(
        listOf("runtime/stubs/rifisfun", "facades/export").map { rootDir.resolve("../../$it/src/main/java") },
    )
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
