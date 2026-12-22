package app.morphe.patches.pinedrama.interaction.resume

import app.morphe.Fixtures
import app.morphe.util.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Where the positions live is read off the host's own put, whatever the build calls it. */
class ProgressStoreTest {
    /** The names on one build: the holder, its Lazy and its record type. */
    private class Build(val holder: String, val lazy: String, val record: String)

    private val v4623 = Build("LX/0LkP;", "LX/0jGz;", "LX/02aI;")
    private val v4683 = Build("LX/0ZxK;", "LX/01LL;", "LX/0Hbl;")
    private val v4803 = Build("LX/0AMT;", "LX/01by;", "LX/0jIY;")

    @Test
    fun `every declared build's progress callback leads to its store`() {
        Fixtures.forEachDeclared { apk ->
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = HashMap<String, ClassDef>()
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) classes.putIfAbsent(classDef.type, classDef)
            }
            val onPlayProgress = classes.getValue(PLAYER_CONTROLLER).methods.single {
                it.name == "onPlayProgressChange" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "J", "J")
            }
            fun lruPutIndex(method: com.android.tools.smali.dexlib2.iface.Method): Int =
                method.implementation?.instructions?.toList().orEmpty().indexOfLast {
                    it.getReference<MethodReference>()?.let { call ->
                        call.definingClass == "Landroid/util/LruCache;" && call.name == "put" && call.parameterTypes.size == 2
                    } == true
                }
            val inlinedIndex = lruPutIndex(onPlayProgress)
            val (progress, putIndex) = if (inlinedIndex >= 0) {
                onPlayProgress to inlinedIndex
            } else {
                // 48.3.3 delegates the progress LruCache.put to the static (J, String, Aweme)V
                // helper on the store class that also holds FeedPlayProgressContinueConfig.event_type_list.
                val storeClass = classes.values.single { cls ->
                    cls.methods.any { m ->
                        m.returnType == "J" && m.implementation?.instructions?.any { ins ->
                            ins.getReference<com.android.tools.smali.dexlib2.iface.reference.FieldReference>()?.let { f ->
                                f.definingClass == "Lcom/ss/android/ugc/aweme/feed/experiment/FeedPlayProgressContinueConfig;" &&
                                    f.name == "event_type_list"
                            } == true
                        } == true
                    }
                }
                val helper = storeClass.methods.single { m ->
                    AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                        m.parameterTypes.map(CharSequence::toString) ==
                        listOf("J", "Ljava/lang/String;", "Lcom/ss/android/ugc/aweme/feed/model/Aweme;")
                }
                helper to lruPutIndex(helper)
            }
            val store = progressStoreAt(progress, putIndex) { classes[it] }
            assertTrue("${apk.name}: the store reads no cache", store.readCache(0).isNotBlank())
        }
    }

    @Test
    fun `the store is read off the put that ends the progress callback`() {
        val store = storeOf(v4623)
        assertEquals("LX/0LkP;->LIZLLL:LX/0jGz;", store.cache?.smali())
        assertEquals("LX/0jGz;->getValue()Ljava/lang/Object;", store.cacheCall.smali())
        assertEquals("invoke-interface", store.cacheCallInvoke)
        assertEquals("LX/0LkP;->LJ:LX/02aI;", store.lastRecord.smali())
        assertEquals("LX/0LkP;->LJFF:Ljava/lang/String;", store.lastAid.smali())
    }

    @Test
    fun `the names follow the build rather than being written down`() {
        // 46.8.3, where every one of the three classes has another name and LX/0Lze; is a
        // class with no fields at all.
        val store = storeOf(v4683)
        assertEquals("LX/0ZxK;->LIZLLL:LX/01LL;", store.cache?.smali())
        assertEquals("LX/01LL;->getValue()Ljava/lang/Object;", store.cacheCall.smali())
        assertEquals("LX/0ZxK;->LJ:LX/0Hbl;", store.lastRecord.smali())
        assertEquals("LX/0ZxK;->LJFF:Ljava/lang/String;", store.lastAid.smali())
    }

    @Test
    fun `48_0_3's accessor on the holder stands in for the Lazy`() {
        // 48.0.3 reads the cache through LX/0CH1;->LJFF()Landroid/util/LruCache;, which picks
        // between the Lazy and an eager static itself, so the host names no Lazy.
        val build = v4803
        val store = storeOf(build, progress(build, accessor = true))
        assertEquals(null, store.cache)
        assertEquals("LX/0AMT;->LJFF()Landroid/util/LruCache;", store.cacheCall.smali())
        assertEquals("invoke-static", store.cacheCallInvoke)
        assertEquals("LX/0AMT;->LJ:LX/0jIY;", store.lastRecord.smali())
        assertEquals("LX/0AMT;->LJFF:Ljava/lang/String;", store.lastAid.smali())
        assertEquals(
            listOf("invoke-static {}, LX/0AMT;->LJFF()Landroid/util/LruCache;", "move-result-object v0"),
            store.readCache(0).lines(),
        )
    }

    @Test
    fun `the Lazy shape reads the cache the way the host does`() {
        assertEquals(
            listOf(
                "sget-object v0, LX/0LkP;->LIZLLL:LX/0jGz;",
                "invoke-interface {v0}, LX/0jGz;->getValue()Ljava/lang/Object;",
                "move-result-object v0",
                "check-cast v0, Landroid/util/LruCache;",
            ),
            storeOf(v4623).readCache(0).lines(),
        )
    }

    @Test
    fun `a static call that answers something other than the cache is refused`() {
        val build = v4803
        val progress = progress(build, accessor = true, accessorReturn = "Ljava/lang/Object;")
        assertRefused("is cast to Ljava/lang/Object;") { storeOf(build, progress) }
    }

    @Test
    fun `a stored value that is not the store's own static is refused`() {
        val build = v4623
        val progress = progress(build, recordSource = "LX/Elsewhere;->LJ:${build.record}")
        assertRefused("is not read out of a static of ${build.holder}") { storeOf(build, progress) }
    }

    @Test
    fun `a reader that writes two strings beside the record is refused`() {
        val build = v4623
        val reader = reader(build, extra = "sput-object v1, ${build.holder}->LJII:Ljava/lang/String;")
        assertRefused("write one String static beside the record, found 2") {
            storeOf(build, holder = holder(build, reader))
        }
    }

    @Test
    fun `a cache that is not an LruCache is refused`() {
        val build = v4623
        val progress = progress(build, cacheType = "Ljava/util/HashMap;")
        assertRefused("is cast to Ljava/util/HashMap;, not LruCache") { storeOf(build, progress) }
    }

    private fun storeOf(
        build: Build,
        progress: MutableMethod = progress(build),
        holder: ClassDef = holder(build, reader(build)),
    ): ProgressStore {
        val instructions = progress.implementation!!.instructions.toList()
        val putIndex = instructions.indexOfLast { it.getReference<MethodReference>()?.name == "put" }
        return progressStoreAt(progress, putIndex) { type -> if (type == holder.type) holder else null }
    }

    /** The tail of onPlayProgressChange on both builds, from the record being made to its put. */
    private fun progress(
        build: Build,
        recordSource: String = "${build.holder}->LJ:${build.record}",
        cacheType: String = "Landroid/util/LruCache;",
        accessor: Boolean = false,
        accessorReturn: String = "Landroid/util/LruCache;",
    ) = MutableMethod(
        ImmutableMethod(
            PLAYER_CONTROLLER,
            "onPlayProgressChange",
            listOf("Ljava/lang/String;", "J", "J").map { ImmutableMethodParameter(it, null, null) },
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(37, emptyList(), null, null),
        ),
    ).apply {
        addInstructions(
            """
                new-instance v14, ${build.record}
                const-wide/16 v0, 0x0
                const-wide/16 v5, 0x0
                invoke-direct {v14, v0, v1, v5, v6}, ${build.record}-><init>(JJ)V
                sput-object v14, ${build.holder}->LJ:${build.record}
                ${if (accessor) cacheAccessor(build, accessorReturn) else cacheLazy(build, cacheType)}
                invoke-virtual {v3}, Lcom/ss/android/ugc/aweme/feed/model/Aweme;->getAid()Ljava/lang/String;
                move-result-object v6
                sget-object v5, $recordSource
                invoke-virtual {v14, v6, v5}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                return-void
            """,
        )
    }

    /** The host's read of the cache before 48.0.3: the holder's Lazy, then a cast. */
    private fun cacheLazy(build: Build, cacheType: String) = """
        sget-object v5, ${build.holder}->LIZLLL:${build.lazy}
        invoke-interface {v5}, ${build.lazy}->getValue()Ljava/lang/Object;
        move-result-object v14
        check-cast v14, $cacheType
    """

    /** 48.3.3's read: the holder's accessor, with a cast only when it answers something wider. */
    private fun cacheAccessor(build: Build, returnType: String) = """
        invoke-static {}, ${build.holder}->LJFF()$returnType
        move-result-object v14
    """ + if (returnType == "Landroid/util/LruCache;") "" else "check-cast v14, $returnType"

    /** The holder's reader: the last record when the aid matches, else the cache's, remembered. */
    private fun reader(build: Build, extra: String = "") = MutableMethod(
        ImmutableMethod(
            build.holder,
            "LIZ",
            listOf(ImmutableMethodParameter("Ljava/lang/String;", null, null)),
            build.record,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(2, emptyList(), null, null),
        ),
    ).apply {
        addInstructions(
            """
                sget-object v0, ${build.holder}->LIZLLL:${build.lazy}
                invoke-interface {v0}, ${build.lazy}->getValue()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Landroid/util/LruCache;
                invoke-virtual {v0, v1}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, ${build.record}
                sput-object v0, ${build.holder}->LJ:${build.record}
                sput-object v1, ${build.holder}->LJFF:Ljava/lang/String;
                $extra
                return-object v0
            """,
        )
    }

    /** A second static on the holder that writes a String of its own, and is not the reader. */
    private fun pauser(build: Build) = MutableMethod(
        ImmutableMethod(
            build.holder,
            "LIZIZ",
            listOf(ImmutableMethodParameter("Ljava/lang/String;", null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(1, emptyList(), null, null),
        ),
    ).apply {
        addInstructions(
            """
                sput-object v0, ${build.holder}->LJIIIIZZ:Ljava/lang/String;
                return-void
            """,
        )
    }

    private fun holder(build: Build, reader: MutableMethod): ClassDef = ImmutableClassDef(
        build.holder,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        "Ljava/lang/Object;",
        null,
        null,
        null,
        null,
        listOf(reader, pauser(build)),
    )

    private fun assertRefused(expected: String, block: () -> Unit) {
        try {
            block()
            fail("expected a refusal naming \"$expected\"")
        } catch (refused: PatchException) {
            assertTrue(refused.message.orEmpty(), refused.message.orEmpty().contains(expected))
        }
    }

    private companion object {
        const val PLAYER_CONTROLLER = "Lcom/ss/android/ugc/aweme/feed/controller/PlayerController;"
    }
}
