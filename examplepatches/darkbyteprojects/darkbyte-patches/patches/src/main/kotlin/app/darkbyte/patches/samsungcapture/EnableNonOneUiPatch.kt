/*
 * Prior work by bearinmindcat
 * https://github.com/bearinmindcat/morphe-patches
 * Modified for DarkBytePatches structure.
 */
package app.darkbyte.patches.samsungcapture

import app.darkbyte.patches.samsung.android13Patch
import app.darkbyte.patches.samsung.convertSprDrawables
import app.darkbyte.patches.samsung.redirectCalls
import app.darkbyte.patches.samsung.redirectMembers
import app.darkbyte.patches.samsung.redirectOneUiMembers
import app.darkbyte.patches.samsung.redirectSystemServices
import app.darkbyte.patches.shared.Constants.SAMSUNG_CAPTURE_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

internal const val SAMSUNG_CAPTURE_EXTENSION = "extensions/samsungcapture.mpe"

private const val EXT = "Lapp/darkbyte/samsungcapture"
private const val PROJECTION = "$EXT/Projection;"
private const val APP = "Lcom/samsung/android/app/smartcapture"
private const val SEP = "$APP/baseutil/sep/SepWrapper"
private const val RECORDER = "$APP/screenrecorder"
private const val RECORDER_SERVICE = "$RECORDER/ScreenRecorderService;"
private const val RECORDER_CONTROLLER = "$RECORDER/ScreenRecorderController;"
private const val SETTINGS_FRAGMENT = "Lcom/samsung/android/app/settings/SettingsFragment;"

private const val SETTINGS_NAME = "com.samsung.android.app.settings.SettingsActivity"
private const val CONSENT_NAME = "app.darkbyte.samsungcapture.ConsentActivity"
private const val EDIT_NAME = "app.darkbyte.samsungcapture.EditActivity"

private val log = java.util.logging.Logger.getLogger("SamsungCapture")

private fun Element.children(tag: String) =
    (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>().filter { it.tagName == tag }

private val manifestPatch = patch(
    description = "Adds a launcher icon, the consent screen and the editor entry to Samsung capture.",
) {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            if (root.getAttribute("package") != SAMSUNG_CAPTURE_COMPATIBILITY.packageName) {
                throw PatchException("not Samsung capture's manifest")
            }
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val activities = manifest.getElementsByTagName("activity").let { list ->
                (0 until list.length).map { list.item(it) as Element }
            }
            val settings = activities.firstOrNull { it.getAttribute("android:name") == SETTINGS_NAME }
                ?: throw PatchException("$SETTINGS_NAME not in the manifest")
            settings.setAttribute("android:enabled", "true")
            settings.appendChild(manifest.createElement("intent-filter").apply {
                appendChild(manifest.createElement("action").apply { setAttribute("android:name", "android.intent.action.MAIN") })
                appendChild(manifest.createElement("category").apply { setAttribute("android:name", "android.intent.category.LAUNCHER") })
            })
            settings.appendChild(manifest.createElement("meta-data").apply {
                setAttribute("android:name", "android.app.shortcuts")
                setAttribute("android:resource", "@xml/darkbyte_shortcuts")
            })

            application.appendChild(manifest.createElement("activity").apply {
                setAttribute("android:name", CONSENT_NAME)
                setAttribute("android:exported", "false")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:taskAffinity", "")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            })
            application.appendChild(manifest.createElement("activity").apply {
                setAttribute("android:name", EDIT_NAME)
                setAttribute("android:exported", "true")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:taskAffinity", "")
                setAttribute("android:label", "@string/notification_edit")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                for (action in listOf("android.intent.action.EDIT", "android.intent.action.SEND")) {
                    appendChild(manifest.createElement("intent-filter").apply {
                        appendChild(manifest.createElement("action").apply { setAttribute("android:name", action) })
                        appendChild(manifest.createElement("category").apply { setAttribute("android:name", "android.intent.category.DEFAULT") })
                        appendChild(manifest.createElement("data").apply { setAttribute("android:mimeType", "image/*") })
                    })
                }
            })
        }

        decode("res/values/strings.xml")
        document("res/values/strings.xml").use { strings ->
            strings.documentElement.appendChild(strings.createElement("string").apply {
                setAttribute("name", "darkbyte_overlay_needed")
                textContent = "Allow Samsung capture to appear on top to record the screen."
            })
        }
        val pkg = SAMSUNG_CAPTURE_COMPATIBILITY.packageName
        resourceFile("res/xml/darkbyte_shortcuts.xml").apply {
            parentFile?.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <shortcuts xmlns:android="http://schemas.android.com/apk/res/android">
                    <shortcut android:shortcutId="record" android:enabled="true"
                        android:icon="@drawable/samsung_capture_icon" android:shortcutShortLabel="@string/record_screen">
                        <intent android:action="com.samsung.android.app.screenrecorder.ACTION_START"
                            android:targetPackage="$pkg" android:targetClass="$CONSENT_NAME" />
                    </shortcut>
                    <shortcut android:shortcutId="edit" android:enabled="true"
                        android:icon="@drawable/samsung_capture_icon" android:shortcutShortLabel="@string/notification_edit">
                        <intent android:action="android.intent.action.MAIN"
                            android:targetPackage="$pkg" android:targetClass="$EDIT_NAME" />
                    </shortcut>
                </shortcuts>
                """.trimIndent() + "\n",
            )
        }
    }
}

private val sprDrawablesPatch = patch(
    description = "Converts Samsung's SPR icons to vector drawables.",
) {
    execute {
        val converted = convertSprDrawables()
        log.info("SPR drawables: $converted")
    }
}

private val oneUiMembersPatch = patch(
    description = "Answers One UI's additions to Android classes where the phone has none.",
) {
    extendWith(SAMSUNG_CAPTURE_EXTENSION)

    execute {
        val (calls, fields) = redirectOneUiMembers("$EXT/OneUi;", "$EXT/Sem;")
        val services = redirectSystemServices("$EXT/Services;")
        log.info("One UI members: $calls calls, $fields fields; service lookups: $services")
        if (calls < 50 || fields < 5) throw PatchException("only $calls One UI calls and $fields field accesses found")
    }
}

private val ONE_UI_CLASS = Regex(
    "^L(com/samsung/(advmmutils|audio|objectremovallib)/|com/samsung/android/(app/Sem|cocktailbar/|content/smartclip/|" +
            "cover/|desktopmode/|feature/|infoextraction/|knox/|media/|os/|sume/|tsp/|view/Sem|widget/Sem)|" +
            "android/[a-z/]+/(Sem|[A-Za-z]+\\\$Sem))",
)

private val oneUiClassesPatch = patch(
    description = "Keeps One UI's framework classes from stopping the app where they refuse it.",
) {
    dependsOn(oneUiMembersPatch)
    extendWith(SAMSUNG_CAPTURE_EXTENSION)

    execute {
        fun framework(type: String) = ONE_UI_CLASS.containsMatchIn(type)
        val inherited = mutableSetOf<String>()
        val virtual = mutableSetOf<String>()
        val superCalls = mutableSetOf<String>()
        classDefForEach { c ->
            if (c.type.startsWith("Lapp/darkbyte/") || framework(c.type)) return@classDefForEach
            (listOfNotNull(c.superclass) + c.interfaces).filter(::framework).forEach { inherited += it }
            for (m in c.methods) {
                for (insn in m.implementation?.instructions ?: continue) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (!framework(ref.definingClass) || ref.name == "<init>") continue
                    val key = "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
                    when (insn.opcode) {
                        Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE, Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE -> superCalls += key
                        else -> virtual += key
                    }
                }
            }
        }
        val keys = virtual.filter { key -> key !in superCalls && inherited.none { key.startsWith("$it->") } }.toSet()
        val (calls, _) = redirectMembers("$EXT/OneUi;", "$EXT/SamsungClasses;", keys) { _, _ -> false }
        log.info("One UI framework class calls: $calls (${keys.size} members)")
        if (calls < 300) throw PatchException("only $calls calls into One UI framework classes found")
    }
}

private fun method(type: String, name: String, predicate: (MutableMethod) -> Boolean = { true }) =
    (mutableClassDefByOrNull(type) ?: throw PatchException("$type not found")).methods
        .firstOrNull { it.name == name && predicate(it) } ?: throw PatchException("$type.$name not found")

private fun MutableMethod.forwardTo(target: String, returnKind: String) {
    val params = parameterTypes.indices.joinToString(", ") { "p$it" }
    val result = when (returnKind) {
        "object" -> "move-result-object p0\nreturn-object p0"
        "int" -> "move-result p0\nreturn p0"
        else -> throw IllegalArgumentException(returnKind)
    }
    addInstructions(0, "invoke-static { $params }, $target\n$result")
}

private fun redirectIn(type: String, key: String, target: String): Int {
    var moved = 0
    mutableClassDefBy(type).methods.forEach { method ->
        method.implementation?.instructions?.toList()?.forEachIndexed { index, instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
            if ("${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" != key) return@forEachIndexed
            val registers = (instruction as? FiveRegisterInstruction)?.let {
                listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
            } ?: throw PatchException("unexpected ${instruction.opcode} in $type.${method.name}")
            method.replaceInstruction(index, "invoke-static { ${registers.joinToString(", ") { "v$it" }} }, $target")
            moved++
        }
    }
    return moved
}

private fun Method.calls(predicate: (MethodReference) -> Boolean) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let(predicate) == true
} == true

private fun showTapsLoads(type: String, where: (Method) -> Boolean): Int {
    var filtered = 0
    mutableClassDefBy(type).methods.filter(where).forEach { method ->
        val instructions = method.implementation!!.instructions
        val keys = instructions.indices.filter {
            ((instructions[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == "show_taps_and_touches"
        }
        for (key in keys.reversed()) {
            val keyRegister = (instructions[key] as OneRegisterInstruction).registerA
            val load = (key + 1 until minOf(key + 4, instructions.size)).firstOrNull { i ->
                val insn = instructions[i]
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "loadBooleanState" &&
                        (insn as? FiveRegisterInstruction)?.registerE == keyRegister
            } ?: continue
            val result = instructions[load + 1]
            if (result.opcode != Opcode.MOVE_RESULT) throw PatchException("unexpected ${result.opcode} after $type.loadBooleanState")
            if (instructions.getOrNull(load + 2)?.location?.labels?.isNotEmpty() == true) {
                throw PatchException("a branch lands after $type.loadBooleanState")
            }
            val register = (result as OneRegisterInstruction).registerA
            method.addInstructions(
                load + 2,
                """
                    invoke-static/range { v$register .. v$register }, $EXT/SystemOnly;->showTaps(Z)Z
                    move-result v$register
                """,
            )
            filtered++
        }
    }
    return filtered
}

private val recordingPatch = patch(
    description = "Records the screen and app audio through Android's capture consent.",
) {
    dependsOn(manifestPatch)
    extendWith(SAMSUNG_CAPTURE_EXTENSION)

    execute {
        method("$APP/baseutil/sep/SemFloatingFeatureWrapper;", "getBoolean")
            .forwardTo("$EXT/Features;->getBoolean(Ljava/lang/String;)Z", "int")

        val projections = mutableClassDefByOrNull("$SEP\$MediaProjectionManager;")?.methods
            ?.filter { it.name == "semGetMediaProjection" } ?: throw PatchException("SepWrapper.MediaProjectionManager not found")
        if (projections.size != 2) throw PatchException("expected 2 semGetMediaProjection wrappers, found ${projections.size}")
        projections.forEach { wrapper ->
            val target = if (wrapper.parameterTypes.size == 2) {
                "$PROJECTION->get(Landroid/media/projection/MediaProjectionManager;I)Landroid/media/projection/MediaProjection;"
            } else {
                "$PROJECTION->get(Landroid/media/projection/MediaProjectionManager;)Landroid/media/projection/MediaProjection;"
            }
            wrapper.forwardTo(target, "object")
        }

        method("$SEP\$MediaRecorder;", "semGetInputSource").forwardTo("$EXT/Audio;->inputSource(I)I", "int")
        method("$RECORDER/util/AudioUtil;", "isSystemAudioSupported")
            .forwardTo("$EXT/Audio;->isSystemAudioSupported(Landroid/content/Context;)Z", "int")

        val moved = redirectCalls(
            mapOf(
                "$RECORDER/util/ScreenRecorderUtils;->startRecorderService(Landroid/content/Context;Z)V" to
                        "$PROJECTION->startRecorderService(Landroid/content/Context;Z)V",
                "$RECORDER/util/ScreenRecorderUtils;->startRecorderService(Landroid/content/Context;ZZ)V" to
                        "$PROJECTION->startRecorderService(Landroid/content/Context;ZZ)V",
                "$RECORDER/util/ScreenRecorderUtils;->startRecorderServiceByActivity(Landroid/content/Context;Ljava/lang/String;Landroid/os/UserHandle;)V" to
                        "$PROJECTION->startRecorderServiceByActivity(Landroid/content/Context;Ljava/lang/String;Landroid/os/UserHandle;)V",
                "$RECORDER/util/MediaUtil;->deleteFromDB(Landroid/content/Context;Landroid/net/Uri;)I" to
                        "$EXT/Providers;->deleteMedia(Landroid/content/Context;Landroid/net/Uri;)I",
                "$APP/baseutil/file/MediaUtils;->moveToBin(Landroid/content/Context;Landroid/net/Uri;)I" to
                        "$EXT/Providers;->deleteMedia(Landroid/content/Context;Landroid/net/Uri;)I",
                "Landroid/media/AudioRecord\$Builder;->setAudioSource(I)Landroid/media/AudioRecord\$Builder;" to
                        "$EXT/Audio;->setAudioSource(Landroid/media/AudioRecord\$Builder;I)Landroid/media/AudioRecord\$Builder;",
            ),
        )
        log.info("Recorder starts and audio sources: $moved")
        if (moved < 6) throw PatchException("expected at least 6 recorder starts and audio sources, found $moved")

        val foreground = redirectIn(
            RECORDER_CONTROLLER,
            "Landroid/app/Service;->startForeground(ILandroid/app/Notification;)V",
            "$PROJECTION->startForeground(Landroid/app/Service;ILandroid/app/Notification;)V",
        )
        if (foreground != 1) throw PatchException("expected 1 recorder startForeground, found $foreground")

        val secureCheck = redirectIn(
            RECORDER_CONTROLLER,
            "$APP/baseutil/view/CaptureUtils;->captureScreen(Ljava/lang/String;Landroid/content/Context;FI)Landroid/graphics/Bitmap;",
            "$PROJECTION->secureLayerCheck(Ljava/lang/String;Landroid/content/Context;FI)Landroid/graphics/Bitmap;",
        )
        if (secureCheck != 1) throw PatchException("expected 1 secure window check, found $secureCheck")

        val notifyUpdates = redirectCalls(
            mapOf(
                "$APP/baseutil/systemservices/SystemNotificationManager;->notify(ILandroid/app/Notification;)V" to
                        "$EXT/Projection;->notifyOngoing(Ljava/lang/Object;ILandroid/app/Notification;)V",
            ),
        )
        log.info("Recorder notification updates redirected: $notifyUpdates")

        method(RECORDER_SERVICE, "onStartCommand").apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $PROJECTION->intercept(Landroid/app/Service;Landroid/content/Intent;)Z
                    move-result v0
                    if-eqz v0, :start
                    const/4 v0, 0x2
                    return v0
                """,
                ExternalLabel("start", getInstruction(0)),
            )
        }
        method(RECORDER_SERVICE, "onDestroy").addInstruction(0, "invoke-static {}, $PROJECTION->release()V")

        method("$RECORDER/partial/PartialRecordingController;", "extractHeroRect") { it.parameterTypes.isEmpty() }
            .addInstruction(0, "return-void")
    }
}

private val windowsPatch = patch(
    description = "Moves Samsung capture's system windows to app overlays.",
) {
    extendWith(SAMSUNG_CAPTURE_EXTENSION)

    execute {
        method("$APP/baseutil/device/DeviceUtils;", "getWindowType") { it.parameterTypes == listOf("Ljava/lang/String;") }
            .forwardTo("$EXT/Windows;->type(Ljava/lang/String;)I", "int")
        method("$SEP\$Context;", "createWindowContext")
            .forwardTo("$EXT/Windows;->createWindowContext(Landroid/content/Context;ILandroid/os/Bundle;)Landroid/content/Context;", "object")
        method("$APP/screenwriter/utils/ScreenWriterUtils;", "getScreenshotAnimationWindowType") { it.parameterTypes.isEmpty() }
            .addInstructions(0, "const/16 v0, 0x7f6\nreturn v0")

        val dialogs = redirectCalls(
            mapOf("Landroid/view/Window;->setType(I)V" to "$EXT/Windows;->setType(Landroid/view/Window;I)V"),
        )
        if (dialogs < 5) throw PatchException("only $dialogs window type changes found")

        val reflections = "$APP/baseutil/reflections"
        val listenerBase = "$reflections/ViewTreeObserverOnComputeInternalInsetsListenerReflection;"
        val info = "$reflections/ViewTreeObserverInternalInsetsInfoReflection;"
        val listeners = mutableListOf<String>()
        classDefForEach { if (it.superclass == listenerBase) listeners += it.type }
        var touchable = 0
        for (type in listeners) {
            val compute = mutableClassDefBy(type).methods.firstOrNull { it.name == "onComputeInternalInsets" } ?: continue
            val moved = redirectIn(
                type,
                "$info->getTouchableRegion(Ljava/lang/Object;)Landroid/graphics/Region;",
                "$EXT/Windows;->touchableRegionOf(Ljava/lang/Object;Ljava/lang/Object;)Landroid/graphics/Region;",
            ) + redirectIn(
                type,
                "$info->setTouchableInsets(Ljava/lang/Object;I)V",
                "$EXT/Windows;->setTouchableInsets(Ljava/lang/Object;Ljava/lang/Object;I)V",
            )
            if (moved == 0) continue
            compute.addInstruction(0, "invoke-static { p0, p1 }, $EXT/Windows;->beginInsets(Ljava/lang/Object;Ljava/lang/Object;)V")
            touchable++
        }
        val toolbarClass = mutableClassDefByOrNull("$RECORDER/view/FloatingButtonView;")
            ?: throw PatchException("FloatingButtonView not found")
        if (toolbarClass.fields.none { it.name == "mToolbarLayout" } || toolbarClass.fields.none { it.name == "mWindowManager" } ||
            toolbarClass.methods.none { it.name == "initComputeInternalInsetsListener" && it.parameterTypes.isEmpty() }
        ) {
            throw PatchException("FloatingButtonView no longer has its toolbar window fields")
        }
        // In v6.2.12, FloatingButtonView creates mButtonParams with MATCH_PARENT (-1) height, causing its
        // full-screen overlay (alpha 0.79) to overlap the full-screen selfie camera overlay (alpha 0.79).
        // Combined opacity 1 - (1 - 0.79)^2 = 0.956 exceeds Android 12+'s 0.80 untrusted touch limit and
        // blocks all touches behind the layers. v6.2.44.29 already uses WRAP_CONTENT (-2), so only patch -1.
        for (m in toolbarClass.methods) {
            val impl = m.implementation ?: continue
            val instructions = impl.instructions.toList()
            val putIndex = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.IPUT_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == toolbarClass.type && it.name == "mButtonParams"
                    } == true
            }
            if (putIndex < 0) continue
            val initIndex = (putIndex - 1 downTo maxOf(0, putIndex - 10)).firstOrNull { i ->
                val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroid/view/WindowManager\$LayoutParams;" &&
                    ref.name == "<init>" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("I", "I", "I", "I", "I")
            } ?: continue
            val initInsn = instructions[initIndex]
            val heightReg = when (initInsn) {
                is RegisterRangeInstruction -> initInsn.startRegister + 2
                is FiveRegisterInstruction -> initInsn.registerE
                else -> continue
            }
            val constIndex = (initIndex - 1 downTo maxOf(0, initIndex - 10)).firstOrNull { i ->
                val insn = instructions[i]
                insn is OneRegisterInstruction && insn is NarrowLiteralInstruction && insn.registerA == heightReg
            } ?: continue
            val constInsn = instructions[constIndex] as NarrowLiteralInstruction
            if (constInsn.narrowLiteral == -1) {
                m.replaceInstruction(constIndex, "const/4 v$heightReg, -0x2")
                log.info("Patched FloatingButtonView.mButtonParams height from MATCH_PARENT to WRAP_CONTENT in ${m.name}")
            }
        }
        method("$RECORDER/view/AnnotationView;", "show") { it.parameterTypes.isEmpty() }.apply {
            val instructions = implementation!!.instructions.toList()
            val add = instructions.indexOfLast {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.name == "addView" && ref.parameterTypes.size == 2
            }
            if (add < 0) throw PatchException("AnnotationView.show no longer adds its window")
            addInstruction(add + 1, "invoke-static {}, $EXT/Windows;->raiseRecorderToolbar()V")
        }

        val viewManager = "Landroid/view/ViewManager;"
        val windowManager = "Landroid/view/WindowManager;"
        val layoutShape = "(Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V"
        val windowOwners = mapOf(
            "$RECORDER/view/FloatingButtonView" to "addFittedView",
            "$RECORDER/profile/view/camera/FloatingCameraView" to "addFittedView",
            "$RECORDER/view/RecordedAreaBoundary" to "addFittedView",
            "$RECORDER/view/CountdownView" to "addPassThroughView",
            "$RECORDER/partial/PartialRecordingController" to "addPassThroughView",
        )
        val windowCalls = mutableMapOf<String, Int>()
        for ((owner, add) in windowOwners) {
            val types = mutableListOf<String>()
            classDefForEach { if (it.type == "$owner;" || it.type.startsWith("$owner\$")) types += it.type }
            if (types.isEmpty()) throw PatchException("$owner not found")
            for (type in types) {
                listOf(
                    add to ("$viewManager->addView$layoutShape" to "$EXT/Windows;->$add($viewManager${layoutShape.substring(1)}"),
                    add to ("$windowManager->addView$layoutShape" to "$EXT/Windows;->$add($windowManager${layoutShape.substring(1)}"),
                    "update" to ("$viewManager->updateViewLayout$layoutShape" to "$EXT/Windows;->updateViewLayout($viewManager${layoutShape.substring(1)}"),
                    "update" to ("$windowManager->updateViewLayout$layoutShape" to "$EXT/Windows;->updateViewLayout($windowManager${layoutShape.substring(1)}"),
                    "remove" to ("$viewManager->removeView(Landroid/view/View;)V" to "$EXT/Windows;->removeView(${viewManager}Landroid/view/View;)V"),
                    "remove" to ("$windowManager->removeView(Landroid/view/View;)V" to "$EXT/Windows;->removeView(${windowManager}Landroid/view/View;)V"),
                    "removeNow" to ("Landroid/view/WindowManager;->removeViewImmediate(Landroid/view/View;)V" to
                            "$EXT/Windows;->removeViewImmediate(Landroid/view/WindowManager;Landroid/view/View;)V"),
                ).forEach { (kind, call) -> windowCalls[kind] = (windowCalls[kind] ?: 0) + redirectIn(type, call.first, call.second) }
            }
        }
        log.info("Window calls: $windowCalls")
        if ((windowCalls["addFittedView"] ?: 0) < 3 || (windowCalls["addPassThroughView"] ?: 0) < 2) {
            throw PatchException("recorder windows not found: $windowCalls")
        }

        log.info("Touchable-area listeners: $touchable of ${listeners.size}")
        if (touchable < 3) throw PatchException("only $touchable touchable-area listeners found")
    }
}

private val guardsPatch = patch(
    description = "Keeps Samsung capture's system-only calls from crashing it.",
) {
    extendWith(SAMSUNG_CAPTURE_EXTENSION)

    execute {
        val guarded = redirectCalls(
            mapOf(
                "Landroid/content/Context;->sendBroadcast(Landroid/content/Intent;)V" to
                        "$EXT/Guards;->sendBroadcast(Landroid/content/Context;Landroid/content/Intent;)V",
                "Landroid/content/Context;->sendBroadcast(Landroid/content/Intent;Ljava/lang/String;)V" to
                        "$EXT/Guards;->sendBroadcast(Landroid/content/Context;Landroid/content/Intent;Ljava/lang/String;)V",
                "Landroid/telephony/TelephonyManager;->listen(Landroid/telephony/PhoneStateListener;I)V" to
                        "$EXT/Guards;->listen(Landroid/telephony/TelephonyManager;Landroid/telephony/PhoneStateListener;I)V",
                "Landroid/telephony/TelephonyManager;->getCallState()I" to
                        "$EXT/Guards;->getCallState(Landroid/telephony/TelephonyManager;)I",
            ),
        )
        val context = "Landroid/content/Context;"
        val services = redirectCalls(
            listOf(
                "startService(Landroid/content/Intent;)Landroid/content/ComponentName;",
                "startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;",
                "bindService(Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z",
                "bindService(Landroid/content/Intent;ILjava/util/concurrent/Executor;Landroid/content/ServiceConnection;)Z",
                "bindServiceAsUser(Landroid/content/Intent;Landroid/content/ServiceConnection;ILandroid/os/UserHandle;)Z",
            ).associate { shape ->
                "$context->$shape" to "$EXT/Guards;->${shape.substringBefore('(')}($context${shape.substringAfter('(')}"
            },
        )
        log.info("Service starts and binds: $services")
        if (services < 30) throw PatchException("only $services service starts and binds found")

        val resolver = "Landroid/content/ContentResolver;"
        val providers = redirectCalls(
            listOf(
                "insert(Landroid/net/Uri;Landroid/content/ContentValues;)Landroid/net/Uri;",
                "update(Landroid/net/Uri;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I",
                "delete(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;)I",
                "call(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;",
                "query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;",
                "query(Landroid/net/Uri;[Ljava/lang/String;Landroid/os/Bundle;Landroid/os/CancellationSignal;)Landroid/database/Cursor;",
                "registerContentObserver(Landroid/net/Uri;ZLandroid/database/ContentObserver;)V",
            ).associate { shape ->
                "$resolver->$shape" to "$EXT/Providers;->${shape.substringBefore('(')}($resolver${shape.substringAfter('(')}"
            },
        )
        log.info("Provider writes and calls: $providers")
        if (providers < 100) throw PatchException("only $providers provider queries, writes, calls and watches found")
        log.info("Guarded calls: $guarded")
        if (guarded < 30) throw PatchException("only $guarded guarded calls found")
    }
}

private val SETTINGS_SHAPES = listOf(
    "getString(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;" to "GetString",
    "getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I" to "GetInt",
    "getInt(Landroid/content/ContentResolver;Ljava/lang/String;)I" to "GetInt",
    "getLong(Landroid/content/ContentResolver;Ljava/lang/String;J)J" to "GetLong",
    "getLong(Landroid/content/ContentResolver;Ljava/lang/String;)J" to "GetLong",
    "getFloat(Landroid/content/ContentResolver;Ljava/lang/String;F)F" to "GetFloat",
    "getFloat(Landroid/content/ContentResolver;Ljava/lang/String;)F" to "GetFloat",
    "putString(Landroid/content/ContentResolver;Ljava/lang/String;Ljava/lang/String;)Z" to "PutString",
    "putInt(Landroid/content/ContentResolver;Ljava/lang/String;I)Z" to "PutInt",
    "putLong(Landroid/content/ContentResolver;Ljava/lang/String;J)Z" to "PutLong",
    "putFloat(Landroid/content/ContentResolver;Ljava/lang/String;F)Z" to "PutFloat",
)

private val settingsPatch = patch(
    description = "Keeps Samsung capture's own settings in the app.",
) {
    extendWith(SAMSUNG_CAPTURE_EXTENSION)

    execute {
        val calls = buildMap {
            for (table in listOf("Global", "Secure", "System")) {
                for ((shape, suffix) in SETTINGS_SHAPES) {
                    put(
                        "Landroid/provider/Settings\$$table;->$shape",
                        "$EXT/LocalSettings;->${table.lowercase()}$suffix${shape.substring(shape.indexOf('('))}",
                    )
                }
            }
        }
        val moved = redirectCalls(calls)
        log.info("Settings calls: $moved")
        if (moved < 100) throw PatchException("only $moved settings calls found")

        val preferences = "Landroidx/preference"
        if (mutableClassDefByOrNull("$preferences/PreferenceFragmentCompat;")?.methods
                ?.none { it.name == "findPreference" && it.parameterTypes == listOf("Ljava/lang/CharSequence;") } != false ||
            mutableClassDefByOrNull("$preferences/Preference;")?.methods?.let { methods ->
                methods.none { it.name == "setVisible" && it.parameterTypes == listOf("Z") } ||
                        methods.none { it.name == "setSummary" && it.parameterTypes == listOf("Ljava/lang/CharSequence;") }
            } != false
        ) {
            throw PatchException("androidx preference no longer has findPreference, setVisible and setSummary")
        }
        method(SETTINGS_FRAGMENT, "onCreate") {
            it.parameterTypes == listOf("Landroid/os/Bundle;")
        }.apply {
            val read = implementation!!.instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "addPreferencesFromResource"
            }
            if (read < 0) throw PatchException("SettingsFragment.onCreate no longer reads its options from XML")
            addInstruction(read + 1, "invoke-static/range { p0 .. p0 }, $EXT/SystemOnly;->hidePreferences(Ljava/lang/Object;)V")
        }

        val shown = showTapsLoads(SETTINGS_FRAGMENT) { true } +
                showTapsLoads(RECORDER_CONTROLLER) { m -> m.calls { it.name == "setOnCheckedChangeListener" } }
        log.info("Show taps states shown: $shown")
        if (shown != 2) throw PatchException("expected 2 shown show taps states, found $shown")

        method(SETTINGS_FRAGMENT, "onPreferenceChange") {
            it.parameterTypes == listOf("$preferences/Preference;", "Ljava/lang/Object;") && it.returnType == "Z"
        }.apply {
            if (implementation!!.registerCount <= 3) throw PatchException("SettingsFragment.onPreferenceChange has no spare register")
            addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { p1 }, $preferences/Preference;->getKey()Ljava/lang/String;
                    move-result-object v0
                    invoke-static { v0 }, $EXT/SystemOnly;->preferenceChange(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :change
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("change", getInstruction(0)),
            )
        }
        val question = "$RECORDER_CONTROLLER->mSoundSettingSuggestionPopup:Landroidx/appcompat/app/AlertDialog;"
        if (mutableClassDefBy(RECORDER_CONTROLLER).fields.none {
                it.name == "mSoundSettingSuggestionPopup" && it.type == "Landroidx/appcompat/app/AlertDialog;"
            }
        ) {
            throw PatchException("the recorder's sound question is no longer in mSoundSettingSuggestionPopup")
        }
        val switched = mutableClassDefBy(RECORDER_CONTROLLER).methods.filter { m ->
            m.parameterTypes == listOf("Landroid/widget/CompoundButton;", "Z") && m.returnType == "V" &&
                    m.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "show_taps_and_touches"
                    } == true
        }
        if (switched.size != 1) throw PatchException("expected 1 sound question show taps listener, found ${switched.size}")
        switched.single().apply {
            if (AccessFlags.STATIC.isSet(accessFlags) || implementation!!.registerCount <= 4) {
                throw PatchException("the sound question's show taps listener changed shape")
            }
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $question
                    invoke-static { p1, p2, v0 }, $EXT/SystemOnly;->showTapsSwitched(Landroid/widget/CompoundButton;ZLjava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :save
                    return-void
                """,
                ExternalLabel("save", getInstruction(0)),
            )
        }
    }
}

private val reportUploadsPatch = patch(
    description = "Removes the background upload of ML Kit usage reports.",
) {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val services = manifest.getElementsByTagName("service").let { list -> (0 until list.length).map { list.item(it) as Element } }
            val discovery = services.firstOrNull {
                it.getAttribute("android:name") == "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery"
            } ?: throw PatchException("Google data transport service not found")
            val backends = discovery.children("meta-data").filter { it.getAttribute("android:name").startsWith("backend:") }
            if (backends.isEmpty()) throw PatchException("no data transport backend registered")
            backends.forEach { discovery.removeChild(it) }
        }
    }
}

private val telemetryPatch = patch(
    description = "Turns off Samsung Analytics, ML Kit's usage reports and the update check.",
) {
    dependsOn(reportUploadsPatch)

    execute {
        method("$APP/baseutil/analytics/SmartCaptureSamsungAnalyticsUtils;", "setConfiguration")
            .addInstruction(0, "return-void")
        val tracker = mutableListOf<Method>()
        classDefForEach { c ->
            c.methods.filterTo(tracker) { m ->
                m.parameterTypes.isEmpty() && m.returnType == c.type && m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "call after setConfiguration() method"
                } == true
            }
        }
        val lookup = tracker.singleOrNull() ?: throw PatchException("Samsung Analytics' tracker lookup not found (${tracker.size})")
        val loggers = mutableListOf<Pair<String, Method>>()
        classDefForEach { c ->
            if (c.type == lookup.definingClass) return@classDefForEach
            c.methods.filter { m ->
                m.implementation?.instructions?.any {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == lookup.definingClass && ref.name == lookup.name &&
                            ref.parameterTypes.isEmpty() && ref.returnType == lookup.returnType
                } == true
            }.forEach { loggers += c.type to it }
        }
        loggers.forEach { (type, m) ->
            if (m.returnType != "V") throw PatchException("Samsung Analytics log call $type.${m.name} returns ${m.returnType}")
            val shape = m.parameterTypes.map(CharSequence::toString)
            method(type, m.name) { it.parameterTypes.map(CharSequence::toString) == shape && it.returnType == "V" }
                .addInstruction(0, "return-void")
        }
        log.info("Samsung Analytics log calls: ${loggers.size}")
        if (loggers.size < 3) throw PatchException("only ${loggers.size} Samsung Analytics log calls found")
        val result = "Lcom/samsung/android/app/settings/updatechecker/CheckForUpdates\$PackageCheckResult;"
        method("Lcom/samsung/android/app/settings/updatechecker/CheckForUpdates;", "createPackageCheckResult")
            .addInstructions(
                0,
                """
                    new-instance v0, $result
                    invoke-direct { v0 }, $result-><init>()V
                    const/4 v1, 0x1
                    iput v1, v0, $result->stubCheckResult:I
                    return-object v0
                """,
            )
    }
}

private val android13Patch =
    android13Patch(SAMSUNG_CAPTURE_EXTENSION, "Lapp/darkbyte/samsungcapture/Android13;", "SamsungCapture")

@Suppress("unused")
val enableNonOneUiPatch = patch(
    name = "Enable non-One UI ROM support",
    description = "Makes Samsung Capture's screen recorder and editor usable on non-One UI ROMs.",
    default = true,
) {
    compatibleWith(SAMSUNG_CAPTURE_COMPATIBILITY)
    dependsOn(
        manifestPatch,
        sprDrawablesPatch,
        oneUiMembersPatch,
        oneUiClassesPatch,
        settingsPatch,
        recordingPatch,
        windowsPatch,
        guardsPatch,
        telemetryPatch,
        android13Patch,
    )
    extendWith(SAMSUNG_CAPTURE_EXTENSION)
}