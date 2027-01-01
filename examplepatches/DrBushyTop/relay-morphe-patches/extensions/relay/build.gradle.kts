extension {
    name = "extensions/drbushytop-relay.mpe"
}

android {
    namespace = "app.drbushytop.extension.relay"
}

dependencies {
    compileOnly(project(":stub"))
    testImplementation(project(":stub"))
    testImplementation("junit:junit:4.13.2")
}
