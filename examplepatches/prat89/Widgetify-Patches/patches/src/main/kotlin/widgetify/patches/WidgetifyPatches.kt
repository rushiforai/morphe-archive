package widgetify.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21ih
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ORIGINAL = "com.binarysmith.webclipwidget.ad"
private const val CLONE = "com.binarysmith.webclipwidget.morphe"
private const val OLD_AUTH = "com.binarysmith.webclipwidget.fileprovider"
private const val NEW_AUTH = "$CLONE.fileprovider"
private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val VERSION = "1.9.28.10a"
private val target = Compatibility(
    name = "Widgetify", packageName = ORIGINAL, apkFileType = ApkFileType.XAPK,
    appIconColor = 0x9955FF, targets = listOf(AppTarget(VERSION, 2810, minSdk = 23))
)

private fun fail(message: String): Nothing = throw PatchException("Widgetify: $message")
private fun guard(ok: Boolean, message: String) { if (!ok) fail(message) }
private fun method(type: String, name: String, params: List<String>, result: String) =
    mutableClassDefBy(type).methods.singleOrNull {
        it.name == name && it.parameterTypes.map { p -> p.toString() } == params && it.returnType == result
    } ?: fail("Method missing or ambiguous: $type->$name")

private fun List<Instruction>.indexAtCodeUnit(offset: Int): Int {
    var pc = 0
    for (i in indices) {
        if (pc == offset) return i
        pc += this[i].codeUnits
    }
    fail("Instruction boundary missing at code unit $offset")
}
private fun Instruction.call(owner: String, name: String, params: List<String>, result: String): Boolean {
    val r = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return r.definingClass == owner && r.name == name && r.parameterTypes.map { it.toString() } == params && r.returnType == result
}
private val pendingParams = listOf("Landroid/content/Context;", "I", "Landroid/content/Intent;", "I")
private val pinParams = listOf("Lg/m;", "Landroid/app/PendingIntent;")
private val updateParams = listOf("I", "Landroid/widget/RemoteViews;")
private const val SCROLL_COLLECTIONS = "Lwidgetify/extension/ScrollCollections;"
private const val WIDGET_APPEARANCE = "Lwidgetify/extension/WidgetAppearance;"

@Suppress("unused")
val androidCompatibilityPatch = patch(
    name = "Android 16+ compatibility",
    description = "Restores widget pinning and refresh on Android 16+; uses direct RemoteCollectionItems for scroll widgets and replaces nested views without a null update.",
    default = true
) {
    category("01 General")
    compatibleWith(target)
    extendWith("extensions/widgetify-scroll-collections.mpe")
    execute {
        // Offsets are code units within the exact original methods, not global DEX offsets.
        // Validate the original flag/null edits and both child replacements before modifying methods.
        val u = method("Lg2/u;", "onClick", listOf("Landroid/view/View;"), "V")
        val c = method("Lg2/c1;", "onClick", listOf("Landroid/view/View;"), "V")
        val w = method("Lcom/binarysmith/webclipwidget/Widget;", "f", listOf("I", "Landroid/content/Context;", "Ljava/lang/String;"), "V")
        val ui = u.implementation?.instructions?.toList() ?: fail("u has no implementation")
        val ci = c.implementation?.instructions?.toList() ?: fail("c1 has no implementation")
        val wi = w.implementation?.instructions?.toList() ?: fail("Widget.f has no implementation")
        val a = ui.indexAtCodeUnit(6)
        val b = ci.indexAtCodeUnit(175)
        // The independent appearance patch inserts exactly one 35c invocation at
        // the common subtitle join. Account for either patch execution order.
        val appearanceCalls = wi.filter { it.call(WIDGET_APPEARANCE, "apply", listOf("Landroid/content/Context;", "I", "Landroid/widget/RemoteViews;", "Ljava/lang/String;"), "V") }
        guard(appearanceCalls.size <= 1, "Unexpected appearance hook inventory")
        val appearanceShift = appearanceCalls.sumOf { it.codeUnits }
        val n = wi.indexAtCodeUnit(994 + appearanceShift)
        fun checkFlag(ins: Instruction, reg: Int) {
            guard(ins.opcode == Opcode.CONST_HIGH16 && (ins as? OneRegisterInstruction)?.registerA == reg &&
                (ins as? NarrowLiteralInstruction)?.narrowLiteral == 0x04000000, "Unexpected PendingIntent flag; use the original APK")
        }
        checkFlag(ui[a], 2); checkFlag(ci[b], 6)
        // u.onClick shares the same constant across two pinning paths.
        for (offset in listOf(75, 132)) {
            val index = ui.indexAtCodeUnit(offset)
            guard(ui[index].call("Landroid/app/PendingIntent;", "getActivity", pendingParams, "Landroid/app/PendingIntent;") &&
                (ui[index] as? FiveRegisterInstruction)?.registerF == 2 &&
                ui.getOrNull(index + 3)?.call("Ls2/f;", "I", pinParams, "Z") == true,
                "Unexpected shared pinning path in g2.u")
        }
        guard(ci[b+1].call("Landroid/app/PendingIntent;", "getActivity", pendingParams, "Landroid/app/PendingIntent;") &&
            (ci[b+1] as? FiveRegisterInstruction)?.registerF == 6 &&
            ci[b+4].call("Ls2/f;", "I", pinParams, "Z"), "Unexpected c1 pinning path")
        val first = wi[n] as? FiveRegisterInstruction ?: fail("Unexpected null update opcode")
        val next = wi[n+1] as? FiveRegisterInstruction ?: fail("Unexpected valid update opcode")
        val prev = wi[n-1]
        guard(prev.opcode == Opcode.CONST_4 && (prev as? OneRegisterInstruction)?.registerA == 4 &&
            (prev as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
            first.call("Landroid/appwidget/AppWidgetManager;", "updateAppWidget", updateParams, "V") &&
            next.call("Landroid/appwidget/AppWidgetManager;", "updateAppWidget", updateParams, "V") &&
            first.registerCount == 3 && first.registerC == 2 && first.registerD == 0 && first.registerE == 4 &&
            next.registerCount == 3 && next.registerC == 2 && next.registerD == 0 && next.registerE == 14,
            "Widget.f null/valid update sequence changed")
        // The same empty content container is used by both full and resize updates.
        // Match the stock addView; diagnostic forwarding is not part of this distribution.
        val rv = "Landroid/widget/RemoteViews;"
        val options = method("Lcom/binarysmith/webclipwidget/Widget;", "onAppWidgetOptionsChanged",
            listOf("Landroid/content/Context;", "Landroid/appwidget/AppWidgetManager;", "I", "Landroid/os/Bundle;"), "V")
        val oi = options.implementation?.instructions?.toList() ?: fail("Widget options has no implementation")
        val fullChild = wi.indexAtCodeUnit(54)
        val resizeChild = oi.indexAtCodeUnit(55)
        fun validateChild(ins: List<Instruction>, i: Int, parent: Int, container: Int, nested: Int): String {
            val id = ins[i-1]
            guard(id.opcode == Opcode.CONST && (id as? OneRegisterInstruction)?.registerA == container &&
                (id as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f0a0318, "Widget content container changed")
            val call = ins[i] as? FiveRegisterInstruction ?: fail("Unexpected widget child invoke")
            guard(call.registerCount == 3 && call.registerC == parent && call.registerD == container &&
                call.registerE == nested, "Widget child registers changed")
            val args = "{v$parent, v$container, v$nested}"
            return when {
                call.opcode == Opcode.INVOKE_VIRTUAL && call.call(rv, "addView", listOf("I", rv), "V") ->
                    "invoke-virtual $args, $rv->addView(I$rv)V"
                else -> fail("Unexpected widget child method")
            }
        }
        guard(w.implementation!!.registerCount == 32 && options.implementation!!.registerCount == 8,
            "Widget child register count changed")
        val fullAdd = validateChild(wi, fullChild, 14, 9, 8)
        val resizeAdd = validateChild(oi, resizeChild, 0, 4, 1)
        fun replaceChild(m: MutableMethod, index: Int, parent: Int, container: Int, add: String) {
            // Replace at the original instruction (preserves any incoming labels),
            // then reinsert the original add. No new locals, no helper dependency.
            m.replaceInstruction(index, "invoke-virtual {v$parent, v$container}, $rv->removeAllViews(I)V")
            m.addInstructions(index+1, add)
        }
        // The stock scroll collection has exactly one native row. Keep the ListView,
        // but on API 36+ publish that row directly with the same full RemoteViews.
        val manager = "Landroid/appwidget/AppWidgetManager;"
        val adapter = wi.indexAtCodeUnit(831)
        val adapterCall = wi[adapter] as? FiveRegisterInstruction ?: fail("Scroll adapter invoke changed")
        guard(adapterCall.call(rv, "setRemoteAdapter", listOf("I", "Landroid/content/Intent;"), "V") &&
            adapterCall.registerCount == 3 && adapterCall.registerC == 14 && adapterCall.registerD == 7 && adapterCall.registerE == 8,
            "Scroll adapter registers changed")
        val scrollFlag = wi.indexAtCodeUnit(969 + appearanceShift)
        val flag = (wi[scrollFlag] as? ReferenceInstruction)?.reference as? FieldReference
        guard(wi[scrollFlag].opcode == Opcode.SGET_BOOLEAN && (wi[scrollFlag] as? OneRegisterInstruction)?.registerA == 1 &&
            flag?.definingClass == "Lg2/g0;" && flag.name == "a" && flag.type == "Z" &&
            wi[scrollFlag+1].opcode == Opcode.IF_EQZ, "Collection-only branch changed")
        val scrollNotifications = listOf(975, 1002).map { wi.indexAtCodeUnit(it + appearanceShift) }
        for (i in scrollNotifications) {
            val call = wi[i] as? FiveRegisterInstruction ?: fail("Scroll notify invoke changed")
            guard(call.registerCount == 3 && call.registerC == 2 && call.registerD == 0 && call.registerE == 7 &&
                call.call(manager, "notifyAppWidgetViewDataChanged", listOf("I", "I"), "V"), "Scroll notify path changed")
        }
        val factory = method("Lg2/z4;", "a", listOf("Z"), rv)
        guard(factory.implementation!!.registerCount == 10 && factory.implementation!!.instructions.any {
            it.call(rv, "setOnClickFillInIntent", listOf("I", "Landroid/content/Intent;"), "V")
        }, "Native scroll row factory changed")
        w.replaceInstruction(adapter, "invoke-static {v14, v7, v8, v1, v0}, $SCROLL_COLLECTIONS->setAdapter(${rv}ILandroid/content/Intent;Landroid/content/Context;I)V")
        for (i in scrollNotifications) w.replaceInstruction(i,
            "invoke-static {v2, v0, v7}, $SCROLL_COLLECTIONS->notifyScroll(${manager}II)V")
        u.replaceInstruction(a, BuilderInstruction21ih(Opcode.CONST_HIGH16, 2, 0x02000000))
        c.replaceInstruction(b, BuilderInstruction21ih(Opcode.CONST_HIGH16, 6, 0x02000000))
        // A single nop is semantically equivalent to the three raw nops in the supplied MOD.
        // Dexlib updates code addresses and branch/try offsets during serialization.
        w.replaceInstruction(n, BuilderInstruction10x(Opcode.NOP))
        // v5 is the stock fit-mode comparison result and v1 the collection-only flag.
        w.addInstructions(scrollFlag+1, """
            invoke-static {v1, v5}, $SCROLL_COLLECTIONS->collectionOnly(ZZ)Z
            move-result v1
        """.trimIndent())
        // Do the later offset-based edits first. Inserting earlier would shift them.
        replaceChild(w, fullChild, 14, 9, fullAdd)
        replaceChild(options, resizeChild, 0, 4, resizeAdd)
    }
}

private fun Element.android(name: String): String = getAttributeNS(ANDROID, name)
private fun Element.putAndroid(name: String, value: String) = setAttributeNS(ANDROID, "android:$name", value)
private fun Element.childrenNamed(tag: String): List<Element> {
    val list = getElementsByTagName(tag)
    return (0 until list.length).map { list.item(it) as Element }
}

private fun cloneManifest(root: Element) {
    guard(root.getAttribute("package") == ORIGINAL, "Unexpected package; do not combine two clone patches")
    val app = root.childrenNamed("application").singleOrNull() ?: fail("Application node missing")
    val providers = app.childrenNamed("provider")
    // Validate the exact authority of every present provider by component name.
    // Advertising providers may be disabled or absent; never assume a fixed total.
    val expected = mapOf(
        "com.binarysmith.webclipwidget.FileProvider" to OLD_AUTH,
        "androidx.startup.InitializationProvider" to "$ORIGINAL.androidx-startup",
        "com.ironsource.lifecycle.IronsourceLifecycleProvider" to "$ORIGINAL.IronsourceLifecycleProvider",
        "com.google.android.gms.ads.MobileAdsInitProvider" to "$ORIGINAL.mobileadsinitprovider",
        "com.applovin.sdk.AppLovinInitProvider" to "$ORIGINAL.applovininitprovider",
        "com.facebook.ads.AudienceNetworkContentProvider" to "$ORIGINAL.AudienceNetworkContentProvider"
    )
    val names = providers.map { it.android("name") }
    guard(names.distinct().size == names.size, "Duplicate provider component: $names")
    for (required in listOf("com.binarysmith.webclipwidget.FileProvider", "androidx.startup.InitializationProvider")) {
        guard(required in names, "Required provider missing: $required")
    }
    for (provider in providers) {
        val name = provider.android("name")
        val authority = provider.android("authorities")
        guard(expected[name] == authority && name in expected,
            "Unexpected provider: $name (authority=$authority, expected=${expected[name]})")
    }
    val ownPermission = "$ORIGINAL.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
    val permissionNodes = root.childrenNamed("permission") + root.childrenNamed("uses-permission")
    guard(permissionNodes.count { it.android("name") == ownPermission } == 2, "Custom permission declaration missing")
    val activities = app.childrenNamed("activity")
    guard(activities.count { it.android("taskAffinity") == "com.binarysmith.webclipwidget.main" } == 2, "Unexpected task affinity inventory")
    // Keep implementation class names, process suffixes, and internal intent actions intact.
    root.setAttribute("package", CLONE)
    providers.forEach { p ->
        val old = p.android("authorities")
        when {
            old == OLD_AUTH -> p.putAndroid("authorities", NEW_AUTH)
            old.startsWith("$ORIGINAL.") -> p.putAndroid("authorities", CLONE + old.removePrefix(ORIGINAL))
        }
    }
    permissionNodes.filter { it.android("name") == ownPermission }.forEach {
        it.putAndroid("name", "$CLONE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION")
    }
    activities.filter { it.android("taskAffinity") == "com.binarysmith.webclipwidget.main" }.forEach {
        it.putAndroid("taskAffinity", "$CLONE.main")
    }
    app.putAndroid("label", "Widgetify Clone")
}

@Suppress("unused")
val clonePackagePatch = patch(
    name = "Clone package",
    description = "Installs Widgetify beside the original with separate app data and widget providers.",
    default = false
) {
    category("01 General")
    compatibleWith(target)
    execute {
        val fileProvider = method("Lcom/binarysmith/webclipwidget/FileProvider;", "b", listOf("Landroid/content/Context;", "Ljava/io/File;"), "Landroid/net/Uri;")
        val instructions = fileProvider.implementation?.instructions?.toList() ?: fail("FileProvider implementation missing")
        val hits = instructions.indices.filter { i ->
            ((instructions[i] as? ReferenceInstruction)?.reference as? StringReference)?.string == OLD_AUTH
        }
        guard(hits.size == 1, "Expected exactly one hardcoded FileProvider authority")
        val i = hits.single()
        val reg = (instructions[i] as? OneRegisterInstruction)?.registerA ?: fail("FileProvider register missing")
        guard(instructions[i].opcode == Opcode.CONST_STRING || instructions[i].opcode == Opcode.CONST_STRING_JUMBO, "Unexpected FileProvider string opcode")
        document("AndroidManifest.xml").use { doc ->
            cloneManifest(doc.documentElement)
        }
        // The URI producer uses this exact literal; changing only the manifest breaks exports.
        fileProvider.replaceInstruction(i, "const-string/jumbo v$reg, \"$NEW_AUTH\"")
    }
}

private fun installIconAsset(source: String, destination: String) {
    val input = object {}.javaClass.classLoader!!.getResourceAsStream("widgetify/icon/$source")
        ?: fail("Icon asset missing: $source")
    val file = resourceFile(destination, false)
    file.parentFile?.mkdirs()
    input.use { stream -> file.outputStream().use { stream.copyTo(it) } }
}

private fun applyMidnightAuroraColors(root: Element) {
    // Update existing entries only. ARSCLib cannot reliably register a new
    // values-night configuration for these colors in this APK.
    val colors = mapOf("colorPrimary" to "#FF201C27", "colorPrimaryDark" to "#FF101014", "colorAccent" to "#FF9A3DCB")
    val entries = root.childrenNamed("color")
    val targets = colors.map { (name, value) ->
        val matches = entries.filter { it.getAttribute("name") == name }
        guard(matches.size == 1, "Missing or ambiguous color $name")
        matches.single() to value
    }
    targets.forEach { (entry, value) -> entry.textContent = value }
}

private const val APP = "Lcom/binarysmith/webclipwidget/"
private const val IRON = "Lcom/ironsource/mediationsdk/IronSource;"
private const val BANNER = "Lcom/ironsource/mediationsdk/IronSourceBannerLayout;"
private val adScreens = listOf("LogActivity", "MainActivity", "ManageActivity", "PopupActivity", "SettingsActivity")

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks native IronSource banner loading and ad lifecycle calls without changing screen layout or startup providers.",
    default = true
) {
    category("01 General")
    compatibleWith(target)
    execute {
        val load = method("Lg2/c;", "a", listOf("Landroid/app/Activity;", "Z", "I", BANNER), BANNER)
        val destroy = method("Lg2/c;", "b", listOf(BANNER), "V")
        guard(load.implementation!!.instructions.any { it.call(IRON, "createBanner", listOf("Landroid/app/Activity;", "Lcom/ironsource/mediationsdk/ISBannerSize;"), BANNER) }, "AdHelper createBanner missing")
        guard(destroy.implementation!!.instructions.any { it.call(IRON, "destroyBanner", listOf(BANNER), "V") }, "AdHelper destroyBanner missing")
        guard(load.implementation!!.registerCount == 15, "AdHelper register inventory changed")
        // Preserve classes and signatures. Callers store the returned banner in a nullable field.
        // No library-wide removal: obfuscated app code also uses non-ad utility classes in SDK namespaces.
        load.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        destroy.addInstructions(0, "return-void")
        for (screen in adScreens) for (event in listOf("onResume", "onPause")) {
            val m = method("$APP$screen;", event, emptyList(), "V")
            val ins = m.implementation!!.instructions.toList()
            val hits = ins.indices.filter { ins[it].call(IRON, event, listOf("Landroid/app/Activity;"), "V") }
            guard(hits.size == 1 && ins[hits.single()].opcode == Opcode.INVOKE_STATIC, "$screen.$event ad lifecycle changed")
            m.replaceInstruction(hits.single(), BuilderInstruction10x(Opcode.NOP))
        }
        // Preserve the original layout hierarchy, sizing, visibility, and startup providers.
        // PopupActivity uses the banner container as a ConstraintLayout anchor.
        // Removing/collapsing it is a likely cause of the invisible popup reported in 0.0.4.
        // Blocking the common ad helper is sufficient to prevent the native banner path;
        // do not disable shared startup components until their effects are isolated.
    }
}

private const val MODERN_UI = "Lwidgetify/extension/ModernUi;"

@Suppress("unused")
val modernUiPatch = patch(
    name = "Modern UI",
    description = "Applies the Midnight Aurora palette and globe-and-scissors app icon; restyles widget and global menus, Settings and Default Settings with compact Midnight Aurora surfaces, native preference controls, Widget Manager, View Logs, main screen toolbar, native overflow menus, shared confirmation and preference dialogs, WebView prompts, snackbars, Add New button and safe empty banner spacing.",
    default = true
) {
    category("02 Appearance")
    compatibleWith(target)
    extendWith("extensions/widgetify-modern-ui.mpe")
    execute {
        installIconAsset("legacy.png", "res/drawable-nodpi/widgetify_mod_launcher.png")
        installIconAsset("foreground.png", "res/drawable-nodpi/widgetify_mod_foreground.png")
        installIconAsset("background.xml", "res/drawable/widgetify_mod_background.xml")
        installIconAsset("monochrome.xml", "res/drawable/widgetify_mod_monochrome.xml")
        installIconAsset("adaptive.xml", "res/drawable-anydpi-v26/widgetify_mod_launcher.xml")
        installIconAsset("adaptive33.xml", "res/drawable-anydpi-v33/widgetify_mod_launcher.xml")
        document("AndroidManifest.xml").use { doc ->
            val app = doc.documentElement.childrenNamed("application").singleOrNull() ?: fail("Application node missing")
            app.putAndroid("icon", "@drawable/widgetify_mod_launcher")
            app.putAndroid("roundIcon", "@drawable/widgetify_mod_launcher")
        }
        // Existing initial RemoteViews still points at the stock mipmap.
        // Reuse the already-installed raster foreground, not an AdaptiveIconDrawable in a launcher process.
        document("res/layout/widget_initial.xml").use { doc ->
            val images = doc.documentElement.childrenNamed("ImageView").filter {
                it.android("src") == "@mipmap/ic_launcher_foreground"
            }
            guard(images.size == 1, "Initial widget icon reference changed")
            images.single().putAndroid("src", "@drawable/widgetify_mod_foreground")
        }
        document("res/values/colors.xml").use { doc ->
            applyMidnightAuroraColors(doc.documentElement)
        }
        // All widget containers include this same subtitle layout. Keep the anchor
        // for native visibility actions, but align the text directly to the parent end.
        document("res/layout/merge_widget_subtitle.xml").use { doc ->
            val root = doc.documentElement
            val subtitle = root.childrenNamed("TextView").singleOrNull() ?: fail("Subtitle view changed")
            val spacer = root.childrenNamed("FrameLayout").singleOrNull() ?: fail("Subtitle spacer changed")
            guard(subtitle.android("layout_toStartOf").isNotEmpty() && spacer.android("layout_alignParentEnd") == "true", "Subtitle anchor changed")
            subtitle.removeAttributeNS(ANDROID, "layout_toStartOf")
            subtitle.putAndroid("layout_alignParentEnd", "true")
            subtitle.putAndroid("paddingEnd", "3dp")
        }
        val fragment = method("${APP}PopupFragment;", "I", listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;"), "Landroid/view/View;")
        val ins = fragment.implementation!!.instructions.toList()
        val listenerCount = ins.count { it.call("${APP}PopupFragment;", "j0", listOf("I", "Landroid/view/View\$OnClickListener;"), "V") }
        guard(listenerCount == 7, "Popup menu action inventory changed")
        val ret = ins.lastIndex
        guard(ins[ret].opcode == Opcode.RETURN_OBJECT && (ins[ret] as? OneRegisterInstruction)?.registerA == 4 &&
            ins[ret-1].opcode == Opcode.IGET_OBJECT && fragment.implementation!!.registerCount == 6,
            "Popup root return changed")
        // Only the successful path, after all seven listeners are attached. The two early null returns stay intact.
        fragment.replaceInstruction(ret, "invoke-static/range {v4 .. v4}, $MODERN_UI->decorate(Landroid/view/View;)V")
        fragment.addInstructions(ret+1, "return-object v4")
        val activity = method("${APP}PopupActivity;", "onCreate", listOf("Landroid/os/Bundle;"), "V")
        val ai = activity.implementation!!.instructions.toList()
        val content = ai.indices.singleOrNull { ai[it].call("Lg/m;", "setContentView", listOf("I"), "V") }
            ?: fail("PopupActivity content call missing")
        activity.addInstructions(content+1, "invoke-static/range {p0 .. p0}, $MODERN_UI->decorateWindow(Landroid/app/Activity;)V")
        val global = method("Lg2/d1;", "I", listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;"), "Landroid/view/View;")
        val gi = global.implementation!!.instructions.toList()
        guard(gi.count { it.call("Lg2/d1;", "j0", listOf("Landroid/view/ViewGroup;", "I", "Lg2/c1;"), "V") } == 9,
            "Global menu action inventory changed")
        val gr = gi.lastIndex
        guard(gi[gr].opcode == Opcode.RETURN_OBJECT && (gi[gr] as? OneRegisterInstruction)?.registerA == 9 &&
            global.implementation!!.registerCount == 11, "Global menu root return changed")
        global.replaceInstruction(gr, "invoke-static/range {v9 .. v9}, $MODERN_UI->decorateGlobal(Landroid/view/View;)V")
        global.addInstructions(gr+1, "return-object v9")
        // These two custom popup fragments bypass the shared AlertDialog button panel.
        // Style only the successful return, after all native listeners and permission setup.
        for ((owner, layoutId, hook) in listOf(
            Triple("Lg2/f3;", 0x7f0d00bf, "decorateSharePanel"),
            Triple("Lg2/m0;", 0x7f0d0042, "decorateDeveloperPanel")
        )) {
            val m = method(owner, "I", listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;"), "Landroid/view/View;")
            val ci = m.implementation!!.instructions.toList()
            guard(m.implementation!!.registerCount == 5 &&
                (ci.first() as? NarrowLiteralInstruction)?.narrowLiteral == layoutId &&
                ci[ci.indexAtCodeUnit(4)].call("Landroid/view/LayoutInflater;", "inflate", listOf("I", "Landroid/view/ViewGroup;", "Z"), "Landroid/view/View;") &&
                ci.count { it.opcode == Opcode.RETURN_OBJECT } == 2 && ci.last().opcode == Opcode.RETURN_OBJECT &&
                (ci.last() as? OneRegisterInstruction)?.registerA == 3, "Custom popup layout changed: $owner")
            m.replaceInstruction(ci.lastIndex,"invoke-static {v3}, $MODERN_UI->$hook(Landroid/view/View;)V")
            m.addInstructions(ci.lastIndex+1,"return-object v3")
        }
        // Native schedule form: style the checkbox only; the platform TimePicker remains native.
        val scheduleForm = method("Lg2/u2;", "j0", listOf("${APP}SettingsActivity;", "Ljava/lang/String;", "Lg2/r2;"), "V")
        val sf = scheduleForm.implementation!!.instructions.toList()
        val scheduleCheck = sf.indexAtCodeUnit(62)
        guard(scheduleForm.implementation!!.registerCount == 9 &&
            (sf[sf.indexAtCodeUnit(7)] as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f0d00b8 &&
            sf[scheduleCheck].call("Landroid/widget/CompoundButton;", "setChecked", listOf("Z"), "V"), "Schedule form changed")
        scheduleForm.addInstructions(scheduleCheck+1,"invoke-static {v0}, $MODERN_UI->decorateSchedulePanel(Landroid/view/View;)V")
        // Native WebView form (not website content). Style its controls before the holder attaches.
        val webForm = method("${APP}SnapshottingWebView;", "a", listOf("${APP}SnapshottingWebView;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "I", "Ljava/lang/String;", "Ljava/lang/String;", "I", "Lg2/r3;"), "V")
        val wf = webForm.implementation!!.instructions.toList()
        val webInflate = wf.indexAtCodeUnit(467)
        guard(webForm.implementation!!.registerCount == 28 &&
            (wf[wf.indexAtCodeUnit(463)] as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f0d00c6 &&
            wf[webInflate].call("Landroid/view/LayoutInflater;", "inflate", listOf("I", "Landroid/view/ViewGroup;"), "Landroid/view/View;") &&
            wf[webInflate+1].opcode == Opcode.MOVE_RESULT_OBJECT && (wf[webInflate+1] as? OneRegisterInstruction)?.registerA == 0,
            "Web form layout changed")
        webForm.addInstructions(webInflate+2,"invoke-static {v0}, $MODERN_UI->decorateWebFormPanel(Landroid/view/View;)V")
        // Observe the original banner result after it is stored. Keep the anchor even when empty.
        // These hooks live only in Modern UI; Remove ads remains byte-identical to 0.0.5.
        for (m in listOf(activity, method("${APP}PopupActivity;", "onConfigurationChanged", listOf("Landroid/content/res/Configuration;"), "V"))) {
            val bi = m.implementation!!.instructions.toList()
            val hit = bi.indices.singleOrNull { bi[it].call("Lg2/c;", "a", listOf("Landroid/app/Activity;", "Z", "I", BANNER), BANNER) }
                ?: fail("Popup banner result missing")
            val reg = (bi[hit+1] as? OneRegisterInstruction)?.registerA ?: fail("Popup banner register missing")
            guard(bi[hit+1].opcode == Opcode.MOVE_RESULT_OBJECT && bi[hit+2].opcode == Opcode.IPUT_OBJECT &&
                m.implementation!!.registerCount == (if(m.name == "onCreate") 5 else 4) && reg != m.implementation!!.registerCount-2,
                "Popup banner result changed")
            m.addInstructions(hit+3, "invoke-static {p0, v$reg}, $MODERN_UI->fitBanner(Landroid/app/Activity;Ljava/lang/Object;)V")
        }
        // Settings and Default Settings share this Activity (including all isolation subclasses).
        // Hook after the original banner field assignment: no changes to service initialization.
        val settingsOwner = "${APP}SettingsActivity;"
        for ((event, params) in listOf(
            "onCreate" to listOf("Landroid/os/Bundle;"),
            "onResume" to emptyList<String>(),
            "onConfigurationChanged" to listOf("Landroid/content/res/Configuration;")
        )) {
            val m = method(settingsOwner, event, params, "V")
            val si = m.implementation!!.instructions.toList()
            val hit = si.indices.singleOrNull { si[it].call("Lg2/c;", "a", listOf("Landroid/app/Activity;", "Z", "I", BANNER), BANNER) }
                ?: fail("Settings banner result missing: $event")
            val reg = (si[hit+1] as? OneRegisterInstruction)?.registerA ?: fail("Settings banner register missing")
            val expected = if(event == "onResume") 0 else if(event == "onCreate") 7 else 3
            val expectedRegs = if(event == "onCreate") 8 else 4
            guard(reg == expected && m.implementation!!.registerCount == expectedRegs &&
                si[hit+1].opcode == Opcode.MOVE_RESULT_OBJECT && si[hit+2].opcode == Opcode.IPUT_OBJECT &&
                si[hit+3].opcode == Opcode.RETURN_VOID, "Settings banner assignment changed: $event")
            m.addInstructions(hit+3, "invoke-static {p0, v$reg}, $MODERN_UI->fitBanner(Landroid/app/Activity;Ljava/lang/Object;)V\n" +
                "invoke-static/range {p0 .. p0}, $MODERN_UI->decorateSettings(Landroid/app/Activity;)V")
        }
        // The shared PreferenceGroupAdapter completes the actual subclass's native binding first.
        // v4 = holder, v5 = preference, v0/v1 are dead after the last call. Read the verified itemView field.
        val adapter = method("Lz0/y;", "onBindViewHolder", listOf("Landroidx/recyclerview/widget/m1;", "I"), "V")
        val pi = adapter.implementation!!.instructions.toList()
        val bind = pi.indices.singleOrNull { pi[it].call("Landroidx/preference/Preference;", "p", listOf("Lz0/g0;"), "V") }
            ?: fail("Preference binding missing")
        val bindRegs = pi[bind] as? FiveRegisterInstruction ?: fail("Preference binding registers missing")
        guard(adapter.implementation!!.registerCount == 6 && bindRegs.registerC == 5 && bindRegs.registerD == 4 &&
            bind == pi.lastIndex-1 && pi.last().opcode == Opcode.RETURN_VOID, "Preference adapter tail changed")
        adapter.addInstructions(bind+1, """
            iget-object v0, v4, Landroidx/recyclerview/widget/m1;->itemView:Landroid/view/View;
            instance-of v1, v5, Landroidx/preference/PreferenceCategory;
            invoke-static {v0, v1}, $MODERN_UI->decoratePreference(Landroid/view/View;Z)V
        """.trimIndent())
        // Manager and Log screens use the same toolbar/coordinator/banner structure as Settings.
        // Keep original service and lifecycle calls; decorate only after the banner result is stored.
        for (owner in listOf("${APP}ManageActivity;", "${APP}LogActivity;")) {
            for ((event, params) in listOf(
                "onCreate" to listOf("Landroid/os/Bundle;"),
                "onResume" to emptyList<String>(),
                "onConfigurationChanged" to listOf("Landroid/content/res/Configuration;")
            )) {
                val m = method(owner, event, params, "V")
                val li = m.implementation!!.instructions.toList()
                val hit = li.indices.singleOrNull { li[it].call("Lg2/c;", "a", listOf("Landroid/app/Activity;", "Z", "I", BANNER), BANNER) }
                    ?: fail("Library banner result missing: $owner.$event")
                val reg = (li[hit+1] as? OneRegisterInstruction)?.registerA ?: fail("Library banner register missing")
                val expected = if(event == "onResume") 0 else if(event == "onCreate") 4 else 3
                guard(reg == expected && m.implementation!!.registerCount == (if(event == "onCreate") 5 else 4) &&
                    li[hit+1].opcode == Opcode.MOVE_RESULT_OBJECT && li[hit+2].opcode == Opcode.IPUT_OBJECT &&
                    li[hit+3].opcode == Opcode.RETURN_VOID, "Library banner assignment changed: $owner.$event")
                m.addInstructions(hit+3, "invoke-static {p0, v$reg}, $MODERN_UI->fitBanner(Landroid/app/Activity;Ljava/lang/Object;)V\n" +
                    "invoke-static/range {p0 .. p0}, $MODERN_UI->decorateLibrary(Landroid/app/Activity;)V")
            }
        }
        // MainActivity has the same toolbar/content/banner IDs but different onCreate control flow.
        // Keep all original intent routing, and only observe the stored banner result.
        for ((event, params) in listOf(
            "onCreate" to listOf("Landroid/os/Bundle;"),
            "onResume" to emptyList<String>(),
            "onConfigurationChanged" to listOf("Landroid/content/res/Configuration;")
        )) {
            val m = method("${APP}MainActivity;", event, params, "V")
            val mi = m.implementation!!.instructions.toList()
            val hit = mi.indices.singleOrNull { mi[it].call("Lg2/c;", "a", listOf("Landroid/app/Activity;", "Z", "I", BANNER), BANNER) }
                ?: fail("Main banner result missing: $event")
            val reg = (mi[hit+1] as? OneRegisterInstruction)?.registerA ?: fail("Main banner register missing")
            val expected = if(event == "onConfigurationChanged") 3 else 0
            guard(reg == expected && m.implementation!!.registerCount == (if(event == "onCreate") 5 else 4) &&
                mi[hit+1].opcode == Opcode.MOVE_RESULT_OBJECT && mi[hit+2].opcode == Opcode.IPUT_OBJECT,
                "Main banner assignment changed: $event")
            m.addInstructions(hit+3, "invoke-static {p0, v$reg}, $MODERN_UI->fitBanner(Landroid/app/Activity;Ljava/lang/Object;)V\n" +
                "invoke-static/range {p0 .. p0}, $MODERN_UI->decorateMain(Landroid/app/Activity;)V")
        }
        // The shared adapter has four distinct holder constructors. Only decorate manager/log holders;
        // leave the fourth (schedule editor) untouched. v5 is the original inflated row in all three paths.
        val libraryAdapter = method("Lg2/g1;", "onCreateViewHolder", listOf("Landroid/view/ViewGroup;", "I"), "Landroidx/recyclerview/widget/m1;")
        val ci = libraryAdapter.implementation!!.instructions.toList()
        guard(libraryAdapter.implementation!!.registerCount == 7, "Library holder register count changed")
        val hooks = listOf(
            Triple("Lg2/u3;", listOf("${APP}SystemWidgetSlotFragment;", "Landroid/view/View;"), "decorateSystemSlot"),
            Triple("Lg2/h1;", listOf("Landroid/view/View;"), "decorateLogEntry"),
            Triple("Lg2/k5;", listOf("${APP}WidgetSourceFragment;", "Landroid/view/View;"), "decorateSourceEntry")
        ).map { (owner, params, hook) ->
            val idx = ci.indices.singleOrNull { ci[it].call(owner, "<init>", params, "V") }
                ?: fail("Library holder constructor missing: $owner")
            val regs = ci[idx] as? FiveRegisterInstruction ?: fail("Library holder constructor registers missing")
            guard(regs.registerC == 6 && (if(params.size == 1) regs.registerD else regs.registerE) == 5 &&
                ci[idx].opcode == Opcode.INVOKE_DIRECT && ci[idx+1].opcode == Opcode.RETURN_OBJECT &&
                (ci[idx+1] as? OneRegisterInstruction)?.registerA == 6, "Library holder constructor tail changed: $owner")
            idx to hook
        }
        for ((idx, hook) in hooks.sortedByDescending { it.first }) {
            libraryAdapter.addInstructions(idx+1, "invoke-static/range {v5 .. v5}, $MODERN_UI->$hook(Landroid/view/View;)V")
        }
        // Stock source holder restores its cached ColorDrawable on drag selection. Replace
        // only the active branch's background call; original inactive branch and elevation stay intact.
        val sourceDrag = method("Lg2/k5;", "a", listOf("Z"), "V")
        val dragIns = sourceDrag.implementation!!.instructions.toList()
        val activeDrag = dragIns.indexAtCodeUnit(6)
        val clearDrag = dragIns.indexAtCodeUnit(17)
        val dragRegisters = dragIns[activeDrag] as? FiveRegisterInstruction ?: fail("Source drag registers missing")
        guard(sourceDrag.implementation!!.registerCount == 3 &&
            dragIns[activeDrag].call("Landroid/view/View;", "setBackgroundColor", listOf("I"), "V") &&
            dragIns[clearDrag].call("Landroid/view/View;", "setBackgroundColor", listOf("I"), "V") &&
            dragRegisters.registerC == 2 && dragRegisters.registerD == 0, "Source drag background changed")
        sourceDrag.replaceInstruction(activeDrag, "invoke-static {v2, v0}, $MODERN_UI->decorateSourceDrag(Landroid/view/View;I)V")
        // Shared AppCompat AlertDialog onCreate builds the native title, content, list and buttons.
        // p0 is the dialog receiver (v17); use invoke-static/range. Replace the final return
        // so branches targeting it also execute the hook. This covers the Configure save/discard
        // confirmation and other native AppCompat alerts without changing any button listener.
        val alert = method("Lg/j;", "onCreate", listOf("Landroid/os/Bundle;"), "V")
        val alertIns = alert.implementation!!.instructions.toList()
        val alertReturn = alertIns.indexAtCodeUnit(846)
        guard(alert.implementation!!.registerCount == 19 && alertIns.first().call("Lg/l0;", "onCreate", listOf("Landroid/os/Bundle;"), "V") &&
            alertIns.count { it.opcode == Opcode.RETURN_VOID } == 1 && alertReturn == alertIns.lastIndex && alertIns[alertReturn].opcode == Opcode.RETURN_VOID &&
            alertIns.count { it.call("Landroid/widget/TextView;", "setCompoundDrawables", List(4) { "Landroid/graphics/drawable/Drawable;" }, "V") } == 3,
            "AppCompat alert layout changed")
        // AppCompat assigns ABSOLUTE compound drawables. Resize at the exact native call,
        // before the shared dialog decorator; no additional registers or changed listeners.
        val actionDrawableArgs = listOf("Landroid/widget/TextView;") + List(4) { "Landroid/graphics/drawable/Drawable;" }
        for ((offset, expected) in listOf(310 to listOf(7,10,15,15,15), 370 to listOf(10,15,14,14,14), 432 to listOf(8,9,10,10,10))) {
            val actionIndex = alertIns.indexAtCodeUnit(offset)
            val args = alertIns[actionIndex] as? FiveRegisterInstruction ?: fail("Alert action icon registers missing")
            val regs = listOf(args.registerC,args.registerD,args.registerE,args.registerF,args.registerG)
            guard(args.registerCount == 5 && regs == expected && alertIns[actionIndex].call("Landroid/widget/TextView;", "setCompoundDrawables", actionDrawableArgs.drop(1), "V"), "Alert action icon changed at $offset")
            val registerText = regs.joinToString(", ") { "v$it" }
            alert.replaceInstruction(actionIndex, "invoke-static {$registerText}, Lwidgetify/extension/DialogIcons;->setAbsolute(${actionDrawableArgs.joinToString("")})V")
        }
        alert.replaceInstruction(alertReturn, "invoke-static/range {p0 .. p0}, $MODERN_UI->decorateAppCompatDialog(Landroid/app/Dialog;)V")
        alert.addInstructions(alertReturn+1, "return-void")
        // WebView JS alert/confirm/prompt uses a platform AlertDialog rather than AppCompat.
        val jsAlert = method("Lg2/j3;", "a", listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Landroid/webkit/JsResult;", "Landroid/webkit/JsPromptResult;", "Z"), "Z")
        val ji = jsAlert.implementation!!.instructions.toList()
        val jsShow = ji.indexAtCodeUnit(188)
        val jsRegs = ji[jsShow] as? FiveRegisterInstruction ?: fail("Web dialog show registers missing")
        guard(ji[jsShow].call("Landroid/app/Dialog;", "show", emptyList(), "V") && jsRegs.registerCount == 1 && jsRegs.registerC == 6, "Web dialog show changed")
        jsAlert.addInstructions(jsShow+1, "invoke-static/range {v6 .. v6}, $MODERN_UI->decorateNativeDialog(Landroid/app/Dialog;)V")
        // Shared Material snackbar layout: retain native insets/animation/dismiss callbacks.
        val snack = method("Lw3/j;", "onAttachedToWindow", emptyList(), "V")
        val si = snack.implementation!!.instructions.toList()
        val snackReturn = si.indexAtCodeUnit(43)
        guard(snack.implementation!!.registerCount == 4 && si.first().call("Landroid/widget/FrameLayout;", "onAttachedToWindow", emptyList(), "V") &&
            si.count { it.opcode == Opcode.RETURN_VOID } == 1 && snackReturn == si.lastIndex && si[snackReturn].opcode == Opcode.RETURN_VOID,
            "Snackbar attach path changed")
        snack.replaceInstruction(snackReturn, "invoke-static/range {p0 .. p0}, $MODERN_UI->decorateSnackbar(Landroid/view/View;)V")
        snack.addInstructions(snackReturn+1, "return-void")
        // Both StandardMenuPopup and CascadingMenuPopup instantiate this dedicated subclass.
        // StandardMenuPopup shows once BEFORE attaching the menu adapter: styling in show()
        // conditional on the adapter is too late because PopupWindow already built its decor.
        val menuCtor = method("Landroidx/appcompat/widget/u2;", "<init>", listOf("Landroid/content/Context;", "I", "I"), "V")
        val menuCtorIns = menuCtor.implementation!!.instructions.toList()
        guard(menuCtor.implementation!!.registerCount == 5 && menuCtorIns.size == 3 &&
            menuCtorIns[1].call("Landroidx/appcompat/widget/o2;", "<init>", listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I", "I"), "V") &&
            menuCtorIns.last().opcode == Opcode.RETURN_VOID, "MenuPopupWindow constructor changed")
        menuCtor.addInstructions(menuCtorIns.lastIndex, """
            iget-object v0, p0, Landroidx/appcompat/widget/o2;->B:Landroidx/appcompat/widget/f0;
            invoke-static {v0, p1}, $MODERN_UI->decorateOverflowWindow(Landroid/widget/PopupWindow;Landroid/content/Context;)V
        """.trimIndent())
        val menuList = method("Landroidx/appcompat/widget/u2;", "p", listOf("Landroid/content/Context;", "Z"), "Landroidx/appcompat/widget/b2;")
        val menuListIns = menuList.implementation!!.instructions.toList()
        guard(menuList.implementation!!.registerCount == 4 && menuListIns.last().opcode == Opcode.RETURN_OBJECT &&
            (menuListIns.last() as? OneRegisterInstruction)?.registerA == 0 &&
            menuListIns[menuListIns.lastIndex-1].call("Landroidx/appcompat/widget/t2;", "setHoverListener", listOf("Landroidx/appcompat/widget/p2;"), "V"), "MenuPopupWindow list factory changed")
        menuList.addInstructions(menuListIns.lastIndex, "invoke-static {v0}, $MODERN_UI->decorateOverflowList(Landroid/widget/ListView;)V")
        // Direct adapter hook after native binding, including recycled and disabled rows.
        val row = method("Ll/l;", "getView", listOf("I", "Landroid/view/View;", "Landroid/view/ViewGroup;"), "Landroid/view/View;")
        val ri = row.implementation!!.instructions.toList()
        guard(ri.last().opcode == Opcode.RETURN_OBJECT && (ri.last() as? OneRegisterInstruction)?.registerA == 7 &&
            ri[ri.lastIndex-1].call("Ll/e0;", "c", listOf("Ll/r;"), "V"), "Native overflow adapter changed")
        row.replaceInstruction(ri.lastIndex, "invoke-static {v7}, $MODERN_UI->decorateOverflowRow(Landroid/view/View;)V")
        row.addInstructions(ri.lastIndex+1, "return-object v7")

    }
}


private const val START_SCREEN = "Lwidgetify/extension/StartScreen;"


@Suppress("unused")
val enhancedWidgetAppearancePatch = patch(
    name = "Enhanced widget appearance",
    description = "Adds optional per-widget subtitle format, alignment, background, size, rounded clipping and border on Android 12+, preserving native capture and widget actions.",
    default = false
) {
    category("02 Appearance")
    compatibleWith(target)
    extendWith("extensions/widgetify-widget-appearance.mpe")
    execute {
        // No new resource IDs: these reserved framework IDs are absent from the
        // stock widget containers and their included layouts. No changes to native
        // subtitle resources or the original inner widget IDs.
        val rv = "Landroid/widget/RemoteViews;"
        val context = "Landroid/content/Context;"
        val widget = "${APP}Widget;"
        val m = method(widget, "f", listOf("I", context, "Ljava/lang/String;"), "V")
        val ins = m.implementation!!.instructions.toList()
        val joins = ins.indices.filter { i ->
            val call = ins[i] as? FiveRegisterInstruction
            call != null && call.registerC == 1 && call.registerD == 0 &&
                (ins[i].call("Lg2/g5;", "c", listOf(context,"I"), "Lg2/f5;") && call.registerCount == 2)
        }
        guard(m.implementation!!.registerCount == 32 && joins.size == 2, "Widget appearance publish joins changed")
        val join = joins.last()
        guard(ins[join-1].call(rv,"setViewPadding",listOf("I","I","I","I","I"),"V") &&
            ins[join+1].opcode == Opcode.MOVE_RESULT_OBJECT, "Widget appearance subtitle join changed")
        // Both hidden and visible subtitle branches converge here. Replace the
        // branch target, then reinsert the original repository call immediately
        // before its move-result. v1=context, v0=slot, v14=parent, v4=text/null.
        m.replaceInstruction(join, "invoke-static {v1, v0, v14, v4}, $WIDGET_APPEARANCE->apply(${context}I${rv}Ljava/lang/String;)V")
        m.addInstructions(join+1, "invoke-static {v1, v0}, Lg2/g5;->c(${context}I)Lg2/f5;")

        val popup = method("${APP}PopupFragment;", "I", listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;"), "Landroid/view/View;")
        val pi = popup.implementation!!.instructions.toList()
        val listeners = pi.indices.filter { pi[it].call("${APP}PopupFragment;", "j0", listOf("I", "Landroid/view/View\$OnClickListener;"), "V") }
        guard(popup.implementation!!.registerCount == 6 && listeners.size == 7 &&
            pi[listeners.last()+1].opcode == Opcode.IGET_OBJECT, "Widget appearance popup changed")
        val layout = pi[pi.indexAtCodeUnit(8)] as? NarrowLiteralInstruction
        guard(layout?.narrowLiteral == 0x7f0d00a7, "Native appearance row template changed")
        popup.addInstructions(listeners.last()+1, """
            iget-object v4, v3, ${APP}PopupFragment;->j0:Landroid/view/View;
            invoke-static {v4}, $WIDGET_APPEARANCE->addMenu(Landroid/view/View;)V
        """.trimIndent())
        method("${APP}PopupActivity;", "b", emptyList(), "Lg2/f5;")
        val route = method("${APP}PopupActivity;", "x", listOf("Landroid/content/Intent;","Z"), "V")
        val routeIns = route.implementation!!.instructions.toList()
        guard(route.implementation!!.registerCount == 12 && routeIns.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "appWidgetId"
        }, "Widget popup slot routing changed")
        // The native router receives both the initial intent and subsequent intents.
        // The data model is shared and its f field is NOT used as a system slot ID.
        route.addInstructions(0,"invoke-static {p0, p1}, $WIDGET_APPEARANCE->recordSlot(Landroid/app/Activity;Landroid/content/Intent;)V")
        val deleted = method(widget,"onDeleted",listOf(context,"[I"),"V")
        guard(deleted.implementation!!.registerCount == 9, "Widget deletion contract changed")
        deleted.addInstructions(0,"invoke-static {p1, p2}, $WIDGET_APPEARANCE->remove(${context}[I)V")

        for (edge in listOf("e0","e4")) for (alpha in listOf("","_a5","_a6","_a7","_a8","_a9")) {
            document("res/layout/widget_container_$edge$alpha.xml").use { doc ->
                val root = doc.documentElement
                val inner = root.childrenNamed("RelativeLayout").singleOrNull() ?: fail("Widget inner layout changed")
                guard(root.tagName == "FrameLayout" && inner.parentNode == root,
                    "Widget container hierarchy changed")
                fun element(tag: String, id: String): Element = doc.createElement(tag).apply {
                    putAndroid("id", "@android:id/$id")
                    putAndroid("layout_width", "match_parent")
                    putAndroid("layout_height", "match_parent")
                }
                val wrapper = element("FrameLayout","custom")
                wrapper.putAndroid("clipChildren","false")
                wrapper.putAndroid("clipToPadding","false")
                root.replaceChild(wrapper,inner)
                wrapper.appendChild(inner)
                val subtitle = element("TextView","text2")
                subtitle.putAndroid("layout_height","wrap_content")
                subtitle.putAndroid("layout_alignParentBottom","true")
                subtitle.putAndroid("layout_alignParentEnd","true")
                subtitle.putAndroid("gravity","end|center_vertical")
                subtitle.putAndroid("textColor","#FFFFFFFF")
                subtitle.putAndroid("textSize","11sp")
                subtitle.putAndroid("includeFontPadding","false")
                subtitle.putAndroid("paddingStart","3dp")
                subtitle.putAndroid("paddingEnd","3dp")
                subtitle.putAndroid("singleLine","true")
                subtitle.putAndroid("ellipsize","end")
                subtitle.putAndroid("shadowColor","#FF000000")
                subtitle.putAndroid("shadowRadius","2")
                subtitle.putAndroid("visibility","gone")
                inner.appendChild(subtitle)
                val border = element("FrameLayout","empty")
                border.putAndroid("visibility","gone")
                border.putAndroid("clickable","false")
                border.putAndroid("focusable","false")
                border.putAndroid("importantForAccessibility","no")
                border.putAndroid("elevation","5dp")
                border.putAndroid("outlineProvider","none")
                wrapper.appendChild(border)
            }
        }
        for (radius in 0..28 step 4) {
            val file = resourceFile("res/drawable/widgetify_appearance_border_$radius.xml",false)
            file.parentFile?.mkdirs()
            file.writeText("""<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle"><solid android:color="#00000000"/><corners android:radius="${radius}dp"/><stroke android:width="1dp" android:color="#FFC65AFF"/></shape>""")
        }
    }
}

@Suppress("unused")
val startScreenCleanupPatch = patch(
    name = "Start screen cleanup",
    description = "Opens a native widget hub instead of the manual, keeps offline help, and replaces the obsolete Google Play badge with the APKPure listing.",
    default = true
) {
    category("02 Appearance")
    compatibleWith(target)
    extendWith("extensions/widgetify-start-screen.mpe")
    execute {
        val owner = "${APP}MainActivity;"
        val entry = method(owner, "v", listOf("Landroid/content/Intent;"), "V")
        val ei = entry.implementation!!.instructions.toList()
        guard(entry.implementation!!.registerCount == 3 &&
            ei.count { it.call("Landroid/webkit/WebView;", "loadUrl", listOf("Ljava/lang/String;"), "V") } == 1 &&
            ei.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "WHATS_NEW" },
            "MainActivity manual routing changed")
        // Called by onCreate after WebView setup and by onNewIntent; original routing remains intact.
        entry.addInstructions(0, "invoke-static/range {p0 .. p1}, $START_SCREEN->onEntry(Landroid/app/Activity;Landroid/content/Intent;)V")
        val menu = method(owner, "onCreateOptionsMenu", listOf("Landroid/view/Menu;"), "Z")
        guard(menu.implementation!!.instructions.any { it.call("Landroid/view/MenuInflater;", "inflate", listOf("I", "Landroid/view/Menu;"), "V") },
            "MainActivity menu inflation changed")
        // Same verified insertion convention as Enhanced diagnostics; distinct menu IDs.
        menu.addInstructions(0, "invoke-static/range {p0 .. p1}, $START_SCREEN->addMenu(Landroid/app/Activity;Landroid/view/Menu;)V")
        // Explicit help links use an action-less Intent in the stock app, just like Home.
        // Tag only the two verified help launches, without changing their original action,
        // component, flags, or startActivity call. The Android compatibility patch edits
        // an earlier constant at the same width, so either patch order remains valid.
        fun markHelpLaunch(m: MutableMethod, offset: Int, contextReg: Int, intentReg: Int, classReg: Int, regs: Int) {
            val ins = m.implementation!!.instructions.toList()
            val i = ins.indexAtCodeUnit(offset)
            val call = ins[i] as? FiveRegisterInstruction ?: fail("Manual launch opcode changed")
            val ctor = ins[i-1] as? FiveRegisterInstruction ?: fail("Manual Intent constructor changed")
            val cls = ins[i-2] as? OneRegisterInstruction ?: fail("Manual target register changed")
            guard(m.implementation!!.registerCount == regs &&
                ins[i].call("Landroid/content/Context;", "startActivity", listOf("Landroid/content/Intent;"), "V") &&
                call.registerCount == 2 && call.registerC == contextReg && call.registerD == intentReg &&
                ins[i-1].call("Landroid/content/Intent;", "<init>", listOf("Landroid/content/Context;", "Ljava/lang/Class;"), "V") &&
                ctor.registerCount == 3 && ctor.registerC == intentReg && ctor.registerD == contextReg && ctor.registerE == classReg &&
                ins[i-2].opcode == Opcode.CONST_CLASS && cls.registerA == classReg &&
                ((ins[i-2] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type == owner,
                "Manual launch contract changed")
            m.addInstructions(i, "invoke-static {v$intentReg}, $START_SCREEN->markManual(Landroid/content/Intent;)V")
        }
        markHelpLaunch(method("Lg2/c1;", "onClick", listOf("Landroid/view/View;"), "V"), 287, 8, 0, 1, 9)
        markHelpLaunch(method("${APP}ConfigureActivity;", "onOptionsItemSelected", listOf("Landroid/view/MenuItem;"), "Z"), 76, 3, 4, 0, 5)
    }
}


private const val MODERN_ANDROID = "Lwidgetify/extension/ModernAndroid;"
private data class ReceiverSite(val owner: String, val name: String, val params: List<String>, val result: String, val count: Int)

private fun migrateAndroidManifest(root: Element) {
    val sdk = root.childrenNamed("uses-sdk").singleOrNull() ?: fail("Missing uses-sdk")
    guard(sdk.android("targetSdkVersion") == "33" && sdk.android("minSdkVersion") == "23", "Unexpected SDK inventory")
    val app = root.childrenNamed("application").singleOrNull() ?: fail("Missing application")
    // UpdateService performs network snapshot synchronization. The four UpdateJobService
    // variants are bound services (no startForeground calls); keep their existing declarations.
    val updater = app.childrenNamed("service").singleOrNull { it.android("name") == "com.binarysmith.webclipwidget.UpdateService" }
        ?: fail("Missing UpdateService")
    guard(updater.android("foregroundServiceType") in setOf("location", "8", "0x00000008", "0x8"), "Unexpected UpdateService type")
    val work = app.childrenNamed("service").singleOrNull { it.android("name") == "androidx.work.impl.foreground.SystemForegroundService" }
        ?: fail("Missing WorkManager service")
    guard(work.android("foregroundServiceType").isEmpty(), "Unexpected WorkManager service type")
    val permission = "android.permission.FOREGROUND_SERVICE_DATA_SYNC"
    if (root.childrenNamed("uses-permission").none { it.android("name") == permission }) {
        val p = root.ownerDocument.createElement("uses-permission")
        p.putAndroid("name", permission)
        root.insertBefore(p, app)
    }
    updater.putAndroid("foregroundServiceType", "dataSync")
    work.putAndroid("foregroundServiceType", "dataSync")
    sdk.putAndroid("targetSdkVersion", "35")
}

@Suppress("unused")
val modernAndroidCompatibilityPatch = patch(
    name = "Modern Android compatibility",
    description = "Migrates Widgetify to target SDK 35 with data-sync foreground services, timeout handling, private runtime-receiver fallback and system-bar insets. Requires runtime regression testing.",
    default = false
) {
    category("01 General")
    compatibleWith(target)
    extendWith("extensions/widgetify-modern-android.mpe")
    execute {
        val receiverParams = listOf("Landroid/content/BroadcastReceiver;", "Landroid/content/IntentFilter;")
        val receiverSites = listOf(
            ReceiverSite("Lcom/applovin/exoplayer2/ay;", "<init>", listOf("Landroid/content/Context;", "Landroid/os/Handler;", "Lcom/applovin/exoplayer2/ay\$a;"), "V", 1),
            ReceiverSite("Lcom/applovin/exoplayer2/b/e;", "a", listOf("Landroid/content/Context;"), "Lcom/applovin/exoplayer2/b/e;", 1),
            ReceiverSite("Lcom/applovin/exoplayer2/b;", "a", listOf("Z"), "V", 1),
            ReceiverSite("Lcom/applovin/exoplayer2/l/w;", "<init>", listOf("Landroid/content/Context;"), "V", 1),
            ReceiverSite("Lcom/applovin/impl/sdk/SessionTracker;", "<init>", listOf("Lcom/applovin/impl/sdk/n;"), "V", 1),
            ReceiverSite("Lcom/applovin/impl/sdk/network/d;", "<init>", listOf("Landroid/content/Context;"), "V", 1),
            ReceiverSite("Lcom/applovin/impl/sdk/o;", "v", emptyList(), "Lcom/applovin/impl/sdk/o\$c;", 1),
            ReceiverSite("Lcom/google/android/gms/ads/internal/util/zzcg;", "zzb", listOf("Landroid/content/Context;"), "V", 1),
            ReceiverSite("Lcom/google/android/gms/ads/internal/util/zzcg;", "zzc", listOf("Landroid/content/Context;", "Landroid/content/BroadcastReceiver;", "Landroid/content/IntentFilter;"), "V", 1),
            ReceiverSite("Lcom/google/android/gms/ads/internal/util/zzs;", "zzi", listOf("Landroid/content/Context;"), "Z", 1),
            ReceiverSite("Lcom/google/android/gms/ads/internal/util/zzs;", "zzj", listOf("Landroid/content/Context;"), "Z", 1),
            ReceiverSite("Lcom/google/android/gms/internal/ads/cq1;", "<init>", listOf("Landroid/content/Context;", "Landroid/os/Handler;", "Lcom/google/android/gms/internal/ads/zo1;"), "V", 1),
            ReceiverSite("Lcom/google/android/gms/internal/ads/iw;", "d", listOf("Landroid/content/Context;"), "V", 1),
            ReceiverSite("Lcom/google/android/gms/internal/ads/j8;", "<init>", listOf("Landroid/content/Context;"), "V", 1),
            ReceiverSite("Lcom/google/android/gms/internal/ads/jy;", "call", emptyList(), "Ljava/lang/Object;", 1),
            ReceiverSite("Lcom/google/android/gms/internal/ads/r8;", "e", listOf("Landroid/view/View;"), "V", 1),
            ReceiverSite("Lcom/iab/omid/library/applovin/utils/e;", "a", listOf("Landroid/content/Context;"), "V", 1),
            ReceiverSite("Lcom/iab/omid/library/ironsrc/utils/e;", "a", listOf("Landroid/content/Context;"), "V", 1),
            ReceiverSite("Lcom/ironsource/environment/h;", "e", listOf("Landroid/content/Context;"), "Z", 1),
            ReceiverSite("Lcom/ironsource/environment/h;", "f", listOf("Landroid/content/Context;"), "I", 1),
            ReceiverSite("Lcom/ironsource/environment/h;", "v", listOf("Landroid/content/Context;"), "I", 1),
            ReceiverSite("Lcom/ironsource/mediationsdk/utils/f;", "c", emptyList(), "I", 1),
            ReceiverSite("Lg/g0;", "i", emptyList(), "V", 1),
            ReceiverSite("Lg4/a;", "b", emptyList(), "V", 1),
            ReceiverSite("Ls2/f;", "w", listOf("Landroid/content/Context;"), "Z", 1),
            ReceiverSite("Ls2/f;", "x", listOf("Landroid/content/Context;"), "Z", 1),
            ReceiverSite("Lcom/applovin/impl/sdk/h;", "b", emptyList(), "V", 1),
            ReceiverSite("Lcom/google/android/gms/internal/ads/nl0;", "<init>", listOf("Landroid/content/Context;"), "V", 1),
            ReceiverSite("Lcom/ironsource/mediationsdk/i0;", "a", listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", 1),
            ReceiverSite("Lcom/ironsource/sdk/service/Connectivity/a;", "a", listOf("Landroid/content/Context;"), "V", 1),
            ReceiverSite("Lz1/d;", "d", emptyList(), "V", 1),
            ReceiverSite("Lcom/ironsource/mediationsdk/b1;", "a", listOf("Landroid/content/Context;", "Z"), "V", 1),
            ReceiverSite("Lcom/ironsource/mediationsdk/f4;", "a", listOf("Landroid/content/Context;", "Z"), "V", 1),
            ReceiverSite("Lz1/a;", "h", emptyList(), "Ljava/lang/Boolean;", 3),
        )
        // Validate each legacy call; leave already-flagged and permission-protected overloads alone.
        for (site in receiverSites) {
            val m = method(site.owner, site.name, site.params, site.result)
            val ins = m.implementation!!.instructions.toList()
            val hits = ins.indices.filter { ins[it].call("Landroid/content/Context;", "registerReceiver", receiverParams, "Landroid/content/Intent;") }
            guard(hits.size == site.count, "Receiver inventory changed: ${site.owner}.${site.name}")
            for (i in hits.asReversed()) {
                val r = ins[i] as? FiveRegisterInstruction ?: fail("Receiver register format changed")
                guard(ins[i].opcode == Opcode.INVOKE_VIRTUAL && r.registerCount == 3, "Receiver call changed")
                m.replaceInstruction(i, "invoke-static {v${r.registerC}, v${r.registerD}, v${r.registerE}}, $MODERN_ANDROID->registerReceiver(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;")
            }
        }
        val updater = method("${APP}UpdateService;", "onCreate", emptyList(), "V")
        val u = updater.implementation!!.instructions.toList()
        val ui = u.indices.singleOrNull { u[it].call("Landroid/app/Service;", "startForeground", listOf("I", "Landroid/app/Notification;"), "V") } ?: fail("UpdateService foreground entry changed")
        val ur = u[ui] as? FiveRegisterInstruction ?: fail("UpdateService foreground registers missing")
        guard(u[ui].opcode == Opcode.INVOKE_VIRTUAL && ur.registerCount == 3, "UpdateService foreground call changed")
        updater.replaceInstruction(ui, "invoke-static {v${ur.registerC}, v${ur.registerD}, v${ur.registerE}}, $MODERN_ANDROID->startForeground(Landroid/app/Service;ILandroid/app/Notification;)V")
        // Existing tryWakeUp failure path already returns false to UpdateWorker, which schedules
        // the original Updater work instead. Keep that fallback and log the actual failure class.
        val wake = method("${APP}UpdateService;", "d", listOf("Landroid/content/Context;", "Z"), "Z")
        val wi = wake.implementation!!.instructions.toList()
        val helper = "Lcom/google/android/gms/ads/internal/util/a;"
        val hit = wi.indices.singleOrNull { wi[it].call(helper, "u", listOf("Landroid/content/Context;", "Landroid/content/Intent;"), "V") } ?: fail("UpdateService start helper missing")
        val wr = wi[hit] as? FiveRegisterInstruction ?: fail("UpdateService start registers missing")
        guard(wi[hit].opcode == Opcode.INVOKE_STATIC && wr.registerCount == 2 && method(helper, "u", listOf("Landroid/content/Context;", "Landroid/content/Intent;"), "V").implementation!!.instructions.first().call("Landroid/content/Context;", "startForegroundService", listOf("Landroid/content/Intent;"), "Landroid/content/ComponentName;"), "UpdateService helper changed")
        wake.replaceInstruction(hit, "invoke-static {v${wr.registerC}, v${wr.registerD}}, $MODERN_ANDROID->startUpdateService(Landroid/content/Context;Landroid/content/Intent;)V")
        // WorkManager's old 3-argument foreground call may specify type NONE on Android 14+.
        val work = method("La2/g;", "a", listOf("Landroid/app/Service;", "I", "Landroid/app/Notification;", "I"), "V")
        val workIns = work.implementation!!.instructions.toList()
        guard(workIns.first().call("Landroid/app/Service;", "startForeground", listOf("I", "Landroid/app/Notification;", "I"), "V") && work.implementation!!.registerCount == 4, "WorkManager foreground bridge changed")
        work.replaceInstruction(0, "invoke-static/range {p0 .. p3}, $MODERN_ANDROID->startWorkForeground(Landroid/app/Service;ILandroid/app/Notification;I)V")
        // API 35 timeout callbacks. Stop the service, preserving the original onDestroy cleanup.
        for (owner in listOf("${APP}UpdateService;", "Landroidx/work/impl/foreground/SystemForegroundService;")) {
            val cls = mutableClassDefBy(owner)
            guard(cls.methods.none { it.name == "onTimeout" && it.parameterTypes.map { p -> p.toString() } == listOf("I", "I") }, "Existing timeout handler: $owner")
            val timeout = MutableMethod(ImmutableMethod(owner, "onTimeout",
                listOf(ImmutableMethodParameter("I", null, null), ImmutableMethodParameter("I", null, null)),
                "V", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(3)))
            timeout.addInstructions(0, "invoke-static {p0, p1, p2}, $MODERN_ANDROID->onTimeout(Landroid/app/Service;II)V\nreturn-void")
            cls.methods.add(timeout)
        }
        val app = method("${APP}TheApplication;", "onCreate", emptyList(), "V")
        guard(app.implementation!!.instructions.first().call("Landroid/app/Application;", "onCreate", emptyList(), "V"), "Application entry changed")
        app.addInstructions(1, "invoke-static/range {p0 .. p0}, $MODERN_ANDROID->install(Landroid/app/Application;)V")
        document("AndroidManifest.xml").use { doc -> migrateAndroidManifest(doc.documentElement) }
    }
}


private const val SECURE_WEBVIEW = "Lwidgetify/extension/SecureWebView;"

@Suppress("unused")
val secureWebViewPatch = patch(
    name = "Secure WebView",
    description = "Rejects invalid TLS certificates and saved SSL overrides, blocks mixed content and local file/content access, denies automatic web permissions and Safe Browsing overrides. Optional strict policy; may affect some sites.",
    default = false
) {
    category("01 General")
    compatibleWith(target)
    extendWith("extensions/widgetify-secure-webview.mpe")
    execute {
        val web = "Landroid/webkit/WebView;"
        val settings = "Landroid/webkit/WebSettings;"
        val handler = "Landroid/webkit/SslErrorHandler;"
        val error = "Landroid/net/http/SslError;"
        val owner = "Lg2/q3;"
        val view = "${APP}SnapshottingWebView;"
        // Original callback builds a replayable SSL decision (including proceed).
        // Remove its entire body; incoming p1..p3 = v12..v14, all typed at entry.
        val ssl = method(owner, "onReceivedSslError", listOf(web, handler, error), "V")
        val si = ssl.implementation!!.instructions.toList()
        guard(ssl.implementation!!.registerCount == 15 && ssl.implementation!!.tryBlocks.isEmpty() &&
            si[si.indexAtCodeUnit(4)].call(error, "getPrimaryError", emptyList(), "I") &&
            si[si.indexAtCodeUnit(116)].call(view, "a", listOf(view,"Ljava/lang/String;","Ljava/lang/String;","Ljava/lang/String;","I","Ljava/lang/String;","Ljava/lang/String;","I","Lg2/r3;"), "V") &&
            si.last().opcode == Opcode.RETURN_VOID, "SSL replay callback changed")
        ssl.removeInstructions(0, si.size)
        ssl.addInstructions(0, "invoke-static {p1, p2, p3}, $SECURE_WEBVIEW->rejectSsl($web$handler$error)V\nreturn-void")
        // Defense in depth: only replace the SSL arm of the merged native replay class.
        val replay = method("Lb2/c;", "b", listOf("Ljava/lang/String;","Ljava/lang/String;"), "V")
        val ri = replay.implementation!!.instructions.toList()
        val rp = ri.indexAtCodeUnit(20)
        val rr = ri[rp] as? FiveRegisterInstruction ?: fail("SSL replay register format changed")
        guard(ri[rp].call(handler,"proceed",emptyList(),"V") && rr.registerCount == 1 && rr.registerC == 2, "SSL replay proceed changed")
        replay.replaceInstruction(rp, "invoke-virtual {v2}, $handler->cancel()V")

        // Both primary/capture and secondary popup WebView initializers. Preserve JavaScript,
        // cookies, native user-agent, DOM storage and existing zoom/capture settings.
        val primary = method(view,"h",listOf("Ljava/lang/String;","I","I","F","I","I","Z","Z","Z","Ljava/lang/String;","Ljava/lang/String;"),"V")
        val popup = method(view,"c",listOf(view),web)
        for ((m, offsets, receiver) in listOf(Triple(primary,listOf(79,82,128,72),0), Triple(popup,listOf(96,99,147,88),4))) {
            val ins = m.implementation!!.instructions.toList()
            guard(m.implementation!!.registerCount == if (m == primary) 12 else 11, "WebView init registers changed")
            val signatures = listOf(Triple("setAllowFileAccess","denyFileAccess","Z"),Triple("setAllowContentAccess","denyContentAccess","Z"),Triple("setMixedContentMode","blockMixedContent","I"))
            for ((n, signature) in signatures.withIndex()) {
                val (native, replacement, type) = signature
                val i = ins.indexAtCodeUnit(offsets[n]); val r = ins[i] as? FiveRegisterInstruction ?: fail("WebSettings register format changed")
                guard(ins[i].opcode == Opcode.INVOKE_VIRTUAL && ins[i].call(settings,native,listOf(type),"V") && r.registerCount == 2 && r.registerC == (if (m == primary) 4 else 5), "WebSettings call changed: $native")
                m.replaceInstruction(i,"invoke-static {v${r.registerC}, v${r.registerD}}, $SECURE_WEBVIEW->$replacement($settings$type)V")
            }
            val i = ins.indexAtCodeUnit(offsets[3]); val r = ins[i] as? FiveRegisterInstruction ?: fail("WebView register format changed")
            guard(ins[i].call(web,"getSettings",emptyList(),settings) && r.registerCount == 1 && r.registerC == receiver, "WebView init changed")
            // Primary navigation is already guarded by loadUrl/reload below. Popup uses a plain WebView.
            if (m == popup) m.addInstructions(i,"invoke-static {v$receiver}, $SECURE_WEBVIEW->clearSsl($web)V")
        }
        // Clear previously accepted SSL decisions before explicit navigations and reloads too.
        for ((name, params, regs) in listOf(Triple("loadUrl",listOf("Ljava/lang/String;"),3), Triple("reload",emptyList<String>(),3))) {
            val m = method(view,name,params,"V"); val ins = m.implementation!!.instructions.toList()
            guard(m.implementation!!.registerCount == regs && ins.any { it.call(web,name,params,"V") }, "WebView navigation changed: $name")
            m.addInstructions(0,"invoke-static/range {p0 .. p0}, $SECURE_WEBVIEW->clearSsl($web)V")
        }
        // Restoring a saved WebView state can bypass loadUrl/reload. Clear before restoring it too.
        val state = method(view,"onRestoreInstanceState",listOf("Landroid/os/Parcelable;"),"V")
        val stateIns = state.implementation!!.instructions.toList()
        guard(state.implementation!!.registerCount == 4 && stateIns[stateIns.indexAtCodeUnit(28)].call(web,"restoreState",listOf("Landroid/os/Bundle;"),"Landroid/webkit/WebBackForwardList;"), "WebView restore state changed")
        state.addInstructions(0,"invoke-static/range {p0 .. p0}, $SECURE_WEBVIEW->clearSsl($web)V")
        // Merged ChromeClient also serves an ad-SDK case. Change only native app grant arms.
        val chrome = "Lg2/j3;"
        val permission = "Landroid/webkit/PermissionRequest;"
        val pm = method(chrome,"onPermissionRequest",listOf(permission),"V")
        val pi = pm.implementation!!.instructions.toList(); val ip = pi.indexAtCodeUnit(15)
        val pr = pi[ip] as? FiveRegisterInstruction ?: fail("Permission grant registers changed")
        guard(pm.implementation!!.registerCount == 3 && pi[ip].call(permission,"grant",listOf("[Ljava/lang/String;"),"V") && pr.registerCount == 2 && pr.registerC == 2 && pr.registerD == 0, "Permission grant branch changed")
        pm.replaceInstruction(ip,"invoke-static {v2, v0}, $SECURE_WEBVIEW->denyPermission($permission[Ljava/lang/String;)V")
        val geo = "Landroid/webkit/GeolocationPermissions\$Callback;"
        val gm = method(chrome,"onGeolocationPermissionsShowPrompt",listOf("Ljava/lang/String;",geo),"V")
        val gi = gm.implementation!!.instructions.toList(); val ig = gi.indexAtCodeUnit(58)
        val gr = gi[ig] as? FiveRegisterInstruction ?: fail("Geolocation registers changed")
        guard(gm.implementation!!.registerCount == 7 && gi[ig].call(geo,"invoke",listOf("Ljava/lang/String;","Z","Z"),"V") && gr.registerCount == 4 && gr.registerC == 6 && gr.registerD == 5 && gr.registerE == 0 && gr.registerF == 1, "Geolocation grant branch changed")
        gm.replaceInstruction(ig,"invoke-static {v6, v5, v0, v1}, $SECURE_WEBVIEW->denyLocation(${geo}Ljava/lang/String;ZZ)V")

        // API 27+ Safe Browsing: use the already present platform bridge to backToSafety(false).
        // Neither this callback nor replay may proceed. Do not alter shared SDK bridge methods.
        val safe = "Landroid/webkit/SafeBrowsingResponse;"
        val request = "Landroid/webkit/WebResourceRequest;"
        val bridge = "Lcom/google/android/gms/internal/ads/kp;"
        val back = method(bridge,"c",listOf(safe),"V").implementation!!.instructions.toList()
        guard(back.any { it.call(safe,"backToSafety",listOf("Z"),"V") }, "Safe Browsing deny bridge changed")
        val sm = method(owner,"onSafeBrowsingHit",listOf(web,request,"I",safe),"V")
        val bi = sm.implementation!!.instructions.toList()
        guard(sm.implementation!!.registerCount == 16 && sm.implementation!!.tryBlocks.isEmpty() && bi[bi.indexAtCodeUnit(6)].call("Landroid/webkit/WebViewClient;","onSafeBrowsingHit",listOf(web,request,"I",safe),"V") && bi.last().opcode == Opcode.RETURN_VOID, "Safe Browsing callback changed")
        sm.removeInstructions(0,bi.size)
        sm.addInstructions(0,"invoke-static {p4}, $bridge->c($safe)V\ninvoke-static {p3}, $SECURE_WEBVIEW->safeBrowsingBlocked(I)V\nreturn-void")
        val sr = method("Lb2/e;","b",listOf("Ljava/lang/String;","Ljava/lang/String;"),"V")
        val sri = sr.implementation!!.instructions.toList(); val ix = sri.indexAtCodeUnit(22)
        val srr = sri[ix] as? FiveRegisterInstruction ?: fail("Safe Browsing replay registers changed")
        guard(sri[ix].call(bridge,"e",listOf(safe),"V") && srr.registerCount == 1 && srr.registerC == 1, "Safe Browsing replay changed")
        sr.replaceInstruction(ix,"invoke-static {v1}, $bridge->c($safe)V")
    }
}
