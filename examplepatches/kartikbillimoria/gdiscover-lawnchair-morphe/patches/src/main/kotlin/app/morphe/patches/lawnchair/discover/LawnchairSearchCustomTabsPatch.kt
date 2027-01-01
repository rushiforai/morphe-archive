package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ACTION_VIEW_STR = "android.intent.action.VIEW"
private const val ACTION_WEB_SEARCH_STR = "android.intent.action.WEB_SEARCH"
private const val SEARCH_QUERY_KEY = "query"
private const val GOOGLE_APP_PACKAGE = "com.google.android.googlequicksearchbox"

private const val INTENT_INIT_VIEW =
    "Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V"
private const val STRING_CONCAT_METHOD =
    "Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;"
private const val EXTRA_SESSION_KEY = "android.support.customtabs.extra.SESSION"

private const val MARKET_PREFIX = "market://details?id="
private const val PLAY_STORE_PREFIX = "https://play.google.com/store/apps/details?id="

private const val ICON_ROW_MEDIUM_STR = "icon_row_medium"
private const val SUGGESTION_STR = "suggestion"
private const val SPACE_STR = "space"

// Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK
private const val FLAG_NEW_AND_CLEAR_TASK = 0x10008000
// Intent.FLAG_ACTIVITY_NEW_TASK (drop CLEAR_TASK so Custom Tabs / Google App open cleanly)
private const val FLAG_NEW_TASK_ONLY = 0x10000000

private val useGoogleAppSearchOption = booleanOption(
    key = "useGoogleApp",
    default = true,
    title = "Search in Google App",
    description = "When enabled, tapping a web search suggestion in Lawnchair opens the stock Google App (ACTION_WEB_SEARCH) like Pixel Launcher, falling back to a Custom Tab if Google App is unavailable. Disable to always open web suggestions in a Custom Tab.",
    required = true,
)

/**
 * Patches Lawnchair's web search launch intents:
 * 1. `QsbSearchProvider.createWebsiteIntent()` — adds the Custom Tabs session extra and drops
 *    `FLAG_ACTIVITY_CLEAR_TASK` so website fallbacks open in an overlay Custom Tab.
 * 2. Inlined `SearchTargetFactory.createWebSuggestionsTarget()` — attaches the Custom Tabs session
 *    extra as fallback, and (when `useGoogleApp` is true) routes web search suggestions to the
 *    stock Google App (`ACTION_WEB_SEARCH` + `query` extra + `FLAG_ACTIVITY_NEW_TASK`) when installed,
 *    matching Pixel Launcher behavior.
 */
@Suppress("unused")
val lawnchairSearchCustomTabsPatch = patch(
    name = "Open web search in Google App or Custom Tabs",
    description = "Routes Lawnchair App Search web suggestions to the stock Google App like Pixel Launcher (with Custom Tabs fallback), and opens QSB website launches in Custom Tabs.",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "app.lawnchair", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.nightly", name = "Lawnchair Nightly"),
        Compatibility(packageName = "app.lawnchair.play", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.debug", name = "Lawnchair Debug"),
    )

    useGoogleAppSearchOption()

    execute {
        val useGoogleApp = useGoogleAppSearchOption.value!!

        // 1. QsbSearchProvider.createWebsiteIntent()
        val qsbClassDef = classDefByStrings(MARKET_PREFIX).firstOrNull { classDef ->
            classDef.methods.any { it.hasString(MARKET_PREFIX) && it.hasString(PLAY_STORE_PREFIX) } &&
                classDef.methods.any { method ->
                    method.returnType == "Landroid/content/Intent;" &&
                        method.parameterTypes.isEmpty() &&
                        method.hasString(ACTION_VIEW_STR) &&
                        method.hasMethodRef(INTENT_INIT_VIEW)
                }
        } ?: throw PatchException("Could not find Lawnchair QsbSearchProvider.createWebsiteIntent()")

        val qsbClass = mutableClassDefBy(qsbClassDef)
        val qsbMethod = qsbClass.methods.firstOrNull { m ->
            m.returnType == "Landroid/content/Intent;" &&
                m.parameterTypes.isEmpty() &&
                m.instructions.any { it.stringOrNull() == ACTION_VIEW_STR } &&
                m.instructions.any { it.methodRefOrNull() == INTENT_INIT_VIEW }
        } ?: throw PatchException("Could not locate createWebsiteIntent() in ${qsbClassDef.type}")

        val qsbInsns = qsbMethod.instructions
        val qsbIntentInitIdx = qsbInsns.indexOfFirst { it.methodRefOrNull() == INTENT_INIT_VIEW }
        if (qsbIntentInitIdx < 0) {
            throw PatchException("Missing Intent.<init>(String, Uri) in ${qsbClassDef.type}.${qsbMethod.name}")
        }
        val qsbIntentReg = (qsbInsns[qsbIntentInitIdx] as? FiveRegisterInstruction)?.registerC
            ?: throw PatchException("Unexpected Intent.<init> format in ${qsbClassDef.type}.${qsbMethod.name}")

        // Drop FLAG_ACTIVITY_CLEAR_TASK before inserting instructions so indices stay exact.
        val flagsIdx = qsbInsns.indexOfFirst { insn ->
            (insn.opcode == Opcode.CONST || insn.opcode == Opcode.CONST_HIGH16) &&
                (insn as? NarrowLiteralInstruction)?.narrowLiteral == FLAG_NEW_AND_CLEAR_TASK
        }
        if (flagsIdx >= 0) {
            val flagsReg = (qsbInsns[flagsIdx] as OneRegisterInstruction).registerA
            qsbMethod.replaceInstruction(flagsIdx, "const v$flagsReg, 0x${FLAG_NEW_TASK_ONLY.toString(16)}")
        }
        qsbMethod.addCustomTabSessionExtra(afterIdx = qsbIntentInitIdx + 1, intentReg = qsbIntentReg)

        // 2. Inlined SearchTargetFactory.createWebSuggestionsTarget()
        val suggestClassDef = classDefByStrings(ICON_ROW_MEDIUM_STR).firstOrNull { classDef ->
            classDef.methods.any { method ->
                method.hasString(ICON_ROW_MEDIUM_STR) &&
                    method.hasString(SUGGESTION_STR) &&
                    method.hasString(SPACE_STR) &&
                    method.hasString(ACTION_VIEW_STR) &&
                    method.hasMethodRef(INTENT_INIT_VIEW)
            }
        } ?: throw PatchException("Could not find Lawnchair web suggestions target builder")

        val suggestClass = mutableClassDefBy(suggestClassDef)
        val suggestMethod = suggestClass.methods.firstOrNull { m ->
            val insns = m.instructions
            insns.any { it.stringOrNull() == ICON_ROW_MEDIUM_STR } &&
                insns.any { it.stringOrNull() == SUGGESTION_STR } &&
                insns.any { it.stringOrNull() == SPACE_STR } &&
                insns.any { it.stringOrNull() == ACTION_VIEW_STR } &&
                insns.any { it.methodRefOrNull() == INTENT_INIT_VIEW }
        } ?: throw PatchException("Could not locate web suggestion builder method in ${suggestClassDef.type}")

        val suggestInsns = suggestMethod.instructions
        val actionViewIdx = suggestInsns.indexOfFirst { it.stringOrNull() == ACTION_VIEW_STR }
        val suggestIntentInitIdx = (actionViewIdx until suggestInsns.size).firstOrNull {
            suggestInsns[it].methodRefOrNull() == INTENT_INIT_VIEW
        } ?: throw PatchException("Missing Intent.<init>(String, Uri) in ${suggestClassDef.type}.${suggestMethod.name}")

        val suggestIntentReg = (suggestInsns[suggestIntentInitIdx] as? FiveRegisterInstruction)?.registerC
            ?: throw PatchException("Unexpected Intent.<init> format in ${suggestClassDef.type}.${suggestMethod.name}")

        if (useGoogleApp) {
            val concatIdx = (suggestIntentInitIdx + 1 until suggestInsns.size).firstOrNull {
                suggestInsns[it].opcode == Opcode.INVOKE_VIRTUAL &&
                    ((suggestInsns[it] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == STRING_CONCAT_METHOD
            } ?: throw PatchException("Missing suggestion.concat(url) in ${suggestClassDef.type}.${suggestMethod.name}")
            val suggestionReg = (suggestInsns[concatIdx] as? FiveRegisterInstruction)?.registerC
                ?: throw PatchException("Unexpected concat instruction format in ${suggestClassDef.type}.${suggestMethod.name}")

            val ctxGetIdx = (concatIdx + 1 until suggestInsns.size).firstOrNull {
                suggestInsns[it].opcode == Opcode.IGET_OBJECT &&
                    ((suggestInsns[it] as? ReferenceInstruction)?.reference as? FieldReference)?.type == "Landroid/content/Context;"
            } ?: throw PatchException("Missing factory Context IGET_OBJECT in ${suggestClassDef.type}.${suggestMethod.name}")
            val ctxGetInsn = suggestInsns[ctxGetIdx] as TwoRegisterInstruction
            val factoryReg = ctxGetInsn.registerB
            val ctxField = (ctxGetInsn as ReferenceInstruction).reference as FieldReference

            // Insert fallback Custom Tab extras AND Google App WEB_SEARCH override right after Intent.<init>.
            // If Google App is installed and handles ACTION_WEB_SEARCH, swap v$suggestIntentReg to it.
            suggestMethod.addInstructions(
                suggestIntentInitIdx + 1,
                """
                    new-instance t0, Landroid/os/Bundle;
                    invoke-direct {t0}, Landroid/os/Bundle;-><init>()V
                    const-string t1, "$EXTRA_SESSION_KEY"
                    const/4 t2, 0x0
                    invoke-virtual {t0, t1, t2}, Landroid/os/Bundle;->putBinder(Ljava/lang/String;Landroid/os/IBinder;)V
                    invoke-virtual {v$suggestIntentReg, t0}, Landroid/content/Intent;->putExtras(Landroid/os/Bundle;)Landroid/content/Intent;

                    new-instance t0, Landroid/content/Intent;
                    const-string t1, "$ACTION_WEB_SEARCH_STR"
                    invoke-direct {t0, t1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V
                    const-string t1, "$GOOGLE_APP_PACKAGE"
                    invoke-virtual {t0, t1}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
                    const-string t1, "$SEARCH_QUERY_KEY"
                    invoke-virtual {t0, t1, v$suggestionReg}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
                    const t1, 0x${FLAG_NEW_TASK_ONLY.toString(16)}
                    invoke-virtual {t0, t1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
                    iget-object t1, v$factoryReg, ${ctxField.definingClass}->${ctxField.name}:${ctxField.type}
                    invoke-virtual {t1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
                    move-result-object t1
                    invoke-virtual {t0, t1}, Landroid/content/Intent;->resolveActivity(Landroid/content/pm/PackageManager;)Landroid/content/ComponentName;
                    move-result-object t1
                    if-eqz t1, :skip_google_app_search
                    move-object v$suggestIntentReg, t0
                    :skip_google_app_search
                    nop
                """.trimIndent(),
            )
        } else {
            suggestMethod.addCustomTabSessionExtra(afterIdx = suggestIntentInitIdx + 1, intentReg = suggestIntentReg)
        }
    }
}

private fun MutableMethod.addCustomTabSessionExtra(afterIdx: Int, intentReg: Int) {
    addInstructions(
        afterIdx,
        """
            new-instance t0, Landroid/os/Bundle;
            invoke-direct {t0}, Landroid/os/Bundle;-><init>()V
            const-string t1, "$EXTRA_SESSION_KEY"
            const/4 t2, 0x0
            invoke-virtual {t0, t1, t2}, Landroid/os/Bundle;->putBinder(Ljava/lang/String;Landroid/os/IBinder;)V
            invoke-virtual {v$intentReg, t0}, Landroid/content/Intent;->putExtras(Landroid/os/Bundle;)Landroid/content/Intent;
        """.trimIndent(),
    )
}

private fun com.android.tools.smali.dexlib2.iface.Method.hasString(value: String): Boolean {
    val insns = implementation?.instructions ?: return false
    return insns.any { it.stringOrNull() == value }
}

private fun com.android.tools.smali.dexlib2.iface.Method.hasMethodRef(value: String): Boolean {
    val insns = implementation?.instructions ?: return false
    return insns.any { it.methodRefOrNull() == value }
}

private fun Instruction.stringOrNull(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}

private fun Instruction.methodRefOrNull(): String? {
    if (opcode != Opcode.INVOKE_DIRECT && opcode != Opcode.INVOKE_DIRECT_RANGE) return null
    return ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString()
}
