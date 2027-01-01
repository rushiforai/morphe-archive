extension {
    name = "extensions/applemusic/lyrics.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.lyrics"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
