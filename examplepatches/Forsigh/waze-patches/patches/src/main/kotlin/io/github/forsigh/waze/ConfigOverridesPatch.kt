package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * Applies every config override the other patches registered, as exactly one block per typed getter.
 *
 * This patch injects nothing itself until [finalize], which runs after all patches have executed -
 * that is what lets it see the complete [Overrides] registry regardless of patch order, and why the
 * individual patches need no dependencies on each other.
 *
 * Every key is gated on what the target build actually declares in `ConfigValues`: the injected
 * `sget-object` resolves at app runtime, so a key the build no longer has is a NoSuchFieldError at
 * startup, not a patch-time error - that is exactly how the 5.25.90.900 beta crashed
 * (`AAP_USE_NORMAL_CAR_GPS_UPDATE_RATE` was dropped from that build). Keys absent on the target are
 * skipped with a log line instead of ever being referenced.
 */
private const val CONFIG_MANAGER = "Lcom/waze/ConfigManager;"
private const val NATIVE_HELPER = "uaNativeOverrides"

/**
 * Callbacks Waze fires once a server config has landed. Older builds had a Java wrapper on
 * ConfigManager; 5.29 removed it and calls the JNI base directly, so every known shape is a
 * candidate and the patch hooks whichever ones this build actually has.
 */
private val SYNC_HOOK_CANDIDATES = listOf(
    CONFIG_MANAGER to "onConfigSyncedFromServer",
    "Lcom/waze/ConfigManagerBase;" to "onConfigSyncedFromServerJNI",
    "Lcom/waze/config/PreferencesConfigNativeManagerBase;" to "onPreferencesConfigSyncedJNI",
)

/**
 * Prepends [call] (a static call taking nothing) to every config-sync callback this build carries,
 * so whatever it writes is written again each time a server config lands. Hooking none would leave
 * forced values alive only until the first sync, which is worse than failing the patch.
 */
internal fun BytecodePatchContext.hookConfigSync(call: String, label: String) {
    val targets = SYNC_HOOK_CANDIDATES.mapNotNull { (cls, method) ->
        runCatching { mutableClassDefBy(cls) }.getOrNull()
            ?.methods?.firstOrNull { it.name == method }
    }
    if (targets.isEmpty()) {
        throw PatchException(
            "configOverridesPatch: none of the config-sync callbacks exist " +
                "(${SYNC_HOOK_CANDIDATES.joinToString { (c, m) -> "$c.$m" }}), so the native " +
                "config values could not be re-applied after a server sync"
        )
    }
    targets.forEach { hook -> hook.addInstructions(0, call) }
    patchLog("configOverridesPatch: $label hooked on ${targets.size} sync callback(s)")
}

@Suppress("unused")
val configOverridesPatch = bytecodePatch(
    name = null,
    description = "Applies the configuration changes requested by the other patches. Applied " +
        "automatically; there is nothing to configure.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)

    finalize {
        val declared = classDefByOrNull("Lcom/waze/config/ConfigValues;")
            ?.fields?.mapTo(mutableSetOf()) { it.name to it.type }
        if (declared == null) {
            patchLog("configOverridesPatch: WARNING - ConfigValues not found, keys are not gated")
        }

        fun hookSync(helperName: String) =
            hookConfigSync("invoke-static {}, $CONFIG_MANAGER->$helperName()V", helperName)

        val skipped = mutableSetOf<String>()
        fun <V> Map<String, V>.onlyDeclared(type: String): Map<String, V> {
            if (declared == null) return this
            return filterKeys { key ->
                val ok = (key to type) in declared
                if (!ok) skipped += key
                ok
            }
        }

        val booleans = Overrides.booleans.onlyDeclared("Lcom/waze/config/b;")
        val longs = Overrides.longs.onlyDeclared("Lcom/waze/config/c;")
        val strings = Overrides.strings.onlyDeclared("Lcom/waze/config/d;")

        fun typedGetter(type: String, name: String, ret: String): MutableMethod =
            mutableClassDefBy(type).methods.firstOrNull {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == ret
            } ?: throw PatchException("configOverridesPatch: $type.$name()$ret not found")

        val booleanGetter = runCatching { typedGetter("Lcom/waze/config/b;", "b", "Ljava/lang/Boolean;") }
            .getOrNull() ?: BooleanConfigGetterFingerprint.method
        val longGetter = runCatching { typedGetter("Lcom/waze/config/c;", "b", "Ljava/lang/Long;") }
            .getOrNull() ?: LongConfigGetterFingerprint.method
        val stringGetter = runCatching { typedGetter("Lcom/waze/config/d;", "b", "Ljava/lang/String;") }
            .getOrNull() ?: StringConfigGetterFingerprint.method

        if (booleans.isNotEmpty()) {
            booleanGetter.addInstructions(
                0,
                forceBoolean("ovb", booleans),
            )
        }
        if (longs.isNotEmpty() || Overrides.longDelegates.isNotEmpty()) {
            longGetter.addInstructions(
                0,
                forceLong("ovl", longs, Overrides.longDelegates),
            )
        }
        if (strings.isNotEmpty()) {
            stringGetter.addInstructions(
                0,
                forceString("ovs", strings),
            )
        }
        val natives = Overrides.nativeBooleans.onlyDeclared("Lcom/waze/config/b;")
        if (natives.isNotEmpty()) {
            val manager = mutableClassDefBy(CONFIG_MANAGER)
            if (manager.methods.any { it.name == NATIVE_HELPER }) {
                throw PatchException("configOverridesPatch: $NATIVE_HELPER already exists")
            }
            val helper = MutableMethod(
                ImmutableMethod(
                    CONFIG_MANAGER, NATIVE_HELPER, emptyList(), "V",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    emptySet(), emptySet(),
                    ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList()),
                ),
            )
            helper.addInstructions(0, nativeSyncBlock(natives, configSymbols()))
            manager.methods.add(helper)
            hookSync(NATIVE_HELPER)
            patchLog("configOverridesPatch: ${natives.size} key(s) written to the native config store on every sync")
        }
        val absoluteLongs = Overrides.nativeLongs.onlyDeclared("Lcom/waze/config/c;")
        if (absoluteLongs.isNotEmpty()) {
            val helperName = "uaNativeLongOverrides"
            val manager = mutableClassDefBy(CONFIG_MANAGER)
            if (manager.methods.any { it.name == helperName }) {
                throw PatchException("configOverridesPatch: $helperName already exists")
            }
            val helper = MutableMethod(
                ImmutableMethod(
                    CONFIG_MANAGER, helperName, emptyList(), "V",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    emptySet(), emptySet(),
                    ImmutableMethodImplementation(8, emptyList(), emptyList(), emptyList()),
                ),
            )
            helper.addInstructions(0, nativeLongSyncBlock(absoluteLongs, configSymbols()))
            manager.methods.add(helper)
            hookSync(helperName)
            patchLog("configOverridesPatch: ${absoluteLongs.size} long key(s) written to the native config store on every sync")
        }
        val absoluteStrings = Overrides.nativeStrings.onlyDeclared("Lcom/waze/config/d;")
        if (absoluteStrings.isNotEmpty()) {
            val helperName = "uaNativeStringOverrides"
            val manager = mutableClassDefBy(CONFIG_MANAGER)
            if (manager.methods.any { it.name == helperName }) {
                throw PatchException("configOverridesPatch: $helperName already exists")
            }
            val helper = MutableMethod(
                ImmutableMethod(
                    CONFIG_MANAGER, helperName, emptyList(), "V",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    emptySet(), emptySet(),
                    ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList()),
                ),
            )
            helper.addInstructions(0, nativeStringSyncBlock(absoluteStrings, configSymbols()))
            manager.methods.add(helper)
            hookSync(helperName)
            patchLog("configOverridesPatch: ${absoluteStrings.size} string key(s) written to the native config store on every sync")
        }
        // Waze's own settings rows write through these setters. Reporting a write of a forced key
        // keeps the user's choice; without it the forced value came back on the next read or sync.
        val userBools = (booleans.keys + natives.keys).sorted()
        val userLongs = (longs.keys + absoluteLongs.keys).sorted()
        val userStrings = (strings.keys + absoluteStrings.keys).sorted()
        if (userBools.isNotEmpty() || userLongs.isNotEmpty() || userStrings.isNotEmpty()) {
            val symbols = configSymbols()
            val manager = mutableClassDefBy(CONFIG_MANAGER)
            fun hookSetter(name: String, type: String, keys: List<String>) {
                if (keys.isEmpty()) return
                val first = when (type) { "Bool" -> "Lcom/waze/config/b;"; "Long" -> "Lcom/waze/config/c;"; else -> "Lcom/waze/config/d;" }
                val setter = manager.methods.first { it.name == name && it.parameterTypes.size == 2 &&
                    it.parameterTypes[0].toString() == first }
                val impl = setter.implementation
                    ?: throw PatchException("configOverridesPatch: setter $name has no body")
                if (impl.registerCount - (if (type == "Long") 4 else 3) < 1) {
                    throw PatchException("configOverridesPatch: setter $name has no free register")
                }
                setter.addInstructions(0, userWriteBlock("uw${type.lowercase()}", type, keys))
            }
            hookSetter(symbols.boolSetter, "Bool", userBools)
            hookSetter(symbols.longSetter, "Long", userLongs)
            hookSetter(symbols.stringSetter, "String", userStrings)
            patchLog("configOverridesPatch: user writes kept for ${userBools.size + userLongs.size + userStrings.size} forced key(s)")
        }
        // The row list the panel and the runtime gate both read. One method on ConfigManager, so a
        // build without this patch simply has no rows and every gate falls through to stock.
        if (Overrides.owners.isNotEmpty()) {
            val manager = mutableClassDefBy(CONFIG_MANAGER)
            if (manager.methods.none { it.name == "uaRows" }) {
                val escaped = rowsJson()
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                val rowsMethod = MutableMethod(
                    ImmutableMethod(
                        CONFIG_MANAGER, "uaRows", emptyList(), "Ljava/lang/String;",
                        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                        emptySet(), emptySet(),
                        ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
                    ),
                )
                rowsMethod.addInstructions(
                    0,
                    "const-string v0, \"$escaped\"\nreturn-object v0",
                )
                manager.methods.add(rowsMethod)
                patchLog("configOverridesPatch: uaRows carries ${Overrides.owners.size} switchable row(s)")
            }
        }
        // Per row: what actually reached the build. The individual rows print what they asked for,
        // and this is the line that says whether the build got it - a row whose key this Waze
        // version dropped is visible here instead of only in the aggregate skip list.
        //
        // A row whose every key is gone is a version mismatch, not a partial: it would install,
        // report "Applied", and change nothing. Fail the build instead, so a dead row is a loud
        // error at patch time rather than a field report months later.
        //
        // The `manifest` line is machine-readable on purpose: the dex audit compares it with the
        // injected getters, and without it the audit has to guess which optional rows were on for
        // this build (an option that is off is not a missing key).
        Overrides.owners.toSortedMap().forEach { (id, keys) ->
            val missing = keys.filter { it in skipped }.sorted()
            if (missing.size == keys.size && keys.isNotEmpty()) {
                throw PatchException(
                    "configOverridesPatch: row '$id' forces ${keys.size} config key(s) and none of " +
                        "them exist on this build (${keys.sorted().joinToString()}) - the row would " +
                        "apply and do nothing. Repoint it at this version's key or disable it."
                )
            }
            if (missing.isEmpty()) {
                patchLog("configOverridesPatch: $id -> ${keys.size}/${keys.size} key(s) written")
            } else {
                patchLog(
                    "configOverridesPatch: $id -> ${keys.size - missing.size}/${keys.size} key(s) " +
                        "written, ${missing.size} absent on this build: $missing"
                )
            }
            patchLog("configOverridesPatch: manifest $id -> ${keys.sorted().joinToString(",")}")
        }
        if (skipped.isNotEmpty()) {
            patchLog("configOverridesPatch: skipped ${skipped.size} key(s) absent on this build: ${skipped.sorted()}")
        }
    }
}
