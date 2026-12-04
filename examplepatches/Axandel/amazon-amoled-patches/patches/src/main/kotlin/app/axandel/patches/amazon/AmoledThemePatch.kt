package app.axandel.patches.amazon

import app.axandel.patches.shared.addVoidMethod
import app.axandel.patches.shared.findMethod
import app.axandel.patches.shared.isStatic
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val EXTENSION_CLASS = "Lapp/axandel/extension/amazon/AmoledTheme;"
internal const val WEB_VIEW = "Landroid/webkit/WebView;"
internal const val WEB_VIEW_CLIENT = "Landroid/webkit/WebViewClient;"
internal const val APPLICATION = "Landroid/app/Application;"
private const val APP_COMPAT_DELEGATE = "Landroidx/appcompat/app/AppCompatDelegate;"
private const val REACT_BACKGROUND = "Lcom/facebook/react/uimanager/drawable/CSSBackgroundDrawable;"
private const val LINEAR_GRADIENT_VIEW = "Lcom/BV/LinearGradient/LinearGradientView;"
private const val REACT_IMAGE_MANAGER = "Lcom/facebook/react/views/image/ReactImageManager;"

internal val log: Logger = Logger.getLogger("AmazonAmoled")

/** A WebViewClient callback whose first argument (p1) is the WebView. */
private class PageCallback(val name: String, val parameters: List<String>, val hook: String)

private val pageCallbacks = listOf(
    PageCallback(
        "onPageStarted",
        listOf(WEB_VIEW, "Ljava/lang/String;", "Landroid/graphics/Bitmap;"),
        "onPageStarted",
    ),
    PageCallback("onPageCommitVisible", listOf(WEB_VIEW, "Ljava/lang/String;"), "onPageCommitVisible"),
    PageCallback("onPageFinished", listOf(WEB_VIEW, "Ljava/lang/String;"), "onPageFinished"),
)

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Pure black backgrounds for the whole app: web pages (products, search, cart...) " +
        "and native screens. Text and dark icons are lightened; product photos are never altered. " +
        "Do not combine with another \"Dark mode\" patch.",
    default = true,
) {
    compatibleWith(
        AMAZON_SHOPPING_COMPATIBILITY,
        AMAZON_INDIA_COMPATIBILITY,
        AMAZON_BUSINESS_COMPATIBILITY,
    )

    extendWith("extensions/amazon.mpe")

    val mode by stringOption(
        key = "mode",
        default = "on",
        values = mapOf(
            "Always on" to "on",
            "Follow the system theme" to "follow_system",
        ),
        title = "When to use the dark theme",
        description = "\"Always on\" makes the app dark even when the phone is in light mode.",
        required = true,
    )

    val nativeScreens by booleanOption(
        key = "nativeScreens",
        default = true,
        title = "Black native screens",
        description = "Also repaint the screens that are not web pages (menus, top bar, " +
            "bottom bar, settings) in pure black.",
    )

    val diagnostics by booleanOption(
        key = "diagnostics",
        default = false,
        title = "Diagnostic mode",
        description = "For troubleshooting only. Logs how each screen is built (logcat tag " +
            "AmazonAmoledDiag) and lets the app's web pages be inspected from a computer " +
            "(chrome://inspect).",
    )

    execute {
        // region Options, written into the extension.

        val extension = mutableClassDefBy(EXTENSION_CLASS)
        fun extensionMethod(name: String) = extension.methods.firstOrNull { it.name == name }
            ?: throw PatchException("Extension method $name not found")

        extensionMethod("configuredMode").returnEarly(if (mode == "follow_system") "follow_system" else "on")
        extensionMethod("configuredNativeScreens").returnEarly(nativeScreens != false)
        extensionMethod("configuredDiagnostics").returnEarly(diagnostics == true)

        // endregion

        // region Let Android darken the light theme (android:forceDarkAllowed).

        if (nativeScreens != false) enableForceDark()

        // endregion

        // region Class hierarchy.

        val superclassOf = HashMap<String, String?>(1 shl 17)
        classDefForEach { classDef -> superclassOf[classDef.type] = classDef.superclass }

        fun inherits(type: String, root: String): Boolean {
            var current = superclassOf[type]
            var depth = 0
            while (current != null && depth++ < 64) {
                if (current == root) return true
                current = superclassOf[current]
            }
            return false
        }

        val clientTypes = superclassOf.keys.filter { inherits(it, WEB_VIEW_CLIENT) }
        val webViewTypes = superclassOf.keys.filter { inherits(it, WEB_VIEW) }

        // endregion

        // region WebViewClient callbacks: apply the stylesheet on every page load.

        var hookedCallbacks = 0
        for (type in clientTypes) {
            val clientClass = mutableClassDefBy(type)
            val isRoot = superclassOf[type] == WEB_VIEW_CLIENT
            for (callback in pageCallbacks) {
                val existing = clientClass.findMethod(callback.name, callback.parameters)
                if (existing != null) {
                    if (existing.implementation == null || existing.isStatic) continue
                    existing.addInstructions(
                        0,
                        "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->${callback.hook}($WEB_VIEW)V",
                    )
                    hookedCallbacks++
                } else if (isRoot) {
                    // Direct subclasses that do not override the callback get an override, so
                    // every chain of WebViewClient classes has at least one hook.
                    val superArgs = (0..callback.parameters.size).joinToString(", ") { "p$it" }
                    clientClass.addVoidMethod(
                        callback.name,
                        callback.parameters,
                        """
                            invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->${callback.hook}($WEB_VIEW)V
                            invoke-super { $superArgs }, ${clientClass.superclass}->${callback.name}(${callback.parameters.joinToString("")})V
                            return-void
                        """,
                    )
                    hookedCallbacks++
                }
            }
        }
        if (hookedCallbacks == 0) {
            throw PatchException("No WebViewClient found in this app: is this Amazon Shopping?")
        }

        // endregion

        // region WebView subclasses: black background and document-start script before the first frame.

        var hookedWebViews = 0
        for (type in webViewTypes) {
            val webViewClass = mutableClassDefBy(type)
            val existing = webViewClass.findMethod("onAttachedToWindow", emptyList())
            if (existing != null) {
                if (existing.implementation == null || existing.isStatic) continue
                existing.addInstructions(
                    0,
                    "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onWebViewAttached($WEB_VIEW)V",
                )
                hookedWebViews++
            } else if (superclassOf[type] == WEB_VIEW) {
                webViewClass.addVoidMethod(
                    "onAttachedToWindow",
                    emptyList(),
                    """
                        invoke-super { p0 }, ${webViewClass.superclass}->onAttachedToWindow()V
                        invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onWebViewAttached($WEB_VIEW)V
                        return-void
                    """,
                    isProtected = true,
                )
                hookedWebViews++
            }
        }

        // endregion

        // region WebView constructors: document-start script before the first page.

        // Amazon loads some WebViews (the home page) before they are attached to a window: the
        // script is registered as soon as each WebView exists, right after its parent constructor.
        var hookedConstructors = 0
        for (type in webViewTypes) {
            val webViewClass = mutableClassDefBy(type)
            val superType = webViewClass.superclass ?: continue
            for (constructor in webViewClass.methods.filter { it.name == "<init>" }) {
                val implementation = constructor.implementation ?: continue
                val parameterWords = constructor.parameterTypes.sumOf { parameter ->
                    val descriptor = parameter.toString()
                    if (descriptor == "J" || descriptor == "D") 2 else 1
                }
                val thisRegister = implementation.registerCount - parameterWords - 1
                val superCall = implementation.instructions.indexOfFirst { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@indexOfFirst false
                    if (reference.name != "<init>") return@indexOfFirst false
                    if (reference.definingClass != superType && reference.definingClass != type) {
                        return@indexOfFirst false
                    }
                    when (instruction.opcode) {
                        Opcode.INVOKE_DIRECT ->
                            (instruction as FiveRegisterInstruction).registerC == thisRegister
                        Opcode.INVOKE_DIRECT_RANGE ->
                            (instruction as RegisterRangeInstruction).startRegister == thisRegister
                        else -> false
                    }
                }
                if (superCall < 0) continue
                constructor.addInstructions(
                    superCall + 1,
                    "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onWebViewCreated($WEB_VIEW)V",
                )
                hookedConstructors++
            }
        }

        // endregion

        // region Application.onCreate(): app night mode and native screens.

        val applicationType = readApplicationClassType()
        val applicationClass = applicationType
            ?.takeIf { it == APPLICATION || inherits(it, APPLICATION) }
            ?.let { mutableClassDefByOrNull(it) }
        if (applicationClass == null) {
            log.warning(
                "Application class ($applicationType) not found: web pages will be dark, " +
                    "native screens will only follow the system theme.",
            )
        } else {
            val onCreate = applicationClass.findMethod("onCreate", emptyList())
            if (onCreate != null && onCreate.implementation != null && !onCreate.isStatic) {
                onCreate.addInstructions(
                    0,
                    "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onApplicationCreate($APPLICATION)V",
                )
            } else {
                applicationClass.addVoidMethod(
                    "onCreate",
                    emptyList(),
                    """
                        invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onApplicationCreate($APPLICATION)V
                        invoke-super { p0 }, ${applicationClass.superclass}->onCreate()V
                        return-void
                    """,
                )
            }
        }

        // endregion

        // region AppCompat night mode: Amazon forces light mode at startup.

        // NightModeInitTask (and Amazon's own dark mode experiment when it is off) calls
        // AppCompatDelegate.setDefaultNightMode(MODE_NIGHT_NO), which cancels the app night
        // mode: Android's darkening never applies and React Native screens get a light theme.
        var hookedNightMode = false
        if (nativeScreens != false) {
            val setNightMode = mutableClassDefByOrNull(APP_COMPAT_DELEGATE)
                ?.findMethod("setDefaultNightMode", listOf("I"))
            if (setNightMode != null && setNightMode.implementation != null && setNightMode.isStatic) {
                setNightMode.addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->overrideNightMode(I)I
                        move-result p0
                    """,
                )
                hookedNightMode = true
            } else {
                log.warning(
                    "AppCompatDelegate.setDefaultNightMode not found: native screens may stay light.",
                )
            }
        }

        // endregion

        // region React Native backgrounds and borders.

        // React Native backgrounds ignore color filters and change color on taps and selections
        // without a new layout: their color is translated the moment it is set.
        var hookedReactColors = 0
        if (nativeScreens != false) {
            mutableClassDefByOrNull(REACT_BACKGROUND)?.let { drawable ->
                drawable.findMethod("setColor", listOf("I"))?.takeIf { it.implementation != null }?.let {
                    it.addInstructions(
                        0,
                        """
                            invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->reactBackgroundColor(I)I
                            move-result p1
                        """,
                    )
                    hookedReactColors++
                }
                drawable.findMethod("setBorderColor", listOf("I", "F", "F"))
                    ?.takeIf { it.implementation != null }?.let {
                        it.addInstructions(
                            0,
                            """
                                invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->reactBorderRgb(F)F
                                move-result p2
                            """,
                        )
                        hookedReactColors++
                    }
            }
            if (hookedReactColors < 2) {
                log.warning("React Native background drawable not fully found: $hookedReactColors of 2 hooks.")
            }

            // Full-screen react-native-linear-gradient views paint some screen backgrounds (the menu).
            mutableClassDefByOrNull(LINEAR_GRADIENT_VIEW)?.findMethod("drawGradient", emptyList())
                ?.takeIf { it.implementation != null && it.implementation!!.registerCount > 0 }?.let {
                    it.addInstructions(
                        0,
                        """
                            iget-object v0, p0, $LINEAR_GRADIENT_VIEW->mColors:[I
                            invoke-static { v0 }, $EXTENSION_CLASS->reactGradientColors([I)V
                        """,
                    )
                    hookedReactColors++
                }

            // Icons tinted through the Image tintColor prop (chevrons).
            mutableClassDefByOrNull(REACT_IMAGE_MANAGER)
                ?.findMethod("setTintColor", listOf("Lcom/facebook/react/views/image/ReactImageView;", "Ljava/lang/Integer;"))
                ?.takeIf { it.implementation != null }?.let {
                    it.addInstructions(
                        0,
                        """
                            invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->reactTintColor(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
                            move-result-object p2
                        """,
                    )
                    hookedReactColors++
                }
        }

        // endregion

        log.info(
            "AMOLED dark theme: $hookedConstructors WebView constructor(s), " +
                "React Native color hooks $hookedReactColors/4, " +
                "night mode hook ${if (hookedNightMode) "installed" else "missing"}, " +
                "$hookedCallbacks WebViewClient callback(s) in ${clientTypes.size} " +
                "class(es), $hookedWebViews WebView class(es), application class ${applicationClass?.type}.",
        )
    }
}
