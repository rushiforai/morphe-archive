/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.translate

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.messagemenu.MessageBoxStyles
import app.morphe.patches.telegram.misc.messagemenu.messageBoxStyles
import app.morphe.patches.telegram.misc.paste.MessageBoxSite
import app.morphe.patches.telegram.misc.paste.MessagePlaceSite
import app.morphe.patches.telegram.misc.paste.plainPasteEditors
import app.morphe.patches.telegram.misc.paste.resolveMessageBox
import app.morphe.patches.telegram.misc.paste.resolveMessagePlace

internal const val TRANSLATE_TYPED = "$EXTENSION_PACKAGE/misc/TranslateTyped;"
private const val MEDIA_DATA = "Lorg/telegram/messenger/MediaDataController;"
private const val CONFIG = "Lorg/telegram/messenger/UserConfig;"
private const val TEXT = "Ljava/lang/CharSequence;"
private const val LIST = "Ljava/util/ArrayList;"
private const val EDITOR = "Landroid/widget/EditText;"
private const val ENTITIES = "getEntities([${TEXT}ZZ)$LIST"

/**
 * Translate what I type: the message box's text menu, which Use normal paste's switches share, and
 * how Telegram reads the formatting off a typed text and puts it back on one.
 */
internal class TranslateTypedSite(private val box: MessageBoxSite, private val place: MessagePlaceSite, private val styles: MessageBoxStyles) {
    fun insert(context: BytecodePatchContext) {
        box.insert(context)
        place.insert(context)
        writeStubs(context, install = true)
    }

    fun writeStubs(context: BytecodePatchContext, install: Boolean) = with(context) {
        // Another account in front means the chat this was typed in isn't.
        writeStub(TRANSLATE_TYPED, "user", 4, """
            sget v0, $CONFIG->selectedAccount:I
            if-ne v0, p0, :hush_none
            invoke-static {p0}, $CONFIG->getInstance(I)$CONFIG
            move-result-object v0
            invoke-virtual {v0}, $CONFIG->getClientUserId()J
            move-result-wide v0
            return-wide v0
            :hush_none
            const-wide/16 v0, 0x0
            return-wide v0
        """, install)
        writeStub(TRANSLATE_TYPED, "entities", 4, """
            invoke-static {p0}, $MEDIA_DATA->getInstance(I)$MEDIA_DATA
            move-result-object v0
            const/4 v1, 0x1
            invoke-virtual {v0, p1, v1, v1}, $MEDIA_DATA->$ENTITIES
            move-result-object v0
            return-object v0
        """, install)
        writeStub(TRANSLATE_TYPED, "styled", 4, """
            ${styles.call("p0", "p1", "p2")}
            move-result-object v0
            return-object v0
        """, install)
    }
}

internal fun BytecodePatchContext.resolveTranslateTyped(): TranslateTypedSite {
    requireStatusMethod("translateTyped")
    controlHook(TRANSLATE_TYPED, "user", listOf("I"), "J")
    controlHook(TRANSLATE_TYPED, "entities", listOf("I", "[$TEXT"), LIST)
    controlHook(TRANSLATE_TYPED, "styled", listOf(EDITOR, TEXT, LIST), TEXT)
    controlMembers(MEDIA_DATA, "static getInstance(I)$MEDIA_DATA", ENTITIES)
    controlMembers(CONFIG, "static selectedAccount:I", "static getInstance(I)$CONFIG", "getClientUserId()J")
    val site = TranslateTypedSite(resolveMessageBox(plainPasteEditors().second.definingClass), resolveMessagePlace(), messageBoxStyles())
    site.writeStubs(this, install = false)
    return site
}
