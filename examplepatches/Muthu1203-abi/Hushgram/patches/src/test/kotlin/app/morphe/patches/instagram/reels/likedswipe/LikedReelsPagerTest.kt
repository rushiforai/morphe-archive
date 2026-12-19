/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.morphe.patches.instagram.reels.likedswipe

import app.morphe.ExtensionDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.instagram.FixtureDex
import app.morphe.patches.instagram.misc.comment.call
import app.morphe.patches.instagram.misc.comment.code
import app.morphe.patches.instagram.misc.comment.field
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Swipe through liked reels (#1143) past the reels loaded at the tap: the pager of a fixed list of reels
 * asks the extension for its next page, and asks Instagram for the reels of the ids that come back.
 */
class LikedReelsPagerTest {
    private val extension get() = ImmutableClassDef.of(ExtensionDex.classDef(LIKED_REELS))

    @Test
    fun theHookAndBridgeAreInTheExtension() {
        val declared = extension.methods.filter { AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) }.map { "$it" }
        for (hook in listOf(LIKED_REELS_MORE, LIKED_REELS_WAITING, LIKED_REELS_PAGE, "$LIKED_REELS->media(Ljava/lang/Object;)Ljava/lang/Object;", "$LIKED_REELS->mediaId(Ljava/lang/Object;)Ljava/lang/String;", "$LIKED_REELS->emptyPage()Ljava/lang/Object;")) {
            assertTrue("$hook is not in the extension: $declared", hook in declared)
        }
    }

    @Test
    fun aBuildWithoutThePagerOrTheLikesIsRefused() {
        val context = PatchContexts.of(listOf(extension))
        val refusal = assertThrows(PatchException::class.java) { context.findLikedPager() }
        assertTrue(refusal.message, refusal.message!!.contains("0 pagers"))
        val likes = assertThrows(PatchException::class.java) { context.findLikedPosts() }
        assertTrue(likes.message, likes.message!!.contains("0 methods ask for feed/liked/"))
    }

    @Test
    fun eachDeclaredBuildPagesOn() {
        for (bundle in Fixtures.files { it.extension == "apks" && it.name.contains("-${Fixtures.VERSION}-") }) pagesOn(bundle)
    }

    @Test
    fun eachOtherBuildPagesOnToo() {
        for (base in Fixtures.otherBuilds()) pagesOn(base)
    }

    private fun pagesOn(bundle: File) {
        val loading = FixtureDex.classesLoading(bundle, ",").filter { kept ->
            kept.methods.any { method -> method.code().any { it.call()?.definingClass == "Lcom/instagram/clips/api/ClipsApiUtilHelper;" } }
        }
        val named = loading.flatMap { it.methods }.flatMap { it.code() }
            .flatMap { listOfNotNull(it.call()?.definingClass, it.call()?.returnType, it.field()?.definingClass, it.field()?.type) }.filter { it.startsWith("L") }.toSet()
        val slice = (loading + FixtureDex.classes(bundle, named).values).distinctBy { it.type }
        val context = PatchContexts.of(FixtureDex.withStringPools(bundle, slice) + extension)

        val pager = context.findLikedPager()
        val stock = pager.next.code().map { it.opcode }
        context.hookLikedPager(pager)
        val code = context.mutableClassDefBy(pager.next.definingClass).methods
            .single { it.name == pager.next.name && "${it.parameterTypes}" == "${pager.next.parameterTypes}" }.code()

        assertEquals("${bundle.name}: hands over its ids first", pager.ids, "${code[0].field()}")
        assertEquals("${bundle.name}: asks, then requests the ids or waits", listOf(LIKED_REELS_MORE, pager.request, LIKED_REELS_WAITING, pager.submit, pager.page),
            code.dropLast(stock.size).mapNotNull { it.call() }.map { "$it" }.filter { !it.startsWith("Ljava/") })
        assertEquals("${bundle.name}: Instagram's own end is kept", stock, code.takeLast(stock.size).map { it.opcode })

        likes(bundle)

        val empty = context.mutableClassDefBy(LIKED_REELS).methods.single { it.name == "emptyPage" }.code()
        assertEquals("${bundle.name}: the empty page is a response", pager.response, empty.last { it.opcode == Opcode.INVOKE_DIRECT }.call()!!.definingClass)
        assertEquals("${bundle.name}: that says more come", pager.paging, "${empty.single { it.opcode == Opcode.IPUT_OBJECT }.field()}")
    }

    /** Instagram's own request for your likes, the call it makes, its parser and its answer, all found and called in its order. */
    private fun likes(bundle: File) {
        fun named(classes: Collection<com.android.tools.smali.dexlib2.iface.ClassDef>) = classes.flatMap { it.methods }.flatMap { it.code() }
            .flatMap { listOfNotNull(it.call()?.definingClass, it.call()?.returnType, it.field()?.definingClass, it.field()?.type) }.filter { it.startsWith("L") }.toSet()
        val loading = FixtureDex.classesLoading(bundle, LIKED_PATH)
        val near = FixtureDex.classes(bundle, named(loading)).values
        val further = FixtureDex.classes(bundle, named(near)).values
        val slice = (loading + near + further).distinctBy { it.type }
        val context = PatchContexts.of(FixtureDex.withStringPools(bundle, slice) + extension)

        val liked = context.findLikedPosts()
        context.writeLikedPosts(liked, "Lsession;->held:Lcom/instagram/common/session/UserSession;", context.likedProduct())
        val bridges = context.mutableClassDefBy(LIKED_REELS).methods
        val answer = bridges.single { it.name == "likedAnswer" }
        val ask = answer.code()
        // Too few registers put the page asked for and the session in one, and Android refused the whole class.
        val given = answer.implementation!!.registerCount - 2
        assertTrue("${bundle.name}: nothing is written over what it's given", ask.none { it.opcode.setsRegister() && it.opcode != Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA >= given })
        assertEquals("${bundle.name}: asks for the page it's given", given + 1, (ask.single { "${it.call()}" == liked.after } as FiveRegisterInstruction).registerD)
        assertEquals("${bundle.name}: asks as Instagram does", listOf(liked.start, liked.after, liked.finish, "Ljava/lang/Runnable;->run()V", liked.result),
            ask.mapNotNull { it.call() }.map { "$it" })
        assertEquals("${bundle.name}: reads the posts", liked.posts, "${bridges.single { it.name == "likedPosts" }.code()[1].field()}")
        assertEquals("${bundle.name}: and the next page", liked.next, "${bridges.single { it.name == "likedAfter" }.code()[1].field()}")
    }
}
