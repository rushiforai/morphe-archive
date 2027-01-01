package app.morphe.patches.googleapp.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FIRST_RUN_DONE_STR = "isFirstRunDone"
private const val TABBED_CCT_STR = "isTabbedCctAvailable"
private const val MIN_CCT_VERSION = 5

/**
 * Google App gates "Open web pages in the app" (Chrome Custom Tabs) on Chrome's proprietary
 * CustomTabsService.extraCommand calls ("getSignature" version >= 5 and "isFirstRunDone" == true).
 * Chrome restricts those extraCommands to Google-signed first-party apps, so a side-by-side clone
 * receives null/false, graying out the setting and falling back to full Chrome tabs.
 *
 * Standard AndroidX Chrome Custom Tabs (ACTION_VIEW + EXTRA_SESSION) still work for third-party
 * apps. This patch satisfies the minimum availability check (isFirstRunDone = true, version >= 5)
 * without claiming higher proprietary API levels (e.g. >= 7 ampcct or >= 26 features).
 */
@Suppress("unused")
val enableInAppCustomTabsPatch = patch(
    name = "Enable in-app Custom Tabs (experimental)",
    description = "Unlocks the 'Open web pages in the app' setting in Discover by bypassing Chrome's first-party extraCommand availability check (isFirstRunDone and API version >= 5) so cards can open as Chrome Custom Tabs instead of regular Chrome tabs.",
    default = false,
) {
    compatibleWith(Compatibility(packageName = "com.google.android.googlequicksearchbox", name = "Google"))

    execute {
        val targetClassDef = classDefByStrings(TABBED_CCT_STR).firstOrNull { classDef ->
            classDef.methods.any { method ->
                val insns = method.implementation?.instructions ?: return@any false
                var hasFirstRun = false
                var hasTabbed = false
                for (insn in insns) {
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    when (((insn as ReferenceInstruction).reference as? StringReference)?.string) {
                        FIRST_RUN_DONE_STR -> hasFirstRun = true
                        TABBED_CCT_STR -> hasTabbed = true
                    }
                }
                hasFirstRun && hasTabbed
            }
        } ?: throw PatchException("Could not find Chrome Custom Tabs availability checker")

        val mutableClass = mutableClassDefBy(targetClassDef)
        val fetchMethod = mutableClass.methods.firstOrNull { method ->
            val insns = method.instructions
            insns.any { it.stringOrNull() == FIRST_RUN_DONE_STR } &&
                insns.any { it.stringOrNull() == TABBED_CCT_STR }
        } ?: throw PatchException("Could not find availability fetch method in ${targetClassDef.type}")

        val insns = fetchMethod.instructions
        val tabbedIdx = insns.indexOfFirst { it.stringOrNull() == TABBED_CCT_STR }
        if (tabbedIdx < 0) {
            throw PatchException("Missing $TABBED_CCT_STR in ${targetClassDef.type}.${fetchMethod.name}")
        }

        // Before "isTabbedCctAvailable", the proto builder stores boolean isFirstRunDone (e.g. Ldfve;.d:Z).
        val firstRunPutIdx = (0 until tabbedIdx).lastOrNull { insns[it].opcode == Opcode.IPUT_BOOLEAN }
            ?: throw PatchException("Could not find isFirstRunDone IPUT_BOOLEAN in ${targetClassDef.type}.${fetchMethod.name}")
        val firstRunField = (insns[firstRunPutIdx] as ReferenceInstruction).reference as FieldReference
        val firstRunReg = (insns[firstRunPutIdx] as TwoRegisterInstruction).registerA
        val dataProtoType = firstRunField.definingClass

        // Resolve the static availability mapper (e.g. dfvd.a(Ldfve;)Ldfvi;) first so we get
        // the exact version field (Ldfve;.c:I) rather than a protobuf presence bitmask field (Ldfve;.b:I).
        val availMethod = mutableClass.methods.firstOrNull { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes == listOf(dataProtoType)
        } ?: throw PatchException("Could not find availability mapper in ${targetClassDef.type} for $dataProtoType")

        val aInsns = availMethod.instructions
        val ifGeIdx = aInsns.indexOfFirst { it.opcode == Opcode.IF_GE }
        if (ifGeIdx < 2) {
            throw PatchException("Unexpected availability mapper shape in ${targetClassDef.type}.${availMethod.name}")
        }
        val verGetIdx = (0 until ifGeIdx).lastOrNull { aInsns[it].opcode == Opcode.IGET }
            ?: throw PatchException("Could not find version IGET in ${targetClassDef.type}.${availMethod.name}")
        val versionField = (aInsns[verGetIdx] as ReferenceInstruction).reference as FieldReference

        val targetIdx = (aInsns[ifGeIdx] as? com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction)
            ?.target?.location?.index
        val availSget = if (targetIdx != null && targetIdx in aInsns.indices && aInsns[targetIdx].opcode == Opcode.SGET_OBJECT) {
            (aInsns[targetIdx] as ReferenceInstruction).reference as? FieldReference
        } else {
            null
        } ?: throw PatchException("Could not resolve AVAILABLE enum constant in ${targetClassDef.type}.${availMethod.name}")

        val versionPutIdx = (0 until firstRunPutIdx).lastOrNull { idx ->
            val insn = insns[idx]
            insn.opcode == Opcode.IPUT &&
                ((insn as ReferenceInstruction).reference as? FieldReference)?.let {
                    it.definingClass == versionField.definingClass &&
                        it.name == versionField.name &&
                        it.type == versionField.type
                } == true
        } ?: throw PatchException("Could not find IPUT for ${versionField.definingClass}->${versionField.name}:${versionField.type}")
        val versionReg = (insns[versionPutIdx] as TwoRegisterInstruction).registerA

        // Insert in reverse index order so earlier indices stay valid.
        fetchMethod.addInstruction(firstRunPutIdx, "const/4 v$firstRunReg, 0x1")
        fetchMethod.addInstructions(
            versionPutIdx,
            """
                const/16 t0, $MIN_CCT_VERSION
                if-ge v$versionReg, t0, :skip_cct_min_ver
                const/4 v$versionReg, $MIN_CCT_VERSION
                :skip_cct_min_ver
                nop
            """.trimIndent(),
        )

        // Return AVAILABLE immediately so stale cached protos unlock the setting without clearing app data.
        availMethod.addInstructions(
            0,
            """
                sget-object v0, ${availSget.definingClass}->${availSget.name}:${availSget.type}
                return-object v0
            """.trimIndent(),
        )
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.stringOrNull(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}
