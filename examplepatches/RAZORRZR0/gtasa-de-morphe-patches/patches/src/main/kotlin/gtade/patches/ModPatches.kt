package gtade.patches

import app.morphe.patcher.patch.rawResourcePatch

// Names say what a patch does and descriptions are third person, present tense, ending with a period (Morphe patcher
// docs, "Structure and conventions"); the mod each one installs is named in its description.

@Suppress("unused")
val modMenuPatch = rawResourcePatch(
    name = "ModMenu",
    description = "In-game menu that changes the other mods' settings while playing.",
    default = true,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch)
    execute { addMod("libmodmenu.so", "modmenu.ini") }
}

@Suppress("unused")
val propFixPatch = rawResourcePatch(
    name = "GTA Prop Fix",
    description = "Original game physics for knocked-over props: lamp posts, traffic lights, signs, bins and hydrants fall and roll with collision, and broken pieces stop falling through the map.",
    default = true,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch)
    execute { addMod("libpropfix.so", "GTA_Prop_Fix.ini") }
}

@Suppress("unused")
val skyGfxPatch = rawResourcePatch(
    name = "SkyGFX",
    description = "PS2 colours and timecyc, radiosity, distant lamp coronas and post effects, the hidden PC graphics settings (draw distance, shadows, anti-aliasing), 60 FPS or unlimited frame rate and AMD FSR 1.",
    default = true,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch)
    execute { addMod("libskygfx.so", "SkyGfx.ini", "SALodLights.dat", "timecyc_ps2.dat") }
}

@Suppress("unused")
val projectPropsPatch = rawResourcePatch(
    name = "Project Props",
    description = "About 16,000 map props from Project Props 4 by user-grinch, downloaded from GitHub while patching (needs internet).",
    default = true,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch)
    execute {
        addMod("libprojectpropsde.so", "ProjectPropsDE.ini")
        val dat = ProjectPropsData.build(String(bundled("ProjectPropsDE.stock"), Charsets.UTF_8))
        get("assets/gtade/configs/ProjectPropsDE.dat", false).writeText(dat)
    }
}

@Suppress("unused")
val cleoPatch = rawResourcePatch(
    name = "CLEO",
    description = "CLEO Android 2.0.1 with the swipe-down script menu. Installs 14 SA scripts in Android/data/com.rockstargames.gtasa.de/cleo/; the .csa ones (invincibility, regeneration and more) always run, so delete those you don't want.",
    default = false,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch)
    execute {
        addMod("libcleo.so")
        for (name in String(bundled("cleo.list"), Charsets.UTF_8).lines().filter { it.isNotBlank() })
            get("assets/gtade/cleo/$name", false).apply { parentFile.mkdirs() }.writeBytes(bundled("cleo/$name"))
    }
}

@Suppress("unused")
val pakLoaderPatch = rawResourcePatch(
    name = "Pak Loader",
    description = "Loads Unreal .pak mods from Android/data/com.rockstargames.gtasa.de/paks/ above the game's own, so PC Definitive Edition pak mods work as-is.",
    default = true,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch)
    execute { addMod("libpakloader.so") }
}

@Suppress("unused")
val loadingMusicPatch = rawResourcePatch(
    name = "SALoadingMusic",
    description = "Plays one of the game's eight loading-screen themes while a save loads, as the PC mod does.",
    default = true,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch)
    execute { addMod("libloadingmusic.so", "LoadingMusic.ini") }
}

@Suppress("unused")
val qolPatch = rawResourcePatch(
    name = "QoL",
    description = "Save anywhere, teleport to waypoint, keep weapons after death or arrest, auto-reload, HUD toggle, ped and traffic density, skip startup logos. Settings on the pause menu's mods page.",
    default = true,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch)
    execute { addMod("libqol.so", "QoL.ini") }
}

@Suppress("unused")
val rubbishPatch = rawResourcePatch(
    name = "Rubbish-DE",
    description = "Litter by H4V3NART that blows around when vehicles pass. Builds its pak from the game's own files at the first start.",
    default = true,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch, pakLoaderPatch)
    execute {
        addMod("librubbish.so", "Rubbish-DE.ini")
        // Boot builds paks/904-Rubbish-DE_P.pak from these slots (gtade.boot.RubbishPak).
        get("assets/gtade/rubbish/slots.json", false).apply { parentFile.mkdirs() }.writeBytes(bundled("rubbish/slots.json"))
    }
}

@Suppress("unused")
val coopPatch = rawResourcePatch(
    name = "SA:COOP DE",
    description = "Two to four players play the story together online. A phone joins a PC or phone host, or hosts phones; open it with the SA:COOP button at the top of the screen.",
    default = true,
) {
    compatibleWith(GTASA_DE)
    dependsOn(modLoaderPatch)
    execute {
        addMod("libcoop.so")
        // Boot copies these to Android/data/<game>/coop/packs/ (the Anims window's packs); a player's own coop/anims stay.
        for (name in String(bundled("coop.list"), Charsets.UTF_8).lines().filter { it.isNotBlank() })
            get("assets/gtade/coop/packs/$name", false).apply { parentFile.mkdirs() }.writeBytes(bundled("coop/$name"))
    }
}
