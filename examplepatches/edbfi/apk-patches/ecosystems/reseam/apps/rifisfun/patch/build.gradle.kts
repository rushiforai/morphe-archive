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
    add("reseamExtensions", project(":shared:redgifs"))
    add("reseamExtensions", project(":shared:imgur"))
    add("reseamExtensions", project(":shared:behaviour-reddit-links"))
    add("reseamExtensions", project(":shared:behaviour-reddit-api"))
    add("reseamExtensions", project(":shared:behaviour-reddit-media"))
    add("reseamExtensions", project(":shared:behaviour-imgur-api"))
    add("reseamExtensions", project(":shared:behaviour-redgifs-api"))
    add("testImplementation", "junit:junit:4.13.2")
}

// Patch-time Java from behaviour/patch/reddit/oauth, which Morphe's patches and the Sync module compile too. Its JUnit 4
// tests run here.
val oauth = rootDir.resolve("../../behaviour/patch/reddit/oauth")
the<SourceSetContainer>().named("main") { java.srcDir(oauth.resolve("src/main/java")) }
the<SourceSetContainer>().named("test") { java.srcDir(oauth.resolve("src/test/java")) }
