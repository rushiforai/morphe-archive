extension {
    name = "extensions/applemusic/library-tools.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.librarytools"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
