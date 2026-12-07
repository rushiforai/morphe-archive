package app.pitchmod.patches.spotify

import app.morphe.patcher.Fingerprint

/** Constructor of every PlayerState Spotify builds (track changes, queue, preview). */
internal object PlayerStateConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/spotify/player/model/AutoValue_PlayerState;",
    custom = { method, _ -> method.name == "<init>" && method.parameterTypes.firstOrNull() == "J" },
)

/** The main activity: gives the speed sheet an Activity to open on. */
internal object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/spotify/music/SpotifyMainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

/** models() of the "Change song speed" remote config: one (name, "android-zephyr", getter()) per flag. */
internal object ZephyrConfigModelsFingerprint : Fingerprint(
    name = "models",
    returnType = "Ljava/util/List;",
    strings = listOf("android-zephyr", "enabled", "track_context_menu_enabled"),
)

/** Builds the "Change song speed" item: the track menu itself (9.2.2) or a factory it calls (9.2.4). */
internal object SpeedItemFingerprint : Fingerprint(
    strings = listOf("track_playback_speed_control"),
)

/** Catalog of all Settings rows; the Playback section ends with gapless, automix, crossfade. */
internal object SettingsCatalogFingerprint : Fingerprint(
    strings = listOf("crossfade", "automix", "gapless"),
)

/** kotlin.Unit (renamed by R8): its toString() only returns "kotlin.Unit". */
internal object KotlinUnitFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("kotlin.Unit"),
    custom = { method, _ -> (method.implementation?.instructions?.count() ?: 0) <= 2 },
)
