extension {
    name = "extensions/gboard-calculator.rve"
}

android {
    namespace = "dev.jason.gboardpatches.calculator"

    defaultConfig {
        minSdk = 26
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        checkOnly += "NewApi"
    }
}

tasks.named("syncExtension") {
    dependsOn("lintDebug")
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
}

configurations.configureEach {
    if (!name.contains("Test", ignoreCase = true) && !name.contains("Lint", ignoreCase = true)) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains", module = "annotations")
    }
}
