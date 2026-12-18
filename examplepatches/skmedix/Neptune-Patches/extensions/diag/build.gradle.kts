plugins {
    id("neptune.extension")
}

kotlin {
    compilerOptions {
        // diag carries the kotlin/jvm/internal calls every extension makes, which Discord's R8 renamed away.
        freeCompilerArgs.add("-Xallow-kotlin-package")
    }
}
