extension {
    name = "extensions/applemusic/playback.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.playback"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
