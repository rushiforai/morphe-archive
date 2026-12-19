extension {
    name = "extensions/spotify.mpe"
}

android {
    namespace = "app.spicetify.extension.spotify"
    defaultConfig.minSdk = 24
    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    compileOnly("io.reactivex.rxjava3:rxjava:3.1.10")
    testImplementation("io.reactivex.rxjava3:rxjava:3.1.10")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.17")
}

tasks.withType<Test>().configureEach {
    if (System.getenv("CI") == "true") {
        systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
    }
}
