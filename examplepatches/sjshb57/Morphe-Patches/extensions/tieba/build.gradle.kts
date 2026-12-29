extension {
    name = "extensions/tieba.mpe"
}

android {
    namespace = "app.sjshb57.extension.tieba"
}

configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}
