// SPDX-License-Identifier: AGPL-3.0-or-later

reseamStrings {
    objectName = "app.edbfi.patches.rifisfun.RifPatchStrings"
}

dependencies {
    compileOnly(project(":shared:app:patch"))
    testImplementation(project(":shared:app:patch"))
    testImplementation(libs.junit)
}

// Patch-time Java from behaviour/patch/, which Morphe's patches compile too, with its JUnit 4 tests.
val shared = rootDir.resolve("../../behaviour/patch")
sourceSets.named("main") { java.srcDir(shared.resolve("rifisfun/src/main/java")) }
sourceSets.named("test") {
    java.srcDir(shared.resolve("rifisfun/src/test/java"))
    // The XML the tests read.
    for (set in listOf("main", "test")) java.srcDir(shared.resolve("xml/dom/src/$set/java"))
}
