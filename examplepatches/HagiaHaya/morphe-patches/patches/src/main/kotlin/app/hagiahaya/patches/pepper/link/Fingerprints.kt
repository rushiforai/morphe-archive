package app.hagiahaya.patches.pepper.link

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string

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
