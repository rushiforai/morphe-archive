/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/googlephotos/misc/features/SpoofFeaturesPatch.kt
 * SystemProperties spoofing ported from rushiranpise/morphe-patches (SpoofFeaturesPatch.kt)
 */
package app.morphe.patches.googlephotos.misc.features

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.all.misc.transformation.transformInstructionsPatch
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.invokeStaticSingle
import app.morphe.patches.googlephotos.misc.referencesString
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.mapping.ResourceType
import app.morphe.patches.shared.misc.mapping.getResourceId
import app.morphe.patches.shared.misc.mapping.resourceMappingPatch
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SPOOF_HELPER = "Lapp/morphe/extension/shared/patches/DeviceSpoofHelper;"
private val AI_EDIT_PKG_HINTS = listOf("/photoeditor", "/editing/", "/eraser/", "/sky/", "/fondue/", "/udon/", "/nixie/")

private fun isPixelFeatureString(s: String): Boolean =
    s.equals("com.google.android.apps.photos.NEXUS_PRELOAD", ignoreCase = true) ||
        s.startsWith("com.google.android.feature.PIXEL_") ||
        s.startsWith("com.google.android.apps.photos.PIXEL_")

private val SYSTEM_PROPERTY_KEYS = setOf(
    "ro.product.model", "ro.product.model_for_attestation",
    "ro.product.device", "ro.product.device_for_attestation",
    "ro.product.name", "ro.product.name_for_attestation",
    "ro.product.brand", "ro.product.manufacturer", "ro.build.fingerprint",
)

@Suppress("unused")
val spoofFeaturesPatch = bytecodePatch(
    name = "Spoof features",
    description = "Spoofs a Pixel XL / Pixel 5 device identity for unlimited Google Photos backup, " +
        "includes Exynos video encoder compatibility fixes, and works standalone with Auto profile selection.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)

    val defaultProfileOption = stringOption(
        key = "default-profile",
        default = "hybrid-4k-ai",
        values = mapOf(
            "Hybrid (Dynamic Backup + Pixel 10 Pro XL AI) [Recommended]" to "hybrid-4k-ai",
            "Auto (Follows backup quality)" to "auto",
            "Pixel XL (Original quality)" to "pixel-xl",
            "Pixel 5 (Storage saver)" to "pixel-5",
            "Original device (Disabled)" to "original",
        ),
        title = "Default backup profile",
        description = "Select the default spoofing profile used by Google Photos when Morphe Settings is omitted or unchanged.",
        required = false,
    )

    dependsOn(
        spoofBuildInfoPatch,
        sharedExtensionPatch,
        resourceMappingPatch,
        transformInstructionsPatch(
            filterMap = { cd, _, insn, idx ->
                val ref = insn.takeIf { !cd.type.startsWith("Lapp/morphe/extension/") && (it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE) }
                    ?.getReference<MethodReference>()
                if (ref != null && ref.definingClass == "Landroid/media/MediaFormat;" && ref.name == "setInteger" &&
                    ref.returnType == "V" && ref.parameterTypes == listOf("Ljava/lang/String;", "I")
                ) idx to insn else null
            },
            transform = { m, (idx, insn) ->
                val args = when (insn) {
                    is Instruction35c -> arrayOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount).joinToString(", ") { "v$it" }
                    is Instruction3rc -> (insn.startRegister until insn.startRegister + insn.registerCount).joinToString(", ") { "v$it" }
                    else -> null
                }
                if (args != null) {
                    m.replaceInstruction(idx, "invoke-static { $args }, Lapp/morphe/extension/shared/patches/ExynosVideoFix;->setInteger(Landroid/media/MediaFormat;Ljava/lang/String;I)V")
                }
            },
        ),
    )

    execute {
        val selectedProfile = defaultProfileOption.value?.trim()?.takeIf { it in setOf("auto", "hybrid-4k-ai", "pixel-xl", "pixel-5", "original") } ?: "hybrid-4k-ai"
        mutableClassDefBy(SPOOF_HELPER).methods.firstOrNull { it.name == "getDefaultProfile" }?.returnEarly(selectedProfile)
        setExtensionIsPatchIncluded(SPOOF_HELPER)

        val idOq = getResourceId(ResourceType.STRING, "photos_backup_settings_quality_oq_desc")
        val idSaver = getResourceId(ResourceType.STRING, "photos_devicesetup_basicstoragepolicy_impl_high_quality_photo_resolution")
        val idExpress = getResourceId(ResourceType.STRING, "photos_devicesetup_basicstoragepolicy_impl_basic_quality_photo_resolution")

        classDefForEach { cd ->
            if (cd.type.startsWith("Lapp/morphe/")) return@classDefForEach
            val mutableClass by lazy { mutableClassDefBy(cd) }
            val isAiCandidate = !cd.type.contains("/backup/") && !cd.type.contains("/upload/") && !cd.type.contains("/quota/") &&
                AI_EDIT_PKG_HINTS.any(cd.type::contains)

            cd.methods.forEach classLoop@{ method ->
                val impl = method.implementation ?: return@classLoop
                val mutableMethod by lazy { mutableClass.findMutableMethodOf(method) }
                val insns = impl.instructions.toList()

                // 1a. Compose Backup Quality row visibility
                if (method.referencesString("android.hardware.telephony")) {
                    for (i in insns.indices.reversed()) {
                        if (insns[i].opcode == Opcode.XOR_INT_LIT8 && insns.getOrNull(i - 1)?.opcode == Opcode.IGET_BOOLEAN) {
                            val reg = (insns[i] as? OneRegisterInstruction)?.registerA ?: continue
                            mutableMethod.addInstructions(i + 1, "${invokeStaticSingle(reg, "$SPOOF_HELPER->shouldShowQualitySelector(Z)Z")}\nmove-result v$reg")
                        }
                    }
                }

                // 1b. Legacy Backup Quality settings UI state (<init>(ZZZZZZZ)V)
                if (method.name == "<init>" && method.parameterTypes.size == 7 && method.parameterTypes.all { it == "Z" } && method.returnType == "V") {
                    val iputIdx = insns.indexOfFirst { it.opcode == Opcode.IPUT_BOOLEAN }
                    if (iputIdx != -1) {
                        val reg = (insns[iputIdx] as OneRegisterInstruction).registerA
                        mutableMethod.addInstructions(iputIdx, "${invokeStaticSingle(reg, "$SPOOF_HELPER->shouldShowQualitySelector(Z)Z")}\nmove-result v$reg")
                    }
                }

                // 2. Backup Quality option cards
                val qualityCalls = mutableListOf<Triple<Int, Int, Int>>()
                var currentQ: Int? = null
                var lastQIdx = -100
                for (i in insns.indices) {
                    val lit = (insns[i] as? WideLiteralInstruction)?.wideLiteral
                    when (lit) {
                        idOq -> { currentQ = 0; lastQIdx = i }
                        idSaver -> { currentQ = 1; lastQIdx = i }
                        idExpress -> { currentQ = 2; lastQIdx = i }
                    }
                    if (currentQ != null && (i - lastQIdx) in 1..25 && (insns[i].opcode == Opcode.INVOKE_STATIC || insns[i].opcode == Opcode.INVOKE_STATIC_RANGE)) {
                        val mr = insns[i].getReference<MethodReference>()
                        if (mr != null && mr.parameterTypes.size == 6 && mr.parameterTypes[0] == "Ljava/lang/String;" &&
                            mr.parameterTypes[1] == "Z" && mr.parameterTypes[3] == "Ljava/util/List;" &&
                            mr.parameterTypes[5] == "I" && mr.returnType == "V"
                        ) {
                            val descReg = when (val ins = insns[i]) {
                                is Instruction35c -> ins.registerF
                                is Instruction3rc -> ins.startRegister + 3
                                else -> null
                            }
                            if (descReg != null) {
                                qualityCalls.add(Triple(i, currentQ, descReg))
                                currentQ = null
                            }
                        }
                    }
                }
                for ((invokeIdx, qType, descReg) in qualityCalls.reversed()) {
                    val nextInsn = mutableMethod.getInstruction(invokeIdx + 1)
                    mutableMethod.addInstructionsWithLabels(
                        invokeIdx,
                        """
                            const/4 v0, $qType
                            invoke-static { v0 }, $SPOOF_HELPER->isQualityOptionEnabled(I)Z
                            move-result v0
                            if-eqz v0, :skip_opt_$invokeIdx
                            move-object/from16 v1, v$descReg
                            const/4 v0, $qType
                            invoke-static { v0, v1 }, $SPOOF_HELPER->getEnhancedQualityDescriptions(ILjava/util/List;)Ljava/util/List;
                            move-result-object v1
                            move-object/from16 v$descReg, v1
                        """.trimIndent(),
                        ExternalLabel("skip_opt_$invokeIdx", nextInsn),
                    )
                }

                // 3. String features & ConfirmReuploadDialogFragment suppression
                for (i in insns.indices.reversed()) {
                    val str = insns[i].getReference<StringReference>()?.string ?: continue
                    if (isPixelFeatureString(str)) {
                        val reg = (insns[i] as OneRegisterInstruction).registerA
                        val helper = if (isAiCandidate) "resolveAiSystemFeature" else "resolveSystemFeature"
                        mutableMethod.addInstructions(i + 1, "${invokeStaticSingle(reg, "$SPOOF_HELPER->$helper(Ljava/lang/String;)Ljava/lang/String;")}\nmove-result-object v$reg")
                    }
                    if (str == "ConfirmReuploadDialogFragment") {
                        val nextOp = insns.getOrNull(i + 1)?.opcode
                        if (nextOp == Opcode.INVOKE_VIRTUAL || nextOp == Opcode.INVOKE_VIRTUAL_RANGE) mutableMethod.replaceInstruction(i + 1, "nop")
                    }
                }

                // 4. SystemProperties.get() callsites
                if (impl.instructions.any { it.getReference<MethodReference>()?.isSystemPropertiesStringGetter() == true }) {
                    mutableMethod.patchSystemPropertyReads(SYSTEM_PROPERTY_KEYS, isAiCandidate)
                }
            }
        }
    }
}

private fun MethodReference.isSystemPropertiesStringGetter(): Boolean =
    definingClass == "Landroid/os/SystemProperties;" && name == "get" &&
        returnType == "Ljava/lang/String;" && parameterTypes.size in 1..2 && parameterTypes.all { it == "Ljava/lang/String;" }

private fun MutableMethod.patchSystemPropertyReads(keys: Set<String>, isAiCandidate: Boolean) {
    val getter = if (isAiCandidate) "getAiSystemProperty" else "getSystemProperty"
    val insns = instructions.toList()
    for (i in insns.indices.reversed()) {
        val mr = insns[i].getReference<MethodReference>() ?: continue
        if (!mr.isSystemPropertiesStringGetter() || insns.getOrNull(i + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) continue
        val keyReg = when (val ins = insns[i]) {
            is Instruction35c -> ins.registerC
            is Instruction3rc -> ins.startRegister
            else -> continue
        }
        val key = insns.constStringValueBefore(i, keyReg) ?: continue
        if (key in keys) {
            replaceInstruction(i, invokeStaticSingle(keyReg, "$SPOOF_HELPER->$getter(Ljava/lang/String;)Ljava/lang/String;"))
        }
    }
}

private fun List<Instruction>.constStringValueBefore(index: Int, register: Int): String? {
    for (p in index - 1 downTo maxOf(0, index - 8)) {
        val ins = this[p]
        if ((ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
            (ins as? OneRegisterInstruction)?.registerA == register
        ) {
            return ins.getReference<StringReference>()?.string
        }
    }
    return null
}
