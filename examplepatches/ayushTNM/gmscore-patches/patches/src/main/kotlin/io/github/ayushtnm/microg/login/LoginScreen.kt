package io.github.ayushtnm.microg.login

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22b
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import io.github.ayushtnm.microg.core.MANIFEST
import io.github.ayushtnm.microg.core.allElements
import io.github.ayushtnm.microg.core.attributeOrNull
import io.github.ayushtnm.microg.core.componentPath
import io.github.ayushtnm.microg.core.elementsAt
import io.github.ayushtnm.microg.core.since19
import io.github.ayushtnm.microg.dex.CodeObservation
import io.github.ayushtnm.microg.dex.addStatic
import io.github.ayushtnm.microg.dex.assemble
import io.github.ayushtnm.microg.dex.fingerprint
import io.github.ayushtnm.microg.dex.invoke
import io.github.ayushtnm.microg.dex.method
import io.github.ayushtnm.microg.dex.observeCode
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val LAYOUT = "res/layout/login_assistant.xml"
internal const val DARKEN = "darkenPage"
internal const val HIDE = "hideStrip"
internal const val ALIGN = "alignButtons"
private const val NAME = "org.microg.gms.auth.login.LoginActivity"
internal const val LOGIN = "Lorg/microg/gms/auth/login/LoginActivity;"
internal const val CONTEXT = "Landroid/content/Context;"
internal const val SETTINGS = "Landroid/webkit/WebSettings;"
internal const val RESOURCES = "Landroid/content/res/Resources;"
private const val CONFIGURATION = "Landroid/content/res/Configuration;"
internal const val PREPARE = "prepareWebViewSettings($CONTEXT$SETTINGS)V"
internal const val WEB_VIEW = "Landroid/webkit/WebView;"
internal const val CREATE = "createWebView($CONTEXT)$WEB_VIEW"
private const val PLACE = "Landroid/widget/RelativeLayout\$LayoutParams;"
private const val METRICS = "Landroid/util/DisplayMetrics;"
private const val ACTIVITY = "Landroid/app/Activity;"
internal const val VIEW = "Landroid/view/View;"
private const val IDS = "Lcom/google/android/gms/R\$id;"

/** Gives the sign-in screen the theme of microG's own settings. It adds no colors: all come from that theme. */
internal fun styleLogin() {
    val code = observeCode()
    val darken = darkeningPlan(code)
    val hide = stripPlan(code)
    val bars = barsPlan(code)
    document(MANIFEST).use { manifest ->
        document(LAYOUT).use { layout ->
            val theme = themePlan(manifest)
            val style = layoutPlan(layout)
            theme()
            style()
            darken()
            hide()
            bars()
        }
    }
}

/** The theme of the application, which every settings screen inherits. */
internal fun themePlan(manifest: Document): () -> Unit {
    val app = manifest.elementsAt("manifest/application").single().getAttribute("android:theme")
    val login = manifest.elementsAt(componentPath("activity")).single { it.getAttribute("android:name") == NAME }
    require(app == "@style/Theme.App" && login.getAttribute("android:theme") == "@style/Theme.LoginBlue") { "Unexpected login theme" }
    return { login.setAttribute("android:theme", app) }
}

/** Drops the fixed colors and button looks, so the window background and the theme's own buttons show. */
internal fun layoutPlan(layout: Document): () -> Unit {
    fun view(id: String): Element = layout.allElements().single { it.getAttribute("android:id") == "@id/$id" }
    val edits = mutableListOf<() -> Unit>()

    fun change(
        element: Element,
        name: String,
        before: String,
        after: String?,
    ) {
        require(element.attributeOrNull(name) == before) { "Unexpected login layout: ${element.tagName} $name" }
        edits += { if (after == null) element.removeAttribute(name) else element.setAttribute(name, after) }
    }

    change(view("title_container"), "android:background", "?attr/colorPrimary", null)
    change(view("title"), "android:textColor", "@color/primary_text_default_material_dark", "?attr/colorOnSurface")
    val bar = view("next_button").parentNode as Element
    require(view("back_button").parentNode == bar)
    change(bar, "android:background", "#e4e7e9", null)
    change(bar, "android:layout_height", "54.0dp", "wrap_content")
    // The buttons sit where Google's page, the next step, has its own: their middle 100 dp above the bottom, 24 dp from
    // the sides, more on a wide screen, see alignButtons. The buttons are 48 dp high, and the text of the left one starts 12 dp into it.
    for ((side, size) in listOf("Top" to 16, "Bottom" to 76, "Start" to 12, "End" to 24)) {
        require(bar.attributeOrNull("android:padding$side") == null)
        edits += { bar.setAttribute("android:padding$side", "$size.0dp") }
    }
    require(view("back_button").attributeOrNull("android:minWidth") == null)
    edits += { view("back_button").setAttribute("android:minWidth", "0.0dp") }
    for ((id, before, after) in listOf(
        Triple("back_button", "?attr/buttonBarNegativeButtonStyle", "?attr/borderlessButtonStyle"),
        Triple("next_button", "?attr/buttonBarPositiveButtonStyle", "?attr/materialButtonStyle"),
    )) {
        val button = view(id)
        change(button, "style", before, after)
        change(button, "android:textAppearance", "@style/TextAppearance.AppCompat.Body1", null)
        change(button, "android:textSize", "16.0sp", null)
        change(button, "android:textAllCaps", "true", null)
        change(button, "android:paddingLeft", "38.0dp", null)
        change(button, "android:paddingRight", "38.0dp", null)
        change(button, "android:layout_height", "48.0dp", "wrap_content")
        // Android centers without regard to the padding of the bar, and then cuts the button off at that padding.
        change(button, "android:layout_centerVertical", "true", null)
    }
    return { edits.forEach { it() } }
}

/** Lets the web view darken Google's page when the phone is in dark mode. */
internal fun darkeningPlan(view: CodeObservation): () -> Unit {
    val prepare = since19("ca63014f89960f87e9a7149623e68a17e99f69ce68702ce38a46c333a46bc2cb", "34e871c42bd22d6cfea7fdff3330f07e82c9dffb5b862a6724e9fc6ad8f6676d")
    require(fingerprint(view.method(LOGIN, PREPARE)!!) == prepare) { "Unexpected login web view" }
    require(view.classDef(LOGIN)!!.methods.none { it.name == DARKEN })
    return {
        // (context v2, settings v3)
        method(LOGIN, PREPARE).implementation!!
            .addInstruction(0, invoke(Opcode.INVOKE_STATIC, LOGIN, DARKEN, listOf(CONTEXT, SETTINGS), "V", 2, 3))
        mutableClassDefBy(LOGIN).addStatic(DARKEN, listOf(CONTEXT, SETTINGS), "V", darkenPage())
    }
}

/** Fits the screen to Google's page: moves the blue strip at its top behind the status bar and gives the buttons the same side margin. */
internal fun stripPlan(view: CodeObservation): () -> Unit {
    val create = since19("00b52a76f35a557b51e23f69b62a028d253e40b2637a411fb7b52b152abbbfc6", "d591acad4cd8f2dae78b0f548ef0b3cd7c17e57927ab5041fca323f558a2119d")
    require(fingerprint(view.method(LOGIN, CREATE)!!) == create) { "Unexpected login page placement" }
    require(view.classDef(LOGIN)!!.methods.none { it.name == HIDE || it.name == ALIGN })
    require(view.classDef(IDS)!!.fields.any { it.name == "next_button" && it.type == "I" })
    return {
        // Just before the finished web view (v0) is returned to the login screen (v4), which has its buttons by then.
        val code = method(LOGIN, CREATE).implementation!!
        code.addInstruction(18, invoke(Opcode.INVOKE_STATIC, LOGIN, HIDE, listOf(WEB_VIEW), "V", 0))
        code.addInstruction(19, invoke(Opcode.INVOKE_STATIC, LOGIN, ALIGN, listOf(CONTEXT), "V", 4))
        val type = mutableClassDefBy(LOGIN)
        type.addStatic(HIDE, listOf(WEB_VIEW), "V", hideStrip())
        type.addStatic(ALIGN, listOf(CONTEXT), "V", alignButtons())
    }
}

/** (login v6): from a width of 450 dp the side margin of Google's page is 40 dp instead of 24. */
private fun alignButtons() = assemble(7) {
    +invoke(Opcode.INVOKE_VIRTUAL, CONTEXT, "getResources", listOf(), RESOURCES, 6)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    +invoke(Opcode.INVOKE_VIRTUAL, RESOURCES, "getConfiguration", listOf(), CONFIGURATION, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +BuilderInstruction22c(Opcode.IGET, 1, 1, ImmutableFieldReference(CONFIGURATION, "screenWidthDp", "I"))
    +BuilderInstruction21s(Opcode.CONST_16, 2, 450)
    jump("end") { BuilderInstruction22t(Opcode.IF_LT, 1, 2, it) }
    +invoke(Opcode.INVOKE_VIRTUAL, RESOURCES, "getDisplayMetrics", listOf(), METRICS, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    +BuilderInstruction22c(Opcode.IGET, 0, 0, ImmutableFieldReference(METRICS, "density", "F"))
    +BuilderInstruction21s(Opcode.CONST_16, 1, 40 - 24)
    +BuilderInstruction12x(Opcode.INT_TO_FLOAT, 1, 1)
    +BuilderInstruction12x(Opcode.MUL_FLOAT_2ADDR, 0, 1)
    +BuilderInstruction12x(Opcode.FLOAT_TO_INT, 0, 0)
    +BuilderInstruction21c(Opcode.CHECK_CAST, 6, ImmutableTypeReference(ACTIVITY))
    +BuilderInstruction21c(Opcode.SGET, 1, ImmutableFieldReference(IDS, "next_button", "I"))
    +invoke(Opcode.INVOKE_VIRTUAL, ACTIVITY, "findViewById", listOf("I"), VIEW, 6, 1)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +invoke(Opcode.INVOKE_VIRTUAL, VIEW, "getParent", listOf(), "Landroid/view/ViewParent;", 1)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +BuilderInstruction21c(Opcode.CHECK_CAST, 1, ImmutableTypeReference(VIEW))
    for ((register, side) in listOf(2 to "Start", 3 to "Top", 4 to "End", 5 to "Bottom")) {
        +invoke(Opcode.INVOKE_VIRTUAL, VIEW, "getPadding$side", listOf(), "I", 1)
        +BuilderInstruction11x(Opcode.MOVE_RESULT, register)
    }
    +BuilderInstruction12x(Opcode.ADD_INT_2ADDR, 2, 0)
    +BuilderInstruction12x(Opcode.ADD_INT_2ADDR, 4, 0)
    +invoke(Opcode.INVOKE_VIRTUAL, VIEW, "setPaddingRelative", listOf("I", "I", "I", "I"), "V", 1, 2, 3, 4, 5)
    label("end")
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}

/**
 * (web view v3): Google's sign-in page starts with a blue strip of 24 dp, the height of a status bar, because Google's own
 * app shows the page behind the status bar. Here the page starts below it, so the strip moves out above the screen, and paintStrip shows it in the status bar. The
 * web view gets as much taller, so its bottom stays where it was. The page itself isn't touched.
 */
private fun hideStrip() = assemble(4) {
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "getResources", listOf(), RESOURCES, 3)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    +invoke(Opcode.INVOKE_VIRTUAL, RESOURCES, "getDisplayMetrics", listOf(), METRICS, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    +BuilderInstruction22c(Opcode.IGET, 0, 0, ImmutableFieldReference(METRICS, "density", "F"))
    +BuilderInstruction21s(Opcode.CONST_16, 1, -24)
    +BuilderInstruction12x(Opcode.INT_TO_FLOAT, 1, 1)
    +BuilderInstruction12x(Opcode.MUL_FLOAT_2ADDR, 0, 1)
    // Rounded away from zero, so that no line of the strip stays.
    +BuilderInstruction31i(Opcode.CONST, 1, 0.5f.toRawBits())
    +BuilderInstruction12x(Opcode.SUB_FLOAT_2ADDR, 0, 1)
    +BuilderInstruction12x(Opcode.FLOAT_TO_INT, 0, 0)
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "getLayoutParams", listOf(), "Landroid/view/ViewGroup\$LayoutParams;", 3)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    +BuilderInstruction21c(Opcode.CHECK_CAST, 2, ImmutableTypeReference(PLACE))
    +BuilderInstruction22c(Opcode.IPUT, 0, 2, ImmutableFieldReference(PLACE, "topMargin", "I"))
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}

internal fun sdk(register: Int) = BuilderInstruction21c(Opcode.SGET, register, ImmutableFieldReference("Landroid/os/Build\$VERSION;", "SDK_INT", "I"))

internal fun night(
    target: Int,
    context: Int,
) = listOf(
    invoke(Opcode.INVOKE_VIRTUAL, CONTEXT, "getResources", listOf(), RESOURCES, context),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, target),
    invoke(Opcode.INVOKE_VIRTUAL, RESOURCES, "getConfiguration", listOf(), CONFIGURATION, target),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, target),
    BuilderInstruction22c(Opcode.IGET, target, target, ImmutableFieldReference(CONFIGURATION, "uiMode", "I")),
    BuilderInstruction22b(Opcode.AND_INT_LIT8, target, target, 0x20), // UI_MODE_NIGHT_YES
)

/**
 * (context v3, settings v4): a page with its own dark theme uses that, Android 10 and later darken the others. Older
 * versions can't. Since Android 13 the web view itself follows the theme of the screen, so only Android 10 to 12 ask
 * whether the phone is in dark mode. A change of the dark mode restarts the screen, so checking once is enough.
 */
private fun darkenPage() = assemble(5) {
    +sdk(0)
    +BuilderInstruction21s(Opcode.CONST_16, 1, 33)
    jump("old") { BuilderInstruction22t(Opcode.IF_LT, 0, 1, it) }
    +BuilderInstruction11n(Opcode.CONST_4, 1, 1)
    +invoke(Opcode.INVOKE_VIRTUAL, SETTINGS, "setAlgorithmicDarkeningAllowed", listOf("Z"), "V", 4, 1)
    +BuilderInstruction10x(Opcode.RETURN_VOID)
    label("old")
    +BuilderInstruction21s(Opcode.CONST_16, 1, 29)
    jump("end") { BuilderInstruction22t(Opcode.IF_LT, 0, 1, it) }
    night(1, 3).forEach { +it }
    jump("end") { BuilderInstruction21t(Opcode.IF_EQZ, 1, it) }
    +BuilderInstruction11n(Opcode.CONST_4, 1, 2) // FORCE_DARK_ON
    +invoke(Opcode.INVOKE_VIRTUAL, SETTINGS, "setForceDark", listOf("I"), "V", 4, 1)
    label("end")
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}
