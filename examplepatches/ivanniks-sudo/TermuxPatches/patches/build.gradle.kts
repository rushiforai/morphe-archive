group = "app.ivanniks.termux"

patches {
    about {
        name = "Termux Patches"
        description = "Independent patches for Termux on Android."
        source = "https://github.com/ivanniks-sudo/TermuxPatches"
        author = "ivanniks-sudo with ChatGPT"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

dependencies {
    testImplementation(libs.morphe.patcher)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
}
tasks.register<JavaExec>("smokeTest") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("SmokeTestKt")
    args(
        providers.gradleProperty("testApk").orElse("").get(),
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("smoke-test").get().asFile.absolutePath
    )
}
