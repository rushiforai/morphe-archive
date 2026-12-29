package app.sessionsync.patches.youtube

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.sessionsync.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MORPHE_SESSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/playback/PlaybackSessionPatch;"
private const val MORPHE_PREF_FRAGMENT_CLASS =
    "Lapp/morphe/extension/shared/settings/preference/AbstractPreferenceFragment;"
private const val SYNC_CONFIG_CLASS =
    "Lapp/sessionsync/extension/SessionSyncConfig;"
private const val SYNC_MANAGER_CLASS =
    "Lapp/sessionsync/extension/SessionSyncManager;"
private const val SYNC_SETTINGS_UI_CLASS =
    "Lapp/sessionsync/extension/SessionSyncSettingsUi;"

private fun escapeSmali(value: String): String =
    value.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")

private fun MutableMethod.replaceStringGetter(value: String) {
    val escaped = escapeSmali(value)
    replaceInstructions(
        0,
        """
            const-string v0, "$escaped"
            return-object v0
        """
    )
}

private fun MutableMethod.findCallIndex(methodName: String): Int =
    implementation!!.instructions.indexOfFirst { instr ->
        instr is ReferenceInstruction &&
            instr.reference is MethodReference &&
            (instr.reference as MethodReference).name == methodName
    }

private fun invokeStaticRegs(regs: List<Int>, target: String): String {
    val maxReg = regs.maxOrNull() ?: 0
    val isContiguous = regs.size <= 1 || regs.zipWithNext().all { (a, b) -> b == a + 1 }
    return if (maxReg <= 15) {
        val list = regs.joinToString(", ") { "v$it" }
        "invoke-static { $list }, $target"
    } else if (isContiguous) {
        "invoke-static/range { v${regs.first()} .. v${regs.last()} }, $target"
    } else {
        throw PatchException("Cannot emit non-contiguous high registers $regs for $target")
    }
}

@Suppress("unused")
val playbackSessionSyncPatch = patch(
    name = "Playback session sync",
    description = "Syncs Morphe's 'Continue watching on startup' playback session across devices " +
        "via a self-hosted HTTP GET/PUT (or WebDAV) JSON endpoint. " +
        "Apply alongside official Morphe patches (requires Morphe's Miniplayer patch).",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/session-sync.mpe")

    val syncUrl by stringOption(
        key = "syncUrl",
        default = "",
        title = "Sync URL",
        description = "Optional default HTTPS GET/PUT endpoint for the session JSON " +
            "(can also be configured in-app under Player > Miniplayer)."
    )

    val syncAuth by stringOption(
        key = "syncAuth",
        default = "",
        title = "Authorization header or bearer token",
        description = "Optional default Authorization header value (e.g. 'Bearer <token>' or raw token)."
    )

    val deviceName by stringOption(
        key = "deviceName",
        default = "",
        title = "Device name",
        description = "Optional label attached to sessions pushed from this device (blank = device model)."
    )

    execute {
        val configClass = mutableClassDefBy(SYNC_CONFIG_CLASS)
        val urlVal = syncUrl?.trim().orEmpty()
        val authVal = syncAuth?.trim().orEmpty()
        val devVal = deviceName?.trim().orEmpty()

        if (urlVal.isNotEmpty()) {
            configClass.methods.first { it.name == "getDefaultSyncUrl" }.replaceStringGetter(urlVal)
        }
        if (authVal.isNotEmpty()) {
            configClass.methods.first { it.name == "getDefaultSyncAuth" }.replaceStringGetter(authVal)
        }
        if (devVal.isNotEmpty()) {
            configClass.methods.first { it.name == "getDefaultDeviceName" }.replaceStringGetter(devVal)
        }
    }

    finalize {
        val sessionClass = mutableClassDefByOrNull(MORPHE_SESSION_CLASS)
            ?: throw PatchException(
                "PlaybackSessionPatch not found. Apply this patch together with official Morphe " +
                    "patches (v2.5.0+ with the Miniplayer patch enabled)."
            )

        // 1. Inside initialize(Activity, Bundle), hook right AFTER the call to initializeActivity(Activity, Bundle).
        //    Reusing the exact registers passed to initializeActivity guarantees ART verifier type safety.
        val initWrapper = sessionClass.methods.first {
            it.name == "initialize" &&
                it.parameterTypes == listOf("Landroid/app/Activity;", "Landroid/os/Bundle;")
        }
        val initCallIdx = initWrapper.findCallIndex("initializeActivity")
        if (initCallIdx < 0) {
            throw PatchException("Could not find initializeActivity call inside PlaybackSessionPatch.initialize")
        }
        val initRegs = initWrapper.implementation!!.instructions[initCallIdx].registersUsed
        initWrapper.addInstruction(
            initCallIdx + 1,
            invokeStaticRegs(
                initRegs,
                "$SYNC_MANAGER_CLASS->onActivityInitialized(Landroid/app/Activity;Landroid/os/Bundle;)V"
            )
        )

        // 2. At index 0 of restoreIfReady(Activity), briefly defer while initial remote GET is in flight
        //    or apply any pending remote snapshot once the account provider is ready.
        val restoreIfReady = sessionClass.methods.first {
            it.name == "restoreIfReady" &&
                it.parameterTypes == listOf("Landroid/app/Activity;")
        }
        restoreIfReady.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $SYNC_MANAGER_CLASS->shouldDeferRestore(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :proceed
                return-void
                :proceed
                nop
            """
        )

        // 3. Track whether save(boolean flush) is a pause/stop flush so update() pushes immediately.
        val saveMethod = sessionClass.methods.first {
            it.name == "save" && it.parameterTypes == listOf("Z")
        }
        saveMethod.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $SYNC_MANAGER_CLASS->onSaveInvoked(Z)V"
        )

        // 4. At index 0 of update(PlaybackSessionSnapshot), optionally block Short overwrites/clears
        //    (preserving the saved video + queue) and otherwise push debounced/flushed updates remotely.
        //    Hooking at index 0 guarantees p0 still holds the exact parameter type (never reused by D8).
        val updateMethod = sessionClass.methods.first {
            it.name == "update" && it.parameterTypes.size == 1
        }
        if (updateMethod.implementation!!.registerCount <= 1) {
            throw PatchException("PlaybackSessionPatch.update has insufficient local registers for hook")
        }
        updateMethod.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $SYNC_MANAGER_CLASS->shouldBlockSessionUpdate(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :proceed
                return-void
                :proceed
                nop
            """
        )

        // 5. Track explicit miniplayer dismissal so update(null) clears remote state.
        val dismissMethod = sessionClass.methods.first {
            it.name == "onMiniplayerDismissed" && it.parameterTypes.isEmpty()
        }
        dismissMethod.addInstruction(
            0,
            "invoke-static { }, $SYNC_MANAGER_CLASS->onMiniplayerDismissed()V"
        )

        // 6. Inject runtime Settings UI into Morphe's Miniplayer preference screen right after
        //    updatePreferenceScreen(...) inside AbstractPreferenceFragment.onCreate(Bundle).
        val prefClass = mutableClassDefByOrNull(MORPHE_PREF_FRAGMENT_CLASS)
            ?: throw PatchException("AbstractPreferenceFragment not found")
        val onCreate = prefClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("AbstractPreferenceFragment.onCreate not found")
        val updateIdx = onCreate.findCallIndex("updatePreferenceScreen")
        if (updateIdx < 0) {
            throw PatchException("updatePreferenceScreen call not found in AbstractPreferenceFragment.onCreate")
        }
        val thisReg = onCreate.implementation!!.instructions[updateIdx].registersUsed.first()
        onCreate.addInstruction(
            updateIdx + 1,
            invokeStaticRegs(
                listOf(thisReg),
                "$SYNC_SETTINGS_UI_CLASS->attachPreferences(Landroid/preference/PreferenceFragment;)V"
            )
        )
    }
}
