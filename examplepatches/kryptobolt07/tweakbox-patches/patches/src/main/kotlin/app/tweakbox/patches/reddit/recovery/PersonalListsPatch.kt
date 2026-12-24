package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.tweakbox.patches.reddit.settings.enablePatch
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val personalListsPatch = patch(
    name = "Saved, History and personal lists",
    description = "Adds Hidden, Upvoted and Downvoted tabs to your profile, searchable Saved and History lists, and automatic History refresh after opening posts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(recoveryCorePatch, profileTabsCorePatch)

    executeNamed("Saved, History and personal lists") {
        // Local history has been cleared. Match its owning session before dropping indexed rows.
        val clear = HistoryClearFingerprint.match()
        val session = clear.instructionMatches.last()
        clear.method.addInstruction(
            session.index,
            "invoke-static {v${session.instruction.registersUsed.first()}}, " +
                "Lapp/tweakbox/extension/reddit/SignedOutEntry;->historyCleared(Ljava/lang/Object;)V",
        )
        val read = HistoryReadFingerprint.match()
        val matches = read.instructionMatches
        val collection = matches.first().instruction as TwoRegisterInstruction
        val sessionRead = matches[2].instruction as TwoRegisterInstruction
        read.method.addInstruction(matches[2].index + 1,
            "invoke-static {v${sessionRead.registerA}, v${collection.registerA}}, " +
                "Lapp/tweakbox/extension/reddit/SignedOutEntry;->historyRead(Ljava/lang/Object;Ljava/util/Collection;)V")
        val recent = RecentIdsFingerprint.match()
        val load = recent.instructionMatches.first()
        val owner = (load.instruction as TwoRegisterInstruction).registerB
        val sessionField = (sessionRead as ReferenceInstruction).reference
        val setField = (load.instruction as ReferenceInstruction).reference
        replaceSignedOutBridge("Lapp/tweakbox/extension/reddit/SignedOutEntry;", "readRecent", locals = 2) {
            """
                check-cast p0, ${(setField as FieldReference).definingClass}
                iget-object v0, p0, $sessionField
                iget-object v1, p0, $setField
                invoke-static {v0, v1}, Lapp/tweakbox/extension/reddit/SignedOutEntry;->historyRead(Ljava/lang/Object;Ljava/util/Collection;)V
                return-void
            """
        }
        recent.method.addInstruction(load.index,
            "invoke-static {v$owner}, Lapp/tweakbox/extension/reddit/SignedOutEntry;->readRecent(Ljava/lang/Object;)V")
        installPostVisits()
        installSearchCacheBypass()
        installHistoryAutoRefresh()
        enablePatch("personalLists")
    }
}
