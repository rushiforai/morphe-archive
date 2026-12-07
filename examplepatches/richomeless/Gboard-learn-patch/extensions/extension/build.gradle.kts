extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.template.extension"
}

dependencies {
    // Shizuku API + the ContentProvider Shizuku uses to hand its binder to the app (see the
    // "Auto unblock microphone" patch). Both are bundled into the extension.
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
