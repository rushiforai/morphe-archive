package app.yologurt.patches.ebay.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val LOOKING_GLASS = "Lcom/ebay/mobile/discovery/graphql/lookingGlass/"
private const val ICON_PILL = "${LOOKING_GLASS}fragment/IconNavigationPillFragment;"
private const val PILL = "${LOOKING_GLASS}fragment/NavigationPillFragment;"
private const val PILL_TILE = "Lcom/ebay/mobile/discovery/navigationbar/ui/NavigationBarTileUiState\$IconAndLabel;"
private const val ICON_NAME = "${LOOKING_GLASS}type/NavigationIconName;"
private const val PILL_THEME = "${LOOKING_GLASS}type/NavigationPillTheme;"
internal const val FRAGMENTS = "${LOOKING_GLASS}fragment/"

private const val HIDE_PILL_METHOD = "patch_hideHomePill"

private fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.readRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

private fun String.smaliEscaped() = replace("\\", "\\\\").replace("\"", "\\\"")

/**
 * The code that builds the pill row under the search bar on Home. It walks the pills the server
 * sends and skips any pill that is not an icon pill, by a null check right after getting it.
 * The row's validator also gets each icon pill, but it builds no tiles, so it is ruled out by
 * the tile it builds (IconAndLabel).
 */
internal object HomePillRowFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = List(4) { "Ljava/lang/Object;" },
    custom = { method, classDef ->
        val calls = method.implementation?.instructions?.mapNotNull { it.methodRef() }.orEmpty()
        classDef.type.startsWith(
            "Lcom/ebay/mobile/discovery/moduledelegates/bx/home/navigationbar/NavigationBarModuleTransformer",
        ) && calls.any { it.name == "getIconNavigationPillFragment" && it.returnType == ICON_PILL } &&
            calls.any { it.definingClass == PILL_TILE && it.name == "<init>" }
    }
)

/** Every module of the Home feed (and eBay's other feeds) is checked here before it is laid out. */
internal object ModuleValidateFingerprint : Fingerprint(
    definingClass = "Lcom/ebay/mobile/fresco/engine/data/ContentWireModuleValidatorExtKt;",
    name = "validate",
    returnType = "Z",
)

/**
 * Adds a check to the pill loop that asks patch_hideHomePill about every pill, and takes the loop's
 * own skip branch for a pill it should hide, so the pill is never built and the row closes up.
 * Both Home patches share it, so the check and the method are added once.
 * Returns the method, which answers false until rules are added with [addHomePillRule].
 */
private fun homePillMethod(): MutableMethod {
    val loop = HomePillRowFingerprint.method
    val pillClass = HomePillRowFingerprint.classDef
    pillClass.methods.firstOrNull { it.name == HIDE_PILL_METHOD }?.let { return it }

    val code = loop.instructions.toList()
    val call = code.indexOfFirst {
        it.methodRef()?.let { ref -> ref.name == "getIconNavigationPillFragment" && ref.returnType == ICON_PILL } == true
    }
    if (call < 0 || call + 4 >= code.size) throw PatchException("Could not find the Home pill loop")

    // move-result-object vPill, then if-eqz vPill, :skip
    val result = code[call + 1]
    val check = code[call + 2]
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT || check.opcode != Opcode.IF_EQZ) {
        throw PatchException("The Home pill loop has changed")
    }
    val pill = (result as OneRegisterInstruction).registerA
    if ((check as OneRegisterInstruction).registerA != pill) throw PatchException("The Home pill loop has changed")
    val skipIndex = (check as BuilderOffsetInstruction).target.location.index

    // A free register: the call after the null check doesn't read it and its result replaces it.
    val next = code[call + 3]
    val nextResult = code[call + 4]
    if (next.methodRef() == null || nextResult.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("The Home pill loop has changed")
    }
    val scratch = (nextResult as OneRegisterInstruction).registerA
    if (scratch == pill || scratch in next.readRegisters()) throw PatchException("The Home pill loop has changed")

    val method = ImmutableMethod(
        pillClass.type,
        HIDE_PILL_METHOD,
        listOf(ImmutableMethodParameter(ICON_PILL, null, null)),
        "Z",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(4),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
    pillClass.methods.add(method)

    val invoke = if (pill < 16) "invoke-static { v$pill }" else "invoke-static/range { v$pill .. v$pill }"
    loop.addInstructionsWithLabels(
        call + 3,
        """
            $invoke, ${pillClass.type}->$HIDE_PILL_METHOD($ICON_PILL)Z
            move-result v$scratch
            if-nez v$scratch, :patch_skip
        """,
        ExternalLabel("patch_skip", skipIndex),
    )
    return method
}

/**
 * Hides a Home pill when it is eBay's Live pill ([live]: its own LIVECOMMERCE icon or BRANDED_LIVE theme)
 * or its whole label is one of [labels] (case is ignored). Pills are never matched by position,
 * so a pill that doesn't match stays.
 */
internal fun addHomePillRule(live: Boolean, labels: List<String>) {
    if (!live && labels.isEmpty()) return

    val liveChecks = if (live) {
        """
            invoke-interface { p0 }, $ICON_PILL->getIconName()$ICON_NAME
            move-result-object v0
            sget-object v1, $ICON_NAME->LIVECOMMERCE:$ICON_NAME
            if-eq v0, v1, :patch_hide
            invoke-interface { p0 }, $ICON_PILL->getTheme()$PILL_THEME
            move-result-object v0
            sget-object v1, $PILL_THEME->BRANDED_LIVE:$PILL_THEME
            if-eq v0, v1, :patch_hide
        """
    } else ""

    val labelChecks = if (labels.isNotEmpty()) {
        val compares = labels.joinToString("\n") {
            """
                const-string v1, "${it.smaliEscaped()}"
                invoke-virtual { v0, v1 }, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
                move-result v1
                if-nez v1, :patch_hide
            """
        }
        """
            invoke-interface { p0 }, $ICON_PILL->getNavigationPillFragment()$PILL
            move-result-object v0
            if-eqz v0, :patch_none
            iget-object v0, v0, $PILL->label:Ljava/lang/String;
            if-eqz v0, :patch_none
            invoke-virtual { v0 }, Ljava/lang/String;->trim()Ljava/lang/String;
            move-result-object v0
            $compares
        """
    } else ""

    homePillMethod().addInstructionsWithLabels(
        0,
        """
            $liveChecks
            $labelChecks
            :patch_none
            goto :patch_next
            :patch_hide
            const/4 v0, 0x1
            return v0
        """,
        ExternalLabel("patch_next", 0),
    )
}

/**
 * Drops the Home modules whose data implements any of [fragmentTypes] before they are laid out.
 * A module that fails this check gets no place in the feed at all, so it leaves no gap.
 */
internal fun dropHomeModules(fragmentTypes: List<String>) {
    // validate(delegate, validator, wireModel, moduleId): p2 is the module's data.
    val checks = fragmentTypes.joinToString("\n") {
        """
            instance-of v0, p2, $it
            if-nez v0, :patch_drop
        """
    }
    ModuleValidateFingerprint.method.addInstructionsWithLabels(
        0,
        """
            $checks
            goto :patch_next
            :patch_drop
            const/4 v0, 0x0
            return v0
        """,
        ExternalLabel("patch_next", 0),
    )
}
