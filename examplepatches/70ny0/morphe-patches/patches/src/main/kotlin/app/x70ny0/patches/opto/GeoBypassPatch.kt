package app.x70ny0.patches.opto

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.*
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Opto asks its own backend for the playable media, and that backend refuses clients outside
// Portugal. The GeoBypass extension resolves the same media from public sources instead: The
// Kaltura entry behind a catalog reference (anonymous widget session), the live SIC and SIC
// Noticias entries, the FAST channel streams, and catch-up as a CDN time slice with a Widevine
// license. The player then loads it through its normal Kaltura path.
//
// o1/g1 is the player fragment and o1/s0 one of its observers (obfuscated, pinned to 4.6.3).
private const val PLAYER = "Lo1/g1;"
private const val CONTENT = "Lcom/magycal/ottmodels/core/MGOTTCoreContent;"
private const val REEL_RESOLVER = "Lcom/magycal/androidott/ui/main/reels/v;"
private const val REEL_CALLBACK = "Lcom/magycal/androidott/ui/main/reels/j;"

@Suppress("unused")
val geoBypassPatch = patch(
    name = "Bypass geo restriction",
    description = "Resolves on-demand titles, live SIC and SIC Noticias, the FAST channels, " +
        "catch-up and reels from public sources, so they play outside Portugal without a VPN.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPTO)

    extendWith(EXTENSION)

    execute {
        // g1.b0() requests the media from the backend. The geo routes get the first go, and the
        // original request only runs when none of them applies.
        method(PLAYER, "b0", "V").apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0}, $GEO_BYPASS->prepare($PLAYER)Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }

        // One observer path called the backend request (v1/e.G3) directly. It goes through
        // g1.b0() instead, so it gets the same routing. The five instructions replaced are the
        // two field reads, getActivity, its result and the G3 call.
        method("Lo1/s0;", "onChanged", "V", "Ljava/lang/Object;").apply {
            val callIndex = indexOfOnly("v1/e.G3") { it.callsMethod("G3", "Lv1/e;") }
            val start = callIndex - 4
            expect(start, "read of g1.D") { it.accessesField(PLAYER, "D") }
            val playerRegister = getInstruction<TwoRegisterInstruction>(start).registerB
            replaceInstruction(start, "invoke-virtual {v$playerRegister}, $PLAYER->b0()V")
            removeInstructions(start + 1, 4)
        }

        // Reels (phone and TV adapters): Try the public resolver first, and fall back to the
        // original one. v2 is a scratch register at this point.
        listOf(
            "Lcom/magycal/androidott/ui/main/reels/m;" to "r",
            "Lcom/magycal/androidott/ui/tv/reels/h;" to "p",
        ).forEach { (adapter, name) ->
            method(adapter, name, "V", "Z").apply {
                val callIndex = indexOfOnly("reel resolver call") { it.callsMethod("a", REEL_RESOLVER) }
                addInstructionsWithLabels(
                    callIndex,
                    """
                        iget-object v2, p0, $adapter->i:$CONTENT
                        invoke-static {v2, v1}, $GEO_BYPASS->resolveReel($CONTENT$REEL_CALLBACK)Z
                        move-result v2
                        if-nez v2, :resolved
                    """.trimIndent(),
                    ExternalLabel("resolved", getInstruction(callIndex + 1)),
                )
            }
        }
    }
}
