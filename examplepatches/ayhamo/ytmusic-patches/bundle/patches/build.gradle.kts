group = "app.ayham"

patches {
    about {
        name = "Ayham Patches"
        description = "Personal YouTube Music patches, used next to the Morphe bundle"
        source = "https://github.com/ayhamo/ytmusic-patches"
        author = "ayhamo"
        contact = "https://github.com/ayhamo/ytmusic-patches/issues"
        website = "https://github.com/ayhamo/ytmusic-patches"
        license = "GPLv3"
    }
}

tasks {
    // the licence texts and credits travel inside the .mpp
    processResources {
        from(rootDir.parentFile) {
            include("LICENSE", "LICENSES/**", "NOTICE", "THIRD_PARTY_NOTICES.md")
            into("licenses")
        }
    }
}
