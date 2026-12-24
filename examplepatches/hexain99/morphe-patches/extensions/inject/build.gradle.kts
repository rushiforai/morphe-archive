import org.gradle.kotlin.dsl.support.serviceOf
import org.gradle.process.ExecOperations

plugins {
    // Lists the libraries this extension packs, for the about plugin, and offers the patches file
    // its native libraries (palace-gradle-plugin).
    id("app.crack.palace-plugins")
}

extension {
    name = "extensions/inject.mpe"
}

// The Nitro Modules that Crack ships, whose sources libpalace.so is built against, and Nitrogen,
// which writes src/main/nitrogen from nitro/src (npm run generate). nitro/package.json pins both.
val nitro = layout.projectDirectory.dir("nitro")
val nitroModules = nitro.dir("node_modules/react-native-nitro-modules")

val installNitroModules by tasks.registering(Exec::class) {
    description = "Installs the Nitro Modules sources that libpalace.so is built against."
    workingDir(nitro)
    inputs.files(nitro.file("package.json"), nitro.file("package-lock.json"), nitro.file(".npmrc"))
    outputs.file(nitro.file("node_modules/.package-lock.json"))
    commandLine("npm", "ci", "--no-audit", "--no-fund")
}

tasks.matching { it.name.startsWith("configureCMake") }.configureEach { dependsOn(installNitroModules) }

android {
    namespace = "app.crack.extension"
    // The NDK React Native's own libraries are built with, whose libc++_shared.so the app carries.
    ndkVersion = "27.1.12297006"

    buildFeatures {
        prefab = true
    }

    defaultConfig {
        // React Native's libraries are built for Android 7 and later, as is Crack.
        minSdk = 24
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
        externalNativeBuild {
            cmake {
                // JSI has no stable ABI, so libpalace.so refuses to install in another React Native minor.
                // It checks the Nitro Modules version against the one its headers name.
                val reactNative = palaceLibs.versions.react.native.get().split('.').take(2).joinToString(".")
                arguments(
                    "-DANDROID_STL=c++_shared",
                    "-DPALACE_REACT_NATIVE_VERSION=$reactNative",
                    "-DNITRO_MODULES_DIR=${nitroModules.asFile.absolutePath}",
                )
            }
        }
    }

    // Android's classes, such as Log, do nothing in unit tests instead of throwing.
    testOptions.unitTests.isReturnDefaultValues = true

    packaging {
        // The app has these already. libpalace.so only links against them.
        jniLibs.excludes += listOf("**/libNitroModules.so", "**/libjsi.so", "**/libreactnative.so", "**/libfbjni.so", "**/libhermestooling.so", "**/libc++_shared.so")
        // Crack ships native libraries for ARM only, and abiFilters leaves those of dependencies such as Bundled SQLite.
        jniLibs.excludes += listOf("lib/x86/**", "lib/x86_64/**")
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
}

// libpalace_embed.so, the text encoders of EmbedMethods.kt: a Rust library (src/main/rust/embed)
// that cargo builds with the NDK's linker. It is built for arm64 only, the one ABI Crack ships, and
// only the patches that need it add it to the app.
val rustCrate = layout.projectDirectory.dir("src/main/rust/embed")
val rustAbis = mapOf("arm64-v8a" to "aarch64-linux-android")
val rustLibraries = layout.buildDirectory.dir("rust/jniLibs")

val patchRustCrates = tasks.register<Exec>("patchRustCrates") {
    description = "Downloads and patches the Tract crates that libpalace_embed.so builds against. Needs curl and patch on PATH."
    workingDir(rustCrate)
    inputs.file(rustCrate.file("patch-tract"))
    inputs.dir(rustCrate.dir("patches"))
    outputs.dir(rustCrate.dir("patched"))
    commandLine("./patch-tract")
}

palacePlugins {
    cargo(rustCrate, rustAbis.values, patchRustCrates)
}

val buildRustLibraries = tasks.register("buildRustLibraries") {
    description = "Builds libpalace_embed.so with cargo. Needs cargo and the Rust targets for Android on PATH."
    // CARGO_TARGET_DIR in the environment keeps cargo's outputs outside build/, so CI can reuse them.
    val target = providers.environmentVariable("CARGO_TARGET_DIR")
        .map { layout.projectDirectory.dir(it) }
        .orElse(layout.buildDirectory.dir("rust/target"))
    val ndk = androidComponents.sdkComponents.ndkDirectory
    val minSdk = android.defaultConfig.minSdk
    val execOperations = project.serviceOf<ExecOperations>()
    inputs.files(rustCrate.file("Cargo.toml"), rustCrate.file("Cargo.lock"), patchRustCrates)
    inputs.dir(rustCrate.dir("src"))
    outputs.dir(rustLibraries)
    doLast {
        val toolchain = ndk.get().asFile.resolve("toolchains/llvm/prebuilt/linux-x86_64/bin")
        rustAbis.forEach { (abi, triple) ->
            val variable = triple.replace('-', '_')
            val clang = toolchain.resolve("$triple$minSdk-clang").path
            execOperations.exec {
                workingDir(rustCrate)
                environment("CARGO_TARGET_DIR", target.get().asFile.path)
                environment("CARGO_TARGET_${variable.uppercase()}_LINKER", clang)
                environment("CC_$variable", clang)
                environment("AR_$variable", toolchain.resolve("llvm-ar").path)
                // Android 15 devices with 16 KB pages load only libraries aligned for them. Packed
                // relocations and folding identical functions keep the library smaller.
                environment(
                    "CARGO_TARGET_${variable.uppercase()}_RUSTFLAGS",
                    "-C link-arg=-Wl,-z,max-page-size=16384 -C link-arg=-Wl,--pack-dyn-relocs=android -C link-arg=-Wl,--icf=all",
                )
                commandLine("cargo", "build", "--release", "--locked", "--lib", "--target", triple)
            }
            val library = target.get().file("$triple/release/libpalace_embed.so").asFile
            library.copyTo(rustLibraries.get().dir(abi).file(library.name).asFile, overwrite = true)
        }
    }
}

android.sourceSets["main"].jniLibs.srcDir(rustLibraries.get().asFile)
tasks.matching { it.name == "mergeReleaseJniLibFolders" }.configureEach {
    dependsOn(buildRustLibraries)
}

dependencies {
    // React Native's classes and, as Prefab modules, its native libraries and headers. The app
    // provides them all, so the extension packs none.
    compileOnly(palaceLibs.react.android)
    compileOnly(palaceLibs.fbjni)
    // The plugins' databases (DatabaseMethods.kt). R8 keeps its classes in the extension's dex;
    // its native library goes into the APK from the patches file, through palace-gradle-plugin.
    implementation(palaceLibs.androidx.sqlite.bundled)
    // scrypt and ChaCha20-Poly1305 (BinaryMethods.kt). R8 keeps only the classes those two use.
    implementation(palaceLibs.bouncycastle.provider)

    testImplementation(palaceLibs.junit)
    testImplementation(palaceLibs.mockito.core)
    testImplementation(palaceLibs.android.json)
    testImplementation(palaceLibs.react.android)
}
