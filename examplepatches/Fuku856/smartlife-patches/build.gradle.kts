// Root build configuration for smartlife-patches

// Project metadata, in one place for the patches bundle (patches/build.gradle.kts) and the
// in-app settings screen (extensions/smartlife/build.gradle.kts).
extra["patchesAuthor"] = "Fuku856"
extra["patchesLicense"] = "GPLv3"
extra["patchesRepository"] = "Fuku856/smartlife-patches"

// Version shown in the app. A release build (release.yml sets RELEASE_BUILD for semantic
// release) shows the plain version. Any other build may hold unreleased changes, so it adds
// the commit it was built from, e.g. 1.3.0-dev.4+9085419, and ".dirty" when tracked files
// have uncommitted changes.
extra["patchesDisplayVersion"] = run {
    val version = project.version.toString()
    if (providers.environmentVariable("RELEASE_BUILD").orNull == "true") return@run version
    val commit = try {
        providers.exec { commandLine("git", "rev-parse", "--short", "HEAD") }
            .standardOutput.asText.get().trim()
    } catch (e: Exception) {
        ""
    }
    if (commit.isEmpty()) return@run version
    val dirty = try {
        providers.exec {
            commandLine("git", "diff", "--quiet", "HEAD")
            isIgnoreExitValue = true
        }.result.get().exitValue == 1
    } catch (e: Exception) {
        false
    }
    if (dirty) "$version+$commit.dirty" else "$version+$commit"
}
