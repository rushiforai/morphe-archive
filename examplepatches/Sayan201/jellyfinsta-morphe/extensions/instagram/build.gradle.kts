android {
    namespace = "app.jellyfinsta.extension.instagram"

    defaultConfig {
        minSdk = 26
    }

    testOptions {
        unitTests.all {
            it.testLogging {
                events("failed")
                exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
                showCauses = true
                showStackTraces = true
            }
        }
    }
}

dependencies {
    compileOnly(project(":extensions:shared:library"))
    compileOnly(project(":extensions:instagram:stub"))
    compileOnly(libs.morphe.extensions.library)
    compileOnly(libs.annotation)
    compileOnly(libs.appcompat)

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.17")
    testImplementation(libs.appcompat)
    testImplementation(project(":extensions:shared:library"))
    testImplementation(libs.morphe.extensions.library)
    testRuntimeOnly(project(":extensions:instagram:stub"))
}
