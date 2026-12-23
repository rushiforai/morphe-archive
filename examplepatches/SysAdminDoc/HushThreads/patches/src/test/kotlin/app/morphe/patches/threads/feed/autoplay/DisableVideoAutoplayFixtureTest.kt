/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.feed.autoplay

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.threads.feed.reaching
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.extension.holdsNote
import app.morphe.patches.threads.misc.extension.noteSites
import app.morphe.util.ControlFlow
import app.morphe.util.argumentRegister
import app.morphe.util.getReference
import app.morphe.util.readsAfter
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Disable video autoplay on each declared build: PostVideo plays its video by its fifth boolean,
 * since 455 through the lambda it hands the flag to, each feed post's call to PostVideo hands that
 * flag to the extension first, and so do the Instagram post, trend preview and ad card calls. The
 * two of those that leave the flag to PostVideo's default get that default's bit cleared and ask
 * about the default's 1 instead. From 454 to 456 they went through a shortened forwarder that pinned
 * the flag to false, so there the hook asked about the 1 and kept the mask's bit only when the video
 * may play. 457's two forwarders hand the caller's flag and mask on. 458's trend preview goes through
 * one that pins the mask as well, so the hook goes inside it, in front of its own call. PostVideo, its
 * lambda, the other forwarders, the video player, its playback effect and the full-screen viewer are
 * left as they were.
 */
class DisableVideoAutoplayFixtureTest {
    private val play = "$VIDEO_AUTOPLAY->play(Z)Z"

    @Test
    fun `the extension answers with a boolean`() {
        val method = ExtensionDex.classDef(VIDEO_AUTOPLAY).methods.single { it.name == "play" }
        assertTrue(AccessFlags.STATIC.isSet(method.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags))
        assertEquals(listOf("Z"), method.parameterTypes.map { it.toString() })
        assertEquals("Z", method.returnType)
    }

    @Test
    fun `every declared build plays a post video by the boolean it tests, from single and carousel posts`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val effectTypes = fixture.effect.parameterTypes.map { it.toString() }
            assertEquals(build.name, effectTypes.indexOf("Z"), fixture.effect.requirePlaybackEffect())
            val types = fixture.postVideo.parameterTypes.map { it.toString() }
            // 450 dropped a boolean ahead of the play flag, making it the fourth, and 454 adds one back, so it's the fifth.
            assertEquals(build.name, types.indices.filter { types[it] == "Z" }[4], context(fixture).run { playParameter(fixture.postVideo, fixture.effect) })
            // Since 455 the test is in one of PostVideo's lambdas, which Compose notes as PostVideo's anonymous.
            val tester = fixture.shape.method
            if (tester.reference() != fixture.postVideo.reference()) {
                assertTrue(build.name, tester.holdsNote(POST_VIDEO_LAMBDA))
                assertTrue(build.name, fixture.postVideo.body().any { it.getReference<TypeReference>()?.type == tester.definingClass })
                assertTrue(build.name, fixture.postVideo.body().none { it.reference() == fixture.effect.reference() })
            }
            assertTrue(build.name, fixture.sites.any { it.caller.holdsNote(POST_SINGLE_MEDIA) })
            assertTrue(build.name, fixture.sites.any { it.caller.holdsNote(POST_CAROUSEL) })
            // The viewer reaches PostVideo another way, and holds neither note.
            assertTrue(build.name, fixture.viewer.none { it.holdsNote(POST_SINGLE_MEDIA) || it.holdsNote(POST_CAROUSEL) })
        }
    }

    @Test
    fun `PostVideo plays by its default when a caller's mask says so, and the trend preview, the ad card and the viewer do`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val types = fixture.postVideo.parameterTypes.map { it.toString() }
            // The default mask is PostVideo's last int, and the flag's default, a 1, sits behind its PLAY_BIT.
            assertEquals(build.name, PlayDefault(types.lastIndexOf("I"), PLAY_BIT, 1), fixture.postVideo.playDefault(context(fixture).run { playTest(fixture.postVideo, fixture.effect) }))
            for (note in EMBEDS) assertEquals("${build.name} $note", 1, fixture.embeds.count { it.caller.holdsNote(note) })
            // Feed posts and the Instagram post hand PostVideo their own flag. The trend preview and the
            // ad card leave it to the default, so a hook on what they pass would never be read.
            assertTrue(build.name, fixture.sites.none { it.defaulted })
            assertEquals(build.name, listOf(false, true, true), EMBEDS.map { note -> fixture.embeds.single { it.caller.holdsNote(note) }.defaulted })
            // The viewer leaves it to the default too, so a hook at PostVideo's default would hold the viewer.
            assertTrue(build.name, fixture.viewerCalls.isNotEmpty() && fixture.viewerCalls.all { it.defaulted })
            assertTrue(build.name, fixture.viewer.none { viewer -> VIDEO_CALLERS.any { viewer.holdsNote(it) } })
        }
    }

    @Test
    fun `each feed post asks the extension just before PostVideo, and nothing else changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val context = context(fixture)
            disableVideoAutoplayPatch.execute(context)

            assertAsksBefore(build, context, fixture.sites)
            for (untouched in fixture.untouched) {
                assertEquals(build.name, untouched.body().map { it.opcode }, context.method(untouched).map { it.opcode })
            }
            assertEquals(build.name, 1, status(context))
        }
    }

    @Test
    fun `Instagram posts, trend previews and ad cards ask the extension just before PostVideo, and the viewer stays as it was`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val context = context(fixture)
            disableVideoAutoplayPatch.execute(context)

            assertAsksBefore(build, context, fixture.embeds)
            for (untouched in fixture.untouched) {
                assertEquals(build.name, untouched.body().map { it.opcode }, context.method(untouched).map { it.opcode })
            }
        }
    }

    /**
     * Each of [sites] hands its play flag to the extension just before its call. A defaulted one
     * first gets its mask without the flag's bit and the default's 1 in the flag's register. A
     * pinned one asks about a 1 in its mask's register, then loads the mask with its bit when the
     * answer is true and without it when false. A branch aimed at the call lands on the first of
     * those, nothing reads them after the call, and nothing else in the method changes.
     */
    private fun assertAsksBefore(build: File, context: BytecodePatchContext, sites: List<Site>) {
        // A forwarder that pins the mask too is asked once, whoever calls it.
        for ((method, inMethod) in sites.distinctBy { it.method.reference() to it.call }.groupBy { it.method }) {
            val label = "${build.name} ${method.definingClass}"
            val before = method.body()
            val after = context.method(method)
            // Two instructions go in front of a call, four in front of a defaulted one, eight in front of a pinned one.
            fun added(site: Site) = when {
                site.pinned -> 8
                site.defaulted -> 4
                else -> 2
            }
            // Where an instruction of the original lands once those are put in front of each call.
            fun moved(index: Int) = index + inMethod.filter { it.call < index }.sumOf(::added)
            assertEquals(label, before.size + inMethod.sumOf(::added), after.size)
            for (site in inMethod) {
                assertEquals(label, emptyList<Int>(), method.readsAfter(site.call, site.register))
                var at = moved(site.call)
                if (site.pinned) {
                    assertEquals(label, Opcode.CONST_16, after[at].opcode)
                    assertEquals(label, site.register, (after[at] as OneRegisterInstruction).registerA)
                    assertEquals(label, 1, (after[at] as NarrowLiteralInstruction).narrowLiteral)
                    at += 1
                } else if (site.defaulted) {
                    assertEquals(label, emptyList<Int>(), method.readsAfter(site.call, site.maskRegister))
                    assertEquals(label, Opcode.CONST, after[at].opcode)
                    assertEquals(label, site.maskRegister, (after[at] as OneRegisterInstruction).registerA)
                    assertEquals(label, site.mask and PLAY_BIT.inv(), (after[at] as NarrowLiteralInstruction).narrowLiteral)
                    assertEquals(label, Opcode.CONST_16, after[at + 1].opcode)
                    assertEquals(label, site.register, (after[at + 1] as OneRegisterInstruction).registerA)
                    assertEquals(label, 1, (after[at + 1] as NarrowLiteralInstruction).narrowLiteral)
                    at += 2
                }
                val hook = after[at] as RegisterRangeInstruction
                assertEquals(label, play, (hook as ReferenceInstruction).reference.toString())
                assertEquals(label, site.register, hook.startRegister)
                assertEquals(label, 1, hook.registerCount)
                assertEquals(label, Opcode.MOVE_RESULT, after[at + 1].opcode)
                assertEquals(label, site.register, (after[at + 1] as OneRegisterInstruction).registerA)
                if (site.pinned) {
                    // A true answer jumps to the mask with its bit, a false one loads it without and jumps past.
                    assertEquals(label, Opcode.IF_NEZ, after[at + 2].opcode)
                    assertEquals(label, site.register, (after[at + 2] as OneRegisterInstruction).registerA)
                    assertTrue(label, after.aims(at + 2, at + 5))
                    for ((load, mask) in listOf(at + 3 to (site.mask and PLAY_BIT.inv()), at + 5 to site.mask)) {
                        assertEquals(label, Opcode.CONST, after[load].opcode)
                        assertEquals(label, site.register, (after[load] as OneRegisterInstruction).registerA)
                        assertEquals(label, mask, (after[load] as NarrowLiteralInstruction).narrowLiteral)
                    }
                    assertTrue(label, after.aims(at + 4, at + 6))
                    assertEquals(label, Opcode.NOP, after[at + 6].opcode)
                    at += 5
                }
                val call = after[at + 2]
                assertEquals(label, before[site.call].reference(), call.reference())
                assertEquals(label, site.register, call.argumentRegister(site.target.argumentOffset(site.parameter)))
                assertEquals(label, site.maskRegister, call.argumentRegister(site.target.argumentOffset(site.maskParameter)))
                // A branch aimed at the call now lands on the first instruction put in front of it.
                for (branch in before.indices.filter { before.aims(it, site.call) }) {
                    assertTrue(label, after.aims(moved(branch), moved(site.call)))
                }
            }
            val hooks = inMethod.flatMap { site -> moved(site.call) until moved(site.call) + added(site) }.toSet()
            // Inserting a hook can widen goto to goto/16. Its destination must still be the same
            // instruction (or the first hook before a call), as must every normal and catch edge.
            fun normalized(opcode: Opcode) = when (opcode) {
                Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
                else -> opcode
            }
            assertEquals(label, before.map { normalized(it.opcode) },
                after.filterIndexed { i, _ -> i !in hooks }.map { normalized(it.opcode) })
            val stockFlow = ControlFlow.of(method)
            val patchedFlow = ControlFlow.of(context.mutableMethod(method))
            for (index in before.indices) {
                val kept = moved(index) + inMethod.filter { it.call == index }.sumOf(::added)
                assertEquals("$label: normal edges at $index", stockFlow.normal[index].map(::moved).toSet(),
                    patchedFlow.normal[kept].toSet())
                assertEquals("$label: exception edges at $index", stockFlow.exceptional[index].map(::moved).toSet(),
                    patchedFlow.exceptional[kept].toSet())
            }
        }
    }

    @Test
    fun `PostVideo that plays by another boolean is followed, and by anything else is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val postVideo = fixture.postVideo
            val shape = fixture.shape
            val lambda = shape.method.reference() != postVideo.reference()
            val play = shape.parameter
            val base = postVideo.implementation!!.registerCount - postVideo.parameterTypes.size
            val parameter = base + postVideo.argumentOffset(play)
            val types = postVideo.parameterTypes.map { it.toString() }
            val firstBoolean = types.indexOf("Z")
            assertEquals(build.name, "I", types[firstBoolean - 1])

            // PostVideo copies the flag before testing it. Copy the boolean before it instead, as a
            // build with its booleans in another order would, and the patch follows that one.
            fun repointed(register: Int) = context(fixture).also { context ->
                val other = context.mutableMethod(postVideo)
                val copy = other.body().indexOfFirst { it.opcode.name.startsWith("move") && (it as? TwoRegisterInstruction)?.registerB == parameter }
                assertTrue(build.name, copy >= 0)
                other.replaceInstruction(copy, "move/from16 v${(other.body()[copy] as TwoRegisterInstruction).registerA}, v$register")
            }
            assertEquals(build.name, play - 1, repointed(parameter - 1).let { playParameter(it.mutableMethod(postVideo), fixture.effect) })

            // An int ahead of the booleans isn't a play flag.
            val noTest = assertThrows(build.name, PatchException::class.java) {
                disableVideoAutoplayPatch.execute(repointed(base + postVideo.argumentOffset(firstBoolean - 1)))
            }
            val refused = if (lambda) "doesn't hand the video player's lambda one of its booleans" else "never tests one of its booleans"
            assertTrue(noTest.message.orEmpty(), noTest.message.orEmpty().contains(refused))

            val computed = context(fixture)
            val copied = computed.mutableMethod(shape.method)
            val write = shape.playWrite()
            copied.replaceInstruction(write, "move/from16 v${shape.argument}, v0")
            val notLiteral = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(computed) }
            assertTrue(notLiteral.message.orEmpty(), notLiteral.message.orEmpty().contains("isn't set from the boolean it tests"))

            // A build that plays when the boolean is false, or never plays, isn't one the hook can hold.
            val literals = shape.method.reaching(shape.call, setOf(shape.argument)).writes
            assertTrue(build.name, literals.size >= 2 && literals.all { shape.method.body()[it] is NarrowLiteralInstruction })
            for (value in listOf<(Int) -> Int>({ 1 - it }, { 0 })) {
                val flipped = context(fixture)
                val method = flipped.mutableMethod(shape.method)
                literals.forEach { at ->
                    val literal = (method.body()[at] as NarrowLiteralInstruction).narrowLiteral
                    method.replaceInstruction(at, "const/16 v${shape.argument}, ${value(literal)}")
                }
                val error = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(flipped) }
                assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("doesn't follow the boolean it tests"))
            }
        }
    }

    @Test
    fun `a lambda that leaves the video player's play flag to its default, or passes no constant mask, is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val shape = fixture.shape
            // Up to 454 PostVideo hands the effect its flag itself, with no player in between.
            if (shape.method.reference() == fixture.postVideo.reference()) continue
            val body = shape.method.body()
            val player = fixture.players.single { it.reference() == body[shape.call].reference() }
            // The player's default mask is its last int, as PostVideo's is.
            val mask = body[shape.call].argumentRegister(player.argumentOffset(player.parameterTypes.map { it.toString() }.lastIndexOf("I")))!!
            val write = (shape.call - 1 downTo 0).first { body[it].opcode.setsRegister() && (body[it] as? OneRegisterInstruction)?.registerA == mask }
            val parameters = shape.method.implementation!!.registerCount - 1
            for ((loaded, refused) in listOf("const/16 v$mask, -0x1" to "leaves the video player's play flag to its default",
                "move/from16 v$mask, v$parameters" to "default mask for the video player isn't one constant")) {
                val changed = context(fixture)
                changed.mutableMethod(shape.method).replaceInstruction(write, loaded)
                val error = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(changed) }
                assertTrue(error.message.orEmpty(), error.message.orEmpty().contains(refused))
            }
        }
    }

    @Test
    fun `a feed post that reads the flag again after PostVideo is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val site = fixture.sites.first()
            val context = context(fixture)
            context.mutableMethod(site.method).addInstructions(site.call + 1, "move/from16 v0, v${site.register}")
            val error = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("reads v${site.register} again after PostVideo"))
        }
    }

    @Test
    fun `no carousel call, or a second PostVideo, is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val noCarousel = context(fixture)
            for (site in fixture.sites.filter { it.caller.holdsNote(POST_CAROUSEL) }) {
                val method = noCarousel.mutableMethod(site.method)
                method.body().noteSites(POST_CAROUSEL).forEach {
                    method.replaceInstruction(it, "const v${(method.body()[it] as OneRegisterInstruction).registerA}, 0x12345678")
                }
            }
            val missing = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(noCarousel) }
            assertTrue(missing.message.orEmpty(), missing.message.orEmpty().contains("no call to PostVideo holds \"$POST_CAROUSEL\""))

            val twice = context(fixture)
            twice.mutableClassDefBy(fixture.postVideo.definingClass).methods.add(MutableMethod(ImmutableMethod(
                fixture.postVideo.definingClass, "copyOfPostVideo", fixture.postVideo.parameters, fixture.postVideo.returnType,
                fixture.postVideo.accessFlags, null, null, ImmutableMethodImplementation.of(fixture.postVideo.implementation),
            )))
            val error = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(twice) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("found 2. Candidates"))
        }
    }

    @Test
    fun `a caller whose default mask isn't one constant, or that reads it again after PostVideo, is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val site = fixture.embeds.first { it.defaulted && !it.inside }
            val computed = context(fixture)
            computed.mutableMethod(site.method).addInstructions(site.call, "add-int/lit8 v${site.maskRegister}, v${site.maskRegister}, 0x0")
            val notConstant = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(computed) }
            assertTrue(notConstant.message.orEmpty(), notConstant.message.orEmpty().contains("default mask in v${site.maskRegister} that isn't one constant"))

            val reread = context(fixture)
            reread.mutableMethod(site.method).addInstructions(site.call + 1, "move/from16 v0, v${site.maskRegister}")
            val error = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(reread) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("reads v${site.maskRegister} again after PostVideo"))
        }
    }

    @Test
    fun `a shortened PostVideo forwarder that changes its play flag or default mask is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            for (forwarder in fixture.forwarders) {
                val original = forwarder.body()
                val call = original.indices.single { original[it].reference() == fixture.postVideo.reference() }
                val parameter = fixture.shape.parameter
                val mask = fixture.postVideo.parameterTypes.map { it.toString() }.lastIndexOf("I")
                // A flag pinned to true would play whatever the caller's mask says, and a mask that isn't the caller's can't be chosen.
                for ((argument, message) in listOf(parameter to "pins PostVideo's play flag to 1", mask to "doesn't forward PostVideo's I")) {
                    val register = original[call].argumentRegister(fixture.postVideo.argumentOffset(argument))!!
                    val write = (call - 1 downTo 0).first {
                        original[it].opcode.setsRegister() && (original[it] as? OneRegisterInstruction)?.registerA == register
                    }
                    val context = context(fixture)
                    context.mutableMethod(forwarder).replaceInstruction(write, "const/16 v$register, 0x1")
                    val error = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(context) }
                    assertTrue(error.message.orEmpty(), error.message.orEmpty().contains(message))
                    assertEquals(build.name, 0, status(context))
                    for (site in fixture.sites + fixture.embeds) {
                        assertFalse(build.name, context.method(site.method).any { it.reference() == play })
                    }
                }
            }
        }
    }

    @Test
    fun `a forwarder that pins a mask that never plays is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            for (forwarder in fixture.pinnedForwarders) {
                val body = forwarder.body()
                val call = body.indices.single { body[it].reference() == fixture.postVideo.reference() }
                val mask = fixture.postVideo.parameterTypes.map { it.toString() }.lastIndexOf("I")
                val register = body[call].argumentRegister(fixture.postVideo.argumentOffset(mask))!!
                val write = (call - 1 downTo 0).first { body[it].opcode.setsRegister() && (body[it] as? OneRegisterInstruction)?.registerA == register }
                val pinned = (body[write] as NarrowLiteralInstruction).narrowLiteral
                val context = context(fixture)
                context.mutableMethod(forwarder).replaceInstruction(write, "const v$register, ${pinned and PLAY_BIT.inv()}")
                val error = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(context) }
                assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("pins PostVideo's mask to ${pinned and PLAY_BIT.inv()}, which never plays"))
                assertEquals(build.name, 0, status(context))
            }
        }
    }

    @Test
    fun `PostVideo whose play flag's default isn't behind one bit of its mask is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val context = context(fixture)
            val method = context.mutableMethod(fixture.postVideo)
            // 454's bit is too wide for and-int/lit16, so a const loads it for the and right after.
            val at = method.body().indices.single {
                method.body()[it].opcode == Opcode.CONST && (method.body()[it] as NarrowLiteralInstruction).narrowLiteral == PLAY_BIT &&
                    method.body()[it + 1].opcode == Opcode.AND_INT
            }
            val bit = method.body()[at] as OneRegisterInstruction
            method.replaceInstruction(at, "const v${bit.registerA}, ${PLAY_BIT or (PLAY_BIT shr 1)}")
            val error = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("isn't behind one bit"))
        }
    }

    @Test
    fun `the extension answers the prefetch skip with a boolean`() {
        val method = ExtensionDex.classDef(VIDEO_AUTOPLAY).methods.single { it.name == "skipPrefetch" }
        assertTrue(AccessFlags.STATIC.isSet(method.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags))
        assertEquals(listOf("Z"), method.parameterTypes.map { it.toString() })
        assertEquals("Z", method.returnType)
    }

    @Test
    fun `the prefetch skip hands its answer to the extension as it returns and answers what comes back`() {
        for (build in Fixtures.declaredBuilds()) {
            val prefetch = prefetch(build)
            // The dispatcher skips the prefetch when the skip test answers true.
            val dispatcher = prefetch.dispatcher.body()
            val call = dispatcher.indices.single { dispatcher[it].reference() == prefetch.skip.reference() }
            val answer = (dispatcher[call + 1] as OneRegisterInstruction).registerA
            assertEquals(build.name, Opcode.MOVE_RESULT, dispatcher[call + 1].opcode)
            assertEquals(build.name, Opcode.IF_NEZ, dispatcher[call + 2].opcode)
            assertEquals(build.name, answer, (dispatcher[call + 2] as OneRegisterInstruction).registerA)

            val context = context(fixture(build))
            val before = prefetch.skip.body()
            disableVideoAutoplayPatch.execute(context)
            val after = context.method(prefetch.skip)
            val returns = before.indices.filter { before[it].opcode == Opcode.RETURN }
            assertTrue(build.name, returns.isNotEmpty())
            assertEquals(build.name, before.size + 2 * returns.size, after.size)
            // Where each instruction of the skip test sits now: two more for each return at or before it.
            fun moved(index: Int) = index + 2 * returns.count { it <= index }
            for (at in returns) {
                val register = (before[at] as OneRegisterInstruction).registerA
                val hook = after[moved(at) - 2] as RegisterRangeInstruction
                assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, hook.opcode)
                assertEquals(build.name, "$VIDEO_AUTOPLAY->skipPrefetch(Z)Z", (hook as ReferenceInstruction).reference.toString())
                assertEquals(build.name, listOf(register, 1), listOf(hook.startRegister, hook.registerCount))
                assertEquals(build.name, Opcode.MOVE_RESULT, after[moved(at) - 1].opcode)
                assertEquals(build.name, register, (after[moved(at) - 1] as OneRegisterInstruction).registerA)
                assertEquals(build.name, Opcode.RETURN, after[moved(at)].opcode)
                assertEquals(build.name, register, (after[moved(at)] as OneRegisterInstruction).registerA)
            }
            // Everything else is as it was, and each branch that reached a return now reaches its hook.
            assertEquals(build.name, before.map { it.opcode to it.reference() }, before.indices.map { after[moved(it)].opcode to after[moved(it)].reference() })
            for (branch in before.indices.filter { before[it] is OffsetInstruction }) {
                val target = before.indices.single { before.aims(branch, it) }
                val landed = if (target in returns) moved(target) - 2 else moved(target)
                assertTrue("${build.name}: branch at $branch", after.aims(moved(branch), landed))
            }
            assertEquals(build.name, 1, status(context))
        }
    }

    @Test
    fun `the dispatcher, the data saver check and the skip test's other callers stay as they were`() {
        for (build in Fixtures.declaredBuilds()) {
            val prefetch = prefetch(build)
            val context = context(fixture(build))
            disableVideoAutoplayPatch.execute(context)
            for (untouched in listOf(prefetch.dispatcher, prefetch.saver) + prefetch.callers) {
                assertEquals(build.name, untouched.body().map { it.opcode to it.reference() }, context.method(untouched).map { it.opcode to it.reference() })
            }
            // The new answer is asked from the skip test only.
            for (classDef in prefetch.classes) for (method in context.mutableClassDefBy(classDef.type).methods) {
                val asks = method.body().any { it.reference() == "$VIDEO_AUTOPLAY->skipPrefetch(Z)Z" }
                assertEquals("${build.name} ${method.reference()}", method.reference() == prefetch.skip.reference(), asks)
            }
        }
    }

    @Test
    fun `no dispatcher, no data saver check, a second skip call or a skip the dispatcher doesn't test straight away is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val prefetch = prefetch(build)
            fun rename(method: Method, note: String): BytecodePatchContext = context(fixture(build)).also { context ->
                val mutable = context.mutableMethod(method)
                mutable.body().indices.filter { mutable.body()[it].getReference<StringReference>()?.string == note }.forEach {
                    mutable.replaceInstruction(it, "const-string v${(mutable.body()[it] as OneRegisterInstruction).registerA}, \"some other note\"")
                }
            }
            val noDispatcher = assertThrows(build.name, PatchException::class.java) {
                disableVideoAutoplayPatch.execute(rename(prefetch.dispatcher, PREFETCH_DISPATCHER))
            }
            assertTrue(noDispatcher.message.orEmpty(), noDispatcher.message.orEmpty().contains("the video prefetch dispatcher"))

            val noSaver = assertThrows(build.name, PatchException::class.java) {
                disableVideoAutoplayPatch.execute(rename(prefetch.saver, DATA_SAVER))
            }
            assertTrue(noSaver.message.orEmpty(), noSaver.message.orEmpty().contains("the data saver check"))

            // The dispatcher asking the skip test twice.
            val twice = context(fixture(build))
            val dispatcher = twice.mutableMethod(prefetch.dispatcher)
            val call = dispatcher.body().indices.single { dispatcher.body()[it].reference() == prefetch.skip.reference() }
            // The skip test takes the session alone.
            assertEquals(build.name, 1, prefetch.skip.parameterTypes.size)
            val session = dispatcher.body()[call].argumentRegister(0)!!
            val result = (dispatcher.body()[call + 1] as OneRegisterInstruction).registerA
            dispatcher.addInstructions(call, """
                invoke-static/range { v$session .. v$session }, ${prefetch.skip.reference()}
                move-result v$result
            """)
            val second = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(twice) }
            assertTrue(second.message.orEmpty(), second.message.orEmpty().contains("the prefetch skip, the dispatcher's call that asks the data saver setting: expected exactly one match, found 2"))

            val untested = context(fixture(build))
            val noTestDispatcher = untested.mutableMethod(prefetch.dispatcher)
            noTestDispatcher.replaceInstruction(call + 2, "nop")
            val noTest = assertThrows(build.name, PatchException::class.java) { disableVideoAutoplayPatch.execute(untested) }
            assertTrue(noTest.message.orEmpty(), noTest.message.orEmpty().contains("doesn't test the prefetch skip's answer straight away"))
            assertEquals(build.name, 0, status(untested))
        }
    }

    @Test
    fun `before the patch runs, no feed post asks and the status says it isn't in`() {
        for (build in Fixtures.declaredBuilds()) {
            val fixture = fixture(build)
            val context = context(fixture)
            for (site in fixture.sites + fixture.embeds) {
                assertFalse(build.name, context.method(site.method).any { (it as? ReferenceInstruction)?.reference?.toString() == play })
            }
            assertEquals(build.name, 0, status(context))
        }
    }

    /**
     * A [call] to PostVideo in [method], passing its [parameter] in [register] and its default mask,
     * the constant [mask], in [maskRegister]. A [pinned] call goes through a forwarder that pins the
     * play flag, so its [register] and [parameter] are the mask's.
     */
    private data class Site(val method: Method, val call: Int, val register: Int, val parameter: Int,
        val maskRegister: Int, val mask: Int, val target: Method, val maskParameter: Int, val pinned: Boolean = false,
        /** The composable the call is made for: [method] itself, or the caller of a forwarder that pins the mask too, where [method] is that forwarder. */
        val caller: Method = method) {
        /** Whether the hook goes inside a forwarder that pins the mask as well as the flag. */
        val inside get() = caller !== method

        /** Whether the caller leaves the play flag to PostVideo's default. */
        val defaulted get() = mask and PLAY_BIT != 0
    }

    private data class Fixture(
        val classes: Collection<ClassDef>,
        val postVideo: Method,
        val effect: Method,
        val shape: PlayTest,
        val players: List<Method>,
        val forwarders: List<Method>,
        val sites: List<Site>,
        val embeds: List<Site>,
        val viewer: List<Method>,
        val viewerCalls: List<Site>,
        val prefetch: Prefetch,
        /** The forwarders that pin the mask as well as the flag, which the hook goes inside. */
        val pinnedForwarders: List<Method>,
    )

    /** What the patch must leave as Threads wrote it. */
    private val Fixture.untouched
        get() = (listOf(postVideo, effect, shape.method) + forwarders + players + viewer).distinctBy { it.reference() }

    /**
     * A forwarder's parameter count, the parameter carrying PostVideo's play flag (null when it pins
     * it), and its mask, the last int (null when it pins that too).
     */
    private data class Forwarder(val size: Int, val play: Int?, val mask: Int?)

    private fun fixture(build: File): Fixture = fixtures.getOrPut(build) {
        val notes = listOf(POST_VIDEO, PLAYBACK_EFFECT, VIDEO_PLAYER, MEDIA_VIEWER) + VIDEO_CALLERS
        val noted = FixtureDex.classesWhere(build, { true }) { method -> notes.any { method.holdsNote(it) } }
        val postVideo = noted.flatMap { it.methods }.single { it.holdsNote(POST_VIDEO) }
        // Since 455 PostVideo tests the flag in one of the lambdas it builds.
        val built = postVideo.body().mapNotNull { it.takeIf { it.opcode == Opcode.NEW_INSTANCE }?.getReference<TypeReference>()?.type }.toSet()
        // And the video player, and since 456 PostVideo, give their booleans Compose's defaults through small (IZ)Z merges.
        val merges = noted.flatMap { it.methods }.filter { it.holdsNote(VIDEO_PLAYER) || it.holdsNote(POST_VIDEO) }.flatMap { it.body() }.mapNotNull { call ->
            call.getReference<MethodReference>()?.takeIf {
                call.opcode == Opcode.INVOKE_STATIC && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "Z")
            }?.definingClass
        }.toSet()
        val classes = (noted + FixtureDex.classes(build, built + merges).values).distinctBy { it.type }
        val methods = classes.flatMap { it.methods }
        val effect = methods.single { it.holdsNote(PLAYBACK_EFFECT) }
        val shape = PatchContexts.of(classes).run { playTest(postVideo, effect) }
        val parameter = shape.parameter
        // The default mask is PostVideo's last int on 450.
        val maskParameter = postVideo.parameterTypes.map { it.toString() }.lastIndexOf("I")
        // Read independently: a shorter overload calls PostVideo once and returns. 454's has 14
        // parameters, ending on four ints and a boolean, so the mask is its last int (12). It has no
        // play flag: PostVideo's is pinned to a 0 the overload loads itself. 457 has two, and both
        // hand their own play flag on.
        // 458 through 460 have two: one hands its own flag and mask on, the other pins the flag to 0 and
        // the mask to a constant with the default's bit, so its video plays by the default.
        val overloads = FORWARDERS.entries.singleOrNull { build.name.startsWith(it.key) }?.value.orEmpty()
        val forwarders = methods.filter { method ->
            method.definingClass == postVideo.definingClass && method.reference() != postVideo.reference() &&
                method.body().any { it.reference() == postVideo.reference() }
        }.associateWith { forwarder ->
            overloads.singleOrNull { it.size == forwarder.parameterTypes.size }
                ?: throw AssertionError("${build.name}: an unexpected PostVideo overload ${forwarder.parameterTypes}")
        }
        assertEquals("${build.name}: the shortened overloads", overloads.sortedBy { it.size }, forwarders.values.sortedBy { it.size })
        for ((forwarder, overload) in forwarders) {
            overload.mask?.let { mask ->
                assertEquals(build.name, List(overload.size - mask - 1) { "Z" }, forwarder.parameterTypes.drop(mask + 1).map { it.toString() })
                assertEquals(build.name, "I", forwarder.parameterTypes[mask].toString())
            }
            val body = forwarder.body()
            val call = body.indices.single { body[it].reference() == postVideo.reference() }
            assertEquals(build.name, body.lastIndex - 1, call)
            assertEquals(build.name, Opcode.RETURN_VOID, body.last().opcode)
            val first = forwarder.implementation!!.registerCount - overload.size
            for ((into, from) in listOf(parameter to overload.play, maskParameter to overload.mask)) {
                val argument = body[call].argumentRegister(postVideo.argumentOffset(into))!!
                val write = (call - 1 downTo 0).first { body[it].opcode.setsRegister() && (body[it] as? OneRegisterInstruction)?.registerA == argument }
                if (from != null) {
                    assertEquals(build.name, Opcode.MOVE_FROM16, body[write].opcode)
                    assertEquals(build.name, first + from, (body[write] as TwoRegisterInstruction).registerB)
                } else {
                    // A pinned argument is the forwarder's own constant, copied in or loaded straight into place.
                    val source = if (body[write].opcode == Opcode.MOVE_FROM16) (body[write] as TwoRegisterInstruction).registerB else argument
                    val pin = if (source == argument) write else (write - 1 downTo 0).first {
                        body[it].opcode.setsRegister() && (body[it] as? OneRegisterInstruction)?.registerA == source
                    }
                    assertTrue(build.name, source < first)
                    val literal = (body[pin] as NarrowLiteralInstruction).narrowLiteral
                    // The flag is pinned to false, and a pinned mask hands it to the default.
                    if (into == parameter) assertEquals(build.name, 0, literal) else assertTrue(build.name, literal and PLAY_BIT != 0)
                }
            }
        }
        fun calls(method: Method): List<Site> {
            val body = method.body()
            return body.indices.mapNotNull { at ->
                val reference = body[at].reference()
                val overload = forwarders.entries.singleOrNull { it.key.reference() == reference }
                // A forwarder that pins the mask too is asked inside, about the mask it hands PostVideo.
                if (overload != null && overload.value.mask == null) {
                    val inner = calls(overload.key).single()
                    return@mapNotNull inner.copy(register = inner.maskRegister, parameter = maskParameter, pinned = true, caller = method)
                }
                val target = if (reference == postVideo.reference()) postVideo else overload?.key ?: return@mapNotNull null
                val passedMask = overload?.value?.mask ?: maskParameter
                // A forwarder that pins the flag takes only the mask.
                val passedPlay = if (overload == null) parameter else overload.value.play ?: passedMask
                val maskRegister = body[at].argumentRegister(target.argumentOffset(passedMask))!!
                // On 450 every caller loads its mask as a constant, last written just before the call.
                val write = (at - 1 downTo 0).first { body[it].opcode.setsRegister() && (body[it] as? OneRegisterInstruction)?.registerA == maskRegister }
                val mask = (body[write] as NarrowLiteralInstruction).narrowLiteral
                Site(method, at, body[at].argumentRegister(target.argumentOffset(passedPlay))!!,
                    passedPlay, maskRegister, mask, target, passedMask, pinned = passedPlay == passedMask)
            }
        }
        val sites = methods.filter { it.holdsNote(POST_SINGLE_MEDIA) || it.holdsNote(POST_CAROUSEL) }.flatMap(::calls)
        val embeds = methods.filter { method -> EMBEDS.any { method.holdsNote(it) } }.flatMap(::calls)
        val viewer = methods.filter { it.holdsNote(MEDIA_VIEWER) }
        val players = methods.filter { it.holdsNote(VIDEO_PLAYER) }
        // One that pins the mask too is hooked, so only the others stay as they were.
        Fixture(classes, postVideo, effect, shape, players, forwarders.filterValues { it.mask != null }.keys.toList(), sites, embeds, viewer,
            viewer.flatMap(::calls), prefetch(build), forwarders.filterValues { it.mask == null }.keys.toList())
    }

    /**
     * The prefetch [dispatcher], read here by its own string, the [skip] test it calls, which asks
     * the data saver check [saver], read by its key, and the skip test's [callers], the dispatcher
     * among them.
     */
    private data class Prefetch(val classes: List<ClassDef>, val dispatcher: Method, val skip: Method, val saver: Method, val callers: List<Method>)

    private fun prefetch(build: File): Prefetch = prefetches.getOrPut(build) {
        val holders = FixtureDex.classesWhere(build, { true }) { it.holdsString(DATA_SAVER) || it.holdsString(PREFETCH_DISPATCHER) }
        val methods = holders.flatMap { it.methods }
        // The settings screen's switch holds the key too, and answers nothing.
        val saver = methods.single { it.holdsString(DATA_SAVER) && it.returnType == "Z" }
        assertTrue(build.name, saver.parameterTypes.isEmpty())
        val dispatcher = methods.single { it.holdsString(PREFETCH_DISPATCHER) }
        val askers = FixtureDex.methodsWhere(build, { true }) { method ->
            method.implementation?.instructions?.any { it.reference() == saver.reference() } == true
        }
        // The dispatcher also asks the setting's own instance through a second getter that reads the
        // check, so the skip test is the one static asker it calls.
        val called = askers.filter { asker -> dispatcher.body().any { it.reference() == asker.reference() } }
        assertEquals("${build.name}: the askers the dispatcher calls", 2, called.size)
        val skip = called.single { AccessFlags.STATIC.isSet(it.accessFlags) }
        assertEquals(build.name, saver.definingClass, called.single { it !== skip }.definingClass)
        assertEquals(build.name, "Z", skip.returnType)
        val callers = FixtureDex.methodsWhere(build, { true }) { method ->
            method.implementation?.instructions?.any { it.reference() == skip.reference() } == true
        }
        // The dispatcher and two others on 460, read by hand.
        assertEquals("${build.name}: the skip test's callers", 3, callers.size)
        val types = (callers.map { it.definingClass } + skip.definingClass + saver.definingClass).toSet()
        val classes = (holders + FixtureDex.classes(build, types).values).distinctBy { it.type }
        Prefetch(classes, dispatcher, skip, saver, callers)
    }

    private fun context(fixture: Fixture) = PatchContexts.of(ExtensionDex.classes() + fixture.classes + fixture.prefetch.classes)

    /** The last literal written as the play argument before the call it reaches: the effect's up to 454, the video player's since 455. */
    private fun PlayTest.playWrite(): Int {
        val body = method.body()
        return method.reaching(call, setOf(argument)).writes.filter { it < call && body[it] is NarrowLiteralInstruction }.max()
    }

    private fun Method.argumentOffset(parameter: Int) =
        parameterTypes.take(parameter).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    private fun Method.reference() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun Instruction.reference() = getReference<MethodReference>()?.let {
        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}"
    }

    private fun BytecodePatchContext.mutableMethod(method: Method) = mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
    }

    private fun BytecodePatchContext.method(method: Method): List<Instruction> = mutableMethod(method).body()

    private fun List<Instruction>.addressOf(index: Int) = subList(0, index).sumOf { it.codeUnits }

    private fun List<Instruction>.aims(branch: Int, target: Int) =
        this[branch] is OffsetInstruction && addressOf(branch) + (this[branch] as OffsetInstruction).codeOffset == addressOf(target)

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "disableVideoAutoplay" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        /** The full-screen viewer's video composable, which must stay as Threads wrote it. */
        const val MEDIA_VIEWER = "com.instagram.barcelona.feed.mediaviewer.ui.MediaViewerVideo"

        /** Compose's note in PostVideo's lambdas, read here by name rather than through the patch. */
        const val POST_VIDEO_LAMBDA = "com.instagram.barcelona.feed.post.video.PostVideo.<anonymous> (PostVideo.kt:"

        /** The composables that show a video inside a post rather than as its own media. */
        val EMBEDS = listOf(INLINE_IG_VIDEO, TREND_PREVIEW_VIDEO, AD_CARD)

        /** The shortened PostVideo forwarders of each build that has them: their parameter counts, play flags and masks. */
        val FORWARDERS = mapOf(
            "threads-460." to listOf(Forwarder(size = 17, play = 15, mask = 13), Forwarder(size = 10, play = null, mask = null)),
        )

        /** The bit of PostVideo's default mask that hands its play flag to the default, since 454 (0x4000 from 450 to 453). */
        const val PLAY_BIT = 0x8000

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Fixture>()
        val prefetches = PerBuild<Prefetch>()
    }
}
