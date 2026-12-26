package app.template.patches.hamropatro.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * ParseDeepLinkActivity.e0() reads the "amv" deep-link parameter and prompts an
 * update when it is greater than the current version code (1234).
 */
object UpdatePromptFingerprint : Fingerprint(
    definingClass = "Lcom/hamropatro/activities/ParseDeepLinkActivity;",
    name = "e0",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("amv"),
        methodCall(definingClass = "Landroid/net/Uri;", name = "getQueryParameter"),
        methodCall(definingClass = "Ljava/lang/Integer;", name = "parseInt"),
        literal(1234),
        opcode(Opcode.IF_LE),
        resourceLiteral(ResourceType.STRING, "prompt_update_hamropatro"),
    ),
)
