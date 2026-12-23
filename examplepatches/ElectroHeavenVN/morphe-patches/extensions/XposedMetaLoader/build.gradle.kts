extension {
    name = "extensions/xposedMetaLoader.mpe"
}

android {
    namespace = "ehvn.ext"

    defaultConfig {
        minSdk = 28
    }
}

dependencies {
    compileOnly(libs.stub)
    implementation(libs.hiddenapibypass)
}

configurations.configureEach {
    if (name == "implementation" || name.endsWith("CompileClasspath") || name.endsWith("RuntimeClasspath")) {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    }
}