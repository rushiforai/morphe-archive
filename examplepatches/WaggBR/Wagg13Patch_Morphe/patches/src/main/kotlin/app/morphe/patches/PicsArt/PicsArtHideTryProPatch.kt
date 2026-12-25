package app.morphe.patches.picsart

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val picsartHideTryProPatch = bytecodePatch(
    name = "Hide Try PRO button",
    description = "Removes the \"Try PRO\" pill from the home toolbar and the create tab.",
    default = true,
) {
    dependsOn(picsartBypassSignatureCheckPatch)
    compatibleWith(COMPATIBILITY_PICSART)

    execute {
        // shouldShowBadge(tab): suspend fun returning Boolean (boxed). Every caller
        // (home toolbar, toolbar manager, create flow) skips building the badge on false.
        // 31.2.6 successor: Lmyobfuscated/ge0/b;->a(String, ContinuationImpl)Object.
        ShouldShowSubsBadgeFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """
        )

        // 31.2.6 split gate (T2b Q1): ge0/b.a only gates surfaces that pre-check
        // through it. The create-tab path (AO/b.r -> de0/e.f) and the home pill
        // builder (de0/e.d) are driven by the un-tab-gated BadgeInfo resolver
        // instead, so neutralize both in this same patch (hard-coded anchors,
        // DarkMode style) or they would still show the badge standalone.
        val badgeHelper = mutableClassDefBy("Lmyobfuscated/de0/e;")

        // de0/e.f(View, String, Xo0/a, ContinuationImpl)Object: suspend fun
        // returning Unit (boxed); early-return Unit so it never shows the badge.
        // Unit singleton in 31.2.6 is Lmyobfuscated/Io0/t;->a (dexdump field@3653).
        val showBadgeMethod = badgeHelper.methods.single { method ->
            method.name == "f" &&
                method.returnType == "Ljava/lang/Object;" &&
                method.parameterTypes.map { it.toString() } == listOf(
                    "Landroid/view/View;",
                    "Ljava/lang/String;",
                    "Lmyobfuscated/Xo0/a;",
                    "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
                )
        }
        val firstInstruction = showBadgeMethod.implementation?.instructions?.firstOrNull()
        val alreadyReturnsUnit = firstInstruction?.opcode == Opcode.SGET_OBJECT &&
            firstInstruction.getReference<FieldReference>()?.let { reference ->
                reference.definingClass == "Lmyobfuscated/Io0/t;" && reference.name == "a"
            } == true
        if (!alreadyReturnsUnit) {
            showBadgeMethod.addInstructions(
                0,
                """
                    sget-object v0, Lmyobfuscated/Io0/t;->a:Lmyobfuscated/Io0/t;
                    return-object v0
                """
            )
        }

        // de0/e.d(Context, String, Xo0/a, ContinuationImpl)Object: builds the
        // badge view; early-return null (callers null-check the result).
        val buildBadgeMethod = badgeHelper.methods.single { method ->
            method.name == "d" &&
                method.returnType == "Ljava/lang/Object;" &&
                method.parameterTypes.map { it.toString() } == listOf(
                    "Landroid/content/Context;",
                    "Ljava/lang/String;",
                    "Lmyobfuscated/Xo0/a;",
                    "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
                )
        }
        buildBadgeMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}
