/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.ids

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.loadsInt
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val PACK_CREATOR = "$EXTENSION_PACKAGE/misc/PackCreator;"
internal const val PACK_CREATOR_HOOK = "$PACK_CREATOR->opened(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val PACK_TYPE = "Lorg/telegram/tgnet/TLRPC\$TL_messages_stickerSet;"
internal const val PACK_BASE = "Lorg/telegram/tgnet/TLRPC\$messages_StickerSet;"
internal const val PACK_SET = "Lorg/telegram/tgnet/TLRPC\$StickerSet;"
internal const val PACK_SHARE = "Lorg/telegram/messenger/R\$string;->StickersShare:I"
internal const val PACK_COPY_LINK = "Lorg/telegram/messenger/R\$string;->CopyLink:I"

/** Where one sheet opens its menu: [method] reads [menu] at [index] from v[holder], which also keeps the pack in [pack]. */
internal class PackMenuSite(val method: MutableMethod, val index: Int, val holder: Int, val menu: Field, val pack: Field, val free: List<Int>) {
    fun insert(target: MutableMethod) = target.addInstructionsAtControlFlowLabel(index, """
        iget-object v${free[0]}, v$holder, $menu
        iget-object v${free[1]}, v$holder, $pack
        invoke-static {v${free[0]}, v${free[1]}, v$holder}, $PACK_CREATOR_HOOK
    """)
}

internal class PackCreatorPlan(val ids: LocalIdsPlan, val sites: List<PackMenuSite>) {
    val methods get() = sites.map { it.method }

    fun applyTo(context: BytecodePatchContext) {
        context.writePackCreatorStubs(ids, install = true)
        sites.forEach { it.insert(it.method) }
    }
}

/**
 * A sticker pack's sheet and an emoji pack's header each keep the pack they show and one menu,
 * whose first two rows are Share and Copy link. R8 folds the tap that opens the menu into a click
 * listener it shares with others, so the hook goes where that listener reads the menu to open it.
 * The menu is the same kind the profile has, so the row and the closing go through the profile's
 * two calls. Returns what's missing in this build instead when any of it changed.
 */
internal fun BytecodePatchContext.resolvePackCreator(ids: LocalIdsPlan): Pair<PackCreatorPlan?, String?> = try {
    controlHook(PACK_CREATOR, "opened", List(3) { "Ljava/lang/Object;" }, "V")
    controlHook(PACK_CREATOR, "addRow", listOf("Ljava/lang/Object;", "Ljava/lang/String;"), "Landroid/view/View;")
    controlHook(PACK_CREATOR, "closeMenu", listOf("Ljava/lang/Object;"), "V")
    controlMembers("Lorg/telegram/messenger/R\$drawable;", "static msg_openprofile:I")
    // What the extension reads by name.
    controlMembers(PACK_BASE, "set:$PACK_SET")
    controlMembers(PACK_SET, "id:J", "official:Z")
    val sheets = classDefsMentioning(Mention.allReferences(listOf(PACK_SHARE, PACK_COPY_LINK)))
        .filter { !it.type.startsWith("Lapp/hushtelegram/") && it.packField() != null && it.methods.any(Method::buildsPackMenu) }
    controlShape(sheets.size == 2, "a sticker pack's sheet and an emoji pack's header aren't the only two with a pack's menu (${sheets.size})")
    val plan = PackCreatorPlan(ids, sheets.map { packMenuSite(it, ids) })
    controlShape(plan.sites.map { it.method }.distinct().size == 2, "both pack menus open from one place")
    // All of it on copies first, so a refusal leaves the app as it was.
    writePackCreatorStubs(ids, install = false)
    plan.sites.forEach { it.insert(MutableMethod(ImmutableMethod.of(it.method))) }
    plan to null
} catch (refused: Exception) {
    null to (refused.message ?: "a pack's menu changed")
}

internal fun ClassDef.packField(): Field? =
    fields.filter { it.origType == PACK_TYPE && !AccessFlags.STATIC.isSet(it.accessFlags) }.singleOrNull()

internal fun Method.buildsPackMenu(): Boolean {
    val body = controlBody()
    return listOf(PACK_SHARE, PACK_COPY_LINK).all { label -> body.any { it.loadsInt() && it.controlRef() == label } }
}

private fun BytecodePatchContext.packMenuSite(sheet: ClassDef, ids: LocalIdsPlan): PackMenuSite {
    val owner = sheet.origType
    val pack = sheet.packField()!!
    /** The menu's class and the ones it extends, as this build names them. */
    fun line(type: String) = generateSequence(classDefByOrNull(type)) { menu -> menu.superclass?.let(::classDefByOrNull) }.map { it.type }.toList()
    val menus = sheet.fields.filter { field ->
        !AccessFlags.STATIC.isSet(field.accessFlags) && line(field.type).containsAll(listOf(ids.addRow.definingClass, ids.dismiss.definingClass))
    }
    val menu = menus.controlSingle("$owner menu")
    val menuLine = line(menu.type)
    val sites = classDefsMentioning(Mention.member(menu.definingClass, menu.name)).flatMap { it.methods }.flatMap { method ->
        val body = method.controlBody()
        // menu = sheet.menu; [null;] menu.toggleSubMenu(null, null); return
        body.indices.filter { at ->
            if (body[at].opcode != Opcode.IGET_OBJECT || body[at].controlField()?.toString() != menu.toString()) return@filter false
            val open = if (body.getOrNull(at + 1)?.opcode == Opcode.CONST_4) at + 2 else at + 1
            val call = body.getOrNull(open)?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.call() ?: return@filter false
            val named = body[open].namedRegisters()
            call.definingClass in menuLine && call.returnType == "V" &&
                call.parameterTypes.map { it.toString() }.let { p -> p.size == 2 && p[0] == "Landroid/view/View;" && p[1] in menuLine } &&
                named.size == 3 && named[0] == body[at].namedRegisters()[0] && named[1] == named[2] &&
                body.getOrNull(open + 1)?.opcode == Opcode.RETURN_VOID
        }.map { method to it }
    }
    val (found, index) = sites.controlSingle("place that opens the menu on $owner")
    val opener = tgMutableClassDefBy(found.definingClass)
    controlShape(opener.interfaces.any { it == "Landroid/view/View\$OnClickListener;" }, "$owner opens its menu from something else than a tap")
    // The listener reads the menu already. The pack has to be as open to it.
    val sees = AccessFlags.PUBLIC.isSet(pack.accessFlags) && AccessFlags.PUBLIC.isSet(sheet.accessFlags) ||
        !AccessFlags.PRIVATE.isSet(pack.accessFlags) && opener.type.substringBeforeLast('/', "") == sheet.type.substringBeforeLast('/', "")
    controlShape(sees, "$owner keeps its pack to itself")
    val method = opener.methods.single { it.toString() == found.toString() }
    val holder = method.controlBody()[index].namedRegisters()[1]
    controlShape(holder <= 15, "$owner sits past the registers a call can name")
    return PackMenuSite(method, index, holder, menu, pack, method.freeLocalsAt("Pack creator", index, 2))
}

private fun BytecodePatchContext.writePackCreatorStubs(ids: LocalIdsPlan, install: Boolean) {
    writeStub(PACK_CREATOR, "addRow", 4, """
        check-cast p0, ${ids.addRow.definingClass}
        const v0, 0x48545043
        sget v1, Lorg/telegram/messenger/R${'$'}drawable;->msg_openprofile:I
        invoke-virtual {p0, v0, v1, p1}, ${ids.addRow}
        move-result-object v0
        return-object v0
    """, install)
    writeStub(PACK_CREATOR, "closeMenu", 1, """
        check-cast p0, ${ids.dismiss.definingClass}
        invoke-virtual {p0}, ${ids.dismiss}
        return-void
    """, install)
}
