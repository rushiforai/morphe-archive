group = "app.template"

// Match the Morphe plugin's Kotlin/JVM target when compiling Java test sources.
// Otherwise the JDK 21 runner supplies source=21 while the plugin sets target=11.
java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

patches {
    about {
        name = "RU Apps Patches"
        description = "Экспериментальные beta-патчи; стабильность приложений не подтверждена"
        source = "https://github.com/Basil-AS/ru-apps-patches"
        author = "Basil-AS"
        contact = "na"
        website = "https://github.com/Basil-AS/ru-apps-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

// Compile the actual injected Java helper in the existing JVM regression task.
// Android API doubles live exclusively under src/test/java; neither the doubles
// nor test dependencies are part of the privacy extension or patch bundle.
sourceSets["test"].java.srcDir(rootProject.file("extensions/privacy/src/main/java"))

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)

    testImplementation(kotlin("test-junit5"))
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation(libs.morphe.patcher)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks {
    test {
        useJUnitPlatform()
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        systemProperty("patches.version", project.version.toString())
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
