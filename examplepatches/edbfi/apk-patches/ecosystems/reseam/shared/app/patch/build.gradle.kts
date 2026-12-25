// SPDX-License-Identifier: AGPL-3.0-or-later

// Patch-time Java for both apps from behaviour/patch/, which Morphe's patches compile too, with its JUnit 4 tests, and
// what reads it over Reseam's bytecode and XML.
for (root in listOf("common", "xml/nodes")) {
    val source = rootDir.resolve("../../behaviour/patch/$root/src")
    sourceSets.named("main") { java.srcDir(source.resolve("main/java")) }
    sourceSets.named("test") { java.srcDir(source.resolve("test/java")) }
}

dependencies {
    testImplementation(libs.junit)
}
