extension {
    name = "extensions/lens.mpe"
}

android {
    namespace = "app.lensenhanced"
}

dependencies {
    implementation("com.google.zxing:core:3.5.4")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20260719")
    testImplementation("org.robolectric:robolectric:4.18.1")
}

tasks.withType<Test>().configureEach {
    maxHeapSize = "1200m"
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
    for (key in listOf("https.proxyHost", "https.proxyPort", "javax.net.ssl.trustStore")) {
        System.getProperty(key)?.let { systemProperty(key, it) }
    }
}
