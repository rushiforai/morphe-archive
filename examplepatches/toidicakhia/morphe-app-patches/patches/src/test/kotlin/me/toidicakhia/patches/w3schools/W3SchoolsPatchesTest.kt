// patches/src/test/kotlin/me/toidicakhia/patches/w3schools/W3SchoolsPatchesTest.kt
package me.toidicakhia.patches.w3schools

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import me.toidicakhia.patches.shared.gms.GmsConstants
import me.toidicakhia.patches.shared.gms.MicroGResourceSession
import me.toidicakhia.patches.shared.gms.applyMicroGManifestEdits
import me.toidicakhia.patches.shared.gms.rewriteGmsString
import me.toidicakhia.patches.w3schools.curriculum.REMEMBER_LESSON_POSITION_TOGGLE
import me.toidicakhia.patches.w3schools.curriculum.UNLOCK_CURRICULUM_TOGGLE
import me.toidicakhia.patches.w3schools.curriculum.rememberLessonPositionPatch
import me.toidicakhia.patches.w3schools.curriculum.unlockCurriculumMapPatch
import me.toidicakhia.patches.w3schools.energy.UNLIMITED_ENERGY_TOGGLE
import me.toidicakhia.patches.w3schools.energy.unlimitedEnergyPatch
import me.toidicakhia.patches.w3schools.learning.*
import me.toidicakhia.patches.w3schools.misc.debug.ENABLE_DEV_TOOLS_TOGGLE
import me.toidicakhia.patches.w3schools.misc.debug.enableDeveloperToolsPatch
import me.toidicakhia.patches.w3schools.misc.gms.microGRESupportPatch
import me.toidicakhia.patches.w3schools.misc.notifications.DISABLE_PUSH_PROMPTS_TOGGLE
import me.toidicakhia.patches.w3schools.misc.notifications.disablePushPromptsPatch
import me.toidicakhia.patches.w3schools.misc.privacy.*
import me.toidicakhia.patches.w3schools.misc.seasonal.UNLOCK_ADVENT_CALENDAR_TOGGLE
import me.toidicakhia.patches.w3schools.misc.seasonal.unlockAdventCalendarPatch
import me.toidicakhia.patches.w3schools.misc.settings.w3schoolsPatchesSettingsPatch
import me.toidicakhia.patches.w3schools.misc.startup.FAST_STARTUP_TOGGLE
import me.toidicakhia.patches.w3schools.misc.startup.fastStartupPatch
import me.toidicakhia.patches.w3schools.misc.system.*
import me.toidicakhia.patches.w3schools.misc.theme.*
import me.toidicakhia.patches.w3schools.misc.ui.*
import me.toidicakhia.patches.w3schools.misc.update.BYPASS_FORCED_UPDATES_TOGGLE
import me.toidicakhia.patches.w3schools.misc.update.bypassForcedUpdatesPatch
import me.toidicakhia.patches.w3schools.misc.update.disablePlayStoreUpdatesPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.Constants
import me.toidicakhia.patches.w3schools.shared.CssWorkspace
import me.toidicakhia.patches.w3schools.shared.toSmaliHex

class W3SchoolsPatchesTest {
    companion object {
        internal val allToggleSpecs = listOf(UNLIMITED_ENERGY_TOGGLE, UNLOCK_CURRICULUM_TOGGLE, COPY_CODE_BUTTON_TOGGLE,
            QUIZ_STUDY_HELPER_TOGGLE, BYPASS_FORCED_UPDATES_TOGGLE, HIDE_UPGRADE_PROMPTS_TOGGLE,
            SKIP_ONBOARDING_TOURS_TOGGLE, UNLOCK_ADVENT_CALENDAR_TOGGLE, ENABLE_DEV_TOOLS_TOGGLE, FAST_STARTUP_TOGGLE,
            DISABLE_PUSH_PROMPTS_TOGGLE, AMOLED_DARK_THEME_TOGGLE, ENABLE_PINCH_ZOOM_TOGGLE, INSTANT_DIALOGUE_TOGGLE,
            FOCUS_NAVIGATION_TOGGLE, MUTE_DUEL_MUSIC_TOGGLE, REMEMBER_LESSON_POSITION_TOGGLE, CUSTOM_TEXT_SIZE_TOGGLE,
            SKIP_COMPLETION_SCREENS_TOGGLE, REDUCE_MOTION_TOGGLE, CUSTOM_FONT_TOGGLE, DEFAULT_START_TAB_TOGGLE,
            CLEAN_TOP_BAR_TOGGLE, CODE_THEME_TOGGLE)

        internal val allPatches = listOf(w3schoolsPatchesSettingsPatch, unlimitedEnergyPatch, unlockCurriculumMapPatch,
            rememberLessonPositionPatch, copyCodeButtonPatch, quizStudyHelperPatch, skipCompletionScreensPatch,
            bypassForcedUpdatesPatch, disablePlayStoreUpdatesPatch, disableTelemetryPatch, hideUpgradePromptsPatch,
            skipOnboardingToursPatch, unlockAdventCalendarPatch, enableDeveloperToolsPatch, fastStartupPatch,
            disablePushPromptsPatch, microGRESupportPatch, amoledDarkThemePatch, codeThemePatch, enablePinchToZoomPatch,
            customTextSizePatch, customFontPatch, defaultStartTabPatch, cleanTopBarPatch, instantDialoguePatch,
            customizeNavigationBarPatch, muteDuelMusicPatch, reduceMotionPatch, allowScreenRotationPatch,
            keepScreenAwakePatch, highRefreshRatePatch, w3SchoolsTrustUserCertificatesPatch)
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
        val expectedDefaultOffToggles = setOf(AMOLED_DARK_THEME_TOGGLE.key, CODE_THEME_TOGGLE.key,
            CUSTOM_FONT_TOGGLE.key, CUSTOM_TEXT_SIZE_TOGGLE.key, CLEAN_TOP_BAR_TOGGLE.key, FOCUS_NAVIGATION_TOGGLE.key,
            DEFAULT_START_TAB_TOGGLE.key, INSTANT_DIALOGUE_TOGGLE.key, MUTE_DUEL_MUSIC_TOGGLE.key,
            REDUCE_MOTION_TOGGLE.key, SKIP_COMPLETION_SCREENS_TOGGLE.key, UNLOCK_ADVENT_CALENDAR_TOGGLE.key)
        assertEquals(12, expectedDefaultOffToggles.size)
        assertEquals(
            expectedDefaultOffToggles,
            allToggleSpecs.filterNot { it.defaultEnabled }.map { it.key }.toSet(),
            "Only the 12 subjective preference toggles should have defaultEnabled = false",
        )
        assertEquals(
            12,
            allToggleSpecs.count { it.defaultEnabled },
            "The 12 core/universal QoL/dev toggles should have defaultEnabled = true",
        )
        assertTrue(FOCUS_NAVIGATION_TOGGLE.requiresReload)
        assertTrue(UNLIMITED_ENERGY_TOGGLE.requiresReload)
        assertTrue(MUTE_DUEL_MUSIC_TOGGLE.requiresReload)
        assertFalse(CLEAN_TOP_BAR_TOGGLE.requiresReload)
        assertFalse(CODE_THEME_TOGGLE.requiresReload)
        assertFalse(ENABLE_DEV_TOOLS_TOGGLE.requiresReload)
        assertTrue(
            ENABLE_DEV_TOOLS_TOGGLE.subOptions.single { it.key == AkiraRuntime.SUBKEY_DEV_TOOLS_MAP_DEBUG }.requiresReload,
            "enableDevTools.mapDebug sub-option must declare requiresReload = true",
        )
    }

    @Test
    fun `enabledExpr, stringExpr, and bootstrapScript emit compact runtime calls, snippets, and master defaults`() {
        val exprTrue = AkiraRuntime.enabledExpr(AkiraRuntime.KEY_UNLIMITED_ENERGY, defaultEnabled = true)
        assertEquals("""(globalThis.__w3sAkira?.g("unlimitedEnergy",!0)??!0)""", exprTrue)

        val exprFalse = AkiraRuntime.enabledExpr(AkiraRuntime.KEY_FAST_STARTUP, defaultEnabled = false)
        assertEquals("""(globalThis.__w3sAkira?.g("fastStartup",!1)??!1)""", exprFalse)

        val strExpr = AkiraRuntime.stringExpr(AkiraRuntime.SUBKEY_PINCH_ZOOM_MAX_SCALE, "5")
        assertEquals("""(globalThis.__w3sAkira?.v("enablePinchZoom.maxScale","5")??"5")""", strExpr)

        val copyExpr = AkiraRuntime.copyCall("__t")
        assertTrue(copyExpr.contains("""globalThis.__w3sAkira?.cp"""))
        assertTrue(copyExpr.contains("""globalThis.navigator?.clipboard?.writeText"""))
        assertFalse(copyExpr.contains("""createElement("textarea")"""))

        val bootOn = AkiraRuntime.bootstrapScript(startEnabled = true,
            snippets = listOf("globalThis.__s1=1", "globalThis.__s2=2"))
        assertTrue(bootOn.contains("""k="w3s-akira-patches",d=!0"""))
        assertTrue(bootOn.contains("""H=(o,p)=>Object.prototype.hasOwnProperty.call(o,p)"""))
        assertTrue(
            bootOn.contains(
                """C=o=>{let r=Object.create(null);if(o&&"object"==typeof o&&!Array.isArray(o))for(let p of Object.keys(o))"__proto__"!==p&&"constructor"!==p&&"prototype"!==p&&(r[p]=o[p]);return r}""",
            ),
        )
        assertTrue(bootOn.contains("""v:(p,f)=>{let o=R();return H(o,p)&&"string"==typeof o[p]?o[p]:f}"""))
        assertTrue(bootOn.contains("""cp:async t=>"""))
        assertTrue(
            bootOn.contains(
                """try{doc.body.append(ta),ta.select(),ta.setSelectionRange?.(0,t.length);return!!doc.execCommand?.("copy")}finally{""",
            ),
        )
        assertTrue(bootOn.contains("try{globalThis.__s1=1}catch{}try{globalThis.__s2=2}catch{}"))
        assertEquals(
            """f(),"loading"===document.readyState&&document.addEventListener?.("DOMContentLoaded",f,{once:!0})""",
            AkiraRuntime.domReadyCall())
        assertEquals(
            """o(),"loading"===document.readyState&&document.addEventListener?.("DOMContentLoaded",o,{once:!0})""",
            AkiraRuntime.domReadyCall("o"))
        val bootOff = AkiraRuntime.bootstrapScript(startEnabled = false)
        assertTrue(bootOff.contains("""k="w3s-akira-patches",d=!1"""))

        assertEquals("""a\u003c/script>\"b\nc""", AkiraRuntime.jsEscape("a</script>\"b\nc"))
    }

    @Test
    fun `all user-facing patches declare category, description, and W3Schools compatibility`() {
        assertEquals(32, allPatches.size)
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
        assertEquals("app.morphe", vendorOpt.default)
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
        val startOpt = w3schoolsPatchesSettingsPatch.options["startEnabled"] as Option<Boolean>
        assertEquals(true, startOpt.default)

        @Suppress("UNCHECKED_CAST")
        val titleOpt = w3schoolsPatchesSettingsPatch.options["menuTitle"] as Option<String>
        assertEquals("W3Schools patches", titleOpt.default)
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

        val expectedExpertOnlyPatches = setOf(enableDeveloperToolsPatch.name, microGRESupportPatch.name,
            disablePlayStoreUpdatesPatch.name, quizStudyHelperPatch.name, keepScreenAwakePatch.name,
            allowScreenRotationPatch.name, highRefreshRatePatch.name, w3SchoolsTrustUserCertificatesPatch.name)
        val actualDefaultOff = allPatches.filterNot { it.default }.map { it.name }.toSet()
        val actualDefaultOn = allPatches.filter { it.default }.map { it.name }.toSet()
        assertEquals(expectedExpertOnlyPatches, actualDefaultOff, "Expected exactly 8 Expert-only patches at default = false")
        assertEquals(8, actualDefaultOff.size)
        assertEquals(24, actualDefaultOn.size)
        assertTrue(actualDefaultOn.contains(disablePushPromptsPatch.name))
        assertTrue(actualDefaultOn.contains(fastStartupPatch.name))
        assertTrue(actualDefaultOn.contains(skipOnboardingToursPatch.name))
        assertTrue(actualDefaultOn.contains(enablePinchToZoomPatch.name))
        assertTrue(actualDefaultOn.contains(customFontPatch.name))
        assertTrue(actualDefaultOn.contains(defaultStartTabPatch.name))
        assertTrue(actualDefaultOn.contains(cleanTopBarPatch.name))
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
                """--code-viewer-bg:#1e1e1e;""" +
                """--code-viewer-gutter-bg:#181818;""" +
                """--code-viewer-text:#d4d4d4;""" +
                """--brand-green:#04aa6d;""" +
                """--accent-emerald:158 95% 34%}""",
            """.dark{--clash-bg:#0a0a0a;--duel-panel:#4f4f4f}""",
        )

        val css = generateAmoledCssOverride(sampleCss)
        assertTrue(css.startsWith("html.dark.akira-amoled{color-scheme:dark;"))
        assertTrue(css.contains("--background:0 0% 0%"))
        assertTrue(css.contains("--base-background:#000000"))
        assertTrue(css.contains("--clash-bg:#000000"))
        assertTrue(css.contains("--base-bg-card:#100f0e"))
        assertTrue(css.contains("--duel-panel:#141414"))
        assertTrue(css.contains("--card:24 10% 2.25%"))
        assertFalse(css.contains("--base-text-primary"))
        assertFalse(css.contains("--profile-settings-option-border"))
        assertFalse(css.contains("--code-viewer-bg"))
        assertFalse(css.contains("--code-viewer-gutter-bg"))
        assertFalse(css.contains("--code-viewer-text"))
        assertFalse(css.contains("--brand-green"))
        assertFalse(css.contains("--accent-emerald"))

        val allCss = generateDarkThemeCssOverrides(sampleCss)
        assertEquals(5, DARK_THEME_PALETTES.size)
        for (palette in DARK_THEME_PALETTES) {
            assertTrue(allCss.contains("${palette.selector}{color-scheme:dark;"),
                "Missing color-scheme:dark selector for ${palette.selector}")
            assertTrue(allCss.contains("--base-background:${palette.baseHex}"), "Missing baseHex for ${palette.id}")
            assertTrue(allCss.contains("--background:${palette.backgroundHsl}"),
                "Missing backgroundHsl for ${palette.id}")
            assertTrue(isValidDarkPalette(palette.id))
        }
        assertFalse(isValidDarkPalette("unknown"))
        assertFalse(allCss.contains("--base-text-primary"))
        assertFalse(allCss.contains("--code-viewer-"))
        assertFalse(allCss.contains("--brand-green"))
    }

    @Test
    fun `custom font CSS rules and high refresh rate ceiling helpers behave deterministically`() {
        assertTrue(CUSTOM_FONT_CSS.contains("html.akira-ui-sans{--font-pixel:var(--font-geist,system-ui,sans-serif)"))
        assertTrue(CUSTOM_FONT_CSS.contains("--font-font-pixel:var(--font-geist,system-ui,sans-serif)"))
        assertTrue(CUSTOM_FONT_CSS.contains("html.akira-ui-mono{--font-pixel:\"JetBrains Mono\",ui-monospace,monospace;--font-font-pixel:\"JetBrains Mono\",ui-monospace,monospace}"))
        assertFalse(CUSTOM_FONT_CSS.contains("html.akira-ui-mono{--font-pixel:var(--font-mono)"))
        assertTrue(CUSTOM_FONT_CSS.contains("html.akira-code-sysmono{--font-mono:"))
        assertTrue(CUSTOM_FONT_CSS.contains("html.akira-code-sans{--font-mono:var(--font-geist,system-ui,sans-serif)"))
        assertFalse(CUSTOM_FONT_CSS.contains("-apple-system"))
        assertTrue(
            CUSTOM_FONT_CSS.contains(
                ":is(html.akira-ui-sans,html.akira-ui-mono) :is(.font-pixel,.advent-title,.advent-eyebrow,.advent-btn,.clash-tag){letter-spacing:normal}",
            ),
        )

        assertTrue(REDUCE_MOTION_CSS.contains("html.akira-reduce-motion{scroll-behavior:auto!important}"))
        assertTrue(REDUCE_MOTION_CSS.contains("html.akira-reduce-motion *:not(.animate-spin)"))
        assertTrue(REDUCE_MOTION_CSS.contains("animation-iteration-count:1!important"))
        assertTrue(REDUCE_MOTION_CSS.contains("animation-delay:0ms!important"))
        assertTrue(REDUCE_MOTION_CSS.contains("transition-delay:0ms!important"))
        assertTrue(REDUCE_MOTION_BOOTSTRAP_SNIPPET.contains("prefers-reduced-motion"))
        assertTrue(REDUCE_MOTION_BOOTSTRAP_SNIPPET.contains("no-preference"))
        assertTrue(REDUCE_MOTION_BOOTSTRAP_SNIPPET.contains("""prop === "onchange""""))
        assertTrue(REDUCE_MOTION_BOOTSTRAP_SNIPPET.contains("options.signal"))
        assertTrue(REDUCE_MOTION_BOOTSTRAP_SNIPPET.contains("classList?.toggle"))
        assertTrue(
            REDUCE_MOTION_BOOTSTRAP_SNIPPET.lines().size > 20,
            "REDUCE_MOTION_BOOTSTRAP_SNIPPET should be structured multi-line JS",
        )
        assertTrue(amoledBootstrapSnippet().contains("MutationObserver"))
        assertTrue(amoledBootstrapSnippet().contains("mo?.takeRecords?.()"))
        for (cls in listOf(
            ".akira-sr-only{",
            ".akira-target{",
            "@media (pointer:coarse){",
            ".akira-btn-sm{",
            ".akira-btn-md{",
            ".akira-btn-lg{",
            ".akira-input-min{",
            ".akira-resize-y{",
            ".akira-focus:focus-visible{",
            "@media (forced-colors:active){",
            ".akira-sublist{",
            ".akira-helper{",
            ".akira-px-lbl{",
        )) {
            assertTrue(CssWorkspace.AKIRA_UI_CSS.contains(cls), "Missing $cls in AKIRA_UI_CSS")
        }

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
            assertTrue(CODE_THEME_CSS.contains("html.akira-code-${p.id}:not(#_){--code-viewer-bg:${p.bg}"))
            assertTrue(
                CODE_THEME_CSS.contains(
                    "html.akira-code-${p.id} .w3s-code-block,html.akira-code-${p.id} .question-code-theme{color-scheme:dark}",
                ),
            )
            assertTrue(
                CODE_THEME_CSS.contains(
                    "html.akira-code-${p.id} .question-code-theme{background:${p.bg};scrollbar-color:${p.border} ${p.bg}}",
                ),
            )
            assertTrue(CODE_THEME_CSS.contains("border-inline-start-color:${p.accent}!important"))
            assertTrue(isValidCodeThemePalette(p.id))
        }
        assertFalse(CODE_THEME_CSS.contains("border-left-color"))
        assertFalse(isValidCodeThemePalette("unknown"))
        val expectedRems = mapOf(
            "12" to "0.75rem",
            "13" to "0.8125rem",
            "14" to "0.875rem",
            "15" to "0.9375rem",
            "16" to "1rem",
        )
        for (sz in VALID_CODE_FONT_SIZES) {
            assertTrue(CODE_THEME_CSS.contains("html.akira-codesz-$sz "))
            assertTrue(CODE_THEME_CSS.contains("font-size:${expectedRems.getValue(sz)}!important"))
            assertFalse(CODE_THEME_CSS.contains("font-size:${sz}px!important"))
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

        val nestedOnly = """{"appId":"com.w3schools.app.prod","plugins":{"WebView":{"zoomEnabled":false}}}"""
        val nestedAdded = enableCapacitorZoomJson(nestedOnly)
        assertTrue(nestedAdded.contains("\n  \"zoomEnabled\": true,"))
        assertTrue(nestedAdded.contains(""""WebView":{"zoomEnabled":false}"""))

        val nestedAndTopLevel = """{"plugins":{"WebView":{"zoomEnabled":false}},"note":"} {\"zoomEnabled\":false}","zoomEnabled": false}"""
        val nestedUpdated = enableCapacitorZoomJson(nestedAndTopLevel)
        assertEquals(
            """{"plugins":{"WebView":{"zoomEnabled":false}},"note":"} {\"zoomEnabled\":false}","zoomEnabled": true}""",
            nestedUpdated,
        )

        assertFailsWith<PatchException> {
            enableCapacitorZoomJson("not-json")
        }
    }

    @Test
    fun `Capacitor zoom rejects ambiguous settings instead of emitting conflicting keys`() {
        assertFailsWith<PatchException> {
            enableCapacitorZoomJson("""{"zoomEnabled":"false"}""")
        }
        assertFailsWith<PatchException> {
            enableCapacitorZoomJson("""{"zoomEnabled":true,"zoomEnabled":false}""")
        }
    }

    private fun parseXml(xml: String): org.w3c.dom.Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    @Test
    fun `runtime storage key and helper global preserve upgrade compatibility`() {
        assertEquals("w3s-akira-patches", AkiraRuntime.STORAGE_KEY)
        assertEquals("w3s-akira-duel-cache", DUEL_CACHE_STORAGE_KEY)
        assertEquals("__w3sAkira", AkiraRuntime.HELPER_GLOBAL)
    }

    @Test
    fun `DOM manifest helpers and hybrid session holders behave deterministically`() {
        val manifest = parseXml(
            """<manifest package="com.w3schools.app.prod" android:versionCode="860">
                <application>
                    <activity android:name="com.w3schools.app.MainActivity" android:screenOrientation="portrait"/>
                    <meta-data android:name="com.facebook.sdk.AutoLogAppEventsEnabled" android:value="true"/>
                </application>
            </manifest>
            """.trimIndent(),
        )
        assertTrue(applyScreenRotationToManifest(manifest, "fullSensor"))
        val activity = manifest.getElementsByTagName("activity").item(0) as org.w3c.dom.Element
        assertEquals("fullSensor", activity.getAttribute("android:screenOrientation"))
        val noMainActivity =
            parseXml("""<manifest><application><activity android:name=".OtherActivity"/></application></manifest>""")
        assertFalse(applyScreenRotationToManifest(noMainActivity, "fullSensor"))

        applyMetaOptOutToManifest(manifest)
        val metaMap = (0 until manifest.getElementsByTagName("meta-data").length)
            .map { manifest.getElementsByTagName("meta-data").item(it) as org.w3c.dom.Element }
            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals("false", metaMap["com.facebook.sdk.AutoLogAppEventsEnabled"])
        assertEquals("false", metaMap["com.facebook.sdk.AdvertiserIDCollectionEnabled"])
        assertEquals("false", metaMap["com.facebook.sdk.CodelessDebugLogEnabled"])

        val adConfig = parseXml(
            """<ad-services-config>
                <attribution allowAllToAccess="true"/>
                <custom-audiences allowAllToAccess="true"/>
                <topics allowAllToAccess="true"/>
            </ad-services-config>
            """.trimIndent(),
        )
        applyAdServicesOptOut(adConfig)
        listOf("attribution", "custom-audiences", "topics").forEach { tag ->
            val el = adConfig.getElementsByTagName(tag).item(0) as org.w3c.dom.Element
            assertEquals("false", el.getAttribute("allowAllToAccess"))
        }

        val gmsManifest = parseXml(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="com.google.android.c2dm.permission.RECEIVE"/>
                <application>
                    <receiver android:permission="com.google.android.c2dm.permission.SEND"/>
                </application>
            </manifest>
            """.trimIndent(),
        )
        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "org.microg") }
        applyMicroGManifestEdits(
            gmsManifest,
            "org.microg",
            permReplacements,
            Constants.W3S_PACKAGE_NAME,
            Constants.W3S_SIGNATURE_SHA1,
        )
        val usesPerm = gmsManifest.getElementsByTagName("uses-permission").item(0) as org.w3c.dom.Element
        assertEquals("org.microg.android.c2dm.permission.RECEIVE", usesPerm.getAttribute("android:name"))
        val receiver = gmsManifest.getElementsByTagName("receiver").item(0) as org.w3c.dom.Element
        assertEquals("org.microg.android.c2dm.permission.SEND", receiver.getAttribute("android:permission"))
        val pkgNames = (0 until gmsManifest.getElementsByTagName("package").length)
            .map {
                (
                    gmsManifest.getElementsByTagName("package")
                        .item(it) as org.w3c.dom.Element
                    ).getAttribute("android:name")
            }
        assertTrue("org.microg.android.gms" in pkgNames)
        val gmsMeta = (0 until gmsManifest.getElementsByTagName("meta-data").length)
            .map { gmsManifest.getElementsByTagName("meta-data").item(it) as org.w3c.dom.Element }
            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals(Constants.W3S_PACKAGE_NAME, gmsMeta["org.microg.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals("org.microg.android.gms", gmsMeta["org.microg.MICROG_PACKAGE_NAME"])

        val revancedPerms = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "app.revanced") }
        applyMicroGManifestEdits(
            gmsManifest,
            "app.revanced",
            revancedPerms,
            Constants.W3S_PACKAGE_NAME,
            Constants.W3S_SIGNATURE_SHA1,
        )
        val updatedMeta = (0 until gmsManifest.getElementsByTagName("meta-data").length)
            .map { gmsManifest.getElementsByTagName("meta-data").item(it) as org.w3c.dom.Element }
            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals(Constants.W3S_PACKAGE_NAME, updatedMeta["app.revanced.android.gms.SPOOFED_PACKAGE_NAME"])

        DisableTelemetryResourceSession.applyMetaXml = true
        DisableTelemetryResourceSession.reset()
        assertFalse(DisableTelemetryResourceSession.applyMetaXml)

        MicroGResourceSession.pending = "org.microg" to permReplacements
        MicroGResourceSession.reset()
        assertNull(MicroGResourceSession.pending)
    }

    @Test
    fun `rewriteGmsString handles exact, content authority, and unrelated URIs without double rewriting`() {
        val vendor = "org.microg"
        val exact = mapOf(
            "com.google" to vendor,
            "com.google.android.gms" to "$vendor.android.gms",
        )
        val auths = GmsConstants.AUTHORITIES.associateWith { it.replaceFirst("com.google", vendor) }

        assertEquals("$vendor.android.gms", rewriteGmsString("com.google.android.gms", exact, auths))
        assertEquals(
            "content://org.microg.android.gms.phenotype/foo?x=1",
            rewriteGmsString("content://com.google.android.gms.phenotype/foo?x=1", exact, auths),
        )
        assertNull(rewriteGmsString("content://com.example/bar", exact, auths))
        assertNull(rewriteGmsString("content://org.microg.android.gms.phenotype/foo", exact, auths))
    }

    @Test
    fun `bootstrap snippets guard matchMedia before bind, run once across chunks, and guard palette own properties`() {
        val guardIdx = REDUCE_MOTION_BOOTSTRAP_SNIPPET.indexOf("!globalThis.matchMedia?.__akiraRm")
        val bindIdx = REDUCE_MOTION_BOOTSTRAP_SNIPPET.indexOf(".bind(globalThis)")
        assertTrue(
            guardIdx >= 0 && bindIdx > guardIdx,
            "REDUCE_MOTION_BOOTSTRAP_SNIPPET must check !globalThis.matchMedia?.__akiraRm before .bind(globalThis)",
        )

        val bootOnce = AkiraRuntime.bootstrapScript(snippets = listOf("X()"))
        val snippetIdx = bootOnce.indexOf("try{X()}catch{}")
        assertTrue(snippetIdx > 0, "Expected snippet inside bootstrapScript")
        val hasOnceGuard = bootOnce.contains("__w3sAkiraBoot") && bootOnce.indexOf("__w3sAkiraBoot") < snippetIdx
        assertTrue(
            hasOnceGuard,
            "AkiraRuntime.bootstrapScript must wrap snippets in a once-only guard so multiple chunks do not execute snippets twice",
        )

        val amoledSnippet = amoledBootstrapSnippet("amoled")
        assertTrue(
            amoledSnippet.contains("Object.hasOwn") || amoledSnippet.contains("Object.prototype.hasOwnProperty.call"),
            "amoledBootstrapSnippet must guard palette lookup with Object.hasOwn or hasOwnProperty.call",
        )

        val statusBarRule = amoledStatusBarRules("amoled").single()
        val sampleFn = """function u(e){a={dark:e,color:e?"#2c2c2c":"#ffffff"},d()}"""
        val transformed = statusBarRule.regex.replace(sampleFn, statusBarRule.transform)
        assertTrue(
            transformed.contains("Object.hasOwn") || transformed.contains("Object.prototype.hasOwnProperty.call"),
            "amoledStatusBarRules must guard palette lookup with Object.hasOwn or hasOwnProperty.call",
        )
    }

    @Test
    fun `buildApplyRefreshRateSmali assembles cleanly into 16 registers with valid catch layout`() {
        for (mode in ALLOWED_HIGH_REFRESH_RATE_MODES) {
            val ceilingHex = java.lang.Float.floatToRawIntBits(ceilingHzForMode(mode)).toSmaliHex()
            val helperMethod = ImmutableMethod(
                "Lcom/w3schools/app/MainActivity;",
                "akiraApplyRefreshRate",
                listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(16),
            ).toMutable()

            helperMethod.addInstructions(0, buildApplyRefreshRateSmali(ceilingHex))

            val impl = assertNotNull(helperMethod.implementation)
            assertEquals(16, impl.registerCount, "Mode '$mode' must fit inside 16 registers (v0..v14 + p0)")
            val insns = impl.instructions
            val catchIdx = insns.size - 2
            assertTrue(catchIdx >= 2, "Expected >= 4 instructions for mode '$mode'")
            assertEquals(Opcode.MOVE_EXCEPTION, insns[catchIdx].opcode)
            assertEquals(Opcode.RETURN_VOID, insns[catchIdx - 1].opcode)
            assertEquals(Opcode.RETURN_VOID, insns.last().opcode)

            impl.addCatch(
                "Ljava/lang/Throwable;",
                impl.newLabelForIndex(0),
                impl.newLabelForIndex(catchIdx - 1),
                impl.newLabelForIndex(catchIdx),
            )
            assertEquals(1, impl.tryBlocks.size)
        }
    }

    @Test
    fun `applyKeepScreenAwake rejects insufficient local registers and injects FLAG_KEEP_SCREEN_ON Smali`() {
        val tooFewRegs = ImmutableMethod(
            "Lcom/getcapacitor/BridgeActivity;",
            "onResume",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()
        tooFewRegs.addInstructions(0, "return-void")
        val err = assertFailsWith<PatchException> {
            applyKeepScreenAwake(tooFewRegs)
        }
        assertTrue(err.message.orEmpty().contains("needs >= 2 local registers"))

        val validMethod = ImmutableMethod(
            "Lcom/getcapacitor/BridgeActivity;",
            "onResume",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable()
        validMethod.addInstructions(0, "return-void")
        applyKeepScreenAwake(validMethod)

        val insns = assertNotNull(validMethod.implementation).instructions
        assertEquals(
            listOf(
                Opcode.INVOKE_VIRTUAL,
                Opcode.MOVE_RESULT_OBJECT,
                Opcode.IF_EQZ,
                Opcode.CONST_16,
                Opcode.INVOKE_VIRTUAL,
                Opcode.RETURN_VOID,
            ),
            insns.map { it.opcode },
        )
    }

    @Test
    fun `toSmaliHex formats Int_MIN_VALUE, Short_MIN_VALUE, and const4 bounds accurately`() {
        assertEquals("-0x80000000", Int.MIN_VALUE.toSmaliHex())
        assertEquals("0x7fffffff", Int.MAX_VALUE.toSmaliHex())
        assertEquals("-0x8000", Short.MIN_VALUE.toInt().toSmaliHex())
        assertEquals("0x7fff", Short.MAX_VALUE.toInt().toSmaliHex())
        for (v in -8..7) {
            val expected = if (v >= 0) {
                "0x${v.toString(16)}"
            } else {
                "-0x${(-v).toString(16)}"
            }
            assertEquals(expected, v.toSmaliHex(), "Mismatch for value $v")
        }
    }

    @Test
    fun `disableTelemetryPatch fingerprints match W3Schools 1_0_12 access flags`() {
        val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
        val privateFinal = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value
        val publicStaticFinal = publicFinal or AccessFlags.STATIC.value
        val publicStaticFinalSync = publicStaticFinal or AccessFlags.DECLARED_SYNCHRONIZED.value
        val publicFinalSync = publicFinal or AccessFlags.DECLARED_SYNCHRONIZED.value

        val cases = listOf(
            listOf(FacebookAutoLogAppEventsEnabledFingerprint, "Lcom/facebook/FacebookSdk;", "getAutoLogAppEventsEnabled", emptyList<String>(), "Z", publicStaticFinal),
            listOf(FacebookAdvertiserIdCollectionEnabledFingerprint, "Lcom/facebook/FacebookSdk;", "getAdvertiserIDCollectionEnabled", emptyList<String>(), "Z", publicStaticFinal),
            listOf(FacebookCodelessSetupEnabledFingerprint, "Lcom/facebook/FacebookSdk;", "getCodelessSetupEnabled", emptyList<String>(), "Z", publicStaticFinal),
            listOf(FacebookPublishInstallAsyncFingerprint, "Lcom/facebook/FacebookSdk;", "publishInstallAsync", listOf("Landroid/content/Context;", "Ljava/lang/String;"), "V", publicStaticFinal),
            listOf(FacebookAppEventsManagerStartFingerprint, "Lcom/facebook/appevents/AppEventsManager;", "start", emptyList<String>(), "V", publicStaticFinal),
            listOf(FacebookLogActivateAppEventFingerprint, "Lcom/facebook/appevents/internal/AutomaticAnalyticsLogger;", "logActivateAppEvent", emptyList<String>(), "V", publicStaticFinal),
            listOf(FacebookImplicitPurchaseLoggingEnabledFingerprint, "Lcom/facebook/appevents/internal/AutomaticAnalyticsLogger;", "isImplicitPurchaseLoggingEnabled", emptyList<String>(), "Z", publicStaticFinal),
            listOf(FacebookStartIapLoggingFingerprint, "Lcom/facebook/appevents/iap/InAppPurchaseAutoLogger;", "startIapLogging", listOf("Landroid/content/Context;", "Lcom/facebook/appevents/iap/InAppPurchaseUtils\$BillingClientVersion;"), "V", publicStaticFinalSync),
            listOf(FacebookGpsAraEnableFingerprint, "Lcom/facebook/appevents/gps/ara/GpsAraTriggersManager;", "enable", emptyList<String>(), "V", publicStaticFinal),
            listOf(FacebookGpsPaEnableFingerprint, "Lcom/facebook/appevents/gps/pa/PACustomAudienceClient;", "enable", emptyList<String>(), "V", publicStaticFinal),
            listOf(FacebookGpsTopicsEnableFingerprint, "Lcom/facebook/appevents/gps/topics/GpsTopicsManager;", "enableTopicsObservation", emptyList<String>(), "V", publicStaticFinal),
            listOf(FacebookInstallReferrerTryUpdateFingerprint, "Lcom/facebook/internal/InstallReferrerUtil;", "tryUpdateReferrerInfo", listOf("Lcom/facebook/internal/InstallReferrerUtil\$Callback;"), "V", publicStaticFinal),
            listOf(FacebookAndroidIdViaReflectionFingerprint, "Lcom/facebook/internal/AttributionIdentifiers\$Companion;", "getAndroidIdViaReflection", listOf("Landroid/content/Context;"), "Lcom/facebook/internal/AttributionIdentifiers;", privateFinal),
            listOf(FacebookAndroidIdViaServiceFingerprint, "Lcom/facebook/internal/AttributionIdentifiers\$Companion;", "getAndroidIdViaService", listOf("Landroid/content/Context;"), "Lcom/facebook/internal/AttributionIdentifiers;", privateFinal),
            listOf(RevenueCatDiagnosticsTrackEntryFingerprint, "Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsTracker;", "trackEvent", listOf("Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsEntry;"), "V", publicFinal),
            listOf(RevenueCatDiagnosticsTrackNameMapFingerprint, "Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsTracker;", "trackEvent", listOf("Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsEntryName;", "Ljava/util/Map;"), "V", privateFinal),
            listOf(RevenueCatEventsTrackFingerprint, "Lcom/revenuecat/purchases/common/events/EventsManager;", "track", listOf("Lcom/revenuecat/purchases/common/events/FeatureEvent;"), "V", publicFinalSync),
            listOf(RevenueCatEventsFlushFingerprint, "Lcom/revenuecat/purchases/common/events/EventsManager;", "flushEvents", listOf("Lcom/revenuecat/purchases/common/Delay;"), "V", publicFinalSync),
        )

        // Negative case: non-static method must not match a static Meta SDK fingerprint.
        val nonStaticMethod = ImmutableMethod(
            "Lcom/facebook/FacebookSdk;",
            "getAutoLogAppEventsEnabled",
            emptyList(),
            "Z",
            publicFinal,
            null,
            null,
            null,
        )
        val nonStaticClass = ImmutableClassDef(
            "Lcom/facebook/FacebookSdk;",
            publicFinal,
            "Ljava/lang/Object;",
            null,
            null,
            null,
            null,
            listOf(nonStaticMethod),
        )
        try {
            assertNull(
                FacebookAutoLogAppEventsEnabledFingerprint.matchOrNull(nonStaticMethod, nonStaticClass),
                "Non-static method must not match FacebookAutoLogAppEventsEnabledFingerprint",
            )
        } finally {
            FacebookAutoLogAppEventsEnabledFingerprint.clearMatch()
        }

        for (case in cases) {
            val fp = case[0] as app.morphe.patcher.Fingerprint
            val definingClass = case[1] as String
            val name = case[2] as String
            @Suppress("UNCHECKED_CAST")
            val params = (case[3] as List<String>).map { ImmutableMethodParameter(it, null, null) }
            val returnType = case[4] as String
            val accessFlags = case[5] as Int

            val method = ImmutableMethod(definingClass, name, params, returnType, accessFlags, null, null, null)
            val classDef = ImmutableClassDef(
                definingClass,
                publicFinal,
                "Ljava/lang/Object;",
                null,
                null,
                null,
                null,
                listOf(method),
            )
            try {
                assertNotNull(
                    fp.matchOrNull(method, classDef),
                    "Expected ${fp::class.simpleName} to match $definingClass->$name with flags 0x${accessFlags.toString(16)}",
                )
            } finally {
                fp.clearMatch()
            }
        }
    }
}
