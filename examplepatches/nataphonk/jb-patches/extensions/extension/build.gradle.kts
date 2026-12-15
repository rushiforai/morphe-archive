extension { name = "extensions/extension.mpe" }
android { namespace = "cc.jb.ometv.extension" }

val compileTargetSignatures by tasks.registering(JavaCompile::class) {
    source(fileTree("stubs") { include("*.java") })
    classpath = files()
    destinationDirectory.set(layout.buildDirectory.dir("target-signatures"))
    options.release.set(8)
}
val targetSignatures by tasks.registering(Jar::class) {
    dependsOn(compileTargetSignatures)
    archiveFileName.set("target-signatures.jar")
    destinationDirectory.set(layout.buildDirectory.dir("stubs"))
    from(compileTargetSignatures.flatMap { it.destinationDirectory })
}
dependencies { compileOnly(files(targetSignatures)) }
