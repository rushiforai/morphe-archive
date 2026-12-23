android {
    namespace = "org.local.x2.backup"
    compileSdk = 37
    defaultConfig { minSdk = 26 }
    buildTypes["release"].proguardFile("proguard-rules.pro")
    sourceSets["test"].resources.srcDir(rootProject.file("tests/fixtures"))
    lint { checkOnly += "NewApi" }
}

// Signatures only. Neither AGP's main source set nor the extension dex owns these types.
val compileHostApi = tasks.register<JavaCompile>("compileHostApi") {
    source("src/host/java")
    classpath = files()
    options.release.set(17)
    destinationDirectory.set(layout.buildDirectory.dir("host/classes"))
}
val hostApi = tasks.register<Jar>("hostApi") {
    from(compileHostApi)
    archiveFileName.set("backup-host-api.jar")
    destinationDirectory.set(layout.buildDirectory.dir("host"))
}

dependencies {
    compileOnly(project(":extensions:sofabaton:library"))
    compileOnly(files(hostApi))
    testImplementation(project(":extensions:sofabaton:library"))
    testImplementation(files(hostApi))
    testImplementation(libs.junit)
    // v1 compares canonical JSON byte-for-byte. Use Android's insertion-ordered
    // org.json on the JVM, not the differently ordered JSON-java implementation.
    val androidJar = providers.environmentVariable("X2_ANDROID_JAR").orNull
    if (androidJar != null) testImplementation(files(androidJar))
    else testImplementation("org.robolectric:android-all:8.0.0_r4-robolectric-0")
}
