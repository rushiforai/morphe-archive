package io.github.segfawlt.zalo.patches.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.segfawlt.zalo.patches.shared.Constants.COMPATIBILITY_ZALO
import io.github.segfawlt.zalo.patches.tweaks.tweaksUiPatch

private const val TWEAKS_CLASS = "Lcom/zing/zalo/patch/ZaloTweaks;"

private val bottomTabsBuilderFingerprint = Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("ENABLE_GROUP_TAB"),
        string("ENABLE_TIMELINE_TAB"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "PHONEBOOK"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "DISCOVERY"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "TIMELINE"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
    ),
)

@Suppress("unused")
val hideBottomTabsPatch = patch(
    name = "Hide bottom bar tabs",
    description = "Allows hiding Contacts, Discovery, and Timeline tabs in Zalo Tweaks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(tweaksUiPatch)

    execute {
        if (bottomTabsBuilderFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique BottomTabsBuilder fingerprint match")
        }
        val orig = bottomTabsBuilderFingerprint.method
        val firstFree = orig.implementation!!.registerCount
        if (firstFree !in 0..15) {
            throw PatchException("Unexpected registerCount $firstFree in ${orig.definingClass}->${orig.name}")
        }
        val (pMethod, _) = orig.addFreeRegisters(1)
        val scratchReg = "v$firstFree"

        val enumClasses = mutableSetOf<String>()
        fun findTabSgetIndex(tabFieldName: String): Int {
            val insns = pMethod.instructions
            val matches = insns.indices.filter { idx ->
                if (idx + 1 >= insns.size) return@filter false
                val insn = insns[idx]
                if (insn.opcode != Opcode.SGET_OBJECT || insn !is ReferenceInstruction) return@filter false
                val ref = insn.reference as? FieldReference ?: return@filter false
                if (ref.name != tabFieldName) return@filter false

                val addRef = (insns[idx + 1] as? ReferenceInstruction)?.reference as? MethodReference
                addRef != null && addRef.definingClass == "Ljava/util/ArrayList;" && addRef.name == "add"
            }
            if (matches.size != 1) {
                throw PatchException(
                    "Expected 1 $tabFieldName add in ${pMethod.definingClass}->${pMethod.name}, found ${matches.size}"
                )
            }
            val matchIdx = matches.single()
            val ref = (insns[matchIdx] as ReferenceInstruction).reference as FieldReference
            enumClasses += ref.definingClass
            return matchIdx
        }

        val phonebookIdx = findTabSgetIndex("PHONEBOOK")
        val discoveryIdx = findTabSgetIndex("DISCOVERY")
        val timelineIdx = findTabSgetIndex("TIMELINE")
        if (enumClasses.size != 1) {
            throw PatchException("Tab enum fields resolved to inconsistent classes: $enumClasses")
        }
        check(phonebookIdx < discoveryIdx && discoveryIdx < timelineIdx) {
            "Unexpected tab order in ${pMethod.definingClass}->${pMethod.name}: $phonebookIdx, $discoveryIdx, $timelineIdx"
        }

        // Patch in reverse index order so earlier indices stay valid.
        pMethod.addInstructionsWithLabels(
            timelineIdx,
            """
                invoke-static {}, $TWEAKS_CLASS->hideTimelineTab()Z
                move-result $scratchReg
                if-nez $scratchReg, :tabs_skip_timeline
            """.trimIndent(),
            ExternalLabel("tabs_skip_timeline", pMethod.getInstruction(timelineIdx + 2)),
        )

        pMethod.addInstructionsWithLabels(
            discoveryIdx,
            """
                invoke-static {}, $TWEAKS_CLASS->hideDiscoveryTab()Z
                move-result $scratchReg
                if-nez $scratchReg, :tabs_skip_discovery
            """.trimIndent(),
            ExternalLabel("tabs_skip_discovery", pMethod.getInstruction(discoveryIdx + 2)),
        )

        // Keep sget-object PHONEBOOK so later indexOf(v4) calls still compute -1.
        pMethod.addInstructionsWithLabels(
            phonebookIdx + 1,
            """
                invoke-static {}, $TWEAKS_CLASS->hideContactsTab()Z
                move-result $scratchReg
                if-nez $scratchReg, :tabs_skip_phonebook
            """.trimIndent(),
            ExternalLabel("tabs_skip_phonebook", pMethod.getInstruction(phonebookIdx + 2)),
        )
    }
}
