import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.tasks.Jar
import org.gradle.process.ExecOperations

@CacheableTask
abstract class GenerateTargetBindingsTask @Inject constructor(
    private val execOperations: ExecOperations,
) : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val profileFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val productCatalogFile: RegularFileProperty

    @get:Optional
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val portBundleFile: RegularFileProperty

    @get:Classpath
    abstract val compilerClasspath: ConfigurableFileCollection

    @get:OutputFile
    abstract val bindingsOutputFile: RegularFileProperty

    @get:OutputFile
    abstract val admissionOutputFile: RegularFileProperty

    @TaskAction
    fun generate() {
        execOperations.javaexec {
            classpath(compilerClasspath)
            mainClass.set("dev.jason.gboardpatches.tools.bindings.TargetBindingGenerator")
            args(
                profileFile.get().asFile.absolutePath,
                productCatalogFile.get().asFile.absolutePath,
                portBundleFile.orNull?.asFile?.absolutePath ?: "-",
                bindingsOutputFile.get().asFile.absolutePath,
                admissionOutputFile.get().asFile.absolutePath,
            )
        }
    }
}

group = "dev.jason.gboardpatches"

val generatedPatchInfoDir = layout.buildDirectory.dir("generated/sources/patchBuildInfo/kotlin/main")
val generatedVersionBindingsDir = layout.buildDirectory.dir("generated/sources/versionBindings/kotlin/main")
val generatedPreviewAssetsResourcesDir = layout.buildDirectory.dir("generated/resources/previewAssets/main")
val generatedQuickJsResourcesDir = layout.buildDirectory.dir("generated/resources/quickJsNative/main")
val generatedOfflineNativeResourcesDir = layout.buildDirectory.dir("generated/resources/offlineVoiceNative/main")
val generatedSettingsTextResourcesDir = layout.buildDirectory.dir("generated/resources/settingsText/main")
val generatedSettingsTextIndexResourcesDir = layout.buildDirectory.dir("generated/resources/settingsTextIndex/main")
val extensionQuickJsAssetsDir = project(":extensions:extension").layout.buildDirectory.dir(
    "generated/quickJsAssets/gboardpatches"
)
val extensionOfflineNativeAssetsDir = project(":extensions:rambler-enhancements").layout.buildDirectory.dir(
    "generated/offlineNativeAssets/rambler-offline-native"
)
val extensionSettingsTextAssetsDir = project(":extensions:extension").layout.buildDirectory.dir(
    "generated/settingsTextAssets/gboard-settings-text"
)
val bindingCompilerSourceSet = sourceSets.create("bindingCompiler") {
    java.srcDir("src/bindingCompiler/kotlin")
}
val patchMetadataSourceSet = sourceSets.create("patchMetadata") {
    java.srcDir("src/patchMetadata/kotlin")
}
patchMetadataSourceSet.compileClasspath += sourceSets.main.get().output
patchMetadataSourceSet.runtimeClasspath += sourceSets.main.get().output
val utf8Bom = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
val previewAssetsSourceDir = layout.projectDirectory.dir("src/main/resources/settings-previews")
val portBundleOverride = providers.gradleProperty("gboardPortBundleFile")
val versionBindingsOverride = providers.gradleProperty("gboardReviewedBindingsFile")
if (portBundleOverride.isPresent != versionBindingsOverride.isPresent) {
    throw GradleException(
        "gboardPortBundleFile and gboardReviewedBindingsFile must be provided together"
    )
}
val versionBindingsProfile = objects.fileProperty().apply {
    set(layout.projectDirectory.file("src/main/resources/gboard/gboard-version-bindings.json"))
    if (versionBindingsOverride.isPresent) {
        set(layout.file(versionBindingsOverride.map { path -> file(path) }))
    }
}
val gboardProductCatalog = layout.projectDirectory.file(
    "src/main/resources/gboard/gboard-port-product-catalog.json"
)
val gboardWuSyncExtensionTasks = listOf(
    project(":extensions:extension").tasks.named("syncExtension"),
    project(":extensions:calculator").tasks.named("syncExtension"),
)
val ramblerSyncExtensionTask =
    project(":extensions:rambler-enhancements").tasks.named("syncExtension")
val syncExtensionTasks = gboardWuSyncExtensionTasks + listOf(
    ramblerSyncExtensionTask,
)
val runtimeAbiOutputDirectories = gboardWuSyncExtensionTasks.map { task ->
    task.map { it.outputs.files.singleFile }
}
val ramblerRuntimeAbiOutputDirectory = ramblerSyncExtensionTask.map { task ->
    task.outputs.files.singleFile
}
val compiledPatchClasses = layout.buildDirectory.dir("classes/kotlin/main")

configurations.named(patchMetadataSourceSet.implementationConfigurationName) {
    extendsFrom(configurations["implementation"])
}

sourceSets.test {
    compileClasspath += bindingCompilerSourceSet.output
    runtimeClasspath += bindingCompilerSourceSet.output
}

val generatePatchBuildInfo = tasks.register("generatePatchBuildInfo") {
    val outputDir = generatedPatchInfoDir
    val patchVersion = project.version.toString()

    inputs.property("patchVersion", patchVersion)
    outputs.dir(outputDir)

    doLast {
        val packageDir = outputDir.get().file("dev/jason/gboardpatches/patches/shared").asFile
        packageDir.mkdirs()

        packageDir.resolve("PatchBuildInfo.kt").writeText(
            """
            package dev.jason.gboardpatches.patches.shared

            internal object PatchBuildInfo {
                const val VERSION = "$patchVersion"
            }
            """.trimIndent()
        )
    }
}

val generatePreviewAssetsIndex = tasks.register("generatePreviewAssetsIndex") {
    val sourceDir = previewAssetsSourceDir
    val outputFile = generatedPreviewAssetsResourcesDir.map { directory ->
        directory.file("settings-previews/index.txt")
    }

    inputs.dir(sourceDir)
    outputs.file(outputFile)

    doLast {
        val sourceRoot = sourceDir.asFile
        if (!sourceRoot.exists()) {
            throw GradleException("Preview assets directory not found: $sourceRoot")
        }

        val indexedAssets = sourceRoot.walkTopDown()
            .filter { file -> file.isFile && file.name != "index.txt" }
            .map { file -> file.relativeTo(sourceRoot).invariantSeparatorsPath }
            .sorted()
            .toList()

        if (indexedAssets.isEmpty()) {
            throw GradleException("No preview assets found under $sourceRoot")
        }

        val output = outputFile.get().asFile
        output.parentFile.mkdirs()
        output.writeText(
            indexedAssets.joinToString(
                separator = System.lineSeparator(),
                postfix = System.lineSeparator()
            ),
            Charsets.UTF_8
        )
    }
}

val syncQuickJsNativeResources = tasks.register<Sync>("syncQuickJsNativeResources") {
    dependsOn(":extensions:extension:generateQuickJsNativePayload")
    from(extensionQuickJsAssetsDir) {
        include("libgboardpatches_quickjs.so.gz")
    }
    into(generatedQuickJsResourcesDir.map { it.dir("quickjs-native") })
}

val skipNativeOfflineBuild = providers.gradleProperty("skipNativeOfflineBuild")
    .map(String::toBoolean)
    .orElse(false)
    .get()

val syncOfflineVoiceNativeResources = tasks.register<Sync>("syncOfflineVoiceNativeResources") {
    dependsOn(
        if (skipNativeOfflineBuild) {
            ":extensions:rambler-enhancements:generateOfflineNativeManifestStub"
        } else {
            ":extensions:rambler-enhancements:prepareOfflineNativePayloads"
        }
    )
    from(extensionOfflineNativeAssetsDir) {
        include("arm64-v8a/*.so.gz")
    }
    into(generatedOfflineNativeResourcesDir.map { it.dir("offline-voice-native") })
}

val syncSettingsTextResources = tasks.register<Sync>("syncSettingsTextResources") {
    dependsOn(":extensions:extension:generateSettingsText")
    from(extensionSettingsTextAssetsDir) {
        include("*.bin.gz")
    }
    into(generatedSettingsTextResourcesDir.map { it.dir("gboard-settings-text") })
}

val generateSettingsTextAssetsIndex = tasks.register("generateSettingsTextAssetsIndex") {
    dependsOn(syncSettingsTextResources)
    val sourceDir = generatedSettingsTextResourcesDir.map { it.dir("gboard-settings-text") }
    val outputFile = generatedSettingsTextIndexResourcesDir.map { directory ->
        directory.file("gboard-settings-text/index.txt")
    }

    inputs.dir(sourceDir)
    outputs.file(outputFile)

    doLast {
        val sourceRoot = sourceDir.get().asFile
        val indexedAssets = sourceRoot.listFiles()
            .orEmpty()
            .filter { file -> file.isFile && file.name.endsWith(".bin.gz") }
            .map { file -> file.name }
            .sorted()

        if (indexedAssets.isEmpty()) {
            throw GradleException("No settings text binary assets found under $sourceRoot")
        }

        val output = outputFile.get().asFile
        output.parentFile.mkdirs()
        output.writeText(
            indexedAssets.joinToString(
                separator = System.lineSeparator(),
                postfix = System.lineSeparator()
            ),
            Charsets.UTF_8
        )
    }
}

val generateGboardVersionBindings = tasks.register<GenerateTargetBindingsTask>(
    "generateGboardVersionBindings"
) {
    val outputFile = generatedVersionBindingsDir.map { directory ->
        directory.file(
            "dev/jason/gboardpatches/patches/gboard/shared/generated/GboardVersionBindings.kt"
        )
    }
    val admissionOutputFile = generatedVersionBindingsDir.map { directory ->
        directory.file(
            "dev/jason/gboardpatches/patches/gboard/shared/generated/GboardTargetAdmission.kt"
        )
    }

    dependsOn(bindingCompilerSourceSet.classesTaskName)
    profileFile.set(versionBindingsProfile)
    productCatalogFile.set(gboardProductCatalog)
    if (portBundleOverride.isPresent) {
        portBundleFile.set(layout.file(portBundleOverride.map { path -> file(path) }))
    }
    compilerClasspath.from(bindingCompilerSourceSet.runtimeClasspath)
    bindingsOutputFile.set(outputFile)
    this.admissionOutputFile.set(admissionOutputFile)
}

patches {
    about {
        name = "Rambler Bangla"
        description = "Unified 69-patch Morphe 2.6 suite for Gboard 18.5.4: Bengali-first Rambler Lite script policy, phonetic Bangla & multilingual dictation engine (RBLM v5 + RBLR v2 + True Viterbi CRFs), AMOLED Dark Keyboard + Rambler Extras + Hidden Flags (nl-morphe-patches), all Rambler Enhancements (with 9 new zero-alloc waveforms, Commit Sweep & procedural Dictation Sounds), PixelBoard 1.4.0 dynamic patches (Unlimited Undo, Unlimited Translate, Inline Spell Checker Chips, TalkBack fix), and all 49 Gboard Patches (v4.7.0)."
        source = "https://github.com/muhib-karim/Rambler-Bangla"
        author = "muhib-karim (with credits to Gboard-patches by Jason Wu, gboard-rambler-enhancements by abotmaker, PixelBoard by Akshay Kadam, and nl-morphe-patches by johninnld)"
        contact = "https://github.com/muhib-karim/Rambler-Bangla/issues"
        website = "https://muhib-karim.github.io/Rambler-Bangla/"
        license = "GPLv3"
    }
}

sourceSets.named("main") {
    java.srcDir(generatedPatchInfoDir)
    java.srcDir(generatedVersionBindingsDir)
    resources.srcDir(generatedPreviewAssetsResourcesDir)
    resources.srcDir(generatedQuickJsResourcesDir)
    resources.srcDir(generatedOfflineNativeResourcesDir)
    resources.srcDir(generatedSettingsTextResourcesDir)
    resources.srcDir(generatedSettingsTextIndexResourcesDir)
    resources.srcDir("../extensions/rambler-enhancements/src/main/resources")
}

dependencies {
    implementation(libs.gson)
    add(bindingCompilerSourceSet.implementationConfigurationName, libs.gson)
    add(patchMetadataSourceSet.implementationConfigurationName, libs.gson)
    testImplementation(libs.gson)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.ow2.asm:asm-analysis:9.7.1")
    testImplementation("org.ow2.asm:asm-tree:9.7.1")
}

tasks {
    val verifyGboardCapabilityWiring = register<JavaExec>("verifyGboardCapabilityWiring") {
        description = "Fails packaging when admitted Gboard contributions are not wired."
        dependsOn("compileKotlin")
        classpath = sourceSets.main.get().runtimeClasspath
        mainClass.set(
            "dev.jason.gboardpatches.patches.gboard.registry.GboardCapabilityWiringVerifier"
        )
        args(gboardProductCatalog.asFile.absolutePath)
    }

    val mppJar = named<Jar>("jar") {
        dependsOn(verifyGboardCapabilityWiring)
        dependsOn(syncExtensionTasks)
    }

    named<Test>("test") {
        maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
        val builtMpp = mppJar.flatMap { task -> task.archiveFile }
        dependsOn(mppJar)
        dependsOn(syncExtensionTasks)
        inputs.file(builtMpp)
        runtimeAbiOutputDirectories.forEach { directory ->
            inputs.dir(directory).withPathSensitivity(PathSensitivity.RELATIVE)
        }
        inputs.dir(ramblerRuntimeAbiOutputDirectory)
            .withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.dir(compiledPatchClasses)
            .withPathSensitivity(PathSensitivity.RELATIVE)
        doFirst {
            systemProperty("gboard.test.mpp", builtMpp.get().asFile.absolutePath)
            systemProperty(
                "gboard.runtimeAbiOutputDirectories",
                runtimeAbiOutputDirectories.joinToString(File.pathSeparator) { directory ->
                    directory.get().relativeTo(projectDir).invariantSeparatorsPath
                },
            )
            systemProperty(
                "rambler.runtimeAbiOutputDirectory",
                ramblerRuntimeAbiOutputDirectory.get()
                    .relativeTo(projectDir)
                    .invariantSeparatorsPath,
            )
            systemProperty(
                "gboard.compiledPatchClasses",
                compiledPatchClasses.get().asFile
                    .relativeTo(projectDir)
                    .invariantSeparatorsPath,
            )
        }
    }

    named("compileKotlin") {
        dependsOn(generatePatchBuildInfo, generateGboardVersionBindings)
    }

    named("processResources") {
        dependsOn(
            generatePreviewAssetsIndex,
            syncQuickJsNativeResources,
            syncOfflineVoiceNativeResources,
            syncSettingsTextResources,
            generateSettingsTextAssetsIndex
        )
    }

    named("sourcesJar") {
        dependsOn(
            generatePatchBuildInfo,
            generateGboardVersionBindings,
            generatePreviewAssetsIndex,
            syncQuickJsNativeResources,
            syncOfflineVoiceNativeResources,
            syncSettingsTextResources,
            generateSettingsTextAssetsIndex
        )
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build, patchMetadataSourceSet.classesTaskName)

        classpath = patchMetadataSourceSet.runtimeClasspath
        mainClass.set("dev.jason.gboardpatches.util.PatchListGeneratorKt")
    }

    register("normalizePatchMetadataEncoding") {
        description = "Ensures generated patch metadata JSON files are encoded as UTF-8 without BOM."

        doLast {
            listOf(
                rootProject.file("patches-bundle.json"),
                rootProject.file("patches-list.json"),
            ).forEach { jsonFile ->
                if (!jsonFile.exists()) {
                    return@forEach
                }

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
    // Fail-closed release gate: never package Android/release artifacts with stub native payloads.
    matching { it.name in setOf("buildAndroid", "generatePatchesList", "publish", "publishToMavenLocal") }.configureEach {
        doFirst {
            check(!skipNativeOfflineBuild) {
                "Release/packaging task $name cannot run with -PskipNativeOfflineBuild=true"
            }
        }
    }
    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
