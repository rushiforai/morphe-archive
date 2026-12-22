extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "com.blackdex.crunchyroll.extension"

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    compileOnly(files("libs/compile_only_stubs.jar"))
}
