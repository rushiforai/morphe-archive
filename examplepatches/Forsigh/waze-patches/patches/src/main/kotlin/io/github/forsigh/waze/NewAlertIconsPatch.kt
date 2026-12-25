package io.github.forsigh.waze

import app.morphe.patcher.patch.bytecodePatch
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * New alert icons (opt-in, default off).
 *
 * `CONFIG_VALUE_ALERTS_NEW_ALERT_ICONS_ENABLED` (config id 0x2d1, category ALERTS) has **no Java
 * reader** on 5.26.0.0 - the only Java references are the declaration in `ConfigValues` and the
 * id->key table in `config/cw`, which nothing but the debug screen and `car_lib` touch. The map
 * engine reads the flag natively by id, so a forced Java getter return value cannot reach it.
 *
 * The row registers the key in [Overrides.nativeBooleans]; `configOverridesPatch` alone emits the
 * code, in one helper method on `ConfigManager`, re-applied after every server config sync.
 *
 * This used to inject its own block at the tail of `ConfigManagerBase.onConfigSyncedFromServerJNI`
 * and cast the callback's receiver to `ConfigManager`. Both halves of that were wrong on
 * 5.29.0.0, measured on an Android 15 emulator:
 *
 * - `java.lang.ClassCastException: com.waze.native_managers.j cannot be cast to com.waze.ConfigManager`
 *   on the first server sync. `ConfigManager extends ConfigManagerBase` says nothing about the
 *   runtime class of a callback receiver.
 * - After dropping the cast and resolving the singleton instead, the injected `if-eqz` resolved to
 *   an address inside an earlier instruction and ART rejected the whole class:
 *   `VerifyError: Rejecting class com.waze.ConfigManager that attempts to sub-type erroneous class
 *   com.waze.ConfigManagerBase`. Branch targets inside a block appended to an existing method are
 *   not relocated when the block shifts - the reason [Overrides] exists.
 *
 * So: no smali here. One map entry, emitted by the shared writer.
 */
@Suppress("unused")
val newAlertIconsPatch = bytecodePatch(
    name = "New alert icons",
    description = "Uses Waze's newer alert icons.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Experimental")

    execute {
    markPresent("new-alert-icons")
        val key = "CONFIG_VALUE_ALERTS_NEW_ALERT_ICONS_ENABLED"
        Overrides.nativeBooleans[key] = true
        Overrides.owners.getOrPut("New alert icons") { mutableSetOf() } += key
        patchLog(
            "newAlertIconsPatch: $key registered for the native config store (written on every " +
                "sync by configOverridesPatch, gated on what this build declares)",
        )
    }
}
