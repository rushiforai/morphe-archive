extension {
    name = "extensions/startio.mpe"
}

android {
    namespace = "com.anime.witcher.startio"
}

dependencies {
    // Start.io SDK 4.11.0 pulls transitive deps (OkHttp, Gson, etc.) needed at runtime.
    implementation("com.startapp:inapp-sdk:4.11.0")
}
