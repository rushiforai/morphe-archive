package app.template.patches.firefox.misc.dns

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.firefox.shared.SETTINGS
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.insns
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.moveResultRegister
import app.template.patches.firefox.shared.readClass
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.dns.DNS_FILTER_DESCRIPTION
import app.template.patches.shared.misc.dns.DNS_FILTER_PATCH_NAME
import app.template.patches.shared.misc.dns.dnsFilterOptions
import app.template.patches.shared.misc.dns.forceGeckoViewDns
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val SETTINGS_FRAGMENT = "Lorg/mozilla/fenix/settings/SettingsFragment;"
private const val PREFERENCE = "Landroidx/preference/Preference;"

// How far after the getter call the setVisible(Z) call may sit (move-result and any casts).
private const val SET_VISIBLE_WINDOW = 10

@Suppress("unused")
val dnsFilterPatch = bytecodePatch(
    name = DNS_FILTER_PATCH_NAME,
    description = DNS_FILTER_DESCRIPTION,
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)

    val options = dnsFilterOptions()

    execute {
        val url = options.url
        val strict = options.strict

        // 1. GeckoView: the TRR mode, resolver and exceptions are pinned (shared with Focus).
        forceGeckoViewDns(url, strict)

        // 2. Settings.getDohSettingsMode(): the stored choice reads as Max (TRR only) or Increased
        //  (TRR first) protection, so the engine settings and everything else Fenix derives from
        //  it agree with what Gecko really does. Fenix's ProtectionLevel classes map to the current
        //  (possibly obfuscated) enum constants, so resolve them instead of naming the enum.
        val getMode = concreteMethod(SETTINGS, "getDohSettingsMode", emptyList())
        val modeType = getMode.returnType
        fun modeConstant(level: String): String {
            val levelClass = readClass("Lorg/mozilla/fenix/settings/doh/ProtectionLevel\$$level;")
            val method = levelClass.methods.singleOrNull {
                it.name == "toDohSettingsMode" && it.parameterTypes.isEmpty()
            } ?: throw PatchException("$level has no toDohSettingsMode()")
            val field = method.insns().firstOrNull {
                it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.type == modeType
            }?.fieldRef() ?: throw PatchException("$level.toDohSettingsMode() does not return $modeType")
            return field.name
        }
        val level = modeConstant(if (strict) "Max" else "Increased")
        getMode.addInstructionsChecked(
            0,
            """
                sget-object v0, $modeType->$level:$modeType
                return-object v0
            """,
        )

        // 3. Settings screen: the "DNS over HTTPS" entry is hidden. onResume sets its visibility
        //  from Settings.getShowDohEntryPoint(); 162.0 calls the getter instead of reading the
        //  delegate field, so force the boolean it passes to setVisible false (the preference
        //  stays in the screen, so nothing that looks it up breaks). Fail closed if the call or
        //  the setVisible chain is missing: the entry must not silently stay visible.
        val onResume = concreteMethod(SETTINGS_FRAGMENT, "onResume", emptyList())
        val insns = onResume.insns()
        val calls = insns.indices.filter { i ->
            insns[i].methodRef()?.let {
                it.definingClass == SETTINGS && it.name == "getShowDohEntryPoint" &&
                    it.parameterTypes.isEmpty() && it.returnType == "Z"
            } == true
        }
        val read = calls.singleOrNull()
            ?: throw PatchException("$SETTINGS_FRAGMENT->onResume: expected one Settings.getShowDohEntryPoint call, found ${calls.size}")
        val setVisible = (read + 1..minOf(read + SET_VISIBLE_WINDOW, insns.lastIndex)).firstOrNull { i ->
            insns[i].methodRef()?.let { it.name == "setVisible" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") } == true
        } ?: throw PatchException("$SETTINGS_FRAGMENT->onResume: no setVisible(Z) after the getShowDohEntryPoint call")
        val owner = insns[setVisible].methodRef()!!.definingClass
        if (owner != PREFERENCE) throw PatchException("$SETTINGS_FRAGMENT->onResume: setVisible is on $owner, not $PREFERENCE")
        val visible = onResume.moveResultRegister(setVisible - 1)
        if ((insns[setVisible] as FiveRegisterInstruction).registerD != visible) {
            throw PatchException("$SETTINGS_FRAGMENT->onResume: setVisible does not take the getShowDohEntryPoint value")
        }
        onResume.requireNoBranchTargetAt(setVisible, "DoH entry visibility")
        onResume.addInstructionChecked(setVisible, if (visible < 16) "const/4 v$visible, 0x0" else "const/16 v$visible, 0x0")
    }
}
