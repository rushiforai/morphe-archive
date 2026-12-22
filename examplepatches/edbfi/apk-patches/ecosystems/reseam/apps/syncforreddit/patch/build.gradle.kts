// SPDX-License-Identifier: AGPL-3.0-or-later

reseamStrings {
    objectName = "app.edbfi.patches.syncforreddit.SyncPatchStrings"
}

dependencies {
    add("reseamExtensions", project(":shared:imgur"))
    add("reseamExtensions", project(":shared:runtime-net-http"))
    add("reseamExtensions", project(":shared:runtime-reddit-api"))
    add("reseamExtensions", project(":shared:runtime-reddit-media"))
    add("reseamExtensions", project(":shared:runtime-redgifs-api"))
    add("reseamExtensions", project(":shared:runtime-syncforreddit-links"))
    add("reseamExtensions", project(":shared:runtime-syncforreddit-mlkit"))
    add("reseamExtensions", project(":shared:runtime-syncforreddit-imageserver"))
    add("reseamExtensions", project(":shared:runtime-syncforreddit-tenor"))
    add("reseamExtensions", project(":shared:runtime-syncforreddit-websitepreviews"))
    add("reseamExtensions", project(":shared:behaviour-reddit-links"))
    add("reseamExtensions", project(":shared:behaviour-reddit-api"))
    add("reseamExtensions", project(":shared:behaviour-reddit-media"))
    add("reseamExtensions", project(":shared:behaviour-imgur-api"))
    add("reseamExtensions", project(":shared:behaviour-redgifs-api"))
    add("reseamExtensions", project(":shared:behaviour-tenor-api"))
    add("reseamExtensions", project(":shared:behaviour-web-previews"))
    add("reseamExtensions", project(":shared:behaviour-mlkit-messages"))
}

// Patch-time Java from behaviour/patch/, which Morphe's patches compile too. The rif module runs its tests.
for (leaf in listOf("reddit/oauth", "imgur/options")) {
    the<SourceSetContainer>().named("main") { java.srcDir(rootDir.resolve("../../behaviour/patch/$leaf/src/main/java")) }
}

// Tests only, from runtime/syncforreddit/imageclient: Sync's image client with every part the image client hook adds.
// Compiled here rather than in a shared module: Reseam dexes every shared module, and one that composes the parts
// would record them all, so a selection with only one part would stage the others too.
the<SourceSetContainer>().named("test") {
    java.srcDir(rootDir.resolve("../../runtime/syncforreddit/imageclient/src/test/java"))
}

dependencies {
    testImplementation(project(":shared:behaviour-tenor-api"))
    testImplementation(project(":shared:behaviour-web-previews"))
    testImplementation(project(":shared:runtime-net-http"))
    testImplementation(project(":shared:runtime-syncforreddit-imageserver"))
    testImplementation(project(":shared:runtime-syncforreddit-tenor"))
    testImplementation(project(":shared:runtime-syncforreddit-websitepreviews"))
    testImplementation(libs.junit)
    testImplementation(libs.okhttp)
    testImplementation(libs.org.json)
}
