package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ZALO_CLOUD_CONFIG = "Lcom/zing/zalo/zalocloud/configs/a;"

private object MediaQualityLastSelectionFingerprint : Fingerprint(
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("LAST_SELECTION_MEDIA_QUALITY_")),
)

private object BottomSheetSelectQualityVisibilityFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/picker/mediapicker/BottomSheetSelectQualityView\$BottomSheetSelectQuality;",
    returnType = "V",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/widget/LinearLayout;",
        "Landroid/os/Bundle;",
    ),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "original_item", type = "I"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = ZALO_CLOUD_CONFIG, name = "Companion"),
    ),
)

private fun MutableMethod.unlockWhenEnabled(label: String) {
    check(implementation!!.registerCount >= 1)
    val first = implementation!!.instructions.first()
    addInstructions(
        0,
        """
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, $CHAT_OPTIONS->isOriginalPhotosUnlocked(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :$label
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
        ExternalLabel(label, first),
    )
}

@Suppress("unused")
val unlockOriginalQualityPhotosPatch = patch(
    name = "Unlock original quality photos",
    description = "Unlocks sending original-quality photos without requiring a zCloud subscription when enabled in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(MediaQualityLastSelectionFingerprint.matchAll(1..1).size == 1)
        val companionClass = MediaQualityLastSelectionFingerprint.classDef
        val staticBooleanMethods = companionClass.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameters.isEmpty() &&
                it.returnType == "Z"
        }

        val zCloudEntitlement = staticBooleanMethods.single { method ->
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == ZALO_CLOUD_CONFIG && it.name == "Companion"
                    } == true
            } == true
        }

        val canSendOriginal = staticBooleanMethods.single { method ->
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == companionClass.type &&
                            it.name == zCloudEntitlement.name &&
                            it.parameterTypes.isEmpty() &&
                            it.returnType == "Z"
                    } == true
            } == true
        }

        val allowSendOriginalName = canSendOriginal.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .single {
                it.definingClass == companionClass.type &&
                    it.name != zCloudEntitlement.name &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "Z"
            }.name

        val allowSendOriginal = staticBooleanMethods.single { it.name == allowSendOriginalName }

        zCloudEntitlement.unlockWhenEnabled("aqua_stock_zcloud_entitlement")
        allowSendOriginal.unlockWhenEnabled("aqua_stock_allow_original_photo")

        check(BottomSheetSelectQualityVisibilityFingerprint.matchAll(1..1).size == 1)
        val visibilityMethod = BottomSheetSelectQualityVisibilityFingerprint.method
        val instructions = visibilityMethod.implementation!!.instructions.toList()
        val cloudCheckIndex = instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.SGET_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                    it.definingClass == ZALO_CLOUD_CONFIG && it.name == "Companion"
                } == true
        }
        check(cloudCheckIndex >= 0)
        val cloudCall = instructions[cloudCheckIndex + 1]
        check(
            cloudCall.opcode == Opcode.INVOKE_STATIC &&
                ((cloudCall as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Z",
        )
        val moveResult = instructions[cloudCheckIndex + 2]
        check(moveResult.opcode == Opcode.MOVE_RESULT)
        val flagReg = (moveResult as OneRegisterInstruction).registerA
        check(flagReg < 16)
        val afterMoveResult = instructions[cloudCheckIndex + 3]

        visibilityMethod.addInstructions(
            cloudCheckIndex + 3,
            """
                if-nez v$flagReg, :aqua_original_item_visible
                invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
                move-result-object v$flagReg
                invoke-static {v$flagReg}, $CHAT_OPTIONS->isOriginalPhotosUnlocked(Landroid/content/Context;)Z
                move-result v$flagReg
            """.trimIndent(),
            ExternalLabel("aqua_original_item_visible", afterMoveResult),
        )

        attachAquaSettings("attachOriginalPhotos")
    }
}
