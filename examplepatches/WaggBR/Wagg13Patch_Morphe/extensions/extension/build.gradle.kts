extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.morphe.extension.common"
}

dependencies {
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:6.1")
    compileOnly(libs.morphe.patches.library)
}
