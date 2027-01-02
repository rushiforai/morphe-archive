package app.aapam.patches.terabox.misc.transfer

import app.aapam.patches.terabox.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val BATCHER_CLASS = "Lapp/aapam/extension/terabox/TransferBatcher;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val COMMON_PARAMS_TYPE = "Lcom/dubox/drive/network/base/CommonParameters;"
private const val TRANSFER_PARA_TYPE = "Lcom/dubox/drive/sharelink/domain/job/TransferShareListPara;"

@Suppress("unused")
val autoBatchTransferPatch = patch(
    name = "Bypass save limit",
    description = "Automatically saves large file selections and nested folders in smaller batches with progress updates to avoid the free-tier transfer limit.",
) {
    compatibleWith(Constants.COMPATIBILITY_TERABOX)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Bypass CheckIfExceedLimitResponse.data.hitLimit gate in MultiShareListViewModel.
        val exceedMatch = CheckExceedLimitFingerprint.match()
        val hitLimitMoveIdx = exceedMatch.instructionMatches.last().index
        val hitLimitReg = exceedMatch.method
            .getInstruction<OneRegisterInstruction>(hitLimitMoveIdx)
            .registerA
        exceedMatch.method.replaceInstruction(
            hitLimitMoveIdx,
            BuilderInstruction11n(Opcode.CONST_4, hitLimitReg, 0),
        )

        // 2. Cache ShareListResponse file/folder metadata so nested folders can be expanded on demand.
        val listRespMethod = MultiShareListResponseFingerprint.method
        val listRespImpl = listRespMethod.implementation
            ?: error("MultiShareListResponseFingerprint method has no implementation")
        val pCount = listRespMethod.parameterTypes.size
        val paramStart = listRespImpl.registerCount - pCount
        val paraReg = paramStart
        val respReg = paramStart + 2
        val cacheRef = ImmutableMethodReference(
            BATCHER_CLASS,
            "cacheShareList",
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            "V",
        )
        listRespMethod.addInstructions(
            0,
            listOf(
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    2,
                    paraReg,
                    respReg,
                    0,
                    0,
                    0,
                    cacheRef,
                ),
            ),
        )

        // 3. Route TransferShareListUseCase through TransferBatcher.execute(...).
        val useCaseMatch = TransferShareListUseCaseFingerprint.match()
        val useCaseMethod = useCaseMatch.method
        val useCaseImpl = useCaseMethod.implementation
            ?: error("TransferShareListUseCaseFingerprint method has no implementation")
        val useCaseClass = useCaseMatch.classDef
        val callIdx = useCaseMatch.instructionMatches.last().index
        val callInsn = useCaseMethod.getInstruction(callIdx)
        val fiveReg = callInsn as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
        val shareLinkReg = fiveReg.registerC
        val paraObjReg = fiveReg.registerD
        val commonParamsReg = fiveReg.registerE

        // Find the Context field on the UseCase class by type.
        val contextField = useCaseClass.fields.firstOrNull { it.type == CONTEXT_TYPE }
            ?: error("Context field not found on ${useCaseClass.type}")
        val contextFieldRef = ImmutableFieldReference(
            useCaseClass.type,
            contextField.name,
            CONTEXT_TYPE,
        )

        // Locate the useCase 'this' parameter register and the MutableLiveData result register (v0).
        val thisReg = useCaseImpl.registerCount - 1
        val outLiveDataReg = 0

        // Find a safe scratch register in 0..15 for Context (prefer v2 which holds null before livedata observe).
        val scratchReg = (0..15).firstOrNull {
            it != outLiveDataReg && it != shareLinkReg && it != paraObjReg && it != commonParamsReg && it != thisReg
        } ?: error("No scratch register available in TransferShareListUseCase")

        // Verify the field reads immediately before callIdx still match expectations.
        val prevInsn = useCaseMethod.getInstruction(callIdx - 1)
        if (prevInsn is TwoRegisterInstruction && prevInsn is ReferenceInstruction) {
            val ref = prevInsn.reference as? FieldReference
            check(ref == null || ref.type == COMMON_PARAMS_TYPE || ref.type == TRANSFER_PARA_TYPE) {
                "Unexpected field before IShareLink.d: ${ref?.type}"
            }
        }

        val executeRef = ImmutableMethodReference(
            BATCHER_CLASS,
            "execute",
            listOf(
                CONTEXT_TYPE,
                "Ljava/lang/Object;",
                "Ljava/lang/Object;",
                "Ljava/lang/Object;",
                "Ljava/lang/Object;",
            ),
            "V",
        )

        useCaseMethod.replaceInstruction(
            callIdx,
            BuilderInstruction22c(Opcode.IGET_OBJECT, scratchReg, thisReg, contextFieldRef),
        )
        useCaseMethod.addInstructions(
            callIdx + 1,
            listOf(
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    5,
                    scratchReg,
                    shareLinkReg,
                    commonParamsReg,
                    paraObjReg,
                    outLiveDataReg,
                    executeRef,
                ),
                BuilderInstruction11x(Opcode.RETURN_OBJECT, outLiveDataReg),
            ),
        )

        // 4. Intercept single-share service transfer (com.dubox.drive.cloudfile.service.c.J).
        val svcMethod = CloudFileServiceTransferFingerprint.method
        val svcImpl = svcMethod.implementation
            ?: error("CloudFileServiceTransferFingerprint method has no implementation")
        val svcParamCount = svcMethod.parameterTypes.size
        val svcParamStart = svcImpl.registerCount - svcParamCount
        val continueLabel = svcImpl.newLabelForIndex(0)
        val svcHookRef = ImmutableMethodReference(
            BATCHER_CLASS,
            "tryHandleServiceTransfer",
            listOf(
                CONTEXT_TYPE,
                "Landroid/os/ResultReceiver;",
                "Ljava/util/List;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/util/List;",
                "I",
                "Ljava/util/Map;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
            ),
            "Z",
        )
        svcMethod.addInstructions(
            0,
            listOf(
                BuilderInstruction3rc(
                    Opcode.INVOKE_STATIC_RANGE,
                    svcParamStart,
                    svcParamCount,
                    svcHookRef,
                ),
                BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
                BuilderInstruction21t(Opcode.IF_EQZ, 0, continueLabel),
                BuilderInstruction10x(Opcode.RETURN_VOID),
            ),
        )
    }
}
