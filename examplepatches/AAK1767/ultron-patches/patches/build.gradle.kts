group = "app.ultron.patches"

patches {
    about {
        name = "Ultron's Patches"
        description = "Independent patch collection for Android apps."
        source = "https://github.com/AAK1767/ultron-patches"
        author = "AAK1767"
        contact = "https://github.com/AAK1767/ultron-patches/issues"
        website = "https://github.com/AAK1767/ultron-patches"
        license = "GNU GPL v3.0 with additional GPL section 7 requirements"
    }
}

dependencies {
    compileOnly(libs.morphe.patcher)
    implementation(libs.guava)
    compileOnly(project(":patches:stub"))
}

val patchListGenerator = sourceSets.create("patchListGenerator")
dependencies {
    add(patchListGenerator.implementationConfigurationName, libs.morphe.patcher)
    add(patchListGenerator.implementationConfigurationName, libs.gson)
    add(patchListGenerator.runtimeOnlyConfigurationName, libs.guava)
}
tasks.register<JavaExec>("generatePatchesList") {
    description = "Generate catalog metadata from the compiled patch bundle."
    group = "build"
    dependsOn("buildAndroid")
    classpath = patchListGenerator.runtimeClasspath
    mainClass.set("util.PatchListGeneratorKt")
    args(layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath)
}
