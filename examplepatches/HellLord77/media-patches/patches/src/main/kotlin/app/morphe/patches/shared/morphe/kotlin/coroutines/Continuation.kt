package app.morphe.patches.shared.morphe.kotlin.coroutines

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.morphe.java.lang.Object
import com.android.tools.smali.dexlib2.AccessFlags

object Continuation {
    override fun toString() = "Lkotlin/coroutines/Continuation;"

    object ResumeWithFingerprint : Fingerprint(
        definingClass = Continuation.toString(),
        name = "resumeWith",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.ABSTRACT),
        returnType = Type.VOID,
        parameters = listOf(Object.toString()),
    )
}
