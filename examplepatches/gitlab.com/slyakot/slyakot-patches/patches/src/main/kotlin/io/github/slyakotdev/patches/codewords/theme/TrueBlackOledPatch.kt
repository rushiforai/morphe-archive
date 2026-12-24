package io.github.slyakotdev.patches.codewords.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import io.github.slyakotdev.patches.codewords.shared.Constants.COMPATIBILITY_CODEWORDS

@Suppress("unused")
val trueBlackOledPatch = patch(
    name = "True black OLED",
    description = "Adds a \"True Black OLED\" theme to Settings → Theme: the app's dark " +
        "Nightlife theme with pure black (#000000) window, main-screen, puzzle and " +
        "letter-pad backgrounds and light text instead of dark purple/white, for OLED " +
        "screens. Select it in Settings → Theme; it applies immediately like the " +
        "built-in themes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CODEWORDS)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Resources: the True Black OLED styles (Nightlife with black surfaces
        //    and light text) and the theme's title string. The style IDs are
        //    resolved by name at runtime by the extension helper, so no
        //    patch-time IDs are needed.
        resourceXml("res/values/strings.xml").use { strings ->
            if (strings.elements("string").none { it.attribute("name") == "app_theme_true_black" }) {
                strings.root.appendChild("string") {
                    setAttribute("name", "app_theme_true_black")
                    text = "True Black OLED"
                }
            }
        }

        resourceXml("res/values/styles.xml").use { styles ->
            fun addStyle(name: String, parent: String, items: List<Pair<String, String>>) {
                if (styles.elements("style").any { it.attribute("name") == name }) {
                    return
                }
                styles.root.appendChild("style") {
                    setAttribute("name", name)
                    setAttribute("parent", parent)
                    items.forEach { (itemName, value) ->
                        appendChild("item") {
                            setAttribute("name", itemName)
                            text = value
                        }
                    }
                }
            }

            addStyle(
                "CWAppTheme.TrueBlack",
                "@style/CWAppTheme.Nightlife",
                listOf(
                    "android:windowBackground" to "#000000",
                    "android:colorBackground" to "#000000",
                    "android:colorForeground" to "#e8e8e8",
                    "android:textColorPrimary" to "#dedede",
                    "android:textColorSecondary" to "#bfbfbf",
                    "android:textColorTertiary" to "#999999",
                    "android:textColorPrimaryInverse" to "#dedede",
                    "android:textColorSecondaryInverse" to "#cccccc",
                    "android:textColorHint" to "#888888",
                    // Neutral OLED chrome (design consult consensus): the
                    // inherited Nightlife purple toolbar and pink accent are
                    // replaced by black chrome and a single steel-blue accent.
                    "colorPrimary" to "#000000",
                    "colorPrimaryDark" to "#000000",
                    "colorAccent" to "#64B5F6",
                    "notificationTutorialBackgroundColor" to "#262626",
                    "colorSurface" to "#1e1e1e",
                    "alertDialogTheme" to "@style/CWDialog.TrueBlack",
                    "cwPuzzleLetterCodeColor" to "#9e9e9e",
                    "cwPuzzleLetterCodeLargeColor" to "#9e9e9e",
                    "puzzleBackgroundColor" to "#000000",
                    "cwPadBorderColor" to "#000000",
                    "cwPadLayoutStyle" to "@style/CWPadLayout.TrueBlack",
                    "wordPuzzleViewStyle" to "@style/CWPuzzleViewStyle.TrueBlack",
                ),
            )
            addStyle(
                "CWPadLayout.TrueBlack",
                "@style/CWPadLayout.Nightlife",
                listOf(
                    // padBackgroundColor is the key face (the gaps between keys
                    // show cwPadBorderColor, black here); the other pad colors
                    // are key text colors for the disabled/revealed states.
                    "padBackgroundColor" to "#1e1e1e",
                    "padDisabledColor" to "#555555",
                    "padLetterBaseRevealedColor" to "#777777",
                    "padLetterColor" to "#e3e3e3",
                    "padLetterCodeSetColor" to "#64B5F6",
                    "padEraseColor" to "#B8B8B8",
                ),
            )
            addStyle(
                "CWPuzzleViewStyle.TrueBlack",
                "@style/CWPuzzleViewStyle.Nightlife",
                listOf(
                    // Nightlife draws black borders/blocked cells on its light
                    // purple puzzle background; on pure black those vanish, so
                    // the grid needs grey lines and shaded blocked cells. The
                    // cursor paint is a solid fill (r81 Paint E), so it uses a
                    // steel blue that keeps #ddd letters legible on top of it,
                    // distinct from the deeper selected-cell blue.
                    "puzzleBorderColor" to "#3d3d3d",
                    "puzzleLineColor" to "#3d3d3d",
                    "puzzleCellBlockColor" to "#262626",
                    "puzzleCellCursor" to "#3D6FA8",
                    "puzzleCellSelectedColor" to "#1E3A5F",
                    "puzzleLetterColor" to "#d4d4d4",
                    "puzzleLetterUneditableColor" to "#d4d4d4",
                ),
            )
            // AppCompat alert dialogs (puzzle-completed, privacy consent) use a
            // hardcoded white window background drawable; point them at the
            // Material dialog background (solid ?colorSurface, #1e1e1e above)
            // with a matching dark floating color so light text stays readable.
            addStyle(
                "CWDialog.TrueBlack",
                "@style/ThemeOverlay.AppCompat.Dialog",
                listOf(
                    "android:windowBackground" to "@drawable/mtrl_dialog_background",
                    "colorBackgroundFloating" to "#1e1e1e",
                ),
            )
        }

        // 2. Append the new theme descriptor to the built-in themes array in
        //    Lx12;->onCreate, right after the nine-element array is created
        //    (filled-new-array + move-result-object into v1; v2 is overwritten
        //    with the holder tag immediately afterwards, so it is free here).
        val appOnCreate = ThemesArrayOnCreateFingerprint.matchOrNull()?.method
            ?: error("Could not locate Lx12;->onCreate in this Codewords version")
        val appInstructions = appOnCreate.implementation!!.instructions.toList()
        val filledArrayIndex = appInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.FILLED_NEW_ARRAY_RANGE &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "[Lnp1;"
        }
        check(filledArrayIndex >= 0) {
            "Could not locate the themes array creation in Lx12;->onCreate"
        }
        val moveResult = appInstructions[filledArrayIndex + 1]
        check(
            moveResult.opcode == Opcode.MOVE_RESULT_OBJECT &&
                (moveResult as? OneRegisterInstruction)?.registerA == 1,
        ) {
            "Unexpected instruction after the themes array creation in Lx12;->onCreate"
        }

        appOnCreate.addInstructions(
            filledArrayIndex + 2,
            """
                const-string v2, "true_black"
                invoke-static {p0, v1, v2}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->addTrueBlackTheme(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v1
            """,
        )

        // 3. AppActivity.w(): replace the hardcoded scan bound (9) with the
        //    themes array length, so the stored "true_black" preference resolves.
        val currentTheme = CurrentThemeFingerprint.matchOrNull()?.method
            ?: error("Could not locate AppActivity.w() in this Codewords version")
        val currentInstructions = currentTheme.implementation!!.instructions.toList()
        val boundIndices = currentInstructions.indices.filter { index ->
            val instruction = currentInstructions[index]
            instruction.opcode == Opcode.CONST_16 &&
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 9
        }
        check(boundIndices.size == 1) {
            "Expected exactly one hardcoded theme bound in AppActivity.w(), found ${boundIndices.size}"
        }
        val boundIndex = boundIndices.single()
        val boundRegister = (currentInstructions[boundIndex] as OneRegisterInstruction).registerA
        val arrayRegister = currentInstructions
            .first { it.opcode == Opcode.AGET_OBJECT }
            .let { (it as ThreeRegisterInstruction).registerB }

        currentTheme.replaceInstruction(
            boundIndex,
            "array-length v$boundRegister, v$arrayRegister",
        )

        // 4. Settings theme list (Lrh1;->X): the copying loop's bound register
        //    holds 9 (shared with the language loop, which must stay 9), so
        //    recompute it from the themes array length at the loop head instead.
        val themeListBuilder = ThemeListBuilderFingerprint.matchOrNull()?.method
            ?: error("Could not locate the settings theme list builder (Lrh1;->X) in this Codewords version")
        val builderInstructions = themeListBuilder.implementation!!.instructions.toList()
        val castIndex = builderInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.CHECK_CAST &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "[Lnp1;"
        }
        check(castIndex >= 0) {
            "Could not locate the themes array cast in the settings theme list builder"
        }
        val themesRegister = (builderInstructions[castIndex] as OneRegisterInstruction).registerA
        val loopHeadIndex = (castIndex + 1 until builderInstructions.size).first { index ->
            builderInstructions[index].opcode == Opcode.IF_GE
        }
        val loopBoundRegister =
            (builderInstructions[loopHeadIndex] as? TwoRegisterInstruction)?.registerB
                ?: error("Unexpected theme loop head instruction in the settings theme list builder")

        themeListBuilder.addInstructions(
            loopHeadIndex,
            "array-length v$loopBoundRegister, v$themesRegister",
        )

        // 5. Main window background: MainActivity sets it in code from the
        //    card_container_background color, bypassing the theme. Route that
        //    color through the helper (black only for the True Black theme).
        val mainOnCreate = MainWindowBackgroundFingerprint.matchOrNull()?.method
            ?: error("Could not locate MainActivity.onCreate in this Codewords version")
        val mainInstructions = mainOnCreate.implementation!!.instructions.toList()
        val getColorIndex = mainInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.startsWith("Landroid/content/res/Resources;->getColor") == true
        }
        check(getColorIndex >= 0) {
            "Could not locate the window background color lookup in MainActivity.onCreate"
        }
        val colorResult = mainInstructions[getColorIndex + 1]
        check(colorResult.opcode == Opcode.MOVE_RESULT) {
            "Unexpected instruction after the window background color lookup in MainActivity.onCreate"
        }
        val colorRegister = (colorResult as OneRegisterInstruction).registerA

        mainOnCreate.addInstructions(
            getColorIndex + 2,
            """
                invoke-static {p0, v$colorRegister}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->windowBackground(Landroid/content/Context;I)I
                move-result v$colorRegister
            """.trimIndent(),
        )

        // 6. Main-screen pack rows: title/description text colors are set in
        //    code with hardcoded light-theme hex strings (Lit0; bind), and the
        //    row/card surfaces are hardcoded white in layouts. Run the hex
        //    strings through the helper before Color.parseColor, and darken
        //    each row (panel, CardView ancestor, subtree text) at bind time.
        //    The daily-puzzle items get the same row treatment at their bind.
        val mainFragmentClass = mutableClassDefBy("Lit0;")
        var parseColorSites = 0
        var packRowSites = 0
        var dailyRowSites = 0
        var groupHeaderSites = 0
        mainFragmentClass.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            val insertions = mutableListOf<Pair<Int, String>>()
            instructions.forEachIndexed { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference?.toString()
                // Title (#222222) / description (#777777) hex strings -> adjust before parseColor.
                if (instruction.opcode == Opcode.CONST_STRING &&
                    (reference == "#222222" || reference == "#777777")
                ) {
                    val stringRegister = (instruction as OneRegisterInstruction).registerA
                    val parseIndex = (index + 1 until instructions.size).firstOrNull { candidate ->
                        instructions[candidate].opcode == Opcode.INVOKE_STATIC &&
                            (instructions[candidate] as? ReferenceInstruction)?.reference?.toString()
                                ?.startsWith("Landroid/graphics/Color;->parseColor") == true
                    } ?: error("Could not locate a Color.parseColor call after $reference in Lit0;")
                    parseColorSites++
                    insertions.add(
                        parseIndex to """
                            invoke-static {p0, v$stringRegister}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->adjustColor(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$stringRegister
                        """.trimIndent(),
                    )
                }
                // Pack-row bind: darken after the row-state application call.
                // (Inserting before its label would put the call in only one
                // of the two branches converging on it.)
                if (instruction.opcode == Opcode.INVOKE_VIRTUAL && reference == "Lys0;->a(I)V") {
                    val holderRegister = (instruction as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c).registerC
                    packRowSites++
                    insertions.add(
                        index + 1 to """
                            invoke-static {p0, v$holderRegister}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->darkenRow(Ljava/lang/Object;Ljava/lang/Object;)V
                        """.trimIndent(),
                    )
                }
                // Daily-item bind: darken after its click listener is set.
                if ((instruction.opcode == Opcode.INVOKE_DIRECT ||
                        instruction.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                    reference?.startsWith("Lvs0;-><init>") == true
                ) {
                    val clickIndex = (index + 1 until minOf(index + 6, instructions.size)).firstOrNull { candidate ->
                        instructions[candidate].opcode == Opcode.INVOKE_VIRTUAL &&
                            (instructions[candidate] as? ReferenceInstruction)?.reference?.toString()
                                ?.startsWith("Landroid/view/View;->setOnClickListener") == true
                    } ?: error("Could not locate the daily item click listener in Lit0;")
                    val viewRegister = (instructions[clickIndex] as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c).registerC
                    dailyRowSites++
                    insertions.add(
                        clickIndex + 1 to """
                            invoke-static {p0, v$viewRegister}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->darkenRow(Ljava/lang/Object;Ljava/lang/Object;)V
                        """.trimIndent(),
                    )
                }
                // Group header ("Easy Puzzles" expandable header): darken after
                // its click listener is set, same pattern as the daily items.
                if ((instruction.opcode == Opcode.INVOKE_DIRECT ||
                        instruction.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                    reference?.startsWith("Lus0;-><init>") == true
                ) {
                    val clickIndex = (index + 1 until minOf(index + 6, instructions.size)).firstOrNull { candidate ->
                        instructions[candidate].opcode == Opcode.INVOKE_VIRTUAL &&
                            (instructions[candidate] as? ReferenceInstruction)?.reference?.toString()
                                ?.startsWith("Landroid/view/View;->setOnClickListener") == true
                    } ?: error("Could not locate the group header click listener in Lit0;")
                    val viewRegister = (instructions[clickIndex] as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c).registerC
                    groupHeaderSites++
                    insertions.add(
                        clickIndex + 1 to """
                            invoke-static {p0, v$viewRegister}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->darkenRow(Ljava/lang/Object;Ljava/lang/Object;)V
                        """.trimIndent(),
                    )
                }
            }
            // Insert from the last site backwards so earlier indices stay valid.
            insertions.sortedByDescending { it.first }.forEach { (insertIndex, smali) ->
                method.addInstructions(insertIndex, smali)
            }
        }
        check(parseColorSites == 2 && packRowSites >= 1 && dailyRowSites == 1 && groupHeaderSites == 1) {
            "Expected 2 text-color, at least 1 pack-row, 1 daily-row and 1 group-header sites in Lit0;, " +
                "found $parseColorSites/$packRowSites/$dailyRowSites/$groupHeaderSites"
        }

        // 7. RecyclerView pack rows (Lat0; adapter, dt0 holder): bound without
        //    code-side colors, so darken the row panel at bind time as well.
        val packAdapterClass = mutableClassDefBy("Lat0;")
        var adapterRowSites = 0
        packAdapterClass.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            val insertions = mutableListOf<Pair<Int, String>>()
            instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode == Opcode.IGET_OBJECT &&
                    (instruction as? ReferenceInstruction)?.reference?.toString() == "Ldt0;->u:Landroid/view/View;"
                ) {
                    val panelRegister = (instruction as OneRegisterInstruction).registerA
                    adapterRowSites++
                    insertions.add(
                        index + 1 to """
                            invoke-static {v$panelRegister, v$panelRegister}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->darkenRow(Ljava/lang/Object;Ljava/lang/Object;)V
                        """.trimIndent(),
                    )
                }
            }
            insertions.sortedByDescending { it.first }.forEach { (insertIndex, smali) ->
                method.addInstructions(insertIndex, smali)
            }
        }
        check(adapterRowSites >= 1) {
            "Expected at least 1 pack-row panel read in Lat0;, found $adapterRowSites"
        }

        // 8. Overflow-menu popup theme: the shared toolbar layout pins a light
        //    popup theme; switch it to AppCompat's dark overlay for TrueBlack
        //    when the toolbar is wired up in LRActivity.setContentView.
        val toolbarSetup = ToolbarSetupFingerprint.matchOrNull()?.method
            ?: error("Could not locate LRActivity.setContentView in this Codewords version")
        val toolbarInstructions = toolbarSetup.implementation!!.instructions.toList()
        val toolbarHookIndex = toolbarInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.startsWith("Landroidx/appcompat/widget/Toolbar;->setBackInvokedCallbackEnabled") == true
        }
        check(toolbarHookIndex >= 0) {
            "Could not locate the toolbar setup in LRActivity.setContentView"
        }
        val toolbarRegister =
            (toolbarInstructions[toolbarHookIndex] as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c).registerC

        toolbarSetup.addInstructions(
            toolbarHookIndex + 1,
            """
                invoke-static {v$toolbarRegister}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->applyPopupTheme(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 9. About screen: it extends LRActivity (not AppActivity), so it never
        //    got the selected theme. Apply it before super.onCreate (mirroring
        //    AppActivity), then darken its light page/panel surfaces.
        val aboutOnCreate = AboutOnCreateFingerprint.matchOrNull()?.method
            ?: error("Could not locate AboutActivity.onCreate in this Codewords version")
        aboutOnCreate.addInstructions(
            0,
            """
                invoke-static {}, Lnet/lrstudios/wordgameslib/activities/AppActivity;->w()Lnp1;
                move-result-object t0
                iget t0, t0, Lnp1;->b:I
                invoke-virtual {p0, t0}, Landroid/app/Activity;->setTheme(I)V
            """,
        )

        val aboutInstructions = aboutOnCreate.implementation!!.instructions.toList()
        val aboutContentIndex = aboutInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("->setContentView(I)V") == true
        }
        check(aboutContentIndex >= 0) {
            "Could not locate the setContentView call in AboutActivity.onCreate"
        }
        // aboutInstructions was read after the setTheme insertion above, so
        // aboutContentIndex already accounts for the shifted instructions.
        aboutOnCreate.addInstructions(
            aboutContentIndex + 1,
            """
                invoke-static {p0}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->darkenAboutScreen(Landroid/app/Activity;)V
            """.trimIndent(),
        )

        // 10. Daily-stats chart: recolor axes/grid/data set (defaults are
        //     black) after the chart is wired up in the dialog builder.
        val statsDialog = DailyStatsDialogFingerprint.matchOrNull()?.method
            ?: error("Could not locate the daily-stats dialog builder (Lhx;->Y) in this Codewords version")
        val statsInstructions = statsDialog.implementation!!.instructions.toList()
        val spinnerIndex = statsInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.startsWith("Landroid/widget/AdapterView;->setOnItemSelectedListener") == true
        }
        check(spinnerIndex >= 0) {
            "Could not locate the stats spinner setup in the daily-stats dialog builder"
        }

        val spinnerRegister =
            (statsInstructions[spinnerIndex] as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c).registerC

        statsDialog.addInstructions(
            spinnerIndex + 1,
            """
                iget-object t0, p0, Lhx;->r0:Lcom/github/mikephil/charting/charts/LineChart;
                invoke-static {p0, t0}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->darkenChart(Ljava/lang/Object;Ljava/lang/Object;)V
                invoke-static {v$spinnerRegister}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->darkenSpinner(Ljava/lang/Object;)V
            """,
        )

        // 11. Store screen: darken light surfaces in its inflated tree once
        //     the list (with header) is attached.
        val storeViewCreated = StoreViewCreatedFingerprint.matchOrNull()?.method
            ?: error("Could not locate the store fragment view-created handler (Lcm1;->M) in this Codewords version")
        val storeInstructions = storeViewCreated.implementation!!.instructions.toList()
        val adapterIndex = storeInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.startsWith("Landroid/widget/ListView;->setAdapter") == true
        }
        check(adapterIndex >= 0) {
            "Could not locate the store list adapter setup in Lcm1;->M"
        }

        storeViewCreated.addInstructions(
            adapterIndex + 1,
            """
                invoke-static {p0, p1}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->darkenLightSurfaces(Ljava/lang/Object;Landroid/view/View;)V
            """.trimIndent(),
        )

        // 12. Stats chart axis-label paints are hardcoded black in this chart
        //     fork (renderer constructor + a per-draw reset in the Y-axis
        //     renderer), so route those constants through the helper, which
        //     returns light grey only under True Black OLED.
        val yAxisRenderer = mutableClassDefBy("Le32;")
        val drawLabels = yAxisRenderer.methods.single { it.name == "i1" }
        val drawLabelsInstructions = drawLabels.implementation!!.instructions.toList()
        val labelColorIndex = drawLabelsInstructions.indices.firstOrNull { index ->
            val instruction = drawLabelsInstructions[index]
            instruction.opcode == Opcode.CONST_HIGH16 &&
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == -0x1000000 &&
                drawLabelsInstructions.getOrNull(index + 1)?.opcode == Opcode.INVOKE_VIRTUAL &&
                (drawLabelsInstructions[index + 1] as? ReferenceInstruction)?.reference?.toString()
                    ?.startsWith("Landroid/graphics/Paint;->setColor") == true
        } ?: -1
        check(labelColorIndex >= 0) {
            "Could not locate the Y-axis label paint color in Le32;->i1"
        }
        val labelColorRegister =
            (drawLabelsInstructions[labelColorIndex] as OneRegisterInstruction).registerA

        drawLabels.replaceInstructions(
            labelColorIndex,
            """
                invoke-static {p0}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->axisLabelColor(Ljava/lang/Object;)I
                move-result v$labelColorRegister
            """.trimIndent(),
        )

        val axisRendererBase = mutableClassDefBy("Lqg;")
        val axisRendererConstructor = axisRendererBase.methods.single {
            it.name == "<init>" && it.parameterTypes.size == 3
        }
        val axisCtorInstructions = axisRendererConstructor.implementation!!.instructions.toList()
        val labelPaintIndex = axisCtorInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IPUT_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lqg;->f:Landroid/graphics/Paint;"
        }
        check(labelPaintIndex >= 0) {
            "Could not locate the axis label paint creation in Lqg;-><init>"
        }

        axisRendererConstructor.addInstructions(
            labelPaintIndex + 1,
            """
                iget-object t0, p0, Lqg;->f:Landroid/graphics/Paint;
                invoke-static {p0}, Lio/github/slyakotdev/extension/codewords/ThemeHelper;->axisLabelColor(Ljava/lang/Object;)I
                move-result t1
                invoke-virtual {t0, t1}, Landroid/graphics/Paint;->setColor(I)V
            """,
        )
    }
}
