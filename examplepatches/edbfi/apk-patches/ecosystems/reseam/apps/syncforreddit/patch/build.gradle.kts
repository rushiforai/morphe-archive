// SPDX-License-Identifier: AGPL-3.0-or-later

reseamStrings {
    objectName = "app.edbfi.patches.syncforreddit.SyncPatchStrings"
}

dependencies {
    add("reseamExtensions", project(":shared:imgur"))
    add("reseamExtensions", project(":shared:redgifs"))
    add("reseamExtensions", project(":shared:behaviour-reddit-links"))
    add("reseamExtensions", project(":shared:behaviour-reddit-api"))
    add("reseamExtensions", project(":shared:behaviour-reddit-media"))
    add("reseamExtensions", project(":shared:behaviour-imgur-api"))
    add("reseamExtensions", project(":shared:behaviour-redgifs-api"))
    add("reseamExtensions", project(":shared:behaviour-tenor-api"))
    add("reseamExtensions", project(":shared:behaviour-web-previews"))
    add("reseamExtensions", project(":shared:behaviour-mlkit-messages"))
}

// Patch-time Java from behaviour/patch/reddit/oauth, which Morphe's patches compile too. The rif module runs its tests.
the<SourceSetContainer>().named("main") { java.srcDir(rootDir.resolve("../../behaviour/patch/reddit/oauth/src/main/java")) }
