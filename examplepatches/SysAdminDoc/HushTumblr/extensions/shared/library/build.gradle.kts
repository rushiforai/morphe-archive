plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "app.hushtumblr.extension"
    // The SDK the app.morphe.patches plugin compiles the extensions against (37 since 2.2.0).
    // Move it with the plugin. What the payload may call is minSdk's business, which lint checks.
    compileSdk = 37

    defaultConfig {
        // Tumblr 47.6.0.109 declares minSdk 26, and this library only ever runs inside it.
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // The payload is injected into Tumblr, whose floor is API 26. javac compiles against a
    // modern JDK and Robolectric runs on one, so a library call or a type above that floor is
    // green all the way to a phone, where D8 has left it as a stub that throws. NewApi is the
    // only check here that reads the SDK_INT guards instead of flagging every guarded call.
    lint {
        for (id in listOf("NewApi", "ObsoleteSdkInt", "Recycle", "HandlerLeak", "StaticFieldLeak", "WrongThread", "DefaultLocale")) {
            checkOnly += id
            error += id
        }
        abortOnError = true
    }
}

dependencies {
    compileOnly(libs.annotation)
}
