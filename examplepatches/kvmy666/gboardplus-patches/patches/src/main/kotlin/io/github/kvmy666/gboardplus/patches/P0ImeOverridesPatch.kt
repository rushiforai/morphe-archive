package io.github.kvmy666.gboardplus.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.kvmy666.gboardplus.patches.shared.Constants
import io.github.kvmy666.gboardplus.patches.shared.GboardTarget

/**
 * Adds the two InputMethodService overrides Gboard does not declare, so the extension can observe
 * the input view and the current input connection.
 */
val p0ImeOverridesPatch: Patch = patch(
    name = null,
    description = "Adds setInputView(View) and getCurrentInputConnection() overrides to the obfuscated " +
        "Gboard IME class and forwards them to the Gboard+ Kotlin extension.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(p0ExtensionPatch)
    dependsOn(p0SignatureBypassPatch)
    // Validate the unmodified class first: this patch adds the very methods the shape check rejects.
    dependsOn(p0ShapeValidationPatch)

    execute {
        val ime = GboardTarget.resolveImeClass()

        if (GboardTarget.declaresMethod(ime, GboardTarget.SET_INPUT_VIEW, listOf(GboardTarget.VIEW), "V")) {
            throw PatchException(
                "${ime.type} already declares ${GboardTarget.SET_INPUT_VIEW}(${GboardTarget.VIEW})V"
            )
        }
        if (
            GboardTarget.declaresMethod(
                ime,
                GboardTarget.GET_CURRENT_INPUT_CONNECTION,
                emptyList(),
                GboardTarget.INPUT_CONNECTION,
            )
        ) {
            throw PatchException(
                "${ime.type} already declares ${GboardTarget.GET_CURRENT_INPUT_CONNECTION}()" +
                    GboardTarget.INPUT_CONNECTION
            )
        }

        val mutableIme = mutableClassDefBy(ime)

        mutableIme.addMethod(
            name = GboardTarget.SET_INPUT_VIEW,
            accessFlags = listOf(AccessFlags.PUBLIC),
            returnType = "V",
            parameters = listOf(GboardTarget.VIEW),
            smali = """invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService;->setInputView(Landroid/view/View;)V
invoke-static {p0, p1}, Lio/github/kvmy666/gboardplus/extension/ExtensionHooks;->onSetInputView(Landroid/inputmethodservice/InputMethodService;Landroid/view/View;)V
invoke-static {p0, p1}, Lio/github/kvmy666/gboardplus/extension/toolbar/ToolbarController;->onSetInputView(Landroid/inputmethodservice/InputMethodService;Landroid/view/View;)V
return-void""",
        )

        mutableIme.addMethod(
            name = GboardTarget.GET_CURRENT_INPUT_CONNECTION,
            accessFlags = listOf(AccessFlags.PUBLIC),
            returnType = GboardTarget.INPUT_CONNECTION,
            parameters = emptyList(),
            smali = """invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
move-result-object v0
invoke-static {p0, v0}, Lio/github/kvmy666/gboardplus/extension/ExtensionHooks;->onGetIc(Landroid/inputmethodservice/InputMethodService;Landroid/view/inputmethod/InputConnection;)Landroid/view/inputmethod/InputConnection;
move-result-object v0
return-object v0""",
        )

        if (
            !GboardTarget.declaresMethod(
                mutableIme,
                GboardTarget.SET_INPUT_VIEW,
                listOf(GboardTarget.VIEW),
                "V",
            )
        ) {
            throw PatchException("Failed to add ${GboardTarget.SET_INPUT_VIEW} to ${ime.type}")
        }
        if (
            !GboardTarget.declaresMethod(
                mutableIme,
                GboardTarget.GET_CURRENT_INPUT_CONNECTION,
                emptyList(),
                GboardTarget.INPUT_CONNECTION,
            )
        ) {
            throw PatchException("Failed to add ${GboardTarget.GET_CURRENT_INPUT_CONNECTION} to ${ime.type}")
        }
    }
}
