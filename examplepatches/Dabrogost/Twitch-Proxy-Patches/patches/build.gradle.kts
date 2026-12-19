patches {
    about {
        name = "Twitch Patches"
        description = "TTV LOL-style Twitch routing through a user-provided HTTPS proxy, with video CDN segments kept direct."
        source = "https://github.com/Dabrogost/Twitch-Proxy-Patches"
        author = "Dabrogost"
        contact = "https://github.com/Dabrogost/Twitch-Proxy-Patches/issues"
        website = "https://github.com/Dabrogost/Twitch-Proxy-Patches"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}
