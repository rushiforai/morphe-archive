extension {
    name = "extensions/applemusic/discord.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.discord"
    buildFeatures { aidl = true }
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
