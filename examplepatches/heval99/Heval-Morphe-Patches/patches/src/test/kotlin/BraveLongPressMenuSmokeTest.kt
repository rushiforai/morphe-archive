import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val MENU = "Lapp/template/extension/brave/LongPressMenu;"
private const val CHOICES = "Lapp/template/extension/brave/LongPressMenuChoices;"
private const val HELPER = "Lorg/chromium/chrome/browser/contextmenu/ContextMenuHelper;"
private const val MODEL = "Lorg/chromium/ui/modelutil/PropertyModel;"
private const val LIST = "Ljava/util/List;"
private const val ACTIVITY = "Landroid/app/Activity;"

/** Entries of the stock menu that have no choice, on purpose: rare ones, and parts of other entries. */
private val NOT_OFFERED = setOf(
    "open_in_browser_id", "open_in_chrome", "show_interest_in_element", "direct_share_link", "direct_share_image",
    "load_original_image", "copy", "share_highlight", "remove_highlight", "learn_more",
)

private val OFFERED = setOf(
    "open_in_new_chrome_tab", "open_in_chrome_incognito_tab", "open_in_new_tab", "open_in_new_tab_in_group",
    "open_in_incognito_tab", "open_in_incognito_window", "open_in_other_window", "open_in_new_window",
    "open_in_ephemeral_tab", "copy_link_address", "copy_link_text", "copy_clean_link", "save_link_as", "share_link",
    "read_later", "save_image", "open_image", "open_image_in_new_tab", "open_image_in_ephemeral_tab", "copy_image",
    "search_by_image", "search_image_with_google_lens", "shop_image_with_google_lens", "share_image", "call",
    "send_message", "add_to_contacts", "save_video", "picture_in_picture", "save_page", "share_page", "print_page",
    "search_tab_with_google_lens", "back", "forward", "reload", "view_page_source", "inspect_element",
    "copy_video_frame", "download_video_frame", "open_in_reading_mode", "send_tab_to_self", "translate",
    "create_qr_code", "ask_gemini", "ask_gemini_image", "ask_google_about_page", "ask_google_about_image",
)

/** "Choose long-press menu entries", together with "Fullscreen mode": both add a row to the page menu. */
class BraveLongPressMenuSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `the long-press menu goes through the user's choice`() {
        val root = repoRoot()
        val apk = System.getenv("MORPHE_BRAVE_APK")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(root, "apks/brave/base.apk")
        assumeTrue(apk.exists(), "skipping: Brave APK not present at ${apk.path}")

        assertEquals(false, app.template.patches.brave.menu.longPressMenuPatch.default, "Manager default")
        var patchedApk: File? = null
        val classes: List<ClassDef> = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.brave.browser",
            version = "1.101.68",
            patchNames = setOf("Choose long-press menu entries", "Fullscreen mode"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { patchedApk = File(workDir, "kept.apk").also { copy -> it.copyTo(copy, overwrite = true) } },
        )
        val byType = classes.associateBy { it.type }
        val host = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }

        // ── 1. The groups are filtered between Brave's request and its check for an empty list ──
        val show = byType.getValue(HELPER).methods.single { it.name == "showContextMenu" }
        val stock = stockOf(show).instructions()
        val asked = stock.indices.single {
            stock[it].opcode == Opcode.INVOKE_INTERFACE && stock[it].methodRef()?.let { ref -> ref.returnType == LIST && ref.params().isEmpty() } == true
        }
        val groups = stock[asked + 1].registerOf()
        val cast = stock.take(asked).indexOfLast { it.opcode == Opcode.CHECK_CAST && it.typeRef() == ACTIVITY }
        val activity = stock[cast].registerOf()
        assertTrue(stock.subList(cast + 1, asked + 2).none { it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA == activity }, "v$activity is no longer the activity")
        assertInserted(
            "context menu",
            show,
            mapOf(asked + 2 to listOf("invoke-static[$groups, $activity] $MENU->filter($LIST$ACTIVITY)$LIST", "move-result-object v$groups")),
            takesJumps = false,
        )

        // ── 2. The menu id is read with the key and types the populator writes it with ──────────
        val menuInterface = stock[asked].methodRef()!!.definingClass
        val makeModel = host.flatMap { it.methods }.single { it.returnType == MODEL && it.params() == listOf("I", "Ljava/lang/CharSequence;", "Z") }
        val populator = byType.getValue(makeModel.definingClass)
        assertTrue(menuInterface in populator.interfaces, "${populator.type} does not make this menu")
        val model = makeModel.instructions()
        val boxed = model.indices.single { model[it].code().startsWith("invoke-static[${makeModel.implementation!!.registerCount - 3}] Ljava/lang/Integer;->valueOf(I)") }
        val put = model.drop(boxed).first { it.methodRef()?.name == "put" } as FiveRegisterInstruction
        assertEquals(model[boxed + 1].registerOf(), put.registerE, "the menu id is the value")
        val key = model.take(boxed).last { it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA == put.registerD }.fieldRef()!!
        // Brave's own code reads the menu id the same way when an entry is tapped.
        val reads = host.flatMap { it.methods }.flatMap { m ->
            val code = m.instructions()
            code.indices.filter { code[it].opcode == Opcode.SGET_OBJECT && code[it].fieldRef() == key }
                .mapNotNull { at -> code.getOrNull(at + 1)?.methodRef()?.takeIf { it.definingClass == MODEL && it.returnType == "I" } }
        }.toSet()
        val getter = reads.single()
        val menuId = byType.getValue(MENU).methods.single { it.name == "menuId" }
        val entry = menuId.instructions().first().typeRef()!!
        val field = byType.getValue(entry).fields.single { it.type == MODEL }
        assertTrue(menuId.isStatic() && menuId.params().size == 2)
        val p0 = menuId.implementation!!.registerCount - 2
        assertEquals(
            listOf(
                "check-cast v$p0 $entry",
                "iget-object v$p0 v$p0 $entry->${field.name}:$MODEL",
                "sget-object v${p0 + 1} $key",
                "invoke-virtual[$p0, ${p0 + 1}] $getter",
                "move-result v$p0",
                "return v$p0",
            ),
            menuId.code().take(6),
            "reading the menu id",
        )
        // The list and submenu entries the populator makes are of that type.
        val built = stockOf(populator.methods.single { it.returnType == LIST && it.params().isEmpty() }).instructions()
        assertTrue(built.mapNotNull { it.methodRef() }.any { it.definingClass == populator.type && it.returnType == entry }, "$entry is not in the menu")
        assertTrue(byType.getValue(MENU).methods.any { m -> m.name != "menuId" && m.instructions().any { it.methodRef()?.name == "menuId" } }, "nothing reads the menu id")

        // ── 3. A group is a plain list underneath, so entries can be taken out while reading it ─
        val shown = stock.drop(asked).first { it.opcode == Opcode.CHECK_CAST && it.typeRef() != ACTIVITY && generateSequence(it.typeRef()) { type -> byType[type]?.superclass }.any { type -> byType[type]?.methods?.any { m -> m.name == "iterator" } == true } }.typeRef()
        val iterator = generateSequence(shown) { byType[it]?.superclass }.mapNotNull { byType[it] }.flatMap { it.methods }.first { it.name == "iterator" && it.params().isEmpty() }
        assertTrue(iterator.instructions().any { it.methodRef()?.toString() == "Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;" }, "groups: ${iterator.definingClass}")

        // ── 4. Every menu entry is known here: offered, or left out on purpose ──────────────────
        val table = resourceTable(patchedApk ?: error("onPatchedApk was not called"))
        fun ids(names: Set<String>) = names.map { (table.getLocalResource("id", "contextmenu_$it") ?: error("id/contextmenu_$it is gone")).resourceId }.toSet()
        val known = ids(OFFERED + NOT_OFFERED)
        val lists = host.flatMap { c -> c.methods.filter { it.name == "<clinit>" } }.flatMap { m ->
            m.instructions().filterIsInstance<ArrayPayload>().map { payload -> payload.arrayElements.map { it.toInt() }.toSet() }
        }.filter { ids(setOf("copy_link_address")).single() in it }
        assertEquals(known, lists.single(), "the menu's entries changed: offer the new one, or add it to NOT_OFFERED")
        val texts = byType.getValue(CHOICES).methods.single { it.name == "<clinit>" }.strings().toSet()
        assertEquals(emptySet<String>(), OFFERED - texts, "entries without a choice")
        // "copy" and the like must not be offered under another name either.
        assertEquals(emptySet<String>(), NOT_OFFERED intersect texts)

        // ── 5. The page menu row and its tap, next to the other patch's ─────────────────────────
        val action = host.flatMap { it.methods }.single { m ->
            m.returnType == "Z" && m.params().let { it.size == 4 && it[0] == "I" && it[1] == "Z" && it[2] == "Landroid/os/Bundle;" } &&
                "org.chromium.chrome.browser.vpn.timer.TimerDialogFragment" in m.strings()
        }
        val code = action.instructions()
        val self = action.implementation!!.registerCount - 5
        val tap = code.indices.single { code[it].methodRef()?.definingClass == MENU }
        assertEquals("invoke-static[$self] $MENU->choose($ACTIVITY)V", code[tap].code())
        assertEquals(0x0b3a1003, (code[tap - 2] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(tap + 3, branchTargetOf(code, tap - 1), "another row's tap is taken")
        assertEquals(stockOf(action).code(), action.code().drop(12), "the rest of the taps is stock")
        val builder = host.flatMap { it.methods }.single { "add_to_playlist_button" in it.strings() && "customizable_brave_menu_item_id_" in it.strings() }
        assertEquals(1, builder.instructions().count { it.methodRef()?.toString() == "$MENU->titleId(Landroid/content/Context;)I" }, "the row's title")
        assertEquals(1, builder.instructions().count { it is NarrowLiteralInstruction && it.narrowLiteral == 0x0b3a1003 }, "the row's id")
        assertEquals("Long-press menu", table.getLocalResource("string", "heval_long_press_menu")!!.get().resValue.dataAsPoolString.get())
    }
}
