extension {
    name = "extensions/fblite-hideads.mpe"
}

android {
    namespace = "app.fblite.extension.hideads"
}

dependencies {
    compileOnly(project(":extensions:fblite-hideads:stub"))
}

apply(from = rootProject.file("gradle/rename-obfuscated-classes.gradle.kts"))
