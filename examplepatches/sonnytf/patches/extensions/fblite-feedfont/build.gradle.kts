extension {
    name = "extensions/fblite-feedfont.mpe"
}

android {
    namespace = "app.fblite.extension.feedfont"
}

dependencies {
    compileOnly(project(":extensions:fblite-feedfont:stub"))
}

apply(from = rootProject.file("gradle/rename-obfuscated-classes.gradle.kts"))
