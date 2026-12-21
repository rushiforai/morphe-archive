package app.template.patches.yahoosports.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_YAHOO_SPORTS
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Yahoo Sports serves GAM and Taboola ads through Yahoo's sponsored-moments SDK, always inside
 * SportsAdCardView, and IMA pre-rolls through the Verizon Media player. MobileAds, the
 * SponsoredMoments initializer and the generic config delegate are not touched.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads."
) {
    compatibleWith(COMPATIBILITY_YAHOO_SPORTS)

    execute {
        // 1. Every ad card hides itself instead of building and loading its ad view. CardCtrl
        // sets VISIBLE before setData, so GONE here is final.
        SportsAdCardViewSetDataFingerprint.method.addInstructionsChecked(
            0,
            """
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                return-void
            """,
        )

        // 2. The sponsored-moments ad switch getters (12.31.0: Taboola native pencil, GAM pencils)
        // answer false. Fail loudly if R8 ever inlines them all away.
        val switches = AdConfigManagerClinitFingerprint.classDef.methods.filter { method ->
            AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                AccessFlags.FINAL.isSet(method.accessFlags) &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "Z" &&
                method.parameterTypes.isEmpty() &&
                method.implementation != null
        }
        if (switches.isEmpty()) {
            throw PatchException("Disable ads: no ad switch getter found on the sponsored-moments config manager")
        }
        switches.forEach { it.returnEarly(false) }

        // 2b. The Taboola stream ad view reads its switch inline (12.31.0): the first boolean it
        // unboxes after reading the manager's property array is forced to false, so the view
        // hides itself as it does when the switch is off.
        val managerType = AdConfigManagerClinitFingerprint.classDef.type
        TaboolaStreamAdViewSetDataFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val propertyRead = code.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    // The array of Kotlin property objects; its element type is R8-renamed, so only
                    // the owner class and "an object array" are checked.
                    ((insn as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == managerType && it.type.startsWith("[L")
                    }
            }
            val unbox = if (propertyRead < 0) -1 else (propertyRead until minOf(code.size, propertyRead + 8)).firstOrNull { i ->
                code[i].opcode == Opcode.INVOKE_VIRTUAL &&
                    ((code[i] as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == "Ljava/lang/Boolean;" && it.name == "booleanValue"
                    }
            } ?: -1
            val move = code.getOrNull(unbox + 1)
            if (unbox < 0 || move?.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("Disable ads: Taboola stream ad switch read not found in ${definingClass}.setData")
            }
            addInstructionChecked(unbox + 2, "const/4 v${(move as OneRegisterInstruction).registerA}, 0x0")
        }

        // 3. Videos carry no IMA ad tag, so no pre-roll is requested.
        SapiMediaItemGetAdTagUriFingerprint.method.addInstructionsChecked(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
