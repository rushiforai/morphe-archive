extension {
    name = "extensions/applemusic/shared.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.shared.app"
}

dependencies {
    implementation(project(":extensions:applemusic:shared:library"))
}
