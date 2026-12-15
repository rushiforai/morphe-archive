package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val HOOKS = "Lapp/pcx/ext/PcxSettingsHooks;"
private const val FILTER_CLS = "Lapp/pcx/ext/PcxFilter;"
private const val DRAWER_ITEM = "drawer_pcx_mod"

private val modSettingsResourcePatch = resourcePatch(description = "The Mod settings activity (manifest entry, theme), the hamburger drawer item and its icon.") {
    compatibleWith(COMPATIBILITY_PCX)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            val a = doc.createElement("activity")
            a.setAttribute("android:name", "app.pcx.ext.PcxSettingsActivity")
            a.setAttribute("android:exported", "false")
            a.setAttribute("android:label", "Mod settings")
            a.setAttribute("android:theme", "@style/PcxSettingsTheme")
            app.appendChild(a)
            val r = doc.createElement("activity")
            r.setAttribute("android:name", "app.pcx.ext.PcxSettingsRestart")
            r.setAttribute("android:exported", "false")
            r.setAttribute("android:process", ":pcxrestart")
            r.setAttribute("android:taskAffinity", "")
            r.setAttribute("android:excludeFromRecents", "true")
            r.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            app.appendChild(r)
        }
        // Window background = the app's own (#FAFAFA / #121212 at night); the page draws everything else itself and is never force-darkened.
        document("res/values/styles.xml").use { doc ->
            val s = doc.createElement("style")
            s.setAttribute("name", "PcxSettingsTheme")
            s.setAttribute("parent", "@android:style/Theme.Material.NoActionBar")
            for ((n, v) in listOf("android:windowBackground" to "@color/pcx_window_bg", "android:forceDarkAllowed" to "false")) {
                val item = doc.createElement("item")
                item.setAttribute("name", n)
                item.textContent = v
                s.appendChild(item)
            }
            doc.documentElement.appendChild(s)
        }
        // Material "tune" glyph, black like the drawer's other icons (the button tints it).
        this["res"].resolve("drawable/ic_pcx_mod_settings.xml").also { it.parentFile.mkdirs() }.writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<vector xmlns:android=\"http://schemas.android.com/apk/res/android\" android:width=\"24dp\" android:height=\"24dp\" " +
                "android:viewportWidth=\"24\" android:viewportHeight=\"24\">\n    <path android:fillColor=\"#000\" android:pathData=\"M3,17v2h6v-2L3,17zM3,5v2h10L13,5L3,5zM13,21v-2h8v-2h-8v-2h-2v6h2zM7,9v2L3,11v2h4v2h2L9,9L7,9zM21,13v-2L11,11v2h10zM15,9h2L17,7h4L21,5h-4L17,3h-2v6z\" />\n</vector>\n",
        )
        // Drawer item between Settings and Help & Support, built like the drawer's other rows (a copy of "Feedback", which has an icon).
        document("res/layout/view_navigation_drawer.xml").use { doc ->
            val all = doc.getElementsByTagName("*")
            fun byId(id: String): Element = (0 until all.length).map { all.item(it) as Element }.firstOrNull { it.getAttribute("android:id") == id }
                ?: throw PatchException("view_navigation_drawer.xml: $id not found")
            val settings = byId("@id/drawer_settings")
            val help = byId("@id/drawer_help_and_support")
            val item = byId("@id/drawer_feedback").cloneNode(true) as Element
            item.setAttribute("android:id", "@+id/$DRAWER_ITEM")
            item.setAttribute("android:text", "Mod settings")
            item.setAttribute("android:drawableStart", "@drawable/ic_pcx_mod_settings")
            item.setAttribute("app:layout_constraintTop_toBottomOf", "@id/drawer_settings")
            settings.parentNode.insertBefore(item, help)
            help.setAttribute("app:layout_constraintTop_toBottomOf", "@id/$DRAWER_ITEM")
        }
    }
}

@Suppress("unused")
val modSettingsPatch = bytecodePatch(
    name = "Mod settings",
    description = "Adds a Mod settings screen to the side menu with a switch for each mod feature (read at run time by the other patches), and the new hides: " +
        "Related Items, Bestsellers and Recently Viewed on product pages, disclaimers, and the Browse and Deals tabs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    dependsOn(darkModePatch, modSettingsResourcePatch)
    extendWith("extensions/pcxprefs.mpe")
    extendWith("extensions/extension.mpe")
    extendWith("extensions/pcxsettings.mpe")

    execute {
        // 1. Application.onCreate: preferences and the tab lifecycle callback
        LdAppOnCreateFingerprint.method.addInstructions(0, "invoke-static/range {p0 .. p0}, $HOOKS->init(Landroid/app/Application;)V")
        // ...but not in the helper process of the Restart app button: the app's own startup needs the main process
        LdAppOnCreateFingerprint.method.guardWithSetting("$HOOKS->isRestartProcess()Z", "return-void")

        // 2. The drawer's ViewStub was inflated: wire the "Mod settings" row
        val drawer = DrawerInflateFingerprint.method
        val dIns = drawer.instructionList()
        val inflate = dIns.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == "Landroid/view/ViewStub;" && r.name == "inflate" } == true }
        if (dIns[inflate + 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("drawer: no move-result after ViewStub.inflate")
        val view = (dIns[inflate + 1] as OneRegisterInstruction).registerA
        drawer.addInstructions(inflate + 2, "invoke-static/range { v$view .. v$view }, $HOOKS->drawer(Landroid/view/View;)V")

        // 3. Bottom navigation: each tab is bound once per screen; Browse and Deals are hidden there unless their switch is on
        val bind = NavTabBindFingerprint.method
        val bIns = bind.instructionList()
        val find = bIns.indexOfFirst { it.methodRef()?.let { r -> r.name == "findViewById" } == true }
        if (find < 0 || bIns[find + 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("nav tab bind: findViewById not found")
        val tab = (bIns[find + 1] as OneRegisterInstruction).registerA
        bind.addInstructions(find + 2, "invoke-static/range { v$tab .. v$tab }, $HOOKS->tab(Landroid/view/View;)V")

        // 4. Product page carousels: the SDUI list draws each component with D.h(...). Before the call, ask the filter; when it says hide, jump to the loop's hasNext.
        val list = PdpCarouselListFingerprint.method
        val lIns = list.instructionList()
        val call = lIns.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == SDUI_D && r.name == "h" } == true }
        val cast = (call downTo 0).first { i -> lIns[i].opcode == Opcode.CHECK_CAST && ((lIns[i] as ReferenceInstruction).reference.toString().endsWith("core/models/UiComponent;")) }
        val comp = (lIns[cast] as OneRegisterInstruction).registerA
        val src = lIns[cast - 1]
        if (src.opcode != Opcode.MOVE_OBJECT_FROM16 || (src as TwoRegisterInstruction).registerA != comp) throw PatchException("pdp list: expected move-object/from16 before the UiComponent cast")
        val temp = src.registerB
        val after = lIns[cast + 1]
        if (after !is OneRegisterInstruction || after.registerA != temp) throw PatchException("pdp list: v$temp is not overwritten right after the cast")
        val hasNext = (cast downTo 0).first { i -> lIns[i].methodRef()?.let { r -> r.definingClass == "Ljava/util/Iterator;" && r.name == "hasNext" } == true }
        list.addInstructionsWithLabels(
            cast + 1,
            """
                invoke-static/range { v$comp .. v$comp }, $FILTER_CLS->hidePdp(Ljava/lang/Object;)Z
                move-result v$temp
                if-nez v$temp, :pcx_next
            """,
            ExternalLabel("pcx_next", list.getInstruction(hasNext)),
        )

        // 5. "Disclaimer >" row: out of the item list at the end of the item builder
        val items = PdpItemsFingerprint.method
        val iIns = items.instructionList()
        val build = iIns.indexOfLast { it.methodRef()?.let { r -> r.definingClass == "Lkotlin/collections/h;" && r.name == "a" } == true }
        if (build < 0) throw PatchException("pdp items: ListBuilder build call not found")
        val builder = (iIns[build] as FiveRegisterInstruction).registerC
        items.addInstructionsAtLabel(build, "invoke-static/range { v$builder .. v$builder }, $FILTER_CLS->pdpItems(Ljava/lang/Object;)V")

        // 6. The category pages' notice: the getters of the "disclaimerText" fields answer null while "Hide disclaimers" is on and the text is the price notice
        for (fp in DISCLAIMER_GETTERS) {
            val disc = fp.method
            val dRet = disc.instructionList().indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
            if (dRet < 0) throw PatchException("${disc.definingClass}: disclaimer getter has no return-object")
            val dReg = (disc.instructionList()[dRet] as OneRegisterInstruction).registerA
            disc.addInstructionsAtLabel(dRet, "invoke-static/range { v$dReg .. v$dReg }, $FILTER_CLS->notice(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$dReg")
        }
    }
}
