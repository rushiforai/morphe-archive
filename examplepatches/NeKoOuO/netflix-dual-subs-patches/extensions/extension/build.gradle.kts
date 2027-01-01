extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "io.github.nekoouo.extension.netflix.dualsubs"

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("net.sf.kxml:kxml2:2.3.0")
}
