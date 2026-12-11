// Root build configuration for morphe-patches

// Declaring repositories here overrides the ones the Morphe settings plugin adds, so the
// GitHub Packages registry (which hosts the shared patches library) has to be declared again.
// quackjs is requested under a GitHub Packages coordinate, which needs read:packages, but it is
// also public on JitPack, so it is resolved from there and the build works without credentials.
allprojects {
    repositories {
        mavenCentral()
        google()
        maven("https://jitpack.io")
        maven("https://maven.pkg.github.com/MorpheApp/registry") {
            credentials {
                username = providers.gradleProperty("gpr.user")
                    .getOrElse(System.getenv("GITHUB_ACTOR") ?: "")
                password = providers.gradleProperty("gpr.key")
                    .getOrElse(System.getenv("GITHUB_TOKEN") ?: "")
            }
        }
    }

    configurations.configureEach {
        resolutionStrategy.dependencySubstitution {
            substitute(module("app.morphe:quackjs-java"))
                .using(module("com.github.MorpheApp:quackjs-java:0.1.4"))
        }
    }
}
