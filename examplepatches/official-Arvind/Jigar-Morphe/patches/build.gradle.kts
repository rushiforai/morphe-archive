/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-21 (see NOTICE).
 */

group = "app.jigar"

private val REPO = "https://github.com/official-Arvind/Jigar-Morphe"

patches {
    about {
        name = "Jigar Morphe"
        description = "LinkedIn, Splitwise, Truecaller, Doc Scanner, MX Player Pro, Google Photos, Tasker, 1DM, ADM, TrackChecker, IMO HD, ChatGPT, Gboard, Cricbuzz, Chess, Voidcaller, TizenTube Cobalt, Gemini patches, plus patches that work on any app, for use with Morphe"
        source = REPO
        author = "Arvind Ji"
        contact = "na"
        website = REPO
        license = "GPL-3.0 with Section 7 Additional Terms (see LICENSE and NOTICE)"
    }
}

// Gson is needed by the patch list generator when it runs, but must not end up inside the bundle.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    // Writes ../patches-list.json from the bundle that was just built.
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)
        // Which bundle the list is generated from, instead of whichever .mpp happens to be newest in build/libs:
        // the 3.2.0 release published a list from the previous version that way, with the new app missing.
        systemProperty("bundleVersion", (project.findProperty("bundleVersion") as String?) ?: "")

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
