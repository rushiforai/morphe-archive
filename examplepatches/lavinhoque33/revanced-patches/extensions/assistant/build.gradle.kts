// Derived from Morphe's Settings assistant: https://github.com/MorpheApp/morphe-patches/pull/5927
// Licensed under the GNU General Public License v3.0.
// Modified by lavin33, 2026-12-04.

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes
import org.w3c.dom.Element
import java.util.jar.JarEntry
import java.util.jar.JarInputStream
import java.util.jar.JarOutputStream
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

buildscript {
    repositories { mavenCentral() }
    dependencies { classpath("org.ow2.asm:asm:9.9") }
}

extension {
    name = "extensions/assistant.mpe"
}

// Morphe's sync task otherwise renames every DEX to assistant.mpe.
tasks.named<Sync>("syncExtension") {
    eachFile {
        val suffix = file.name.removePrefix("classes").removeSuffix(".dex")
        path = "assistant$suffix.mpe"
    }
}

android {
    namespace = "app.morphe.extension.assistant"
    compileSdk = 36
    defaultConfig { minSdk = 26 }

    packaging {
        jniLibs {
            // Only DEX is injected. The pinned native library is downloaded after user consent.
            excludes += "**/*.so"
        }
    }

    buildTypes {
        release {
            // Replace the shared rules: the AI libraries must not resolve to host APK classes.
            setProguardFiles(listOf(getDefaultProguardFile("proguard-android-optimize.txt"), file("proguard-rules.pro")))
            optimization {
                keepRules { ignoreFromAllExternalDependencies(true) }
            }
        }
    }
}

val liteRtAar = configurations.create("liteRtAar") {
    isCanBeConsumed = false
    isTransitive = false
}
val liteRtJavaAbi = tasks.register<LiteRtJavaAbi>("liteRtJavaAbi") {
    archive.set(layout.file(liteRtAar.elements.map { it.single().asFile }))
    output.set(layout.buildDirectory.file("litertlm/javac-abi.jar"))
}

// Host JVM tests exercise model-independent helpers, not the Java 21 Android runtime.
configurations.configureEach {
    if (name.endsWith("UnitTestCompileClasspath") || name.endsWith("UnitTestRuntimeClasspath")) {
        exclude(group = "com.google.ai.edge.litertlm", module = "litertlm-android")
    }
}

dependencies {
    val sharedAbi = project(path = ":extensions:shared", configuration = "assistantAbi")
    compileOnly(sharedAbi)
    compileOnly(libs.annotation)
    compileOnly("org.codehaus.mojo:animal-sniffer-annotations:1.24")
    implementation(libs.mlkit.genai.prompt) {
        exclude(group = "androidx.appcompat")
    }
    implementation(libs.concurrent.futures)
    liteRtAar(libs.litertlm.android)
    runtimeOnly(libs.litertlm.android) {
        // Kotlin reflection is only used by LiteRT-LM tools, which settings search does not expose.
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-reflect")
    }
    testImplementation(sharedAbi)
    testImplementation(libs.junit)
}

/** Read the pinned Java 21 AAR and expose its signatures to the project's JDK 17 javac. */
@CacheableTask
abstract class LiteRtJavaAbi : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val archive: RegularFileProperty

    @get:OutputFile
    abstract val output: RegularFileProperty

    @TaskAction
    fun generate() {
        val abi = output.get().asFile
        abi.parentFile.mkdirs()

        ZipFile(archive.get().asFile).use { aar ->
            JarInputStream(aar.getInputStream(aar.getEntry("classes.jar"))).use { input ->
                JarOutputStream(abi.outputStream().buffered()).use { jar ->
                    for (entry in generateSequence { input.nextJarEntry }) {
                        if (!entry.name.endsWith(".class")) continue

                        jar.putNextEntry(JarEntry(entry.name).apply { time = 0 })
                        jar.write(signature(input.readBytes()))
                        jar.closeEntry()
                    }
                }
            }
        }
    }

    private fun signature(bytes: ByteArray): ByteArray {
        val writer = ClassWriter(0)
        val visitor = object : ClassVisitor(Opcodes.ASM9, writer) {
            override fun visit(
                version: Int, access: Int, name: String, signature: String?, superName: String?,
                interfaces: Array<out String>?,
            ) {
                super.visit(minOf(version, Opcodes.V17), access, name, signature, superName, interfaces)
            }
        }
        ClassReader(bytes).accept(visitor, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
        return writer.toByteArray()
    }
}

/** Remove library APK components so AAPT does not make them R8 roots in this DEX-only module. */
@CacheableTask
abstract class StripAssistantManifestComponents : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    @get:OutputFile
    abstract val updatedManifest: RegularFileProperty

    @TaskAction
    fun strip() {
        val doc = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(mergedManifest.get().asFile)
        val app = doc.getElementsByTagName("application").item(0) as Element?
        if (app != null) {
            app.removeAttributeNS("http://schemas.android.com/apk/res/android", "appComponentFactory")
            val components = setOf("activity", "activity-alias", "service", "provider", "receiver")
            val children = app.childNodes
            for (index in children.length - 1 downTo 0) {
                val child = children.item(index)
                if (child is Element && child.tagName in components) {
                    app.removeChild(child)
                }
            }
        }

        val output = updatedManifest.get().asFile
        output.parentFile.mkdirs()
        TransformerFactory.newInstance().newTransformer().transform(DOMSource(doc), StreamResult(output))
    }
}

extensions.configure<ApplicationAndroidComponentsExtension> {
    onVariants { variant ->
        // Add the ABI after AGP configures javac, without adding duplicate classes to R8 or D8.
        val abi = files(liteRtJavaAbi.flatMap { it.output })
        variant.configureJavaCompileTask { javac -> javac.classpath = abi + javac.classpath }

        if (variant.buildType != "release") return@onVariants
        val stripTask = tasks.register<StripAssistantManifestComponents>("stripReleaseAssistantManifestComponents")
        variant.artifacts.use(stripTask)
            .wiredWithFiles(
                StripAssistantManifestComponents::mergedManifest,
                StripAssistantManifestComponents::updatedManifest,
            )
            .toTransform(SingleArtifact.MERGED_MANIFEST)
    }
}
