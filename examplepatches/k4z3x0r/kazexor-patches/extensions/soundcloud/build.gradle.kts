// Zaxor SoundCloud Morphe Extension (Android API 26+)

extension {
    name = "extensions/soundcloud.mpe"
}

val stubsSrcDir = layout.projectDirectory.dir("stubs/src")
val stubsClassesDir = layout.buildDirectory.dir("stubs/classes")
val stubsJarFile = layout.buildDirectory.file("stubs/soundcloud-stubs.jar")

val compileSoundCloudStubs by tasks.registering(JavaCompile::class) {
    source = fileTree(stubsSrcDir) { include("**/*.java") }
    destinationDirectory.set(stubsClassesDir)
    classpath = configurations.create("soundcloudStubsCompileClasspath").apply {
        dependencies.add(project.dependencies.create("org.jetbrains.kotlin:kotlin-stdlib:2.2.10"))
    }
    sourceCompatibility = JavaVersion.VERSION_11.toString()
    targetCompatibility = JavaVersion.VERSION_11.toString()
    options.encoding = "UTF-8"
}

val packageSoundCloudStubs by tasks.registering(Jar::class) {
    dependsOn(compileSoundCloudStubs)
    from(stubsClassesDir)
    destinationDirectory.set(layout.buildDirectory.dir("stubs"))
    archiveFileName.set("soundcloud-stubs.jar")
}

android {
    namespace = "app.zaxor.extension.soundcloud"
    sourceSets {
        getByName("main") { java.directories.add("../../shared-ui/src/main/java") }
    }
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        val bundleVersion = rootProject.version.toString()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        buildConfigField("String", "BUNDLE_VERSION", "\"$bundleVersion\"")
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    compileOnly(files(stubsJarFile) { builtBy(packageSoundCloudStubs) })
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")
}

configurations.matching { it.name == "releaseRuntimeClasspath" || it.name == "debugRuntimeClasspath" }
    .configureEach { exclude(group = "org.jetbrains.kotlin") }
