package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// Adapted from gusruben/swiftkey-mods, GPL-3.0; Morphe integration by ElectroUndead.
// The upstream patch hardcodes obfuscated names from SwiftKey 9.13.17.6 (Lqc0/p; / Lqc0/d;),
// which do not exist in our 9.13.19.3 base. Types are therefore derived structurally:
// the branded content class is found by its toString anchor, the draw method is its only
// method returning a Drawable subtype it instantiates, and the "draw nothing" drawable is
// the instantiated subtype with no parameterized constructor that the stock method itself
// already returns when branding is off.
private object BrandedSpaceKeyContentToString : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("BrandedSpaceKeyContent"),
)

// Registers taken by a parameter list, plus p0 for `this`. Long and double take two.
private fun List<String>.parameterRegisterCount() = 1 + sumOf { if (it == "J" || it == "D") 2 else 1 }

@Suppress("unused")
val hideSpaceBarBrandingPatch = bytecodePatch(
    name = "Hide space bar logo",
    description = "Removes the Microsoft SwiftKey wordmark on the space bar when fewer than two languages are installed (the usual case). The space bar stays empty; the language name on the space bar with two or more languages is untouched.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(modsToolbarPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        val brandedType = BrandedSpaceKeyContentToString.method.definingClass
        val brandedClass = mutableClassDefBy(brandedType)

        // The method that decodes and draws the wordmark bitmap, in the same class as the
        // toString anchor above. It is the only method returning a drawable type whose
        // concrete subtypes it instantiates (the bitmap drawable and the empty drawable).
        val drawCandidates = brandedClass.methods.mapNotNull { method ->
            val returnType = method.returnType.toString()
            if (!returnType.startsWith("L") || method.implementation == null) return@mapNotNull null
            val instantiated = method.instructions
                .filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? TypeReference }
                .map { it.type.toString() }
                .distinct()
            val drawableImpls = instantiated.filter {
                classDefByOrNull(it)?.superclass?.toString() == returnType
            }
            if (drawableImpls.isEmpty()) null else Triple(method, returnType, drawableImpls)
        }
        if (drawCandidates.size != 1) {
            throw PatchException(
                "Expected exactly one branded space key draw method in $brandedType, found ${drawCandidates.size}",
            )
        }
        val (drawMethod, drawableType, drawableImpls) = drawCandidates.single()

        // The "draw nothing" drawable: an instantiated subtype with no parameterized
        // constructor. The bitmap drawable takes constructor arguments and is excluded.
        val emptyCandidates = drawableImpls.filter { impl ->
            classDefByOrNull(impl)!!.methods
                .filter { it.name == "<init>" }
                .all { it.parameterTypes.isEmpty() }
        }
        if (emptyCandidates.size != 1) {
            throw PatchException(
                "Expected exactly one empty space key drawable in $drawMethod, found $emptyCandidates",
            )
        }
        val emptyType = emptyCandidates.single()

        // The stock method returns this same empty drawable when branding is off, built via
        // the Drawable constructor; reproduce that exact construction instead of guessing.
        val drawableSuper = classDefByOrNull(drawableType)?.superclass?.toString()
        if (drawableSuper != "Landroid/graphics/drawable/Drawable;") {
            throw PatchException("Unexpected space key drawable superclass $drawableSuper for $drawableType")
        }
        val stockConstruction = drawMethod.instructions.any {
            it.opcode == Opcode.INVOKE_DIRECT &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass.toString() == drawableSuper && ref.name == "<init>" &&
                        ref.parameterTypes.isEmpty()
                } == true
        }
        if (!stockConstruction) {
            throw PatchException("Stock empty-drawable construction not found in $drawMethod")
        }

        val parameterTypes = drawMethod.parameterTypes.map(CharSequence::toString)
        if (drawMethod.implementation!!.registerCount <= parameterTypes.parameterRegisterCount()) {
            throw PatchException("No local register to use in $drawMethod")
        }

        drawMethod.addInstructions(
            0,
            """
                new-instance v0, $emptyType
                invoke-direct { v0 }, Landroid/graphics/drawable/Drawable;-><init>()V
                return-object v0
            """,
        )
    }
}
