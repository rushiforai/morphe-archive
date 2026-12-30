import java.io.File
import org.gradle.jvm.tasks.Jar

group = "dev.electroundead.gboardvoice"

val patchMetadataSourceSet = sourceSets.create("patchMetadata") {
    java.srcDir("src/patchMetadata/kotlin")
}
patchMetadataSourceSet.compileClasspath += sourceSets.main.get().output
patchMetadataSourceSet.runtimeClasspath += sourceSets.main.get().output

val utf8Bom = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())

configurations.named(patchMetadataSourceSet.implementationConfigurationName) {
    extendsFrom(configurations["implementation"])
}

tasks.withType<Jar>().configureEach {
    archiveBaseName.set("gboard-asr-standalone")
}

patches {
    about {
        name = "Gboard ASR Standalone"
        description = "Standalone modular Morphe patches for Gboard (no GboardSamsung fork): offline GigaAM GGUF & TinyASR, cloud ASR (ElevenLabs, Deepgram, Groq), voice spacebar trigger, external YDIC dictionary, per-app language, iOS Emoji & Sounds, telemetry/promo cleanup, and optional package rename."
        source = "https://github.com/ElectroUndead/Gboard-ASR-Standalone"
        author = "ElectroUndead"
        contact = "https://github.com/ElectroUndead/Gboard-ASR-Standalone/issues"
        website = "https://github.com/ElectroUndead/Gboard-ASR-Standalone"
        license = "GPLv3"
    }
}

dependencies {
    add(patchMetadataSourceSet.implementationConfigurationName, libs.gson)
    testImplementation(libs.gson)
    testImplementation("junit:junit:4.13.2")
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Generate patches-list.json from the compiled .mpp bundle."

        dependsOn(build, patchMetadataSourceSet.classesTaskName)

        classpath = patchMetadataSourceSet.runtimeClasspath
        mainClass.set("dev.electroundead.gboardvoice.util.PatchListGeneratorKt")
    }

    register("normalizePatchMetadataEncoding") {
        description = "Ensures generated patch metadata JSON files are encoded as UTF-8 without BOM."

        doLast {
            listOf(
                rootProject.file("patches-bundle.json"),
                rootProject.file("patches-list.json"),
            ).forEach { jsonFile ->
                if (!jsonFile.exists()) return@forEach
                val bytes = jsonFile.readBytes()
                val hasUtf8Bom =
                    bytes.size >= utf8Bom.size &&
                        utf8Bom.indices.all { index -> bytes[index] == utf8Bom[index] }
                if (hasUtf8Bom) {
                    jsonFile.writeBytes(bytes.copyOfRange(utf8Bom.size, bytes.size))
                }
            }
        }
    }

    named("generatePatchesList") {
        finalizedBy("normalizePatchMetadataEncoding")
    }
}
