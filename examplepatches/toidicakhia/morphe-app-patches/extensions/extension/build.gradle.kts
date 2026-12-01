extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "me.toidicakhia.extension"
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        fun envBuildConfigField(name: String) {
            val value = providers.environmentVariable(name).orNull.orEmpty()
            buildConfigField("String", name, "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
        }

        envBuildConfigField("SHARED_MAPS_API_KEY")

        val bundleVersion = rootProject.version.toString()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        buildConfigField("String", "BUNDLE_VERSION", "\"$bundleVersion\"")
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:4.3")
}
