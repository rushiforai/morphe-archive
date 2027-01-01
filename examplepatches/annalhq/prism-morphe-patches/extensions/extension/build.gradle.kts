extension {
    name = "extensions/prism-twitter.mpe"
}

android {
    namespace = "app.prism.integration.twitter"
}

dependencies {
    val okhttp = "com.squareup.okhttp3:okhttp-jvm:5.5.1"
    compileOnly(okhttp)
    testImplementation(okhttp)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250517")
}

configurations.configureEach {
    if (name == "releaseRuntimeClasspath") {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    }
}
