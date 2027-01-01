/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.downloads

import app.morphe.Fixtures
import app.morphe.patches.pinedrama.interaction.engagement.ProfileGridHolderBindFingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The grid picker (#27) hooks the profile grid cell holder's bind, and a Favorites collection
 * folder's, at their tops, reading the holder's itemView. Held to each declared build: the bind the count hook resolves takes the
 * picker's shape checks, its holder reaches RecyclerView.ViewHolder, and that class names the
 * itemView field the injected iget reads. And the checks refuse what would crash: a method
 * without the post first, or a holder that isn't a ViewHolder. A drama's two episode lists, its
 * detail page and the list form of its Episodes sheet, take the same hook with the row they bind,
 * and the members the paid lock reads are the ones PineDrama's own lock check reads.
 */
class GridPickHookFixturesTest {
    private val awemeType = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"

    @Test
    fun `the grid holder bind takes the picker hook on every declared build`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .associateBy { it.type }
            val binds = classes.values.flatMap { cls ->
                cls.methods.filter { ProfileGridHolderBindFingerprint.takes(it, cls) }
            }
            assertEquals("$version: grid holder binds", 1, binds.size)
            val bind = binds.single()
            assertNull("$version: ${bind.definingClass}->${bind.name}",
                bind.gridPickProblem { classes[it]?.superclass })

            // PineDrama's own code reads the same field off the same holder, so it is there to read.
            val holder = classes.getValue(VIEW_HOLDER)
            assertNotNull("$version: ViewHolder has no itemView field",
                holder.fields.singleOrNull { it.name == "itemView" && it.type == "Landroid/view/View;" })
            val reads = classes.getValue(bind.definingClass).methods.flatMap { method ->
                method.implementation?.instructions?.toList().orEmpty().mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? FieldReference)
                        ?.takeIf { field -> field.definingClass == VIEW_HOLDER && field.name == "itemView" }
                }
            }
            assertEquals("$version: the holder never reads itemView itself", true, reads.isNotEmpty())
        }
    }

    @Test
    fun `the collection folder holder bind reads a post the adapter set just before calling it`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .associateBy { it.type }
            val binds = classes.values.flatMap { cls ->
                cls.methods.filter { CollectionGridHolderBindFingerprint.takes(it, cls) }
            }
            assertEquals("$version: collection folder holder binds", 1, binds.size)
            val bind = binds.single()
            assertNull("$version: ${bind.definingClass}->${bind.name}",
                bind.gridPickFieldProblem { classes[it]?.superclass })
            val post = bind.boundPostField()!!

            // The hook hands over what the field holds when the bind starts, so somewhere the
            // field is set and the bind called straight after, on the same holder.
            val setThenBound = classes.values.flatMap { it.methods }.any { method ->
                val instructions = method.implementation?.instructions?.toList().orEmpty()
                instructions.zipWithNext().any { (set, call) ->
                    val field = ((set as? ReferenceInstruction)?.reference as? FieldReference)
                    val called = ((call as? ReferenceInstruction)?.reference as? MethodReference)
                    set.opcode == Opcode.IPUT_OBJECT && field != null && field.name == post.name &&
                        field.definingClass == post.definingClass &&
                        called != null && called.definingClass == bind.definingClass && called.name == bind.name &&
                        (set as TwoRegisterInstruction).registerB ==
                        ((call as? FiveRegisterInstruction)?.registerC ?: (call as? RegisterRangeInstruction)?.startRegister)
                }
            }
            assertEquals("$version: nothing sets ${post.name} and then calls ${bind.name}", true, setThenBound)

            // A method of the same holder that doesn't open by reading the post is refused.
            val constructor = classes.getValue(bind.definingClass).methods.first { it.name == "<init>" }
            assertEquals("$version", "the grid holder's bind doesn't read the cell's post first",
                constructor.gridPickFieldProblem { classes[it]?.superclass })
        }
    }

    @Test
    fun `the shape checks refuse a method without the post and a holder that isn't one`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .associateBy { it.type }
            val bind = classes.values.flatMap { cls ->
                cls.methods.filter { ProfileGridHolderBindFingerprint.takes(it, cls) }
            }.single()
            // A chain that never reaches ViewHolder.
            assertEquals("$version", "the grid holder isn't a RecyclerView.ViewHolder",
                bind.gridPickProblem { type -> if (type == bind.definingClass) "Ljava/lang/Object;" else null })
            // A method of the right class that isn't the bind: no post first.
            val other = classes.getValue(bind.definingClass).methods.first {
                it.implementation != null && it.parameterTypes.firstOrNull() != "Lcom/ss/android/ugc/aweme/feed/model/Aweme;" &&
                    it.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.STATIC.value == 0
            }
            assertEquals("$version", "the grid holder's bind doesn't take the cell's post first",
                other.gridPickProblem { classes[it]?.superclass })
        }
    }

    @Test
    fun `both drama episode row binds take the picker hook and reach a post on every declared build`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .associateBy { it.type }
            for (fingerprint in listOf(SeriesEpisodeRowBindFingerprint, EpisodePanelRowBindFingerprint)) {
                val binds = classes.values.flatMap { cls -> cls.methods.filter { fingerprint.takes(it, cls) } }
                assertEquals("$version: ${fingerprint.javaClass.simpleName} binds", 1, binds.size)
                val bind = binds.single()
                assertNull("$version: ${bind.definingClass}->${bind.name}",
                    bind.episodeRowPickProblem { classes[it]?.superclass })

                // The extension unwraps the row the bind gets: the parameter itself, or what the
                // cell casts it to first. One of them has to hold the post, directly or through
                // PineDrama's episode model.
                val cast = bind.implementation!!.instructions.firstOrNull { it.opcode == Opcode.CHECK_CAST }
                    ?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
                val rows = listOfNotNull(bind.parameterTypes.single().toString(), cast).mapNotNull { classes[it] }
                assertTrue("$version: ${bind.definingClass}'s row holds no post the picker can reach",
                    rows.any { row ->
                        row.fields.any { field ->
                            !AccessFlags.STATIC.isSet(field.accessFlags) && (field.type == awemeType ||
                                field.type == EPISODE_MODEL &&
                                classes[EPISODE_MODEL]?.fields?.any { it.name == "aweme" && it.type == awemeType } == true)
                        }
                    })
            }
        }
    }

    @Test
    fun `the mix number sheet bind takes the picker hook and its row leads to PineDrama's loaded posts`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .associateBy { it.type }
            val binds = classes.values.flatMap { cls ->
                cls.methods.filter { EpisodePanelNumberBindFingerprint.takes(it, cls) }
            }
            assertEquals("$version: number sheet binds", 1, binds.size)
            val bind = binds.single()
            assertNull("$version: ${bind.definingClass}->${bind.name}",
                bind.episodeRowPickProblem { classes[it]?.superclass })

            // The extension finds the id the way it reads it at run time: in the row the cell casts
            // to, a field holding a model with exactly one String (the id) beside an int (the number).
            val cast = bind.implementation!!.instructions.first { it.opcode == Opcode.CHECK_CAST }
            val row = classes.getValue(((cast as ReferenceInstruction).reference as TypeReference).type)
            val models = row.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.mapNotNull { classes[it.type] }
                .filter { model ->
                    val own = model.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
                    own.count { it.type == "Ljava/lang/String;" } == 1 && own.any { it.type == "I" }
                }
            assertEquals("$version: ${row.type}'s number-and-id models", 1, models.size)

            // The lookup: AwemeService, built by a public no-argument constructor, with a public
            // getAwemeById(String) answering an Aweme.
            val service = classes.getValue("Lcom/ss/android/ugc/aweme/awemeservice/AwemeService;")
            assertNotNull("$version: AwemeService has no public no-argument constructor",
                service.methods.singleOrNull {
                    it.name == "<init>" && it.parameterTypes.isEmpty() && AccessFlags.PUBLIC.isSet(it.accessFlags)
                })
            assertNotNull("$version: AwemeService has no public getAwemeById(String)",
                service.methods.singleOrNull {
                    it.name == "getAwemeById" && it.returnType == awemeType && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
                })
        }
    }

    @Test
    fun `the numbered episode grid bind takes the picker hook and the picker can fetch its episodes`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .associateBy { it.type }
            val binds = classes.values.flatMap { cls ->
                cls.methods.filter { SeriesEpisodeGridBindFingerprint.takes(it, cls) }
            }
            assertEquals("$version: numbered grid binds", 1, binds.size)
            val bind = binds.single()
            assertNull("$version: ${bind.definingClass}->${bind.name}",
                bind.episodeRowPickProblem { classes[it]?.superclass })

            // The row holds PineDrama's episode entry, whose id and paid flags the picker reads by name.
            val row = classes.getValue(bind.parameterTypes.single().toString())
            assertTrue("$version: ${row.type} holds no episode entry",
                row.fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == EPISODE_ENTRY })
            val flags = listOf("isPaid", "hasPurchased", "isIntro", "isLimitedFree")
            val entry = classes.getValue(EPISODE_ENTRY)
            assertNotNull("$version: no vid", entry.fields.singleOrNull { it.name == "vid" && it.type == "Ljava/lang/String;" })
            flags.forEach { name ->
                assertNotNull("$version: no $name", entry.fields.singleOrNull { it.name == name && it.type == "Z" })
            }
            // PineDrama's own lock for those episodes reads the same four flags.
            val listCell = classes.getValue(SERIES_EPISODE_GRID_CELL.replace("SquareItemCell", "SquareListCell"))
            assertTrue("$version: no SeriesPanelSquareListCell method reads ${flags.sorted()}",
                listCell.methods.any { method ->
                    val read = method.implementation?.instructions?.toList().orEmpty().mapNotNull {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name
                            ?: ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name
                    }.toSet()
                    read.containsAll(flags)
                })

            // The fetch: one instance String-to-Aweme method on DetailApiProxyImpl, built by a
            // public no-argument constructor, reaching the single-video detail request.
            val proxy = classes.getValue("Lcom/ss/android/ugc/aweme/detail/api/DetailApiProxyImpl;")
            assertNotNull("$version: DetailApiProxyImpl has no public no-argument constructor",
                proxy.methods.singleOrNull {
                    it.name == "<init>" && it.parameterTypes.isEmpty() && AccessFlags.PUBLIC.isSet(it.accessFlags)
                })
            val fetches = proxy.methods.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == awemeType &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }
            assertEquals("$version: DetailApiProxyImpl String-to-Aweme methods", 1, fetches.size)
            val calls = fetches.single().implementation!!.instructions.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass
            }
            assertTrue("$version: the fetch doesn't call DetailApi",
                "Lcom/ss/android/ugc/aweme/detail/api/DetailApi;" in calls)
            val detailApi = classes.getValue("Lcom/ss/android/ugc/aweme/detail/api/DetailApi;")
            assertTrue("$version: DetailApi doesn't load /aweme/v1/aweme/detail/",
                detailApi.methods.any { method ->
                    method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)
                            ?.string == "/aweme/v1/aweme/detail/"
                    } == true
                })
        }
    }

    @Test
    fun `the paid lock reads what PineDrama's own lock check reads on every declared build`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .associateBy { it.type }
            val aweme = classes.getValue(awemeType)
            assertNotNull("$version: Aweme has no isPaidContent()Z",
                aweme.methods.singleOrNull { it.name == "isPaidContent" && it.parameterTypes.isEmpty() && it.returnType == "Z" })
            val details = aweme.methods.single { it.name == "getMPaidContentInfo" && it.parameterTypes.isEmpty() }.returnType
            val getters = listOf("isVideoPurchased", "isPaidCollectionIntro", "isLimitedFreeShortDrama")
            getters.forEach { name ->
                assertNotNull("$version: $details has no $name()Z",
                    classes.getValue(details).methods.singleOrNull {
                        it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z"
                    })
            }
            // PineDrama's own check, which the episode lists draw their lock from, still decides
            // the lock from the same members.
            val check = classes.values.flatMap { it.methods }.single {
                it.name == "isPaidContentLockVideo" && it.definingClass.endsWith("/PaidContentFeedService;")
            }
            val read = check.implementation!!.instructions.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name
            }.toSet() + check.implementation!!.instructions.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name
            }
            assertTrue("$version: PineDrama's lock check reads ${read.sorted()}",
                read.containsAll(getters + listOf("getMPaidContentInfo", "isPaidContent")))
        }
    }
}
