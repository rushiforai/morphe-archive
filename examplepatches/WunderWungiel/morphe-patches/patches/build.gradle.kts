import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

group = "io.github.wunderwungiel.patches"
base.archivesName = "morphe-patches"

patches {
    about {
        name = "Wunder's patches"
        description = "Personal-use Morphe patches"
        source = "git@github.com:WunderWungiel/morphe-patches.git"
        author = "Wunder Wungiel"
        contact = "na"
        website = "https://github.com/WunderWungiel/morphe-patches"
        license = "GPLv3"
    }
}

val d8 = configurations.create("d8")
val androidApi = configurations.create("androidApi")
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")
val stepsAppCloudy = configurations.create("stepsAppCloudy")
val eduVulcanRuntimeLibraries = configurations.create("eduVulcanRuntimeLibraries")
val niagaraRuntimeLibraries = configurations.create("niagaraRuntimeLibraries")
val niagaraRuntimeJars = files(provider {
    niagaraRuntimeLibraries.map { aar -> zipTree(aar).matching { include("classes.jar") }.singleFile }
})
// Compile-only: D8 leaves these annotations out of the extensions.
val androidxAnnotation = configurations.create("androidxAnnotation")
val cronetApi = configurations.create("cronetApi")
// Compile-only: the app ships these classes itself.
val cronetApiJar = files(provider { zipTree(cronetApi.singleFile).matching { include("classes.jar") }.singleFile })

dependencies {
    testImplementation(kotlin("test-junit5"))
    testImplementation(libs.arsclib)
    testImplementation(files(eduVulcanRuntimeLibraries))
    eduVulcanRuntimeLibraries("org.jsoup:jsoup:1.17.2") { isTransitive = false }
    eduVulcanRuntimeLibraries(libs.gson) { isTransitive = false }
    cronetApi("org.chromium.net:cronet-api:141.7340.3@aar") { isTransitive = false }
    testImplementation(cronetApiJar)
    androidxAnnotation(libs.androidx.annotation) { isTransitive = false }
    testImplementation(files(androidxAnnotation))
    for (module in listOf("api", "provider", "aidl", "shared")) {
        niagaraRuntimeLibraries("dev.rikka.shizuku:$module:13.1.5@aar") { isTransitive = false }
    }
    testImplementation("org.json:json:20240303")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.1")
    d8(libs.r8)
    // All of Android 11, which replaces an Android SDK. It also has hidden APIs, so check that an API is public.
    androidApi("org.robolectric:android-all:11-robolectric-6757853") { isTransitive = false }
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }
    stepsAppCloudy("com.github.skydoves:cloudy-native:0.7.1@aar") { isTransitive = false }
}

// Lets D8 compile the patches without an Android SDK.
kotlin.compilerOptions.freeCompilerArgs.addAll("-Xlambdas=class", "-Xstring-concat=inline")

tasks.test {
    useJUnitPlatform()
    val stepsAppFixture = providers.environmentVariable("STEPSAPP_TEST_ARCHIVE")
    if (stepsAppFixture.isPresent) {
        systemProperty("stepsapp.test.archive", stepsAppFixture.get())
        inputs.file(stepsAppFixture).withPropertyName("authorizedStepsAppArchive")
    }
    val flameFixture = providers.environmentVariable("FLAME_TEST_ARCHIVE")
    if (flameFixture.isPresent) {
        systemProperty("flame.test.archive", flameFixture.get())
        inputs.file(flameFixture).withPropertyName("authorizedFlameArchive")
    }
    val eduVulcanFixture = providers.environmentVariable("EDUVULCAN_TEST_ARCHIVE")
    if (eduVulcanFixture.isPresent) {
        systemProperty("eduvulcan.test.archive", eduVulcanFixture.get())
        inputs.file(eduVulcanFixture).withPropertyName("authorizedEduVulcanArchive")
    }
    val fruitNinjaFixture = providers.environmentVariable("FRUITNINJA_TEST_ARCHIVE")
    if (fruitNinjaFixture.isPresent) {
        systemProperty("fruitninja.test.archive", fruitNinjaFixture.get())
        inputs.file(fruitNinjaFixture).withPropertyName("authorizedFruitNinjaArchive")
    }
    // ConventionsTest reads these, so a change to them has to run the tests again.
    inputs.file(rootProject.file("AGENTS.md")).withPropertyName("guidelines")
    inputs.files(
        fileTree("src") { include("**/*.kt") },
        rootProject.fileTree("docs") { include("*-analysis.md") },
        rootProject.fileTree("extensions") { include("**/*.java") },
    ).withPropertyName("checkedSources").withPathSensitivity(PathSensitivity.RELATIVE)
    testLogging { events("passed", "skipped", "failed") }
}

// Extensions are the Java code added to the apps. The Morphe plugin can only build them with an Android SDK,
// so they have no build files of their own and are compiled here instead.
fun registerExtension(
    name: String,
    minApi: Int,
    compileClasspath: FileCollection,
): Provider<Directory> {
    val slug = name.lowercase()
    val taskPrefix = name.replaceFirstChar { it.lowercase() }
    val compile = tasks.register<JavaCompile>("compile${name}Runtime") {
        source(fileTree(rootProject.file("extensions/$slug/src/main/java")) { include("**/*.java") })
        classpath = compileClasspath
        destinationDirectory.set(layout.buildDirectory.dir("${slug}-runtime/classes"))
        options.release.set(8)
        options.encoding = "UTF-8"
    }
    // Not a Jar task, as the Morphe plugin sets up every Jar task as a patches file.
    val runtimeJar = tasks.register<Zip>("${taskPrefix}RuntimeJar") {
        dependsOn(compile)
        from(compile.flatMap { it.destinationDirectory })
        destinationDirectory.set(layout.buildDirectory.dir("${slug}-runtime"))
        archiveFileName.set("runtime.jar")
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }
    val output = layout.buildDirectory.dir("${slug}-runtime/dex")
    tasks.register<JavaExec>("dex${name}Runtime") {
        dependsOn(runtimeJar)
        classpath = d8
        mainClass.set("com.android.tools.r8.D8")
        inputs.file(runtimeJar.flatMap { it.archiveFile })
        outputs.dir(output)
        doFirst {
            output.get().asFile.mkdirs()
            args = listOf("--release", "--min-api", minApi.toString(), "--lib", androidApi.singleFile.absolutePath,
                "--output", output.get().asFile.absolutePath, runtimeJar.get().archiveFile.get().asFile.absolutePath)
        }
    }
    return output
}

val stepsAppRuntimeDex = registerExtension("StepsApp", 32, androidApi)
val niagaraRuntimeDex = registerExtension("Niagara", 26, androidApi + androidxAnnotation + niagaraRuntimeJars)
tasks.named<Zip>("niagaraRuntimeJar") {
    // Filtering here rather than in from() lets Gradle notice when the filter changes.
    from(provider { niagaraRuntimeJars.map { jar -> zipTree(jar).matching { include("rikka/**", "moe/shizuku/**") } } })
}
val eduVulcanRuntimeDex = registerExtension("EduVulcan", 29, androidApi + androidxAnnotation + eduVulcanRuntimeLibraries + cronetApiJar)
tasks.named<Zip>("eduVulcanRuntimeJar") {
    from(provider { eduVulcanRuntimeLibraries.map { zipTree(it) } }) {
        include("org/jsoup/**", "com/google/gson/**")
    }
}
sourceSets["test"].java.apply {
    srcDir(rootProject.file("extensions/eduvulcan/src/main/java"))
    srcDir(rootProject.file("extensions/niagara/src/main/java"))
    // These need a newer Android API than the test classpath offers.
    exclude("**/WebMessages.java", "**/AppAccounts.java", "**/AppDatabase.java", "**/AppMessages.java", "**/CredentialStore.java", "**/LoginDialog.java", "**/WidgetLifetime.java",
        "**/ClosingAnimation.java", "**/TouchOverlay.java", "**/TouchReleaseActivity.java", "**/OpenMeteo.java", "**/WeatherApp.java",
        "**/CloseToIcon.java", "**/IconFinder.java", "**/IconSearch.java", "**/SearchKeyboard.java", "**/ShellService.java",
        "**/ShizukuAccess.java", "**/TouchSetup.java")
}
tasks.compileTestJava { options.release.set(11) }

tasks.processResources {
    // The licenses of the third-party code require the notices in the bundle. Files in META-INF are left out of it.
    from(rootProject.file("NOTICE")) {
        into("licenses")
        rename { "NOTICE.txt" }
    }
    dependsOn("dexStepsAppRuntime")
    from(stepsAppRuntimeDex) {
        include("classes.dex")
        into("extensions")
        rename("classes.dex", "stepsapp.mpe")
    }
    dependsOn("dexNiagaraRuntime")
    from(niagaraRuntimeDex) {
        include("classes.dex")
        into("extensions")
        rename("classes.dex", "niagara.mpe")
    }
    dependsOn("dexEduVulcanRuntime")
    from(eduVulcanRuntimeDex) {
        include("classes.dex")
        into("extensions")
        rename("classes.dex", "eduvulcan.mpe")
    }
    from(provider { zipTree(stepsAppCloudy.singleFile) }) {
        include("jni/arm64-v8a/librenderscript-toolkit.so", "jni/armeabi-v7a/librenderscript-toolkit.so")
        eachFile { path = path.replaceFirst("jni/", "stepsapp/") }
        includeEmptyDirs = false
    }
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    // Runs D8 on every class in the patches file (the patches and all bundled dependencies)
    // but outputs class files instead of dex, so the check sees the code as it runs on Android,
    // after D8 has replaced methods it backports such as List.of() and Optional.isEmpty().
    val desugarPatchesClasses = register("desugarPatchesClasses") {
        val classpath = sourceSets["main"].compileClasspath
        val output = layout.buildDirectory.file("animalsniffer/patches-desugared.jar")

        inputs.file(patchesFile)
        inputs.files(classpath)
        outputs.file(output)

        doLast {
            val patchesPath = patchesFile.get().asFile.toPath()
            val outputPath = output.get().asFile.toPath()

            D8.run(
                D8Command.builder()
                    .addProgramResourceProvider(ArchiveResourceProvider.fromArchive(patchesPath, true))
                    .addClasspathFiles(classpath.files.filter { it.exists() }.map { it.toPath() })
                    .setMode(CompilationMode.DEBUG)
                    .setMinApiLevel(26)
                    .setOutput(outputPath, OutputMode.ClassFile)
                    .build()
            )
        }
    }

    val extractPatchesClasses = register<Sync>("extractPatchesClasses") {
        from(desugarPatchesClasses.map { zipTree(it.outputs.files.singleFile) }) {
            include("**/*.class")
        }
        into(layout.buildDirectory.dir("animalsniffer/patches-classes"))
    }

    val checkAndroidApi = register<AnimalSniffer>("checkAndroidApi") {
        description = "Checks that the patches file only uses APIs available on Android."
        group = "verification"

        source(extractPatchesClasses)
        classpath = sourceSets["main"].compileClasspath
        animalsnifferSignatures = configurations["signature"]
        animalsnifferClasspath = configurations["animalsniffer"]
        // Only used to show source lines in the report.
        sourcesDirs = sourceSets["main"].allSource.sourceDirectories
        reports.text.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.text")
        reports.csv.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.csv")
    }

    check {
        dependsOn(checkAndroidApi)
    }

    // buildAndroid does not depend on check.
    named("buildAndroid") {
        dependsOn(checkAndroidApi)
    }

    build {
        dependsOn("buildAndroid")
    }

    register<JavaExec>("generatePatchesList") {
        group = "build"
        description = "Generate patches-list.json from the built patches file."
        dependsOn(build)
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("io.github.wunderwungiel.patches.util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath)
        })
    }

    // Used by gradle-semantic-release-plugin. GitHub Releases are the only publication destination.
    publish {
        dependsOn("generatePatchesList")
    }
}
