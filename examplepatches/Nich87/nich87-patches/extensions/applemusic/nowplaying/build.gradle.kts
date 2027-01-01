extension {
    name = "extensions/applemusic/nowplaying.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.nowplaying"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
