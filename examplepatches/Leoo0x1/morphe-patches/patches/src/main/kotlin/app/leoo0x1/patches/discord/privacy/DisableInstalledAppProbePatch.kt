package app.leoo0x1.patches.discord.privacy

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.leoo0x1.patches.discord.shared.mutableMethod
import app.leoo0x1.patches.discord.shared.stubReturnValue
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Packages Discord probes for its "detectable games" and share shortcuts. They are
 * declared in `com.discord.intents.BuildConfig` and in the `<queries>` block of the
 * manifest.
 */
private val PROBED_PACKAGES = setOf(
    "air.com.ubisoft.brawl.halla.platform.fighting.action.pvp",
    "com.activision.callofduty.shooter",
    "com.dts.freefireth",
    "com.epicgames.fortnite",
    "com.facebook.katana",
    "com.facebook.lite",
    "com.facebook.orca",
    "com.innersloth.spacemafia",
    "com.instagram.android",
    "com.kurogame.wutheringwaves.global",
    "com.mobile.legends.usa",
    "com.miHoYo.GenshinImpact",
    "com.mojang.minecraftpe",
    "com.nianticlabs.pokemongo",
    "com.samsung.android.mapsagent",
    "com.scopely.monopolygo",
    "com.snapchat.android",
    "com.spotify.music",
    "com.supercell.brawlstars",
    "com.supercell.clashofclans",
    "com.supercell.clashroyale",
    "com.tencent.ig",
    "com.twitter.android",
    "com.whatsapp",
    "com.zhiliaoapp.musically",
    "jp.naver.line.android",
    "jp.pokemon.pokemontcgp",
    "org.telegram.messenger",
    "tv.twitch.android.app",
)

/**
 * `IntentsModule.canOpenUrlScheme` is callable from the JavaScript bundle and uses
 * `isPackageInstalled` to build a list of the third-party apps on the device.
 *
 * The probe always reports "not installed", and the packages are removed from the
 * `<queries>` block, so Android does not even show them to the app.
 */
@Suppress("unused")
val disableInstalledAppProbePatch = patch(
    name = "Disable installed app probing",
    description = "Stops Discord from checking whether other apps are installed and removes " +
        "those apps from the manifest's package visibility list, so the app inventory " +
        "cannot be used as a device fingerprint."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        mutableMethod(
            "Lcom/discord/intents/IntentsModule;",
            "isPackageInstalled",
            "Ljava/lang/String;"
        ).stubReturnValue()

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("queries").firstOrNull()?.let { queries ->
                queries.children("package")
                    .filter { it.attribute("android:name") in PROBED_PACKAGES }
                    .toList()
                    .forEach { it.remove() }
            }
        }
    }
}
