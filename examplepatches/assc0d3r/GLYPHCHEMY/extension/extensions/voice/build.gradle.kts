extension {
    name = "extensions/gboard-voice.rve"
}

android {
    namespace = "dev.electroundead.gboardvoice"

    defaultConfig {
        minSdk = 26
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        checkOnly += "NewApi"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    systemProperty("user.language", "en")
    systemProperty("user.country", "US")
}