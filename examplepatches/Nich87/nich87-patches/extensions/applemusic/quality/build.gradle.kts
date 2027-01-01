extension {
    name = "extensions/applemusic/quality.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.quality"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
