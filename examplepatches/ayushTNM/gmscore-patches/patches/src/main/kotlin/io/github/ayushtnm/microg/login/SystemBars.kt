package io.github.ayushtnm.microg.login

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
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
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import io.github.ayushtnm.microg.core.since19
import io.github.ayushtnm.microg.dex.CodeObservation
import io.github.ayushtnm.microg.dex.addStatic
import io.github.ayushtnm.microg.dex.assemble
import io.github.ayushtnm.microg.dex.fingerprint
import io.github.ayushtnm.microg.dex.instructions
import io.github.ayushtnm.microg.dex.invoke
import io.github.ayushtnm.microg.dex.method

internal const val FRAME = "frameSoon"
internal const val COLOR = "pageColor"
internal const val STATUS = "paintStatusBar"
private const val NAVIGATION = "paintNavigationBar"
internal const val STRIP = "paintStrip"

/** How many pixels from the edge of the page its color is read. */
internal const val INSET = 2
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val PICTURE = "Landroid/graphics/drawable/BitmapDrawable;"
private const val CONFIG = "Landroid/graphics/Bitmap\$Config;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
internal const val WINDOW = "Landroid/view/Window;"
internal const val BITMAP = "Landroid/graphics/Bitmap;"
internal const val CANVAS = "Landroid/graphics/Canvas;"
private const val BARS = "Landroidx/core/view/WindowInsetsControllerCompat;"
private const val PAGE = "Lorg/microg/gms/auth/login/LoginActivity\$1;"
private const val BRIDGE = "Lorg/microg/gms/auth/login/LoginActivity\$JsBridge;"
private const val SHOWN = "lambda\$onPageFinished\$0\$org-microg-gms-auth-login-LoginActivity\$1()V"
private const val REQUESTED = "lambda\$showView\$0\$org-microg-gms-auth-login-LoginActivity\$JsBridge()V"
private const val CLOSED = "lambda\$closeWeb\$4\$org-microg-gms-auth-login-LoginActivity()V"

/** Lets the system bars above and below the sign-in screen follow Google's page. */
internal fun barsPlan(view: CodeObservation): () -> Unit {
    val lambdas =
        listOf(
            Triple(PAGE, SHOWN, since19("e655f918dfddd3995af99baf25d75aabc5e98e29ecdcfbe8675cfb40ae958a65", "2962a34bd7bd192aea79f88c57d96325eb201128d6356a2fdf53d865714555b1")),
            Triple(BRIDGE, REQUESTED, since19("52ca42f319725e9e2a7f2f21e690af0ccdb31a049ffc15522b2b5ce6b8dbd2eb", "d12dc333f23785e425de90a34a9393204d98c6a414b3671d9f8d43fb77d2f4d0")),
            Triple(LOGIN, CLOSED, since19("d265f407f7a1384ab1735e7d048b2c8da1661bc25395aa561e6aaec4d8a27474", "cfe9b5fd1a2c8d6d573c5e0e7053e6855ca29060e507cdb21012ffc2696bfe9b")),
        )
    for ((owner, name, expected) in lambdas) require(fingerprint(view.method(owner, name)!!) == expected) { "Unexpected login page $name" }
    val login = view.classDef(LOGIN)!!
    require(login.interfaces.isEmpty() && login.methods.none { it.name in setOf(FRAME, COLOR, STATUS, NAVIGATION, STRIP, "run") })
    return {
        // Each lambda just changed the visibility of the page. v0 is free then, v2 is the lambda's owner.
        for ((owner, name) in lambdas) {
            val code = method(owner, name).implementation!!
            val last = code.instructions.size - 1
            code.addInstruction(last, invoke(Opcode.INVOKE_STATIC, LOGIN, FRAME, listOf(LOGIN), "V", if (owner == LOGIN) 2 else 0))
            if (owner != LOGIN) code.addInstruction(last, BuilderInstruction22c(Opcode.IGET_OBJECT, 0, 2, ImmutableFieldReference(owner, "this\$0", LOGIN)))
        }
        val type = mutableClassDefBy(LOGIN)
        type.addStatic(FRAME, listOf(LOGIN), "V", frameSoon())
        type.addStatic(COLOR, listOf(WEB_VIEW, "I"), "I", pageColor())
        type.addStatic(STATUS, listOf(LOGIN, "I"), "V", paintBar("setStatusBarColor", "setAppearanceLightStatusBars"))
        type.addStatic(NAVIGATION, listOf(LOGIN, "I"), "V", paintBar("setNavigationBarColor", "setAppearanceLightNavigationBars"))
        type.addStatic(STRIP, listOf(LOGIN), "V", paintStrip())
        type.interfaces.add(RUNNABLE)
        type.methods.add(MutableMethod(ImmutableMethod(LOGIN, "run", listOf(), "V", 0x1001, null, null, matchFrame())))
    }
}

/**
 * (login v2): looks at the page at once, instead of any look still planned. Before Android 8.1 the buttons of a light bar
 * stay white.
 */
private fun frameSoon() = assemble(3) {
    +sdk(0)
    +BuilderInstruction21s(Opcode.CONST_16, 1, 27)
    jump("end") { BuilderInstruction22t(Opcode.IF_LT, 0, 1, it) }
    +webView(0, 2)
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "removeCallbacks", listOf(RUNNABLE), "Z", 0, 2)
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "post", listOf(RUNNABLE), "Z", 0, 2)
    label("end")
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}

/**
 * (login v6): gives the navigation bar the color of the bottom edge of the page and the status bar the
 * strip at its top, which lies above the screen, see hideStrip. It looks again as long as the page shows, because the page changes without loading, and sooner while the page has
 * yet to draw. Without a page the bars get the theme's own look back.
 */
private fun matchFrame() = assemble(7) {
    +webView(0, 6)
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "getVisibility", listOf(), "I", 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 1)
    jump("theme") { BuilderInstruction21t(Opcode.IF_NEZ, 1, it) }
    +BuilderInstruction21s(Opcode.CONST_16, 5, 255)
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "getHeight", listOf(), "I", 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 1)
    +BuilderInstruction22b(Opcode.ADD_INT_LIT8, 1, 1, -INSET)
    for ((paint, next) in listOf(NAVIGATION to "top", STATUS to "again")) {
        +invoke(Opcode.INVOKE_STATIC, LOGIN, COLOR, listOf(WEB_VIEW, "I"), "I", 0, 1)
        +BuilderInstruction11x(Opcode.MOVE_RESULT, 1)
        +BuilderInstruction21s(Opcode.CONST_WIDE_16, 2, 32)
        // A page that hasn't drawn yet is transparent.
        +BuilderInstruction22b(Opcode.USHR_INT_LIT8, 4, 1, 24)
        jump(next) { BuilderInstruction22t(Opcode.IF_NE, 4, 5, it) }
        +invoke(Opcode.INVOKE_STATIC, LOGIN, paint, listOf(LOGIN, "I"), "V", 6, 1)
        if (paint == STATUS) +invoke(Opcode.INVOKE_STATIC, LOGIN, STRIP, listOf(LOGIN), "V", 6)
        +BuilderInstruction21s(Opcode.CONST_WIDE_16, 2, 250)
        label(next)
        if (paint == NAVIGATION) {
            +BuilderInstruction11n(Opcode.CONST_4, 1, INSET)
        }
    }
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "postDelayed", listOf(RUNNABLE, "J"), "Z", 0, 6, 2, 3)
    +BuilderInstruction10x(Opcode.RETURN_VOID)
    label("theme")
    // Both are transparent. The rest of the color only tells whether the theme is light.
    night(2, 6).forEach { +it }
    +BuilderInstruction11n(Opcode.CONST_4, 1, 0)
    jump("paint") { BuilderInstruction21t(Opcode.IF_NEZ, 2, it) }
    +BuilderInstruction31i(Opcode.CONST, 1, 0xFFFFFF)
    label("paint")
    for (paint in listOf(STATUS, NAVIGATION)) +invoke(Opcode.INVOKE_STATIC, LOGIN, paint, listOf(LOGIN, "I"), "V", 6, 1)
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}

/**
 * (login v7): stretches the strip over the whole status bar, which is higher than the strip on many phones. The bar already
 * has the color of the strip, and keeps just that if Android has no view for it or the page has no strip. A new color
 * takes the picture away again.
 */
private fun paintStrip() = assemble(8) {
    +webView(0, 7)
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "getTop", listOf(), "I", 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 1)
    +BuilderInstruction22b(Opcode.RSUB_INT_LIT8, 1, 1, 0)
    jump("end") { BuilderInstruction21t(Opcode.IF_LEZ, 1, it) }
    // Without a strip the page has one color above and below its edge.
    +BuilderInstruction11n(Opcode.CONST_4, 2, INSET)
    +invoke(Opcode.INVOKE_STATIC, LOGIN, COLOR, listOf(WEB_VIEW, "I"), "I", 0, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 2)
    +BuilderInstruction22b(Opcode.ADD_INT_LIT8, 3, 1, INSET)
    +invoke(Opcode.INVOKE_STATIC, LOGIN, COLOR, listOf(WEB_VIEW, "I"), "I", 0, 3)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 3)
    jump("end") { BuilderInstruction22t(Opcode.IF_EQ, 2, 3, it) }
    +invoke(Opcode.INVOKE_VIRTUAL, LOGIN, "getWindow", listOf(), WINDOW, 7)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    +invoke(Opcode.INVOKE_VIRTUAL, WINDOW, "getDecorView", listOf(), VIEW, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    +BuilderInstruction31i(Opcode.CONST, 3, 0x0102002f) // android.R.id.statusBarBackground
    +invoke(Opcode.INVOKE_VIRTUAL, VIEW, "findViewById", listOf("I"), VIEW, 2, 3)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    jump("end") { BuilderInstruction21t(Opcode.IF_EQZ, 2, it) }
    +invoke(Opcode.INVOKE_VIRTUAL, VIEW, "getBackground", listOf(), DRAWABLE, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3)
    +BuilderInstruction22c(Opcode.INSTANCE_OF, 3, 3, ImmutableTypeReference(PICTURE))
    jump("end") { BuilderInstruction21t(Opcode.IF_NEZ, 3, it) }
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "getWidth", listOf(), "I", 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 3)
    +BuilderInstruction21c(Opcode.SGET_OBJECT, 4, ImmutableFieldReference(CONFIG, "ARGB_8888", CONFIG))
    +invoke(Opcode.INVOKE_STATIC, BITMAP, "createBitmap", listOf("I", "I", CONFIG), BITMAP, 3, 1, 4)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +BuilderInstruction21c(Opcode.NEW_INSTANCE, 3, ImmutableTypeReference(CANVAS))
    +invoke(Opcode.INVOKE_DIRECT, CANVAS, "<init>", listOf(BITMAP), "V", 3, 1)
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "getScrollY", listOf(), "I", 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 4)
    +BuilderInstruction22b(Opcode.RSUB_INT_LIT8, 4, 4, 0)
    +BuilderInstruction12x(Opcode.INT_TO_FLOAT, 4, 4)
    +BuilderInstruction11n(Opcode.CONST_4, 5, 0)
    +invoke(Opcode.INVOKE_VIRTUAL, CANVAS, "translate", listOf("F", "F"), "V", 3, 5, 4)
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "draw", listOf(CANVAS), "V", 0, 3)
    +invoke(Opcode.INVOKE_VIRTUAL, CONTEXT, "getResources", listOf(), RESOURCES, 7)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3)
    +BuilderInstruction21c(Opcode.NEW_INSTANCE, 4, ImmutableTypeReference(PICTURE))
    +invoke(Opcode.INVOKE_DIRECT, PICTURE, "<init>", listOf(RESOURCES, BITMAP), "V", 4, 3, 1)
    +invoke(Opcode.INVOKE_VIRTUAL, VIEW, "setBackground", listOf(DRAWABLE), "V", 2, 4)
    label("end")
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}

/** (web view v4, height v5): the color that the page shows there, at its left edge. */
private fun pageColor() = assemble(6) {
    +BuilderInstruction11n(Opcode.CONST_4, 0, 1)
    +BuilderInstruction21c(Opcode.SGET_OBJECT, 1, ImmutableFieldReference(CONFIG, "ARGB_8888", CONFIG))
    +invoke(Opcode.INVOKE_STATIC, BITMAP, "createBitmap", listOf("I", "I", CONFIG), BITMAP, 0, 0, 1)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    +BuilderInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference(CANVAS))
    +invoke(Opcode.INVOKE_DIRECT, CANVAS, "<init>", listOf(BITMAP), "V", 1, 0)
    // A view draws itself from the top of its content, also when it is scrolled.
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "getScrollY", listOf(), "I", 4)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 2)
    +BuilderInstruction12x(Opcode.ADD_INT_2ADDR, 2, 5)
    +BuilderInstruction22b(Opcode.RSUB_INT_LIT8, 2, 2, 0)
    +BuilderInstruction12x(Opcode.INT_TO_FLOAT, 2, 2)
    +BuilderInstruction11n(Opcode.CONST_4, 3, -INSET)
    +BuilderInstruction12x(Opcode.INT_TO_FLOAT, 3, 3)
    +invoke(Opcode.INVOKE_VIRTUAL, CANVAS, "translate", listOf("F", "F"), "V", 1, 3, 2)
    +invoke(Opcode.INVOKE_VIRTUAL, WEB_VIEW, "draw", listOf(CANVAS), "V", 4, 1)
    +BuilderInstruction11n(Opcode.CONST_4, 2, 0)
    +invoke(Opcode.INVOKE_VIRTUAL, BITMAP, "getPixel", listOf("I", "I"), "I", 0, 2, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 0)
    +BuilderInstruction11x(Opcode.RETURN, 0)
}

/** (login v4, color v5): colors one bar, with dark icons on a light color. */
private fun paintBar(
    color: String,
    icons: String,
) = assemble(6) {
    +invoke(Opcode.INVOKE_VIRTUAL, LOGIN, "getWindow", listOf(), WINDOW, 4)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    +invoke(Opcode.INVOKE_VIRTUAL, WINDOW, color, listOf("I"), "V", 0, 5)
    +invoke(Opcode.INVOKE_VIRTUAL, WINDOW, "getDecorView", listOf(), VIEW, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +BuilderInstruction21c(Opcode.NEW_INSTANCE, 2, ImmutableTypeReference(BARS))
    +invoke(Opcode.INVOKE_DIRECT, BARS, "<init>", listOf(WINDOW, VIEW), "V", 2, 0, 1)
    // Green weighs most. A color with less than 75% of it is dark.
    +BuilderInstruction22b(Opcode.USHR_INT_LIT8, 3, 5, 14)
    +BuilderInstruction22b(Opcode.AND_INT_LIT8, 3, 3, 3)
    +BuilderInstruction11n(Opcode.CONST_4, 1, 3)
    jump("dark") { BuilderInstruction22t(Opcode.IF_NE, 3, 1, it) }
    // ART accepts only a real boolean below, no result of a calculation.
    +BuilderInstruction11n(Opcode.CONST_4, 3, 1)
    jump("apply") { BuilderInstruction10t(Opcode.GOTO, it) }
    label("dark")
    +BuilderInstruction11n(Opcode.CONST_4, 3, 0)
    label("apply")
    +invoke(Opcode.INVOKE_VIRTUAL, BARS, icons, listOf("Z"), "V", 2, 3)
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}

internal fun webView(
    target: Int,
    login: Int,
) = BuilderInstruction22c(Opcode.IGET_OBJECT, target, login, ImmutableFieldReference(LOGIN, "webView", WEB_VIEW))
