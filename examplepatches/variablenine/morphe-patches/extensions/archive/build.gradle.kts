extension {
    // The name must be unique across every patch bundle a user combines:
    // bundles can end up sharing a class loader, and then the first file of a given name wins.
    name = "extensions/profilearchive.mpe"
}

android {
    namespace = "app.variablenine.archive"

    defaultConfig {
        // Lowest Android version any supported Reddit release still runs on.
        minSdk = 26
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    // Compiled against, never shipped: Reddit brings its own OkHttp, and this code is
    // merged into Reddit. Whatever this module ships would be merged as well, and a class
    // of the same name that already exists in the app silently wins.
    compileOnly(libs.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    // A real org.json for plain JVM tests; the Android jar on the unit test classpath only has stubs.
    testImplementation(libs.json)
    testImplementation(libs.okhttp)
    testImplementation(libs.okhttp.mockwebserver)
}

tasks.withType<Test>().configureEach {
    // Robolectric downloads the Android runtime it simulates from Maven Central. Where
    // that is rate limited, a mirror can be named: -Parchive.robolectricRepo=https://...
    providers.gradleProperty("archive.robolectricRepo").orNull?.let {
        systemProperty("robolectric.dependency.repo.url", it)
    }
    testLogging {
        events("failed")
        showStandardStreams = false
    }
}
