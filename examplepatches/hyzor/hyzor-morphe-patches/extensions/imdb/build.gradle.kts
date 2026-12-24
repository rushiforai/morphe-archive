extension {
    name = "extensions/imdb.mpe"
}

android {
    namespace = "dev.hyzor.extension.imdb"

    lint {
        abortOnError = true
    }
}

dependencies {
    testImplementation(libs.junit4)
}
