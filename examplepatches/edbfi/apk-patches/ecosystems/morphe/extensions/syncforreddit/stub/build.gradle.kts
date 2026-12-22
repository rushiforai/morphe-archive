// SPDX-License-Identifier: AGPL-3.0-or-later
// Compile-only stand-ins for the app's classes the extension calls.
plugins {
    id("com.android.library")
}

android {
    namespace = "app.edbfi.extension.syncforreddit.stub"
    compileSdk = 34
    // With the stubs both editions compile against, in runtime/stubs/.
    sourceSets.getByName("main").java.srcDir(rootDir.resolve("../../runtime/stubs/syncforreddit/src/main/java"))
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
