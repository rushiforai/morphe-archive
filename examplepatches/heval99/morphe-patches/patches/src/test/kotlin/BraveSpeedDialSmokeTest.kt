import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val SD_EXT = "Lapp/template/extension/brave/"
private const val SD_SPEED_DIAL = "Lapp/template/extension/brave/SpeedDial;"
private const val SD_HOST = "Lapp/template/extension/brave/SpeedDialHost;"
private const val SD_NTP = "Lorg/chromium/chrome/browser/ntp/BraveNewTabPageLayout;"
private const val SD_BRIDGE = "Lorg/chromium/chrome/browser/bookmarks/BookmarkBridge;"
private const val SD_MODEL = "Lorg/chromium/chrome/browser/bookmarks/BookmarkModel;"
private const val SD_ID = "Lorg/chromium/components/bookmarks/BookmarkId;"
private const val SD_ITEM = "Lorg/chromium/components/bookmarks/BookmarkItem;"
private const val SD_PROFILE = "Lorg/chromium/chrome/browser/profiles/Profile;"
private const val SD_GURL = "Lorg/chromium/url/GURL;"
private const val SD_CALLBACK = "Lorg/chromium/components/favicon/LargeIconBridge\$LargeIconCallback;"

class BraveSpeedDialSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference
    private fun Instruction.methodRef() = ref() as? MethodReference
    private fun Instruction.fieldRef() = ref() as? FieldReference
    private fun Method.params() = parameterTypes.map(CharSequence::toString)
    private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)
    private fun MethodReference.key() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    @Test
    fun `speed dial hooks the NTP and fills every bridge`() {
        val root = repoRoot()
        // MORPHE_BRAVE_APK: run against another 1.101.66 build too (the Play/Mono build is a separate R8 run).
        val apk = System.getenv("MORPHE_BRAVE_APK")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(root, "apks/brave/base.apk")
        assumeTrue(apk.exists(), "skipping: Brave APK not present at ${apk.path}")

        val classes: List<ClassDef> = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.brave.browser",
            version = "1.101.67",
            patchNames = setOf("Bookmark speed dial"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }

        // 0. The extension classes were merged into the emitted dex.
        listOf(
            "SpeedDial;", "SpeedDial\$Grid;", "SpeedDial\$Wrapper;", "SpeedDialHost;", "SpeedDialLogic;", "SpeedDialLogic\$FolderPath;",
            "SpeedDialDrawables\$Letter;", "SpeedDialDrawables\$Folder;", "TabBridge;",
        ).forEach { assertTrue(byType.containsKey(SD_EXT + it), "extension class $it is in the dex") }

        // 1. NTP: before the inflated Most Visited view is stored into the layout, the layout (p0) and that view
        //    go to SpeedDial.wrapTiles, and the layout field stores what it returns (the wrapper holding the tiles
        //    and the grid; Brave's NTP adapter shows that field's view as a RecyclerView item).
        val inflate = byType.getValue(SD_NTP).methods.single { it.name == "onFinishInflate" && it.params().isEmpty() }
        val insns = inflate.instructions()
        val stubCall = insns.indices.single {
            val ref = insns[it].methodRef()
            ref != null && ref.definingClass == "Landroid/view/ViewStub;" && ref.name == "inflate"
        }
        val viewRegister = (insns[stubCall + 1] as OneRegisterInstruction).registerA
        val store = (stubCall + 2 until insns.size).first {
            insns[it].opcode == Opcode.IPUT_OBJECT && insns[it].fieldRef()?.definingClass == SD_NTP &&
                (insns[it] as TwoRegisterInstruction).registerA == viewRegister
        }
        val hook = insns[store - 3]
        val hookRef = hook.methodRef()
        assertEquals(Opcode.INVOKE_STATIC, hook.opcode)
        assertEquals(
            "$SD_SPEED_DIAL->wrapTiles(Landroid/view/ViewGroup;Landroid/view/View;)Landroid/view/View;",
            hookRef?.key(),
        )
        val thisRegister = inflate.implementation!!.registerCount - 1
        assertEquals(thisRegister, (hook as FiveRegisterInstruction).registerC, "the layout (p0) goes first")
        assertEquals(viewRegister, hook.registerD, "the inflated tiles view goes second")
        val result = insns[store - 2]
        assertEquals(Opcode.MOVE_RESULT_OBJECT, result.opcode, "the wrapper is not kept")
        assertEquals(viewRegister, (result as OneRegisterInstruction).registerA, "the wrapper does not replace the view")
        val cast = insns[store - 1]
        assertEquals(Opcode.CHECK_CAST, cast.opcode)
        assertEquals(viewRegister, (cast as OneRegisterInstruction).registerA)
        assertEquals(insns[store].fieldRef()!!.type, ((cast as ReferenceInstruction).reference as TypeReference).type,
            "the wrapper is cast to the field's type")
        assertTrue(insns[store].fieldRef()!!.type in setOf("Landroid/view/ViewGroup;", "Landroid/view/View;"),
            "the tiles field must be able to hold the LinearLayout wrapper")
        assertEquals(1, insns.count { it.methodRef()?.definingClass == SD_SPEED_DIAL }, "one hook in onFinishInflate")

        // 1b. #201: Brave's adapter binds a black card onto the item view (setBackgroundResource) and
        //     onFinishInflate clears its padding; the wrapper hands both to the tiles row, so the card does not
        //     span the grid. wrapTiles builds that wrapper.
        val wrapperType = "${SD_EXT}SpeedDial\$Wrapper;"
        val wrapper = byType.getValue(wrapperType)
        assertEquals("Landroid/widget/LinearLayout;", wrapper.superclass)
        // Each override forwards to the same View call on the tiles row (invoke-virtual on View).
        listOf(
            Triple("setBackgroundDrawable", listOf("Landroid/graphics/drawable/Drawable;"), "setBackground"),
            Triple("setBackgroundResource", listOf("I"), "setBackgroundResource"),
            Triple("setPadding", listOf("I", "I", "I", "I"), "setPadding"),
        ).forEach { (name, params, forward) ->
            val override = wrapper.methods.singleOrNull { it.name == name && it.params() == params && it.implementation != null }
            assertTrue(override != null, "the wrapper does not override $name")
            assertTrue(
                override!!.instructions().any {
                    it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()?.let { r ->
                        r.definingClass == "Landroid/view/View;" && r.name == forward
                    } == true
                },
                "$name does not forward to the tiles row's View.$forward",
            )
        }
        val wrapTiles = byType.getValue(SD_SPEED_DIAL).methods.single { it.name == "wrapTiles" }
        val wrapInsns = wrapTiles.instructions()
        assertTrue(
            wrapInsns.any {
                it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == wrapperType
            },
            "wrapTiles does not build the wrapper",
        )
        assertTrue(
            wrapInsns.any { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.let { f -> f.definingClass == wrapperType && f.name == "tiles" } == true },
            "wrapTiles does not hand the tiles row to the wrapper",
        )
        assertTrue(
            wrapInsns.none { it.methodRef()?.name?.startsWith("setBackground") == true },
            "wrapTiles still moves a background (the card would span the grid again)",
        )

        // 1c. "Show top sites": both NTP reads of the setting (setup runnable, pref listener; found by their strings
        //     as the patch does) are followed by `const/16 <result>, 1`, so the Most Visited item always stays; the
        //     wrapper follows the real setting for the tiles row's holder.
        fun Method.strings() = instructions().mapNotNull { (it.ref() as? StringReference)?.string }.toSet()
        val topSitesReads = classes.flatMap { c ->
            c.methods.filter { m ->
                m.implementation != null && "show_top_sites" in m.strings() && "show_brave_stats" in m.strings() &&
                    ("recyclerview_visible_position_" in m.strings() || "kNewTabPageShowToday" in m.strings())
            }
        }
        assertEquals(2, topSitesReads.size, "expected the NTP setup and pref-listener reads: ${topSitesReads.map { it.name }}")
        for (m in topSitesReads) {
            val code = m.instructions()
            val key = code.indexOfFirst { (it.ref() as? StringReference)?.string == "show_top_sites" }
            val read = (key + 1 until code.size).first {
                code[it].methodRef()?.let { r -> r.definingClass == "Lorg/chromium/base/shared_preferences/SharedPreferencesManager;" && r.name == "readBoolean" } == true
            }
            assertEquals(Opcode.MOVE_RESULT, code[read + 1].opcode, "${m.definingClass}->${m.name}: no move-result after the read")
            val register = (code[read + 1] as OneRegisterInstruction).registerA
            val forced = code[read + 2]
            assertEquals(Opcode.CONST_16, forced.opcode, "${m.definingClass}->${m.name}: show_top_sites is not forced")
            assertEquals(register, (forced as OneRegisterInstruction).registerA)
            assertEquals(1L, (forced as com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction).wideLiteral)
        }
        assertTrue(wrapper.methods.any { it.name == "onSharedPreferenceChanged" && it.implementation != null },
            "the wrapper does not follow the real show_top_sites setting")
        assertTrue(wrapper.fields.any { it.name == "topSites" }, "the wrapper has no tiles-row holder")

        // 2. Bridges: each stub now reaches the member the patch resolved, found here the same way.
        val host = byType.getValue(SD_HOST)
        fun stub(name: String) = host.methods.single { it.name == name }.instructions()
        fun calls(name: String) = stub(name).mapNotNull { it.methodRef()?.key() }
        fun reads(name: String) = stub(name).mapNotNull { it.fieldRef() }

        val ntp = byType.getValue(SD_NTP)
        val profileField = ntp.fields.single { it.type == SD_PROFILE && !AccessFlags.STATIC.isSet(it.accessFlags) }
        val tabField = ntp.fields.single { it.type == "Lorg/chromium/chrome/browser/tab/TabImpl;" && !AccessFlags.STATIC.isSet(it.accessFlags) }
        assertEquals(listOf(profileField.name), reads("profile").map { it.name })
        assertEquals(listOf(tabField.name), reads("tab").map { it.name })

        val forProfile = byType.getValue(SD_MODEL).methods.single {
            it.isStatic() && it.returnType == SD_MODEL && it.params() == listOf(SD_PROFILE)
        }
        assertEquals(listOf(forProfile.key()), calls("bookmarkModel"))

        val bridge = byType.getValue(SD_BRIDGE)
        fun bridgeMethod(returnType: String, params: List<String>) =
            bridge.methods.single { !it.isStatic() && it.returnType == returnType && it.params() == params }
        assertEquals(listOf(bridgeMethod(SD_ITEM, listOf(SD_ID)).key()), calls("item"))
        assertEquals(listOf(bridgeMethod("Ljava/util/ArrayList;", listOf(SD_ID)).key()), calls("children"))
        assertEquals(listOf(bridgeMethod("V", listOf(SD_ID)).key()), calls("delete"))
        assertEquals(listOf(bridgeMethod("V", listOf("Ljava/lang/Runnable;")).key()), calls("runAfterLoaded"))

        // The Mobile getters: the 6th and 7th BookmarkId getter the folder classifier calls.
        val utils = classes.single { c ->
            c.methods.any { m ->
                m.returnType == SD_ID && m.params().size == 8 && m.instructions().any {
                    (it.ref() as? StringReference)?.string == "Bookmarks.AddBookmarkType"
                } && m.instructions().any { (it.ref() as? StringReference)?.string == "enhanced_bookmark_last_used_parent_folder" }
            }
        }
        val classifier = utils.methods.single {
            it.isStatic() && it.returnType == "I" && it.params() == listOf(SD_MODEL, SD_ID)
        }
        val getters = classifier.instructions().mapNotNull { insn ->
            insn.methodRef()?.takeIf { insn.opcode == Opcode.INVOKE_VIRTUAL && it.returnType == SD_ID && it.parameterTypes.isEmpty() }
        }
        assertEquals(7, getters.size)
        assertEquals(listOf(getters[5].key()), calls("mobileFolder"))
        assertEquals(listOf(getters[6].key()), calls("accountMobileFolder"))
        // Desktop-synced folders shown at the top level: Bookmarks bar [0] (account [1] as fallback), Other [2].
        assertEquals(listOf(getters[0].key()), calls("desktopFolder"))
        assertEquals(listOf(getters[1].key()), calls("accountDesktopFolder"))
        assertEquals(listOf(getters[2].key()), calls("otherFolder"))

        // BookmarkItem fields: title (String), url (GURL), isFolder (the first boolean createBookmarkItem stores).
        val item = byType.getValue(SD_ITEM)
        assertEquals(listOf(item.fields.single { it.type == "Ljava/lang/String;" }.name), reads("itemTitle").map { it.name })
        assertEquals(listOf(item.fields.single { it.type == SD_GURL }.name), reads("itemUrl").map { it.name })
        val create = bridge.methods.single { it.name == "createBookmarkItem" }
        val firstBooleanStore = create.instructions().first {
            it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.definingClass == SD_ITEM
        }.fieldRef()!!
        assertEquals(listOf(firstBooleanStore.name), reads("itemIsFolder").map { it.name })
        assertEquals(Opcode.IGET_BOOLEAN, stub("itemIsFolder").first { it.fieldRef() != null }.opcode)

        val gurl = byType.getValue(SD_GURL)
        assertEquals(listOf(gurl.fields.single { it.type == "Ljava/lang/String;" }.name), reads("gurlSpec").map { it.name })

        // Favicons: the renamed LargeIconBridge, its (BrowserContextHandle) constructor and getLargeIconForUrl.
        val largeIcon = classes.flatMap { it.methods }.single {
            it.returnType == "Z" && it.params() == listOf(SD_GURL, "I", "I", SD_CALLBACK)
        }
        val newBridge = stub("newLargeIconBridge")
        assertEquals(largeIcon.definingClass, ((newBridge[0].ref()) as TypeReference).type)
        assertEquals(
            listOf("${largeIcon.definingClass}-><init>(Lorg/chromium/content_public/browser/BrowserContextHandle;)V"),
            calls("newLargeIconBridge"),
        )
        assertEquals(listOf(largeIcon.key()), calls("largeIcon"))

        // No stub kept its placeholder body.
        host.methods.filter { it.name != "<init>" }.forEach { m ->
            val body = m.instructions()
            assertTrue(
                body.any { it.methodRef() != null || it.fieldRef() != null },
                "${m.name} was not filled",
            )
        }
    }
}
