extension {
    name = "extensions/notesnook.mpe"
}

android {
    namespace = "dev.hyzor.extension.notesnook"

    lint {
        abortOnError = true
    }
}

dependencies {
    testImplementation(libs.junit4)
}
