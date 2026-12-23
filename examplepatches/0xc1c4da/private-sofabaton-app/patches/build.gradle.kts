import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.LocalDateTime
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

group = "io.github.0xc1c4da"

patches {
    about {
        name = "Private SofaBaton"
        description = "Privacy controls and encrypted local backups for SofaBaton"
        source = "https://github.com/0xc1c4da/private-sofabaton-app.git"
        author = "0xc1c4da"
        contact = "https://github.com/0xc1c4da/private-sofabaton-app/issues"
        website = "https://github.com/0xc1c4da/private-sofabaton-app"
        license = "GNU General Public License v3.0"
    }
}

dependencies {
    implementation(libs.morphe.patches.library)
    implementation("com.google.code.gson:gson:2.13.2")
    testImplementation(libs.junit)
}

// buildAndroid signs the output of the JVM jar task. Normalize before, never
// rewrite a signed archive. Release chronology comes from patches-bundle.json.
tasks.withType<Jar>().configureEach {
    doFirst { manifest.attributes["Timestamp"] = "0" }
}

// The plugin appends its class index *after* Gradle's reproducible Jar step,
// using wall time. Canonicalize the unsigned JVM archive before buildAndroid
// adds DEX and the native signature. Never touch a signed bundle.
tasks.named<Jar>("jar") {
    from(rootProject.files("LICENSE", "NOTICE")) { into("META-INF") }
    doLast {
        val jar = archiveFile.get().asFile
        val normalized = temporaryDir.resolve("normalized.jar")
        ZipFile(jar).use { input ->
            checkNotNull(input.getEntry("META-INF/morphe/patch-classes"))
            ZipOutputStream(normalized.outputStream().buffered()).use { output ->
                for (entry in input.entries()) {
                    output.putNextEntry(ZipEntry(entry.name).apply {
                        setTimeLocal(LocalDateTime.of(1980, 2, 1, 0, 0))
                    })
                    input.getInputStream(entry).use { it.copyTo(output) }
                    output.closeEntry()
                }
            }
        }
        Files.move(normalized.toPath(), jar.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }
}

tasks.register<JavaExec>("generatePatchesList") {
    dependsOn("build")
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("app.morphe.util.PatchListGeneratorKt")
}
