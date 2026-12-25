package io.github.forsigh.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * Keeps recent destinations out of the app without touching how they are stored.
 *
 * Waze reads its history through a single JNI entry point,
 * `PlacesNativeManager.fetchRecentsNTV()[B`, and that method has exactly one caller: the dispatch
 * block in `Lcom/waze/alerters/d;->a()`. Everything the phone shows (search screen, Places tab) and
 * everything the car shows comes through that one read, so answering it with an empty byte array
 * empties every list at once.
 *
 * The store is deliberately left alone. Removing the write (the earlier attempt) also removed the
 * native record Waze looks up after a drive, which crashed the app on leaving journey mode and
 * refused long-distance navigation - the write has to keep happening for the app's own bookkeeping.
 * Zero bytes parse into a default protobuf message, so callers see a well-formed "no recent places"
 * answer rather than a null.
 *
 * On 5.29 the empty read has one more effect: before a drive starts, Waze waits for the destination it
 * has just saved to appear in its place repository (fed by that read). The wait is answered at once,
 * otherwise every "Go" from the route overview would time out after 5 s and drop back to the map.
 */
private val RecentsReadFingerprint = Fingerprint(
    definingClass = "Lcom/waze/alerters/d;",
    name = "a",
    returnType = "Ljava/lang/Object;",
)

/** 5.26.90.901: the same generated dispatcher moved to a coroutine adapter class. */
private val RecentsReadV2Fingerprint = Fingerprint(
    definingClass = "Lcom/waze/main_screen/p/a/b/a/o;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
)

/**
 * 5.27.90.900: the read moved again, into the start-screen view model's lambda
 * `com.waze.main_screen.u.w.invoke()`. Same JNI call, same single-result shape.
 */
private val RecentsReadV3Fingerprint = Fingerprint(
    definingClass = "Lcom/waze/main_screen/u/w;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
)

/**
 * 5.29.0.0: the read moved into the start screen's generated switch dispatcher
 * `com.waze.main_screen.p.ac.invoke()`. Same JNI call, picked by content below.
 */
private val RecentsReadV4Fingerprint = Fingerprint(
    definingClass = "Lcom/waze/main_screen/p/ac;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
)

/**
 * 5.30.0.0: the read moved to the location module's generated dispatcher `com.waze.location.a.e`.
 * Same single JNI call and single-receiver invoke; picked by content like the older shapes.
 */
private val RecentsReadV5Fingerprint = Fingerprint(
    definingClass = "Lcom/waze/location/a/e;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
)

private const val FETCH_CALL = "Lcom/waze/places/PlacesNativeManager;->fetchRecentsNTV()[B"

/**
 * The recents updater `com.waze.places.a.e.a(place, boolean)`: before a drive starts, Waze saves the
 * destination, then waits up to 5 s for it to show up in WazePlaceRepository - which is fed by the
 * recents read emptied above. The place never shows up, the wait times out, the updater returns null
 * and the trip overview fails the start ("Failed to persist destination place", code 101): "Go" spins
 * for 5 s and drops back to the map. Picked by its log line.
 */
private val RecentsUpdaterFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(string("GenericPlace was saved but wasn't received in WazePlaceRepository")),
)

/** `withTimeoutOrNull(Long, block, continuation)` in Kotlin coroutines, whatever its obfuscated names. */
private val TIMEOUT_CALL = Regex("""^Lkotlinx/coroutines/[^;]+;->\w+\(J[^)]*\)Ljava/lang/Object;$""")

@Suppress("unused")
val noRecentDestinationsPatch = bytecodePatch(
    name = "Hide recent destinations",
    description = "Adds a switch to hide recent destinations. Waze still stores them.",
    default = true,
) {
    // The read bridge only exists in these three builds; older Waze keeps its history elsewhere and
    // this row would fail rather than do nothing. Morphe hides it there instead of offering a dead row.
    compatibleWith(COMPATIBILITY_WAZE)
    category("Privacy & Updates")

    // The row is read at runtime, so the settings extension has to be in the APK.
    dependsOn(forsighSettingsPatch)

    execute {
    markPresent("hide-recent-destinations")
        // Pick by CONTENT, not by "first fingerprint that binds": on 5.27.90.900 the old dispatcher
        // class still exists without this call, so a bind-order pick would stop at a dead namesake.
        var bound: MutableMethod? = null
        for (candidate in listOf(
            RecentsReadV5Fingerprint, RecentsReadV4Fingerprint, RecentsReadFingerprint,
            RecentsReadV2Fingerprint, RecentsReadV3Fingerprint,
        )) {
            val methodNow = try {
                candidate.method
            } catch (_: PatchException) {
                continue
            }
            val holdsRead = methodNow.implementation?.instructions?.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString() == FETCH_CALL
            } == true
            if (holdsRead) {
                bound = methodNow
                break
            }
        }
        val method = bound ?: throw PatchException(
            "noRecentDestinations: fetchRecentsNTV is no longer read from the known dispatchers - " +
                "Waze moved the history read; refusing to patch blind",
        )
        val implementation = method.implementation
            ?: throw PatchException("noRecentDestinations: the recents bridge has no implementation")

        val instructions = implementation.instructions.toList()
        val site = instructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == FETCH_CALL
        }
        if (site < 0) {
            throw PatchException(
                "noRecentDestinations: fetchRecentsNTV is no longer read from the known dispatchers - " +
                    "Waze moved the history read; refusing to patch blind",
            )
        }
        val next = instructions.getOrNull(site + 1)
        if (next == null || next.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException(
                "noRecentDestinations: expected move-result-object after the read, found " +
                    (next?.opcode?.name ?: "end of method"),
            )
        }

        // The register the switch case returns is NOT always v1: on 5.28.4.900 the removed
        // move-result-object writes v3, so hard-coding v1 built the empty array where nothing looks
        // and the callers got null. Take the destination register from the instruction we remove.
        val dest = (next as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("noRecentDestinations: the recents read has no destination register")
        // The read takes no arguments beyond its receiver. A single-register invoke gives us that
        // receiver; anything wider means the call shape moved and the helper below would be wrong.
        val invoke = instructions[site]
        val call = invoke as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
            ?: throw PatchException(
                "noRecentDestinations: the recents read is not a single-receiver invoke - " +
                    "refusing to gate it",
            )
        if (call.registerCount != 1) {
            throw PatchException(
                "noRecentDestinations: the recents read carries ${call.registerCount} registers, " +
                    "expected only its receiver",
            )
        }
        val receiver = call.registerC
        // No branch labels are injected here on purpose: this method is a generated switch dispatcher,
        // and an injected label in the middle of it resolved to offset 0x0a instead of the instruction
        // after the read - the off path then fell into an unrelated switch case (IncompatibleClassChangeError
        // at boot). One helper call replaces the read instead: it returns Waze's own bytes while the
        // switch is off (calling fetchRecentsNTV itself), and an empty byte[] while it is on.
        method.removeInstructions(site, 2)
        method.addInstructions(
            site,
            """
                invoke-static {v$receiver}, Lio/github/forsigh/waze/extension/audioapps/settings/ForsighSettings;->recentsOrEmpty(Ljava/lang/Object;)[B
                move-result-object v$dest
            """.trimIndent(),
        )
        patchLog(
            "noRecentDestinations: recent-history read routed through the Forsigh Patches switch " +
                "(receiver v$receiver, result v$dest, instruction $site)",
        )

        // The saved place is never seen in the repository now, so its 5-second wait can only time out
        // and fail the drive. Answer the wait at once with a non-null list: the updater then returns
        // the place it has just saved (it already holds its database id), as it does when it is seen.
        // 5.28.4.900's updater does not wait (no such log line): nothing to answer there.
        val updater = try {
            RecentsUpdaterFingerprint.method
        } catch (_: PatchException) {
            patchLog("noRecentDestinations: no drive-start wait for the saved place on this build")
            return@execute
        }
        val updaterInstructions = updater.implementation?.instructions?.toList()
            ?: throw PatchException("noRecentDestinations: the recents updater has no implementation")
        val wait = updaterInstructions.indexOfLast { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                TIMEOUT_CALL.matches((instruction as ReferenceInstruction).reference.toString())
        }
        val waitResult = updaterInstructions.getOrNull(wait + 1)
        if (wait < 0 || waitResult?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException(
                "noRecentDestinations: the recents updater no longer waits through withTimeoutOrNull - " +
                    "refusing to leave drive starts failing",
            )
        }
        val waitRegister = (waitResult as OneRegisterInstruction).registerA
        updater.removeInstructions(wait, 2)
        updater.addInstructions(
            wait,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v$waitRegister
            """.trimIndent(),
        )
        patchLog("noRecentDestinations: drive-start wait for the saved place answered at once (v$waitRegister)")
    }
}
