package app.bin0culars.patches.reddit.layout.contenttypefilter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy

internal fun fillLinkIdBridge() {
    val superType = PostElementFingerprint.classDef.superclass
        ?: throw PatchException("PostElement has no superclass")
    val hasGetLinkId = classDefBy(superType).methods.any {
        it.name == "getLinkId" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }
    if (!hasGetLinkId) {
        throw PatchException("Could not find getLinkId()Ljava/lang/String; on $superType")
    }

    val smali = """
        check-cast p0, $superType
        invoke-virtual {p0}, $superType->getLinkId()Ljava/lang/String;
        move-result-object p0
        return-object p0
    """.trimIndent()
    fillBridge("linkId", smali)
}
