group = "tw.maps"

patches {
    about {
        name = "Maps EV"
        description = "Google Maps 26.44.06.1006895251 (universal, Google-signed) for electric cars not connected to Maps: " +
            "battery on arrival, charging stops, preferred charging network, battery level typed by hand, Android Auto. " +
            "Requires MicroG-RE and a private \"token\" option. Built on shuili1013, DutchPharaoh, " +
            "Dutch App Patches (JohninNL), bearinmind and fangkampanat (GPL-3.0)."
        source = "https://github.com/BatteryPlug/maps-ev-patches"
        author = "BatteryPlug (Maps EV); upstream: shuili1013, DutchPharaoh, JohninNL"
        contact = "https://github.com/BatteryPlug/maps-ev-patches/issues"
        website = "https://github.com/BatteryPlug/maps-ev-patches"
        license = "GPL-3.0"
    }
}

tasks.withType<JavaCompile>().configureEach { options.release.set(11) }
