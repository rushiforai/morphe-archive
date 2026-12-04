package app.czyeru.patches.tiktok.interaction.favorites

import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.czyeru.util.addInstructionsAtControlFlowLabel
import app.czyeru.util.getReference
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION = "Lapp/czyeru/extension/tiktok/favorites/QuickSaveTen;"
private const val NAME = "Ten quick-save collections"

/** Builds and shows the popup from the loaded collections (`X.1RCX.accept`). */
internal object QuickSaveShowFingerprint : Fingerprint(
    name = "accept",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("QuickFavoriteManager@2914.showQuickFavoriteDialog\$1"),
)

/** Loads the covers of the popup's rows ahead of it (`X.0IpS.accept`). */
private object QuickSaveCoverPreloadFingerprint : Fingerprint(
    name = "accept",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("QuickFavoriteManager@2914.preloadCollectionCovers\$1"),
)

/** Every Kotlin take(n) call: (Iterable, int) to List. */
private fun Method.takes() = implementation!!.instructions.withIndex().filter { (_, instruction) ->
    instruction.opcode == Opcode.INVOKE_STATIC && instruction.getReference<MethodReference>()?.let {
        it.returnType == "Ljava/util/List;" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Iterable;", "I")
    } == true
}.map { it.index }

/** Replaces the whole call, since the register holding 3 is read elsewhere too. */
private fun MutableMethod.replaceTakes(expected: Int) {
    val calls = takes()
    if (calls.size != expected) {
        throw PatchException("$NAME: expected $expected list limits in $definingClass->$name, found ${calls.size}.")
    }
    calls.forEach { index ->
        val list = (implementation!!.instructions.elementAt(index) as FiveRegisterInstruction).registerC
        replaceInstruction(
            index,
            "invoke-static {v$list}, $EXTENSION->first(Ljava/lang/Iterable;)Ljava/util/List;",
        )
    }
}

/** The compare of the list's size with 4 that picks the panel's last row. */
private fun Method.seeAllCompare(): Int {
    val code = implementation!!.instructions.toList()
    return code.indices.filter { index ->
        if (code[index].opcode != Opcode.IF_LT && code[index].opcode != Opcode.IF_GE) return@filter false
        val four = (code[index] as TwoRegisterInstruction).registerB
        val load = code.subList(maxOf(0, index - 8), index).lastOrNull {
            it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == four
        }
        (load as? WideLiteralInstruction)?.wideLiteral == 4L
    }.singleOrNull() ?: throw PatchException("$NAME: no single compare picks the panel's last row.")
}

/** Passes the popup's collections through the extension. Shared with the pin patch, so it is added once. */
internal val quickSaveListHookPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        QuickSaveShowFingerprint.method.replaceTakes(2)
        QuickSaveCoverPreloadFingerprint.method.replaceTakes(1)
    }
}

@Suppress("unused")
val quickSaveTenPatch = bytecodePatch(
    name = NAME,
    description = "Shows up to 10 recent collections instead of 3 when you hold the Favorites button, or any number " +
        "from 3 to 15. " +
        "On by default. Turn it off in Erudite settings > Collections.",
    default = true,
) {
    dependsOn(quickSaveListHookPatch)

    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        val show = QuickSaveShowFingerprint.method
        val panel = show.quickFavoritePanelField { classDefByOrNull(it) }
            ?: throw PatchException("$NAME: the popup's field was not found.")
        // Its touch handling, which the Favorites button calls too.
        val touch = mutableClassDefBy(panel.type).methods.singleOrNull {
            it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
        } ?: throw PatchException("$NAME: the popup's touch handling was not found.")

        val compare = show.seeAllCompare()
        val size = (show.implementation!!.instructions.elementAt(compare) as TwoRegisterInstruction).registerA
        show.addInstructionsAtControlFlowLabel(
            compare,
            """
                invoke-static/range {v$size .. v$size}, $EXTENSION->sizeForSeeAll(I)I
                move-result v$size
            """,
        )

        // Nothing is live at a return-void, so v0 is free there.
        show.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }.asReversed().forEach { index ->
                show.addInstructionsAtControlFlowLabel(
                    index,
                    "sget-object v0, $panel\ninvoke-static {v0}, $EXTENSION->onShown(Ljava/lang/Object;)V",
                )
            }

        touch.addInstruction(
            0,
            "invoke-static/range {p0 .. p1}, $EXTENSION->onTouch(Ljava/lang/Object;Landroid/view/MotionEvent;)V",
        )

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->enableQuickSaveTen()V",
        )
    }
}
