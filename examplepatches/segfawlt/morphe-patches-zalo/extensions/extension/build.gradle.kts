extension {
    name = "extensions/zalo.mpe"
}

android {
    namespace = "com.zing.zalo.patch"
}

val compileZaloStubs = tasks.register<JavaCompile>("compileZaloStubs") {
    source = fileTree("stubs")
    destinationDirectory.set(layout.buildDirectory.dir("zalo-stubs-classes"))
    classpath = files(androidComponents.sdkComponents.bootClasspath)
    sourceCompatibility = JavaVersion.VERSION_11.toString()
    targetCompatibility = JavaVersion.VERSION_11.toString()
}

val jarZaloStubs = tasks.register<org.gradle.api.tasks.bundling.Jar>("jarZaloStubs") {
    from(compileZaloStubs.map { it.destinationDirectory })
    archiveFileName.set("zalo-stubs.jar")
}

dependencies {
    compileOnly(files(jarZaloStubs.flatMap { it.archiveFile }))
}
