import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin)
}

group = "io.github.wunderwungiel.patches"

repositories {
    mavenCentral()
    google()
}

// The official Desktop release supplies the patcher API and its dependencies.
// compileOnly keeps these out of the bundle and avoids GitHub Packages credentials.
val desktopJar = rootProject.layout.projectDirectory.file(".cache/morphe/morphe-desktop.jar")
val d8 = configurations.create("d8")
val androidApi = configurations.create("androidApi")
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")
val stepsAppCloudy = configurations.create("stepsAppCloudy")
val eduVulcanRuntimeLibraries = configurations.create("eduVulcanRuntimeLibraries")
val niagaraRuntimeLibraries = configurations.create("niagaraRuntimeLibraries")
val niagaraRuntimeJars = files(provider {
    niagaraRuntimeLibraries.map { aar -> zipTree(aar).matching { include("classes.jar") }.singleFile }
})
val androidJson = configurations.create("androidJson")
val cronetApi = configurations.create("cronetApi")
// Compile-only: the app ships these classes itself.
val cronetApiJar = files(provider { zipTree(cronetApi.singleFile).matching { include("classes.jar") }.singleFile })

dependencies {
    compileOnly(files(desktopJar))
    testImplementation(files(desktopJar))
    testImplementation(kotlin("test-junit5"))
    testImplementation(files(eduVulcanRuntimeLibraries))
    eduVulcanRuntimeLibraries("org.jsoup:jsoup:1.17.2") { isTransitive = false }
    eduVulcanRuntimeLibraries(libs.gson) { isTransitive = false }
    cronetApi("org.chromium.net:cronet-api:141.7340.3@aar") { isTransitive = false }
    testImplementation(cronetApiJar)
    for (module in listOf("api", "provider", "aidl", "shared")) {
        niagaraRuntimeLibraries("dev.rikka.shizuku:$module:13.1.5@aar") { isTransitive = false }
    }
    // Android ships org.json itself; this old release has the same methods.
    androidJson("org.json:json:20080701")
    testImplementation("org.json:json:20240303")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.1")
    d8(libs.r8)
    androidApi("com.google.android:android:4.1.1.4") { isTransitive = false }
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    stepsAppCloudy("com.github.skydoves:cloudy-native:0.7.1@aar") { isTransitive = false }
}

kotlin.compilerOptions.jvmTarget.set(JvmTarget.JVM_11)
kotlin.compilerOptions.freeCompilerArgs.addAll("-Xlambdas=class", "-Xstring-concat=inline")
java.targetCompatibility = JavaVersion.VERSION_11

tasks.compileKotlin {
    dependsOn(":setupTools")
    doFirst {
        check(desktopJar.asFile.isFile) { "Run scripts/setup-tools.sh before building." }
    }
}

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
    val niagaraFixture = providers.environmentVariable("NIAGARA_TEST_ARCHIVE")
    if (niagaraFixture.isPresent) {
        systemProperty("niagara.test.archive", niagaraFixture.get())
        inputs.file(niagaraFixture).withPropertyName("authorizedNiagaraArchive")
    }
    val mobiOfficeFixture = providers.environmentVariable("MOBIOFFICE_TEST_ARCHIVE")
    if (mobiOfficeFixture.isPresent) {
        systemProperty("mobioffice.test.archive", mobiOfficeFixture.get())
        inputs.file(mobiOfficeFixture).withPropertyName("authorizedMobiOfficeArchive")
    }
    testLogging { events("passed", "skipped", "failed") }
}

// App-side Java is compiled separately from the JVM/Manager patch implementation.
fun registerRuntimePipeline(
    name: String,
    minApi: Int,
    compileClasspath: FileCollection,
): Provider<Directory> {
    val slug = name.lowercase()
    val taskPrefix = name.replaceFirstChar { it.lowercase() }
    val compile = tasks.register<JavaCompile>("compile${name}Runtime") {
        source(fileTree("src/${slug}Runtime/java") { include("**/*.java") })
        classpath = compileClasspath
        destinationDirectory.set(layout.buildDirectory.dir("${slug}-runtime/classes"))
        options.release.set(8)
        options.encoding = "UTF-8"
    }
    val runtimeJar = tasks.register<Jar>("${taskPrefix}RuntimeJar") {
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

val stepsAppRuntimeDex = registerRuntimePipeline("StepsApp", 32, files())
val niagaraRuntimeDex = registerRuntimePipeline("Niagara", 26, androidApi + androidJson + niagaraRuntimeJars)
tasks.named<Jar>("niagaraRuntimeJar") {
    // Filtering here rather than in from() lets Gradle notice when the filter changes.
    from(provider { niagaraRuntimeJars.map { jar -> zipTree(jar).matching { include("rikka/**", "moe/shizuku/**") } } })
}
val eduVulcanRuntimeDex = registerRuntimePipeline("EduVulcan", 29, androidApi + eduVulcanRuntimeLibraries + cronetApiJar)
tasks.named<Jar>("eduVulcanRuntimeJar") {
    from(provider { eduVulcanRuntimeLibraries.map { zipTree(it) } }) {
        include("org/jsoup/**", "com/google/gson/**")
    }
}
sourceSets["test"].java.apply {
    srcDir("src/eduvulcanRuntime/java")
    srcDir("src/niagaraRuntime/java")
    // These need a newer Android API than the test classpath offers.
    exclude("**/WebMessages.java", "**/AppAccounts.java", "**/AppDatabase.java", "**/AppMessages.java", "**/CredentialStore.java", "**/LoginDialog.java", "**/WidgetLifetime.java",
        "**/ClosingAnimation.java", "**/TouchOverlay.java", "**/TouchReleaseActivity.java", "**/OpenMeteo.java", "**/WeatherApp.java",
        "**/CloseToIcon.java", "**/IconFinder.java", "**/ShellService.java",
        "**/ShizukuAccess.java", "**/TouchSetup.java")
}
tasks.compileTestJava { options.release.set(11) }

tasks.processResources {
    dependsOn("dexStepsAppRuntime")
    from(stepsAppRuntimeDex) {
        include("classes.dex")
        into("extensions/stepsapp")
        rename("classes.dex", "runtime.rve")
    }
    dependsOn("dexNiagaraRuntime")
    from(niagaraRuntimeDex) {
        include("classes.dex")
        into("extensions/niagara")
        rename("classes.dex", "runtime.rve")
    }
    dependsOn("dexEduVulcanRuntime")
    from(eduVulcanRuntimeDex) {
        include("classes.dex")
        into("extensions/eduvulcan")
        rename("classes.dex", "runtime.rve")
    }
    from(provider { zipTree(stepsAppCloudy.singleFile) }) {
        include("jni/arm64-v8a/librenderscript-toolkit.so", "jni/armeabi-v7a/librenderscript-toolkit.so")
        eachFile { path = path.replaceFirst("jni/", "stepsapp/") }
        includeEmptyDirs = false
    }
}

tasks.jar {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    manifest.attributes(
        "Name" to "Wunder's patches",
        "Description" to "Personal-use Morphe patches",
        "Version" to project.version,
        "Patcher-Version" to "2.0.1",
        "Source" to providers.environmentVariable("GITHUB_REPOSITORY")
            .map { "https://github.com/$it" }.getOrElse("local"),
        "Author" to "Wunder Wungiel",
        "License" to "GPL-3.0; see LICENSE",
    )
}

val dexPatches = tasks.register<JavaExec>("dexPatches") {
    dependsOn(tasks.jar)
    classpath = d8
    mainClass.set("com.android.tools.r8.D8")
    val dexDirectory = layout.buildDirectory.dir("dex")
    inputs.file(tasks.jar.flatMap { it.archiveFile })
    outputs.dir(dexDirectory)
    doFirst {
        dexDirectory.get().asFile.mkdirs()
        args = listOf(
            "--release", "--min-api", "26",
            "--lib", androidApi.singleFile.absolutePath,
            "--classpath", desktopJar.asFile.absolutePath,
            "--output", dexDirectory.get().asFile.absolutePath,
            tasks.jar.get().archiveFile.get().asFile.absolutePath,
        )
    }
}

// JVM classes for Desktop and classes.dex for Android Manager, as in the official plugin.
val buildAndroid = tasks.register<Zip>("buildAndroid") {
    group = "build"
    description = "Build a Morphe bundle for Desktop and Android Manager."
    dependsOn(dexPatches)
    from(tasks.jar.map { zipTree(it.archiveFile) })
    from(layout.buildDirectory.dir("dex")) { include("classes*.dex") }
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
    archiveFileName.set("morphe-patches-${project.version}.mpp")
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

tasks.build { dependsOn(buildAndroid) }

tasks.register<JavaExec>("generatePatchesList") {
    group = "build"
    description = "Generate Morphe's patches-list.json from the actual built bundle."
    dependsOn(tasks.build)
    classpath = sourceSets["main"].runtimeClasspath + files(desktopJar) + patchListGeneratorClasspath
    mainClass.set("io.github.wunderwungiel.patches.util.PatchListGeneratorKt")
    inputs.file(buildAndroid.flatMap { it.archiveFile })
    outputs.file(rootProject.file("patches-list.json"))
    doFirst {
        args = listOf(buildAndroid.get().archiveFile.get().asFile.absolutePath,
            rootProject.file("patches-list.json").absolutePath)
    }
}

// The template's Gradle release plugin requires this task. GitHub Releases are the only
// publication destination: no Maven packages, original APKs or patched APKs are uploaded.
tasks.register("publish") {
    group = "publishing"
    description = "Prepare the release bundle and patch catalog for GitHub Releases."
    dependsOn("generatePatchesList")
}
