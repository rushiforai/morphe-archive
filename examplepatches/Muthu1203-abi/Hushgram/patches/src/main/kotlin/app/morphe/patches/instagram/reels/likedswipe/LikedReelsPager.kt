/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.morphe.patches.instagram.reels.likedswipe

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.instagram.download.reel.rewriteStub
import app.morphe.patches.instagram.misc.comment.call
import app.morphe.patches.instagram.misc.comment.code
import app.morphe.patches.instagram.misc.comment.field
import app.morphe.patches.instagram.misc.extension.classesLoadingString
import app.morphe.patches.instagram.misc.extension.localRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val LIKED_REELS_MORE = "$LIKED_REELS->more(Ljava/util/List;)Ljava/lang/String;"
internal const val LIKED_REELS_WAITING = "$LIKED_REELS->waiting()Ljava/util/concurrent/Callable;"
internal const val LIKED_REELS_PAGE = "$LIKED_REELS->page(Ljava/util/List;Ljava/lang/String;)Ljava/util/List;"

private const val SESSION = "Lcom/instagram/common/session/UserSession;"
private const val TEXT = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val CALLABLE = "Ljava/util/concurrent/Callable;"
private const val REELS_API = "Lcom/instagram/clips/api/ClipsApiUtilHelper;"
private const val PAGING_INFO = "Lcom/instagram/api/schemas/PagingInfo;"
private const val PAGING = "Lcom/instagram/api/schemas/PagingInfoImpl;"
private const val PAGING_MADE = "$PAGING-><init>(Ljava/lang/Boolean;${TEXT}Z)V"

/** What the pager of a fixed list of reels puts between their ids to look a first page up among those it kept. */
private const val ID_SEPARATOR = ","

/**
 * The pager behind a fixed list viewer. [next] answers its page after the first, which Instagram leaves
 * empty. Its reels' ids are in [ids], and [request] asks Instagram for the reels of a JSON array of
 * ids. [submit] hands a Callable to [executor] under the number [task], and [page] makes a page of what
 * it answers, a [request]'s own type. An empty page is a [response] made
 * from a [body], whose [paging] says whether more come after it. Each is a smali reference.
 */
internal data class LikedPager(
    val next: Method,
    val ids: String,
    val request: String,
    val submit: String,
    val executor: String,
    val task: Long,
    val page: String,
    val response: String,
    val body: String,
    val paging: String,
)

private fun refusePager(why: String): Nothing = throw PatchException("Swipe through liked reels: $why")

/**
 * Finds [LikedPager] before anything changes: the one class whose first page, from a session and a
 * boolean, asks [REELS_API] for its reels, or answers a page it kept with its [PAGING_INFO] set again. Its
 * next page, from a session and a text, only hands an executor a Callable and makes a page of it.
 * Everything the hook and the bridge name has to be public.
 */
internal fun BytecodePatchContext.findLikedPager(): LikedPager {
    fun Method.takes(vararg types: String) = !AccessFlags.STATIC.isSet(accessFlags) && parameterTypes.map(Any::toString) == types.toList()
    fun Method.request() = code().mapNotNull { it.call() }.filter {
        it.definingClass == REELS_API && it.parameterTypes.map(Any::toString) == listOf(SESSION, TEXT)
    }
    val found = classesLoadingString(ID_SEPARATOR).flatMap { kept ->
        kept.methods.filter { it.takes(SESSION, "Z") && it.request().isNotEmpty() && it.code().any { set -> set.opcode == Opcode.IPUT_OBJECT && set.field()?.type == PAGING_INFO } }
            .map { kept to it }
    }
    val (pager, first) = found.singleOrNull() ?: refusePager("${found.size} pagers of a fixed list of reels, not one")
    val where = "${pager.type}->${first.name}"
    val next = pager.methods.filter { it.takes(SESSION, TEXT) && it.returnType == first.returnType }.singleOrNull()
        ?: refusePager("${pager.type} hasn't one method for its next page")
    val request = first.request().singleOrNull() ?: refusePager("$where asks for its reels more than once")

    val ids = first.code().filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.field() }
        .filter { it.definingClass == pager.type && it.type == LIST }.distinctBy { "$it" }.singleOrNull()
        ?: refusePager("$where doesn't read one list of ids")
    val paging = first.code().filter { it.opcode == Opcode.IPUT_OBJECT }.mapNotNull { it.field() }.singleOrNull { it.type == PAGING_INFO }
        ?: refusePager("$where doesn't set one page's $PAGING_INFO")
    val held = first.code().filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.field() }.singleOrNull { it.type == paging.definingClass }
        ?: refusePager("$where doesn't read one ${paging.definingClass} off a page")

    val code = next.code()
    val calls = code.filter { it.call() != null }
    val (submit, page) = calls.takeIf {
        it.size == 2 && it[0].opcode == Opcode.INVOKE_VIRTUAL && it[0].call()!!.parameterTypes.map(Any::toString) == listOf(CALLABLE, "I") &&
            it[1].opcode == Opcode.INVOKE_STATIC && it[1].call()!!.parameterTypes.size == 1 && it[1].call()!!.returnType == request.returnType
    }?.map { it.call()!! } ?: refusePager("${pager.type}->${next.name} doesn't just answer what a Callable makes")
    val executor = code.filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { it.field() }
        .singleOrNull { it.type == submit.definingClass } ?: refusePager("${pager.type}->${next.name} doesn't read one executor")
    val task = code.filterIsInstance<WideLiteralInstruction>().singleOrNull()?.wideLiteral
        ?: refusePager("${pager.type}->${next.name} doesn't name its task by one number")
    if (next.localRegisterCount() < 3) refusePager("${pager.type}->${next.name} has no three locals for the hook")

    requirePublic(ids, request, submit, page, executor, paging)
    requireMade(held.definingClass, listOf(paging.definingClass))
    requireMade(paging.definingClass, emptyList())
    requireMade(PAGING, listOf("Ljava/lang/Boolean;", TEXT, "Z"))
    return LikedPager(next, "$ids", "$request", "$submit", "$executor", task, "$page", held.definingClass, paging.definingClass, "$paging")
}

internal fun BytecodePatchContext.named(type: String): ClassDef = classDefByOrNull(type) ?: refusePager("$type isn't in this build")

internal fun BytecodePatchContext.requirePublic(vararg members: Any) = members.forEach { member ->
    val owner: ClassDef
    val flags = when (member) {
        is FieldReference -> {
            owner = named(member.definingClass)
            owner.fields.singleOrNull { it.name == member.name && it.type == member.type }?.accessFlags
        }
        is MethodReference -> {
            owner = named(member.definingClass)
            owner.methods.singleOrNull {
                it.name == member.name && it.returnType == member.returnType &&
                    it.parameterTypes.map(Any::toString) == member.parameterTypes.map(Any::toString)
            }?.accessFlags
        }
        else -> refusePager("$member is no member")
    }
    if (flags == null || !AccessFlags.PUBLIC.isSet(flags) || !AccessFlags.PUBLIC.isSet(owner.accessFlags)) refusePager("$member isn't public")
}

private fun BytecodePatchContext.requireMade(type: String, from: List<String>) {
    val made = named(type)
    if (!AccessFlags.PUBLIC.isSet(made.accessFlags) || AccessFlags.ABSTRACT.isSet(made.accessFlags) || made.methods.none {
            it.name == "<init>" && it.parameterTypes.map(Any::toString) == from && AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
    ) {
        refusePager("$type can't be made from $from")
    }
}

/**
 * Has the pager's next page ask [LIKED_REELS_MORE] first, with the reels it opened with. Ids come back
 * for a page of their reels, an empty text for a page that waits for them, and nothing where the list is
 * another viewer's, or Likes has ended, and Instagram's own empty page stands. Writes the empty page's bridge.
 */
internal fun BytecodePatchContext.hookLikedPager(pager: LikedPager) {
    val bridges = mutableClassDefBy(LIKED_REELS)
    val empty = bridges.methods.singleOrNull { it.name == "emptyPage" && it.parameterTypes.isEmpty() }
        ?: refusePager("the extension has no emptyPage bridge")
    rewriteStub(
        bridges, empty, 4,
        """
            new-instance v0, $PAGING
            const/4 v1, 0x0
            const-string v2, "1"
            const/4 v3, 0x1
            invoke-direct { v0, v1, v2, v3 }, $PAGING_MADE
            new-instance v1, ${pager.body}
            invoke-direct { v1 }, ${pager.body}-><init>()V
            iput-object v0, v1, ${pager.paging}
            new-instance v2, ${pager.response}
            invoke-direct { v2, v1 }, ${pager.response}-><init>(${pager.body})V
            return-object v2
        """,
    )
    val next = mutableClassDefBy(pager.next.definingClass).methods.single {
        it.name == pager.next.name && it.returnType == pager.next.returnType &&
            it.parameterTypes.map(Any::toString) == pager.next.parameterTypes.map(Any::toString)
    }
    next.addInstructionsWithLabels(
        0,
        """
            iget-object v0, p0, ${pager.ids}
            invoke-static { v0 }, $LIKED_REELS_MORE
            move-result-object v0
            if-eqz v0, :instagram
            invoke-virtual { v0 }, Ljava/lang/String;->isEmpty()Z
            move-result v1
            if-nez v1, :waiting
            invoke-static { p1, v0 }, ${pager.request}
            move-result-object v0
            return-object v0
            :waiting
            sget-object v0, ${pager.executor}
            invoke-static { }, $LIKED_REELS_WAITING
            move-result-object v1
            const v2, ${pager.task}
            invoke-virtual { v0, v1, v2 }, ${pager.submit}
            move-result-object v0
            invoke-static { v0 }, ${pager.page}
            move-result-object v0
            return-object v0
        """,
        ExternalLabel("instagram", next.getInstruction(0)),
    )
}
