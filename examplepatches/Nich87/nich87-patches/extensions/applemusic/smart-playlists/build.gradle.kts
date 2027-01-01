extension {
    name = "extensions/applemusic/smart-playlists.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.smartplaylist"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
