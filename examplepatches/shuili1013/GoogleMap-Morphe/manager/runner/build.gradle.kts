import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins { alias(libs.plugins.android.library) }

android {
    namespace = "tw.pamogug.runner"
    compileSdk = 37
    defaultConfig {
        minSdk = 32
        consumerProguardFiles("consumer-rules.pro")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // Where to find patches.mpp for the device tests: -PtestAssets=<directory>
    providers.gradleProperty("testAssets").orNull?.let { sourceSets["androidTest"].assets.directories.add(it) }
    // For the test APK. An app that uses this library needs the same excludes, see :app.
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
}
kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies {
    api(project(":core"))
    api(project(":engine"))
    implementation(libs.morphe.patcher)
    implementation(libs.core.ktx)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.bouncycastle)
    androidTestImplementation(libs.kotlin.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
