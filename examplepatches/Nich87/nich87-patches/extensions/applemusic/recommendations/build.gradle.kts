extension {
    name = "extensions/applemusic/recommendations.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.recommendations"
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
