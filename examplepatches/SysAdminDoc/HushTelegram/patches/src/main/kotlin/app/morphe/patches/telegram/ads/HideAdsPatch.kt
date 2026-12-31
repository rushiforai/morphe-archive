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
import app.morphe.patches.telegram.misc.extension.requireLocals
import app.morphe.patches.telegram.misc.extension.returnEarlyWhen
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.util.names.addInstructionsWithLabels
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
 *
 * Plus Messenger also shows ads of its own from Google's ad SDK, which Telegram's builds don't
 * carry. With channels answering as ones with no sponsored message, Plus put its own native ad in
 * the slot at a channel's end instead (#187). [hidePlusAds] keeps those from being asked for.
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

        hidePlusAds().forEach { (ad, why) -> patchLog.warning("$PATCH: $why. Plus Messenger's ${ad.what} can still show.") }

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

/** Every ad unit Plus Messenger asks Google's ad SDK for starts with its publisher id. */
internal const val PLUS_AD_UNITS = "ca-app-pub-6698320528297151/"

/** What every ad load from Google's ad SDK is handed. Telegram's own builds have no such class. */
internal const val AD_REQUEST = "Lcom/google/android/gms/ads/AdRequest;"

/** The word Plus's banner logs when one comes back empty, right before it gives the space back. */
internal const val PLUS_BANNER_FAILED = "onAdFailedToLoad"

private const val FRAME_LAYOUT = "Landroid/widget/FrameLayout;"
private const val CREATE_VIEW_SHAPE = "(Landroid/content/Context;)Landroid/view/View;"

/** The kinds of ad Plus Messenger loads itself, each covered on its own. */
internal enum class PlusAd(val what: String) {
    BANNER("banner ads"),
    NATIVE("native ads in chats"),
    CHAT_LIST("ad in the chat list"),
    SETTINGS_SPACE("banner space on its settings pages"),
}

/**
 * Keeps Plus Messenger's own ads from being asked for. Telegram's builds have no ad SDK, so they
 * have nothing here to change and nothing to warn about.
 *
 * Plus loads every ad itself, each from a method that builds an `AdRequest` for one of its own ad
 * units, so the methods that do are found by what they build and by the publisher id in front of
 * the unit, never by their renamed names. Each starts by asking the extension, and while the switch
 * is on none of them asks Google for anything:
 *
 * - the banner loader, used at the top of the chat list, a chat and Plus's settings pages, takes
 *   the path Plus takes when a banner comes back empty: it hides the banner's box and tells the
 *   screen that asked, which gives back the space the screen kept for it;
 * - the native ad loader, used at a channel's end and between its posts, answers as one that
 *   started nothing, so no row is added;
 * - the chat list's own native ad loader returns at once, which leaves its row empty, as with no
 *   ad to show;
 * - the two settings pages that keep a strip at the top for a banner skip it, the way they do when
 *   Plus doesn't show one.
 *
 * Only the loading is skipped. Nothing here reads, sets or answers Plus's ad-free purchase, its
 * Premium check or the reward for watching an ad, and the ad a user asks to watch for that reward
 * stays as it is.
 *
 * Found by reading Plus 13.4.3.0 (22790) on 2026-12-28 after #187: with Telegram's sponsored
 * message answered as none, Plus filled that slot at a channel's end with its own native ad.
 *
 * @return each kind of Plus ad this build keeps, with why; empty when every one is covered or the
 *         app has none
 */
private fun BytecodePatchContext.hidePlusAds(): Map<PlusAd, String> {
    val loaders = classDefsMentioning(Mention.type(AD_REQUEST)).flatMap { it.methods }.filter { method ->
        method.code().any { it.opcode == Opcode.NEW_INSTANCE && it.ref() == AD_REQUEST }
    }
    if (loaders.isEmpty()) return emptyMap()
    val units = mutableMapOf<String, Boolean>()
    fun unitGetter(call: MethodReference): Boolean = units.getOrPut(call.toString()) {
        classDefByOrNull(call.definingClass)?.methods?.singleOrNull { it.sameShape(call) }?.code()?.any { it.loadsPlusUnit() } == true
    }
    // Plus's own loads name one of its units, straight or through the method that picks one. A
    // merged class that switches between several jobs is left whole.
    val own = loaders.filter { method ->
        method.code().none { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH } &&
            method.code().any { instruction ->
                instruction.loadsPlusUnit() || (instruction.opcode == Opcode.INVOKE_STATIC &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let { call ->
                        call.returnType == "Ljava/lang/String;" && call.parameterTypes.map(CharSequence::toString) == listOf("I") && unitGetter(call)
                    })
            }
    }
    if (own.isEmpty()) return emptyMap()
    val missing = mutableMapOf<PlusAd, String>()
    fun instance(method: Method) = !AccessFlags.STATIC.isSet(method.accessFlags)

    val banner = own.filter { instance(it) && it.returnType == "V" && it.params() == listOf("Ljava/lang/String;") }.singleOrNull()
    if (banner == null) {
        missing[PlusAd.BANNER] = "no single method of Plus's loads a banner for an ad unit"
        missing[PlusAd.SETTINGS_SPACE] = missing.getValue(PlusAd.BANNER)
    } else {
        skipPlusBanners(banner)?.let { missing[PlusAd.BANNER] = it }
        skipPlusBannerSpace(banner)?.let { missing[PlusAd.SETTINGS_SPACE] = it }
    }

    val native = own.filter {
        it.returnType == "Z" && it.params().size == 3 && it.params()[0] == "Landroid/content/Context;" && it.params()[1] == "Z"
    }.singleOrNull()
    if (native == null) missing[PlusAd.NATIVE] = "no single method of Plus's loads a native ad for a chat"
    else tgMutableClassDefBy(native.definingClass).methods.single { it.sameShape(native) }
        .returnEarlyWhen(PATCH, "$ADS->skipPlusNativeAd()Z", "const/4 v0, 0x0\nreturn v0")

    val chatList = own.filter { instance(it) && it.returnType == "V" && it.params().isEmpty() }.singleOrNull()
    if (chatList == null) missing[PlusAd.CHAT_LIST] = "no single method of Plus's loads the chat list's native ad"
    else tgMutableClassDefBy(chatList.definingClass).methods.single { it.sameShape(chatList) }
        .returnEarlyWhen(PATCH, "$ADS->skipPlusNativeAd()Z", "return-void")
    return missing
}

/**
 * Puts a question to the extension at the start of Plus's banner loader. On true it does what the
 * banner's own failure listener does with an empty answer, before any ad view exists or a retry is
 * queued: hides the banner's box and calls the failure method of the screen's listener, which in a
 * chat removes the box and gives back the space kept for it.
 *
 * @return why the loader couldn't be hooked, with nothing changed, or null once it has been
 */
private fun BytecodePatchContext.skipPlusBanners(loader: Method): String? {
    val owner = loader.definingClass
    val box = loader.code().mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .filter { it.definingClass == owner && it.type == FRAME_LAYOUT }.map { it.toString() }.distinct().singleOrNull()
        ?: return "Plus's banner loader doesn't fill one box of its own"
    // The banner's failure listener reads the box, hides it and then tells the screen's listener.
    val told = classDefsMentioning(Mention.string(PLUS_BANNER_FAILED)).flatMap { it.methods }.filter { method ->
        method.code().any { it.opcode == Opcode.CONST_STRING && it.ref() == PLUS_BANNER_FAILED } &&
            method.code().any { it.opcode == Opcode.IGET_OBJECT && it.ref() == box }
    }.flatMap { method ->
        val code = method.code()
        code.indices.mapNotNull { i ->
            val read = code[i].takeIf { it.opcode == Opcode.IGET_OBJECT } ?: return@mapNotNull null
            val field = (read as ReferenceInstruction).reference as FieldReference
            if (field.definingClass != owner || field.type == FRAME_LAYOUT) return@mapNotNull null
            val register = (read as TwoRegisterInstruction).registerA
            var next = i + 1
            val test = code.getOrNull(next)
            if ((test?.opcode == Opcode.IF_EQZ || test?.opcode == Opcode.IF_NEZ) && (test as OneRegisterInstruction).registerA == register) next++
            val call = code.getOrNull(next)?.takeIf { it.opcode == Opcode.INVOKE_INTERFACE } as? FiveRegisterInstruction
                ?: return@mapNotNull null
            val failed = (call as ReferenceInstruction).reference as MethodReference
            if (call.registerCount != 1 || call.registerC != register || failed.definingClass != field.type ||
                failed.parameterTypes.isNotEmpty() || failed.returnType != "V"
            ) return@mapNotNull null
            field.toString() to failed.toString()
        }
    }.distinct().singleOrNull() ?: return "Plus's banner has no one failure listener that tells its screen"
    val method = tgMutableClassDefBy(owner).methods.single { it.sameShape(loader) }
    val self = method.implementation!!.registerCount - 2
    if (self > 15) return "Plus's banner loader is out of an instance field read's reach"
    method.requireLocals(PATCH, 2)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $ADS->skipPlusBanner()Z
            move-result v0
            if-eqz v0, :hush_keep
            iget-object v0, p0, $box
            if-eqz v0, :hush_hidden
            const/16 v1, 0x8
            invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
            :hush_hidden
            iget-object v0, p0, ${told.first}
            if-eqz v0, :hush_told
            invoke-interface {v0}, ${told.second}
            :hush_told
            return-void
        """,
        ExternalLabel("hush_keep", method.getInstruction(0)),
    )
    return null
}

/**
 * Plus's settings pages keep a strip at the top of their list for a banner, which an empty banner
 * would leave blank. Each page's `createView` decides on one test whether to keep the strip and
 * start the banner; that test is put to the extension first, and on true the page takes the way it
 * takes when Plus shows no banner. Only the page's own copy of the answer changes.
 *
 * @return why the pages couldn't be covered, with none of them changed, or null once all were
 */
private fun BytecodePatchContext.skipPlusBannerSpace(loader: Method): String? {
    val owner = loader.definingClass
    val setup = classDefByOrNull(owner)?.methods?.filter { method ->
        method.params().contains(FRAME_LAYOUT) && method.code().any { it.ref() == loader.descriptor() }
    }?.singleOrNull()?.descriptor() ?: return "Plus's banner has no one setup for a box"
    val pages = classDefsMentioning(Mention.type(owner)).flatMap { it.methods }.filter { method ->
        method.name == "createView" && method.shape() == CREATE_VIEW_SHAPE && method.code().any { it.ref() == setup }
    }
    if (pages.isEmpty()) return "no settings page of Plus's starts a banner"
    val gates = pages.map { page ->
        val method = tgMutableClassDefBy(page.definingClass).methods.single { it.sameShape(page) }
        val code = method.instructions.toList()
        val start = code.indexOfFirst { it.ref() == setup }
        // The nearest test above the banner that jumps past it, on a switch the page just read.
        val test = code.indices.filter { it < start && code[it].opcode == Opcode.IF_EQZ }
            .lastOrNull { (code[it] as BuilderOffsetInstruction).target.location.index > start }
            ?: return "${page.definingClass}'s page starts its banner with no test that skips it"
        val register = (code[test] as OneRegisterInstruction).registerA
        val read = (test - 1 downTo maxOf(0, test - 4)).firstOrNull { i ->
            code[i].opcode.setsRegister() && (code[i] as? OneRegisterInstruction)?.registerA == register
        }
        if (read == null || code[read].opcode !in BOOLEAN_READS) {
            return "${page.definingClass}'s page doesn't decide on its banner from a switch it reads"
        }
        Triple(method, test, register)
    }
    for ((method, test, register) in gates) {
        val answer = method.freeLocalsAt(PATCH, test, 1, highest = 255).single()
        method.addInstructionsAtControlFlowLabel(
            test,
            """
                invoke-static {}, $ADS->skipPlusBanner()Z
                move-result v$answer
                if-eqz v$answer, :hush_keep
                const/16 v$register, 0x0
            """,
            ExternalLabel("hush_keep", method.getInstruction(test)),
        )
    }
    return null
}

private val BOOLEAN_READS = setOf(Opcode.IGET_BOOLEAN, Opcode.SGET_BOOLEAN)

private fun Method.code(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()
private fun Method.params() = parameterTypes.map(CharSequence::toString)
private fun Method.shape() = params().joinToString("", "(", ")") + returnType
private fun Method.descriptor() = "$definingClass->$name${shape()}"
private fun Method.sameShape(call: MethodReference) =
    name == call.name && returnType == call.returnType && params() == call.parameterTypes.map(CharSequence::toString)
private fun Instruction.ref(): String? = (this as? ReferenceInstruction)?.reference?.toString()
private fun Instruction.loadsPlusUnit() = (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
    ((this as ReferenceInstruction).reference as StringReference).string.startsWith(PLUS_AD_UNITS)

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
