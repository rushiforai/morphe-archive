package app.template.patches.sofascore.betting

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import app.template.patches.shared.hevalcontrols.hevalReturnNull
import app.template.patches.shared.hevalcontrols.previewPicturesPatch
import app.template.patches.sofascore.controls.SOFASCORE_CONTROLS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.eventHeadFlag
import app.template.patches.sofascore.controls.hevalFlagGetter
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal val HIDE_BETTING_CONTENT = HevalFeature(
    id = "sofascore.hide_betting_content",
    calm = true,
    name = "Hide betting and odds",
    description = "Hides odds and betting offers.",
    category = SofascoreControlsCategory.BETTING,
)

// A Heval Controls feature: every site below answers its stock value while the feature is off.
// Off in Manager by default, as before; on in Controls once the patch is selected.
@Suppress("unused")
val hideBettingContentPatch = sofascoreControls.featurePatch(
    HIDE_BETTING_CONTENT,
    // The Manager patch keeps its name and description; only the Patch settings row was reworded (2026-11-11).
    name = "Hide betting content",
    description = "Hides odds and betting content.",
    default = false,
    dependencies = setOf(previewPicturesPatch("sofascore", "hide_betting_content")),
) {
    // Validate every site before the first edit.
    val oddsEnabled = OddsEnabledFingerprint.method
    val oddsFlags = EVENT_HEAD_ODDS_FLAGS.map { eventHeadFlag(it) }
    val signUpLink = Bet365SignUpLinkFingerprint.method
    val promotionsEnabled = PromotionsEnabledFingerprint.method
    val oddsProvidersDisabled = OddsProvidersDisabledFingerprint.method
    val brandingReads = brandingConfigReads()

    // 1. The app-wide odds decision: every list, match page and settings check asks it.
    oddsEnabled.hevalReturnEarly(HIDE_BETTING_CONTENT.id, false)

    // 2. The match page's extra odds tabs and blocks (additional odds, odds comparison,
    //    recommended pre-match odds), which follow server flags instead of step 1. The getters
    //    have no local register, so the gate sits before their return.
    oddsFlags.forEach { it.hevalFlagGetter(HIDE_BETTING_CONTENT.id) }

    // 3. No Bet365 sign-up link: both callers (the Bet Boost tab and its claim button)
    //    already treat null as "no link" and leave the entry out.
    signUpLink.hevalReturnNull(HIDE_BETTING_CONTENT.id)

    // 4. The "Promotions" setting off: streaming, ticket and betting promotions.
    promotionsEnabled.hevalReturnEarly(HIDE_BETTING_CONTENT.id, false)

    // 5. Report odds providers as disabled, so the settings screen hides the odds row that
    //    step 1 leaves without effect.
    oddsProvidersDisabled.hevalReturnEarly(HIDE_BETTING_CONTENT.id, true)

    // 6. Sponsor branding (2026-12-14): every read of the branding config passes through
    //    SofascoreControls.sponsorBranding, which answers null while the switch is on. Each reader gets the
    //    config only after its own branding check (the getter's, inlined by R8 into most readers) and gets
    //    null when that check fails, so null takes the stock "no branding" path. The filter goes right
    //    after the sget-object and does not take the read's labels: the failed-check path, which jumps to
    //    the instruction after the read with null already in the register, stays as it is.
    brandingReads.forEach { (method, reads) ->
        // Back to front, so the earlier indices stay valid.
        reads.sortedByDescending { it.first }.forEach { (index, register) ->
            method.addInstructionsChecked(
                index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $SOFASCORE_CONTROLS->sponsorBranding(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                    check-cast v$register, $BRANDING_CONFIG
                """,
            )
        }
    }
}

/**
 * The reads of the branding config's static field, per method: (index of the sget-object, its
 * register). Methods that also write the field (the store and the refresh worker) are left out.
 */
private fun BytecodePatchContext.brandingConfigReads(): List<Pair<MutableMethod, List<Pair<Int, Int>>>> {
    val fields = mutableListOf<String>()
    classDefForEach { classDef ->
        classDef.staticFields.filter { it.type == BRANDING_CONFIG }.forEach { fields += "${classDef.type}->${it.name}" }
    }
    val field = fields.singleOrNull() ?: throw PatchException("Expected one static $BRANDING_CONFIG field, found $fields")
    val (owner, name) = field.split("->")

    fun Instruction.touches(opcode: Opcode) = this.opcode == opcode &&
        ((this as ReferenceInstruction).reference as FieldReference).let {
            it.definingClass == owner && it.name == name && it.type == BRANDING_CONFIG
        }

    val readers = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/template/extension/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val insns = method.implementation?.instructions ?: return@forEach
            if (insns.any { it.touches(Opcode.SGET_OBJECT) } && insns.none { it.touches(Opcode.SPUT_OBJECT) }) {
                readers += classDef to method
            }
        }
    }
    if (readers.isEmpty()) throw PatchException("Hide betting content: nothing reads $field")

    return readers.map { (classDef, method) ->
        val mutable = mutableClassDefBy(classDef).methods.single {
            it.name == method.name && it.returnType == method.returnType &&
                it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
        }
        val insns = mutable.instructions
        val reads = insns.indices.filter { insns[it].touches(Opcode.SGET_OBJECT) }.map { i ->
            val register = (insns[i] as OneRegisterInstruction).registerA
            // move-result-object and check-cast take 8-bit registers.
            if (register > 255) throw PatchException("${mutable.definingClass}->${mutable.name} reads the branding config into v$register")
            if (insns[i + 1].opcode in setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION)) {
                throw PatchException("${mutable.definingClass}->${mutable.name}: cannot filter the branding read at $i")
            }
            i to register
        }
        mutable to reads
    }
}
