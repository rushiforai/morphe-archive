group = "app.morphe"

patches {
    about {
        name = "PatchLab"
        description = "Community patches for Android apps compatible with Morphe."
        source = "https://github.com/stivencop-lab/PatchLab"
        author = "stivencop-lab"
        contact = "https://github.com/stivencop-lab/PatchLab/issues"
        website = "https://github.com/stivencop-lab/PatchLab"
        license = "GNU General Public License v3.0, with additional GPL section 7 requirements"
    }
}

tasks.named<Jar>("jar") {
    from(rootProject.files("LICENSE", "NOTICE")) {
        into("META-INF")
    }
}

dependencies {
    compileOnly(libs.morphe.patcher)
    implementation(libs.gson)
    implementation(libs.guava)
}

tasks.register<JavaExec>("checkExtensionSmali") {
    description = "Assembles the smali of every extension, so a smali error fails the build instead of patching."
    dependsOn(tasks.named("classes"))
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("app.morphe.util.smalicheck.ExtensionSmaliCheckKt")
}

tasks.register<JavaExec>("generatePatchesList") {
    description = "Generates patches-list.json from the built .mpp bundle."
    dependsOn(tasks.named("jar"))
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("app.morphe.util.PatchListGeneratorKt")
    args(project.version.toString())
}
