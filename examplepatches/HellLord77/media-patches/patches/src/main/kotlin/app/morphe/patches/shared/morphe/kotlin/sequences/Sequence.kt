package app.morphe.patches.shared.morphe.kotlin.sequences

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.util.Iterator
import com.android.tools.smali.dexlib2.AccessFlags

object Sequence {
    override fun toString() = "Lkotlin/sequences/Sequence;"

    object IteratorFingerprint :
        Fingerprint(
            definingClass = Sequence.toString(),
            name = "iterator",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.ABSTRACT),
            returnType = Iterator.toString(),
            parameters = emptyList(),
        )
}
