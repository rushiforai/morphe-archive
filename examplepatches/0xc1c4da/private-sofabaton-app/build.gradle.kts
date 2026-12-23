plugins {
    alias(libs.plugins.android.library) apply false
}

allprojects {
    configurations.configureEach {
        if (name.endsWith("CompileClasspath", true) || name.endsWith("RuntimeClasspath", true)) {
            resolutionStrategy.activateDependencyLocking()
        }
    }
    tasks.withType<AbstractArchiveTask>().configureEach {
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }
}
