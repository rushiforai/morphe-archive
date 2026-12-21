package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PUBLISHER = "Lj҃;"
private const val PUT_BITMAP = "Li֔;->a̞(Ljava/lang/String;Landroid/graphics/Bitmap;)V"
private const val PUT_STRING = "Li֔;->a̠(Ljava/lang/String;Ljava/lang/String;)V"
private const val PUBLISH = "Ljͧ;->ả(Landroid/support/v4/media/MediaMetadataCompat;)V"
private const val ALBUM_ART = "android.media.metadata.ALBUM_ART"
private const val ARTWORK_RUNTIME = "Loto/artwork/SessionArtwork;"
private const val NOTIFICATION_ART = "Lсۧ;"
private const val ICON = "Landroidx/core/graphics/drawable/IconCompat;"
private const val GLIDE_TARGET = "Lϲ͟;-><init>(II)V"
private const val BUILD_NOTIFICATION = "Lј͑;->á()Landroid/app/Notification;"
private const val LARGE_ICON_FIELD = "Lј͑;->ȧ:$ICON"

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
        resourceXml("AndroidManifest.xml").use { manifest ->
            val app = manifest.root.children("application").singleOrNull()
                ?: throw PatchException("Copertine per Collegamento al telefono: atteso un solo elemento application")
            app.appendChild("provider") {
                setAttribute("android:name", "oto.artwork.SessionArtworkProvider")
                setAttribute("android:authorities", "com.piyush.music.oto.session.artwork")
                setAttribute("android:exported", "false")
                setAttribute("android:grantUriPermissions", "true")
            }
        }
        val metadata = method("copertina della sessione locale", PUBLISHER,
            "à($PUBLISHER${SONG}JJLϲ̍;)Ljava/lang/Object;", ALBUM_ART, "android.media.metadata.ART",
            "android.media.metadata.DISPLAY_TITLE", PUT_BITMAP, PUT_STRING, PUBLISH)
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
            const-string v$key, "android.media.metadata.ART"
            invoke-virtual {v$builder, v$key, v$cover}, $PUT_BITMAP
            const-string v$key, "android.media.metadata.DISPLAY_ICON"
            invoke-virtual {v$builder, v$key, v$cover}, $PUT_BITMAP
            invoke-static {v$cover, v5, v6}, $ARTWORK_RUNTIME->remember(Landroid/graphics/Bitmap;J)Ljava/lang/String;
            move-result-object v$cover
            if-eqz v$cover, :no_uri
            const-string v$key, "android.media.metadata.DISPLAY_ICON_URI"
            invoke-virtual {v$builder, v$key, v$cover}, $PUT_STRING
            const-string v$key, "android.media.metadata.ART_URI"
            invoke-virtual {v$builder, v$key, v$cover}, $PUT_STRING
            const-string v$key, "android.media.metadata.ALBUM_ART_URI"
            invoke-virtual {v$builder, v$key, v$cover}, $PUT_STRING
        """, ExternalLabel("no_uri", afterCover))
        metadata.replaceInstruction(coverKey - 1, "invoke-static {v$cover}, $ARTWORK_RUNTIME->clearIfMissing(Landroid/graphics/Bitmap;)V")
        metadata.addInstructions(coverKey, """
            if-eqz v$cover, :no_cover
        """, ExternalLabel("no_cover", afterCover))

        val target = method("dimensioni Glide della copertina della notifica", "Lc̏;",
            "<init>($NOTIFICATION_ART$SONG)V", GLIDE_TARGET)
        val constructor = target.reference("target Glide della notifica", GLIDE_TARGET)
        val edge = target.implementation!!.instructions[constructor - 1] as? NarrowLiteralInstruction
        if (edge?.opcode != Opcode.CONST_16 || edge.narrowLiteral != 192) {
            throw PatchException("Fingerprint copertina della notifica: dimensione Glide attesa 192 px")
        }
        target.replaceInstruction(constructor - 1, "const/16 p1, 0x300")

        method("supporto URI dell’icona di notifica", ICON, "a̅(Landroid/content/Context;)Landroid/graphics/drawable/Icon;",
            "$ICON->á:Ljava/lang/Object;",
            "Landroid/graphics/drawable/Icon;->createWithContentUri(Ljava/lang/String;)Landroid/graphics/drawable/Icon;")
        val notification = method("copertina della notifica locale", NOTIFICATION_ART,
            "a̫(Landroid/graphics/Bitmap;${SONG}Z)V", "$SONG->getAlbumName()Ljava/lang/String;",
            "$ICON->à(Landroid/graphics/Bitmap;)$ICON", LARGE_ICON_FIELD, BUILD_NOTIFICATION)
        val build = notification.reference("costruzione della notifica di riproduzione", BUILD_NOTIFICATION)
        notification.addInstructions(build, """
            if-eqz p1, :build
            iget-object v3, p1, $ICON->á:Ljava/lang/Object;
            invoke-static {v3}, $ARTWORK_RUNTIME->notificationUri(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v3
            if-eqz v3, :build
            new-instance v0, $ICON
            const/4 v1, 0x4
            invoke-direct {v0, v1}, $ICON-><init>(I)V
            iput-object v3, v0, $ICON->á:Ljava/lang/Object;
            iput-object v0, v2, $LARGE_ICON_FIELD
        """, ExternalLabel("build", notification.implementation!!.instructions[build]))
        notification.addInstructions(0, """
            invoke-virtual {p2}, $SONG->getId()J
            move-result-wide v0
            invoke-static {p1, v0, v1}, $ARTWORK_RUNTIME->forNotification(Landroid/graphics/Bitmap;J)Landroid/graphics/Bitmap;
            move-result-object p1
        """)
    }
}
