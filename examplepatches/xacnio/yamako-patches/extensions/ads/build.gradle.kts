extension {
    name = "extensions/ads.mpe"
}

android {
    namespace = "app.yamako.ads"
}

dependencies {
    compileOnly(project(":extensions:ads:stub"))
}
