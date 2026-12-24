val rootVersion = (rootProject.findProperty("version") ?: "1.0.0").toString()
val buildNumber = (project.findProperty("buildNumber") ?: "dev").toString()
val bundleVersion = if (rootVersion.contains("+")) rootVersion else "$rootVersion+build.$buildNumber"

extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "io.github.wertos97.extension"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "BUNDLE_VERSION", "\"$bundleVersion\"")
    }
}
