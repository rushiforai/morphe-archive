extension {
    name = "extensions/firefoxdials.mpe"
}

android {
    namespace = "app.template.extension.firefoxdials"
}

configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}

