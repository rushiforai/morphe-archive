dependencies {
    implementation(project(":extensions:shared-reddit:library"))

    compileOnly(libs.morphe.extensions.library)
    compileOnly(project(":extensions:shared:library"))
    compileOnly(libs.annotation)
    compileOnly(syncForRedditLibs.okhttp)
    compileOnly(syncForRedditLibs.volley)
    compileOnly(syncForRedditLibs.jsoup)
    compileOnly(syncForRedditLibs.exoplayer.core)
}
