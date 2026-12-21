// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.misc.phoenix

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Whether a launch, push or background start runs Phoenix instead of React Native.
 */
internal object RunsPhoenixFingerprint : Fingerprint(
    definingClass = "Lcom/discord/phoenix_launch/PhoenixLaunch;",
    returnType = "Z",
    filters = listOf(
        string("launch_client"),
        string("Phoenix didn't stay up for ")
    )
)

/**
 * Attaches the app's base context before ContentProviders, Application.onCreate, or Phoenix start.
 */
internal object AttachApplicationFingerprint : Fingerprint(
    definingClass = "Lcom/discord/MainApplication;",
    name = "attachBaseContext",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_SUPER,
            name = "attachBaseContext",
            parameters = listOf("Landroid/content/Context;")
        )
    )
)

/**
 * Writes one animated value of a view, given as its property and the bits of a float. The call creates the
 * write of a border width. Returns false when nothing changes.
 */
internal object AnimatedValueFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/view/View;", "I", "I"),
    filters = listOf(
        string("paddingTop"),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf("F", "I", "Ljava/lang/Object;")
        )
    )
)

/**
 * Names the calls and events of the bridge between Discord and Phoenix by id, joined in a few long strings.
 */
internal object BridgeNamesFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("\nMediaTranscoder.encodeImage\n", StringComparisonType.CONTAINS),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, type = "[Ljava/lang/String;")
    )
)

/**
 * Names the props of the views Phoenix builds by id.
 */
internal object ViewPropsFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("accessibilityId", "swipeStages", "rowAccessibilityActions"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SPUT_OBJECT, type = "[Ljava/lang/String;")
    )
)
