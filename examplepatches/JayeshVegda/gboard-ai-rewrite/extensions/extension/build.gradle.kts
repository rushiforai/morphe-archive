extension {
    name = "extensions/gboard-ai-rewrite.rve"
}

android {
    namespace = "dev.arch.gboardairewrite"

    defaultConfig {
        minSdk = 26
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        checkOnly += "NewApi"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

tasks.register("resolveTestDeps") {
    doLast {
        val deps = configurations.getByName("testImplementation").allDependencies.toTypedArray()
        configurations.detachedConfiguration(*deps).resolve()
    }
}
