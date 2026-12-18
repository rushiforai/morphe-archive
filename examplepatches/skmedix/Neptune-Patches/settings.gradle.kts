pluginManagement {
    includeBuild("build-logic")
}

rootProject.name = "neptune-patches"

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
        google {
            content { includeGroup("com.android.tools") }
        }
        // Morphe CLI is only published as a GitHub release jar.
        ivy("https://github.com/MorpheApp/morphe-desktop/releases/download/") {
            name = "MorpheReleases"
            patternLayout { artifact("v[revision]/[module]-[revision]-all.jar") }
            metadataSources { artifact() }
            content { includeModule("app.morphe", "morphe-desktop") }
        }
        // npm packages as plain tarballs: Terser and Acorn compact the runtime, hermesc compiles it.
        ivy("https://registry.npmjs.org/") {
            name = "npm"
            patternLayout { artifact("[module]/-/[module]-[revision].[ext]") }
            metadataSources { artifact() }
            content { includeGroup("npm") }
        }
        // android.jar, from the SDK platform zip the SDK manager downloads.
        ivy("https://dl.google.com/android/repository/") {
            name = "AndroidSdk"
            patternLayout { artifact("[module]_[revision].[ext]") }
            metadataSources { artifact() }
            content { includeGroup("com.android.sdk") }
        }
    }
}

include(":patches", ":stubs")
// Every folder in extensions/ is one extension, shipped as extensions/<name>.mpe in the bundle.
file("extensions").listFiles { file -> file.isDirectory }!!.sorted().forEach { include(":extensions:${it.name}") }
