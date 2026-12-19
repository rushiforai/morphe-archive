// Compile-time stub of the Kotlin runtime type that the Sofascore extension implements (the
// "Frosted glass" draw callbacks). Only the signature matters; Sofascore's dex provides the real
// kotlin.jvm.functions.Function1 at runtime. Nested under an extension project, so the settings
// plugin includes it without turning it into an extension (.mpe).
plugins {
    `java-library`
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}
