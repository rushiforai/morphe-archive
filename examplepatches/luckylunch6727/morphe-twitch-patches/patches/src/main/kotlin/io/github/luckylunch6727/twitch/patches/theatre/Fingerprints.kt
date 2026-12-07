package io.github.luckylunch6727.twitch.patches.theatre

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * `TheatreViewState.toString()`. The class holds the state the theatre (player screen) is rendered from.
 * The boolean read right after the first string is `isPortrait`.
 */
internal object TheatreViewStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("TheatreViewState(isPortrait="),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            location = MatchAfterImmediately(),
        ),
    ),
)

/**
 * `TheatreChatViewModel.toString()`. The class holds how chat is shown in the theatre.
 */
internal object TheatreChatViewModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("TheatreChatViewModel(landscapeChatModePreference="),
    ),
)

/**
 * Render method of the theatre view delegate. It applies the portrait and landscape constraint sets,
 * moves the chat guideline and shows or hides the chat containers.
 */
internal object TheatreRenderFingerprint : Fingerprint(
    returnType = "V",
    parameters = { listOf(TheatreViewStateToStringFingerprint.originalClassDef.type) },
    filters = listOf(
        resourceLiteral(ResourceType.ID, "one_chat_message_input_view_container"),
        resourceLiteral(ResourceType.ID, "one_chat_overlay_container"),
        resourceLiteral(ResourceType.ID, "player_pane"),
    ),
)

/**
 * Render method of the player overlay. It sets the icon of the landscape chat mode button
 * (`hide_chat`, `show_one_chat` or `show_column_chat`) and then its click listener.
 */
internal object PlayerOverlayChatModeButtonFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "hide_chat"),
        methodCall(
            definingClass = "Landroid/widget/ImageView;",
            name = "setImageDrawable",
            location = MatchAfterWithin(40),
        ),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setOnClickListener",
            location = MatchAfterWithin(15),
        ),
    ),
)

/**
 * `RNTheatreRouteDecisionKt.rnTheatreRouteDecision()`. Decides if a stream opens in the React Native
 * theatre (`Route`) or in the native theatre (any `Refuse...` value). Both the RN feed and the
 * native launcher ask this function. The class and method names are not obfuscated.
 */
internal object RNTheatreRouteDecisionFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/feature/discovery/feed/rn/theatre/RNTheatreRouteDecisionKt;",
    name = "rnTheatreRouteDecision",
    returnType = "Ltv/twitch/android/feature/discovery/feed/rn/theatre/RNTheatreRouteDecision;",
)

private const val THEATRE_FRAGMENT_CLASS ="Ltv/twitch/android/feature/theatre/TheatreModeFragment;"

/** `TheatreModeFragment.onViewCreated()`. The class and method names are not obfuscated. */
internal object TheatreFragmentOnViewCreatedFingerprint : Fingerprint(
    definingClass = THEATRE_FRAGMENT_CLASS,
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

/** `TheatreModeFragment.onDestroyView()`. */
internal object TheatreFragmentOnDestroyViewFingerprint : Fingerprint(
    definingClass = THEATRE_FRAGMENT_CLASS,
    name = "onDestroyView",
    returnType = "V",
    parameters = listOf(),
)
