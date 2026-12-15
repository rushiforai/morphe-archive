extension {
    name = "extensions/keyboard.mpe"
}

android {
    namespace = "app.ra1nify.f4t.extension.keyboard"
}

// The Kotlin standard library is unused here and would add ~2 MB to every patched APK.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk7")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk8")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
