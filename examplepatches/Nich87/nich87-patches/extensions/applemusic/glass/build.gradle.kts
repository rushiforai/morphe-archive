extension {
    name = "extensions/applemusic/glass.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.glass"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
}
