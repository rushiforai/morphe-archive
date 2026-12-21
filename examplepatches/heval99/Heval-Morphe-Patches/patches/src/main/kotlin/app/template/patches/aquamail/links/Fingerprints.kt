package app.template.patches.aquamail.links

import app.morphe.patcher.Fingerprint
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
