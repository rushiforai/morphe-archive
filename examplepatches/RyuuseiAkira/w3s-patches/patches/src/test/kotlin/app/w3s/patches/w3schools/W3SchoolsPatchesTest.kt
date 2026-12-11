// patches/src/test/kotlin/app/w3s/patches/w3schools/W3SchoolsPatchesTest.kt
package app.w3s.patches.w3schools

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import app.morphe.patcher.patch.PatchException
import app.w3s.patches.w3schools.curriculum.REMEMBER_LESSON_POSITION_TOGGLE
import app.w3s.patches.w3schools.curriculum.UNLOCK_CURRICULUM_TOGGLE
import app.w3s.patches.w3schools.curriculum.rememberLessonPositionPatch
import app.w3s.patches.w3schools.curriculum.unlockCurriculumMapPatch
import app.w3s.patches.w3schools.energy.UNLIMITED_ENERGY_TOGGLE
import app.w3s.patches.w3schools.energy.unlimitedEnergyPatch
import app.w3s.patches.w3schools.learning.COPY_CODE_BUTTON_TOGGLE
import app.w3s.patches.w3schools.learning.QUIZ_STUDY_HELPER_TOGGLE
import app.w3s.patches.w3schools.learning.SKIP_COMPLETION_SCREENS_TOGGLE
import app.w3s.patches.w3schools.learning.copyCodeButtonPatch
import app.w3s.patches.w3schools.learning.quizStudyHelperPatch
import app.w3s.patches.w3schools.learning.skipCompletionScreensPatch
import app.w3s.patches.w3schools.misc.debug.ENABLE_DEV_TOOLS_TOGGLE
import app.w3s.patches.w3schools.misc.debug.enableDeveloperToolsPatch
import app.w3s.patches.w3schools.misc.gms.microGRESupportPatch
import app.w3s.patches.w3schools.misc.notifications.DISABLE_PUSH_PROMPTS_TOGGLE
import app.w3s.patches.w3schools.misc.notifications.disablePushPromptsPatch
import app.w3s.patches.w3schools.misc.privacy.disableTelemetryPatch
import app.w3s.patches.w3schools.misc.seasonal.UNLOCK_ADVENT_CALENDAR_TOGGLE
import app.w3s.patches.w3schools.misc.seasonal.unlockAdventCalendarPatch
import app.w3s.patches.w3schools.misc.settings.akiraPatchesSettingsPatch
import app.w3s.patches.w3schools.misc.startup.FAST_STARTUP_TOGGLE
import app.w3s.patches.w3schools.misc.startup.fastStartupPatch
import app.w3s.patches.w3schools.misc.system.ALLOWED_HIGH_REFRESH_RATE_MODES
import app.w3s.patches.w3schools.misc.system.ceilingHzForMode
import app.w3s.patches.w3schools.misc.system.highRefreshRatePatch
import app.w3s.patches.w3schools.misc.system.isValidHighRefreshRateMode
import app.w3s.patches.w3schools.misc.system.keepScreenAwakePatch
import app.w3s.patches.w3schools.misc.theme.AMOLED_DARK_THEME_TOGGLE
import app.w3s.patches.w3schools.misc.theme.CODE_THEME_CSS
import app.w3s.patches.w3schools.misc.theme.CODE_THEME_PALETTES
import app.w3s.patches.w3schools.misc.theme.CODE_THEME_TOGGLE
import app.w3s.patches.w3schools.misc.theme.DARK_THEME_PALETTES
import app.w3s.patches.w3schools.misc.theme.VALID_CODE_FONT_SIZES
import app.w3s.patches.w3schools.misc.theme.VALID_CODE_THEME_PALETTES
import app.w3s.patches.w3schools.misc.theme.VALID_DARK_PALETTES
import app.w3s.patches.w3schools.misc.theme.amoledDarkThemePatch
import app.w3s.patches.w3schools.misc.theme.codeThemePatch
import app.w3s.patches.w3schools.misc.theme.generateAmoledCssOverride
import app.w3s.patches.w3schools.misc.theme.generateDarkThemeCssOverrides
import app.w3s.patches.w3schools.misc.theme.isValidCodeFontSize
import app.w3s.patches.w3schools.misc.theme.isValidCodeThemePalette
import app.w3s.patches.w3schools.misc.theme.isValidDarkPalette
import app.w3s.patches.w3schools.misc.ui.CLEAN_TOP_BAR_TOGGLE
import app.w3s.patches.w3schools.misc.ui.CUSTOM_FONT_CSS
import app.w3s.patches.w3schools.misc.ui.CUSTOM_FONT_TOGGLE
import app.w3s.patches.w3schools.misc.ui.CUSTOM_TEXT_SIZE_TOGGLE
import app.w3s.patches.w3schools.misc.ui.DEFAULT_START_TAB_TOGGLE
import app.w3s.patches.w3schools.misc.ui.ENABLE_PINCH_ZOOM_TOGGLE
import app.w3s.patches.w3schools.misc.ui.FOCUS_NAVIGATION_TOGGLE
import app.w3s.patches.w3schools.misc.ui.HIDE_UPGRADE_PROMPTS_TOGGLE
import app.w3s.patches.w3schools.misc.ui.INSTANT_DIALOGUE_TOGGLE
import app.w3s.patches.w3schools.misc.ui.MUTE_DUEL_MUSIC_TOGGLE
import app.w3s.patches.w3schools.misc.ui.REDUCE_MOTION_TOGGLE
import app.w3s.patches.w3schools.misc.ui.SKIP_ONBOARDING_TOURS_TOGGLE
import app.w3s.patches.w3schools.misc.ui.VALID_CODE_FONTS
import app.w3s.patches.w3schools.misc.ui.VALID_START_TABS
import app.w3s.patches.w3schools.misc.ui.VALID_UI_FONTS
import app.w3s.patches.w3schools.misc.ui.allowScreenRotationPatch
import app.w3s.patches.w3schools.misc.ui.cleanTopBarPatch
import app.w3s.patches.w3schools.misc.ui.customFontPatch
import app.w3s.patches.w3schools.misc.ui.customTextSizePatch
import app.w3s.patches.w3schools.misc.ui.customizeNavigationBarPatch
import app.w3s.patches.w3schools.misc.ui.defaultStartTabPatch
import app.w3s.patches.w3schools.misc.ui.enableCapacitorZoomJson
import app.w3s.patches.w3schools.misc.ui.enablePinchToZoomPatch
import app.w3s.patches.w3schools.misc.ui.hideUpgradePromptsPatch
import app.w3s.patches.w3schools.misc.ui.instantDialoguePatch
import app.w3s.patches.w3schools.misc.ui.muteDuelMusicPatch
import app.w3s.patches.w3schools.misc.ui.reduceMotionPatch
import app.w3s.patches.w3schools.misc.ui.skipOnboardingToursPatch
import app.w3s.patches.w3schools.misc.update.BYPASS_FORCED_UPDATES_TOGGLE
import app.w3s.patches.w3schools.misc.update.bypassForcedUpdatesPatch
import app.w3s.patches.w3schools.misc.update.disablePlayStoreUpdatesPatch
import app.w3s.patches.w3schools.shared.AkiraRuntime
import app.w3s.patches.w3schools.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class W3SchoolsPatchesTest {
    companion object {
        internal val allToggleSpecs = listOf(
            UNLIMITED_ENERGY_TOGGLE,
            UNLOCK_CURRICULUM_TOGGLE,
            COPY_CODE_BUTTON_TOGGLE,
            QUIZ_STUDY_HELPER_TOGGLE,
            BYPASS_FORCED_UPDATES_TOGGLE,
            HIDE_UPGRADE_PROMPTS_TOGGLE,
            SKIP_ONBOARDING_TOURS_TOGGLE,
            UNLOCK_ADVENT_CALENDAR_TOGGLE,
            ENABLE_DEV_TOOLS_TOGGLE,
            FAST_STARTUP_TOGGLE,
            DISABLE_PUSH_PROMPTS_TOGGLE,
            AMOLED_DARK_THEME_TOGGLE,
            ENABLE_PINCH_ZOOM_TOGGLE,
            INSTANT_DIALOGUE_TOGGLE,
            FOCUS_NAVIGATION_TOGGLE,
            MUTE_DUEL_MUSIC_TOGGLE,
            REMEMBER_LESSON_POSITION_TOGGLE,
            CUSTOM_TEXT_SIZE_TOGGLE,
            SKIP_COMPLETION_SCREENS_TOGGLE,
            REDUCE_MOTION_TOGGLE,
            CUSTOM_FONT_TOGGLE,
            DEFAULT_START_TAB_TOGGLE,
            CLEAN_TOP_BAR_TOGGLE,
            CODE_THEME_TOGGLE,
        )

        internal val allPatches = listOf(
            akiraPatchesSettingsPatch,
            unlimitedEnergyPatch,
            unlockCurriculumMapPatch,
            rememberLessonPositionPatch,
            copyCodeButtonPatch,
            quizStudyHelperPatch,
            skipCompletionScreensPatch,
            bypassForcedUpdatesPatch,
            disablePlayStoreUpdatesPatch,
            disableTelemetryPatch,
            hideUpgradePromptsPatch,
            skipOnboardingToursPatch,
            unlockAdventCalendarPatch,
            enableDeveloperToolsPatch,
            fastStartupPatch,
            disablePushPromptsPatch,
            microGRESupportPatch,
            amoledDarkThemePatch,
            codeThemePatch,
            enablePinchToZoomPatch,
            customTextSizePatch,
            customFontPatch,
            defaultStartTabPatch,
            cleanTopBarPatch,
            instantDialoguePatch,
            customizeNavigationBarPatch,
            muteDuelMusicPatch,
            reduceMotionPatch,
            allowScreenRotationPatch,
            keepScreenAwakePatch,
            highRefreshRatePatch,
        )
    }

    @Test
    fun `all toggle specs and sub-options have unique non-blank keys, valid categories, and copy`() {
        val keys = allToggleSpecs.map { it.key }
        assertEquals(24, keys.size)
        assertEquals(keys.size, keys.toSet().size, "Duplicate toggle keys found")

        val subKeys = allToggleSpecs.flatMap { it.subOptions }.map { it.key }
        assertEquals(17, subKeys.size)
        assertEquals(subKeys.size, subKeys.toSet().size, "Duplicate sub-option keys found")
        assertTrue((keys.toSet() intersect subKeys.toSet()).isEmpty(), "Toggle and sub-option keys must not collide")

        for (spec in allToggleSpecs) {
            assertTrue(spec.key.isNotBlank())
            assertTrue(spec.title.isNotBlank())
            assertTrue(spec.description.isNotBlank())
            assertTrue(spec.category in Constants.CATEGORY_ORDER, "Unknown category: ${spec.category}")
            assertFalse(spec.key.contains('"'))
            for (sub in spec.subOptions) {
                assertTrue(sub.key.isNotBlank())
                assertTrue(sub.title.isNotBlank())
                assertFalse(sub.key.contains('"'))
                if (sub.choices.isNotEmpty()) {
                    assertTrue(sub.defaultValue in sub.choices.map { it.value })
                }
            }
        }
        assertFalse(REDUCE_MOTION_TOGGLE.defaultEnabled)
        assertFalse(INSTANT_DIALOGUE_TOGGLE.defaultEnabled)
        assertFalse(MUTE_DUEL_MUSIC_TOGGLE.defaultEnabled)
        assertTrue(FOCUS_NAVIGATION_TOGGLE.requiresReload)
        assertTrue(UNLIMITED_ENERGY_TOGGLE.requiresReload)
        assertTrue(MUTE_DUEL_MUSIC_TOGGLE.requiresReload)
        assertFalse(CLEAN_TOP_BAR_TOGGLE.requiresReload)
        assertFalse(CODE_THEME_TOGGLE.requiresReload)
    }

    @Test
    fun `enabledExpr, stringExpr, and bootstrapScript emit compact runtime calls, snippets, and master defaults`() {
        val exprTrue = AkiraRuntime.enabledExpr(AkiraRuntime.KEY_UNLIMITED_ENERGY, defaultEnabled = true)
        assertEquals(
            """(globalThis.__w3sAkira?.g("unlimitedEnergy",!0)??!0)""",
            exprTrue,
        )

        val exprFalse = AkiraRuntime.enabledExpr(AkiraRuntime.KEY_FAST_STARTUP, defaultEnabled = false)
        assertEquals(
            """(globalThis.__w3sAkira?.g("fastStartup",!1)??!1)""",
            exprFalse,
        )

        val strExpr = AkiraRuntime.stringExpr(AkiraRuntime.SUBKEY_PINCH_ZOOM_MAX_SCALE, "5")
        assertEquals(
            """(globalThis.__w3sAkira?.v("enablePinchZoom.maxScale","5")??"5")""",
            strExpr,
        )

        val bootOn = AkiraRuntime.bootstrapScript(
            startEnabled = true,
            snippets = listOf("globalThis.__s1=1", "globalThis.__s2=2"),
        )
        assertTrue(bootOn.contains("""k="w3s-akira-patches",d=!0"""))
        assertTrue(bootOn.contains("""v:(p,f)=>{let o=R();return"string"==typeof o[p]?o[p]:f}"""))
        assertTrue(bootOn.contains("try{globalThis.__s1=1}catch{}try{globalThis.__s2=2}catch{}"))
        val bootOff = AkiraRuntime.bootstrapScript(startEnabled = false)
        assertTrue(bootOff.contains("""k="w3s-akira-patches",d=!1"""))

        assertEquals("""a\u003c/script>\"b\nc""", AkiraRuntime.jsEscape("a</script>\"b\nc"))
    }

    @Test
    fun `all user-facing patches declare category, description, and W3Schools compatibility`() {
        assertEquals(31, allPatches.size)
        assertEquals(allPatches.size, allPatches.map { it.name }.toSet().size)
        for (p in allPatches) {
            assertNotNull(p.name, "Patch name must not be null")
            assertNotNull(p.description, "Patch ${p.name} description must not be null")
            assertNotNull(p.category, "Patch ${p.name} category must not be null")
            assertTrue(p.category in Constants.CATEGORY_ORDER, "Patch ${p.name} has unknown category ${p.category}")
            val compat = p.compatibility
            assertNotNull(compat, "Patch ${p.name} compatibility must not be null")
            assertTrue(
                compat.any { it.packageName == Constants.W3S_PACKAGE_NAME },
                "Patch ${p.name} must target ${Constants.W3S_PACKAGE_NAME}",
            )
        }
    }

    @Test
    fun `patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = microGRESupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
        assertEquals("app.revanced", vendorOpt.default)
        try {
            vendorOpt.value = "org.microg"
            assertEquals("org.microg", vendorOpt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "not valid package!"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "com.google"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "com.google.fork"
            }
        } finally {
            vendorOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val startOpt = akiraPatchesSettingsPatch.options["startEnabled"] as Option<Boolean>
        assertEquals(true, startOpt.default)

        @Suppress("UNCHECKED_CAST")
        val titleOpt = akiraPatchesSettingsPatch.options["menuTitle"] as Option<String>
        assertEquals("Akira patches", titleOpt.default)
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                titleOpt.value = "   "
            }
            assertFailsWith<OptionException.ValueValidationException> {
                titleOpt.value = "x".repeat(33)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                titleOpt.value = "Bad\nTitle"
            }
        } finally {
            titleOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val zoomScaleOpt = enablePinchToZoomPatch.options["maxZoomScale"] as Option<String>
        assertEquals("5", zoomScaleOpt.default)
        try {
            zoomScaleOpt.value = "8"
            assertEquals("8", zoomScaleOpt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                zoomScaleOpt.value = "99"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                zoomScaleOpt.value = ""
            }
        } finally {
            zoomScaleOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val textScaleOpt = customTextSizePatch.options["textScale"] as Option<String>
        assertEquals("1.15", textScaleOpt.default)
        try {
            textScaleOpt.value = "system"
            assertEquals("system", textScaleOpt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                textScaleOpt.value = "2.5"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                textScaleOpt.value = ""
            }
        } finally {
            textScaleOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val rotationOpt = allowScreenRotationPatch.options["rotationMode"] as Option<String>
        assertEquals("unspecified", rotationOpt.default)
        try {
            rotationOpt.value = "fullSensor"
            assertEquals("fullSensor", rotationOpt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                rotationOpt.value = "landscape"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                rotationOpt.value = ""
            }
        } finally {
            rotationOpt.reset()
        }

        assertEquals(true, disableTelemetryPatch.options["disableMetaSdk"].default)
        assertEquals(true, disableTelemetryPatch.options["disableRevenueCatTelemetry"].default)
        assertEquals(true, disableTelemetryPatch.options["disableGoogleTagManager"].default)

        assertEquals(true, customizeNavigationBarPatch.options["hideClashAndQuests"].default)
        assertEquals(true, customizeNavigationBarPatch.options["hideLeaderboard"].default)
        assertEquals(true, customizeNavigationBarPatch.options["hideCertificates"].default)

        @Suppress("UNCHECKED_CAST")
        val paletteOpt = amoledDarkThemePatch.options["defaultPalette"] as Option<String>
        assertEquals("amoled", paletteOpt.default)
        try {
            for (p in VALID_DARK_PALETTES) {
                paletteOpt.value = p
                assertEquals(p, paletteOpt.value)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                paletteOpt.value = "solarized"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                paletteOpt.value = ""
            }
        } finally {
            paletteOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val uiFontOpt = customFontPatch.options["uiFont"] as Option<String>
        assertEquals("sans", uiFontOpt.default)
        try {
            for (f in VALID_UI_FONTS) {
                uiFontOpt.value = f
                assertEquals(f, uiFontOpt.value)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                uiFontOpt.value = "comic"
            }
        } finally {
            uiFontOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val codeFontOpt = customFontPatch.options["codeFont"] as Option<String>
        assertEquals("jetbrains", codeFontOpt.default)
        try {
            for (f in VALID_CODE_FONTS) {
                codeFontOpt.value = f
                assertEquals(f, codeFontOpt.value)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                codeFontOpt.value = "serif"
            }
        } finally {
            codeFontOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val startTabOpt = defaultStartTabPatch.options["startTab"] as Option<String>
        assertEquals("/home", startTabOpt.default)
        try {
            for (route in VALID_START_TABS) {
                startTabOpt.value = route
                assertEquals(route, startTabOpt.value)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                startTabOpt.value = "/settings"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                startTabOpt.value = "javascript:alert(1)"
            }
        } finally {
            startTabOpt.reset()
        }

        assertEquals(false, cleanTopBarPatch.options["hideXp"].default)
        assertEquals(true, cleanTopBarPatch.options["hideStreak"].default)
        assertEquals(false, cleanTopBarPatch.options["hideEnergy"].default)

        @Suppress("UNCHECKED_CAST")
        val refreshOpt = highRefreshRatePatch.options["refreshMode"] as Option<String>
        assertEquals("max", refreshOpt.default)
        try {
            for (m in ALLOWED_HIGH_REFRESH_RATE_MODES) {
                refreshOpt.value = m
                assertEquals(m, refreshOpt.value)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                refreshOpt.value = "60"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                refreshOpt.value = ""
            }
        } finally {
            refreshOpt.reset()
        }

        assertFalse(customFontPatch.default)
        assertFalse(defaultStartTabPatch.default)
        assertFalse(cleanTopBarPatch.default)
        assertFalse(highRefreshRatePatch.default)
        assertFalse(disablePlayStoreUpdatesPatch.default)
    }

    @Test
    fun `AMOLED and multi-palette dark CSS generators remap neutral surfaces while preserving text, borders, and brand accents`() {
        val sampleCss = listOf(
            """:root{--base-background:#ffffff}.dark{""" +
                """--background:24 10% 6%;""" +
                """--base-background:#2c2c2c;""" +
                """--base-bg-card:#3e3b3a;""" +
                """--card:24 10% 9%;""" +
                """--base-text-primary:#2c2c2c;""" +
                """--profile-settings-option-border:#3a3a3a;""" +
                """--brand-green:#04aa6d;""" +
                """--accent-emerald:158 95% 34%}""",
            """.dark{--clash-bg:#0a0a0a;--duel-panel:#4f4f4f}""",
        )

        val css = generateAmoledCssOverride(sampleCss)
        assertTrue(css.startsWith("html.dark.akira-amoled{"))
        assertTrue(css.contains("--background:0 0% 0%"))
        assertTrue(css.contains("--base-background:#000000"))
        assertTrue(css.contains("--clash-bg:#000000"))
        assertTrue(css.contains("--base-bg-card:#100f0e"))
        assertTrue(css.contains("--duel-panel:#141414"))
        assertTrue(css.contains("--card:24 10% 2.25%"))
        assertFalse(css.contains("--base-text-primary"))
        assertFalse(css.contains("--profile-settings-option-border"))
        assertFalse(css.contains("--brand-green"))
        assertFalse(css.contains("--accent-emerald"))

        val allCss = generateDarkThemeCssOverrides(sampleCss)
        assertEquals(5, DARK_THEME_PALETTES.size)
        for (palette in DARK_THEME_PALETTES) {
            assertTrue(allCss.contains("${palette.selector}{"), "Missing selector ${palette.selector}")
            assertTrue(allCss.contains("--base-background:${palette.baseHex}"), "Missing baseHex for ${palette.id}")
            assertTrue(allCss.contains("--background:${palette.backgroundHsl}"), "Missing backgroundHsl for ${palette.id}")
            assertTrue(isValidDarkPalette(palette.id))
        }
        assertFalse(isValidDarkPalette("unknown"))
        assertFalse(allCss.contains("--base-text-primary"))
        assertFalse(allCss.contains("--brand-green"))
    }

    @Test
    fun `custom font CSS rules and high refresh rate ceiling helpers behave deterministically`() {
        assertTrue(CUSTOM_FONT_CSS.contains("html.akira-ui-sans{--font-pixel:"))
        assertTrue(CUSTOM_FONT_CSS.contains("--font-font-pixel:"))
        assertTrue(CUSTOM_FONT_CSS.contains("html.akira-ui-mono{--font-pixel:var(--font-mono)"))
        assertTrue(CUSTOM_FONT_CSS.contains("html.akira-code-sysmono{--font-mono:"))
        assertTrue(CUSTOM_FONT_CSS.contains("html.akira-code-sans{--font-mono:"))
        assertTrue(CUSTOM_FONT_CSS.contains("letter-spacing:normal"))

        assertEquals(91.5f, ceilingHzForMode("90"))
        assertEquals(121.5f, ceilingHzForMode("120"))
        assertEquals(Float.MAX_VALUE, ceilingHzForMode("max"))
        assertEquals(Float.MAX_VALUE, ceilingHzForMode("anything"))
        assertTrue(isValidHighRefreshRateMode("max"))
        assertTrue(isValidHighRefreshRateMode("120"))
        assertTrue(isValidHighRefreshRateMode("90"))
        assertFalse(isValidHighRefreshRateMode("60"))

        assertEquals(5, CODE_THEME_PALETTES.size)
        assertEquals(5, VALID_CODE_THEME_PALETTES.size)
        assertEquals(5, VALID_CODE_FONT_SIZES.size)
        for (p in CODE_THEME_PALETTES) {
            assertTrue(CODE_THEME_CSS.contains("html.akira-code-${p.id}{--code-viewer-bg:${p.bg}"))
            assertTrue(isValidCodeThemePalette(p.id))
        }
        assertFalse(isValidCodeThemePalette("unknown"))
        for (sz in VALID_CODE_FONT_SIZES) {
            assertTrue(CODE_THEME_CSS.contains("html.akira-codesz-$sz "))
            assertTrue(isValidCodeFontSize(sz))
        }
        assertFalse(isValidCodeFontSize("99"))
    }

    @Test
    fun `Capacitor config zoom helper injects or updates zoomEnabled deterministically`() {
        val withoutKey = """{"appId":"com.w3schools.app.prod","appName":"W3Schools"}"""
        val added = enableCapacitorZoomJson(withoutKey)
        assertTrue(added.contains(""""zoomEnabled": true,"""))
        assertTrue(added.contains(""""appId":"com.w3schools.app.prod""""))

        val withFalse = """{"zoomEnabled": false, "appId": "com.w3schools.app.prod"}"""
        val updated = enableCapacitorZoomJson(withFalse)
        assertEquals("""{"zoomEnabled": true, "appId": "com.w3schools.app.prod"}""", updated)

        assertFailsWith<PatchException> {
            enableCapacitorZoomJson("not-json")
        }
    }
}
