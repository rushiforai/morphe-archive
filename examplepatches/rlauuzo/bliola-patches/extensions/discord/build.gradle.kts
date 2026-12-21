extension {
    name = "extensions/discord.mpe"
}

android {
    namespace = "app.bliola.extension.discord"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    compileOnly(project(":extensions:discord:stub"))
    implementation(libs.phoenix.runtime)

    testImplementation(project(":extensions:discord:stub"))
    testImplementation(kotlin("test-junit"))
    // Android has org.json, but unit tests get only stubs of it.
    testImplementation("org.json:json:20240303")
}
