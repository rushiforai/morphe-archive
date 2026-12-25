package app.template.patches.pdb

import app.template.patches.pdb.soul.ProfileChatAnchors
import app.template.patches.pdb.soul.filterPresentClassTypes
import app.template.patches.pdb.soul.methodDescriptor
import app.template.patches.pdb.ui.BASE_ACTIVITY_TYPE
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Pins for the **2.143.0** re-anchor of the Pdb patch set.
 *
 * The compatibility and anchor-token tests are unconditional. The fixture tests
 * at the bottom prove the stable-signal resolution actually resolves against the
 * decoded 2.143.0 build — they are the ones that caught the drift, because they
 * read the APK rather than a session note. They skip when the decoded fixture is
 * not present (CI without the local Downloads tree).
 *
 * ### What drifted between 2.135.1 and 2.143.0 (verified against the fixture)
 *
 * | anchor | 2.135.1 | 2.143.0 | evidence |
 * |---|---|---|---|
 * | app-scoped base activity | `Lez0;` | `Ljd1;` (2.144.0: `Lje1;`) | `Lez0;` declares no `onCreate(Bundle)V` and has no subclass; 32 `pdb.app` activities extend `Ljd1;` (and 32 extend `Lje1;` in 2.144.0) |
 * | ⋮ menu row model | `Lcra;` | `Lqzb;` | `Lcra;` has no 8-arg `<init>`; `Lqzb;` has the only one |
 * | menu click dispatcher | `Lm9f;` | `Lo0;` | `Lm9f;` now has no `onClick(View)`; `Lze3;->onClick(View)` hands a `Ljava/util/List` + listener to its host |
 * | profile screen | `Lscf;` | `Lze3;` | `Lscf;` is now a `PixelCopy` callback class |
 * | chat icon resource | `0x7f0803a5` | `0x7f0803bd` | `public.xml`: `0x7f0803a5` is now `ic_link_new` |
 */
class PdbReanchorTest {

    // ------------------------------------------------------------------
    // Compatibility: 2.143.0 must be a declared target.
    // ------------------------------------------------------------------

    @Test
    fun `pdb compatibility declares 2_143_0`() {
        val target = PDB_COMPATIBILITY.targets.firstOrNull { it.version == "2.143.0" }
        assertTrue(
            "2.143.0 missing from PDB targets (${PDB_COMPATIBILITY.targets.map { it.version }})",
            target != null,
        )
        assertTrue(
            "versionCode 2785 missing from PDB 2.143.0 versionCodes (${target!!.versionCodes})",
            target.versionCodes.orEmpty().containsValue(2785),
        )
        val newest = PDB_COMPATIBILITY.targets.firstOrNull { it.version == "2.144.0" }
        assertTrue(
            "2.144.0 missing from PDB targets (${PDB_COMPATIBILITY.targets.map { it.version }})",
            newest != null,
        )
        assertTrue(
            "versionCode 2793 missing from PDB 2.144.0 versionCodes (${newest?.versionCodes})",
            newest!!.versionCodes.orEmpty().containsValue(2793),
        )
    }

    @Test
    fun `pdb compatibility keeps the previous target`() {
        // Dropping a previously supported build is a regression, not a re-anchor.
        assertTrue(
            "2.135.1 dropped from PDB targets (${PDB_COMPATIBILITY.targets.map { it.version }})",
            PDB_COMPATIBILITY.targets.any { it.version == "2.135.1" },
        )
    }

    @Test
    fun `app target version equals the apktool versionInfo`() {
        // apktool.yml of the newest fixture: versionName 2.144.0 / versionCode 2793.
        assertEquals(
            "2.144.0 target missing from PDB targets (${PDB_COMPATIBILITY.targets.map { it.version }})",
            "2.144.0",
            PDB_COMPATIBILITY.targets.last().version,
        )
    }

    // ------------------------------------------------------------------
    // Anchor tokens: the stable signals (never obfuscated class names).
    // ------------------------------------------------------------------

    @Test
    fun `base activity anchor is the new obfuscated supertype`() {
        // Lez0; was dead in 2.143.0 and must not be reused.
        assertNotEquals("Lez0;", BASE_ACTIVITY_TYPE)
        assertEquals("Lje1;", BASE_ACTIVITY_TYPE)
    }

    @Test
    fun `menu row constructor descriptor is the stable row signature`() {
        assertEquals(
            "<init>:(ILjava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;ILjava/lang/Integer;II)V",
            ProfileChatAnchors.MENU_ROW_CTOR,
        )
    }

    @Test
    fun `menu host show descriptor matches the row list plus one listener`() {
        assertEquals(
            "a:(Ljava/util/List;ILandroid/view/View\$OnClickListener;)V",
            ProfileChatAnchors.MENU_HOST_SHOW,
        )
    }

    @Test
    fun `menu host descriptor matcher preserves parameter parentheses`() {
        assertEquals(
            ProfileChatAnchors.MENU_HOST_SHOW,
            methodDescriptor(
                "a",
                listOf("Ljava/util/List;", "I", "Landroid/view/View\$OnClickListener;"),
                "V",
            ),
        )
    }

    @Test
    fun `chat menu icon id resolves to ic_menu_group_chat`() {
        // 0x7f0803a5 was ic_menu_group_chat in 2.135.1; in 2.143.0 it is ic_link_new.
        assertNotEquals("0x7f0803a5", ProfileChatAnchors.ICON_CHAT)
        assertEquals("0x7f0803bd", ProfileChatAnchors.ICON_CHAT)
    }

    @Test
    fun `stable menu tokens are unchanged from 2_135_1`() {
        assertEquals("0x4d0f0001", ProfileChatAnchors.MENU_ID_HEX)
        assertEquals(0x4d0f0001, ProfileChatAnchors.MENU_ID)
        assertEquals("0x7f0600c4", ProfileChatAnchors.COLOR_GRAY_01)
        assertEquals("0x1fe0", ProfileChatAnchors.MENU_FLAGS)
        assertEquals(
            "<init>:(ILjava/lang/Object;Ljava/lang/Object;)V",
            ProfileChatAnchors.CLICK_CAPTURE_CTOR,
        )
    }

    @Test
    fun `profile host activity is a kept class name`() {
        assertEquals("Lpdb/app/user/UserProfileActivity;", ProfileChatAnchors.PROFILE_HOST_ACTIVITY)
    }

    // ------------------------------------------------------------------
    // Fixture checks: the stable signals must resolve against the real APK.
    // ------------------------------------------------------------------

    @Test
    fun `menu row model resolves uniquely in the 2_143_0 dex`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val declaring = smali.filter {
            it.readText().contains("constructor <init>" + smaliSig(ProfileChatAnchors.MENU_ROW_CTOR))
        }
        assertEquals(
            "menu-row constructor must be declared by exactly one class, got " +
                "${declaring.map { it.name }}",
            1,
            declaring.size,
        )
    }

    @Test
    fun `base activity resolves as the most extended pdb app activity in the 2_143_0 dex`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val supers = smali
            .filter { it.path.contains("/pdb/") }
            .map { File(it.path).readLines() }
            .flatMap { lines ->
                lines.filter { it.startsWith(".super ") && !it.contains("/") }
            }
        val counts = supers.groupingBy { it }.eachCount()
        val winner = counts.maxByOrNull { it.value }
        assertEquals(
            "most-extended obfuscated pdb.app supertype drifted — RE-AUDIT BASE_ACTIVITY_TYPE " +
                "(top: ${counts.entries.sortedByDescending { it.value }.take(3)})",
            ".super $BASE_ACTIVITY_TYPE",
            winner?.key,
        )
        assertTrue("expected at least 30 pdb.app activities to extend it", winner!!.value >= 30)
    }

    @Test
    fun `base activity declares the hooked onCreate in the 2_143_0 dex`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val file = smali.firstOrNull {
            it.name == BASE_ACTIVITY_TYPE.removePrefix("L").removeSuffix(";") + ".smali" &&
                it.parentFile.name.startsWith("smali")
        } ?: throw AssertionError("$BASE_ACTIVITY_TYPE not found in the decoded fixture")
        assertTrue(
            "$BASE_ACTIVITY_TYPE must declare onCreate(Bundle)",
            file.readText().contains("onCreate(Landroid/os/Bundle;)V"),
        )
    }

    @Test
    fun `profile host new-instance scan ignores framework classes absent from the dex`() {
        val kept = filterPresentClassTypes(
            listOf("Landroid/os/Bundle;", "Landroid/content/Intent;", "Lqzb;"),
            setOf("Lpdb/app/user/UserProfileActivity;", "Lqzb;"),
        )
        assertEquals(setOf("Lqzb;"), kept)
    }

    @Test
    fun `profile host activity instantiates exactly one row building screen`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val rowModel = smali
            .filter {
                it.readText().contains(
                    "constructor <init>" + smaliSig(ProfileChatAnchors.MENU_ROW_CTOR),
                )
            }
            .single().nameWithoutExtension
        val host = smali.firstOrNull {
            it.name == "UserProfileActivity.smali" && it.path.contains("/pdb/app/user/")
        } ?: throw AssertionError("kept host activity not found in the decoded fixture")
        val instantiated = Regex("new-instance v\\d+, L([A-Za-z0-9_$]+);")
            .findAll(host.readText())
            .map { it.groupValues[1] }
            .toSet()
        val builders = instantiated.filter { name ->
            smali.any { f ->
                f.nameWithoutExtension == name &&
                    Regex("new-instance v\\d+, L${Regex.escape(rowModel)};")
                        .containsMatchIn(f.readText())
            }
        }
        assertEquals(
            "the profile host must instantiate exactly one menu-row builder, got $builders",
            1,
            builders.size,
        )
    }

    @Test
    fun `profile menu host call and click capture both resolve in the 2_143_0 dex`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val rowModel = smali
            .filter { it.readText().contains("constructor <init>" + smaliSig(ProfileChatAnchors.MENU_ROW_CTOR)) }
            .single().nameWithoutExtension
        val showSig = smaliSig(ProfileChatAnchors.MENU_HOST_SHOW)
        val captureDeclarers = smali
            .filter { it.readText().contains("constructor <init>" + smaliSig(ProfileChatAnchors.CLICK_CAPTURE_CTOR)) }
            .map { it.nameWithoutExtension }
            .toSet()

        // A screen builds rows, shows them through the host, and instantiates a
        // capture that declares the capture constructor — the exact chain the
        // patch walks (screen → host call → capture).
        val rowNew = Regex("new-instance v\\d+, L${Regex.escape(rowModel)};")
        val anyNew = Regex("new-instance v\\d+, L([A-Za-z0-9_$]+);")
        val wired = smali.filter { file ->
            val text = file.readText()
            if (!rowNew.containsMatchIn(text) || showSig !in text) return@filter false
            anyNew.findAll(text).any { it.groupValues[1] in captureDeclarers }
        }
        assertTrue(
            "no screen both shows the row list and instantiates a click capture — " +
                "RE-AUDIT the menu host wiring",
            wired.isNotEmpty(),
        )
    }

    @Test
    fun `profile screen exposes exactly one string field for the id`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val host = smali.firstOrNull {
            it.name == "UserProfileActivity.smali" && it.path.contains("/pdb/app/user/")
        } ?: throw AssertionError("kept host activity not found in the decoded fixture")
        val screenName = Regex("new-instance v\\d+, L([A-Za-z0-9_$]+);")
            .findAll(host.readText())
            .map { it.groupValues[1] }
            .firstOrNull { name -> smali.any { it.nameWithoutExtension == name } }
            ?: throw AssertionError("profile screen not instantiated by the host")
        val screen = smali.first { it.nameWithoutExtension == screenName }
        val stringFields = Regex("^\\.field public (\\w+):Ljava/lang/String;$", RegexOption.MULTILINE)
            .findAll(screen.readText())
            .map { it.groupValues[1] }
            .toList()
        assertEquals(
            "profile screen must expose exactly one String field (the id), got $stringFields",
            1,
            stringFields.size,
        )
    }

    @Test
    fun `the 2_135_1 obfuscated anchors are all dead in the 2_143_0 dex`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val dead = mapOf(
            "scf" to smali.filter { it.path.endsWith("/scf.smali") }
                .none { it.readText().contains("onClick(Landroid/view/View;)V") },
            "m9f" to smali.filter { it.path.endsWith("/m9f.smali") }
                .none { it.readText().contains("onClick(Landroid/view/View;)V") },
            "ez0" to smali.filter { it.path.endsWith("/ez0.smali") }
                .none { it.readText().contains("onCreate(Landroid/os/Bundle;)V") },
            "cra" to smali.filter { it.path.endsWith("/cra.smali") }
                .none { it.readText().contains(ProfileChatAnchors.MENU_ROW_CTOR) },
        )
        dead.forEach { (name, isDead) ->
            assertTrue("2.135.1 anchor L$name; unexpectedly still resolves", isDead)
        }
    }

    /** apktool-decoded `smali*` trees of the 2.143.0 base APK, when available. */
    private fun pdbSmaliTree(): List<File>? {
        val roots = listOf(
            File("/tmp/opencode/pdb_143/decoded"),
            File("build/pdb-fixture/decoded"),
        ).filter { it.isDirectory }
        if (roots.isEmpty()) return null
        return roots.flatMap { root ->
            root.walkTopDown().filter {
                it.isFile && it.extension == "smali" && "/original/" !in it.path
            }.toList()
        }
    }

    /** `name:(params)ret` → the smali text `(params)ret`. */
    private fun smaliSig(descriptor: String): String =
        descriptor.substringAfter(':')
}