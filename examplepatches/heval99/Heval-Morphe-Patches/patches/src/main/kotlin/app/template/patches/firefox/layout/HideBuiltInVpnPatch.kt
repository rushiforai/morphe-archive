package app.template.patches.firefox.layout

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.firefoxClass
import app.template.patches.firefox.shared.insns
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.params
import app.template.patches.firefox.shared.readClass
import app.template.patches.firefox.shared.smali
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val VPN_MENU_ITEM_PROVIDER = "Lorg/mozilla/fenix/ipprotection/VpnMenuItemProvider;"
private const val VPN_PROMPT_REPOSITORY = "Lorg/mozilla/fenix/ipprotection/store/DefaultIPProtectionPromptRepository;"
private const val VPN_ELIGIBILITY_HELPER = "morpheVpnEligibilityWhileInUse"

/** The classes that show a VPN entry when the VPN's state says "eligible". */
private val VPN_ENTRY_CLASSES = listOf(
    VPN_MENU_ITEM_PROVIDER, // main menu and menu customisation
    "Lorg/mozilla/fenix/settings/SettingsFragment;", // the VPN row
    "Lorg/mozilla/fenix/settings/trustpanel/TrustPanelFragment;", // the panel behind the address bar's shield
)

private const val MENU_BINDING = "Lorg/mozilla/fenix/components/menu/IPProtectionMenuBindingKt;"

// IPProtectionStatus in ordinal order: from FIRST_STATUS_IN_USE on, the VPN has been switched on.
private val VPN_STATUSES = listOf(
    "Unavailable", "Uninitialized", "AwaitingService", "AuthRequired", "Disabled",
    "Activating", "Enabled", "DataLimitReached", "ConnectionError",
)
private const val FIRST_STATUS_IN_USE = "Activating"

@Suppress("unused")
val hideBuiltInVpnPatch = bytecodePatch(
    name = "Hide built-in VPN",
    description = "Hides the built-in VPN and its promo while the VPN is off.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)

    execute {
        // ── 1. What the entries ask: the state's eligibility ────────────────────────────────
        //  The state class, its eligibility field and the status function are renamed by R8, so
        //  they are read from the kept classes that use them.
        val menuItem = firefoxClass(VPN_MENU_ITEM_PROVIDER).methods.singleOrNull { it.name == "ipProtectionMenuItem" }
            ?: throw PatchException("$VPN_MENU_ITEM_PROVIDER->ipProtectionMenuItem not found")
        val state = menuItem.params().singleOrNull()
            ?: throw PatchException("$VPN_MENU_ITEM_PROVIDER->ipProtectionMenuItem does not take the VPN state")
        val eligibility = menuItem.insns()
            .firstOrNull { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == state }?.fieldRef()
            ?: throw PatchException("$VPN_MENU_ITEM_PROVIDER->ipProtectionMenuItem reads nothing from $state")
        val status = concreteMethod(MENU_BINDING, "toMenuState", listOf(state)).insns().firstNotNullOfOrNull { insn ->
            insn.methodRef()?.takeIf {
                insn.opcode == Opcode.INVOKE_STATIC && it.parameterTypes.map(CharSequence::toString) == listOf(state)
            }
        } ?: throw PatchException("$MENU_BINDING->toMenuState does not ask for the VPN status")
        val statuses = readClass(status.returnType).methods.single { it.name == "<clinit>" }.insns()
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        if (statuses != VPN_STATUSES) throw PatchException("The VPN statuses changed: $statuses")

        // ── 2. Helper: the real eligibility while the VPN is on, else null (not eligible) ────
        //  The VPN itself keeps its real state: a running VPN keeps its entries, so it can be
        //  switched off, and the toolbar icon and the data limit message stay stock.
        val helper = ImmutableMethod(
            VPN_MENU_ITEM_PROVIDER,
            VPN_ELIGIBILITY_HELPER,
            listOf(ImmutableMethodParameter(state, null, null)),
            eligibility.type,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructionsWithLabelsChecked(
                0,
                """
                    invoke-static {p0}, ${status.smali()}
                    move-result-object v0
                    invoke-virtual {v0}, Ljava/lang/Enum;->ordinal()I
                    move-result v0
                    const/4 v1, 0x${VPN_STATUSES.indexOf(FIRST_STATUS_IN_USE)}
                    if-ge v0, v1, :in_use
                    const/4 v0, 0x0
                    return-object v0
                    :in_use
                    iget-object v0, p0, ${eligibility.smali()}
                    return-object v0
                """,
            )
        }
        firefoxClass(VPN_MENU_ITEM_PROVIDER).methods.add(helper)

        // ── 3. Menu, Settings and site panel ask the helper ─────────────────────────────────
        VPN_ENTRY_CLASSES.forEach { askHelper(it, eligibility, helper) }

        // ── 4. The VPN introduction sheet never opens ───────────────────────────────────────
        concreteMethod(VPN_PROMPT_REPOSITORY, "canShowIPProtectionPrompt", emptyList()).returnEarly(false)
    }
}

/** Replaces the only read of [eligibility] in [type] (outside [helper] itself) with a [helper] call. */
private fun BytecodePatchContext.askHelper(type: String, eligibility: FieldReference, helper: MethodReference) {
    val sites = firefoxClass(type).methods.filter { it.name != helper.name }.flatMap { method ->
        method.insns().withIndex()
            .filter { it.value.opcode == Opcode.IGET_OBJECT && it.value.fieldRef()?.smali() == eligibility.smali() }
            .map { method to it.index }
    }
    val (method, index) = sites.singleOrNull()
        ?: throw PatchException("$type reads the VPN eligibility ${sites.size} times, expected 1")
    val insns = method.insns()
    val read = insns[index] as TwoRegisterInstruction
    // eligibility == Eligible: null is only safe because Intrinsics.areEqual takes it.
    val eligible = insns.getOrNull(index + 1)?.takeIf { it.opcode == Opcode.SGET_OBJECT }
    val eligibleOwner = eligible?.fieldRef()?.definingClass
    val equal = insns.getOrNull(index + 2)?.takeIf { it.opcode == Opcode.INVOKE_STATIC } as? FiveRegisterInstruction
    if (eligibleOwner == null || eligibility.type !in readClass(eligibleOwner).interfaces || equal == null ||
        equal.methodRef()?.let { it.returnType == "Z" && it.parameterTypes.all { p -> p.toString() == "Ljava/lang/Object;" } } != true ||
        equal.registerCount != 2 || equal.registerC != read.registerA ||
        equal.registerD != (eligible as OneRegisterInstruction).registerA
    ) {
        throw PatchException("$type->${method.name} does not compare the VPN eligibility at once")
    }
    val (value, state) = read.registerA to read.registerB
    method.replaceInstruction(index, "invoke-static/range {v$state .. v$state}, ${helper.smali()}")
    method.addInstructionChecked(index + 1, "move-result-object v$value")
}
