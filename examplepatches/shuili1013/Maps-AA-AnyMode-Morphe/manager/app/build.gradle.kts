import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "tw.pamogug.manager"
    compileSdk = 37
    defaultConfig {
        applicationId = "tw.pamogug.app"
        minSdk = 32
        targetSdk = 36
        versionCode = 20100
        versionName = "2.1.0"
        ndk { abiFilters += "arm64-v8a" }
        // Where server/ runs, from gradle.properties. Empty the app does not offer to report: -Preports=http://localhost:8787/ to try another.
        buildConfigField("String", "REPORTS", "\"${providers.gradleProperty("reports").getOrElse("")}\"")
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // To try the release build on an emulator. Never publish such a build: -PsignWithDebugKey
            if (providers.gradleProperty("signWithDebugKey").isPresent) signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // Smaller to download: the map library is 13 MB otherwise.
    packaging.jniLibs.useLegacyPackaging = true
    // The same as in :runner, whose libraries bring these.
    packaging.resources.excludes += listOf(
        "META-INF/versions/9/OSGI-INF/MANIFEST.MF",
        "META-INF/DEPENDENCIES",
        "META-INF/INDEX.LIST",
        "org/bouncycastle/pqc/**.properties",
        "org/bouncycastle/x509/**.properties",
        "org/antlr/codegen/**",
        "org/antlr/tool/**",
        "com/android/tools/smali/smali/*.tokens",
    )
    // The default texts are the zh-TW ones, see values-zh-rTW. StringsTest compares them with the English ones.
    lint.disable += "MissingTranslation"
    testOptions { unitTests.isIncludeAndroidResources = true }
}
kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

/** Packages the patches as assets/patches.mpp, where :runner looks for them, and the repository's LICENSE and NOTICE. */
abstract class BundlePatches : DefaultTask() {
    // InputFiles rather than InputFile, whose own message about a missing file helps nobody.
    @get:InputFiles abstract val bundle: RegularFileProperty
    @get:InputFiles abstract val texts: ConfigurableFileCollection
    @get:OutputDirectory abstract val assets: DirectoryProperty

    @TaskAction fun copy() {
        val from = bundle.get().asFile
        if (!from.isFile) throw GradleException(
            "The patches are missing: $from\nBuild them in ../patch with \"./gradlew :patches:buildAndroid\", or name a bundle with -PpatchBundle=<file.mpp>",
        )
        from.copyTo(assets.get().file("patches.mpp").asFile, overwrite = true)
        texts.forEach { it.copyTo(assets.get().file(it.name).asFile, overwrite = true) }
    }
}

val bundlePatches = tasks.register<BundlePatches>("bundlePatches") {
    val patch = rootDir.resolve("../patch")
    val named = providers.gradleProperty("patchBundle").map(::File)
    val built = providers.fileContents(layout.projectDirectory.file(patch.resolve("gradle.properties").path)).asText.map { text ->
        val version = Properties().apply { load(text.reader()) }.getProperty("version")
        patch.resolve("patches/build/libs/patches-$version.mpp")
    }
    bundle.fileProvider(named.orElse(built))
    // The enforcement points that come with the app, the same files as in the patches. Made by patch/tools/camera_points/phone.py.
    val points = listOf("official", "community").map { patch.resolve("patches/src/main/resources/tw_points/$it.points") }
    texts.from(rootDir.resolve("../LICENSE"), rootDir.resolve("../NOTICE"), points)
}
androidComponents.onVariants { it.sources.assets?.addGeneratedSourceDirectory(bundlePatches, BundlePatches::assets) }

dependencies {
    implementation(project(":core"))
    implementation(project(":runner"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.core.ktx)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.maplibre)
    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)
    testImplementation(libs.kotlin.test.junit)
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:${libs.versions.coroutines.get()}")
}
