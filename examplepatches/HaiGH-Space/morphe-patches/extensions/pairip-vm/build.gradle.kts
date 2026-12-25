/*
 * Copyright (C) 2026 HaiGH-Space
 */
extension {
    name = "extensions/pairip-vm.mpe"
}

android {
    namespace = "com.nth.patches.extension.pairipvm"

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:6.1")
}
