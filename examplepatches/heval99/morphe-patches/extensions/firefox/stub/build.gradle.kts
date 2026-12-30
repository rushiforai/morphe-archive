// Compile-time stubs of the Firefox (Fenix) tab classes that the Firefox extension reads. Only the
// signatures matter (they match Firefox 162.0.2's dex, and the patch checks each one); the app provides
// the real classes at runtime. Nested under an extension project, so the settings plugin includes it
// without turning it into an extension (.mpe).
plugins {
    `java-library`
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}
