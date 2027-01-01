extension {
    name = "extensions/applemusic/navigation.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.navigation"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    compileOnly(libs.androidx.recyclerview)
}
