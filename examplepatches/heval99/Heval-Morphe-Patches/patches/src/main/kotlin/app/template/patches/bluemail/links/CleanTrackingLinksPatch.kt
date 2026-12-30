package app.template.patches.bluemail.links

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BLUEMAIL
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val LINK_CLEANER = "Lapp/template/extension/aquamail/LinkCleaner;"

// BlueMail is React Native: a link tapped in a message reaches the JavaScript, which opens it with Linking.openURL
// (React Native's IntentModule, an ACTION_VIEW intent) or with react-native-inappbrowser (Custom Tabs). Both native
// modules keep their names.
internal object IntentOpenUrlFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/modules/intent/IntentModule;",
    name = "openURL",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
)

internal object InAppBrowserOpenFingerprint : Fingerprint(
    definingClass = "Lcom/proyecto26/inappbrowser/RNInAppBrowser;",
    name = "open",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;",
        "Landroid/app/Activity;",
    ),
)

@Suppress("unused")
val cleanTrackingLinksPatch = bytecodePatch(
    name = "Clean tracking links",
    description = "Removes tracking parameters from links you open in emails."
) {
    compatibleWith(COMPATIBILITY_BLUEMAIL)
    extendWith("extensions/aquamail.mpe")

    execute {
        // 1. Linking.openURL(url): the link (p1) is cleaned before the intent is built.
        IntentOpenUrlFingerprint.method.addInstructionsChecked(
            0,
            """
                invoke-static/range { p1 .. p1 }, $LINK_CLEANER->clean(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """,
        )

        // 2. InAppBrowser.open(options): the "url" option is cleaned right after it is read.
        val open = InAppBrowserOpenFingerprint.method
        val insns = open.instructions.toList()
        val reads = insns.indices.filter { i ->
            val str = ((insns[i] as? ReferenceInstruction)?.reference as? StringReference)?.string
            val call = (insns.getOrNull(i + 1) as? ReferenceInstruction)?.reference as? MethodReference
            insns[i].opcode == Opcode.CONST_STRING && str == "url" &&
                insns.getOrNull(i + 1)?.opcode == Opcode.INVOKE_INTERFACE &&
                call?.definingClass == "Lcom/facebook/react/bridge/ReadableMap;" && call.name == "getString" &&
                insns.getOrNull(i + 2)?.opcode == Opcode.MOVE_RESULT_OBJECT
        }
        if (reads.size != 1) throw PatchException("InAppBrowser.open: expected one read of the url option, found ${reads.size}")
        val result = reads.single() + 2
        val register = (insns[result] as OneRegisterInstruction).registerA
        open.addInstructionsChecked(
            result + 1,
            """
                invoke-static/range { v$register .. v$register }, $LINK_CLEANER->clean(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$register
            """,
        )
    }
}
