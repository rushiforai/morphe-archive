import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.bundling.Jar

// Compile-only type stubs let the extension declare the PairIP callback holders with
// their original application-class parameter types without bundling the application
// classes (or test stubs) in the extension DEX.
val stubsClasses = layout.buildDirectory.dir("stickwarlegacy-stubs/classes")
val stubsJarFile = layout.buildDirectory.file("stickwarlegacy-stubs/app-stubs.jar")

val compileStubs = tasks.register<JavaCompile>("compileStubs") {
    description = "Compiles compile-only application type stubs for the Stick War extension."
    source(fileTree("stubs") { include("**/*.java") })
    classpath = files()
    destinationDirectory.set(stubsClasses)
    sourceCompatibility = "17"
    targetCompatibility = "17"
    options.encoding = "UTF-8"
}

val stubsJar = tasks.register<Jar>("stubsJar") {
    description = "Packages the compile-only application type stubs."
    dependsOn(compileStubs)
    from(stubsClasses)
    destinationDirectory.set(layout.buildDirectory.dir("stickwarlegacy-stubs"))
    archiveFileName.set("app-stubs.jar")
}

tasks.withType<JavaCompile>().configureEach {
    if (name != compileStubs.name) {
        dependsOn(stubsJar)
    }
}

dependencies {
    compileOnly(libs.annotation)
    compileOnly(files(stubsJarFile.get().asFile))
}
