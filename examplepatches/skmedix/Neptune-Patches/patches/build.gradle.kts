import neptune.BenchCheck
import neptune.BundleMetadata
import neptune.ChangelogCheck
import neptune.CompactRuntime
import neptune.D8
import neptune.HermesCompile
import neptune.LanguageCheck
import neptune.MPE_USAGE
import neptune.MppBundle
import neptune.hermescFolder
import neptune.isWindows

plugins {
    id("neptune.kotlin")
}

val bundleVersion = providers.gradleProperty("version")
val tag = providers.gradleProperty("releaseTag")
val asset = providers.gradleProperty("releaseAsset")
val root = rootProject.layout.projectDirectory
val resourceDir = layout.projectDirectory.dir("src/main/resources")

// tests/native: the checks against a real Discord APK (PrivacyTest, HbcPreludeTest, VerifyApk), with internal access.
val nativeTest = sourceSets.create("nativeTest") {
    kotlin.srcDir(root.dir("tests/native"))
}
kotlin.target.compilations.named("nativeTest") { associateWith(kotlin.target.compilations.getByName("main")) }

val bundledExtensions = configurations.dependencyScope("bundledExtensions").get()
val extensionMpe = configurations.resolvable("extensionMpe") {
    extendsFrom(bundledExtensions)
    attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(MPE_USAGE)) }
}
val r8 = configurations.create("r8") { isCanBeConsumed = false; isTransitive = false }
val terser = configurations.create("terser") { isCanBeConsumed = false; isTransitive = false }
val acorn = configurations.create("acorn") { isCanBeConsumed = false; isTransitive = false }
val hermesCompiler = configurations.create("hermesCompiler") { isCanBeConsumed = false; isTransitive = false }

dependencies {
    implementation(libs.morphe.api)
    implementation(libs.gson)
    root.dir("extensions").asFile.listFiles { file -> file.isDirectory }!!
        .forEach { bundledExtensions(project(":extensions:${it.name}")) }
    r8(libs.r8)
    for ((configuration, library) in listOf(terser to libs.terser, acorn to libs.acorn, hermesCompiler to libs.hermes.compiler))
        addProvider<MinimalExternalModuleDependency, ExternalModuleDependency>(configuration.name, library) {
            artifact { type = "tgz"; extension = "tgz" }
        }
}

// Only known files come out of the npm tarballs.
val tools = tasks.register<Sync>("tools") {
    description = "Unpacks Terser, Acorn and this host's hermesc."
    into(layout.buildDirectory.dir("tools"))
    from(terser.elements.map { tarTree(it.single()) }) { include("package/dist/bundle.min.js"); eachFile { path = "terser.js" } }
    from(acorn.elements.map { tarTree(it.single()) }) { include("package/dist/acorn.js"); eachFile { path = "acorn.js" } }
    from(hermesCompiler.elements.map { tarTree(it.single()) }) {
        include("package/hermesc/$hermescFolder/*")
        eachFile { path = "hermesc/$name" }
    }
    includeEmptyDirs = false
}

val compactRuntime = tasks.register<CompactRuntime>("compactRuntime") {
    description = "Compacts the runtime HbcPrelude injects into Discord."
    script = root.file("scripts/compact_runtime.cjs")
    this.terser = layout.file(tools.map { it.destinationDir.resolve("terser.js") })
    this.acorn = layout.file(tools.map { it.destinationDir.resolve("acorn.js") })
    source = resourceDir.file("venus/bootstrap.js")
    version = bundleVersion
    output = layout.buildDirectory.file("bootstrap.js")
}

val runtimeHbc = tasks.register<HermesCompile>("runtimeHbc") {
    description = "Compiles the compacted runtime to HBC98, which proves Discord's Hermes can run it."
    group = "verification"
    hermesc = layout.dir(tools.map { it.destinationDir.resolve("hermesc") })
    runtime = compactRuntime.flatMap { it.output }
    precompiled = layout.buildDirectory.file("bootstrap.precompile.js")
    bytecode = layout.buildDirectory.file("bootstrap.hbc")
}

val changelog = tasks.register<ChangelogCheck>("changelog") {
    description = "Checks that Morphe Manager can split CHANGELOG.md into its sections."
    group = "verification"
    script = root.file("scripts/release_notes.py")
    this.changelog = root.file("CHANGELOG.md")
    stamp = layout.buildDirectory.file("checks/changelog.ok")
}

val languages = tasks.register<LanguageCheck>("languages") {
    description = "Checks that every language file is valid and translates every text."
    group = "verification"
    this.languages = resourceDir.dir("venus/i18n")
    runtime = resourceDir.file("venus/bootstrap.js")
    texts = root.file("scripts/i18n_strings.cjs")
    workingDir = root
    stamp = layout.buildDirectory.file("checks/languages.ok")
}

val benches = tasks.register<BenchCheck>("benches") {
    description = "Keeps one optimization's benches out of main and releases."
    group = "verification"
    bench = root.dir("tests/bench")
    ref = providers.environmentVariable("GITHUB_REF")
    release = providers.environmentVariable("VENUS_RELEASE")
}

val privacyTest = tasks.register<JavaExec>("privacyTest") {
    description = "Checks every privacy stub target. -PoriginalApk=<base.apk> (or VENUS_ORIGINAL_APK) also checks " +
        "them against that Discord build."
    group = "verification"
    classpath = nativeTest.runtimeClasspath
    mainClass = "app.venus.patches.PrivacyTestKt"
    // It reads scripts/hbc/ops.txt.
    workingDir = root.asFile
    maxHeapSize = "1g"
    val apk = providers.gradleProperty("originalApk").orElse(providers.environmentVariable("VENUS_ORIGINAL_APK"))
    val fixtures = layout.buildDirectory.dir("privacy-fixtures")
    argumentProviders.add(CommandLineArgumentProvider {
        if (apk.isPresent) listOf(root.asFile.resolve(apk.get()).path, fixtures.get().asFile.path) else emptyList()
    })
}

tasks.named("check") { dependsOn(runtimeHbc, changelog, languages, benches, privacyTest) }

val patchesDex = tasks.register<D8>("dex") {
    description = "Dexes the patches for Morphe Manager, which runs them on the phone."
    this.r8.from(configurations.named("r8"))
    program.from(tasks.named("jar"))
    classpathJars.from(configurations.named("runtimeClasspath"))
    outputDir = layout.buildDirectory.dir("dex")
}

val mpp = tasks.register<MppBundle>("mpp") {
    description = "Builds the .mpp Morphe Manager installs."
    group = "build"
    manifest = bundleVersion.map {
        listOf("Manifest-Version: 1.0", "Name: Neptune Patches",
            "Description: Extra features and privacy options for Discord on Android.",
            "Version: $it", "Patcher-Version: 1.15.0",
            "Source: https://github.com/skmedix/Neptune-Patches",
            "Author: skmedix, VenusIsJaded", "License: GPL-3.0")
    }
    classes.from(sourceSets.main.map { it.output.classesDirs })
    resources = resourceDir
    runtime = compactRuntime.flatMap { it.output }
    mpe.from(extensionMpe)
    dex = patchesDex.flatMap { it.outputDir }
    bundle = layout.buildDirectory.zip(asset) { dir, name -> dir.file("libs/$name") }
    checksums = layout.buildDirectory.file("libs/SHA256SUMS")
}

val patchesList = tasks.register<JavaExec>("patchesList") {
    description = "Writes patches-list.json from the patches in the built .mpp."
    group = "build"
    val bundle = mpp.flatMap { it.bundle }
    inputs.file(bundle)
    outputs.file(root.file("patches-list.json"))
    classpath(bundle, configurations.named("runtimeClasspath"))
    mainClass = "util.PatchListGeneratorKt"
    workingDir = projectDir
    argumentProviders.add(CommandLineArgumentProvider { listOf(bundle.get().asFile.path) })
}

// One folder of jars for the shell tools that run tests/native (cold_boot.sh, verify_apk.sh):
// java -cp 'patches/build/native-tests/*' <main class>.
val nativeTestJar = tasks.register<Jar>("nativeTestJar") {
    archiveClassifier = "native-tests"
    from(nativeTest.output)
}
val nativeTests = tasks.register<Sync>("nativeTests") {
    description = "Collects tests/native and everything it needs into build/native-tests."
    from(tasks.named("jar"), nativeTestJar, nativeTest.runtimeClasspath.filter { it.isFile })
    into(layout.buildDirectory.dir("native-tests"))
}

tasks.named("assemble") { dependsOn(mpp, patchesList, nativeTests) }

tasks.register<BundleMetadata>("bundleMetadata") {
    description = "Writes patches-bundle.json for a release."
    group = "build"
    version = bundleVersion
    releaseTag = tag
    releaseAsset = asset
    releaseNotes = root.file("scripts/release_notes.py")
    output = root.file("patches-bundle.json")
}

// For scripts that run Terser, Acorn, hermesc or Morphe directly (tests/bench, tests/ui, scripts/hbc). On Windows it
// adds Linux's hermesc too, for the HBC98 VM benches that run in WSL.
tasks.register<Copy>("devTools") {
    description = "Copies the pinned tools to work/tools."
    from(tools) { exclude("hermesc/**") }
    for (folder in setOf(hermescFolder, if (isWindows) "linux64-bin" else hermescFolder))
        from(hermesCompiler.elements.map { tarTree(it.single()) }) {
            include("package/hermesc/$folder/*")
            eachFile { path = name }
        }
    from(configurations.named("compileClasspath").map { it.filter { file -> file.name.startsWith("morphe-desktop") } }) {
        rename { "morphe.jar" }
    }
    includeEmptyDirs = false
    into(root.dir("work/tools"))
}
