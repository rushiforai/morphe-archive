package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PUBLISHER = "Lj҃;"
private const val PUT_BITMAP = "Li֔;->a̞(Ljava/lang/String;Landroid/graphics/Bitmap;)V"
private const val PUBLISH = "Ljͧ;->ả(Landroid/support/v4/media/MediaMetadataCompat;)V"
private const val ALBUM_ART = "android.media.metadata.ALBUM_ART"
private const val ARTWORK_RUNTIME = "Loto/artwork/SessionArtwork;"

@Suppress("unused")
val sessionArtworkPatch = patch(
    name = "Copertine per Collegamento al telefono",
    description = "Condivide la copertina già caricata da Oto nella sessione multimediale e nella notifica Android.",
    default = false,
) {
    compatibleWith(otoTarget)
    extendWith("extensions/artwork.mpe")
    execute {
        verifyTarget()
        val metadata = method("copertina della sessione locale", PUBLISHER,
            "à($PUBLISHER${SONG}JJLϲ̍;)Ljava/lang/Object;", ALBUM_ART, "android.media.metadata.ART",
            "android.media.metadata.DISPLAY_TITLE", PUT_BITMAP, PUBLISH)
        val instructions = metadata.implementation!!.instructions
        val coverKey = instructions.indices.singleOrNull { index ->
            ((instructions[index] as? ReferenceInstruction)?.reference as? StringReference)?.string == ALBUM_ART &&
                (instructions.getOrNull(index + 1) as? ReferenceInstruction)?.reference?.toString() == PUT_BITMAP
        } ?: throw PatchException("Fingerprint copertina della sessione locale: scrittura di ALBUM_ART assente o ambigua")
        val writer = instructions[coverKey + 1] as FiveRegisterInstruction
        val builder = writer.registerC
        val key = writer.registerD
        val cover = writer.registerE
        val guard = instructions[coverKey - 1] as? OffsetInstruction
        if (guard?.opcode != Opcode.IF_EQZ) throw PatchException("Fingerprint copertina della sessione locale: controllo bitmap inatteso")
        val afterCover = instructions[coverKey + 2]
        metadata.addInstructions(coverKey + 2, """
            invoke-static {v$cover, v5, v6}, $ARTWORK_RUNTIME->remember(Landroid/graphics/Bitmap;J)Landroid/graphics/Bitmap;
            move-result-object v$cover
            const-string v$key, "android.media.metadata.ART"
            invoke-virtual {v$builder, v$key, v$cover}, $PUT_BITMAP
            const-string v$key, "android.media.metadata.DISPLAY_ICON"
            invoke-virtual {v$builder, v$key, v$cover}, $PUT_BITMAP
        """)
        metadata.replaceInstruction(coverKey - 1, "invoke-static {v$cover}, $ARTWORK_RUNTIME->clearIfMissing(Landroid/graphics/Bitmap;)V")
        metadata.addInstructions(coverKey, """
            if-eqz v$cover, :no_cover
        """, ExternalLabel("no_cover", afterCover))

        val notification = method("copertina della notifica locale", "Lсۧ;",
            "a̫(Landroid/graphics/Bitmap;${SONG}Z)V", "$SONG->getAlbumName()Ljava/lang/String;",
            "Landroidx/core/graphics/drawable/IconCompat;->à(Landroid/graphics/Bitmap;)Landroidx/core/graphics/drawable/IconCompat;",
            "Lј͑;->á()Landroid/app/Notification;")
        notification.addInstructions(0, """
            invoke-virtual {p2}, $SONG->getId()J
            move-result-wide v0
            invoke-static {p1, v0, v1}, $ARTWORK_RUNTIME->forNotification(Landroid/graphics/Bitmap;J)Landroid/graphics/Bitmap;
            move-result-object p1
        """)
    }
}
