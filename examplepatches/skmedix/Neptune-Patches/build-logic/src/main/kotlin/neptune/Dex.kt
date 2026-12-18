package neptune

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.artifacts.transform.InputArtifact
import org.gradle.api.artifacts.transform.TransformAction
import org.gradle.api.artifacts.transform.TransformOutputs
import org.gradle.api.artifacts.transform.TransformParameters
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileSystemLocation
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import java.util.zip.ZipFile
import javax.inject.Inject

/** The Usage of the variant an extension publishes its .mpe as. */
const val MPE_USAGE = "neptune-mpe"

/** Dexes JVM classes with R8's D8, in release mode for Android 8 (API 26) and up. */
@CacheableTask
abstract class D8 : DefaultTask() {
    @get:Classpath abstract val r8: ConfigurableFileCollection
    @get:Classpath abstract val program: ConfigurableFileCollection
    @get:Classpath abstract val library: ConfigurableFileCollection
    @get:Classpath abstract val classpathJars: ConfigurableFileCollection
    /** An .mpe is a single dex file, so an extension may not grow past one. */
    @get:Input abstract val singleDex: Property<Boolean>
    @get:OutputDirectory abstract val outputDir: DirectoryProperty
    @get:Inject abstract val exec: ExecOperations
    @get:Inject abstract val files: FileSystemOperations

    init {
        singleDex.convention(false)
    }

    @TaskAction
    fun dex() {
        val out = outputDir.get().asFile
        files.delete { delete(out) }
        out.mkdirs()
        exec.javaexec {
            classpath(r8)
            mainClass.set("com.android.tools.r8.D8")
            maxHeapSize = "512m"
            args("--release", "--min-api", "26")
            library.forEach { args("--lib", it) }
            classpathJars.forEach { args("--classpath", it) }
            args("--output", out)
            args(program.files)
        }
        val dexes = out.list()!!.filter { it.endsWith(".dex") }
        if (singleDex.get() && dexes != listOf("classes.dex")) throw GradleException("Expected one classes.dex, got $dexes")
    }
}

/** Takes android.jar out of an SDK platform zip. */
abstract class AndroidJar : TransformAction<TransformParameters.None> {
    @get:InputArtifact @get:PathSensitive(PathSensitivity.NAME_ONLY) abstract val zip: Provider<FileSystemLocation>

    override fun transform(outputs: TransformOutputs) {
        ZipFile(zip.get().asFile).use { platform ->
            val entry = platform.entries().asSequence().single { Regex("android-[^/]+/android\\.jar").matches(it.name) }
            platform.getInputStream(entry).use { input -> outputs.file("android.jar").outputStream().use { input.copyTo(it) } }
        }
    }
}

/**
 * Discord's R8 renamed or removed the Kotlin stdlib's collection, text, range, io, Result, Unit and function classes,
 * so an extension that calls them compiles but fails to link inside Discord. Extensions use Java APIs instead.
 */
@CacheableTask
abstract class HostLinkageCheck : DefaultTask() {
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val classes: ConfigurableFileCollection
    @get:Input abstract val forbidden: ListProperty<String>
    @get:OutputFile abstract val stamp: RegularFileProperty

    init {
        forbidden.convention(listOf("kotlin/text/", "kotlin/collections/", "kotlin/Result", "kotlin/Unit", "kotlin/io/",
            "kotlin/ranges/", "kotlin/jvm/functions/"))
    }

    @TaskAction
    fun check() {
        val names = forbidden.get()
        classes.asFileTree.matching { include("**/*.class") }.visit {
            if (isDirectory) return@visit
            // Class names in the constant pool are plain UTF-8, so a Latin-1 view finds them byte for byte.
            val text = String(file.readBytes(), Charsets.ISO_8859_1)
            names.firstOrNull { it in text }?.let { throw GradleException("Unsafe host Kotlin helper in $relativePath: $it; use Java APIs") }
        }
        stamp.get().asFile.writeText("ok\n")
    }
}
