package app.template.patches.guardian.misc.nags

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_GUARDIAN
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val HIDE_MESSAGES_METHOD = "hevalHideMessages"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"

/** One build-time option: the MessageId names it hides. */
internal class NagCategory(
    val key: String,
    val title: String,
    val description: String,
    val default: Boolean,
    val names: List<String>,
)

// All 41 MessageId names of 6.244, each in one category or in [GUARDIAN_STOCK_MESSAGES]. A name the
// app adds later is in neither and stays stock.
internal val GUARDIAN_NAG_CATEGORIES = listOf(
    NagCategory(
        key = "onboarding",
        title = "Onboarding and welcome",
        description = "Hides the welcome screen, the homepage onboarding cards and the homepage customisation banners.",
        default = true,
        names = listOf(
            "WelcomeModalNewUser",
            "HomepageOnboardingCards",
            "HomepageCustomisationExistingUserBanner",
            "HomepageCustomisationEditionChangeBanner",
        ),
    ),
    NagCategory(
        key = "notificationPrompts",
        title = "Notification prompts",
        description = "Hides the prompts and cards that ask you to turn on notifications.",
        default = false,
        names = listOf(
            "NotificationOnboardingModal",
            "NotificationsBreakingNewsPrompt",
            "NotificationsSportsPrompt",
            "NotificationsEditorsPicksPrompt",
            "NotificationsOneNotToMissPrompt",
            "NotificationsEditorsPicksInlineCard",
            "NotificationsOneNotToMissInlineCard",
        ),
    ),
    NagCategory(
        key = "tooltips",
        title = "Tooltips and badges",
        description = "Hides the tooltips and the blue badges on new tabs.",
        default = true,
        names = listOf(
            "ListenToArticleFirstTooltip",
            "ListenToArticleSecondTooltip",
            "MyGChipOrderTooltip",
            "MyGEditTopicsTooltip",
            "MyGTopicsLatestTooltip",
            "MyGTopicsInlineTooltip",
            "MyGTabNudgeTooltip",
            "PodcastNudgeTooltip",
            "SwipeCarouselTooltip",
            "PuzzleTabNudgeTooltip",
            "PuzzleTabMaxiCrosswordTooltip",
            "MyGuardianFirstVisitBlueBadge",
            "PodcastFirstVisitBlueBadge",
            "PuzzlesFirstVisitBlueBadge",
        ),
    ),
    NagCategory(
        key = "cards",
        title = "Nudge cards",
        description = "Hides the cards that suggest features, teams to follow and feedback.",
        default = true,
        names = listOf(
            "FollowATeamInlineCard",
            "FollowFootballTeamsHomePrompt",
            "OfflineReadingInlineCard",
            "HomepageCustomisationBottomOfFrontCard",
            "MyGuardianMomentCard",
            "PodcastMomentCard",
            "PuzzlesMaxiCrosswordMomentCard",
            "CrosswordArchiveInlineCard",
            "UserFeedbackCard",
            "ReadStateCard",
            "MyGNotifiedAlsoFollowed",
        ),
    ),
    NagCategory(
        key = "promos",
        title = "Promo offers",
        description = "Hides the subscription promo offers and price-rise messages.",
        default = true,
        names = listOf("PromoOffer", "PriceRise"),
    ),
    NagCategory(
        key = "reviewRequest",
        title = "Play review request",
        description = "Skips the Google Play review request.",
        default = true,
        names = listOf("GooglePlayReviewFlow"),
    ),
)

// Left stock on purpose: LegacyPostContentOnboarding gates the home screen's legacy start-up tasks
// (consent follow-up, startup tasks, expired-subscription dialog), MyGTabVisits is a visit counter.
internal val GUARDIAN_STOCK_MESSAGES = listOf("LegacyPostContentOnboarding", "MyGTabVisits")

private val categoryOptions = GUARDIAN_NAG_CATEGORIES.associateWith { category ->
    booleanOption(
        key = category.key,
        default = category.default,
        title = category.title,
        description = category.description,
        required = true,
    )
}

private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

/**
 * The Guardian's in-app messages (welcome and onboarding, notification prompts, tooltips, nudge
 * cards, promo offers, the Play review request) all come from one messaging framework. The active
 * message set is computed in one place; the patch removes the chosen messages from that set right
 * before it is returned, after the app has applied its own priority rules, so a hidden message
 * still holds back what it would have held back. The notification prompts are kept by default so
 * users can still opt in; with every option off the patch changes nothing.
 */
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Hides onboarding screens, tooltips, nudge cards, promo offers and the review request.",
) {
    compatibleWith(COMPATIBILITY_GUARDIAN)

    categoryOptions.values.forEach { it() }

    execute {
        // The enum must exist; ids are matched through Enum.name(), so its fields may be renamed.
        classDefBy(MESSAGE_ID)

        val hidden = GUARDIAN_NAG_CATEGORIES.filter { categoryOptions.getValue(it).value == true }.flatMap { it.names }
        if (hidden.isEmpty()) return@execute

        // 1. Find the result list and its return: the one ArrayList the loop adds to, handed to an
        // Iterable -> set static whose result is returned.
        val activeMessages = ActiveMessagesFingerprint.method
        val insns = activeMessages.implementation!!.instructions.toList()
        val adds = insns.withIndex().filter { (_, insn) ->
            insn.opcode == Opcode.INVOKE_VIRTUAL && insn.methodRef()?.let {
                it.definingClass == ARRAY_LIST && it.name == "add" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
            } == true
        }
        val add = adds.singleOrNull()?.value as? FiveRegisterInstruction
            ?: throw PatchException("Disable nags: expected one ArrayList.add in the active messages, found ${adds.size}")
        val list = add.registerC
        val created = insns.any { insn ->
            insn.opcode == Opcode.NEW_INSTANCE && (insn as OneRegisterInstruction).registerA == list &&
                ((insn as ReferenceInstruction).reference as TypeReference).type == ARRAY_LIST
        }
        if (!created) throw PatchException("Disable nags: the active messages list (v$list) is not a new ArrayList")
        val returns = insns.indices.filter { i ->
            val call = insns[i]
            val result = insns.getOrNull(i + 1)
            val ret = insns.getOrNull(i + 2)
            call.opcode == Opcode.INVOKE_STATIC && (call as FiveRegisterInstruction).registerCount == 1 &&
                call.registerC == list &&
                call.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/Iterable;") &&
                result?.opcode == Opcode.MOVE_RESULT_OBJECT && ret?.opcode == Opcode.RETURN_OBJECT &&
                (result as OneRegisterInstruction).registerA == (ret as OneRegisterInstruction).registerA
        }
        val returnAt = returns.singleOrNull()
            ?: throw PatchException("Disable nags: expected one return of the active messages list, found ${returns.size}")

        // 2. A static helper in the same class removes every message whose name is in the hidden
        // list (",Name1,Name2,": the delimited name is looked up with String.contains).
        val owner = ActiveMessagesFingerprint.classDef
        if (owner.methods.any { it.name == HIDE_MESSAGES_METHOD }) {
            throw PatchException("Disable nags: ${owner.type} already has $HIDE_MESSAGES_METHOD")
        }
        val hiddenNames = hidden.joinToString(separator = ",", prefix = ",", postfix = ",")
        val helper = ImmutableMethod(
            owner.type,
            HIDE_MESSAGES_METHOD,
            listOf(ImmutableMethodParameter(ARRAY_LIST, null, null)),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructionsWithLabelsChecked(
                0,
                """
                    invoke-virtual {p0}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;
                    move-result-object v0
                    :next
                    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
                    move-result v1
                    if-eqz v1, :done
                    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                    move-result-object v1
                    check-cast v1, Ljava/lang/Enum;
                    invoke-virtual {v1}, Ljava/lang/Enum;->name()Ljava/lang/String;
                    move-result-object v1
                    const-string v2, ","
                    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v1
                    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v1
                    const-string v2, "$hiddenNames"
                    invoke-virtual {v2, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v1
                    if-eqz v1, :next
                    invoke-interface {v0}, Ljava/util/Iterator;->remove()V
                    goto :next
                    :done
                    return-void
                """,
            )
        }
        owner.methods.add(helper)

        // 3. Call it on the list right before the return converts it; branches to the return
        // run the call too. The range form takes the list register whatever its number.
        activeMessages.addInstructionsAtControlFlowLabelChecked(
            returnAt,
            "invoke-static/range {v$list .. v$list}, ${owner.type}->$HIDE_MESSAGES_METHOD($ARRAY_LIST)V",
        )
    }
}
