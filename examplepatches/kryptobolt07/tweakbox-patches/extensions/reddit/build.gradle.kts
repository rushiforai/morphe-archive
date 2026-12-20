extension {
    name = "extensions/reddit.mpe"
}

val devBundle = providers.gradleProperty("version").get().matches(Regex("""\d+\.\d+\.\d+-dev\.\d+"""))

android {
    sourceSets["main"].java.srcDir(if (devBundle) "src/dev/java" else "src/stable/java")
    if (devBundle) sourceSets["test"].java.srcDir("src/devTest/java")
    namespace = "app.tweakbox.extension.reddit"
    buildFeatures { buildConfig = devBundle }
    defaultConfig {
        minSdk = 26
        if (devBundle) buildConfigField("String", "BUNDLE_VERSION", "\"${providers.gradleProperty("version").get()}\"")
    }
}

// Compile against the stable API. Reddit supplies OkHttp at runtime.
dependencies {
    compileOnly("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("org.xerial:sqlite-jdbc:3.46.1.0")
}
