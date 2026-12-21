package app.detox.patches.universal.launchdelay

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.intSliderOption
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/detox/extension/LaunchDelay;"
private const val CONFIG_CLASS = "Lapp/detox/extension/LaunchDelayConfig;"
private const val FALLBACK_APP_CLASS = "app.detox.extension.DetoxApplication"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

@Suppress("unused")
val launchDelayPatch = patch(
    name = "Launch delay",
    description = "Adds a subtle breathing countdown when opening the app fresh (or returning after a cooldown) to break autopilot scrolling.",
    default = false,
) {
    category("Detox")

    extendWith("extensions/extension.mpe")

    val delaySeconds by intSliderOption(
        key = "delaySeconds",
        min = 1,
        max = 30,
        default = 5,
        step = 1,
        title = "Delay (seconds)",
        description = "How long to pause before revealing the app on launch.",
    )

    val cooldownSeconds by intSliderOption(
        key = "cooldownSeconds",
        min = 0,
        max = 600,
        default = 60,
        step = 10,
        title = "Cooldown (seconds)",
        description = "Time away from the app before the pause triggers again. Set to 0 to pause on every return.",
    )

    val promptText by stringOption(
        key = "promptText",
        default = "Take a breath before scrolling",
        title = "Prompt text",
        description = "Short message displayed during the countdown.",
    )

    val showOpenCount by booleanOption(
        key = "showOpenCount",
        default = true,
        title = "Show daily open count",
        description = "Displays how many times you've opened the app today.",
    )

    val silenceAudio by booleanOption(
        key = "silenceAudio",
        default = true,
        title = "Silence audio during pause",
        description = "Pauses media audio focus and temporarily mutes media volume until the countdown ends.",
    )

    val blockNetwork by booleanOption(
        key = "blockNetwork",
        default = true,
        title = "Block network during pause",
        description = "Best-effort block for standard Java/OkHttp requests until the countdown ends. Apps using custom native networking may bypass this.",
    )

    execute {
        val delay = (delaySeconds ?: 5).coerceIn(1, 30)
        val cooldown = (cooldownSeconds ?: 60).coerceIn(0, 600)
        val prompt = sanitizeSmaliString(promptText ?: "Take a breath before scrolling")
        val showCount = showOpenCount ?: true
        val muteAudio = silenceAudio ?: true
        val cutNetwork = blockNetwork ?: true

        // 1. Apply user options directly into LaunchDelayConfig in the merged extension.
        val configClass = mutableClassDefByOrNull(CONFIG_CLASS)
            ?: throw PatchException("Extension class $CONFIG_CLASS not found.")

        replaceMethodBody(
            configClass,
            "getDelaySeconds",
            "I",
            """
                const v0, $delay
                return v0
            """,
        )
        replaceMethodBody(
            configClass,
            "getCooldownSeconds",
            "I",
            """
                const v0, $cooldown
                return v0
            """,
        )
        replaceMethodBody(
            configClass,
            "getPromptText",
            "Ljava/lang/String;",
            """
                const-string v0, "$prompt"
                return-object v0
            """,
        )
        replaceMethodBody(
            configClass,
            "getShowOpenCount",
            "Z",
            """
                const/4 v0, ${if (showCount) "0x1" else "0x0"}
                return v0
            """,
        )
        replaceMethodBody(
            configClass,
            "getSilenceAudio",
            "Z",
            """
                const/4 v0, ${if (muteAudio) "0x1" else "0x0"}
                return v0
            """,
        )
        replaceMethodBody(
            configClass,
            "getBlockNetwork",
            "Z",
            """
                const/4 v0, ${if (cutNetwork) "0x1" else "0x0"}
                return v0
            """,
        )

        // 2. Locate the app's Application class from AndroidManifest.xml.
        val rawAppClassName = readApplicationClassName()

        if (rawAppClassName == null) {
            // App has no custom Application subclass; register DetoxApplication in the manifest.
            setApplicationClassName(FALLBACK_APP_CLASS)
            return@execute
        }

        val resolvedAppName = resolveClassName(rawAppClassName, packageMetadata.packageName)
        val appDescriptor = "L${resolvedAppName.replace('.', '/')};"

        val appClass = mutableClassDefByOrNull(appDescriptor)
            ?: throw PatchException(
                "Could not find Application class $appDescriptor in DEX. This app may load it from a split APK."
            )

        hookApplicationOnCreate(appClass)
    }
}

private fun readApplicationClassName(): String? {
    document("AndroidManifest.xml").use { doc ->
        val appElement = doc.getElementsByTagName("application").item(0) as? Element ?: return null
        val name = appElement.getAttributeNS(ANDROID_NS, "name").ifEmpty {
            appElement.getAttribute("android:name")
        }
        return name.trim().ifEmpty { null }
    }
}

private fun setApplicationClassName(className: String) {
    document("AndroidManifest.xml").use { doc ->
        val appElement = doc.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("AndroidManifest.xml has no <application> element.")
        appElement.setAttribute("android:name", className)
    }
}

private fun resolveClassName(rawName: String, packageName: String): String = when {
    rawName.startsWith(".") -> packageName + rawName
    !rawName.contains(".") -> "$packageName.$rawName"
    else -> rawName
}

private fun hookApplicationOnCreate(appClass: MutableClass) {
    val existingOnCreate = appClass.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }

    val installCall = "invoke-static {p0}, $EXTENSION_CLASS->install(Landroid/app/Application;)V"

    if (existingOnCreate != null) {
        existingOnCreate.addInstruction(0, installCall)
        return
    }

    // Class doesn't override onCreate(); add one that installs LaunchDelay and delegates to super.
    val superClass = appClass.superclass ?: "Landroid/app/Application;"
    val newMethod = MutableMethod(
        ImmutableMethod(
            appClass.type,
            "onCreate",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(1, emptyList(), null, null),
        )
    )
    newMethod.addInstruction(0, installCall)
    newMethod.addInstruction(1, "invoke-super {p0}, $superClass->onCreate()V")
    newMethod.addInstruction(2, "return-void")

    appClass.methods.add(newMethod)
}

private fun replaceMethodBody(
    targetClass: MutableClass,
    methodName: String,
    returnType: String,
    smaliInstructions: String,
) {
    val method = targetClass.methods.firstOrNull {
        it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == returnType
    } ?: throw PatchException("Method $methodName()$returnType not found on ${targetClass.type}.")

    // Ensure at least 1 register for v0.
    val impl = method.implementation
    if (impl == null || impl.registerCount < 1) {
        throw PatchException("Method $methodName()$returnType has unexpected implementation.")
    }

    method.replaceInstructions(0, smaliInstructions.trimIndent())
}

private fun sanitizeSmaliString(value: String): String =
    value
        .replace("\r", " ")
        .replace("\n", " ")
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .trim()
