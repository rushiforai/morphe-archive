/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.confirmation

import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.patches.pinedrama.interaction.gesture.VIDEO_DIGG_ASSEM
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Where Confirm feed interactions asks, held to each declared PineDrama build with the patch's own
 * fingerprints: the feed's Follow, the heart, the comment list's like view and a photo post's two
 * comment likes. Each fingerprint takes exactly one method, or the patcher's pick falls to class
 * order, and each hook's registers fit the invoke it is written with.
 */
class ConfirmInteractionAnchorsTest {
    /**
     * Each fingerprint with a cheap check on names to run first: a fingerprint's own checks are
     * slower than a name, and the dex has millions of methods.
     */
    private val anchors = listOf<Pair<Fingerprint, (ClassDef, Method) -> Boolean>>(
        FollowClickFingerprint to { _, method -> method.name == "onClick" && method.parameters() == listOf(VIEW) },
        LikeClickFingerprint to { classDef, _ -> classDef.type == VIDEO_DIGG_ASSEM },
        CommentLikeClickFingerprint to { classDef, method ->
            classDef.superclass == "Landroid/widget/FrameLayout;" && method.parameters() == listOf(STRING)
        },
        PhotoCommentLikeClickFingerprint to { classDef, _ -> classDef.type.endsWith("/CommentInnerDiggAssem;") },
        PhotoCommentLikeClickV2Fingerprint to { classDef, _ -> classDef.type.endsWith("/CommentInnerDiggAssemV2;") },
    )

    private fun Build.single(fingerprint: Fingerprint) = single(fingerprint, anchors.first { it.first === fingerprint }.second)

    @Test
    fun `every confirmation fingerprint takes exactly one method on each declared build`() {
        Fixtures.forEachDeclared { apk ->
            val build = Build(apk)
            for ((fingerprint, _) in anchors) build.single(fingerprint)
        }
    }

    /** Follow and the heart answer in v0, ahead of their own first instruction. */
    @Test
    fun `follow and the heart have a local to answer in`() {
        Fixtures.forEachDeclared { apk ->
            val build = Build(apk)
            for (fingerprint in listOf(FollowClickFingerprint, LikeClickFingerprint, CommentLikeClickFingerprint)) {
                val (control, click) = build.single(fingerprint)
                val locals = click.implementation!!.registerCount - click.parameterTypes.size - 1
                assertTrue("${apk.name}: ${control.type}->${click.name} has $locals locals", locals >= 1)
            }
        }
    }

    /** The list's like view asks on the way in, and the extension reads the one comment it keeps. */
    @Test
    fun `the comment list's like view keeps exactly one comment`() {
        Fixtures.forEachDeclared { apk ->
            val build = Build(apk)
            val (control, _) = build.single(CommentLikeClickFingerprint)
            val comments = build.hierarchy(control).sumOf { owner -> owner.fields.count { it.type == COMMENT_MODEL } }
            assertEquals("${apk.name}: ${control.type} keeps $comments comments", 1, comments)
        }
    }

    /**
     * A photo post's like asks right after it reads its comment, which only holds while nothing
     * before that read calls out or overwrites p0, nothing branches onto the instruction after it,
     * and the plain invoke reaches both registers.
     */
    @Test
    fun `a photo post's like reads its comment before it does anything else`() {
        Fixtures.forEachDeclared { apk ->
            val build = Build(apk)
            for (fingerprint in listOf(PhotoCommentLikeClickFingerprint, PhotoCommentLikeClickV2Fingerprint)) {
                val (control, like) = build.single(fingerprint)
                val read = like.firstCommentRead()
                assertTrue("${apk.name}: ${control.type} reads no comment", read >= 0)
                val instructions = like.implementation!!.instructions.toList()
                val before = instructions.take(read)
                val owner = like.implementation!!.registerCount - like.parameterTypes.size - 1
                assertTrue("${apk.name}: ${control.type} calls out before it reads its comment",
                    before.none { ((it as? ReferenceInstruction)?.reference) is MethodReference })
                assertTrue("${apk.name}: ${control.type} overwrites p0 before it reads its comment",
                    before.none { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == owner })
                val kept = (instructions[read] as TwoRegisterInstruction).registerA
                assertTrue("${apk.name}: ${control.type} keeps its comment past v15", kept <= 15)
                assertTrue("${apk.name}: ${control.type}'s p0 is past v15", owner <= 15)
                val addresses = instructions.runningFold(0) { address, instruction -> address + instruction.codeUnits }
                val targets = instructions.withIndex().filter { it.value is OffsetInstruction }
                    .map { addresses[it.index] + (it.value as OffsetInstruction).codeOffset }.toSet()
                assertTrue("${apk.name}: a branch lands right after ${control.type} reads its comment",
                    addresses[read + 1] !in targets)
            }
        }
    }

    @Test
    fun `the patch asks at each place and registers last`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/confirmation/ConfirmInteractionsPatch.kt").readText()
        for (hook in listOf(
            "FollowClickFingerprint to \"follow\"",
            "LikeClickFingerprint to \"like\"",
            "CommentLikeClickFingerprint.method.apply",
            "PhotoCommentLikeClickFingerprint.method.hookAfterCommentRead()",
            "PhotoCommentLikeClickV2Fingerprint.method.hookAfterCommentRead()",
            "commentLike(Ljava/lang/Object;Ljava/lang/Object;)Z",
            "feedButtonsPatch",
        )) {
            assertTrue("the patch never names $hook", source.contains(hook))
        }
        assertTrue(source.indexOf("enableConfirmInteractions()V") > source.indexOf("PhotoCommentLikeClickV2Fingerprint.method"))
    }

    private fun Method.parameters() = parameterTypes.map { it.toString() }

    /** One fixture's classes by type; methods are walked on each ask, never held. */
    private class Build(apk: File) {
        val byType = HashMap<String, ClassDef>()

        init {
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
            }
        }

        val methods: Sequence<Pair<ClassDef, Method>>
            get() = byType.values.asSequence().flatMap { classDef -> classDef.methods.asSequence().map { classDef to it } }

        fun single(fingerprint: Fingerprint, candidate: (ClassDef, Method) -> Boolean): Pair<ClassDef, Method> {
            val taken = methods.filter { (classDef, method) ->
                candidate(classDef, method) && fingerprint.takes(method, classDef)
            }.toList()
            assertEquals("${fingerprint.javaClass.simpleName} takes: ${taken.map { "${it.first.type}->${it.second.name}" }}", 1, taken.size)
            return taken.single()
        }

        /** The class and every superclass the fixture itself holds. */
        fun hierarchy(classDef: ClassDef): List<ClassDef> =
            generateSequence(classDef) { current -> current.superclass?.let(byType::get) }.toList()
    }

    private companion object {
        const val VIEW = "Landroid/view/View;"
        const val STRING = "Ljava/lang/String;"
    }
}
