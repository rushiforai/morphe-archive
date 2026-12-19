package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.util.registersUsed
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
        installRecoveryBadges()
        installArchiveVoting()
        installRecoveryIndicators()
        installReadOnlyJoin()
        installFeedOptionsFilters()
        installFeedOptionsBack()
        installProfileCommunityRoute()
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
