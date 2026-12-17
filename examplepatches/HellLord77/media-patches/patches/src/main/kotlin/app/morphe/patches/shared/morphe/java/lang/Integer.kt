package app.morphe.patches.shared.morphe.java.lang

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.Type
import com.android.tools.smali.dexlib2.AccessFlags
import kotlin.String

object Integer {
    override fun toString(): String = Int::class.javaObjectType.descriptorString()

    object ValueOfFingerprint : Fingerprint(
        definingClass = Integer.toString(),
        name = "valueOf",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
        returnType = Integer.toString(),
        parameters = listOf(Type.int),
    )
}
