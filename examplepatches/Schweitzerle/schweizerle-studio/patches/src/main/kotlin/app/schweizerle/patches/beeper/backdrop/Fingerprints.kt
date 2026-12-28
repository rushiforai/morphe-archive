package app.schweizerle.patches.beeper.backdrop

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val COMPONENTS_PACKAGE = "Lcom/beeper/conversation/ui/components/"
private const val SHADER_PREFERENCE_TO_LOOKUP_DISTANCE = 14

/**
 * Builds the background modifier of a conversation. On Android 13+ it reads the name of the
 * selected background shader, returns early if it is empty, and looks its source up in a map.
 * Filters: the SDK check, the emptiness check of the name, the map lookup.
 */
internal object ConversationBackgroundFingerprint : Fingerprint(
    definingClass = COMPONENTS_PACKAGE,
    returnType = "Landroidx/compose/ui/Modifier;",
    filters = listOf(
        literal(33),
        methodCall(smali = "Ljava/lang/String;->length()I"),
        methodCall(
            definingClass = "Ljava/util/LinkedHashMap;",
            name = "get",
            location = MatchAfterWithin(SHADER_PREFERENCE_TO_LOOKUP_DISTANCE),
        ),
    ),
)

/** Sets one color uniform of a new background shader: (shader, uniform name, color). */
internal object ShaderColorUniformFingerprint : Fingerprint(
    definingClass = COMPONENTS_PACKAGE,
    returnType = "V",
    parameters = listOf("Landroid/graphics/RuntimeShader;", "Ljava/lang/String;", "J"),
)

/** Draws the background shader. Runs every frame while a conversation is on screen. */
internal object ShaderDrawFingerprint : Fingerprint(
    definingClass = COMPONENTS_PACKAGE,
    returnType = "V",
    filters = listOf(string("iResolution")),
    custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == "Landroid/graphics/RuntimeShader;" },
)

/** 4.64.0 snapshot producer for the on-screen timeline. Only observe its existing layout. */
internal object ConversationViewportFingerprint : Fingerprint(
    definingClass = "${COMPONENTS_PACKAGE}message/ConversationListKt\$ConversationList\$14\$1;",
    returnType = "Lkotlin/Pair;",
    parameters = listOf("Landroidx/compose/foundation/lazy/b;", "Lmx2;"),
    filters = listOf(methodCall(smali = "Landroidx/compose/foundation/lazy/b;->h()Leh7;")),
    custom = { method, _ -> method.name == "invokeSuspend\$lambda\$0" },
)
