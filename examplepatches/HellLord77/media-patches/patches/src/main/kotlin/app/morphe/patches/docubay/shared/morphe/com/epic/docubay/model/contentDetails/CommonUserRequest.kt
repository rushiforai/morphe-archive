package app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.contentDetails

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.morphe.java.lang.Integer
import app.morphe.patches.shared.morphe.java.lang.String
import app.morphe.patches.shared.morphe.java.util.List
import com.android.tools.smali.dexlib2.AccessFlags

object CommonUserRequest {
    override fun toString() = "Lcom/epic/docubay/model/contentDetails/CommonUserRequest;"

    object ConstructorFingerprint : Fingerprint(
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
    )
}
