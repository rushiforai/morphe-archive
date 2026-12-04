group = "app.morphe"

patches {
    about {
        name = "Save Instants"
        description = "Keeps the Instants you receive on your phone while you view them, and adds a Save Instants page to Instagram's Settings and activity screen to browse, download and manage them. A standalone patch for Morphe."
        source = "https://github.com/AAK1767/SaveInstants"
        author = "AAK1767"
        contact = "https://github.com/AAK1767/SaveInstants/issues"
        website = "https://github.com/AAK1767/SaveInstants"
        license = "GNU General Public License v3.0, with additional GPL section 7 requirements"
    }
}

dependencies {
    compileOnly(libs.morphe.patcher)

    // Required due to smali, or build fails. Can be removed once smali is bumped.
    implementation(libs.guava)

    // Android API stubs defined here.
    compileOnly(project(":patches:stub"))
}

val patchListGenerator = sourceSets.create("patchListGenerator")

dependencies {
    add(patchListGenerator.implementationConfigurationName, libs.morphe.patcher)
    add(patchListGenerator.implementationConfigurationName, libs.gson)
}

// Keep the generator and its dependencies outside the bundle that Morphe inspects.
tasks.register<JavaExec>("generatePatchesList") {
    description = "Writes patches-list.json for Morphe Manager from the built bundle."
    group = "build"
    dependsOn("buildAndroid")
    classpath = patchListGenerator.runtimeClasspath
    mainClass.set("app.morphe.util.PatchListGeneratorKt")
    args(project.version.toString())
}