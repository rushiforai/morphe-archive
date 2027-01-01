// Root build configuration for nich87-patches

// Extension bundles are consumed as independent dex inputs by Morphe. The
// Android plugin adds Kotlin's runtime to every extension project even though
// these Java-only modules do not need to ship it. Keep those shared runtime
// classes in the patch bundle's root dex so each extension remains unique.
subprojects {
    if (path.startsWith(":extensions:")) {
        configurations.configureEach {
            exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
            exclude(group = "org.jetbrains", module = "annotations")
        }
    }
}
