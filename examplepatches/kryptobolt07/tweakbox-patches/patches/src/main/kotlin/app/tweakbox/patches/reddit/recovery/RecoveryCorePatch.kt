package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.tweakbox.patches.reddit.chat.redditImagesPatch
import app.tweakbox.patches.reddit.network.enableInterceptor
import app.tweakbox.patches.reddit.network.redditNetworkPatch
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.executeNamed
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private object RecoveryResources

/**
 * Shared internal setup for the recovery, profile filters, personal lists, profile tabs,
 * and detailed comments patches. Installs the interceptor flag, string resources, and
 * persisted query IDs once.
 */
internal val recoveryCorePatch = patch {
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch, redditNetworkPatch, redditImagesPatch)

    executeNamed("Profile and archive support") {
        enableInterceptor("recoveryInstalled")
        installQueryId(PersonalPostsFingerprint, "personalPostsQuery")
        installQueryId(PersonalCommentsFingerprint, "personalCommentsQuery")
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

internal val historyScreenPatch = patch {
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch)
    executeNamed("History screen") { wireHistoryPinnedScreen() }
}

/** Shared own-profile tab hooks used by personal lists and profile/Search tab customization. */
internal val profileTabsCorePatch = patch {
    extendWith("extensions/reddit.mpe")
    dependsOn(recoveryCorePatch, historyScreenPatch)

    executeNamed("Profile tabs") {
        installOwnProfileTabs()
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
