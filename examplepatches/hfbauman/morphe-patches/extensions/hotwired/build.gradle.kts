extension {
    name = "extensions/hotwired.mpe"
}

android {
    namespace = "com.hfbauman.morphe.extension.hotwired"
}

dependencies {
    // Bundle androidx.car.app:app, excluding AndroidX artifacts already present in com.hotwired.mec base.apk
    // to prevent duplicate-class collisions when Morphe merges the extension DEX.
    implementation("androidx.car.app:app:1.2.0") {
        exclude(group = "androidx.core")
        exclude(group = "androidx.activity")
        exclude(group = "androidx.annotation")
        exclude(group = "androidx.lifecycle", module = "lifecycle-runtime")
        exclude(group = "androidx.lifecycle", module = "lifecycle-common")
        exclude(group = "androidx.lifecycle", module = "lifecycle-viewmodel")
        exclude(group = "androidx.lifecycle", module = "lifecycle-livedata")
        exclude(group = "androidx.lifecycle", module = "lifecycle-livedata-core")
    }

    // DefaultLifecycleObserver is in lifecycle-common-java8 (NOT present in base.apk), so bundle it.
    implementation("androidx.lifecycle:lifecycle-common-java8:2.1.0") {
        exclude(group = "androidx.lifecycle", module = "lifecycle-common")
        exclude(group = "androidx.annotation")
    }

    // Provide exact base.apk AndroidX versions as compileOnly so compilation checks against what exists at runtime.
    compileOnly("androidx.core:core:1.3.0")
    compileOnly("androidx.activity:activity:1.0.0")
    compileOnly("androidx.lifecycle:lifecycle-runtime:2.1.0")
    compileOnly("androidx.lifecycle:lifecycle-common:2.1.0")
    compileOnly("androidx.annotation:annotation:1.3.0")
}
