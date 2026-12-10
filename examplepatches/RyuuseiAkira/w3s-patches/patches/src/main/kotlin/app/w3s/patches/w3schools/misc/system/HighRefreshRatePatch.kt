// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/system/HighRefreshRatePatch.kt
// Kotlin / Morphe Patcher (JVM 21, Android API 26) / Build-time Display.Mode high refresh rate patch
package app.w3s.patches.w3schools.misc.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.w3s.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import app.w3s.patches.w3schools.shared.Constants.CATEGORY_SYSTEM
import app.w3s.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val MAIN_ACTIVITY_TYPE = "Lcom/w3schools/app/MainActivity;"
private const val ACTIVITY_TYPE = "Landroid/app/Activity;"
private const val APPLY_REFRESH_RATE_METHOD = "akiraApplyRefreshRate"

internal val ALLOWED_HIGH_REFRESH_RATE_MODES = setOf("max", "120", "90")

internal fun isValidHighRefreshRateMode(value: String?): Boolean =
    value?.trim() in ALLOWED_HIGH_REFRESH_RATE_MODES

internal fun ceilingHzForMode(mode: String): Float = when (mode.trim()) {
    "90" -> 91.5f
    "120" -> 121.5f
    else -> Float.MAX_VALUE
}

private fun Int.toSmaliHex(): String = if (this >= 0) {
    "0x${toString(16)}"
} else {
    "-0x${(-toLong()).toString(16)}"
}

private fun buildApplyRefreshRateSmali(ceilingHex: String): String =
    """
        if-eqz p0, :done
        invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z
        move-result v0
        if-nez v0, :done
        invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z
        move-result v0
        if-nez v0, :done

        invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
        move-result-object v0
        if-eqz v0, :done
        invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager${'$'}LayoutParams;
        move-result-object v1
        if-eqz v1, :done

        sget v2, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v3, 0x1e
        if-lt v2, v3, :legacy_display
        invoke-virtual {p0}, Landroid/app/Activity;->getDisplay()Landroid/view/Display;
        move-result-object v2
        if-nez v2, :have_display

        :legacy_display
        invoke-virtual {p0}, Landroid/app/Activity;->getWindowManager()Landroid/view/WindowManager;
        move-result-object v2
        if-eqz v2, :done
        invoke-interface {v2}, Landroid/view/WindowManager;->getDefaultDisplay()Landroid/view/Display;
        move-result-object v2
        if-eqz v2, :done

        :have_display
        const/4 v4, 0x0
        const/4 v5, 0x0
        invoke-virtual {v2}, Landroid/view/Display;->getMode()Landroid/view/Display${'$'}Mode;
        move-result-object v3
        if-eqz v3, :no_active_mode
        invoke-virtual {v3}, Landroid/view/Display${'$'}Mode;->getPhysicalWidth()I
        move-result v4
        invoke-virtual {v3}, Landroid/view/Display${'$'}Mode;->getPhysicalHeight()I
        move-result v5

        :no_active_mode
        invoke-virtual {v2}, Landroid/view/Display;->getSupportedModes()[Landroid/view/Display${'$'}Mode;
        move-result-object v2
        if-eqz v2, :done
        array-length v3, v2
        if-lez v3, :done

        const v6, $ceilingHex
        const/4 v7, 0x0
        const v8, -0x40800000
        const/4 v9, 0x0
        const v10, 0x7f7fffff
        const/4 v11, 0x0

        :loop
        if-ge v11, v3, :loop_end
        aget-object v12, v2, v11
        if-eqz v12, :next

        if-lez v4, :res_ok
        if-lez v5, :res_ok
        invoke-virtual {v12}, Landroid/view/Display${'$'}Mode;->getPhysicalWidth()I
        move-result v14
        if-ne v14, v4, :next
        invoke-virtual {v12}, Landroid/view/Display${'$'}Mode;->getPhysicalHeight()I
        move-result v14
        if-ne v14, v5, :next

        :res_ok
        invoke-virtual {v12}, Landroid/view/Display${'$'}Mode;->getRefreshRate()F
        move-result v13

        cmpg-float v14, v13, v6
        if-gtz v14, :check_fallback
        cmpl-float v14, v13, v8
        if-lez v14, :check_fallback
        move v8, v13
        invoke-virtual {v12}, Landroid/view/Display${'$'}Mode;->getModeId()I
        move-result v7

        :check_fallback
        cmpg-float v14, v13, v10
        if-gez v14, :next
        move v10, v13
        invoke-virtual {v12}, Landroid/view/Display${'$'}Mode;->getModeId()I
        move-result v9

        :next
        add-int/lit8 v11, v11, 0x1
        goto :loop

        :loop_end
        if-nez v7, :apply
        move v7, v9
        move v8, v10

        :apply
        if-eqz v7, :done
        iget v14, v1, Landroid/view/WindowManager${'$'}LayoutParams;->preferredDisplayModeId:I
        if-ne v14, v7, :do_set
        iget v14, v1, Landroid/view/WindowManager${'$'}LayoutParams;->preferredRefreshRate:F
        cmpl-float v14, v14, v8
        if-eqz v14, :done

        :do_set
        iput v7, v1, Landroid/view/WindowManager${'$'}LayoutParams;->preferredDisplayModeId:I
        iput v8, v1, Landroid/view/WindowManager${'$'}LayoutParams;->preferredRefreshRate:F
        invoke-virtual {v0, v1}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager${'$'}LayoutParams;)V

        :done
        return-void

        :catch_all
        move-exception v0
        return-void
    """.trimIndent()

/**
 * Attachment: `Lcom/getcapacitor/BridgeActivity;->onResume()V` and a synthetic static helper
 * `akiraApplyRefreshRate(Landroid/app/Activity;)V` injected onto `Lcom/w3schools/app/MainActivity;`.
 * Mechanism: Selects the highest matching physical-resolution `Display.Mode` up to the configured
 * refresh ceiling (`max`, `120`, or `90` Hz) and applies `preferredDisplayModeId` and
 * `preferredRefreshRate` on the activity window inside a `try/catch (Throwable)`.
 * Constraint: Build-time opt-in (`default = false`), uses 0 local registers in `BridgeActivity.onResume`
 * so it composes cleanly with `KeepScreenAwakePatch`.
 */
@Suppress("unused")
val highRefreshRatePatch = patch(
    name = "High refresh rate",
    description = "Requests the highest supported Display.Mode matching the current resolution in BridgeActivity.onResume so W3Schools runs at 90Hz/120Hz+ instead of OEM 60Hz throttling. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_SYSTEM)

    val refreshMode by stringOption(
        key = "refreshMode",
        default = "max",
        values = mapOf(
            "Max available (Default)" to "max",
            "120 Hz" to "120",
            "90 Hz" to "90",
        ),
        title = "Refresh rate mode",
        description = "Target refresh rate ceiling requested on supported high-refresh-rate displays.",
        validator = { isValidHighRefreshRateMode(it) },
    )

    dependsOn(pairipLicenseBypassPatch)

    execute {
        val mode = refreshMode?.trim()?.takeIf { it in ALLOWED_HIGH_REFRESH_RATE_MODES } ?: "max"
        val ceilingHex = java.lang.Float.floatToRawIntBits(ceilingHzForMode(mode)).toSmaliHex()

        val mainActivityClass = mutableClassDefBy(MAIN_ACTIVITY_TYPE)
        val helperExists = mainActivityClass.methods.any { m ->
            m.name == APPLY_REFRESH_RATE_METHOD &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == ACTIVITY_TYPE &&
                m.returnType == "V"
        }
        if (!helperExists) {
            val helperMethod = ImmutableMethod(
                mainActivityClass.type,
                APPLY_REFRESH_RATE_METHOD,
                listOf(ImmutableMethodParameter(ACTIVITY_TYPE, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(16),
            ).toMutable()

            helperMethod.addInstructions(0, buildApplyRefreshRateSmali(ceilingHex))

            val helperImpl = helperMethod.implementation
                ?: throw PatchException("Injected $APPLY_REFRESH_RATE_METHOD has no implementation.")
            val insns = helperImpl.instructions
            val catchIdx = insns.size - 2
            if (catchIdx < 2 ||
                insns[catchIdx].opcode != Opcode.MOVE_EXCEPTION ||
                insns[catchIdx - 1].opcode != Opcode.RETURN_VOID
            ) {
                throw PatchException("Unexpected instruction layout in $APPLY_REFRESH_RATE_METHOD.")
            }
            helperImpl.addCatch(
                "Ljava/lang/Throwable;",
                helperImpl.newLabelForIndex(0),
                helperImpl.newLabelForIndex(catchIdx - 1),
                helperImpl.newLabelForIndex(catchIdx),
            )

            mainActivityClass.methods.add(helperMethod)
        }

        val target = BridgeActivityOnResumeFingerprint.methodOrNull
            ?: throw PatchException("Could not find BridgeActivity.onResume()V.")
        val targetImpl = target.implementation
            ?: throw PatchException("BridgeActivity.onResume()V has no implementation.")

        val alreadyHooked = targetImpl.instructions.any { ins ->
            val mr = (ins as? ReferenceInstruction)?.reference as? MethodReference
            mr != null &&
                mr.definingClass == MAIN_ACTIVITY_TYPE &&
                mr.name == APPLY_REFRESH_RATE_METHOD &&
                mr.parameterTypes.size == 1 &&
                mr.parameterTypes[0].toString() == ACTIVITY_TYPE &&
                mr.returnType == "V"
        }
        if (!alreadyHooked) {
            target.addInstructions(
                0,
                "invoke-static {p0}, $MAIN_ACTIVITY_TYPE->$APPLY_REFRESH_RATE_METHOD($ACTIVITY_TYPE)V",
            )
        }
    }
}
