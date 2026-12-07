// patches/src/main/kotlin/app/zaxor/patches/messenger/media/CustomChatSoundsPatch.kt
package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import java.security.MessageDigest

private const val MAX_SOUND_BYTES = 1_048_576L
private const val SHA_NEW_MSG = "724eedfb0f57edff1b82468d3f9f9076f790a7041e55c2df42113053ed7c10c2"
private const val SHA_SEND = "f4751c0839ad07327aec9c097221e4a3fcbdd461bc6b303a2522051366498c9c"
private const val SHA_SENT = "e765cf8d429db8aa6e24cfea5ecb7a147b940ebf837523ca0161df3365524f7"
private const val SHA_IN_APP = "dfcdabe221fe3b72b3d052d446b5249cf0470af8defc1ac316c5d68a3704f60f"

private fun fileSha256(file: File): String {
    val md = MessageDigest.getInstance("SHA-256")
    val bytes = file.readBytes()
    return md.digest(bytes).joinToString("") { "%02x".format(it) }
}

private fun isSupportedAudioBytes(b: ByteArray): Boolean {
    if (b.size < 12) return false
    val ogg = b[0] == 'O'.code.toByte() && b[1] == 'g'.code.toByte() && b[2] == 'g'.code.toByte() && b[3] == 'S'.code.toByte()
    val ftyp = b[4] == 'f'.code.toByte() && b[5] == 't'.code.toByte() && b[6] == 'y'.code.toByte() && b[7] == 'p'.code.toByte()
    val id3 = b[0] == 'I'.code.toByte() && b[1] == 'D'.code.toByte() && b[2] == '3'.code.toByte()
    val adts = (b[0].toInt() and 0xFF) == 0xFF && (b[1].toInt() and 0xE0) == 0xE0
    val wav = b[0] == 'R'.code.toByte() && b[1] == 'I'.code.toByte() && b[2] == 'F'.code.toByte() && b[3] == 'F'.code.toByte() &&
        b[8] == 'W'.code.toByte() && b[9] == 'A'.code.toByte() && b[10] == 'V'.code.toByte() && b[11] == 'E'.code.toByte()
    return ogg || ftyp || id3 || adts || wav
}

@Suppress("unused")
val customChatSoundsPatch = bytecodePatch(
    name = "Use your own chat sounds",
    description = "Hooks Messenger's in-app sound player so you can pick your own send, sent, and in-app chat sounds at runtime without repatching. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CUSTOM_CHAT_SOUNDS)
        var playerTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (playerTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Z" || m.implementation == null) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts != listOf(cls.type, "F", "I", "I", "Z")) continue
                val refs = m.implementation!!.instructions.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString()
                }.toSet()
                if ("Landroid/content/res/Resources;->openRawResourceFd(I)Landroid/content/res/AssetFileDescriptor;" in refs &&
                    "Landroid/media/MediaPlayer;->setDataSource(Ljava/io/FileDescriptor;JJ)V" in refs
                ) {
                    playerTarget = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = playerTarget
            ?: throw PatchException("Messenger customChatSounds: Could not locate openRawResourceFd audio player")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val openIdx = code.indexOfFirst { ins ->
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                "Landroid/content/res/Resources;->openRawResourceFd(I)Landroid/content/res/AssetFileDescriptor;"
        }
        if (openIdx < 0) {
            throw PatchException("Messenger customChatSounds: Missing openRawResourceFd instruction")
        }
        val regs = code[openIdx].invokeRegisters()
        if (regs.size != 2 || regs[0] >= 16 || regs[1] >= 16) {
            throw PatchException("Messenger customChatSounds: Unexpected register layout at openRawResourceFd")
        }
        m.replaceInstruction(
            openIdx,
            "invoke-static {v${regs[0]}, v${regs[1]}}, $MEDIA_MENUS_CLASS->openCustomChatSoundFd(Landroid/content/res/Resources;I)Landroid/content/res/AssetFileDescriptor;",
        )
    }
}

@Suppress("unused")
val customNewMessageSoundPatch = patch(
    name = "Custom new-message notification sound",
    description = "Replaces Messenger's packaged new-message, send, sent, or in-app raw audio resources (.ogg/.m4a/.mp3/.wav <= 1 MB) by SHA-256 hash at patch time.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val newMessageSoundOpt = stringOption(
        key = "newMessageSoundFile",
        default = "",
        title = "New message notification sound path",
        description = "Optional path to a custom .ogg/.m4a/.mp3/.wav file (<= 1 MB) replacing Messenger's new-message notification sound.",
    )
    val sendSoundOpt = stringOption(
        key = "sendSoundFile",
        default = "",
        title = "Send sound path",
        description = "Optional path to a custom audio file (<= 1 MB) replacing the outgoing message send sound.",
    )
    val sentSoundOpt = stringOption(
        key = "sentSoundFile",
        default = "",
        title = "Sent sound path",
        description = "Optional path to a custom audio file (<= 1 MB) replacing the message sent confirmation sound.",
    )
    val inAppSoundOpt = stringOption(
        key = "inAppSoundFile",
        default = "",
        title = "In-app message sound path",
        description = "Optional path to a custom audio file (<= 1 MB) replacing the incoming in-app message sound.",
    )

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CUSTOM_NEW_MESSAGE_SOUND)
        val wantedBySha = LinkedHashMap<String, File>()
        listOf(
            SHA_NEW_MSG to newMessageSoundOpt.value,
            SHA_SEND to sendSoundOpt.value,
            SHA_SENT to sentSoundOpt.value,
            SHA_IN_APP to inAppSoundOpt.value,
        ).forEach { (sha, rawPath) ->
            val p = rawPath?.trim().orEmpty()
            if (p.isNotEmpty()) {
                val f = File(p)
                if (!f.isFile || f.length() == 0L || f.length() > MAX_SOUND_BYTES) {
                    throw PatchException("Messenger customNewMessageSound: Invalid audio file '$p' (must exist and be <= 1 MB)")
                }
                val bytes = f.readBytes()
                if (!isSupportedAudioBytes(bytes)) {
                    throw PatchException("Messenger customNewMessageSound: Unsupported audio format in '$p'")
                }
                wantedBySha[sha] = f
            }
        }
        val audioEntries = listApkEntries("res/").filter { it.endsWith(".ogg") || it.endsWith(".m4a") }
        if (audioEntries.isEmpty()) {
            throw PatchException("Messenger customNewMessageSound: No stock raw audio resources found in APK")
        }
        if (wantedBySha.isNotEmpty()) {
            audioEntries.forEach { entry ->
                val resFile = resourceFile(entry)
                if (resFile.isFile) {
                    val sha = fileSha256(resFile)
                    val replacement = wantedBySha[sha]
                    if (replacement != null) {
                        resFile.writeBytes(replacement.readBytes())
                    }
                }
            }
        }
    }
}
