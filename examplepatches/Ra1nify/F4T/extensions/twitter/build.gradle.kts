
extension {
    name = "extensions/twitter.mpe"
}

android {
    namespace = "app.ra1nify.f4t.extension.twitter"

    defaultConfig {
        // Match the host minSdk so R8 does not synthesize default-package API bridge
        // classes that collide with host classes in the patched APK.
        minSdk = 28
    }
}

// The Kotlin standard library is unused here and would add ~2 MB to every patched APK.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk7")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk8")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-common")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

