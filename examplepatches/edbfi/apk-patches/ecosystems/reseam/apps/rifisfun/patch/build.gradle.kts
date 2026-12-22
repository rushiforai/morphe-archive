// SPDX-License-Identifier: AGPL-3.0-or-later

reseamStrings {
    objectName = "app.edbfi.patches.rifisfun.RifPatchStrings"
}

tasks.processResources {
    from("src/main/strings/values/strings.xml") {
        into("edbfi/rifisfun")
    }
}

dependencies {
    add("reseamExtensions", project(":shared:imgur"))
    add("reseamExtensions", project(":shared:runtime-net-http"))
    add("reseamExtensions", project(":shared:runtime-reddit-api"))
    add("reseamExtensions", project(":shared:runtime-reddit-media"))
    add("reseamExtensions", project(":shared:runtime-redgifs-api"))
    add("reseamExtensions", project(":shared:runtime-rifisfun-links"))
    add("reseamExtensions", project(":shared:runtime-rifisfun-media"))
    add("reseamExtensions", project(":shared:behaviour-reddit-links"))
    add("reseamExtensions", project(":shared:behaviour-reddit-api"))
    add("reseamExtensions", project(":shared:behaviour-reddit-media"))
    add("reseamExtensions", project(":shared:behaviour-imgur-api"))
    add("reseamExtensions", project(":shared:behaviour-redgifs-api"))
    add("testImplementation", libs.junit)
}

// Patch-time Java from behaviour/patch/, which Morphe's patches and the Sync module compile too. Its JUnit 4 tests run
// here.
for (leaf in listOf("reddit/oauth", "imgur/options")) {
    val behaviour = rootDir.resolve("../../behaviour/patch/$leaf")
    the<SourceSetContainer>().named("main") { java.srcDir(behaviour.resolve("src/main/java")) }
    the<SourceSetContainer>().named("test") { java.srcDir(behaviour.resolve("src/test/java")) }
}
