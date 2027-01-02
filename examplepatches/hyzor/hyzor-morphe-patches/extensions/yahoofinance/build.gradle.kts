extension {
    name = "extensions/yahoofinance.mpe"
}

android {
    namespace = "dev.hyzor.extension.yahoofinance"

    lint {
        abortOnError = true
    }
}

dependencies {
    // OkHttp ships in the target app. Only TrackerBlocker's interceptor is compiled against it.
    compileOnly("com.squareup.okhttp3:okhttp:4.12.0")
}
