import org.gradle.api.tasks.testing.Test

extension {
    name = "extensions/twoeno.mpe"
}

android {
    namespace = "app.twoeno.extension"
}

dependencies {
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
