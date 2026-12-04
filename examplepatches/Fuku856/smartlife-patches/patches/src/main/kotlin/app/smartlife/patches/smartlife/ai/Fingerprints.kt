package app.smartlife.patches.smartlife.ai

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * The "is the AI assistant enabled" check. It reads the is_ai_assistant_support flag and logs
 * "enableAssistant, is_ai_assistant_support: ..." under the AI_LOG tag, then returns the result.
 * Matched by its log strings, which survive obfuscation.
 *
 * This can match more than one method: 7.12.0 has a single usk.c() that
 * AIAssistantEnableServiceImpl.B2() calls, but in 7.12.6 R8 inlined it into
 * AIAssistantEnableServiceImpl.o0() (used by the AI bar and most entry points) while also keeping
 * a copy as xdh.g(). Callers must patch every match (matchAll), not just the first.
 */
internal object AiEnableCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf(
        "is_ai_assistant_support",
        "enableAssistant, is_ai_assistant_support: ",
        "AI_LOG",
    ),
)

/** AI service implementation; its name is kept because module_app.json registers it by name. */
internal const val AI_ASSISTANT_ENABLE_SERVICE_IMPL =
    "Lcom/thingclips/smart/ai/aiassistant/AIAssistantEnableServiceImpl;"

/**
 * The "show the AI Plus badge" check behind the home_menu_ai_plus item next to the home "+"
 * button (AIAssistantEnableServiceImpl.k0() in 7.12.6; the item's data source, mo.f(), is its
 * only caller). It is true only when the AI assistant is enabled, the ai_assistant_cfg
 * show_home_plus switch is on and the AI quota's points source is "TRIAL". Matched by that
 * string and the AiQuotaDetail.getPointsSource() call, both unobfuscated.
 */
internal object AiPlusBadgeCheckFingerprint : Fingerprint(
    definingClass = AI_ASSISTANT_ENABLE_SERVICE_IMPL,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        // quota?.getPointsSource() == "TRIAL", in this order.
        methodCall(
            definingClass = "Lcom/thingclips/smart/ai/aiassistant/ui/data/AiQuotaDetail;",
            name = "getPointsSource",
        ),
        string("TRIAL"),
    ),
)
