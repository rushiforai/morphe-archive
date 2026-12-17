package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PLAYING_TRACK_HELPER = "LIlIIIIlIlIlIIlll;"
private const val QUEUED_TRACK = "LllllIIllIIllII;"
private const val UPLOADED_ROW_KEY = "morpheUploadedRowKey"

internal val uploadedTrackIndicatorPatch = patch {
    compatibleWith(deezerCompatibility)
    execute {
        val helper = mutableClassDefBy(PLAYING_TRACK_HELPER)
        val key = helper.methods.single {
            it.name == "IllllIlIllllllll" && it.parameterTypes == listOf(QUEUED_TRACK) &&
                it.returnType == "Ljava/lang/String;"
        }
        check(checkNotNull(key.implementation).instructions.any {
            (it as? ReferenceInstruction)?.reference.toString() ==
                "LlIllllllIIIIlll;->getId()Ljava/lang/String;"
        })
        // Uploaded queue entries use 1.<positive id>, while collection rows use
        // 0.<negative origin id>. Match only an existing row in UNIQUE mode.
        // Playback requests, origin IDs and availability checks stay native.
        val fallback = MutableMethod(ImmutableMethod(
            helper.type, UPLOADED_ROW_KEY,
            listOf(helper.type, QUEUED_TRACK).map { ImmutableMethodParameter(it, emptySet(), null) },
            "Ljava/lang/String;", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(), emptySet(), ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList()),
        ))
        fallback.addInstructionsWithLabels(0, """
            iget-object v0, p0, $PLAYING_TRACK_HELPER->lIllIIIIlIlllll:Ljava/lang/Object;
            sget-object v1, LIllIlIIllIIIIlII;->IIIIIIllIlIlIlI:LIllIlIIllIIIIlII;
            if-ne v0, v1, :original_key
            invoke-interface {p1}, LlIllllllIIIIlll;->getId()Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :original_key
            const-string v1, "1."
            invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :original_key
            invoke-interface {p1}, LlIllllllIIIIlll;->IlIIIIIllIIllIlI()Ljava/lang/String;
            move-result-object v1
            if-eqz v1, :original_key
            const-string v0, "-"
            invoke-virtual {v1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :original_key
            const-string v0, "0."
            invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            iget-object v0, p0, $PLAYING_TRACK_HELPER->IIlIIlllllllIIll:Ljava/lang/Object;
            check-cast v0, Ljava/util/List;
            invoke-interface {v0, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :original_key
            return-object v1
            :original_key
            const/4 v0, 0x0
            return-object v0
        """.trimIndent())
        check(helper.methods.add(fallback))
        check(key.implementation?.registerCount == 3)
        key.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $PLAYING_TRACK_HELPER->$UPLOADED_ROW_KEY($PLAYING_TRACK_HELPER$QUEUED_TRACK)Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :native_key
            return-object v0
            :native_key
            nop
        """.trimIndent())
    }
}
