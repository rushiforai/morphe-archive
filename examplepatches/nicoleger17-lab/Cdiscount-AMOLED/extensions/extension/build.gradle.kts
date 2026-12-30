extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.template.extension"
}

dependencies {
    // The target APK already contains AndroidX core, annotations and concurrent-futures.
    implementation("androidx.webkit:webkit:1.9.0") {
        isTransitive = false
    }
    compileOnly("androidx.annotation:annotation:1.7.0")
    compileOnly("androidx.concurrent:concurrent-futures:1.1.0")
    compileOnly("com.google.guava:listenablefuture:1.0")
}
