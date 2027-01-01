extension {
    name = "extensions/applemusic/font.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.font"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
