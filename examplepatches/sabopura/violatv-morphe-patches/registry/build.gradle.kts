import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm")
}

// The registry ships inside the patches file, which Morphe runs on Android with Java 11.
kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

java {
    targetCompatibility = JavaVersion.VERSION_11
}

// The generator writes the extension's sources at build time. It lives in its own source set so it
// never reaches the patches file.
val generator: SourceSet = sourceSets.create("generator") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

configurations[generator.implementationConfigurationName].extendsFrom(configurations.implementation.get())
configurations[generator.runtimeOnlyConfigurationName].extendsFrom(configurations.runtimeOnly.get())

sourceSets.test {
    compileClasspath += generator.output
    runtimeClasspath += generator.output
}

dependencies {
    testImplementation(kotlin("test-junit"))
}

val extensionSources = layout.buildDirectory.dir("generated/extension")
val docs = layout.buildDirectory.dir("generated/docs")

tasks.register<JavaExec>("generateExtensionSources") {
    description = "Writes the extension's Features class and the feature list from the registry."
    group = "build"
    classpath = generator.runtimeClasspath
    mainClass.set("io.github.sabopura.violatv.registry.GenerateKt")
    inputs.files(generator.runtimeClasspath)
    inputs.property("version", project.version.toString())
    outputs.dir(extensionSources)
    outputs.dir(docs)
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(extensionSources.get().asFile.path, docs.get().asFile.path, project.version.toString())
    })
}
