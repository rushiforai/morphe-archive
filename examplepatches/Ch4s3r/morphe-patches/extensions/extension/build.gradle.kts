plugins {
    alias(libs.plugins.protobuf)
}

extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.ch4s3r.extension"
}

protobuf {
    protoc {
        artifact = libs.protobuf.protoc.get().toString()
    }
    generateProtoTasks {
        all().configureEach {
            builtins {
                create("java") {
                    option("lite")
                }
            }
        }
    }
}

dependencies {
    implementation(libs.protobuf.javalite)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250517")
}
