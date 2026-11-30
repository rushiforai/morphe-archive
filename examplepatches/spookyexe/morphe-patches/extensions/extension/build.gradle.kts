extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "spooky.morphe.extension"
    lint {
            abortOnError = false
            checkReleaseBuilds = false
    }
}

dependencies {
    // (6.2 requires compileSdk 37; this project targets 36.)
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:6.1")
}
