// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/AllowScreenshotsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Split screenshot freedom (FLAG_SECURE) & screenshot/recording detection blocking

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_VIEWER_FRAGMENT_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureEphemeralMediaActionHooked
import app.zaxor.patches.messenger.shared.ensureMediaViewFragmentHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectRuntimeGuard
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots & screen recording",
    description = "Removes FLAG_SECURE restrictions on ephemeral, disappearing, View Once, and Quicksnap viewers so screenshots and screen recordings work freely. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.ALLOW_SCREENSHOTS)
        val secureFlagTargets = LinkedHashSet<Pair<String, String>>()
        val quicksnapWindowHelperRefs = LinkedHashSet<MethodReference>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isEphemeralOrQuicksnap = cls.type.contains("EphemeralMediaViewer") ||
                cls.type.contains("quicksnap", ignoreCase = true) ||
                cls.type.contains("ChatHeadService")
            val isQuicksnapViewer = cls.type == QUICKSNAP_VIEWER_FRAGMENT_CLASS
            if (!isEphemeralOrQuicksnap && !isQuicksnapViewer) return@classDefForEach

            for (method in cls.methods) {
                val impl = method.implementation ?: continue
                var hasWindowFlags = false
                for (ins in impl.instructions) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (isEphemeralOrQuicksnap && ref.definingClass == "Landroid/view/Window;" &&
                        (ref.name == "addFlags" || ref.name == "setFlags")
                    ) {
                        hasWindowFlags = true
                    }
                    if (isQuicksnapViewer &&
                        ref.returnType == "V" &&
                        ref.parameterTypes.map { it.toString() } == listOf("Landroid/view/Window;", FB_USER_SESSION, "Z")
                    ) {
                        quicksnapWindowHelperRefs.add(ref)
                    }
                }
                if (hasWindowFlags) secureFlagTargets.add(cls.type to method.hookId())
            }
        }

        for (ref in quicksnapWindowHelperRefs) {
            val helperCls = classDefByOrNull(ref.definingClass) ?: continue
            for (m in helperCls.methods) {
                val impl = m.implementation ?: continue
                if (m.name != ref.name || m.returnType != ref.returnType) continue
                if (m.parameterTypes.map { it.toString() } != ref.parameterTypes.map { it.toString() }) continue
                val callsWindowFlags = impl.instructions.any { ins ->
                    val r = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    r != null && r.definingClass == "Landroid/view/Window;" &&
                        (r.name == "addFlags" || r.name == "setFlags")
                }
                if (callsWindowFlags) secureFlagTargets.add(helperCls.type to m.hookId())
            }
        }

        var hooked = 0
        for ((clsType, methodId) in secureFlagTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation?.instructions?.toList().orEmpty()
            for (idx in code.indices) {
                val ins = code[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/view/Window;") continue
                val regs = ins.invokeRegisters()
                val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                if (ref.name == "addFlags" && regs.size == 2) {
                    val invokeOp = if (isRange) {
                        "invoke-static/range {v${regs.first()} .. v${regs.last()}}"
                    } else {
                        if (regs.any { it > 15 }) continue
                        "invoke-static {v${regs[0]}, v${regs[1]}}"
                    }
                    m.replaceInstruction(idx, "$invokeOp, $RUNTIME_CLASS->addWindowFlags(Landroid/view/Window;I)V")
                    hooked++
                } else if (ref.name == "setFlags" && regs.size == 3) {
                    val invokeOp = if (isRange) {
                        "invoke-static/range {v${regs.first()} .. v${regs.last()}}"
                    } else {
                        if (regs.any { it > 15 }) continue
                        "invoke-static {v${regs[0]}, v${regs[1]}, v${regs[2]}}"
                    }
                    m.replaceInstruction(idx, "$invokeOp, $RUNTIME_CLASS->setWindowFlags(Landroid/view/Window;II)V")
                    hooked++
                }
            }
        }
        if (ensureMediaViewFragmentHooked()) hooked++
        if (hooked == 0) {
            throw PatchException("Messenger allowScreenshots: Could not locate FLAG_SECURE hooks")
        }
    }
}

@Suppress("unused")
val blockScreenshotDetectionPatch = bytecodePatch(
    name = "Block screenshot & recording alerts",
    description = "Blocks Messenger's screenshot and screen-recording detection observers, Android 14 ScreenCaptureCallback, Android 15 ScreenRecordingCallback, and ephemeral SCREENSHOT GraphQL alerts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.BLOCK_SCREENSHOT_DETECTION)
        val observerTargets = LinkedHashSet<Pair<String, String>>()
        val callbackRegTargets = LinkedHashSet<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isObserverClass = cls.type.contains("ScreenshotContentObserver") ||
                cls.type.contains("ScreenRecordContentObserver")

            for (method in cls.methods) {
                val impl = method.implementation ?: continue
                if (isObserverClass && method.name == "onChange" && method.returnType == "V") {
                    observerTargets.add(cls.type to method.hookId())
                }
                val hasCaptureReg = impl.instructions.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && (
                        (ref.definingClass == "Landroid/app/Activity;" && ref.name == "registerScreenCaptureCallback") ||
                            (ref.definingClass == "Landroid/view/WindowManager;" && ref.name == "addScreenRecordingCallback")
                        )
                }
                if (hasCaptureReg) callbackRegTargets.add(cls.type to method.hookId())
            }
        }

        var hooked = 0
        for ((clsType, methodId) in observerTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 1) {
                m.injectRuntimeGuard("shouldBlockScreenshotDetection", "return-void")
                hooked++
            }
        }
        for ((clsType, methodId) in callbackRegTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation?.instructions?.toList().orEmpty()
            for (idx in code.indices) {
                val ins = code[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val regs = ins.invokeRegisters()
                if (regs.size != 3) continue
                val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE || ins.opcode == Opcode.INVOKE_INTERFACE_RANGE
                val invokeOp = if (isRange) {
                    "invoke-static/range {v${regs.first()} .. v${regs.last()}}"
                } else {
                    if (regs.any { it > 15 }) continue
                    "invoke-static {v${regs[0]}, v${regs[1]}, v${regs[2]}}"
                }
                if (ref.definingClass == "Landroid/app/Activity;" && ref.name == "registerScreenCaptureCallback") {
                    m.replaceInstruction(
                        idx,
                        "$invokeOp, $RUNTIME_CLASS->registerScreenCaptureCallback(Landroid/app/Activity;Ljava/util/concurrent/Executor;Ljava/lang/Object;)V",
                    )
                    hooked++
                } else if (ref.definingClass == "Landroid/view/WindowManager;" && ref.name == "addScreenRecordingCallback") {
                    m.replaceInstruction(
                        idx,
                        "$invokeOp, $RUNTIME_CLASS->addScreenRecordingCallback(Landroid/view/WindowManager;Ljava/util/concurrent/Executor;Ljava/lang/Object;)I",
                    )
                    hooked++
                }
            }
        }
        if (ensureEphemeralMediaActionHooked()) hooked++
        if (hooked == 0) {
            throw PatchException("Messenger blockScreenshotDetection: Could not locate screenshot detection hooks")
        }
    }
}
