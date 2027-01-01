// Modified by lavin33, 2026-12-04
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.commons.ClassRemapper
import org.objectweb.asm.commons.Remapper
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.jar.JarEntry
import java.util.jar.JarInputStream
import java.util.jar.JarOutputStream
import java.util.zip.GZIPOutputStream
import java.util.zip.ZipFile

buildscript {
    repositories { mavenCentral() }
    dependencies { classpath("org.ow2.asm:asm-commons:9.9") }
}

plugins {
    alias(libs.plugins.protobuf)
}

extension {
    name = "extensions/shared.mpe"
}

// The plugin renames every DEX to shared.mpe. Preserve secondary DEX files separately
// so the patcher can merge each one using its existing single-DEX extension API.
tasks.named<Sync>("syncExtension") {
    eachFile {
        val suffix = file.name.removePrefix("classes").removeSuffix(".dex")
        path = "shared$suffix.mpe"
    }
}

// The optional Downloads extension compiles against the same two ABI classes we ship here.
val offlinePlaybackAbi by configurations.creating {
    isCanBeConsumed = true
    isCanBeResolved = false
}
val offlinePlaybackAbiJar by tasks.registering(Jar::class) {
    archiveClassifier.set("offline-playback-abi")
    from(tasks.named<JavaCompile>("compileReleaseJavaWithJavac").flatMap { it.destinationDirectory }) {
        include("**/OfflinePlaybackEngine.class", "**/OfflinePlaybackEngine\$Listener.class")
    }
}
artifacts.add(offlinePlaybackAbi.name, offlinePlaybackAbiJar)

// The assistant uses shared extension APIs, never the host settings classes or the shared runtime dependencies.
val assistantAbi = configurations.create("assistantAbi") {
    isCanBeConsumed = true
    isCanBeResolved = false
}
val assistantAbiJar = tasks.register<Jar>("assistantAbiJar") {
    archiveClassifier.set("assistant-abi")
    from(tasks.named<JavaCompile>("compileReleaseJavaWithJavac").flatMap { it.destinationDirectory }) {
        include("app/morphe/extension/shared/**/*.class")
    }
}
artifacts.add(assistantAbi.name, assistantAbiJar)

android {
    namespace = "app.morphe.extension"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        // The caption tests run code that logs through android.util.Log.
        unitTests.isReturnDefaultValues = true
        unitTests.all { test ->
            // Gradle's default 512 MB heap overflows when Robolectric keeps one sandbox per SDK in the same JVM.
            test.maxHeapSize = "2g"
            // Robolectric needs Java 21 to create an Android 16 (SDK 36) sandbox.
            if (JavaVersion.current() < JavaVersion.VERSION_21) {
                test.filter.excludeTestsMatching("*YouTubeChromeTest.globalOpaqueUsesItsExistingColorPath*")
            }
        }
    }
}

// Do not link extension calls against the OkHttp, Okio or Kotlin versions in the host APK.
val httpRuntime by configurations.creating {
    isCanBeConsumed = false
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
    }
    // Compile annotations are already available. The dex-only extension has no AndroidX initializer.
    exclude(group = "androidx.annotation")
    exclude(group = "androidx.startup")
}
val relocateHttpRuntime by tasks.registering(RelocateHttpRuntime::class) {
    archives.from(httpRuntime)
    output.set(layout.buildDirectory.file("http-runtime/runtime.jar"))
}

dependencies {
    httpRuntime(libs.okhttp3)
    implementation(files(relocateHttpRuntime.flatMap { it.output }))
    compileOnly("org.jetbrains:annotations:13.0")
    compileOnly("org.codehaus.mojo:animal-sniffer-annotations:1.24")
    testImplementation("org.jetbrains:annotations:13.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("androidx.constraintlayout:constraintlayout:2.2.2")
    testImplementation("net.bytebuddy:byte-buddy:1.18.2")
    // UI regression tests execute the same Litho host checks as the extension.
    testImplementation(project(":extensions:shared:stub"))
    // The Android SDK has only stubs of org.json, which the caption translator tests need to run.
    testImplementation("net.sf.kxml:kxml2:2.3.0")
    testImplementation("org.json:json:20240303")
    compileOnly(libs.annotation)
    compileOnly(libs.preference)

    implementation(libs.androidx.javascriptengine)
    implementation(libs.androidx.webkit)
    implementation(libs.collections4)
    implementation(libs.gson)
    implementation(libs.lang3)

    implementation(libs.nanohttpd)
    implementation(libs.protobuf.javalite)

    implementation(libs.hiddenapi)

    coreLibraryDesugaring(libs.desugar.jdk.libs)
    compileOnly(project(":extensions:shared:stub"))
}

abstract class RelocateHttpRuntime : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val archives: ConfigurableFileCollection

    @get:OutputFile
    abstract val output: RegularFileProperty

    private val packages = listOf("okhttp3/", "okio/", "kotlin/")
    private val prefix = "rvx/http/"
    private val className = Regex("[A-Za-z0-9_$.]+")
    private val remapper = object : Remapper(Opcodes.ASM9) {
        override fun map(internalName: String): String =
            if (packages.any(internalName::startsWith)) "$prefix$internalName" else internalName

        override fun mapValue(value: Any?): Any? {
            if (value is String && value.matches(className)) {
                val original = value.replace('.', '/')
                val relocated = map(original)
                if (relocated != original) return relocated.replace('/', '.')
            }
            return super.mapValue(value)
        }
    }

    @TaskAction
    fun relocate() {
        val outputJar = output.get().asFile
        outputJar.parentFile.mkdirs()
        JarOutputStream(outputJar.outputStream().buffered()).use { jar ->
            for (archive in archives.files.sortedBy { it.name }) {
                ZipFile(archive).use { zip ->
                    if (archive.extension == "aar") {
                        copyAndroidRuntime(zip, jar)
                    } else {
                        for (entry in zip.entries().asSequence()) {
                            if (!isRuntimeClass(entry.name)) continue
                            copyClass(zip.getInputStream(entry).use { it.readBytes() }, jar)
                        }
                    }
                }
            }
        }
    }

    private fun copyAndroidRuntime(zip: ZipFile, jar: JarOutputStream) {
        // Only DEX is merged into the host. Keep OkHttp's cookie public-suffix database
        // in that DEX instead of relying on an asset or initializer in the host manifest.
        val compressed = ByteArrayOutputStream()
        GZIPOutputStream(compressed).use { gzip ->
            zip.getInputStream(zip.getEntry("assets/PublicSuffixDatabase.list")).use { it.copyTo(gzip) }
        }
        val suffixList = Base64.getEncoder().encodeToString(compressed.toByteArray()).chunked(60000)

        var loaders = 0
        JarInputStream(zip.getInputStream(zip.getEntry("classes.jar"))).use { input ->
            for (entry in generateSequence { input.nextJarEntry }) {
                if (!isRuntimeClass(entry.name) ||
                    entry.name == "okhttp3/internal/platform/PlatformInitializer.class"
                ) continue

                if (entry.name == "okhttp3/internal/publicsuffix/AssetPublicSuffixList.class") {
                    loaders += copyClass(input.readBytes(), jar, suffixList)
                } else {
                    copyClass(input.readBytes(), jar)
                }
            }
        }
        check(loaders == 1) { "Expected one Android OkHttp public-suffix loader" }
    }

    private fun isRuntimeClass(name: String): Boolean =
        name.endsWith(".class") && packages.any(name::startsWith)

    private fun copyClass(bytes: ByteArray, jar: JarOutputStream, suffixList: List<String>? = null): Int {
        val source = ClassReader(bytes)
        val writer = ClassWriter(0)
        val relocated = ClassRemapper(writer, remapper)
        var loaders = 0
        val visitor = if (suffixList == null) relocated else object : ClassVisitor(Opcodes.ASM9, relocated) {
            override fun visitMethod(
                access: Int,
                name: String,
                descriptor: String,
                signature: String?,
                exceptions: Array<String>?,
            ): MethodVisitor? {
                val method = super.visitMethod(access, name, descriptor, signature, exceptions)
                if (name != "listSource" || descriptor != "()Lokio/Source;") return method
                emitSuffixLoader(method, suffixList)
                loaders++
                return null
            }
        }

        source.accept(visitor, 0)
        jar.putNextEntry(JarEntry("${remapper.map(source.className)}.class").apply { time = 0 })
        jar.write(writer.toByteArray())
        jar.closeEntry()
        return loaders
    }

    private fun emitSuffixLoader(method: MethodVisitor, suffixList: List<String>) = with(method) {
        visitCode()
        visitTypeInsn(Opcodes.NEW, "java/util/zip/GZIPInputStream")
        visitInsn(Opcodes.DUP)
        visitTypeInsn(Opcodes.NEW, "java/io/ByteArrayInputStream")
        visitInsn(Opcodes.DUP)
        visitMethodInsn(Opcodes.INVOKESTATIC, "java/util/Base64", "getDecoder", "()Ljava/util/Base64\$Decoder;", false)
        visitLdcInsn(suffixList.first())
        for (part in suffixList.drop(1)) {
            visitLdcInsn(part)
            visitMethodInsn(
                Opcodes.INVOKEVIRTUAL, "java/lang/String", "concat", "(Ljava/lang/String;)Ljava/lang/String;", false,
            )
        }
        visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/util/Base64\$Decoder", "decode", "(Ljava/lang/String;)[B", false)
        visitMethodInsn(Opcodes.INVOKESPECIAL, "java/io/ByteArrayInputStream", "<init>", "([B)V", false)
        visitMethodInsn(Opcodes.INVOKESPECIAL, "java/util/zip/GZIPInputStream", "<init>", "(Ljava/io/InputStream;)V", false)
        visitMethodInsn(Opcodes.INVOKESTATIC, "okio/Okio", "source", "(Ljava/io/InputStream;)Lokio/Source;", false)
        visitInsn(Opcodes.ARETURN)
        visitMaxs(7, 1)
        visitEnd()
    }
}

protobuf {
    protoc {
        artifact = libs.protobuf.protoc.get().toString()
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("java") {
                    option("lite")
                }
            }
        }
    }
}
