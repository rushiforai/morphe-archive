package app.template.patches.aquamail.links

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val MAIL_ACCOUNT = "Lorg/kman/AquaMail/mail/MailAccount;"
internal const val CHROME_TABS_PACKAGE = "Lorg/kman/AquaMail/chrometabs/"

// The static link dispatcher (2.8.3: ui.ib.O(String tag, Activity, MailAccount, Uri)V, R8-renamed).
// Every link opened from a message goes through it: the message WebView's shouldOverrideUrlLoading
// and the link long-press menu's "Open". It hands http(s) links to the Custom Tabs helper in the kept
// chrometabs package and everything else to an ACTION_VIEW intent with the browser extras and the
// "Activity for %s not found" log. The OAuth sign-in opener shares "create_new_tab" but not the
// MailAccount parameter or the log line.
internal object LinkDispatcherFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/app/Activity;", MAIL_ACCOUNT, "Landroid/net/Uri;"),
    strings = listOf("com.android.browser.application_id", "create_new_tab", "Activity for %s not found: %s"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)
                ?.definingClass?.startsWith(CHROME_TABS_PACKAGE) == true
        } == true
    },
)

private const val MENU_ITEM = "Landroid/view/MenuItem;"

// The two text items of the message's long-press menu (2.8.3: view.w0$c and view.w0$g, R8-renamed) keep the
// link, address or text in a String field. Copy hands it to the kept ClipboardCompat.putText; the other callers
// of putText are no menu items.
internal object CopyLinkFingerprint : Fingerprint(
    name = "onMenuItemClick",
    returnType = "Z",
    parameters = listOf(MENU_ITEM),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;"),
        methodCall(
            definingClass = "Lorg/kman/Compat/core/ClipboardCompat;",
            name = "putText",
            location = MatchAfterImmediately(),
        ),
    ),
)

// Share puts the text into a send intent, whose chooser is titled webview_context_menu_send (a kept R field).
internal object ShareLinkFingerprint : Fingerprint(
    name = "onMenuItemClick",
    returnType = "Z",
    parameters = listOf(MENU_ITEM),
    filters = listOf(
        string("android.intent.extra.TEXT"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;", location = MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/content/Intent;", name = "putExtra", location = MatchAfterImmediately()),
        fieldAccess(definingClass = "Lorg/kman/AquaMail/common/R\$string;", name = "webview_context_menu_send"),
    ),
)
