group = "dev.salivo.mojepmdppatches"
version = "1.0.0"

patches {
    about {
        name = "Moje PMDP Native Location"
        description = "Replaces the vendored RxLocation library's Google Play Services " +
            "Fused Location Provider with the system android.location.LocationManager " +
            "(GPS + network providers), so current-location search works without " +
            "Play Services installed."
        source = "https://github.com/salivo/moje-pmdp-patches"
        author = "salivo"
        contact = "na"
        website = "https://github.com/salivo/moje-pmdp-patches"
        license = "GPLv3"
    }
}

dependencies {
    compileOnly(libs.gson)
    compileOnly(libs.morphe.patcher)
    compileOnly(libs.smali.assembler)
    compileOnly(libs.smali.dexlib2)
    compileOnly(libs.antlr.runtime)

    testImplementation(kotlin("test"))
    testImplementation(libs.morphe.patcher)
    testImplementation(libs.smali.assembler)
    testImplementation(libs.smali.dexlib2)
    testImplementation(libs.antlr.runtime)
}

tasks.named("jar") {
    finalizedBy("buildAndroid")
}

tasks.named("assemble") {
    dependsOn("buildAndroid")
}
