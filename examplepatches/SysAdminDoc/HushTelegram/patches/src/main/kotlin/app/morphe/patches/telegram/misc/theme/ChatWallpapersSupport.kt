/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.theme

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val CHAT_WALLPAPERS = "$EXTENSION_PACKAGE/misc/ChatWallpapers;"
internal const val THEME_CONTROLLER = "Lorg/telegram/messenger/ChatThemeController;"
private const val WALLPAPER = "Lorg/telegram/tgnet/TLRPC\$WallPaper;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
internal const val PERSON_WALLPAPER = "Lorg/telegram/tgnet/TLRPC\$UserFull;->wallpaper:$WALLPAPER"
internal const val GROUP_WALLPAPER = "Lorg/telegram/tgnet/TLRPC\$ChatFull;->wallpaper:$WALLPAPER"
private const val READ_COPY = "Landroid/content/SharedPreferences;->getString($STRING$STRING)$STRING"
/** What Telegram puts in front of the account and the chat's ID to name the copy it saved. */
private const val COPY_KEY = "chatWallpaper_"
internal const val PERSON_HOOK = "$CHAT_WALLPAPERS->person($OBJECT$OBJECT)$OBJECT"
internal const val GROUP_HOOK = "$CHAT_WALLPAPERS->group($OBJECT)$OBJECT"
internal const val SAVED_HOOK = "$CHAT_WALLPAPERS->saved($STRING)$STRING"

/** Telegram's lookup of a chat's wallpaper, with where it reads the person's, the group's and the saved copy's. */
internal class ChatWallpapersSite(val method: MutableMethod, private val person: Int, private val group: Int, private val saved: Int) {
    /** The same edits on a copy, so a smali problem refuses before the app is touched. */
    fun rehearse() = insert(MutableMethod(ImmutableMethod.of(method)))

    fun apply() = insert(method)

    private fun insert(target: MutableMethod) {
        val body = target.controlBody()
        // From the last read up, so each index still names its read.
        val copy = body[saved].namedRegisters().single()
        target.addInstructions(saved + 1, """
            invoke-static {v$copy}, $SAVED_HOOK
            move-result-object v$copy
        """)
        val shown = body[group].namedRegisters().first()
        target.addInstructions(group + 1, """
            invoke-static {v$shown}, $GROUP_HOOK
            move-result-object v$shown
            check-cast v$shown, $WALLPAPER
        """)
        val (picked, profile) = body[person].namedRegisters()
        target.addInstructions(person + 1, """
            invoke-static {v$profile, v$picked}, $PERSON_HOOK
            move-result-object v$picked
            check-cast v$picked, $WALLPAPER
        """)
    }
}

/**
 * ChatThemeController.getDialogWallpaper answers which wallpaper a chat has: the person's profile's,
 * the group's or channel's page's, or, until either has loaded, the copy it saved last time. The chat
 * screen is the only one that asks, and draws the wallpaper from Telegram's settings when there's none.
 * Each answer goes through the extension right after it's read, where no branch lands.
 */
internal fun BytecodePatchContext.resolveChatWallpapers(): ChatWallpapersSite {
    requireStatusMethod("ignoreChatWallpapers")
    controlHook(CHAT_WALLPAPERS, "person", listOf(OBJECT, OBJECT), OBJECT)
    controlHook(CHAT_WALLPAPERS, "group", listOf(OBJECT), OBJECT)
    controlHook(CHAT_WALLPAPERS, "saved", listOf(STRING), STRING)
    val method = tgMutableClassDefByOrNull(THEME_CONTROLLER)?.methods?.singleOrNull {
        it.origName == "getDialogWallpaper" && it.origParameterTypes == listOf("J") && it.origReturnType == WALLPAPER
    } ?: throw PatchException("Telegram's lookup of a chat's wallpaper is missing or ambiguous")
    val body = method.controlBody()

    fun returned(field: String, what: String): Int = body.indices.singleOrNull {
        body[it].opcode == Opcode.IGET_OBJECT && body[it].controlRef() == field
    }?.takeIf { at ->
        // The profile's own register still holds it after the read, which the extension asks for its mark.
        val (into, from) = body[at].namedRegisters()
        into != from && body.getOrNull(at + 1)?.let { it.opcode == Opcode.RETURN_OBJECT && it.namedRegisters().single() == into } == true
    } ?: throw PatchException("$what wallpaper isn't answered right after it's read any more")

    val person = returned(PERSON_WALLPAPER, "a person's")
    val group = returned(GROUP_WALLPAPER, "a group's")
    val key = body.indexOfFirst { it.controlString() == COPY_KEY }
    val read = body.indices.singleOrNull { it > key && body[it].controlRef() == READ_COPY }
    val copy = read?.takeIf { key >= 0 }?.plus(1)?.takeIf { body.getOrNull(it)?.opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("the saved copy of a chat's wallpaper isn't read any more")
    val flow = ControlFlow.of(method)
    for (at in listOf(person, group, copy)) {
        val before = body.indices.filter { at + 1 in flow.normal[it] || at + 1 in flow.exceptional[it] }
        if (before != listOf(at)) throw PatchException("another path joins the lookup of a chat's wallpaper at instruction ${at + 1}")
    }
    return ChatWallpapersSite(method, person, group, copy)
}
