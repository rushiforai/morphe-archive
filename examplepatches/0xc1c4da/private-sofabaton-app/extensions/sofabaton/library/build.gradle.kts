plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "org.local.x2.runtime"
    compileSdk = 37
    defaultConfig { minSdk = 26 }
    sourceSets["main"].java.srcDir("../src/main/java")
    lint { checkOnly += "NewApi" }
}
