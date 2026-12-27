package io.github.ayushtnm.microg.login

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import io.github.ayushtnm.microg.core.MANIFEST
import io.github.ayushtnm.microg.core.StandardInput
import io.github.ayushtnm.microg.core.allElements
import io.github.ayushtnm.microg.core.copy
import io.github.ayushtnm.microg.core.readDocument
import io.github.ayushtnm.microg.dex.DexHarness
import io.github.ayushtnm.microg.dex.edit
import io.github.ayushtnm.microg.dex.fingerprint
import io.github.ayushtnm.microg.dex.interpret
import io.github.ayushtnm.microg.dex.memberKey
import io.github.ayushtnm.microg.entry.DARK_PAGE
import io.github.ayushtnm.microg.entry.microgCompanion
import io.github.ayushtnm.microg.entry.signInTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

class LoginScreenTest {
    private val login = "Lorg/microg/gms/auth/login/LoginActivity;"
    private val parameters = "(Landroid/content/Context;Landroid/webkit/WebSettings;)V"
    private val output by lazy { DexHarness.run(signInTheme, microgCompanion) }

    private val asking by lazy {
        val option = signInTheme.options[DARK_PAGE]
        signInTheme.options.set(DARK_PAGE, true)
        try {
            DexHarness.run(signInTheme, microgCompanion)
        } finally {
            option.reset()
        }
    }

    private fun darkened(
        api: Int,
        uiMode: Int,
    ): List<Pair<String, Any?>> {
        val calls = mutableListOf<Pair<String, Any?>>()
        interpret(
            login,
            "darkenPage$parameters",
            listOf("context", "settings"),
            create = { error(it) },
            field = { field, _ -> if (field.name == "SDK_INT") api else uiMode },
            output = output,
        ) { call, v ->
            when (call.name) {
                "getResources" -> "resources"
                "getConfiguration" -> "configuration"
                else -> calls.add(call.name to v[1])
            }
        }
        return calls
    }

    @Test
    fun `the page gets dark with the call that the Android version has`() {
        val night = 0x21
        val follow = "setAlgorithmicDarkeningAllowed" to 1
        for (api in listOf(19, 28)) assertEquals(emptyList<Any>(), darkened(api, night))
        for (api in listOf(29, 32)) assertEquals(listOf("setForceDark" to 2), darkened(api, night))
        for (api in listOf(33, 36)) assertEquals(listOf(follow), darkened(api, night))
        assertEquals(emptyList<Any>(), darkened(29, 0x11))
        // The web view only does so under a dark theme.
        assertEquals(listOf(follow), darkened(34, 0x11))
    }

    @Test
    fun `the blue strip of the page moves above the screen`() {
        fun margin(density: Float): Any? {
            var margin: Any? = null
            interpret(
                login,
                "hideStrip(Landroid/webkit/WebView;)V",
                listOf("page"),
                create = { error(it) },
                field = { _, _ -> density },
                output = output,
                put = { field, target, value -> margin = Triple(field.name, target, value) },
            ) { call, _ -> call.name }
            return margin
        }
        for ((density, pixels) in listOf(1f to -24, 2.625f to -63, 2.8125f to -68, 3.5f to -84)) {
            assertEquals(Triple("topMargin", "getLayoutParams", pixels), margin(density))
        }
    }

    @Test
    fun `the buttons keep the side margin of Google's page`() {
        fun padding(width: Int): List<Any?>? {
            var padding: List<Any?>? = null
            interpret(
                login,
                "alignButtons(Landroid/content/Context;)V",
                listOf("login"),
                create = { error(it) },
                field = { field, _ ->
                    when (field.name) {
                        "density" -> 2.25f
                        "screenWidthDp" -> width
                        else -> field.toString()
                    }
                },
                output = output,
            ) { call, v ->
                when (call.name) {
                    "getPaddingStart" -> 27
                    "getPaddingTop" -> 36
                    "getPaddingEnd" -> 54
                    "getPaddingBottom" -> 171
                    "findViewById" -> v[1]
                    // Both buttons stand in the same bar.
                    "getParent" -> if (v[0] == "Lcom/google/android/gms/R\$id;->next_button:I") "bar" else error(v)
                    "setPaddingRelative" -> padding = v
                    else -> call.name
                }
            }
            return padding
        }
        assertEquals(null, padding(449))
        for (width in listOf(450, 480)) assertEquals(listOf("bar", 63, 36, 90, 171), padding(width))
    }

    @Test
    fun `google hears about dark mode only in dark mode`() {
        fun name(uiMode: Int): Any? {
            var name: Any? = "UA"
            interpret(
                login,
                "askDarkPage$parameters",
                listOf("context", "settings"),
                create = { error(it) },
                field = { field, _ -> if (field.name == "SDK_INT") 34 else uiMode },
                output = asking,
            ) { call, v ->
                when (call.name) {
                    "getUserAgentString" -> name
                    "concat" -> "${v[0]}${v[1]}"
                    "valueOf" -> v[0].toString()
                    "setUserAgentString" -> name = v[1]
                    else -> call.name
                }
            }
            return name
        }
        assertEquals("UA", name(0x11))
        assertEquals(
            "UA OcIdWebView ({\"os\":\"Android\",\"osVersion\":34,\"app\":\"com.google.android.gms\",\"callingAppId\":\"\",\"isDarkTheme\":true})",
            name(0x21),
        )
    }

    @Test
    fun `the companion alone leaves the sign-in screen as microG made it`() {
        val added = setOf(DARKEN, HIDE, ALIGN, FRAME, STRIP, ASK, "run")
        val methods = DexHarness.run(microgCompanion).classes.getValue(login).second.methods
        assertTrue(methods.none { it.name in added })
    }

    @Test
    fun `the theme does the same without the companion`() {
        val added = setOf(DARKEN, HIDE, ALIGN, FRAME, COLOR, STATUS, STRIP, "run")

        fun code(output: DexHarness.Output) = output.classes.getValue(login).second.methods.filter { it.name in added }
            .associate { memberKey(it) to fingerprint(it) }
        val alone = code(DexHarness.run(signInTheme))
        assertEquals(added, alone.keys.map { it.substringBefore('(') }.toSet())
        assertEquals(code(output), alone)
    }

    @Test
    fun `without the option the browser name stays microG's own`() {
        fun asks(output: DexHarness.Output) = output.classes.getValue(login).second.methods.any { it.name == ASK }
        assertTrue(!asks(output) && asks(asking))
    }

    /** What run() does to the system bars on a page scrolled by 30, with [colors] by height on the screen. */
    private fun framed(
        visibility: Int,
        colors: Map<Int, Int>,
        uiMode: Int = 0x21,
    ): Map<String, Any?> {
        val calls = linkedMapOf<String, Any?>()
        var y = 0

        fun run(
            member: String,
            arguments: List<Any?>,
        ): Any? = interpret(
            login,
            member,
            arguments,
            create = { it },
            field = { field, _ -> if (field.name == "uiMode") uiMode else field.name },
            output = output,
        ) { call, v ->
            when (call.name) {
                "getVisibility" -> visibility
                "getHeight" -> 1000
                "getScrollY" -> 30
                "translate" -> {
                    assertEquals(-2f, v[1])
                    y = -(v[2] as Float).toInt() - 30
                }
                "getPixel" -> colors.getValue(y)
                "pageColor", "paintStatusBar", "paintNavigationBar" -> run("${call.name}(${call.parameterTypes.joinToString("")})${call.returnType}", v)
                "postDelayed" -> calls["again"] = v[2]
                "draw", "<init>", "paintStrip" -> Unit
                "createBitmap", "getResources", "getConfiguration", "getWindow", "getDecorView" -> call.name
                else -> calls[call.name] = v[1] ?: 0
            }
        }
        run("run()V", listOf("login"))
        return calls
    }

    private fun status(
        color: Int,
        light: Int,
    ) = mapOf("setStatusBarColor" to color, "setAppearanceLightStatusBars" to light)

    private fun navigation(
        color: Int,
        light: Int,
    ) = mapOf("setNavigationBarColor" to color, "setAppearanceLightNavigationBars" to light)

    @Test
    fun `each system bar takes the color of its edge of the page and keeps following it`() {
        val blue = 0xFF4A86E8.toInt()
        val again = mapOf("again" to 250)
        val soon = mapOf("again" to 32)
        assertEquals(status(blue, 0) + navigation(-1, 1) + again, framed(0, mapOf(2 to blue, 998 to -1)))
        assertEquals(status(-1, 1) + navigation(blue, 0) + again, framed(0, mapOf(2 to -1, 998 to blue)))
        // Nothing drawn yet, at both edges or one.
        assertEquals(soon, framed(0, mapOf(2 to 0, 998 to 0)))
        assertEquals(navigation(-1, 1) + soon, framed(0, mapOf(2 to 0, 998 to -1)))
    }

    @Test
    fun `the strip shows behind the status bar`() {
        val picture = "Landroid/graphics/drawable/BitmapDrawable;"

        fun strip(
            strip: Int = 1,
            top: Int = -54,
            view: Any? = "bar",
            background: String = "color",
        ): List<Any?> {
            val calls = mutableListOf<Any?>()
            interpret(
                login,
                "paintStrip($login)V",
                listOf("login"),
                create = { it },
                field = { field, _ -> field.name },
                output = output,
            ) { call, v ->
                when (call.name) {
                    "getTop" -> top
                    "pageColor" -> if (v[1] == 2) strip else 7
                    "findViewById" -> view.also { assertEquals(0x0102002f, v[1]) }
                    "getBackground" -> background
                    "getWidth" -> 1080
                    "getScrollY" -> 30
                    "createBitmap" -> calls.add(v.take(2)).let { "bitmap" }
                    "translate" -> calls.add(v[2])
                    "setBackground" -> calls.add(v)
                    else -> call.name
                }
            }
            return calls
        }
        assertEquals(listOf(listOf(1080, 54), -30f, listOf("bar", picture)), strip())
        // No strip on the page, page not moved up, no view for the bar, or already done.
        for (calls in listOf(strip(strip = 7), strip(top = 0), strip(view = null), strip(background = picture))) assertEquals(emptyList<Any>(), calls)
    }

    @Test
    fun `the status bar reads the strip, with and without the option`() {
        fun colors(output: DexHarness.Output): List<Any?> {
            val seen = mutableListOf<Any?>()
            interpret(login, "run()V", listOf("login"), create = { it }, field = { field, _ -> field.name }, output = output) { call, v ->
                when (call.name) {
                    "getVisibility" -> 0
                    "getHeight" -> 1000
                    "pageColor" -> (-1).also { seen.add(v[1]) }
                    else -> seen.add(call.name)
                }
            }
            return seen
        }
        for (selection in listOf(output, asking)) {
            assertEquals(listOf(998, "paintNavigationBar", 2, "paintStatusBar", "paintStrip", "postDelayed"), colors(selection))
        }
    }

    @Test
    fun `without a page the system bars get the look of the theme back`() {
        assertEquals(status(0, 0) + navigation(0, 0), framed(4, emptyMap()))
        assertEquals(status(0xFFFFFF, 1) + navigation(0xFFFFFF, 1), framed(4, emptyMap(), uiMode = 0x11))
    }

    @Test
    fun `the login screen takes its looks from the theme of the settings`() {
        val (manifest, layout) = StandardInput.inPatch { readDocument(MANIFEST) to readDocument(LAYOUT) }
        themePlan(manifest)()
        val activity = manifest.allElements().single { it.tagName == "activity" && it.getAttribute("android:name").endsWith(".LoginActivity") }
        assertEquals("@style/Theme.App", activity.getAttribute("android:theme"))
        assertTrue(runCatching { themePlan(manifest) }.isFailure)

        val before = layout.copy()
        layoutPlan(layout)()
        val values = layout.allElements().flatMap { e -> (0 until e.attributes.length).map { e.attributes.item(it).nodeValue } }
        assertTrue(values.none { it.startsWith("#") || it.startsWith("@color/") || "AppCompat" in it })
        assertEquals(ids(before), ids(layout))
        assertTrue(layout.allElements().none { it.hasAttribute("android:layout_centerVertical") })
        val bar = layout.allElements().single { it.getAttribute("android:id") == "@id/next_button" }.parentNode as Element
        assertEquals(listOf("16.0dp", "76.0dp", "12.0dp", "24.0dp"), listOf("Top", "Bottom", "Start", "End").map { bar.getAttribute("android:padding$it") })
        assertTrue(runCatching { layoutPlan(layout) }.isFailure)
    }

    @Test
    fun `a changed web view is refused`() {
        darkeningPlan(DexHarness.view)
        val changed = DexHarness.view.edit(login, "prepareWebViewSettings$parameters") { it.replaceInstruction(15, BuilderInstruction10x(Opcode.NOP)) }
        assertEquals("Unexpected login web view", runCatching { darkeningPlan(changed) }.exceptionOrNull()?.message)
    }

    @Test
    fun `the page, its place and the bars refuse changed code too`() {
        askPlan(DexHarness.view)
        stripPlan(DexHarness.view)
        barsPlan(DexHarness.view)
        val create = DexHarness.view.edit(login, "createWebView(Landroid/content/Context;)Landroid/webkit/WebView;") { it.replaceInstruction(17, BuilderInstruction10x(Opcode.NOP)) }
        assertTrue(runCatching { askPlan(create) }.isFailure)
        assertTrue(runCatching { stripPlan(create) }.isFailure)
        val close = DexHarness.view.edit(login, "lambda\$closeWeb\$4\$org-microg-gms-auth-login-LoginActivity()V") { it.replaceInstruction(0, BuilderInstruction10x(Opcode.NOP)) }
        assertTrue(runCatching { barsPlan(close) }.isFailure)
    }

    private fun ids(document: Document) = document.allElements().map { it.tagName to it.getAttribute("android:id") }
}
