package app.template.patches.niagara.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_NIAGARA
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide promotions"
internal const val HOME_TILES = "Lapp/template/extension/niagara/HomeTiles;"

/** The tiles HomeTiles.isHidden hides. Every other one stays, see the app notes. */
internal val HIDDEN_HOME_TILES = listOf(
    "PRO_PROMOTION",
    "CHANGELOG",
    "PRICE_CHANGES",
    "APP_USE_SURVEY",
    "WELLBEING_INITIATIVE_FIRST_SURVEY",
    "USAGE_BREAKER_SURVEY",
    "DISCOVERY_CHANNEL_SURVEY",
)

// The enum of all tiles. Its names are renamed by R8 as fields, but not as text.
internal object HomeTileFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("discovery_channel_survey", "price_changes"),
)

/**
 * Niagara shows its tips, warnings and offers as tiles on the home screen. One method adds or removes a
 * tile: it starts by asking the tile's owner whether it should show. For the listed ones it now returns
 * first, so they are never added.
 */
@Suppress("unused")
val hidePromotionsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the Pro offer, changelog, price change and survey tiles on the home screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)
    extendWith("extensions/niagara.mpe")

    execute {
        val tile = HomeTileFingerprint.classDef.type
        val names = HomeTileFingerprint.method.implementation!!.instructions
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
        (HIDDEN_HOME_TILES - names).let { if (it.isNotEmpty()) throw PatchException("$PATCH: $tile has no $it") }

        val found = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            classDef.methods.filter { it.updatesTile(tile) }.forEach { found += classDef to it }
        }
        val (owner, update) = found.singleOrNull()
            ?: throw PatchException("$PATCH: expected one method that updates a tile, found ${found.map { "${it.first.type}->${it.second.name}" }}")

        mutableClassDefBy(owner).methods.single { it.name == update.name && it.updatesTile(tile) }.apply {
            // v0 is written by the stock code before it is read.
            addInstructionsWithLabelsChecked(
                0,
                """
                    invoke-static {p1}, $HOME_TILES->isHidden(Ljava/lang/Enum;)Z
                    move-result v0
                    if-eqz v0, :stock
                    return-void
                """,
                ExternalLabel("stock", getInstruction(0)),
            )
        }
    }
}

/** (tile, owner)V that starts with owner.shouldShow(tile). */
private fun Method.updatesTile(tile: String): Boolean {
    val parameters = parameterTypes.map(CharSequence::toString)
    if (returnType != "V" || parameters.size != 2 || parameters[0] != tile) return false
    val first = implementation?.instructions?.firstOrNull() ?: return false
    val call = (first as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return first.opcode == Opcode.INVOKE_INTERFACE && call.definingClass == parameters[1] && call.returnType == "Z" &&
        call.parameterTypes.map(CharSequence::toString) == listOf(tile)
}
