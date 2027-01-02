package app.aapam.patches.terabox.misc.transfer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object CheckExceedLimitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/dubox/drive/sharelink/domain/job/server/response/ExceedLimitData;",
            name = "getHitLimit",
            parameters = emptyList(),
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

internal object MultiShareListResponseFingerprint : Fingerprint(
    definingClass = "Lcom/dubox/drive/share/multi/MultiShareListViewModel;",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(
        "Lcom/dubox/drive/sharelink/domain/job/ShareListPara;",
        "Lcom/dubox/drive/share/multi/MultiShareListViewModel;",
        "Lcom/dubox/drive/sharelink/domain/job/server/response/ShareListResponse;",
    ),
    returnType = "Lkotlin/Unit;",
)

internal object CloudFileServiceTransferFingerprint : Fingerprint(
    definingClass = "Lcom/dubox/drive/cloudfile/service/c;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(
        "Landroid/content/Context;",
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
    returnType = "V",
)

internal object TransferShareListUseCaseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Landroidx/lifecycle/MutableLiveData;",
    strings = listOf(
        "paid_multi_share_transfer_start",
        "android_monitor_file_operate_paid_multi_share_transfer_rata",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/dubox/drive/sharelink/domain/IShareLink;",
            name = "d",
            parameters = listOf(
                "Lcom/dubox/drive/sharelink/domain/job/TransferShareListPara;",
                "Lcom/dubox/drive/network/base/CommonParameters;",
            ),
            returnType = "Landroidx/lifecycle/LiveData;",
        ),
    ),
)
