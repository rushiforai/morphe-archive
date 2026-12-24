// SPDX-License-Identifier: AGPL-3.0-or-later

reseamStrings {
    objectName = "app.edbfi.patches.syncforreddit.SyncPatchStrings"
}

dependencies {
    compileOnly(project(":shared:xml:patch"))
    testImplementation(project(":shared:xml:patch"))
    testImplementation(libs.junit)
}

// Patch-time Java from behaviour/patch/, which Morphe's patches compile too, with its JUnit 4 tests. The rif module runs
// the shared ones.
for (root in listOf("common", "syncforreddit")) {
    the<SourceSetContainer>().named("main") { java.srcDir(rootDir.resolve("../../behaviour/patch/$root/src/main/java")) }
}
the<SourceSetContainer>().named("test") { java.srcDir(rootDir.resolve("../../behaviour/patch/syncforreddit/src/test/java")) }
// The XML the tests read.
the<SourceSetContainer>().named("test") { for (set in listOf("main", "test")) java.srcDir(rootDir.resolve("../../behaviour/patch/xml/dom/src/$set/java")) }
