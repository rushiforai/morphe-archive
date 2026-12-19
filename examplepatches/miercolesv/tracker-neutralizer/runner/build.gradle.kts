// Patches an APK on a computer with the built patches file (what Morphe Manager does on the
// phone), verifies the patched DEX with the Android SDK's d8/dexdump, and signs it.
//   ./gradlew :runner:run --args="<patches.mpp> <app.apk> <out.apk> <key.p12> [alias] [password]"
plugins {
    kotlin("jvm")
    application
}

dependencies {
    implementation("app.morphe:morphe-patcher:${libs.versions.morphe.patcher.get()}")
    // Runtime-scoped in the patcher's POM; the runner calls them directly.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    implementation("com.github.MorpheApp.smali:smali:${libs.versions.smali.get()}")
}



application {
    mainClass.set("RunnerKt")
    applicationDefaultJvmArgs = listOf("-Xmx6g")
}
