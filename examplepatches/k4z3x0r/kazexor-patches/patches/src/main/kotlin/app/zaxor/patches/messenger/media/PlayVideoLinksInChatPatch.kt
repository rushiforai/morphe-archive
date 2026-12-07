// patches/src/main/kotlin/app/zaxor/patches/messenger/media/PlayVideoLinksInChatPatch.kt
// Kotlin / Morphe Patcher 2.7 / Open YouTube, TikTok, Instagram & Facebook video links inside an ephemeral in-chat WebView dialog

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

private const val BROWSER_LAUNCHER = "Lcom/facebook/messaging/browser/util/MessengerBrowserLauncher;"

@Suppress("unused")
val playVideoLinksInChatPatch = bytecodePatch(
    name = "Play video links in chat",
    description = "Plays YouTube, TikTok, Instagram, and Facebook video links inside a clean floating in-chat embed dialog with automatic cookie and storage wipe on close. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.PLAY_VIDEO_LINKS_IN_CHAT)
        val targets = LinkedHashSet<Pair<String, String>>()

        // 1) MessengerBrowserLauncher (Context, Uri, FbUserSession, L..., L...)V
        classDefByOrNull(BROWSER_LAUNCHER)?.let { cls ->
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V" || m.localRegisterCount() < 2) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size >= 3 && pts[0] == "Landroid/content/Context;" &&
                    pts[1] == "Landroid/net/Uri;" && pts[2] == FB_USER_SESSION
                ) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }

        // 2) Instagram hand-off (Context, Uri)V containing "InstagramLinkLauncher" & "com.instagram.android"
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V" || m.localRegisterCount() < 2) continue
                if (m.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;", "Landroid/net/Uri;")) continue
                val strs = m.stringConstants()
                if ("InstagramLinkLauncher" in strs && "com.instagram.android" in strs) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }

        if (targets.isEmpty()) {
            throw PatchException("Messenger playVideoLinksInChat: Could not locate MessengerBrowserLauncher or InstagramLinkLauncher")
        }

        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
            val ctxReg = m.parameterRegister(if (isStatic) 0 else 1)
            val uriReg = m.parameterRegister(if (isStatic) 1 else 2)
            m.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, v$ctxReg
                    move-object/from16 v1, v$uriReg
                    invoke-static {v0, v1}, $MEDIA_MENUS_CLASS->tryPlayVideoLinkInChat(Landroid/content/Context;Landroid/net/Uri;)Z
                    move-result v0
                    if-eqz v0, :stock_open_video_link
                    return-void
                """.trimIndent(),
                ExternalLabel("stock_open_video_link", m.getInstruction(0)),
            )
        }
    }
}
