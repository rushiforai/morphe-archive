extension {
    name = "extensions/wyn.mpe"
}

android {
    namespace = "org.ungoogled.wyn"
    defaultConfig {
        minSdk = 26
    }
    buildFeatures {
        aidl = true
    }
    sourceSets.getByName("main").aidl.directories.add(rootProject.file("extensions/traffic-data/aidl").absolutePath)
}

configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}

dependencies {
    implementation(libs.androidsvg)
}
