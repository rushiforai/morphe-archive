extension {
    name = "extensions/gboard-voice.rve"
}

android {
    namespace = "dev.electroundead.gboardvoice"

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    implementation(files("libs/sherpa-onnx-2.0.3-classes.jar"))
    implementation("org.itadaki:bzip2:0.9.1")
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.1.20")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    systemProperty("user.language", "en")
    systemProperty("user.country", "US")
}