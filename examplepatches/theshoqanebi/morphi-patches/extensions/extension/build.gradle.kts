extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "com.theshoqanebi.morphi.extension"

    // The agent is injected into host apps and the OS only calls the newer framework
    // methods on the versions that have them, so NewApi (checked against this module's
    // minSdk) does not describe how the agent actually runs.
    lint {
        disable += "NewApi"
    }
}

// The agent is plain Java and uses only the Android framework, so nothing in it
// can clash with the libraries of the app it is added to.
configurations.configureEach {
    if (name.endsWith("RuntimeClasspath")) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains", module = "annotations")
    }
}
