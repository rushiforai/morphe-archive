// patches/src/main/kotlin/app/zaxor/patches/discord/shared/DiscordHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Zero-hardcoded-R8 Discord hook engine & run-scoped state

package app.zaxor.patches.discord.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.discord.shared.DiscordConstants.CALLBACK_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_PREFIX
import app.zaxor.patches.discord.shared.DiscordConstants.FILE_MODULE_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.HOOKS_CLASS
import app.zaxor.patches.discord.shared.DiscordConstants.MAIN_ACTIVITY_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.MAIN_APPLICATION_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.NATIVE_WAVE_O_CLASS
import app.zaxor.patches.discord.shared.DiscordConstants.PACKAGE_NAME
import app.zaxor.patches.discord.shared.DiscordConstants.PROMISE_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.RUNTIME_CLASS
import app.zaxor.patches.discord.shared.DiscordConstants.SETTINGS_CLASS
import app.zaxor.patches.discord.shared.DiscordConstants.WRITABLE_MAP_DESC
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

internal class DiscordRunState {
    var lifecycleHooked = false
    var fileBridgeHooked = false
    var nativeColorRemapHooked = false
    var cloneTargetPkg = PACKAGE_NAME
    val appliedFeatures = linkedSetOf<String>()
    val jsFeatureFlags = linkedMapOf<String, Boolean>()
    val appliedDefaults = linkedSetOf<String>()
}

private val discordRunStates = WeakHashMap<Any, DiscordRunState>()

internal fun currentDiscordState(): DiscordRunState = synchronized(discordRunStates) {
    discordRunStates.getOrPut(packageMetadata) { DiscordRunState() }
}

internal fun Instruction.discordMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.discordStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun MutableMethod.discordLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

internal fun MutableMethod.discordParamWords(): Int {
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return thisSlot + parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
}

internal fun MutableMethod.discordLastParamSlot(): Int {
    val isStatic = AccessFlags.STATIC.isSet(accessFlags)
    return parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 } - if (isStatic) 1 else 0
}

internal fun Document.discordEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}

internal fun escapeSmaliString(value: String): String = buildString(value.length + 8) {
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
}

internal fun ensureDiscordLifecycleHooked() {
    val state = currentDiscordState()
    if (!state.lifecycleHooked) {
        val appClass = classDefByOrNull(MAIN_APPLICATION_DESC)
            ?: throw PatchException("Discord: MainApplication ($MAIN_APPLICATION_DESC) not found.")
        val onCreate = mutableClassDefBy(appClass.type).methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Discord: MainApplication.onCreate()V not found.")

        // Index 0 with invoke-static/range { p0 .. p0 } uses 0 local registers and runs before super.onCreate().
        onCreate.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )

        // Hook MainApplication.attachBaseContext if declared (runs before ContentProvider.onCreate e.g. SentryInitProvider)
        val mutApp = mutableClassDefBy(appClass.type)
        val attachBase = mutApp.methods.firstOrNull {
            it.name == "attachBaseContext" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                it.returnType == "V"
        }
        if (attachBase != null) {
            val afterSuper = attachBase.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_SUPER && insn.discordMethodRef()?.name == "attachBaseContext"
            }.let { idx -> if (idx >= 0) idx + 1 else 0 }
            attachBase.addInstruction(
                afterSuper,
                "invoke-static/range { p1 .. p1 }, $RUNTIME_CLASS->onAttachBaseContext(Landroid/content/Context;)V",
            )
        }

        // Hook MainActivity.onCreate & onNewIntent (if present) for deep links (zaxor-discord://settings)
        val mainAct = classDefByOrNull(MAIN_ACTIVITY_DESC)
        if (mainAct != null) {
            val mutAct = mutableClassDefBy(mainAct.type)
            val onNewIntent = mutAct.methods.firstOrNull {
                it.name == "onNewIntent" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].toString() == "Landroid/content/Intent;" &&
                    it.returnType == "V"
            }
            if (onNewIntent != null) {
                onNewIntent.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
                )
            }
        }
        state.lifecycleHooked = true
    }

    if (!state.fileBridgeHooked) {
        val fileModule = classDefByOrNull(FILE_MODULE_DESC)
            ?: throw PatchException("Discord: FileModule ($FILE_MODULE_DESC) not found.")
        val moveFile = mutableClassDefBy(fileModule.type).methods.firstOrNull {
            it.name == "moveFile" &&
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } == listOf(
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    PROMISE_DESC,
                )
        } ?: throw PatchException("Discord: FileModule.moveFile(String,String,String,Promise)V not found.")
        if (moveFile.discordLocalRegisterCount() < 1) {
            throw PatchException("Discord: FileModule.moveFile lacks 1 scratch register.")
        }
        val origFirst = moveFile.getInstruction(0)
        moveFile.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p4 }, $HOOKS_CLASS->handleBridgeCall(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :zaxor_file_bridge_orig
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_file_bridge_orig", origFirst),
        )
        state.fileBridgeHooked = true
    }
}

private fun discordMetadataAnchorMethod(): MutableMethod =
    mutableClassDefBy(SETTINGS_CLASS).methods.firstOrNull {
        it.name == "registerBuildMetadata" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Discord: Missing DiscordSettings.registerBuildMetadata()V anchor.")

internal fun markDiscordFeatureApplied(featureId: String, jsDefaultOn: Boolean = true) {
    ensureDiscordLifecycleHooked()
    val state = currentDiscordState()
    if (!state.appliedFeatures.add(featureId)) return
    state.jsFeatureFlags[featureId] = jsDefaultOn
    val safeId = escapeSmaliString(featureId)
    discordMetadataAnchorMethod().addInstructions(
        0,
        """
            const-string v0, "$safeId"
            invoke-static {v0}, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun applyDiscordDefault(key: String, value: String) {
    ensureDiscordLifecycleHooked()
    val state = currentDiscordState()
    val token = "$key=$value"
    if (!state.appliedDefaults.add(token)) return
    val safeKey = escapeSmaliString(key)
    val safeValue = escapeSmaliString(value)
    discordMetadataAnchorMethod().addInstructions(
        0,
        """
            const-string v0, "$safeKey"
            const-string v1, "$safeValue"
            invoke-static {v0, v1}, $SETTINGS_CLASS->setBuildDefault(Ljava/lang/String;Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun ensureDiscordBiometricPermission() {
    document("AndroidManifest.xml").use { manifest ->
        val root = manifest.documentElement
        val perms = manifest.getElementsByTagName("uses-permission")
        val hasPerm = (0 until perms.length).any { idx ->
            (perms.item(idx) as? Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
        }
        if (!hasPerm) {
            val appEl = manifest.getElementsByTagName("application").item(0)
            val el = manifest.discordEl("uses-permission", "android:name" to "android.permission.USE_BIOMETRIC")
            if (appEl != null) root.insertBefore(el, appEl) else root.appendChild(el)
        }
    }
}

// ---- Guarded Native Privacy Stubbing Helper (Register-Safe & Live-Toggleable!) ----

internal enum class NativeStubKind {
    VOID,
    RETURN_TRUE,
    RETURN_FALSE,
    RETURN_ZERO_INT,
    RETURN_NULL,
    RETURN_EMPTY_STRING,
    RETURN_SELF,
    THROWABLE_STRING,
    CALLBACK_FALSE,
    CALLBACK_NULL,
    CALLBACK_EMPTY_STRING,
    PROMISE_NULL,
    PROMISE_FALSE,
    PROMISE_TRUE,
    PROMISE_EMPTY_ARRAY,
    EMPTY_MAP,
    PROFILE_START,
    AD_ID_MAP,
    AF_SUCCESS,
}

internal fun injectGuardedStub(
    method: MutableMethod,
    guardMethod: String,
    kind: NativeStubKind,
): Boolean {
    val impl = method.implementation ?: return false
    val locals = method.discordLocalRegisterCount()
    val ret = method.returnType
    val params = method.parameterTypes.map { it.toString() }
    val origFirst = method.getInstruction(0)
    val label = "zaxor_guard_orig"

    // Check minimum scratch local (v0 before branch) + total register count (for dead-on-return path).
    val neededTotalRegs = when (kind) {
        NativeStubKind.VOID,
        NativeStubKind.RETURN_TRUE,
        NativeStubKind.RETURN_FALSE,
        NativeStubKind.RETURN_ZERO_INT,
        NativeStubKind.RETURN_NULL,
        NativeStubKind.RETURN_EMPTY_STRING,
        NativeStubKind.RETURN_SELF,
        NativeStubKind.THROWABLE_STRING,
        NativeStubKind.EMPTY_MAP,
        NativeStubKind.AF_SUCCESS,
        -> 1
        NativeStubKind.CALLBACK_FALSE,
        NativeStubKind.CALLBACK_NULL,
        NativeStubKind.CALLBACK_EMPTY_STRING,
        NativeStubKind.PROMISE_NULL,
        NativeStubKind.PROMISE_FALSE,
        NativeStubKind.PROMISE_TRUE,
        NativeStubKind.PROMISE_EMPTY_ARRAY,
        -> 2
        NativeStubKind.PROFILE_START -> 3
        NativeStubKind.AD_ID_MAP -> 4
    }
    if (locals < 1 || impl.registerCount < neededTotalRegs) return false

    val lastP = method.discordLastParamSlot()
    val body = when (kind) {
        NativeStubKind.VOID -> {
            if (ret != "V") return false
            "return-void"
        }
        NativeStubKind.RETURN_TRUE -> {
            if (ret != "Z") return false
            "const/4 v0, 0x1\nreturn v0"
        }
        NativeStubKind.RETURN_FALSE -> {
            if (ret != "Z") return false
            "const/4 v0, 0x0\nreturn v0"
        }
        NativeStubKind.RETURN_ZERO_INT -> {
            if (ret != "I") return false
            "const/4 v0, 0x0\nreturn v0"
        }
        NativeStubKind.RETURN_NULL -> {
            if (!ret.startsWith("L")) return false
            "const/4 v0, 0x0\nreturn-object v0"
        }
        NativeStubKind.RETURN_EMPTY_STRING -> {
            if (ret != "Ljava/lang/String;") return false
            "const-string v0, \"\"\nreturn-object v0"
        }
        NativeStubKind.RETURN_SELF -> {
            if (AccessFlags.STATIC.isSet(method.accessFlags) || !ret.startsWith("L")) return false
            "move-object/from16 v0, p0\nreturn-object v0"
        }
        NativeStubKind.THROWABLE_STRING -> {
            if (params != listOf("Ljava/lang/Throwable;") || ret != "Ljava/lang/String;") return false
            val arg = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0" else "p1"
            """
                move-object/from16 v0, $arg
                if-eqz v0, :zaxor_thr_null
                invoke-virtual {v0}, Ljava/lang/Throwable;->toString()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :zaxor_thr_null
                const-string v0, ""
                return-object v0
            """.trimIndent()
        }
        NativeStubKind.CALLBACK_FALSE, NativeStubKind.CALLBACK_NULL, NativeStubKind.CALLBACK_EMPTY_STRING -> {
            if (ret != "V" || params.lastOrNull() != CALLBACK_DESC) return false
            val loadVal = when (kind) {
                NativeStubKind.CALLBACK_FALSE -> "sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
                NativeStubKind.CALLBACK_EMPTY_STRING -> "const-string v1, \"\""
                else -> "const/4 v1, 0x0"
            }
            """
                move-object/from16 v0, p$lastP
                if-eqz v0, :zaxor_cb_done
                $loadVal
                filled-new-array {v1}, [Ljava/lang/Object;
                move-result-object v1
                invoke-interface {v0, v1}, $CALLBACK_DESC->invoke([Ljava/lang/Object;)V
                :zaxor_cb_done
                return-void
            """.trimIndent()
        }
        NativeStubKind.PROMISE_NULL, NativeStubKind.PROMISE_FALSE, NativeStubKind.PROMISE_TRUE -> {
            if (ret != "V" || params.lastOrNull() != PROMISE_DESC) return false
            val loadVal = when (kind) {
                NativeStubKind.PROMISE_TRUE -> "sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"
                NativeStubKind.PROMISE_FALSE -> "sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
                else -> "const/4 v1, 0x0"
            }
            """
                move-object/from16 v0, p$lastP
                if-eqz v0, :zaxor_pr_done
                $loadVal
                invoke-interface {v0, v1}, $PROMISE_DESC->resolve(Ljava/lang/Object;)V
                :zaxor_pr_done
                return-void
            """.trimIndent()
        }
        NativeStubKind.PROMISE_EMPTY_ARRAY -> {
            if (ret != "V" || params.lastOrNull() != PROMISE_DESC) return false
            """
                move-object/from16 v0, p$lastP
                if-eqz v0, :zaxor_pa_done
                invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createArray()Lcom/facebook/react/bridge/WritableArray;
                move-result-object v1
                invoke-interface {v0, v1}, $PROMISE_DESC->resolve(Ljava/lang/Object;)V
                :zaxor_pa_done
                return-void
            """.trimIndent()
        }
        NativeStubKind.EMPTY_MAP -> {
            if (ret != WRITABLE_MAP_DESC) return false
            """
                invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createMap()$WRITABLE_MAP_DESC
                move-result-object v0
                return-object v0
            """.trimIndent()
        }
        NativeStubKind.PROFILE_START -> {
            if (ret != WRITABLE_MAP_DESC) return false
            """
                invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createMap()$WRITABLE_MAP_DESC
                move-result-object v0
                const-string v1, "started"
                const/4 v2, 0x0
                invoke-interface {v0, v1, v2}, $WRITABLE_MAP_DESC->putBoolean(Ljava/lang/String;Z)V
                return-object v0
            """.trimIndent()
        }
        NativeStubKind.AD_ID_MAP -> {
            if (ret != "V" || params != listOf(PROMISE_DESC) || AccessFlags.STATIC.isSet(method.accessFlags)) return false
            """
                move-object/from16 v3, p1
                if-eqz v3, :zaxor_ad_done
                invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createMap()$WRITABLE_MAP_DESC
                move-result-object v0
                const-string v1, "googleAdvertisingId"
                invoke-interface {v0, v1}, $WRITABLE_MAP_DESC->putNull(Ljava/lang/String;)V
                const-string v1, "isLimitAdTrackingEnabled"
                const/4 v2, 0x1
                invoke-interface {v0, v1, v2}, $WRITABLE_MAP_DESC->putBoolean(Ljava/lang/String;Z)V
                invoke-interface {v3, v0}, $PROMISE_DESC->resolve(Ljava/lang/Object;)V
                :zaxor_ad_done
                return-void
            """.trimIndent()
        }
        NativeStubKind.AF_SUCCESS -> {
            if (ret != "V" || params.lastOrNull() != "Lcom/appsflyer/attribution/AppsFlyerRequestListener;") return false
            val doneLabel = "zaxor_af_done"
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->$guardMethod()Z
                    move-result v0
                    if-eqz v0, :$label
                    move-object/from16 v0, p$lastP
                    if-eqz v0, :$doneLabel
                    invoke-interface {v0}, Lcom/appsflyer/attribution/AppsFlyerRequestListener;->onSuccess()V
                    :$doneLabel
                    return-void
                """.trimIndent(),
                ExternalLabel(label, origFirst),
            )
            return true
        }
    }

    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$guardMethod()Z
            move-result v0
            if-eqz v0, :$label
            $body
        """.trimIndent(),
        ExternalLabel(label, origFirst),
    )
    return true
}

internal fun findDiscordClassBySuperclass(superDesc: String): List<ClassDef> {
    val hits = mutableListOf<ClassDef>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) && cls.superclass == superDesc) {
            hits.add(cls)
        }
    }
    return hits
}

internal fun ensureNativeColorRemapHooked(): Int {
    val state = currentDiscordState()
    if (state.nativeColorRemapHooked) return 1
    var hooked = 0
    val targets = mutableListOf<Pair<String, String>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX) ||
            cls.type.startsWith("Landroid/") ||
            cls.type.startsWith("Landroidx/") ||
            cls.type.startsWith("Lcom/google/android/")
        ) {
            return@classDefForEach
        }
        for (m in cls.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags)) continue
            if (m.returnType != "I") continue
            if (m.parameterTypes.size != 1 || m.parameterTypes[0].toString() != "I") continue
            val insns = m.implementation?.instructions ?: continue
            var callsToHsv = false
            var callsHsvToColor = false
            for (ins in insns) {
                val r = ins.discordMethodRef() ?: continue
                if (r.definingClass == "Landroid/graphics/Color;") {
                    if (r.name == "colorToHSV") callsToHsv = true
                    if (r.name == "HSVToColor") callsHsvToColor = true
                }
            }
            if (callsToHsv && callsHsvToColor) {
                targets += cls.type to m.name
            }
        }
    }
    for ((clsType, methodName) in targets) {
        val mutM = mutableClassDefBy(clsType).methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name == methodName &&
                m.returnType == "I" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "I" &&
                m.implementation != null
        } ?: continue
        val regCount = mutM.implementation?.registerCount ?: continue
        if (mutM.discordLocalRegisterCount() < 1 || regCount > 255) continue
        val origFirst = mutM.getInstruction(0)
        mutM.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $NATIVE_WAVE_O_CLASS->isNativeColorRemapActive()Z
                move-result v0
                if-eqz v0, :zaxor_color_remap_orig
                invoke-static/range { p0 .. p0 }, $NATIVE_WAVE_O_CLASS->remapNativeThemeColor(I)I
                move-result p0
            """.trimIndent(),
            ExternalLabel("zaxor_color_remap_orig", origFirst),
        )
        hooked++
    }
    if (hooked > 0) {
        state.nativeColorRemapHooked = true
    }
    return hooked
}
