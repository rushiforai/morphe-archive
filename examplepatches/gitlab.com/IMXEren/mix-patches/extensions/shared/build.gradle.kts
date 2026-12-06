dependencies {
    implementation(project(":extensions:shared:library"))
    compileOnly(syncForRedditLibs.okhttp)
}
