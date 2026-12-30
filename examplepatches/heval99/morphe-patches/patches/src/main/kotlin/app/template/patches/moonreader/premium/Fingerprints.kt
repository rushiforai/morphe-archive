package app.template.patches.moonreader.premium

import app.morphe.patcher.Fingerprint
import app.template.patches.moonreader.booleansLoadedFrom
import app.template.patches.moonreader.methodCalls
import app.template.patches.moonreader.staticFieldReads
import com.android.tools.smali.dexlib2.AccessFlags

// The free app's single Pro gate: static A.isPro() returns isProVersion || subscribeAdFree (11.0
// renames it, C3.g.k6()). Every Pro feature consults it (40 callers in 10.8 and in 11.0) and every
// buy-dialog caller checks it first. Found as the static ()Z that calls nothing and only
// reads two booleans of its own class, one of them the field loaded from the "subscribeAdFree" setting.
object IsProFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        val reads = method.staticFieldReads()
        reads.size == 2 && reads.all { it.type == "Z" && it.definingClass == classDef.type } &&
            method.methodCalls().isEmpty() &&
            classDef.booleansLoadedFrom("subscribeAdFree").let { adFree -> reads.any { it.name in adFree } }
    },
)
