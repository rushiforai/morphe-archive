extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.classicbudget.extension"
}

dependencies {
    compileOnly(project(":stubs"))
    // WebDAV/Koofr transport (bundled into the extension; needs minSdk 21 on the app).
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // Shizuku: one-tap appops grant for notifications Android hides (provider added by the Notification profiles patch).
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
