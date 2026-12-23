/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.handleTargets
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.returnEarlyWhen
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origString
import app.morphe.util.names.tgFingerprint
import app.morphe.util.names.tgMutableClassDefBy

private const val PATCH = "Hide ads"

private const val ADS = "$EXTENSION_PACKAGE/ads/Ads;"

/** The request for a channel's sponsored messages. TL classes keep their names in every build. */
internal const val GET_SPONSORED_MESSAGES = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getSponsoredMessages;"

internal const val MESSAGES_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"

/**
 * The messages controller's `getSponsoredMessages(long)`: answers a chat's cached sponsored
 * messages, and asks the server for them when it has none. Found by what it builds and answers,
 * both kept names, rather than by its own name.
 */
internal val GetSponsoredMessagesFingerprint by tgFingerprint {
    Fingerprint(
        definingClass = type(MESSAGES_CONTROLLER),
        returnType = type("Lorg/telegram/messenger/MessagesController\$SponsoredMessagesInfo;"),
        parameters = listOf("J"),
        filters = listOf(newInstance(GET_SPONSORED_MESSAGES)),
    )
}

/** `VideoAds.load()`: the video player's own sponsored messages request. */
internal object VideoAdsLoadFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/messenger/video/VideoAds;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(newInstance(GET_SPONSORED_MESSAGES)),
)

/** Global search's request for the sponsored accounts it puts above the results. */
internal const val GET_SPONSORED_PEERS = "Lorg/telegram/tgnet/TLRPC\$TL_contacts_getSponsoredPeers;"

/**
 * Global search's `(int, String)` query method. For a query of four or more characters it asks
 * for sponsored accounts, unless you have Premium and turned ads off. Its class is renamed in every
 * build, so it's found by the request it builds.
 */
internal object SearchSponsoredPeersFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;"),
    filters = listOf(newInstance(GET_SPONSORED_PEERS)),
)

internal const val SPONSORED_PEER = "Lorg/telegram/tgnet/TLRPC\$TL_sponsoredPeer;"

/**
 * The search row's `setAd`, which only stores the sponsored account the row shows, null on an
 * ordinary result. The row's class is renamed in every build, but a view's setters aren't.
 */
internal object SearchRowSetAdFingerprint : Fingerprint(
    name = "setAd",
    returnType = "V",
    parameters = listOf(SPONSORED_PEER),
)

private const val AD_WORD = "Lorg/telegram/messenger/R\$string;->SearchAd:I"
private const val TELEGRAM_STRING = "Lorg/telegram/messenger/LocaleController;->getString(I)Ljava/lang/String;"
private const val NODE_INFO = "Landroid/view/accessibility/AccessibilityNodeInfo;"

/**
 * Keeps Telegram from asking for sponsored messages.
 *
 * Each request asks the extension first, and while the switch is on none of them goes out: a
 * channel answers as one with no sponsored messages, the video player as one with no ad, and
 * global search takes the way past its request that Telegram keeps for Premium users with ads
 * turned off. With nothing fetched, nothing is drawn, marked as seen or reported as clicked. The
 * places stand alone, so a build that moved one still has the others covered and the patch log
 * names the one it went without. Each successful hook also sets its own build flag, so settings
 * and diagnostic reports show which targets remain covered.
 *
 * Found by reading 12.10.6 (2026-09-30): both channel and player methods build
 * `TL_messages_getSponsoredMessages`, and nothing else in the app does. Search ads followed on
 * 2026-10-01, after a signed-in phone showed an Ad row above the results for "news" and "music"
 * and Telegram's own request log showed `contacts.getSponsoredPeers` and then
 * `messages.viewSponsoredMessage` going out for it.
 *
 * With the switch off that row is back, and Telegram draws its Ad badge without putting it in the
 * row's text for a screen reader, so TalkBack read it as an ordinary result (S22, 2026-10-30).
 * [nameSearchAds] has the row say it. A build that can't have that keeps the three requests.
 */
@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = PATCH,
    description = "Removes sponsored messages in channels, sponsored accounts in search and ads in Telegram's video " +
        "player, so you see fewer ads. On by default. Turn it off in HushTelegram settings > Ads.",
    default = true,
) {
    category("Ads")
    dependsOn(settingsPatch, telegramExtensionPatch)
    compatibleWith(*AppCompatibilities.telegram())

    execute {
        requireStatusMethod("hideAds")
        requireStatusMethod("channelAds")
        requireStatusMethod("videoAds")
        requireStatusMethod("searchAds")

        handleTargets(PATCH, "sponsored message requests", AdRequest.entries) { request ->
            when (request) {
                AdRequest.CHANNEL -> GetSponsoredMessagesFingerprint.methodOrNull.let { method ->
                    if (method == null) "no method of the messages controller builds $GET_SPONSORED_MESSAGES for a chat"
                    else {
                        method.returnEarlyWhen(PATCH, "$ADS->skipSponsoredMessages()Z", "const/4 v0, 0x0\nreturn-object v0")
                        enableCapability("channelAds")
                        null
                    }
                }
                AdRequest.VIDEO -> VideoAdsLoadFingerprint.methodOrNull.let { method ->
                    if (method == null) "VideoAds has no load() that builds $GET_SPONSORED_MESSAGES"
                    else {
                        method.returnEarlyWhen(PATCH, "$ADS->skipVideoAds()Z", "return-void")
                        enableCapability("videoAds")
                        null
                    }
                }
                AdRequest.SEARCH -> SearchSponsoredPeersFingerprint.methodOrNull.let { method ->
                    if (method == null) "no search method builds $GET_SPONSORED_PEERS"
                    else method.skipSearchAdsWhen("$ADS->skipSearchAds()Z").also { missing ->
                        if (missing == null) enableCapability("searchAds")
                    }
                }
            }
        }

        nameSearchAds()?.let { patchLog.warning("$PATCH: $it. A screen reader won't say that a sponsored search row is an ad.") }

        enableStatus("hideAds")
    }
}

/**
 * Passes the text a search row gives a screen reader through the extension, together with the
 * sponsored account the row shows, right before the row hands it over.
 *
 * @return why this build can't have it, with nothing changed, or null once it does
 */
private fun BytecodePatchContext.nameSearchAds(): String? {
    val setAd = SearchRowSetAdFingerprint.methodOrNull ?: return "no row has a setAd for a sponsored account"
    val ad = setAd.instructions.mapNotNull { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { instruction.opcode == Opcode.IPUT_OBJECT && it.type == SPONSORED_PEER && it.definingClass == setAd.definingClass }
    }.singleOrNull() ?: return "the search row's setAd doesn't store the sponsored account in one field of its own"
    val describe = tgMutableClassDefBy(setAd.definingClass).methods.singleOrNull {
        it.name == "onInitializeAccessibilityNodeInfo" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(NODE_INFO)
    } ?: return "the search row doesn't describe itself to a screen reader"
    val handOver = describe.instructions.withIndex().filter { (_, it) ->
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == "$NODE_INFO->setText(Ljava/lang/CharSequence;)V"
    }.singleOrNull() ?: return "the search row doesn't hand a screen reader its text in one place"
    val call = handOver.value as? FiveRegisterInstruction ?: return "the search row hands over its text from a register out of reach"
    val row = describe.implementation!!.registerCount - 2
    if (row > 15) return "the search row is out of an instance field read's reach"
    return try {
        requireReachable(AD_WORD, static = true)
        requireReachable(TELEGRAM_STRING, static = true)
        val sponsored = describe.freeLocalsAt(PATCH, handOver.index, 1).single()
        writeStub(ADS, "adWord", 1, """
            sget v0, $AD_WORD
            invoke-static {v0}, $TELEGRAM_STRING
            move-result-object v0
            return-object v0
        """)
        describe.addInstructionsAtControlFlowLabel(
            handOver.index,
            """
                iget-object v$sponsored, v$row, $ad
                invoke-static {v${call.registerD}, v$sponsored}, $ADS->rowText(Ljava/lang/CharSequence;Ljava/lang/Object;)Ljava/lang/CharSequence;
                move-result-object v${call.registerD}
            """,
        )
        null
    } catch (e: PatchException) {
        e.message
    }
}

/** The places Telegram asks for sponsored messages. */
private enum class AdRequest { CHANNEL, VIDEO, SEARCH }

/**
 * Puts [hook] in front of the `new-instance` of `contacts.getSponsoredPeers`. Right above it sits
 * the way a Premium user with ads turned off takes past the request: up to 13.3 a `goto` Telegram
 * only branches around, from 13.4 the test itself, which jumps past the request and falls into it.
 * On true the hook jumps to that `goto`, or where that test jumps, so search skips the request
 * exactly as Telegram does for them. The code goes in under the instruction's own label, so both
 * ways that led to the request now reach the hook first.
 *
 * @return why the method couldn't be hooked, or null once it has been
 */
private fun MutableMethod.skipSearchAdsWhen(hook: String): String? {
    val request = indexOfFirstInstruction {
        opcode == Opcode.NEW_INSTANCE && (this as ReferenceInstruction).reference.origString() == GET_SPONSORED_PEERS
    }
    if (request < 1) return "search builds $GET_SPONSORED_PEERS first thing, with no way past it"
    val send = indexOfFirstInstruction(request) {
        opcode == Opcode.INVOKE_VIRTUAL &&
            ((this as ReferenceInstruction).reference as? MethodReference)?.let {
                it.origDefiningClass == "Lorg/telegram/tgnet/ConnectionsManager;" && it.origName == "sendRequest"
            } == true
    }
    val skip = request - 1
    val flow = ControlFlow.of(this)
    val above = getInstruction(skip).opcode
    val past = when (above) {
        in GOTOS -> flow.normal[skip].singleOrNull()
        Opcode.IF_NEZ, Opcode.IF_EQZ -> flow.normal[skip].filter { it != request }.singleOrNull()
        else -> null
    }
    if (send < 0 || past == null || past <= send) {
        return "search builds $GET_SPONSORED_PEERS without Telegram's own way past the request just above it"
    }
    // Back into a test would only fall into the request again.
    val landing = if (above in GOTOS) skip else past
    val answer = freeLocalsAt(PATCH, request, 1, targets = listOf(landing), highest = 255).single()
    addInstructionsAtControlFlowLabel(
        request,
        """
            invoke-static {}, $hook
            move-result v$answer
            if-nez v$answer, :hush_skip
        """,
        ExternalLabel("hush_skip", getInstruction(landing)),
    )
    return null
}

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
