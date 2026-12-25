// Root build configuration for morphe-patches-template

// Same security overrides as settings.gradle.kts, for the module configurations (Morphe Patcher,
// Android lint and ktlint). jose4j and JDOM are only on the plugin classpath, and Logback only in
// ktlint. Build-time only: the bundle ships none of these.
allprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.bouncycastle" && requested.name.endsWith("-jdk18on")) {
                useVersion("1.85")
            }
            if (requested.group == "com.google.guava" && requested.name == "guava") {
                useVersion("33.7.2-jre")
            }
            if (requested.group == "ch.qos.logback") {
                useVersion("1.5.34")
            }
            if (requested.group == "org.apache.commons" && requested.name == "commons-lang3") {
                useVersion("3.18.0")
            }
            if (requested.group == "org.apache.httpcomponents" && requested.name == "httpclient") {
                useVersion("4.5.13")
            }
        }
    }
}
