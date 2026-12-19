dependencies {
    implementation(project(":extensions:shared:library"))
}

extension {
    name = "extensions/shared.mpe"
}

android {
    // Unique per extension to avoid install-time package collisions.
    namespace = "app.hushtelegram.extension.shared"

    defaultConfig {
        // The library it carries runs only inside Telegram, whose floor HushTelegram raises to API 28.
        minSdk = 28
    }
}
