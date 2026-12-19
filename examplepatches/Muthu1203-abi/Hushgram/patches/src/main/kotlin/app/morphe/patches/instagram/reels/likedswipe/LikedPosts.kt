/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.morphe.patches.instagram.reels.likedswipe

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.instagram.download.pandoGetter
import app.morphe.patches.instagram.misc.comment.call
import app.morphe.patches.instagram.misc.comment.code
import app.morphe.patches.instagram.misc.comment.field
import app.morphe.patches.instagram.misc.extension.classesLoadingString
import app.morphe.patches.instagram.misc.extension.loadsString
import app.morphe.patches.instagram.misc.extension.modelMedia
import app.morphe.patches.instagram.reels.partnership.fillStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** The path of Instagram's own request for the posts you liked, newest first, and the names its answer comes with. */
internal const val LIKED_PATH = "feed/liked/"
private const val ITEMS = "items"
private const val NEXT = "next_max_id"
private const val PARSE = "unsafeParseFromJson"

private const val SESSION = "Lcom/instagram/common/session/UserSession;"
private const val TEXT = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val OBJECT = "Ljava/lang/Object;"

/**
 * Instagram's request for the posts you liked. [start] makes one from the static [api] and [parser] and a
 * session, [path] takes its path, [after] what asks for the page after another, and [finish] makes a call
 * of it, whose [task] does the work where it's run. [result] then answers a [success] holding the answer
 * in [value], or something else when it failed. The answer, an [answer], keeps its posts in [posts] and
 * what asks for the page after it in [next]. Each is a smali reference.
 */
internal data class LikedPosts(
    val api: String,
    val parser: String,
    val start: String,
    val path: String,
    val after: String,
    val finish: String,
    val task: String,
    val result: String,
    val success: String,
    val value: String,
    val answer: String,
    val posts: String,
    val next: String,
)

private fun refuseLiked(why: String): Nothing = throw PatchException("Swipe through liked reels: $why")

private fun Instruction.text() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.type() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/**
 * Finds [LikedPosts] before anything changes, off the one method loading [LIKED_PATH], the call it makes
 * running its task, and the parser reading its answer. Everything named has to be public.
 */
internal fun BytecodePatchContext.findLikedPosts(): LikedPosts {
    val asks = classesLoadingString(LIKED_PATH).flatMap { it.methods }.filter { it.implementation != null && loadsString(it, LIKED_PATH) }
    val ask = asks.singleOrNull() ?: refuseLiked("${asks.size} methods ask for $LIKED_PATH, not one")
    val where = "${ask.definingClass}->${ask.name}"
    val code = ask.code()
    val at = code.indexOfFirst { it.text() == LIKED_PATH }

    val startAt = (at downTo 0).firstOrNull {
        val call = code[it].call()
        call != null && code[it].opcode == Opcode.INVOKE_STATIC && call.parameterTypes.size == 3 && "${call.parameterTypes[2]}" == SESSION
    } ?: refuseLiked("$where doesn't start its request from an api, a parser and a session")
    val start = code[startAt].call()!!
    val statics = (startAt downTo 0).filter { code[it].opcode == Opcode.SGET_OBJECT }.take(2).map { code[it].field()!! }
    val (parser, api) = statics.takeIf { it.size == 2 && it[1].type == "${start.parameterTypes[0]}" }
        ?: refuseLiked("$where doesn't read the api and the parser it starts its request from")
    val path = code.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.IPUT_OBJECT }?.field()?.takeIf { it.type == TEXT }
        ?: refuseLiked("$where doesn't keep $LIKED_PATH in its request")
    val calls = code.drop(at + 2).mapNotNull { it.call() }
    val after = calls.firstOrNull()?.takeIf { it.parameterTypes.map(Any::toString) == listOf(start.returnType, TEXT) && it.returnType == "V" }
        ?: refuseLiked("$where doesn't say which page it asks for right after the path")
    val finish = calls.getOrNull(1)?.takeIf { it.parameterTypes.isEmpty() && it.returnType.startsWith("L") }
        ?: refuseLiked("$where doesn't finish its request after saying which page")

    val run = named(finish.returnType).methods.singleOrNull { it.name == "run" && it.parameterTypes.isEmpty() }?.code()
        ?: refuseLiked("${finish.returnType}, its call, can't be run")
    val runAt = run.indexOfFirst { it.call()?.let { call -> call.definingClass == "Ljava/lang/Runnable;" && call.name == "run" } == true }
    val task = run.take(maxOf(runAt, 0)).lastOrNull { it.opcode == Opcode.IGET_OBJECT }?.field()?.takeIf { it.definingClass == finish.returnType }
        ?: refuseLiked("${finish.returnType}, its call, doesn't run a task of its own")
    val resultAt = (runAt until run.size).firstOrNull { run[it].call()?.let { call -> call.definingClass == task.type && call.returnType == OBJECT && call.parameterTypes.isEmpty() } == true }
        ?: refuseLiked("${finish.returnType} doesn't read its task's result")
    val success = run.drop(resultAt).firstOrNull { it.opcode == Opcode.INSTANCE_OF }?.type()
        ?: refuseLiked("${finish.returnType} doesn't check its task's result")
    val value = run.drop(resultAt).firstOrNull { it.opcode == Opcode.IGET_OBJECT && it.field()!!.definingClass == success }?.field()
        ?: refuseLiked("${finish.returnType} doesn't read what its task answered")

    val parse = named(parser.type).methods.singleOrNull { it.name == PARSE } ?: refuseLiked("${parser.type} has no $PARSE")
    val posts = parse.kept(ITEMS, LIST)
    val next = parse.kept(NEXT, TEXT)
    if (posts.definingClass != next.definingClass) refuseLiked("${parser.type} keeps $ITEMS and $NEXT apart")

    requirePublic(api, parser, start, path, after, finish, task, run[resultAt].call()!!, value, posts, next)
    return LikedPosts(
        "$api", "$parser", "$start", "$path", "$after", "$finish", "$task", "${run[resultAt].call()}", success, "$value",
        posts.definingClass, "$posts", "$next",
    )
}

/** The field of [type] this parser puts what it read as [name] in: the next one written after it checks for the name. */
private fun Method.kept(name: String, type: String) = code().let { code ->
    code.drop(code.indexOfFirst { it.text() == name }.takeIf { it >= 0 } ?: refuseLiked("$definingClass doesn't read $name"))
        .firstOrNull { it.opcode == Opcode.IPUT_OBJECT }?.field()?.takeIf { it.type == type }
        ?: refuseLiked("$definingClass doesn't keep $name")
}

/** Writes the bridges asking for a page of [liked] on the session in [session] and reading what's in it. */
internal fun BytecodePatchContext.writeLikedPosts(liked: LikedPosts, session: String, product: Method) {
    fillStub(
        LIKED_REELS, "likedAnswer", OBJECT, 5,
        """
            check-cast p0, ${session.substringBefore("->")}
            iget-object v2, p0, $session
            sget-object v0, ${liked.api}
            sget-object v1, ${liked.parser}
            invoke-static { v0, v1, v2 }, ${liked.start}
            move-result-object v0
            const-string v1, "$LIKED_PATH"
            iput-object v1, v0, ${liked.path}
            invoke-static { v0, p1 }, ${liked.after}
            invoke-virtual { v0 }, ${liked.finish}
            move-result-object v0
            iget-object v0, v0, ${liked.task}
            invoke-interface { v0 }, Ljava/lang/Runnable;->run()V
            invoke-virtual { v0 }, ${liked.result}
            move-result-object v0
            instance-of v1, v0, ${liked.success}
            if-nez v1, :answered
            const/4 v0, 0x0
            return-object v0
            :answered
            check-cast v0, ${liked.success}
            iget-object v0, v0, ${liked.value}
            return-object v0
        """,
        listOf(OBJECT, TEXT),
    )
    fun read(name: String, returns: String, type: String, read: String) = fillStub(
        LIKED_REELS, name, returns, 1,
        """
            check-cast p0, $type
            $read
            return-object p0
        """,
    )
    read("likedPosts", LIST, liked.answer, "iget-object p0, p0, ${liked.posts}")
    read("likedAfter", TEXT, liked.answer, "iget-object p0, p0, ${liked.next}")
    read(
        "productType", TEXT, modelMedia,
        "invoke-virtual { p0 }, ${product.definingClass}->${product.name}()${product.returnType}\nmove-result-object p0",
    )
}

internal fun BytecodePatchContext.likedProduct(): Method = pandoGetter("Swipe through liked reels", modelMedia, "product_type", TEXT)
