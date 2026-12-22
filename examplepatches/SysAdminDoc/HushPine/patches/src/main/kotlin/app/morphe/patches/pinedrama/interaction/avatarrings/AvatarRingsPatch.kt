/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.avatarrings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val RINGS = "Lapp/morphe/extension/pinedrama/feed/AvatarRings;"
private const val AVATAR = "Lcom/ss/android/ugc/aweme/feed/assem/avatar/"
internal const val AVATAR_USER = "Lcom/ss/android/ugc/aweme/profile/model/User;"
private const val AVATAR_AWEME = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"

/**
 * The feed avatar's bind: it attaches FeedAvatarLiveAssem when the author live check says yes
 * and FeedAvatarSocialPublishAssem when the author has a story. R8 renames it (MF on PineDrama
 * 48.2.3); it is the wrap's only VideoItemParams-to-void method that names the live assem.
 */
internal object FeedAvatarWrapBindFingerprint : Fingerprint(
    definingClass = "${AVATAR}FeedAvatarAssemWrap;",
    parameters = listOf("Lcom/ss/android/ugc/aweme/feed/model/VideoItemParams;"),
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.CONST_CLASS &&
                ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                "${AVATAR}FeedAvatarLiveAssem;"
        } == true
    },
)

/**
 * Where the feed avatar's bind reads the author's story status: each `User.getStoryStatus()`
 * call's index and the register its move-result takes. PineDrama's stories tray asks the same
 * getter (StoryInboxItem.hasUnreadStory) and drops anyone it answers 0 for, so the feed's own
 * read is filtered here instead of the getter.
 */
internal fun Method.feedStoryStatusReads(): List<Pair<Int, Int>> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    return code.withIndex().mapNotNull { (index, instruction) ->
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
        val call = (instruction as ReferenceInstruction).reference as? MethodReference ?: return@mapNotNull null
        if (call.definingClass != AVATAR_USER || call.name != "getStoryStatus" || call.returnType != "I" ||
            call.parameterTypes.isNotEmpty()
        ) {
            return@mapNotNull null
        }
        val result = code.getOrNull(index + 1)
        if (result?.opcode != Opcode.MOVE_RESULT) return@mapNotNull null
        index to (result as OneRegisterInstruction).registerA
    }
}

private fun MethodReference.isAuthorLiveCheck() =
    returnType == "Z" && parameterTypes.map { it.toString() } == listOf(AVATAR_AWEME, AVATAR_USER)

/**
 * The author live check the feed avatar's bind calls: one static (Aweme, User)Z method, renamed
 * by R8 on every build (0cW0.LIZIZ on PineDrama 48.2.3).
 */
internal fun Method.authorLiveCheck(): MethodReference {
    val calls = implementation?.instructions?.toList().orEmpty()
        .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.isAuthorLiveCheck() }
        .distinctBy { it.toString() }
    return calls.singleOrNull()
        ?: throw PatchException("Feed avatar bind calls ${calls.size} author live checks: $calls")
}

@Suppress("unused")
val avatarRingsPatch = bytecodePatch(
    name = "Remove avatar rings",
    description = "Takes the story and LIVE rings off the creator's picture on the feed, so " +
        "tapping it opens the profile instead of a story or LIVE. It can also open a LIVE " +
        "creator's Story from the picture on their profile. Starts off. Turn it on in HushPine " +
        "settings > Feed screen.",
) {
    category("Feed")
    compatibleWith(*AppCompatibilities.pineDrama())
    dependsOn(settingsPatch, sharedExtensionPatch)

    execute {
        // #233: the profile picture opens a LIVE creator's Story first, on its own switch. Its tap
        // is found before anything is written.
        val profileTap = ProfileAvatarClickFingerprint.method

        FeedAvatarWrapBindFingerprint.method.apply {
            val reads = feedStoryStatusReads()
            if (reads.isEmpty()) throw PatchException("Remove avatar rings: the feed avatar no longer reads a story status.")
            // Later reads first, so an insert doesn't move the next one. A plain insert after the
            // move-result: a path that jumps past the read never runs the filter.
            for ((index, register) in reads.asReversed()) {
                addInstructions(index + 2, """
                    invoke-static/range { v$register .. v$register }, $RINGS->storyStatus(I)I
                    move-result v$register
                """)
            }

            val liveCheck = authorLiveCheck()
            mutableClassDefBy(liveCheck.definingClass).methods.single { method ->
                method.name == liveCheck.name && method.returnType == liveCheck.returnType &&
                    method.parameterTypes.map { it.toString() } == liveCheck.parameterTypes.map { it.toString() }
            }.apply {
                findInstructionIndicesReversedOrThrow { opcode == Opcode.RETURN }.forEach { index ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    addInstructionsAtControlFlowLabel(index, """
                        invoke-static/range { v$register .. v$register }, $RINGS->authorLive(Z)Z
                        move-result v$register
                    """)
                }
            }
        }

        SettingsStatusLoadFingerprint.method.addInstruction(0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableAvatarRings()V")

        profileTap.hookStoryOverLive()
    }
}
