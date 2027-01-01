extension {
    name = "extensions/applemusic/kuromoji.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.kuromoji"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    implementation(libs.kuromoji.ipadic)
}
