extension {
    name = "extensions/hideads544.mpe"
}

android {
    namespace = "app.fblite.extension.hideads544"
}

dependencies {
    compileOnly(project(":extensions:hideads544:stub"))
}

apply(from = rootProject.file("gradle/rename-obfuscated-classes.gradle.kts"))
