extension {
    name = "extensions/newx.mpe"
}

android {
    namespace = "app.hexain99.extension.newx"
}

dependencies {
    compileOnly(project(":extensions:newx:stub"))
}
