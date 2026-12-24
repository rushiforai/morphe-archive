extension {
    name = "extensions/snapchat.mpe"
}

android {
    namespace = "fr.josselinonduty.snapchat"
}

// Compile-only stubs mirroring Snapchat 14.33.1.0's obfuscated RecyclerView descriptors (han0,
// abn0, jan0, RecyclerView). Not packaged; the app's classes satisfy them at runtime.
dependencies {
    compileOnly(files("stubs/snap-adapter-stubs.jar"))
}

// Keep UTF-8 literals (→, ·, —, ×, ✓, ▲ …) intact when building on Windows.
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
