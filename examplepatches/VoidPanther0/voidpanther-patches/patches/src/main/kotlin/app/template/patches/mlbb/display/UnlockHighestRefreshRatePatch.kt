package app.template.patches.mlbb.display

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val unlockHighestRefreshRatePatch = patch(
    name = "Unlock highest display refresh rate",
    description = "Selects the highest supported display refresh rate instead of capping it to the in-game FPS setting.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    dependsOn(mlbbPatchSettingsPatch)

    execute {
        DisplayModeFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isRefreshRateEnabled(Landroid/content/Context;)Z
                move-result t0
                if-eqz t0, :mlbb_settings_off
                sget t0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 t1, 0x1e
                if-lt t0, t1, :mlbb_go
                return-void
                :mlbb_go
                invoke-virtual {p0}, Landroid/app/Activity;->getDisplay()Landroid/view/Display;
                move-result-object t0
                if-eqz t0, :mlbb_done
                invoke-virtual {t0}, Landroid/view/Display;->getSupportedModes()[Landroid/view/Display${'$'}Mode;
                move-result-object t0
                if-eqz t0, :mlbb_done
                array-length t1, t0
                if-lez t1, :mlbb_done
                const/4 t2, 0x0
                const/4 t3, 0x0
                const/4 t4, 0x0
                :mlbb_loop
                if-ge t2, t1, :mlbb_apply
                aget-object t5, t0, t2
                if-eqz t5, :mlbb_next
                invoke-virtual {t5}, Landroid/view/Display${'$'}Mode;->getRefreshRate()F
                move-result t6
                cmpl-float t7, t6, t4
                if-lez t7, :mlbb_next
                move t4, t6
                invoke-virtual {t5}, Landroid/view/Display${'$'}Mode;->getModeId()I
                move-result t3
                :mlbb_next
                add-int/lit8 t2, t2, 0x1
                goto :mlbb_loop
                :mlbb_apply
                invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object t0
                if-eqz t0, :mlbb_done
                invoke-virtual {t0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager${'$'}LayoutParams;
                move-result-object t1
                iput t3, t1, Landroid/view/WindowManager${'$'}LayoutParams;->preferredDisplayModeId:I
                invoke-virtual {t0, t1}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager${'$'}LayoutParams;)V
                :mlbb_done
                return-void
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )
    }
}
