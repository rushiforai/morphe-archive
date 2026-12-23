android {
    namespace = "org.local.x2.catalogues"
    compileSdk = 37
    defaultConfig { minSdk = 26 }
    lint { checkOnly += "NewApi" }
}

dependencies {
    compileOnly(project(":extensions:sofabaton:library"))
}
