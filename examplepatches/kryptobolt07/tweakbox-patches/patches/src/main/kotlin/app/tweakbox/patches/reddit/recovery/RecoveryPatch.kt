package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import app.tweakbox.patches.reddit.chat.redditImagesPatch
import app.morphe.patcher.patch.patch
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.tweakbox.patches.reddit.network.enableInterceptor
import app.tweakbox.patches.reddit.network.redditNetworkPatch
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT

private object RecoveryResources

@Suppress("unused")
val recoveryPatch = patch(
    name = "Recover hidden and deleted content",
    description = "Finds public profile activity and optionally restores comments, accounts and community posts from Arctic Shift.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch, redditNetworkPatch, redditImagesPatch)

    execute {
        enableInterceptor("recoveryInstalled")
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
                check-cast p0, ${(setField as com.android.tools.smali.dexlib2.iface.reference.FieldReference).definingClass}
                iget-object v0, p0, $sessionField
                iget-object v1, p0, $setField
                invoke-static {v0, v1}, Lapp/tweakbox/extension/reddit/SignedOutEntry;->historyRead(Ljava/lang/Object;Ljava/util/Collection;)V
                return-void
            """
        }
        recent.method.addInstruction(load.index,
            "invoke-static {v$owner}, Lapp/tweakbox/extension/reddit/SignedOutEntry;->readRecent(Ljava/lang/Object;)V")
        installQueryId(PersonalPostsFingerprint, "personalPostsQuery")
        installQueryId(PersonalCommentsFingerprint, "personalCommentsQuery")
        installRecoveryBadges()
        installArchiveVoting()
        installRecoveryIndicators()
        installReadOnlyJoin()
        installFeedOptionsFilters()
        installFeedOptionsBack()
        installProfileCommunityRoute()
        installPostVisits()
        installProfileSearchTab()
        installSearchTabSnap()
        installQuerylessSearch()
        installSearchCacheBypass()
        installOwnProfileTabs()
        installQueryId(SavedPostsFeedSduiFingerprint, "savedPostsQuery")
        installQueryId(SavedCommentsFingerprint, "savedCommentsQuery")
        installQueryId(UpvotedPostsFingerprint, "upvotedPostsQuery")
        installQueryId(DownvotedPostsFingerprint, "downvotedPostsQuery")
        installQueryId(HiddenPostsFingerprint, "hiddenPostsQuery")
        installQueryId(SearchPostsFingerprint, "postQuery")
        installQueryId(SearchCommentsFingerprint, "commentQuery")
        checkNotNull(RecoveryResources::class.java.getResourceAsStream("/reddit/recovery/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
            }
        }
    }
}

// Each generated Apollo operation exposes one persisted query id beside its name.
private fun installQueryId(operation: Fingerprint, bridge: String) {
    val id = operation.classDef.methods.asSequence()
        .filter { it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }
        .flatMap { it.implementation?.instructions?.asSequence() ?: emptySequence() }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        .single { it.length == 64 && it.matches(Regex("[0-9a-f]{64}")) }
    replaceSignedOutBridge("Lapp/tweakbox/extension/reddit/ProfileSearch;", bridge, locals = 1) {
        """
            const-string v0, "$id"
            return-object v0
        """
    }
}
