extension {
    name = "extensions/applemusic/tablet.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.tablet"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    compileOnly(libs.androidx.recyclerview)
    compileOnly(libs.androidx.constraintlayout)
}
