group = "org.ungoogled"

patches {
    about {
        name = "Rocket Patches"
        description = "Samsung Keyboard on Honor (MagicOS) and other non-One UI ROMs: One UI framework stand-ins, system-access shims, language pack downloads and voice input support."
        source = "https://github.com/Rocket-Space/rocket-morphe-patches"
        author = "Rocket-Space"
        contact = "https://github.com/Rocket-Space"
        website = "https://github.com/Rocket-Space/rocket-morphe-patches"
        license = "GPLv3"
    }
}

dependencies {
    compileOnly(libs.gson)
}
