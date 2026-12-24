// SPDX-License-Identifier: AGPL-3.0-or-later

reseamStrings {
    objectName = "app.edbfi.patches.rifisfun.RifPatchStrings"
}

dependencies {
    compileOnly(project(":shared:xml:patch"))
    testImplementation(project(":shared:xml:patch"))
    testImplementation(libs.junit)
}

// Patch-time Java from behaviour/patch/, which Morphe's patches compile too, with its JUnit 4 tests.
for (root in listOf("common", "rifisfun")) {
    val source = rootDir.resolve("../../behaviour/patch/$root/src")
    the<SourceSetContainer>().named("main") { java.srcDir(source.resolve("main/java")) }
    the<SourceSetContainer>().named("test") { java.srcDir(source.resolve("test/java")) }
}
// The XML the tests read.
the<SourceSetContainer>().named("test") { for (set in listOf("main", "test")) java.srcDir(rootDir.resolve("../../behaviour/patch/xml/dom/src/$set/java")) }
