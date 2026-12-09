package app.strava.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Verified against `apps/strava/strava-491-10.xapk` (versionCode 12400722), decompiled in
     * `apps/strava/490.10/`.
     *
     * The base APK alone (`strava_49_10.apk`) declares
     * `requiredSplitTypes="base__abi,base__density"` and ships no `lib/`, so it will not install
     * on its own. Declared as XAPK so Morphe Manager asks for the bundle and merges the splits.
     *
     * Patches ported from the doom, Proteus, madushas and severit bundles (built for 475–490.15).
     * R8 renames every obfuscated class on each release; the names those patches still need are
     * collected in [StravaTargets] with the anchor used to re-find each one.
     */
    val COMPATIBILITY_STRAVA = Compatibility(
        name = "Strava",
        packageName = "com.strava",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFC5200,
        targets = listOf(
            AppTarget(
                version = "491.10",
                description = "Download com.strava v491.10 (XAPK bundle) from APKPure",
            ),
        ),
    )

    /** Strava's default SharedPreferences file; every runtime toggle below is stored there. */
    internal const val PREFS = "com.strava_preferences"
}

/**
 * Smali that reads boolean pref [key] (default [default]) and jumps to [label] when it is false.
 * Falls through when the pref is true. Uses only framework calls and clobbers v0–v2, so the
 * caller must check those registers are dead at the injection point.
 */
internal fun prefGate(key: String, default: Boolean, label: String) = """
    invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
    move-result-object v0
    if-eqz v0, :$label
    const-string v1, "${Constants.PREFS}"
    const/4 v2, 0x0
    invoke-virtual {v0, v1, v2}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    const-string v1, "$key"
    const/4 v2, ${if (default) "0x1" else "0x0"}
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v0
    if-eqz v0, :$label
""".trimIndent()
