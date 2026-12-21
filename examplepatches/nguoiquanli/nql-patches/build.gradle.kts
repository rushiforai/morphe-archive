// The Morphe plugin otherwise falls back to a local private key.
check(!file("morphe-signing.key").exists()) { "Remove the legacy signing file before building." }
subprojects {
    tasks.matching { it.name == "generateSigningKey" }.configureEach {
        enabled = false
    }
}
