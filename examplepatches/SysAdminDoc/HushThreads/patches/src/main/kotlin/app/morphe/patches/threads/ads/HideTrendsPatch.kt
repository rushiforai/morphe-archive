/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * The trends ticker's repository and the welcome card's use case as the places to stop them are the
 * anchors KazeXor Patches found (GPL-3.0, see NOTICE). No code from it is used.
 */
package app.morphe.patches.threads.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.download.postModel
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.freeLocalsAt
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide trends and promo cards"
private const val FEED_TRENDS = "$EXTENSION_PACKAGE/ads/FeedTrends;"

/** The trends ticker's repository, a name Threads keeps. */
private const val TRENDS_TICKER_REPOSITORY = "Lcom/instagram/barcelona/feed/trends/CommunityTrendsTickerRepository;"

/** The coroutine the ticker's fetch launches, which only the fetch makes. */
private const val TRENDS_TICKER_FETCH = "Lcom/instagram/barcelona/feed/trends/CommunityTrendsTickerRepository\$fetch\$1;"

/** The feed's welcome card use case and the repository it asks for the card, names Threads keeps. */
private const val WELCOME_CARD_USE_CASE = "Lcom/instagram/barcelona/feed/viewmodel/WelcomeCardUseCase;"
private const val WELCOME_CARD_REPOSITORY = "Lcom/instagram/barcelona/feed/welcomecard/WelcomeCardNuxRepository;"

/** Threads' interface for asking a server switch, whose boolean question the ticker's fetch asks. */
private const val MOBILE_CONFIG = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"

/** The feed unit types of the trending topic cards Threads puts between posts. */
private val TREND_UNIT_TYPES = listOf("TRENDING_TOPICS", "TRENDING_TOPICS_INSPIRATION")

/**
 * Takes the trends ticker, the welcome card and the trending topic cards out of the feed.
 *
 * The ticker across the top of For you comes from a query of its own, apart from the feed's pages:
 * its repository's fetch asks a server switch first, and when the switch is off Threads posts an
 * empty ticker and stops. The fetch hands that answer to the extension right where Threads branches
 * on it, so with Hide trends on the fetch takes Threads' own way for a switched off ticker. The
 * fetch is the one method making its coroutine, and the switch its one boolean server question.
 *
 * The welcome card at the top of the feed comes from its use case, which asks the welcome card
 * repository for it and then answers Unit. The use case asks the extension right before that call,
 * and with the switch on goes straight to its Unit answer, so the card is never fetched.
 *
 * Trending topic cards between posts are feed items of their own unit types, TRENDING_TOPICS and
 * TRENDING_TOPICS_INSPIRATION, which the feed filter [feedPageFilterPatch] hands to FeedAds: the
 * trends rule drops them by name, through the unit type read [feedUnitTypePatch] writes.
 *
 * Found by reading 459 (2026-12-18).
 */
@Suppress("unused")
val hideTrendsPatch = patch(
    name = "Hide trends and promo cards",
    description = "Takes the trends ticker and the welcome card off the top of For you, and the trending topic cards out" +
        " of your feed. Starts off. Turn it on in HushThreads settings > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    dependsOn(feedPageFilterPatch)
    dependsOn(feedUnitTypePatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideTrends")
        // Everything is found and checked before the first change, so a refusal leaves Threads as it was.
        val post = postModel(PATCH).type
        val item = FeedPageMergeFingerprint.method.itemMediaGetter(post).definingClass
        val enum = feedUnitTypeField(item).substringAfterLast(':')
        val missing = TREND_UNIT_TYPES - feedUnitTypeNames(enum)
        if (missing.isNotEmpty()) throw PatchException("$PATCH: the feed unit type $enum has no ${missing.joinToString(" or ")}")
        val ticker = tickerSwitch()
        val welcome = welcomeCardCall()

        mutableClassDefBy(ticker.method.definingClass).findMutableMethodOf(ticker.method).addInstructionsAtControlFlowLabel(
            ticker.branch,
            """
                invoke-static/range { v${ticker.answer} .. v${ticker.answer} }, $FEED_TRENDS->ticker(I)Z
                move-result v${ticker.answer}
            """,
        )
        val useCase = mutableClassDefBy(welcome.method.definingClass).findMutableMethodOf(welcome.method)
        useCase.addInstructions(
            welcome.call,
            """
                invoke-static {}, $FEED_TRENDS->welcomeCard()Z
                move-result v${welcome.free}
                if-eqz v${welcome.free}, :skip
            """,
            ExternalLabel("skip", useCase.getInstruction(welcome.done)),
        )
        enableStatus("hideTrends")
    }
}

/** The ticker's fetch, the branch on its server switch's answer, and the register holding the answer. */
private class TickerSwitch(val method: Method, val branch: Int, val answer: Int)

/** The welcome card use case, its call to the repository, its Unit answer and a register to borrow. */
private class WelcomeCardCall(val method: Method, val call: Int, val done: Int, val free: Int)

/**
 * The ticker's fetch: the one method of the repository that makes the fetch coroutine. It asks one
 * boolean server switch, keeps the answer and branches on it straight away.
 */
private fun tickerSwitch(): TickerSwitch {
    val repository = classDefByOrNull(TRENDS_TICKER_REPOSITORY)
        ?: throw PatchException("$PATCH: Threads carries no $TRENDS_TICKER_REPOSITORY")
    val fetch = repository.methods.filter { method ->
        method.body().any { it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == TRENDS_TICKER_FETCH }
    }.singleOrPatchException("$PATCH: the trends ticker's fetch, the method making $TRENDS_TICKER_FETCH")
    val body = fetch.body()
    val ask = body.indices.filter { body[it].asksTheServer() }
        .singleOrPatchException("$PATCH: the ticker fetch's question to its server switch")
    val result = body.getOrNull(ask + 1)
    if (result?.opcode != Opcode.MOVE_RESULT) {
        throw PatchException("$PATCH: the ticker's fetch doesn't keep its server switch's answer")
    }
    val answer = (result as OneRegisterInstruction).registerA
    val branch = body.getOrNull(ask + 2)
    if (branch == null || branch.opcode !in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ) ||
        (branch as OneRegisterInstruction).registerA != answer || answer > 255
    ) {
        throw PatchException("$PATCH: the ticker's fetch doesn't branch on its server switch right after asking")
    }
    return TickerSwitch(fetch, ask + 2, answer)
}

/**
 * The welcome card use case's one call to the repository, the Unit it answers once the call is
 * done, and a local that call and that answer leave free. Nothing may branch onto the call, or the
 * question in front of it could be skipped.
 */
private fun welcomeCardCall(): WelcomeCardCall {
    val useCase = classDefByOrNull(WELCOME_CARD_USE_CASE) ?: throw PatchException("$PATCH: Threads carries no $WELCOME_CARD_USE_CASE")
    val (method, call) = useCase.methods.flatMap { method ->
        method.body().withIndex().filter { it.value.callsTheWelcomeCardRepository() }.map { method to it.index }
    }.singleOrPatchException("$PATCH: the welcome card use case's call to $WELCOME_CARD_REPOSITORY")
    val body = method.body()
    val done = (call + 1 until body.size).firstOrNull { body[it].readsUnit() && body.getOrNull(it + 1)?.opcode == Opcode.RETURN_OBJECT }
        ?: throw PatchException("$PATCH: the welcome card use case doesn't answer Unit after asking for the card")
    val flow = ControlFlow.of(method)
    if (body.indices.any { from -> call in flow.normal[from] && from != call - 1 }) {
        throw PatchException("$PATCH: something in the welcome card use case jumps onto its call to the repository")
    }
    val free = method.freeLocalsAt(PATCH, call, 1, targets = listOf(done), highest = 255).first()
    return WelcomeCardCall(method, call, done, free)
}

/** A call asking a boolean server switch by its long key. */
private fun Instruction.asksTheServer(): Boolean {
    val called = getReference<MethodReference>() ?: return false
    return called.definingClass == MOBILE_CONFIG && called.returnType == "Z" &&
        called.parameterTypes.map { it.toString() } == listOf("J")
}

private fun Instruction.callsTheWelcomeCardRepository(): Boolean {
    val called = getReference<MethodReference>() ?: return false
    return opcode == Opcode.INVOKE_VIRTUAL && called.definingClass == WELCOME_CARD_REPOSITORY &&
        called.returnType == "Ljava/lang/Object;" && called.parameterTypes.size == 1
}

private fun Instruction.readsUnit(): Boolean {
    if (opcode != Opcode.SGET_OBJECT) return false
    val field = getReference<FieldReference>() ?: return false
    return field.definingClass == "Lkotlin/Unit;" && field.name == "INSTANCE"
}

private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
