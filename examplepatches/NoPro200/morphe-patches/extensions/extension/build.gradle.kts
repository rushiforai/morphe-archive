import com.android.build.api.dsl.ApplicationExtension

plugins {
    alias(libs.plugins.protobuf)
}

extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.nopro200.extension"

    defaultConfig {
        minSdk = 26
    }

    // Stubs for classes of the app that the extension only references at compile time.
    sourceSets["main"].java.srcDir("src/stub/java")
}

dependencies {
    // Shared extension helpers (Logger, Utils, StringRef, settings base classes) plus the
    // settings UI framework that the settings patch injects into the app.
    implementation(libs.morphe.extensions.library)
    implementation(libs.gson)
    implementation(libs.hiddenapi)
    implementation(libs.protobuf.javalite)
    implementation(libs.quackjs.java)
    compileOnly(libs.annotation)
    compileOnly(libs.androidx.javascriptengine)
}

protobuf {
    protoc {
        artifact = libs.protobuf.protoc.get().toString()
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("java") {
                    option("lite")
                }
            }
        }
    }
}
