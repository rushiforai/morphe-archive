package app.hagiahaya.patches.pepper.link

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Opens a link, such as the one of the "Get deal" button, in a Custom Tab.
 */
internal object OpenLinkInCustomTabFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(smali = "Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;"),
        string("android.support.customtabs.action.CustomTabsService"),
    )
)

/**
 * Creates the screen that opens links to the website, such as the links of the description and the
 * comments of a deal. The screen looks the link up with the API and opens what it points to.
 */
internal object DispatchLinkOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/pepper/presentation/dispatch/DispatchActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            opcodes = listOf(Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE),
        ),
    )
)

/**
 * Opens a link, such as the one of the "Get deal" button, in a browser the user chooses.
 */
internal object OpenLinkInBrowserFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(smali = "Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;"),
        resourceLiteral(ResourceType.STRING, "intent_chooser_open_with"),
    )
)
