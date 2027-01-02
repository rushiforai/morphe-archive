package app.morphe.patches.shared.morphe.androidx.media3.datasource

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.morphe.android.net.Uri
import app.morphe.patches.shared.morphe.java.lang.String
import com.android.tools.smali.dexlib2.AccessFlags

object DataSpec {
    override fun toString() = "Landroidx/media3/datasource/DataSpec;"

    object ClassConstructorFingerprint :
        Fingerprint(
            definingClass = DataSpec.toString(),
            name = "<clinit>",
            accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
            returnType = Type.VOID,
            parameters = emptyList(),
        )

    object ConstructorFingerprint :
        Fingerprint(
            definingClass = DataSpec.toString(),
            name = "<init>",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
            returnType = Type.VOID,
            parameters = listOf(Uri.toString()),
        )

    object ToStringFingerprint : Fingerprint(
        definingClass = DataSpec.toString(),
        name = "toString",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = String.toString(),
        parameters = emptyList(),
    )
}
