// Direct build uses pinned Morphe Patcher, Kotlin compiler and Android D8 dependencies.
// The stock template's Android extension plugin does not compile this WebView runtime bundle.
val python = if (System.getProperty("os.name").startsWith("Windows", true)) "python" else "python3"
tasks.register<Exec>("buildAndroid") {
    group = "build"
    description = "Build candidate MPP and generate its Morphe patch catalog"
    commandLine(python, "scripts/build.py")
}
tasks.register<Exec>("generatePatchesList") {
    group = "build"
    description = "Regenerate catalog from the device-tested release bundle"
    commandLine(python, "scripts/build.py", "--catalog-only", "release/patches-${project.version}.mpp", "--catalog-out", "patches-list.json")
}
