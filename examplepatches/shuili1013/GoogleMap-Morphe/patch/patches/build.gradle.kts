group = "tw.maps"

patches {
    about {
        name = "Pamogug"
        description = "Google Maps 26.49.01.1032234246: native Android Auto navigation with two-wheeler routes. " +
            "Includes the required Dutch App Patches (JohninNL, GPLv3) Maps patches."
        source = "https://github.com/shuili1013/Pamogug"
        author = "shuili1013; includes Dutch App Patches by JohninNL"
        contact = "https://github.com/shuili1013/Pamogug/issues"
        website = "https://github.com/shuili1013/Pamogug"
        license = "GPL-3.0"
    }
}

tasks.withType<JavaCompile>().configureEach { options.release.set(11) }
