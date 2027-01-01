
extension {
    name = "extensions/twitter.mpe"
}

android {
    namespace = "app.ra1nify.f4t.extension.twitter"

    defaultConfig {
        // Match host minSdk.
        minSdk = 28
    }
}

// Exclude unused Kotlin standard library.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk7")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk8")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-common")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

