// Only Transit and combined builds register this task. Never reuse stale credentials.
tasks.register("generateTransitConfig") {
    val output = layout.buildDirectory.dir("generated/transitConfig")
    val mapsKey = providers.environmentVariable("SHARED_MAPS_API_KEY")
    outputs.dir(output)
    doNotTrackState("Read the current Maps key at execution time without recording it as a task input")
    doLast {
        val file = output.get().file("TransitConfig.kt").asFile
        file.delete()
        val key = mapsKey.orNull.orEmpty().trim()
        check(key.matches(Regex("AIza[A-Za-z0-9_-]{35}"))) {
            "Set SHARED_MAPS_API_KEY to a valid Android Maps key before building Transit."
        }
        file.writeText(
            "package app.template.patches.thetransit\n\ninternal const val bundledTransitMapsKey = \"$key\"\n"
        )
    }
}
