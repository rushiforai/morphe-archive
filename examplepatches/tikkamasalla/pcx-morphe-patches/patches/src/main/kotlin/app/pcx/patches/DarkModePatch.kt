package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import org.w3c.dom.Element

/** Light activity themes the manifest uses (AppTheme and its Widget children inherit from AppTheme). */
private val LIGHT_THEMES = listOf(
    // manifest activity themes
    "AppTheme", "Theme.AppTour", "FwPlayerPagerPlayerActivity", "DialogActivity",
    // light dialog/bottom-sheet windows the app opens (AppTheme.Widget.Dialog.* inherit from the first)
    "AppTheme.Widget.Dialog", "Theme.Design.Light.BottomSheetDialog",
)

private val darkThemesPatch = resourcePatch(description = "android:forceDarkAllowed on every light activity theme.") {
    compatibleWith(COMPATIBILITY_PCX)

    execute {
        var changed = 0
        for (dir in this["res"].listFiles()!!.filter { it.isDirectory && it.name.startsWith("values") }) {
            if (!dir.resolve("styles.xml").isFile) continue
            document("res/${dir.name}/styles.xml").use { doc ->
                val styles = doc.getElementsByTagName("style")
                for (i in 0 until styles.length) {
                    val style = styles.item(i) as Element
                    if (style.getAttribute("name") !in LIGHT_THEMES) continue
                    val items = style.getElementsByTagName("item")
                    if ((0 until items.length).any { (items.item(it) as Element).getAttribute("name") == "android:forceDarkAllowed" }) continue
                    val item = doc.createElement("item")
                    item.setAttribute("name", "android:forceDarkAllowed")
                    item.textContent = "true"
                    style.appendChild(item)
                    changed++
                    println("pcx dark: ${dir.name}/styles.xml ${style.getAttribute("name")}")
                }
            }
        }
        if (changed == 0) throw PatchException("no light theme found to mark forceDarkAllowed")

        // The toolbars and many layouts tint icons and text with @color/black. In night mode that colour becomes light; the status bar keeps real black.
        var bar = 0
        for (dir in this["res"].listFiles()!!.filter { it.isDirectory && it.name.startsWith("values") }) {
            if (!dir.resolve("styles.xml").isFile) continue
            document("res/${dir.name}/styles.xml").use { doc ->
                val items = doc.getElementsByTagName("item")
                for (i in 0 until items.length) {
                    val item = items.item(i) as Element
                    if (item.getAttribute("name") == "android:statusBarColor" && item.textContent == "@color/black") { item.textContent = "@color/pcx_status_bar"; bar++ }
                }
            }
        }
        if (bar == 0) throw PatchException("no statusBarColor @color/black found")
        document("res/values/colors.xml").use { doc ->
            val c = doc.createElement("color")
            c.setAttribute("name", "pcx_status_bar")
            c.textContent = "#000000"
            doc.documentElement.appendChild(c)
        }
        // The full-screen product-page dialog theme has a light status bar by default: in night mode give it white status icons.
        document("res/values/styles.xml").use { src ->
            val styles = src.getElementsByTagName("style")
            val full = (0 until styles.length).map { styles.item(it) as Element }.first { it.getAttribute("name") == "AppTheme.Widget.Dialog.Fullscreen" }
            document("res/values-night/styles.xml").use { night ->
                val copy = night.importNode(full, true) as Element
                val item = night.createElement("item")
                item.setAttribute("name", "android:windowLightStatusBar")
                item.textContent = "false"
                copy.appendChild(item)
                night.documentElement.appendChild(copy)
            }
        }
        // Toolbar cart icon: the Home / My Shop / Browse toolbars show a black cart (ic_cart_only_black) on the dark bar; same vector in light grey for night.
        val res = this["res"]
        fun nightFile(path: String) = res.resolve(path).also { it.parentFile.mkdirs() }
        val whiteCart = res.resolve("drawable-xxhdpi-v24/ic_cart_only.xml")
        if (!whiteCart.isFile) throw PatchException("res/drawable-xxhdpi-v24/ic_cart_only.xml not found")
        nightFile("drawable-night/ic_cart_only_black.xml").writeText(whiteCart.readText().replace(Regex("android:fillColor=\"[^\"]*\""), "android:fillColor=\"#ffe6e6e6\""))

        // Store and province pickers (onboarding / banner switch screens): force dark already darkens their backgrounds and text, but the
        // dark-on-light logo artwork stays unreadable. The "express" wordmark gets its knockout (white) version, and the banner cards
        // (Independent, Loblaws, No Frills, ...) get a white fill that force dark must not touch, so each logo sits on white as designed.
        nightFile("drawable-night/logo_pcx.xml").writeText(res.resolve("drawable/logo_pcx_knockout.xml").readText())
        for (state in listOf("enabled", "disabled", "selected")) {
            val border = res.resolve("drawable/pcx_selectable_item_border_$state.xml").readText()
            if ("<corners" !in border) throw PatchException("pcx_selectable_item_border_$state has no <corners>")
            nightFile("drawable-night/pcx_selectable_item_border_$state.xml")
                .writeText(border.replace("<corners", "<solid android:color=\"#ffffffff\" />\n    <corners"))
        }
        document("res/layout/adapter_item_pcx_banner.xml").use { doc -> doc.documentElement.setAttribute("android:forceDarkAllowed", "false") }

        // Start screen. 1) The system's starting window and the window behind every activity use the theme's windowBackground
        // (Theme.AppCompat.Light = background_material_light, #fafafa). Same colour in the day, #121212 at night.
        document("res/values/colors.xml").use { doc ->
            val c = doc.createElement("color")
            c.setAttribute("name", "pcx_window_bg")
            c.textContent = "@color/background_material_light"
            doc.documentElement.appendChild(c)
        }
        document("res/values-night/colors.xml").use { doc ->
            val c = doc.createElement("color")
            c.setAttribute("name", "pcx_window_bg")
            c.textContent = "#ff121212"
            doc.documentElement.appendChild(c)
        }
        document("res/values/colors.xml").use { doc ->
            val c = doc.createElement("color")
            c.setAttribute("name", "pcx_surface")
            c.textContent = "@color/global_white"
            doc.documentElement.appendChild(c)
        }
        document("res/values-night/colors.xml").use { doc ->
            val c = doc.createElement("color")
            c.setAttribute("name", "pcx_surface")
            c.textContent = "#ff1c1c1c"
            doc.documentElement.appendChild(c)
        }
        var windowBg = 0
        for (dir in res.listFiles()!!.filter { it.isDirectory && it.name.startsWith("values") }) {
            if (!dir.resolve("styles.xml").isFile) continue
            document("res/${dir.name}/styles.xml").use { doc ->
                val styles = doc.getElementsByTagName("style")
                for (i in 0 until styles.length) {
                    val style = styles.item(i) as Element
                    if (style.getAttribute("name") != "AppTheme") continue
                    val item = doc.createElement("item")
                    item.setAttribute("name", "android:windowBackground")
                    item.textContent = "@color/pcx_window_bg"
                    style.appendChild(item)
                    windowBg++
                }
            }
        }
        if (windowBg == 0) throw PatchException("no AppTheme style found for windowBackground")
        // 2) The app's own splash view (logo, spinner, version) and the main layout behind it are hard white.
        document("res/layout/view_splash_screen.xml").use { doc ->
            doc.documentElement.setAttribute("android:background", "@color/pcx_window_bg")
            val texts = doc.getElementsByTagName("TextView")
            for (i in 0 until texts.length) (texts.item(i) as Element).setAttribute("android:textColor", "@color/black")
        }
        document("res/layout/activity_main.xml").use { doc -> doc.documentElement.setAttribute("android:background", "@color/pcx_window_bg") }
        // The delivery-time picker's day header is a hard-coded white strip that force dark does not darken (its text is inverted to white).
        document("res/layout/adapter_pickup_time_header.xml").use { doc -> doc.documentElement.setAttribute("android:background", "@color/pcx_surface") }

        // Theme toggle (Auto / Light / Dark) icons for the toolbar button; they use @color/black, which is light grey in night mode.
        val glyph = "xmlns:android=\"http://schemas.android.com/apk/res/android\" android:width=\"24dp\" android:height=\"24dp\" android:viewportWidth=\"24\" android:viewportHeight=\"24\""
        nightFile("drawable/pcx_theme_auto.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<vector $glyph>\n" +
                "    <path android:strokeColor=\"@color/black\" android:strokeWidth=\"2\" android:pathData=\"M12,3a9,9 0 1,0 0.001,0z\" />\n" +
                "    <path android:fillColor=\"@color/black\" android:pathData=\"M12,3a9,9 0 0,0 0,18z\" />\n</vector>\n",
        )
        nightFile("drawable/pcx_theme_dark.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<vector $glyph>\n" +
                "    <path android:fillColor=\"@color/black\" android:pathData=\"M12,3c-4.97,0 -9,4.03 -9,9s4.03,9 9,9 9,-4.03 9,-9c0,-0.46 -0.04,-0.92 -0.1,-1.36 -0.98,1.37 -2.58,2.26 -4.4,2.26 -2.98,0 -5.4,-2.42 -5.4,-5.4 0,-1.81 0.89,-3.42 2.26,-4.4 -0.44,-0.06 -0.9,-0.1 -1.36,-0.1z\" />\n</vector>\n",
        )
        val rays = listOf("M12,2.5L12,4.5", "M12,19.5L12,21.5", "M2.5,12L4.5,12", "M19.5,12L21.5,12", "M5.3,5.3L6.7,6.7", "M17.3,17.3L18.7,18.7", "M5.3,18.7L6.7,17.3", "M17.3,6.7L18.7,5.3")
        nightFile("drawable/pcx_theme_light.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<vector $glyph>\n" +
                "    <path android:fillColor=\"@color/black\" android:pathData=\"M12,7.5a4.5,4.5 0 1,0 0.001,0z\" />\n" +
                "    <path android:strokeColor=\"@color/black\" android:strokeWidth=\"2\" android:strokeLineCap=\"round\" android:pathData=\"${rays.joinToString("")}\" />\n</vector>\n",
        )
        // The toolbars that get the button (Home, My Shop) are tagged here; the extension checks the tag.
        for (layout in listOf("view_controller_home_page", "view_controller_for_you")) {
            document("res/layout/$layout.xml").use { doc ->
                val bars = doc.getElementsByTagName("ca.loblaw.pizazz.component.widget.PcExpressToolbar")
                if (bars.length != 1) throw PatchException("$layout: expected one PcExpressToolbar, found ${bars.length}")
                (bars.item(0) as Element).setAttribute("android:tag", "pcx_theme")
            }
        }

        // Search field (the toolbar of the search start and results screens): a hard white box that force dark turns into the bar's own colour, so at
        // night the field cannot be seen. Night copy: a filled rounded pill (#242424) with a 1 dp border (#3A3A3A); the 44 dp touch target is unchanged.
        if (!res.resolve("drawable-xxhdpi/background_search.xml").isFile) throw PatchException("background_search.xml not found")
        nightFile("drawable-night/background_search.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<shape xmlns:android=\"http://schemas.android.com/apk/res/android\" android:shape=\"rectangle\">\n" +
                "    <solid android:color=\"#ff242424\" />\n    <stroke android:width=\"1dp\" android:color=\"#ff3a3a3a\" />\n    <corners android:radius=\"22dp\" />\n</shape>\n",
        )

        // Readability: the app's muted grey (#8a8a8a: inactive tabs, secondary captions, Sign Out) is too dim on dark surfaces.
        val mutedGreys = ArrayList<Pair<String, String>>()
        document("res/values/colors.xml").use { doc ->
            val all = doc.getElementsByTagName("color")
            for (i in 0 until all.length) {
                val c = all.item(i) as Element
                val name = c.getAttribute("name")
                if ("button" in name) continue
                when (c.textContent.trim().lowercase()) {
                    "#8a8a8a", "#ff8a8a8a" -> mutedGreys += name to "#ffb8b8b8"
                    "#808a8a8a" -> mutedGreys += name to "#80b8b8b8"
                }
            }
        }
        document("res/values-night/colors.xml").use { doc ->
            for ((name, value) in mutedGreys) {
                val c = doc.createElement("color")
                c.setAttribute("name", name)
                c.textContent = value
                doc.documentElement.appendChild(c)
            }
        }
        // The "We're preparing your order" card shows basket.png (painterResource: a bitmap), black on the dark card and untouched by force dark:
        // a light copy of each density in drawable-night-<density>.
        // (The recolour was made once, offline, and ships as pcxres/basket-night-<density>.png in the bundle: the patch itself needs no javax.imageio,
        // which Morphe Manager's Java runtime does not have.)
        var baskets = 0
        for (dir in res.listFiles()!!.filter { it.isDirectory && it.name.startsWith("drawable-") && !it.name.contains("night") }) {
            if (!dir.resolve("basket.png").isFile) continue
            val density = dir.name.removePrefix("drawable-").removeSuffix("-v4")
            val bytes = (DarkModePatchResources.night("basket-night-$density.png") ?: DarkModePatchResources.night("basket-night-hdpi.png"))
                ?: throw PatchException("basket night PNG missing from the bundle")
            val out = res.resolve("drawable-night-" + dir.name.removePrefix("drawable-") + "/basket.png")
            out.parentFile.mkdirs()
            out.writeBytes(bytes)
            baskets++
        }
        if (baskets == 0) throw PatchException("basket.png not found")

        // Red chevrons (product page rows, "Shop all" links) are vectors filled the brand red #ee3124 (4.05:1 on #1e1e1e): night copies in the light coral
        // of the night palette (#ff7a6e). The qualifier order puts -night right after "drawable" (drawable-night-anydpi-v24).
        val brandRed = Regex("(?i)#(ff)?(ee3124|ed3124|e1251b)\\b")
        var chevrons = 0
        for (dir in res.listFiles()!!.filter { it.isDirectory && it.name.startsWith("drawable") && !it.name.contains("night") }) {
            for (f in dir.listFiles()!!.filter { it.name.contains("chevron") && it.name.endsWith(".xml") }) {
                val xml = f.readText()
                if ("<vector" !in xml || !brandRed.containsMatchIn(xml)) continue
                nightFile("drawable-night" + dir.name.removePrefix("drawable") + "/" + f.name).writeText(xml.replace(brandRed, "#ffff7a6e"))
                chevrons++
            }
        }
        if (chevrons == 0) throw PatchException("no red chevron vectors found")

        // Product page deal-tag button (round, next to the price): a black circle with a white tag whose dollar marks are black. At night force dark
        // turned the circle dark grey and the tag black (4:1 or less). Night copies drawn as they are (the extension turns force dark off for the
        // button): circle #2a2a2a, tag #e6e6e6, marks #2a2a2a (11.5:1).
        val circle = res.resolve("drawable/background_black_circle.xml")
        if (!circle.isFile) throw PatchException("background_black_circle.xml not found")
        nightFile("drawable-night/background_black_circle.xml").writeText(circle.readText().replace("@color/default_black", "#ff2a2a2a"))
        val deals = res.resolve("drawable-anydpi-v24/icon_deals.xml")
        if (!deals.isFile) throw PatchException("icon_deals.xml not found")
        nightFile("drawable-night-anydpi-v24/icon_deals.xml").writeText(deals.readText().replace("#fff\"", "#ffe6e6e6\"").replace("#000\"", "#ff2a2a2a\""))

        document("res/values-night/colors.xml").use { doc ->
            for (name in listOf("black", "default_black")) {
                val c = doc.createElement("color")
                c.setAttribute("name", name)
                c.textContent = "#e6e6e6"
                doc.documentElement.appendChild(c)
            }
        }
    }
}

private val PCX_GETTER_COLORS: Map<String, Long> = mapOf(
    // text and icon colours: black and dark greys become light, mid greys lighter
    "b" to 0xFFE6E6E6, "q" to 0xFFE6E6E6, "r" to 0xFFE6E6E6, "u" to 0xFFE6E6E6, "j" to 0xFFE6E6E6,
    "f" to 0xFFC4C4C4, "g" to 0xFFBBC0C8, "n" to 0xFFBBC0C8, "o" to 0xFFBBC0C8, "w" to 0xFFBBC0C8,
    // light greys (borders, skeletons) and the light green tint become dark
    "c" to 0xFF4A4A4A, "l" to 0xFF3D3D3D, "m" to 0xFF1C1C1C, "k" to 0xFF1B2C1D,
)

private val MOVE_WIDE = setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16)

@Suppress("unused")
val darkModePatch = bytecodePatch(
    name = "Dark mode",
    description = "Dark theme that follows the system dark setting: Android's automatic dark mode for the older view screens, and colour changes for the Compose screens (search results, cart, Home sections, product pages).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    dependsOn(darkThemesPatch)
    extendWith("extensions/pcxdark.mpe")
    extendWith("extensions/pcxprefs.mpe")

    execute {
        // 1. PcxColorV2 (the theme's colour table) hard-codes every colour as Color(Long) in its constructor, in token order. R8 hoists repeated
        //    constants into shared registers, so the n-th M.e() call is the n-th token; the iput-wide after it names the field. At the end of the
        //    constructor the extension overwrites those fields (night mode only).
        val ctor = PcxColorV2ConstructorFingerprint.method
        val ins = ctor.instructionList()
        val dark = PCX_DARK_COLORS.associate { row ->
            val f = row.split(':')
            f[0].toInt() to Triple(f[1], f[2].toLong(16), f[3].toLong(16))
        }
        val literal = HashMap<Int, Long>()
        val spec = ArrayList<String>()
        var index = 0
        for (i in ins.indices) {
            val load = ins[i]
            if (load is WideLiteralInstruction && load is OneRegisterInstruction) literal[load.registerA] = load.wideLiteral
            if (load is TwoRegisterInstruction && load.opcode in MOVE_WIDE) literal[load.registerA] = literal[load.registerB] ?: continue
            val call = load.methodRef() ?: continue
            if (call.definingClass != "LB0/M;" || call.name != "e") continue
            val arg = if (load is RegisterRangeInstruction) load.startRegister else (load as FiveRegisterInstruction).registerC
            val row = dark[index]
            if (row != null) {
                val (name, original, replacement) = row
                val seen = literal[arg] ?: throw PatchException("PcxColorV2 constant $index ($name) has no literal")
                if (seen and 0xFFFFFFFFL != original) throw PatchException("PcxColorV2 constant $index ($name) is ${seen.toString(16)}, expected ${original.toString(16)}")
                val put = ins[i + 2]
                if (put.opcode != Opcode.IPUT_WIDE) throw PatchException("PcxColorV2 constant $index ($name): no iput-wide")
                spec += "${put.fieldRef()!!.name}=${replacement.toString(16)}"
            }
            index++
        }
        if (index != PCX_COLOR_CONSTANT_COUNT || spec.size != dark.size) throw PatchException("PcxColorV2: found $index colour constants (${spec.size} mapped), expected $PCX_COLOR_CONSTANT_COUNT (${dark.size})")
        val ret = ins.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        ctor.addInstructionsAtLabel(ret, "const-string v0, \"${spec.joinToString(",")}\"\nmove-object/from16 v1, p0\ninvoke-static {v1, v0}, Lapp/pcx/ext/PcxDark;->apply(Ljava/lang/Object;Ljava/lang/String;)V")

        // 2. Modifier.background(color, shape): light backgrounds (hard-coded white in the app's own Compose screens) become dark.
        ComposeBackgroundFingerprint.method.addInstructions(0, "invoke-static {p1, p2, p3}, Lapp/pcx/ext/PcxDark;->bg(JLjava/lang/Object;)J\nmove-result-wide p1")

        // 2b. The search RESULTS bar: a Surface (Modifier.background(white)) that step 2 turns into the bar's own colour, so the field cannot be seen.
        //     At night the Surface gets the CircleShape, the fill #242424 and a 1 dp border #3A3A3A (the optional arguments are taken off the default
        //     mask: shape 2, colour 4, border 64). The registers of the call's argument block are free to change; v1, v6, v7, v8, v9 are dead there; a plain invoke-static can only name v0..v15, hence the copies to v9.
        val field = SearchResultsFieldFingerprint.method
        val fieldCall = SearchResultsField.find(field) ?: throw PatchException("search results bar Surface call not found")
        val fieldArgs = (field.instructionList()[fieldCall] as RegisterRangeInstruction).startRegister
        if (fieldArgs != 11) throw PatchException("search results bar Surface call: arguments start at v$fieldArgs, expected v11")
        val shapeReg = fieldArgs + 1
        val colorReg = fieldArgs + 2
        val borderReg = fieldArgs + 8
        val maskReg = fieldArgs + 12
        field.addInstructionsAtLabel(
            fieldCall,
            """
                sget-object v1, LT/f;->a:LT/e;
                invoke-static {v1, v$shapeReg}, Lapp/pcx/ext/PcxDark;->nightOr(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$shapeReg
                check-cast v$shapeReg, LB0/Q;
                invoke-static {v$colorReg, v${colorReg + 1}}, Lapp/pcx/ext/PcxDark;->fieldFill(J)J
                move-result-wide v$colorReg
                invoke-static {}, Lapp/pcx/ext/PcxDark;->fieldBorder()J
                move-result-wide v6
                const/high16 v8, 0x3f800000
                invoke-static {v6, v7, v8}, Lb/a;->a(JF)LF/z;
                move-result-object v1
                move-object/from16 v9, v$borderReg
                invoke-static {v1, v9}, Lapp/pcx/ext/PcxDark;->nightOr(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$borderReg
                check-cast v$borderReg, LF/z;
                move/from16 v9, v$maskReg
                invoke-static {v9}, Lapp/pcx/ext/PcxDark;->fieldMask(I)I
                move-result v$maskReg
            """.trimIndent(),
        )

        // 3. Compose text paint colour: dark text becomes light.
        ComposeTextPaintColorFingerprint.method.addInstructions(0, "invoke-static {p1, p2}, Lapp/pcx/ext/PcxDark;->fg(J)J\nmove-result-wide p1")

        // 3a. Compose tint filters (Icon tint): dark neutral tints become light like text.
        ComposeTintFilterFingerprint.method.addInstructions(0, "invoke-static {p1, p2}, Lapp/pcx/ext/PcxDark;->fg(J)J\nmove-result-wide p1")

        // 3b. @color/black is light grey in night mode (see the resource part); fragments still set the status bar from it.
        val resume = FragmentStatusBarFingerprint.method
        val barIdx = resume.instructionList().indexOfFirst { it.methodRef()?.name == "setStatusBarColor" }
        if (barIdx < 0) throw PatchException("setStatusBarColor call not found")
        val barColor = (resume.instructionList()[barIdx] as FiveRegisterInstruction).registerD
        resume.addInstructionsAtLabel(barIdx, "invoke-static {v$barColor}, Lapp/pcx/ext/PcxDark;->bar(I)I\nmove-result v$barColor")

        // 5. In-app theme choice. 5a: Application.onCreate loads it from SharedPreferences.
        LdAppOnCreateFingerprint.method.addInstructions(0, "invoke-static/range {p0 .. p0}, Lapp/pcx/ext/PcxDarkTheme;->init(Landroid/app/Application;)V")

        // 5b: AppCompat's night mode: AppCompatDelegateImpl.applyDayNight reads the static default (AppCompatDelegate.sDefaultNightMode, a
        //     constant in this build because setDefaultNightMode was stripped); take the saved choice instead (-100 keeps "follow the phone").
        //     The same read is inlined in AppCompatActivity.attachBaseContext (it builds the activity's night-mode override configuration).
        for (method in listOf(AppCompatApplyDayNightFingerprint.method, AppCompatAttachBaseContextFingerprint.method)) {
            val ins = method.instructionList()
            val read = ins.indexOfFirst { it.opcode == Opcode.SGET && it.fieldRef()?.let { f -> f.definingClass == "Lm/n;" && f.name == "b" && f.type == "I" } == true }
            if (read < 0) throw PatchException("AppCompat default night mode read not found in ${method.name}")
            val readReg = (ins[read] as OneRegisterInstruction).registerA
            method.addInstructions(read + 1, "invoke-static {}, Lapp/pcx/ext/PcxDarkTheme;->appCompatMode()I\nmove-result v$readReg")
        }

        // 5c: PcExpressToolbar.setupCart: add the theme button next to the cart button (tagged toolbars only).
        val cart = ToolbarSetupCartFingerprint.method
        val cartRet = cart.instructionList().indexOfLast { it.opcode == Opcode.RETURN_VOID }
        cart.addInstructionsAtLabel(cartRet, "invoke-static/range {p0 .. p0}, Lapp/pcx/ext/PcxDarkTheme;->attach(Landroid/view/View;)V")

        // 5d. The fulfilment selector's placeholder ("Choose a delivery time") defaults to hard-coded #888888; lift it at night.
        val item = FulfillmentItemConstructorFingerprint.method
        val itemIns = item.instructionList()
        val gray = itemIns.indexOfFirst { it is NarrowLiteralInstruction && it.narrowLiteral == -7829368 }
        if (gray < 0) throw PatchException("fulfilment placeholder colour constant not found")
        val grayReg = (itemIns[gray] as OneRegisterInstruction).registerA
        item.addInstructions(gray + 1, "invoke-static {v$grayReg}, Lapp/pcx/ext/PcxDark;->grey(I)I\nmove-result v$grayReg")

        // 6. Delivery-time picker, sticky day header: the list's ItemDecoration (bg.e) draws a copy of the header view, never attached to a window, into the
        //    list's own canvas. Force dark lifts the dark blue price chip in that canvas to a pale blue behind white text (1.9:1), and the layout's
        //    forceDarkAllowed=false does not reach a view that is not attached. The extension draws the copy through a bitmap with a night chip colour.
        val stickyDraw = StickyHeaderDrawFingerprint.method
        val stickyIns = stickyDraw.instructionList()
        val draws = stickyIns.indices.filter { stickyIns[it].methodRef()?.let { r -> r.definingClass == "Landroid/view/View;" && r.name == "draw" } == true }
        if (draws.size != 2) throw PatchException("sticky header onDrawOver: expected 2 View.draw calls, found ${draws.size}")
        for (i in draws) {
            val call = stickyIns[i] as FiveRegisterInstruction
            if (call.registerC > 15 || call.registerD > 15) throw PatchException("sticky header onDrawOver: View.draw registers too high (${call.registerC} ${call.registerD})")
            stickyDraw.replaceInstruction(i, "invoke-static {v${call.registerC}, v${call.registerD}}, Lapp/pcx/ext/PcxDarkTheme;->stickyDraw(Landroid/view/View;Landroid/graphics/Canvas;)V")
        }

        // 4. bm.a getters with hard-coded text, icon and line colours (black, greys): light ones in night mode. White ones stay (white text on dark buttons).
        var getters = 0
        for (m in mutableClassDefBy("Lbm/a;").methods) {
            val color = PCX_GETTER_COLORS[m.name] ?: continue
            if (m.parameterTypes.size != 1 || m.returnType != "J") continue
            if (m.implementation!!.registerCount < 3) throw PatchException("bm.a.${m.name}: too few registers")
            m.addInstructionsWithLabels(
                0,
                "invoke-static {}, Lapp/pcx/ext/PcxDark;->night()Z\nmove-result v0\nif-eqz v0, :light\n" +
                    "const-wide v0, 0x${(color shl 32).toULong().toString(16)}L\nreturn-wide v0\n:light\nnop",
            )
            getters++
        }
        if (getters != PCX_GETTER_COLORS.size) throw PatchException("bm.a getters: patched $getters of ${PCX_GETTER_COLORS.size}")
    }
}

/** Pre-made files that ship inside the patch bundle (pcxres/). */
private object DarkModePatchResources {
    fun night(name: String): ByteArray? = DarkModePatchResources::class.java.getResourceAsStream("/pcxres/$name")?.use { it.readBytes() }
}
