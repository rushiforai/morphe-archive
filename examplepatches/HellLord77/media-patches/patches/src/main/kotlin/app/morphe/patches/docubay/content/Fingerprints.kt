package app.morphe.patches.docubay.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.contentDetails.CommonUserRequest
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.playURL.PlayURLInputData
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.utils.data.apiservice.DocuBayAPIService
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.isNotExtension
import app.morphe.patches.shared.morphe.java.io.Reader
import app.morphe.patches.shared.morphe.java.lang.Boolean
import app.morphe.patches.shared.morphe.java.lang.Integer
import app.morphe.patches.shared.morphe.java.lang.Object
import app.morphe.patches.shared.morphe.java.lang.String
import app.morphe.patches.shared.morphe.java.util.List
import app.morphe.patches.shared.morphe.okhttp3.ResponseBody
import app.morphe.patches.shared.morphe.retrofit2.converter.gson.GsonResponseBodyConverter
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object CommonUserRequestUserIdFieldAccessFingerprint : Fingerprint(
    definingClass = CommonUserRequest.toString(),
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = Type.void,
    parameters =
        listOf(
            String.toString(),
            Integer.toString(),
            String.toString(),
            Boolean.toString(),
            String.toString(),
            String.toString(),
            Integer.toString(),
            Integer.toString(),
            String.toString(),
            String.toString(),
            String.toString(),
            String.toString(),
            String.toString(),
            Integer.toString(),
            List.toString(),
            List.toString(),
            Boolean.toString(),
        ),
    filters =
        listOf(
            fieldAccess(
                definingClass = "this",
                name = "user_id",
                type = Integer.toString(),
                Opcode.IPUT_OBJECT,
            ),
        ),
)

object PlayURLFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.ABSTRACT),
    returnType = Object.toString(),
    parameters =
        listOf(
            String.toString(),
            String.toString(),
            String.toString(),
            CommonUserRequest.toString(),
            "L",
        ),
    custom = { method, _ ->
        method.annotations
            .flatMap { it.elements }
            .any { it.value.toString().endsWith("/contents/playurl\"") }
    },
)

object PlayURLFingerprintTv : Fingerprint(
    definingClass = DocuBayAPIService.toString(),
    name = "playURL",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.ABSTRACT),
    returnType = Object.toString(),
    parameters =
        listOf(
            String.toString(),
            String.toString(),
            String.toString(),
            PlayURLInputData.toString(),
            "L",
        ),
)

object ResponseBodyCharStreamMethodCallFingerprint : Fingerprint(
    definingClass = GsonResponseBodyConverter.toString(),
    name = "convert",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = Object.toString(),
    parameters = listOf(ResponseBody.toString()),
    filters =
        listOf(
            methodCall(
                definingClass = ResponseBody.toString(),
                name = "charStream",
                parameters = emptyList(),
                returnType = Reader.toString(),
                opcode = Opcode.INVOKE_VIRTUAL,
            ),
        ),
    custom = ::isNotExtension,
)
