package app.yologurt.patches.ebay.selling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.yologurt.patches.ebay.shared.Constants.COMPATIBILITY_EBAY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val HOME_ACTIVITY = "Lcom/ebay/mobile/home/impl/main/MainActivity;"
private const val SELLING_ACTIVITY = "Lcom/ebay/mobile/sellerhub/dashboard/selllandingpage/SellLandingPageActivity;"
private const val OPEN_METHOD = "patch_openSellingTab"

// Intent flags.
private const val LAUNCHED_FROM_HISTORY = "0x100000"
// CLEAR_TOP | SINGLE_TOP, the same flags the bottom bar uses to open Selling.
private const val SELLING_FLAGS = "0x24000000"

/** Home, which the launcher opens. */
internal object HomeActivityOnCreateFingerprint : Fingerprint(
    definingClass = HOME_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Opens Selling over Home the way the bottom bar does, so Back goes to Home. Only when the app is
 * started fresh from the launcher: links, notifications, shortcuts and returning from recents
 * open as usual.
 */
@Suppress("unused")
val openToSellingTabPatch = patch(
    name = "Open to Selling tab",
    description = "Opens the app on the Selling tab instead of Home when started from the launcher. Back goes to Home.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EBAY)
    category("Other")

    execute {
        val onCreate = HomeActivityOnCreateFingerprint.method
        val home = HomeActivityOnCreateFingerprint.classDef

        home.methods.add(
            ImmutableMethod(
                HOME_ACTIVITY,
                OPEN_METHOD,
                listOf(
                    ImmutableMethodParameter(HOME_ACTIVITY, null, null),
                    ImmutableMethodParameter("Landroid/os/Bundle;", null, null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(5),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        if-nez p1, :end
                        invoke-virtual { p0 }, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
                        move-result-object v0
                        if-eqz v0, :end
                        invoke-virtual { v0 }, Landroid/content/Intent;->getAction()Ljava/lang/String;
                        move-result-object v1
                        const-string v2, "android.intent.action.MAIN"
                        invoke-virtual { v2, v1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                        move-result v1
                        if-eqz v1, :end
                        const-string v1, "android.intent.category.LAUNCHER"
                        invoke-virtual { v0, v1 }, Landroid/content/Intent;->hasCategory(Ljava/lang/String;)Z
                        move-result v1
                        if-eqz v1, :end
                        invoke-virtual { v0 }, Landroid/content/Intent;->getData()Landroid/net/Uri;
                        move-result-object v1
                        if-nez v1, :end
                        invoke-virtual { v0 }, Landroid/content/Intent;->getFlags()I
                        move-result v1
                        const/high16 v2, $LAUNCHED_FROM_HISTORY
                        and-int/2addr v1, v2
                        if-nez v1, :end
                        new-instance v0, Landroid/content/Intent;
                        const-class v1, $SELLING_ACTIVITY
                        invoke-direct { v0, p0, v1 }, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
                        const/high16 v1, $SELLING_FLAGS
                        invoke-virtual { v0, v1 }, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;
                        invoke-virtual { p0, v0 }, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
                        const/4 v1, 0x0
                        invoke-virtual { p0, v1, v1 }, Landroid/app/Activity;->overridePendingTransition(II)V
                        :end
                        return-void
                    """
                )
            }
        )

        // Right after super.onCreate, while p1 is still the saved state.
        val superCall = onCreate.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER &&
                ((it as ReferenceInstruction).reference as MethodReference).name == "onCreate"
        }
        if (superCall < 0) throw PatchException("Could not find Home's onCreate")
        onCreate.addInstruction(
            superCall + 1,
            "invoke-static { p0, p1 }, $HOME_ACTIVITY->$OPEN_METHOD(${HOME_ACTIVITY}Landroid/os/Bundle;)V",
        )
    }
}
