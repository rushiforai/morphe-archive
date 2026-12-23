/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Built on SysAdminDoc/Hushfacebook (GPL-3.0).
 */
package app.morphe.patches.threads.misc.sharelinks

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.download.TreeModel
import app.morphe.patches.threads.download.modelField
import app.morphe.patches.threads.download.postModel
import app.morphe.patches.threads.download.userModel
import app.morphe.patches.threads.feed.reaching
import app.morphe.patches.threads.feed.writes
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.freeLocalsAt
import app.morphe.patches.threads.misc.extension.invokeStaticAt
import app.morphe.patches.threads.misc.extension.localRegisterCount
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.patches.threads.misc.extension.requireParameterIntact
import app.morphe.patches.threads.misc.extension.requireThisIntact
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.EXTENSION_ROOT
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.getReference
import app.morphe.util.namedRegisters
import app.morphe.util.singleOrPatchException
import app.morphe.util.superclassChain
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.BitSet

private const val PATCH = "Sanitize sharing links"

private const val SANITIZE =
    "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->sanitizeShared(Ljava/lang/String;)Ljava/lang/String;"

internal const val POST_LINK =
    "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->postLink(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;"

/** [POST_LINK] for a link that stays inside Meta's own apps, so it keeps Threads' address whatever website is set. */
internal const val IN_APP_LINK =
    "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->inAppLink(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;"

/** The hook for the one route that has a post's ID and no author's name: opening the post in an Instagram story. */
internal const val STORY_LINK =
    "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->storyLink(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;"

/** The address behind every post link, with the post's ID in it. One builder in the app fills it in. */
internal const val LINK_REQUEST = "media/%s/permalink/"

internal const val REMEMBER_POST =
    "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->rememberPost(Ljava/lang/Object;Ljava/lang/Object;)V"

internal const val REMEMBERED_POST =
    "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->rememberedPost(Ljava/lang/Object;)Ljava/lang/Object;"

/** The share sheet's repository of post links. A kept class, renamed in 458. */
internal const val PERMALINK_REPOSITORY = "Lcom/instagram/barcelona/share/permalink/data/PermalinkUrlRepository;"

/** Share to Instagram's use case. Its coroutine casts to it after the wait for the link. A kept name. */
internal const val SHARE_TO_INSTAGRAM = "Lcom/instagram/barcelona/share/usecase/ShareToInstagramFeedUseCase;"

/** Send to a Threads chat, and the Instagram story or WhatsApp status share. Kept names, and each reads its own link. */
private val SHARES_INSIDE_META = setOf(
    "Lcom/instagram/barcelona/share/viewmodel/usecases/SendUseCase;",
    "Lcom/instagram/barcelona/share/usecase/CreateWAStatusOrIGStoryUseCase;",
)

/**
 * The share sheet's fetch of a post's link: a suspend function taking the post second, which reads
 * the link out of the server's answer and hands it on with the post. It names "itas-android", the
 * label it asks the post for to put the post's text before the link, and stores the post in its
 * result. Since 451 the plain network fetch names the same label, but never stores the post. The
 * post's model is checked against [postModel] where the fetch is used.
 */
internal object PostLinkFetchFingerprint : Fingerprint(
    definingClass = PERMALINK_REPOSITORY,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L", "L", "L", "L"),
    filters = listOf(string("itas-android")),
    custom = { method, _ ->
        val post = method.parameterTypes.getOrNull(1)?.toString()
        post != null && method.implementation?.instructions?.any {
            it.opcode == Opcode.IPUT_OBJECT && it.getReference<FieldReference>()?.type == post
        } == true
    },
)

/**
 * What the hook reads off a post: the model's code and author, and the author's username. 458's
 * models have no getters left, so these are the fields the models' own readers hand out by the
 * hash of each name.
 */
private class PostReads(
    val post: TreeModel,
    val code: FieldReference,
    val author: FieldReference,
    val user: TreeModel,
    val username: FieldReference,
)

private fun postReads(): PostReads {
    val post = postModel(PATCH)
    val user = userModel(PATCH)
    return PostReads(
        post,
        modelField(PATCH, post, "code", "Ljava/lang/String;"),
        modelField(PATCH, post, "user", user.type),
        user,
        modelField(PATCH, user, "username", "Ljava/lang/String;"),
    )
}

/**
 * The parser of the server's answer to `media/<id>/permalink/`, the one request behind every link
 * Threads hands out for a post: Copy link, Share to another app, Send and the share sheet's own
 * rows. It reads the `permalink` field and stores it in a fresh response object. The method's name
 * comes from the JSON parser interface it implements, so Redex keeps it, and the two strings say
 * which of the app's many parsers this is.
 */
internal object PermalinkResponseParserFingerprint : Fingerprint(
    name = "unsafeParseFromJson",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("permalink"),
        string("XDTPermalinkResponse"),
    ),
)

/**
 * Takes Threads' tracking tags off the links you share.
 *
 * Threads asks its server for a post's link each time you share it, and the server answers with
 * `xmt`, a code that ties the link to you, and `slof` added to it. The link goes through the
 * extension as the app reads it from that answer, before anything stores it, so every place that
 * shares the link gets the clean one. With the switch off, paused, or before the settings are
 * ready, the extension hands the link back as it came.
 *
 * Found by reading 449 (2026-09-29): the parser stores the string into the response object's one
 * String field right after it creates the object.
 */
@Suppress("unused")
val sanitizeSharingLinksPatch = patch(
    name = "Sanitize sharing links",
    description = "Removes tracking tags from links you copy or share from Threads, and turns short share links " +
        "into the post's own link. The link still opens the same post. You can also have those links open on a " +
        "website you name. On by default. Turn it off in HushThreads settings > Privacy.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    compatibleWith(*AppCompatibilities.threads())
    dependsOn(threadsExtensionPatch)

    execute {
        val method = PermalinkResponseParserFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // Tie the response to its type-name constructor argument and follow its registers until
        // an owned String store. A different allocation, owner or receiver isn't the response.
        val typeName = PermalinkResponseParserFingerprint.instructionMatches[1].index
        val typeRegister = (instructions[typeName] as OneRegisterInstruction).registerA
        val stores = mutableSetOf<Int>()
        for (created in typeName + 1 until instructions.size) {
            val allocation = instructions[created]
            if (allocation.opcode != Opcode.NEW_INSTANCE) continue
            val owner = allocation.getReference<TypeReference>()!!.type
            val constructorOwners = superclassChain(owner).toSet()
            val aliases = mutableSetOf((allocation as OneRegisterInstruction).registerA)
            val typeUnchanged = instructions.subList(typeName + 1, created + 1).none {
                val register = (it as? OneRegisterInstruction)?.registerA
                it.opcode.setsRegister() && (register == typeRegister || it.opcode.setsWideRegister() && register == typeRegister - 1)
            }
            if (!typeUnchanged) continue
            var namedResponse = false
            for (index in created + 1 until instructions.size) {
                val instruction = instructions[index]
                if (instruction is OffsetInstruction || !instruction.opcode.canContinue()) break
                if (instruction.opcode == Opcode.INVOKE_DIRECT || instruction.opcode == Opcode.INVOKE_DIRECT_RANGE) {
                    val call = instruction.getReference<MethodReference>()!!
                    val registers = when (instruction) {
                        is FiveRegisterInstruction -> listOf(instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF, instruction.registerG).take(instruction.registerCount)
                        is RegisterRangeInstruction -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
                        else -> emptyList()
                    }
                    var word = 1
                    val takesTypeName = call.parameterTypes.any { parameter ->
                        val register = registers.getOrNull(word)
                        word += if (parameter == "J" || parameter == "D") 2 else 1
                        parameter == "Ljava/lang/String;" && register == typeRegister &&
                            instructions.subList(typeName + 1, index).none {
                                val register = (it as? OneRegisterInstruction)?.registerA
                                it.opcode.setsRegister() && (register == typeRegister || it.opcode.setsWideRegister() && register == typeRegister - 1)
                            }
                    }
                    if (call.name == "<init>" && call.returnType == "V" && call.definingClass in constructorOwners &&
                        registers.firstOrNull() in aliases && takesTypeName) {
                        namedResponse = true
                    }
                }
                if (namedResponse && instruction.opcode == Opcode.IPUT_OBJECT) {
                    val field = instruction.getReference<FieldReference>()!!
                    if (field.definingClass == owner && field.type == "Ljava/lang/String;" &&
                        (instruction as TwoRegisterInstruction).registerB in aliases) stores += index
                }
                if (instruction.opcode.setsRegister()) {
                    val target = (instruction as OneRegisterInstruction).registerA
                    val carriesResponse = when (instruction.opcode) {
                        Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 ->
                            (instruction as TwoRegisterInstruction).registerB in aliases
                        Opcode.CHECK_CAST -> target in aliases
                        else -> false
                    }
                    aliases.remove(target)
                    if (instruction.opcode.setsWideRegister()) aliases.remove(target + 1)
                    if (carriesResponse) aliases += target
                    if (aliases.isEmpty()) break
                }
            }
        }
        val store = stores.singleOrPatchException(
            "Sanitize sharing links: owned response String store in ${method.definingClass}->${method.name}; candidates: " +
                stores.joinToString { "$it:${instructions[it].getReference<FieldReference>()}" },
        )
        val link = (instructions[store] as TwoRegisterInstruction).registerA

        // At the store's own label, so a branch that jumped to the store runs the call too.
        method.addInstructionsAtControlFlowLabel(
            store,
            """
                invoke-static/range { v$link .. v$link }, $SANITIZE
                move-result-object v$link
            """,
        )

        replaceShortLinks(instructions[store].getReference<FieldReference>()!!)

        enableStatus("sanitizeSharingLinks")
    }
}

/**
 * Where the share sheet reads the link out of the server's answer, through the answer's getter of
 * [link], the field the parser stores it in: right after each read, the post's code and its
 * author's username go to the extension with the link, which swaps a short /share/ link for the
 * post's own. The post is the one the fetch hands on with the link, and it sits in the same
 * register from the read to that store.
 *
 * Found by reading 449 (2026-10-02): the fetch reads the link twice, once for the link it shares
 * and once for the link it keeps, and stores the post with both.
 */
private fun replaceShortLinks(link: FieldReference) {
    val reads = postReads()
    val postType = reads.post.type
    val method = PostLinkFetchFingerprint.matchAllOrNull().orEmpty()
        .singleOrPatchException("$PATCH: the fetch that stores the post with its links").method
    val where = "${method.definingClass}->${method.name}"
    if (method.parameterTypes[1].toString() != postType) {
        throw PatchException("$PATCH: $where takes ${method.parameterTypes[1]}, not the post's model $postType")
    }
    val body = method.implementation!!.instructions.toList()

    val owners = superclassChain(link.definingClass).toList()
    val types = owners.toSet() + owners.flatMap { classDefByOrNull(it)?.interfaces.orEmpty() }
    val getters = owners.flatMap { classDefByOrNull(it)?.methods ?: emptyList() }.filter { getter ->
        getter.parameterTypes.isEmpty() && getter.returnType == "Ljava/lang/String;" &&
            getter.implementation?.instructions?.any { it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>() == link } == true
    }.map { it.name }.toSet()
    val linkReads = body.linkReads(types, getters)
    if (linkReads.isEmpty()) throw PatchException("$PATCH: $where never reads ${link.definingClass}'s link")

    val post = body.withIndex().filter { (index, instruction) ->
        index > linkReads.last() && instruction.opcode == Opcode.IPUT_OBJECT && instruction.getReference<FieldReference>()!!.type == postType
    }.singleOrPatchException("$PATCH: the post $where stores with the link").index
    val media = (body[post] as TwoRegisterInstruction).registerA

    val sites = linkReads.map { read ->
        val after = read + 2
        val value = (body[read + 1] as OneRegisterInstruction).registerA
        for (index in after until post) {
            val instruction = body[index]
            if (instruction is OffsetInstruction || !instruction.opcode.canContinue()) {
                throw PatchException("$PATCH: $where branches between its link read at $read and the post's store at $post")
            }
            val written = (instruction as? OneRegisterInstruction)?.registerA
            if (instruction.opcode.setsRegister() &&
                (written == media || instruction.opcode.setsWideRegister() && written == media - 1)
            ) throw PatchException("$PATCH: $where writes v$media, the post, between its link read at $read and the store")
        }
        val needed = 2 + listOf(value, media).count { it > 15 }
        Triple(after, value, method.freeLocalsAt(PATCH, after, needed, excluding = listOf(value, media)))
    }

    // Later sites first, so the earlier indices still point where they did.
    for ((after, value, scratch) in sites.sortedByDescending { it.first }) {
        val extra = scratch.drop(2).iterator()
        val link = if (value > 15) extra.next() else value
        // The hook's getters name 4-bit registers too, so a post above v15 goes through a copy.
        val held = if (media > 15) extra.next() else media
        val copy = if (held == media) "" else "move-object/from16 v$held, v$media\n"
        method.addInstructions(after, throughLowLink(value, link, copy + postLinkHook(reads, link, held, scratch[0], scratch[1], POST_LINK)))
    }

    val hooked = replaceShortLinksInHolders(reads, types, getters)
    replaceShortLinksAfterResume(reads, types, getters, hooked, method)
}

/**
 * The other places Threads reads a post's link out of the server's answer. Copy link, Share to
 * another app and Share to Instagram each read it in a coroutine of their own, and two older share
 * rows in a callback, and each of those objects holds the post it asked about in its one post
 * field. Right after each read the post comes out of that field and the fetch's hook runs.
 *
 * Found on the emulator (2026-10-02): the share sheet's Link row still copied a /share/ link,
 * because Copy link asks the repository's plain fetch and reads the answer itself, never passing
 * through the fetch above. Send, WhatsApp status and Instagram story, and WhatsApp quick sends
 * hold no post by the time they read the link, so [replaceShortLinksAfterResume] takes those.
 * Answers the methods it hooked.
 */
private fun replaceShortLinksInHolders(reads: PostReads, types: Set<String>, getters: Set<String>): Set<String> {
    val postType = reads.post.type
    val holders = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT) || classDef.type == PERMALINK_REPOSITORY) return@classDefForEach
        if (classDef.instanceFields.none { it.type == postType }) return@classDefForEach
        if (classDef.methods.any { it.readsLinkAsInstance(types, getters) }) holders += classDef.type
    }
    val hooked = mutableSetOf<String>()
    for (type in holders) {
        val holder = mutableClassDefBy(type)
        // Two posts and either could be the one the link is for.
        val post = holder.instanceFields.filter { it.type == postType }.singleOrNull() ?: continue
        for (method in holder.methods.filter { it.readsLinkAsInstance(types, getters) }) {
            val body = method.implementation!!.instructions.toList()
            val linkReads = body.linkReads(types, getters)
            method.requireThisIntact(PATCH, linkReads.map { it + 2 })
            val self = method.localRegisterCount()
            val sites = linkReads.map { read ->
                val value = (body[read + 1] as OneRegisterInstruction).registerA
                Pair(read + 2, value) to method.freeLocalsAt(PATCH, read + 2, if (value > 15) 4 else 3)
            }
            for ((site, scratch) in sites.sortedByDescending { it.first.first }) {
                val (after, value) = site
                val (media, postCode, name) = scratch
                val link = scratch.getOrElse(3) { value }
                val hook = """
                    move-object/from16 v$media, v$self
                    iget-object v$media, v$media, $type->${post.name}:$postType
                """ + postLinkHook(reads, link, media, postCode, name, method.linkHook())
                method.addInstructions(after, throughLowLink(value, link, hook))
            }
            hooked += method.key()
        }
    }
    if (hooked.isEmpty()) throw PatchException("$PATCH: nothing that holds a post reads its link, so Copy link would keep short links")
    return hooked
}

/**
 * Send, WhatsApp status and Instagram story, and WhatsApp quick sends. Each reads the link in a
 * coroutine that lets go of the post while it waits for the server: Send and the story share hand
 * the post to the repository's plain fetch and are resumed without it, and quick sends empty their
 * post field before they wait. The coroutine is the one object there both times, so just before
 * the wait the post goes to the extension against it, and right after each read it comes back out
 * for the fetch's hook. A post that never went in comes back null, and the link stays as it came.
 * Opening a post in an Instagram story never holds the post, so [rememberAtRequest] keeps its ID.
 *
 * A method that hands the plain fetch a post, outside the holders [hooked] already took, keeps it
 * against the continuation it hands the fetch: its own this, or a register it only ever fills with
 * its continuation parameter, a cast of that, or a new continuation of that one type. A coroutine
 * body that reads the link without fetching keeps the post held by its one cast of its own field to
 * a post, a cast every path to the read passes and nothing jumps to.
 *
 * Found by reading 449 (2026-10-02). 448 makes Send's new continuation in a static factory and has
 * no quick sends link to read, so a build without quick sends is fine. Answers how many reads it hooked.
 */
private fun replaceShortLinksAfterResume(
    reads: PostReads,
    types: Set<String>,
    getters: Set<String>,
    hooked: Set<String>,
    ownFetch: Method,
): Int {
    val postType = reads.post.type
    val fetchers = mutableListOf<Pair<String, String>>()
    val coroutines = mutableListOf<Pair<String, String>>()
    val postless = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT) || classDef.type == PERMALINK_REPOSITORY) return@classDefForEach
        for (method in classDef.methods) {
            val body = method.implementation?.instructions?.toList() ?: continue
            if (method.key() in hooked || body.linkReads(types, getters).isEmpty()) continue
            if (body.any { it.isPlainFetch(ownFetch, postType) }) {
                fetchers += classDef.type to method.key()
            } else if (method.isCoroutineBody()) {
                val kind = if (method.handsLinkStraightBack(postType, types, getters)) postless else coroutines
                kind += classDef.type to method.key()
            }
        }
    }
    if (fetchers.isEmpty()) {
        throw PatchException("$PATCH: nothing outside a holder hands the plain fetch a post and reads its link, so Send would keep short links")
    }
    if (postless.isEmpty()) {
        throw PatchException("$PATCH: nothing reads a post's link with only the server's record of the post, so an Instagram story would keep the short link")
    }
    fun mutable(type: String, key: String) = mutableClassDefBy(type).methods.single { it.key() == key }
    return fetchers.sumOf { (type, key) -> rememberAtFetch(reads, mutable(type, key), types, getters, ownFetch) } +
        coroutines.sumOf { (type, key) -> rememberAtCast(reads, mutable(type, key), types, getters) } +
        postless.sumOf { (type, key) -> rememberAtRequest(mutable(type, key), types, getters) }
}

/** Code to put in front of an instruction, by that instruction's index before any of it goes in. */
private typealias Edits = MutableList<Pair<Int, () -> Unit>>

/** Applies [Edits] later sites first, so the earlier indices still point where they did. */
private fun Edits.applyLastFirst() = sortedByDescending { it.first }.forEach { it.second() }

/** [replaceShortLinksAfterResume] for a method that hands the plain fetch its post. */
private fun rememberAtFetch(
    postReads: PostReads,
    method: MutableMethod,
    types: Set<String>,
    getters: Set<String>,
    ownFetch: Method,
): Int = with(method) {
    val where = "$definingClass->$name"
    val body = implementation!!.instructions.toList()
    val reads = body.linkReads(types, getters)
    val calls = body.indices.filter { body[it].isPlainFetch(ownFetch, postReads.post.type) }
    // The receiver, then the four arguments: the post is the second and the continuation the last.
    val arguments = calls.map { body[it].namedRegisters() }
    val coroutine = arguments.map { it[4] }.distinct().singleOrNull()
        ?: throw PatchException("$PATCH: $where hands the plain fetch more than one continuation register")
    if (!AccessFlags.STATIC.isSet(accessFlags) && coroutine == localRegisterCount()) {
        requireThisIntact(PATCH, calls + reads.map { it + 2 })
    } else {
        val continuation = body[calls.first()].getReference<MethodReference>()!!.parameterTypes[3].toString()
        requireOwnContinuation(where, coroutine, continuation, calls + reads.map { it + 2 })
    }
    val edits: Edits = mutableListOf()
    // At the call's own label, so a branch that jumped to the call keeps the post too.
    for ((call, registers) in calls.zip(arguments)) {
        val remember = invokeStaticAt(PATCH, call, REMEMBER_POST, listOf(coroutine, registers[2]))
        edits += call to { addInstructionsAtControlFlowLabel(call, remember) }
    }
    recallAfter(postReads, this, edits, body, reads, coroutine, linkHook())
    edits.applyLastFirst()
    reads.size
}

/** [replaceShortLinksAfterResume] for a coroutine body that reads the link without fetching it. */
private fun rememberAtCast(
    postReads: PostReads,
    method: MutableMethod,
    types: Set<String>,
    getters: Set<String>,
): Int = with(method) {
    val where = "$definingClass->$name"
    val body = implementation!!.instructions.toList()
    val reads = body.linkReads(types, getters)
    val owner = localRegisterCount()
    requireThisIntact(PATCH, reads.map { it + 2 })
    val flow = ControlFlow.of(this)
    val casts = body.indices.filter { cast ->
        val load = body.getOrNull(cast - 1) as? TwoRegisterInstruction ?: return@filter false
        body[cast].opcode == Opcode.CHECK_CAST && body[cast].getReference<TypeReference>()!!.type == postReads.post.type &&
            load.opcode == Opcode.IGET_OBJECT && load.getReference<FieldReference>()!!.definingClass == definingClass &&
            isParameterAliasBefore(cast - 1, load.registerB, owner) && load.registerA == (body[cast] as OneRegisterInstruction).registerA &&
            flow.normal.indices.none { from -> (from != cast - 1 && cast in flow.normal[from]) || cast in flow.exceptional[from] }
    }
    // 459's Share to Instagram reads the link a few instructions before it casts its post. There the
    // hook waits for the cast and takes the post the cast just made, when the run from the read gets
    // there straight with the link still in its register.
    val castAfter = reads.filter { read -> casts.none { flow.dominates(it, read) } }.associateWith { read ->
        castAfterRead(flow, body, casts, read)
            ?: throw PatchException("$PATCH: $where reads the link at $read without one cast of its own post field on every path there")
    }
    val early = reads - castAfter.keys
    val posts = early.map { read ->
        casts.singleOrNull { flow.dominates(it, read) }
            ?: throw PatchException("$PATCH: $where reads the link at $read without one cast of its own post field on every path there")
    }.distinct()
    val edits: Edits = mutableListOf()
    if (early.isNotEmpty()) {
        val self = posts.map { (body[it - 1] as TwoRegisterInstruction).registerB }.distinct().singleOrNull()
            ?: throw PatchException("$PATCH: $where loads its post through more than one coroutine alias")
        for (at in posts.map { it + 1 }) {
            if (!isParameterAliasBefore(at, self, owner)) {
                throw PatchException("$PATCH: $where writes over its coroutine alias in v$self before instruction $at")
            }
        }
        val registers = posts.map { (body[it] as OneRegisterInstruction).registerA }
        // After the cast, and not at the next instruction's label: only the cast's own post goes in.
        for ((cast, post) in posts.zip(registers)) {
            val remember = invokeStaticAt(PATCH, cast + 1, REMEMBER_POST, listOf(self, post))
            edits += cast + 1 to { addInstructions(cast + 1, remember) }
        }
        // The read finds the post through this, which requireThisIntact keeps to every read. 452 reuses
        // the alias for an instance-of between the cast and the read.
        recallAfter(postReads, this, edits, body, early, owner, linkHook())
    }
    for ((read, cast) in castAfter) {
        val value = (body[read + 1] as OneRegisterInstruction).registerA
        val post = (body[cast] as OneRegisterInstruction).registerA
        val free = freeLocalsAt(PATCH, cast + 1, 2 + (if (value > 15) 1 else 0) + (if (post > 15) 1 else 0))
        val (postCode, name) = free
        val link = if (value > 15) free[2] else value
        val media = if (post > 15) free.last() else post
        val copy = if (media != post) listOf("move-object/from16 v$media, v$post") else emptyList()
        val hook = (copy + postLinkHook(postReads, link, media, postCode, name, linkHook())).joinToString("\n")
        // At the cast's own index, not its label: a branch to the instruction after it came some
        // other way, with no link from this read.
        edits += cast + 1 to { addInstructions(cast + 1, throughLowLink(value, link, hook)) }
    }
    edits.applyLastFirst()
    reads.size
}

/**
 * [replaceShortLinksAfterResume] for a coroutine body that never holds a post. It hands the link
 * request's builder a server record it made for the post, lets go of the record while it waits, and
 * answers the link as its own result. So just before the builder's call the record's post ID, read
 * the way the builder reads it, goes to the extension against the coroutine, and right after each
 * read the link goes to [STORY_LINK] with the coroutine.
 *
 * Found by reading 460 (2026-12-22): Instagram got whatever link the server gave, a /share/ one too.
 */
private fun rememberAtRequest(method: MutableMethod, types: Set<String>, getters: Set<String>): Int = with(method) {
    val where = "$definingClass->$name"
    val body = implementation!!.instructions.toList()
    val reads = body.linkReads(types, getters)
    val (call, request) = body.indices.mapNotNull { at -> body[at].linkRequest()?.let { at to it } }
        .singleOrPatchException("$PATCH: the link request $where makes before it answers its link")
    val record = body[call].namedRegisters()[request.record]
    val self = localRegisterCount()
    requireThisIntact(PATCH, listOf(call) + reads.map { it + 2 })
    val id = freeLocalsAt(PATCH, call, 1, excluding = listOf(record)).single()
    val keep = listOf(
        "move-object/from16 v$id, v$record",
        "iget-object v$id, v$id, ${request.held}",
        "invoke-static { v$id }, ${request.id}",
        "move-result-object v$id",
        invokeStaticAt(PATCH, call, REMEMBER_POST, listOf(self, id)),
    ).joinToString("\n")
    // At the call's own label, so a branch that jumped to the call keeps the ID too.
    val edits: Edits = mutableListOf(call to { addInstructionsAtControlFlowLabel(call, keep) })
    for (read in reads) {
        val value = (body[read + 1] as OneRegisterInstruction).registerA
        val replace = invokeStaticAt(PATCH, read + 2, STORY_LINK, listOf(value, self)) + "\nmove-result-object v$value"
        edits += read + 2 to { addInstructions(read + 2, replace) }
    }
    edits.applyLastFirst()
    reads.size
}

/** How a link request's builder gets the post's ID: argument [record], its field [held], then the static [id] on that. */
private class LinkRequest(val record: Int, val held: FieldReference, val id: MethodReference)

/** What this instruction calls, when that's the builder of the [LINK_REQUEST] address, or null. */
private fun Instruction.linkRequest(): LinkRequest? {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return null
    val call = getReference<MethodReference>()!!
    val builder = classDefByOrNull(call.definingClass)?.methods?.singleOrNull {
        it.name == call.name && it.returnType == call.returnType &&
            it.parameterTypes.map(Any::toString) == call.parameterTypes.map(Any::toString)
    } ?: return null
    val steps = builder.implementation?.instructions?.toList() ?: return null
    val address = steps.indexOfFirst { it.getReference<StringReference>()?.string == LINK_REQUEST }
    if (address < 0) return null
    val where = "${builder.definingClass}->${builder.name}"
    // The one String a static helper answers off a field of an argument, ahead of the address it goes into.
    val asked = (1 until address).filter { at ->
        val held = steps[at - 1]
        val reader = steps[at]
        reader.opcode == Opcode.INVOKE_STATIC && held.opcode == Opcode.IGET_OBJECT &&
            reader.getReference<MethodReference>()!!.let {
                it.returnType == "Ljava/lang/String;" && it.parameterTypes.map(Any::toString) == listOf(held.getReference<FieldReference>()!!.type)
            } &&
            reader.namedRegisters() == listOf((held as TwoRegisterInstruction).registerA)
    }.singleOrPatchException("$PATCH: the post ID $where puts in its address")
    val source = (steps[asked - 1] as TwoRegisterInstruction).registerB
    val record = builder.parameterTypes.indices.singleOrNull { builder.parameterRegisterNumber(it) == source }
        ?: throw PatchException("$PATCH: $where reads the post's ID off v$source, not off one of its arguments")
    if (builder.parameterTypes.take(record).any { it.toString() == "J" || it.toString() == "D" }) {
        throw PatchException("$PATCH: $where takes a wide argument before the post's record")
    }
    builder.requireParameterIntact(PATCH, record, listOf(asked - 1))
    return LinkRequest(record, steps[asked - 1].getReference<FieldReference>()!!, steps[asked].getReference<MethodReference>()!!)
}

/**
 * The cast of the coroutine's own post in [casts] that the run from the link read at [read] gets
 * to straight, with the link still in its register, or null. Straight: each instruction leads only
 * to the next, nothing else leads into the next, and nothing on the way can throw to a handler, so
 * the link leaves the run only through the cast.
 */
private fun castAfterRead(flow: ControlFlow, body: List<Instruction>, casts: List<Int>, read: Int): Int? {
    val link = (body[read + 1] as OneRegisterInstruction).registerA
    val into = IntArray(body.size)
    flow.normal.forEach { targets -> targets.forEach { into[it]++ } }
    flow.exceptional.forEach { targets -> targets.forEach { into[it]++ } }
    for (at in read + 1 until body.size - 1) {
        if (flow.normal[at] != listOf(at + 1) || flow.exceptional[at].isNotEmpty() || into[at + 1] != 1) return null
        if (at + 1 in casts) return at + 1
        if (body[at + 1].writes(link)) return null
    }
    return null
}

/**
 * Right after each of [reads], the post kept against the coroutine in [key] comes out of the
 * extension into a free local and [hook] runs with it. [key] is read before any of the hook's own
 * registers is written, and stays out of them so a later read still finds it.
 */
private fun recallAfter(
    postReads: PostReads,
    method: MutableMethod,
    edits: Edits,
    body: List<Instruction>,
    reads: List<Int>,
    key: Int,
    hook: String,
) {
    for (read in reads) {
        val after = read + 2
        val value = (body[read + 1] as OneRegisterInstruction).registerA
        val needed = if (value > 15) 4 else 3
        val free = method.freeLocalsAt(PATCH, after, needed).let { if (key in it) method.freeLocalsAt(PATCH, after, needed + 1) - key else it }
        val (post, postCode, name) = free
        val link = free.getOrElse(3) { value }
        val recall = """
            ${if (key > 15) "invoke-static/range { v$key .. v$key }" else "invoke-static { v$key }"}, $REMEMBERED_POST
            move-result-object v$post
            check-cast v$post, ${postReads.post.type}
        """ + postLinkHook(postReads, link, post, postCode, name, hook)
        edits += after to { method.addInstructions(after, throughLowLink(value, link, recall)) }
    }
}

/**
 * Throws naming [where] unless [register] only ever holds the method's own coroutine: its last
 * parameter, a [continuation], or a cast of that, or a new continuation, made here or by a factory,
 * all of one type, filled on every path to [reads]. Anything else there could be some other
 * coroutine's key.
 */
private fun Method.requireOwnContinuation(where: String, register: Int, continuation: String, reads: List<Int>) {
    val last = parameterTypes.lastIndex
    if (register >= localRegisterCount() || last < 0 || parameterTypes[last].toString() != continuation) {
        throw PatchException("$PATCH: $where hands the plain fetch a continuation in v$register that isn't its own")
    }
    val parameter = parameterRegisterNumber(last)
    val flow = ControlFlow.of(this)
    val body = flow.instructions
    val writes = body.indices.filter { index ->
        val instruction = body[index]
        val destination = (instruction as? OneRegisterInstruction)?.registerA
        instruction.opcode.setsRegister() && destination != null &&
            (destination == register || instruction.opcode.setsWideRegister() && destination + 1 == register)
    }.toSet()
    val kinds = writes.mapNotNull { index ->
        val instruction = body[index]
        when (instruction.opcode) {
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 ->
                if (isParameterAliasBefore(index, (instruction as TwoRegisterInstruction).registerB, parameter)) null
                else throw PatchException("$PATCH: $where copies something other than its continuation into v$register at $index")
            Opcode.CHECK_CAST, Opcode.NEW_INSTANCE -> instruction.getReference<TypeReference>()!!.type
            // 448 makes the new continuation in a static factory.
            Opcode.MOVE_RESULT_OBJECT -> ((body.getOrNull(index - 1) as? ReferenceInstruction)?.reference as? MethodReference)?.returnType
                ?: throw PatchException("$PATCH: $where writes something other than its continuation into v$register at $index (${instruction.opcode.name})")
            else -> throw PatchException("$PATCH: $where writes something other than its continuation into v$register at $index (${instruction.opcode.name})")
        }
    }.toSet()
    if (kinds.size != 1) throw PatchException("$PATCH: $where keeps ${kinds.size} kinds of continuation in v$register")
    // A path from the start that reaches a read without passing a write leaves the key unset.
    val reached = BitSet()
    val pending = ArrayDeque<Int>()
    fun visit(next: List<Int>) = next.forEach { if (!reached[it]) { reached.set(it); pending += it } }
    visit(listOf(0))
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        visit(flow.exceptional[at])
        if (at !in writes) visit(flow.normal[at])
    }
    val unset = reads.filter { reached[it] }
    if (unset.isNotEmpty()) throw PatchException("$PATCH: $where can reach its link read at ${unset.joinToString()} before v$register holds its continuation")
}

/**
 * Whether every reaching value in [register] is still the object in [parameter] at entry.
 * Follow object moves and casts backwards, including both arms of joins and exception paths.
 * A wide write into either half, a different entry register or a non-object definition refuses
 * the alias. Revisited nodes terminate loops, but a cycle without an entry origin proves nothing.
 */
private fun Method.isParameterAliasBefore(index: Int, register: Int, parameter: Int): Boolean {
    val body = implementation!!.instructions.toList()
    val pending = ArrayDeque<Pair<Int, Int>>()
    val seen = mutableSetOf<Pair<Int, Int>>()
    var ownsEntry = false
    pending += index to register
    while (pending.isNotEmpty()) {
        val point = pending.removeFirst()
        if (!seen.add(point)) continue
        val (at, value) = point
        val reaching = reaching(at, setOf(value))
        if (reaching.fromEntry) {
            if (value != parameter) return false
            ownsEntry = true
        }
        if (reaching.writes.isEmpty() && !reaching.fromEntry) return false
        for (write in reaching.writes) {
            val instruction = body[write]
            if (instruction.opcode.setsWideRegister()) return false
            when (instruction.opcode) {
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 ->
                    pending += write to (instruction as TwoRegisterInstruction).registerB
                Opcode.CHECK_CAST -> pending += write to value
                else -> return false
            }
        }
    }
    return ownsEntry
}

/** Whether every path from the method's start to [to] runs [through] first. */
private fun ControlFlow.dominates(through: Int, to: Int): Boolean {
    val reached = BitSet()
    val pending = ArrayDeque<Int>()
    reached.set(0)
    pending += 0
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        if (at == to) return false
        if (at == through) continue
        (normal[at] + exceptional[at]).forEach { if (!reached[it]) { reached.set(it); pending += it } }
    }
    return true
}

/** A call to the repository's plain fetch: a [post] in, the answer out, and not [ownFetch], which hooks itself. */
private fun Instruction.isPlainFetch(ownFetch: Method, post: String): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val call = getReference<MethodReference>()!!
    val parameters = call.parameterTypes.map { it.toString() }
    return call.definingClass == PERMALINK_REPOSITORY && call.returnType == "Ljava/lang/Object;" &&
        parameters.size == 4 && parameters[1] == post &&
        !(call.name == ownFetch.name && parameters == ownFetch.parameterTypes.map { it.toString() })
}

/** A Kotlin coroutine's body, the one method its continuation runs each time it resumes. */
private fun Method.isCoroutineBody(): Boolean = name == "invokeSuspend" && !AccessFlags.STATIC.isSet(accessFlags) &&
    parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") && returnType == "Ljava/lang/Object;"

private fun Method.key(): String = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/**
 * [hook], run on the link in [link]. The hook's call takes 4-bit registers, so a link read into
 * [value] above v15 is copied down into [link], a free local below it, first and back up after.
 * 454's x86 and armeabi-v7a builds read Share to Instagram's link into v16.
 */
private fun throughLowLink(value: Int, link: Int, hook: String): String =
    if (link == value) hook else "move-object/from16 v$link, v$value\n$hook\nmove-object/from16 v$value, v$link"

/**
 * The hook for the links this method reads. A Threads chat, Instagram and a WhatsApp status know a
 * post by Threads' own address, so those shares keep it. Copy link, Share to another app and
 * WhatsApp quick sends hand theirs out for anyone to open.
 */
private fun Method.linkHook(): String {
    val staysInside = definingClass in SHARES_INSIDE_META || implementation!!.instructions.any {
        it.opcode == Opcode.CHECK_CAST && it.getReference<TypeReference>()!!.type == SHARE_TO_INSTAGRAM
    }
    return if (staysInside) IN_APP_LINK else POST_LINK
}

/**
 * Null code and name, the post's code and its author's username when there is a post and an
 * author, then [hook] with the link, the name and the code, its answer replacing the link.
 * Each value is two reads, the model's data then the field on it (see [PostReads]); a model always
 * holds its data, so only the post and the author are checked for null. The name register holds
 * the author before its username, so the extension takes it as an Object.
 */
private fun postLinkHook(reads: PostReads, value: Int, media: Int, postCode: Int, name: Int, hook: String): String = """
    const/4 v$postCode, 0x0
    const/4 v$name, 0x0
    if-eqz v$media, :link
    ${reads.post.read(reads.code, "v$postCode", "v$media")}
    ${reads.post.read(reads.author, "v$name", "v$media")}
    if-eqz v$name, :link
    ${reads.user.read(reads.username, "v$name")}
    :link
    invoke-static { v$value, v$name, v$postCode }, $hook
    move-result-object v$value
"""

/** The reads of the answer's link getter in [this] body: a call to one of [getters] on [types] and its result. */
private fun List<Instruction>.linkReads(types: Set<String>, getters: Set<String>): List<Int> = indices.filter { index ->
    val instruction = this[index]
    if (instruction.opcode != Opcode.INVOKE_INTERFACE && instruction.opcode != Opcode.INVOKE_VIRTUAL) return@filter false
    val call = instruction.getReference<MethodReference>()!!
    call.definingClass in types && call.name in getters && call.parameterTypes.isEmpty() &&
        call.returnType == "Ljava/lang/String;" && getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
}

/**
 * A body that never holds a post and answers each link it reads as its own result. 456's route for
 * opening a post in an Instagram story is one: it has only the post's server tree, so there's no
 * author's name for the fetch's hook, and [rememberAtRequest] takes it. Quick send's body looks the
 * same once its cast to a post is gone, so every field of its own that such a body holds has to be
 * cast to something on the spot.
 */
private fun Method.handsLinkStraightBack(post: String, types: Set<String>, getters: Set<String>): Boolean {
    val body = implementation!!.instructions.toList()
    if (body.any { it.opcode == Opcode.CHECK_CAST && it.getReference<TypeReference>()!!.type == post }) return false
    return body.linkReads(types, getters).all { read ->
        val answer = body.getOrNull(read + 2)
        answer?.opcode == Opcode.RETURN_OBJECT &&
            (answer as OneRegisterInstruction).registerA == (body[read + 1] as OneRegisterInstruction).registerA &&
            castsItsOwnFields(read)
    }
}

/**
 * Whether the code that leads to [read] reads Object fields of this body's own class and casts each
 * one right away. That's the read's own case of the coroutine's switch: everything a branch or a
 * fall can reach it from, back to the switch. In 460 the read follows the fetch it waits on, past a
 * return for when the answer isn't there yet.
 */
private fun Method.castsItsOwnFields(read: Int): Boolean {
    val flow = ControlFlow.of(this)
    val body = flow.instructions
    val into = HashMap<Int, MutableList<Int>>()
    flow.normal.forEachIndexed { from, next -> next.forEach { into.getOrPut(it) { mutableListOf() } += from } }
    val case = HashSet<Int>()
    val pending = ArrayDeque(listOf(read))
    while (pending.isNotEmpty()) {
        for (from in into[pending.removeFirst()].orEmpty()) {
            if (body[from].opcode == Opcode.PACKED_SWITCH || body[from].opcode == Opcode.SPARSE_SWITCH) continue
            if (case.add(from)) pending += from
        }
    }
    val held = case.filter { at ->
        body[at].opcode == Opcode.IGET_OBJECT &&
            body[at].getReference<FieldReference>()!!.let { it.definingClass == definingClass && it.type == "Ljava/lang/Object;" }
    }
    return held.isNotEmpty() && held.all { at ->
        val cast = body[at + 1]
        cast.opcode == Opcode.CHECK_CAST && (cast as OneRegisterInstruction).registerA == (body[at] as OneRegisterInstruction).registerA
    }
}

private fun Method.readsLinkAsInstance(types: Set<String>, getters: Set<String>): Boolean =
    !AccessFlags.STATIC.isSet(accessFlags) && implementation?.instructions?.toList()?.linkReads(types, getters).orEmpty().isNotEmpty()
