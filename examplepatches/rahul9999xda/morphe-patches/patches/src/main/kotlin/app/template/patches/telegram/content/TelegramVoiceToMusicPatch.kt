package app.template.patches.telegram.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.MessageObjectIsMusicFingerprint
import app.template.patches.telegram.Telegram1344DocumentIsMusicAndroidFingerprint
import app.template.patches.telegram.Telegram1344DocumentIsMusicWebFingerprint
import app.template.patches.telegram.Telegram1343DocumentIsMusicAndroidFingerprint
import app.template.patches.telegram.Telegram1343DocumentIsMusicWebFingerprint
import app.template.patches.telegram.Telegram1342DocumentIsMusicAndroidFingerprint
import app.template.patches.telegram.Telegram1342DocumentIsMusicWebFingerprint
import app.template.patches.telegram.Telegram1341DocumentIsMusicAndroidFingerprint
import app.template.patches.telegram.Telegram1341DocumentIsMusicWebFingerprint
import app.template.patches.telegram.Telegram1340DocumentIsMusicNormalFingerprint
import app.template.patches.telegram.Telegram1340DocumentIsMusicWebFingerprint
import app.template.patches.telegram.Telegram1331DocumentIsMusicNormalFingerprint
import app.template.patches.telegram.Telegram1331DocumentIsMusicWebFingerprint
import app.template.patches.telegram.TelegramR8DocumentIsMusicNormalFingerprint
import app.template.patches.telegram.TelegramR8DocumentIsMusicWebFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency

/**
 * Makes voice-note documents eligible for the music-player path without changing
 * Telegram's voice-message classification used by Raise-to-Listen/proximity logic.
 */
@Suppress("unused")
val telegramVoiceToMusicPatch = bytecodePatch(
    name = "Voice to music",
    description = "Plays voice notes through the music-player path while preserving Raise-to-Listen.",
    default = true,
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )

    dependsOn(telegramSpoofDependency())

    execute {
        val currentDocumentClassifier =
            Telegram1344DocumentIsMusicAndroidFingerprint.methodOrNull
                ?: Telegram1344DocumentIsMusicWebFingerprint.methodOrNull
                ?: Telegram1343DocumentIsMusicAndroidFingerprint.methodOrNull
                ?: Telegram1343DocumentIsMusicWebFingerprint.methodOrNull
                ?: Telegram1342DocumentIsMusicAndroidFingerprint.methodOrNull
                ?: Telegram1342DocumentIsMusicWebFingerprint.methodOrNull
                ?: Telegram1341DocumentIsMusicAndroidFingerprint.methodOrNull
                ?: Telegram1341DocumentIsMusicWebFingerprint.methodOrNull
                ?: Telegram1340DocumentIsMusicNormalFingerprint.methodOrNull
                ?: Telegram1340DocumentIsMusicWebFingerprint.methodOrNull
                ?: Telegram1331DocumentIsMusicNormalFingerprint.methodOrNull
                ?: Telegram1331DocumentIsMusicWebFingerprint.methodOrNull
                ?: TelegramR8DocumentIsMusicNormalFingerprint.methodOrNull
                ?: TelegramR8DocumentIsMusicWebFingerprint.methodOrNull

        if (currentDocumentClassifier != null) {
            // Telegram Android/Web classifiers use the verified six-register
            // implementation. Keep the original classifier as the fall-through.
            require(currentDocumentClassifier.implementation!!.registerCount >= 6) {
                "Telegram document classifier has insufficient scratch registers"
            }
            currentDocumentClassifier.addInstructions(0, """
                if-eqz p0, :morphe_voice_music_original
                iget-object v0, p0, Lorg/telegram/tgnet/TLRPC${'$'}Document;->attributes:Ljava/util/ArrayList;
                if-eqz v0, :morphe_voice_music_original
                const/4 v1, 0x0
                :morphe_voice_music_loop
                invoke-virtual {v0}, Ljava/util/ArrayList;->size()I
                move-result v2
                if-ge v1, v2, :morphe_voice_music_original
                invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
                move-result-object v2
                instance-of v3, v2, Lorg/telegram/tgnet/TLRPC${'$'}TL_documentAttributeAudio;
                if-eqz v3, :morphe_voice_music_next
                iget-boolean v3, v2, Lorg/telegram/tgnet/TLRPC${'$'}DocumentAttribute;->voice:Z
                if-eqz v3, :morphe_voice_music_original
                const/4 v0, 0x1
                return v0
                :morphe_voice_music_next
                add-int/lit8 v1, v1, 0x1
                goto :morphe_voice_music_loop
                :morphe_voice_music_original
                nop
            """)
        } else {
            // Older named-class builds retain their independent MessageObject hook.
            MessageObjectIsMusicFingerprint.method.addInstructions(
                0,
                """
                    iget-object v0, p0, Lorg/telegram/messenger/MessageObject;->messageOwner:Lorg/telegram/tgnet/TLRPC${'$'}Message;
                    invoke-static { v0 }, Lorg/telegram/messenger/MessageObject;->isVoiceMessage(Lorg/telegram/tgnet/TLRPC${'$'}Message;)Z
                    move-result v0
                    if-eqz v0, :morphe_voice_to_music_not_voice
                    const/4 v0, 0x1
                    return v0
                    :morphe_voice_to_music_not_voice
                    nop
                """,
            )
        }
    }
}
