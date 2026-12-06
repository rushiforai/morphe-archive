extension {
    name = "extensions/startio.mpe"
}

android {
    namespace = "com.anime.witcher.startio"
}

dependencies {
    // This SDK version needs no additional runtime libraries or compiled resource IDs.
    implementation("com.startapp:inapp-sdk:4.11.0") {
        isTransitive = false
    }
}
