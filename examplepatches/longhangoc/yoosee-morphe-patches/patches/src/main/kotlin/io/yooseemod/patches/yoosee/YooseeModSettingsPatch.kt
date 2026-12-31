package io.yooseemod.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

val yooseeModSettingsPatch = patch(
    name = "Yoosee Mod Settings",
    description = "Adds a customizable 'Cài đặt Yoosee Mod' menu inside Yoosee Settings (and long-press shortcut on the gear icon).",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    extendWith("extensions/extension.mpe")

    execute {
        // Initialize SharedPreferences helper right after Application.onCreate() super call.
        YooseeApplicationOnCreateFingerprint.method.addInstruction(
            1,
            "invoke-static { p0 }, $EXTENSION_CLASS->init(Landroid/content/Context;)V"
        )

        // Inject the Mod Settings row at the end of SettingFrag.initViewCreate(),
        // right before return-void so all view fields are already initialized.
        val initViewMethod = SettingFragInitViewCreateFingerprint.method
        val instructions = initViewMethod.implementation!!.instructions
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            .takeIf { it >= 0 }
            ?: error("Could not find return-void in SettingFrag.initViewCreate()")

        initViewMethod.addInstructions(
            returnIndex,
            """
                iget-object v0, p0, Lcom/jwkj/user_center/SettingFrag;->mContext:Landroid/content/Context;
                iget-object v1, p0, Lcom/jwkj/user_center/SettingFrag;->center_about:Landroid/widget/RelativeLayout;
                iget-object v2, p0, Lcom/jwkj/user_center/SettingFrag;->ll_mall:Landroid/widget/LinearLayout;
                iget-object p0, p0, Lcom/jwkj/user_center/SettingFrag;->sys_set:Landroid/widget/ImageView;
                invoke-static { v0, v1, v2, p0 }, $EXTENSION_CLASS->injectSettingsEntry(Landroid/content/Context;Landroid/view/View;Landroid/view/View;Landroid/view/View;)V
            """
        )

        // Localize Chinese strings inside ComposeDebugActivity into Vietnamese / English
        // following the app locale (uses invoke-static/range because Text--4IGK_g has 67 locals).
        ComposeMaterialTextFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->translateDebugText(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p0
            """
        )

        // Localize CommonDialogX prompts inside Debug activities (e.g., Restart/Relogin on back press).
        // These setters have .locals 0 (p0 = v0, p1 = v1), so only p1 is touched.
        listOf(
            DialogXSetTitleFingerprint,
            DialogXSetMessageFingerprint,
            DialogXSetConfirmTextFingerprint,
            DialogXSetCancelTextFingerprint
        ).forEach { fp ->
            fp.method.addInstructions(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->translateDebugText(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                """
            )
        }
    }
}

