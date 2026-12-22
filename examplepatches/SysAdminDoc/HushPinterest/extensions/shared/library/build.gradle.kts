import app.hushpinterest.tables.GenerateL10nTables
import com.android.build.api.variant.LibraryAndroidComponentsExtension

plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "app.hushpinterest.extension"
    compileSdk = 35

    defaultConfig {
        // This library only ever runs inside Pinterest. 14.47.0 declares minSdk 29, so the floor matches
        // the host's and the SDK_INT guards stay live.
        minSdk = 29
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // The payload is injected into Pinterest, at or above this floor. javac compiles against a
    // modern JDK and Robolectric runs on one, so a library call or a type above that floor is
    // green all the way to a phone, where D8 has left it as a stub that throws. NewApi is the
    // only check here that reads the SDK_INT guards instead of flagging every guarded call.
    lint {
        checkOnly += "NewApi"
        error += "NewApi"
        // NewApi catches a call above the floor. ObsoleteSdkInt catches an SDK_INT guard at or
        // below it, which is dead code today and a wrong floor the next time minSdk moves.
        checkOnly += "ObsoleteSdkInt"
        error += "ObsoleteSdkInt"
        abortOnError = true
    }
}

// The translations are tab tables in src/main/l10n. The class that carries them is written here on
// every build, so a table can't be edited and forgotten.
val generateL10nTables = tasks.register<GenerateL10nTables>("generateL10nTables") {
    tables.set(layout.projectDirectory.dir("src/main/l10n"))
    outputDir.set(layout.buildDirectory.dir("generated/source/l10n"))
}

extensions.getByType<LibraryAndroidComponentsExtension>().onVariants { variant ->
    variant.sources.java?.addGeneratedSourceDirectory(generateL10nTables) { it.outputDir }
}

dependencies {
    compileOnly(libs.annotation)
}
