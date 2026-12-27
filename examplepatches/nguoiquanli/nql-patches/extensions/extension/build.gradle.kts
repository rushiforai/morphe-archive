extension { name = "extensions/extension.mpe" }

android {
    namespace = "cv.nguoiquanli.nqlpatches.extension"
    defaultConfig { minSdk = 26 }
}

val compileStubs = tasks.register<JavaCompile>("compileSoundCloudStubs") {
    source(fileTree("stubs") { include("**/*.java") })
    classpath = files()
    options.release.set(11)
    destinationDirectory.set(layout.buildDirectory.dir("stubs/classes"))
}
val stubJar = tasks.register<Jar>("soundCloudStubs") {
    from(compileStubs.flatMap { it.destinationDirectory })
    archiveFileName.set("soundcloud-stubs.jar")
    destinationDirectory.set(layout.buildDirectory.dir("stubs"))
}
dependencies {
    implementation("de.sciss:jump3r:1.0.5")
    compileOnly(files(stubJar))
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")
}
configurations.matching { it.name.endsWith("RuntimeClasspath") }
    .configureEach { exclude(group = "org.jetbrains.kotlin") }
