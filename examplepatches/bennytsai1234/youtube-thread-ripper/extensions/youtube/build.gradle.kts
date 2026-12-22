extension {
    name = "extensions/youtube.mpe"
}

android {
    namespace = "app.threadripper.extension"

    defaultConfig {
        minSdk = 26
    }

    testOptions.unitTests.isReturnDefaultValues = true
}

dependencies {
    compileOnly(project(":extensions:youtube:stub"))
    testImplementation(project(":extensions:youtube:stub"))
    testImplementation("junit:junit:4.13.2")
}
