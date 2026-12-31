extension {
    name = "extensions/hideads545.mpe"
}

android {
    namespace = "app.fblite.extension.hideads545"
}

dependencies {
    compileOnly(project(":extensions:hideads545:stub"))
}

apply(from = rootProject.file("gradle/rename-obfuscated-classes.gradle.kts"))
