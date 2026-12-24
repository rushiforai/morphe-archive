/*
 * Portions adapted from Lustx Patches (https://codeberg.org/10kx/lustx-patches,
 * originally by sqzass, GPLv3) for ChapChap / Snapchat. See LUSTX_PORT.md.
 */
package fr.josselinonduty.snapchat.lustx

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import fr.josselinonduty.snapchat.META_PREFIX
import fr.josselinonduty.snapchat.addManifestMeta
import fr.josselinonduty.snapchat.snapBytecodePatch

// ---- Force refresh rate (Lustx display port) ------------------------------------------------

private fun floatLiteral(hz: Int): String {
    val bits = java.lang.Float.floatToIntBits(hz.toFloat())
    return "0x%08x".format(bits)
}

private fun forceFloatArg(
    method: MutableMethod,
    invokeIndex: Int,
    reg: Int,
    literal: String,
): Boolean {
    val impl = method.implementation ?: return false
    // Only rewrite v-registers, never p-registers.
    val paramRegs = method.parameterTypes.size + 1
    val maxVReg = impl.registerCount - paramRegs
    if (reg >= maxVReg) return false

    for (j in invokeIndex - 1 downTo 0) {
        val ins = method.getInstruction(j)
        if (isControlFlowOp(ins.opcode)) return false

        if (ins is OneRegisterInstruction && ins.registerA == reg) {
            return when (ins.opcode) {
                Opcode.CONST_HIGH16,
                Opcode.CONST_4,
                Opcode.CONST_16,
                Opcode.CONST,
                Opcode.MOVE_RESULT,
                -> {
                    method.replaceInstruction(j, "const v$reg, $literal")
                    true
                }
                else -> false
            }
        }
    }
    return false
}

/** Lustx "Force refresh rate": rewrites Surface.setFrameRate(float, ...) calls to target Hz. */
val lustxForceRefreshRatePatch = snapBytecodePatch(
    name = "Force refresh rate",
    description = "Safe: Lustx port: rewrites Snapchat's Surface.setFrameRate requests to a chosen 60/90/120 Hz target.",
    default = false,
) {
    val targetHz by stringOption(
        key = "targetHz",
        default = "120",
        values = mapOf("120" to "120", "90" to "90", "60" to "60"),
        title = "Target refresh rate",
        description = "Refresh rate in Hz.",
        required = true,
    ) { v -> v?.toIntOrNull()?.let { it in 24..360 } == true }
    val patchSurface by booleanOption(
        key = "patchSurface",
        default = true,
        title = "Patch Surface.setFrameRate()",
        description = "Rewrite existing refresh rate requests too.",
    )

    execute {
        val hz = targetHz?.toIntOrNull() ?: 120
        val literal = floatLiteral(hz)
        var patched = 0
        if (patchSurface == true) {
            classDefForEach { classDef ->
                val mutable by lazy { mutableClassDefBy(classDef) }
                classDef.methods.forEach { method ->
                    val impl = method.implementation ?: return@forEach
                    val idxs = impl.instructions.withIndex()
                        .filter { (_, ins) ->
                            val ref = ins.getReference<MethodReference>() ?: return@filter false
                            ref.definingClass == "Landroid/view/Surface;" &&
                                ref.name == "setFrameRate" &&
                                ref.parameterTypes.size >= 2 &&
                                ref.parameterTypes[0] == "F"
                        }
                        .map { (i, _) -> i }
                    if (idxs.isEmpty()) return@forEach
                    val mm = mutable.findMutableMethodOf(method)
                    for (index in idxs) {
                        val regs = argRegistersOf(mm.getInstruction(index)) ?: continue
                        if (regs.size >= 3 && forceFloatArg(mm, index, regs[1], literal)) {
                            patched++
                        }
                    }
                }
            }
        }
        addManifestMeta(META_PREFIX + "opt.lustx_refresh_rate", hz.toString())
        println("ChapChapLustx: Force refresh rate ${hz}Hz rewrote $patched Surface.setFrameRate call(s); window preferredRefreshRate meta set")
    }
}

// ---- Toast on launch (Lustx system port) ---------------------------------------------------

private const val APPLICATION_SUPERCLASS = "Landroid/app/Application;"

private fun escapeSmali(s: String): String = s.replace("\\", "\\\\")
    .replace("\"", "\\\"")
    .replace("\r", "")
    .replace("\n", " ")

/** Lustx "Toast on launch": shows a Toast from Snapchat's Application.onCreate. */
val lustxToastOnLaunchPatch = snapBytecodePatch(
    name = "Toast on launch",
    description = "Safe: Lustx port: shows a configurable Toast whenever Snapchat launches.",
    default = false,
) {
    val message by stringOption(
        key = "message",
        default = "Patched build",
        title = "Toast message",
        description = "Text shown at launch (max 120 chars).",
        required = true,
    ) { v -> !v.isNullOrBlank() && v.length <= 120 }
    val longDuration by booleanOption(
        key = "longDuration",
        default = false,
        title = "Long duration",
        description = "Show the toast for longer.",
    )

    execute {
        val text = escapeSmali(message ?: "Patched build")
        val dur = if (longDuration == true) "0x1" else "0x0"
        var done = false
        var targetClass = ""
        val classDefs = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { classDefs.add(it) }

        // Snapchat 14.37: MushroomApplication extends BaseApplication (MultiDexApplication) -> Application.
        // Inject into the first concrete onCreate in that chain (BaseApplication owns onCreate here).
        val preferred = listOf(
            "Lcom/snap/mushroom/app/MushroomApplication;",
            "Lcom/snap/core/application/BaseApplication;",
        )
        val candidates = (preferred.mapNotNull { type -> classDefs.firstOrNull { it.type == type } } +
            classDefs.filter { it.superclass == APPLICATION_SUPERCLASS }).distinct()
        if (candidates.isNotEmpty()) {
            for (classDef in candidates) {
                val candidate = classDef.methods.firstOrNull { m ->
                    m.name == "onCreate" &&
                        m.returnType == "V" &&
                        m.implementation != null &&
                        (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        (
                            m.parameterTypes.isEmpty() ||
                                (
                                    m.parameterTypes.size == 1 &&
                                        m.parameterTypes[0] == "Landroid/os/Bundle;"
                                    )
                            )
                } ?: continue
                val mc = mutableClassDefBy(classDef)
                val mm = mc.findMutableMethodOf(candidate)
                val impl = mm.implementation ?: continue
                // At instruction 0 all v-registers are dead; need v0 and v1.
                val paramRegs = candidate.parameterTypes.size + 1
                if (impl.registerCount - paramRegs < 2) continue
                mm.addInstructions(
                    0,
                    """
                    const-string v0, "$text"
                    const/4 v1, $dur
                    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
                    move-result-object v0
                    invoke-virtual {v0}, Landroid/widget/Toast;->show()V
                    """.trimIndent(),
                )
                targetClass = classDef.type
                done = true
                break
            }
        }
        println("ChapChapLustx: Toast on launch target=${if (done) targetClass else "NONE"}")
    }
}

// ---- Spoof install source (Lustx universal port) -------------------------------------------

/** Lustx "Spoof install source": rewrites PackageManager/InstallSourceInfo installer getters. */
val lustxSpoofInstallSourcePatch = snapBytecodePatch(
    name = "Spoof install source",
    description = "Client-only: Lustx port: spoofs which store installed Snapchat for PackageManager/InstallSourceInfo getters.",
    default = false,
) {
    val installerOption by stringOption(
        key = "installer",
        default = "com.android.vending",
        values = mapOf(
            "Google Play Store" to "com.android.vending",
            "Aurora Store" to "com.aurora.store",
            "Samsung Galaxy Store" to "com.sec.android.app.samsungapps",
            "F-Droid" to "org.fdroid.fdroid",
            "Amazon Appstore" to "com.amazon.venezia",
            "Huawei AppGallery" to "com.huawei.appmarket",
            "Xiaomi GetApps" to "com.xiaomi.market",
            "ADB / sideload" to "com.android.shell",
        ),
        title = "Install source",
        description = "The installer package to report.",
        required = true,
    )

    execute {
        val installer = installerOption ?: "com.android.vending"
        var patched = 0
        classDefForEach { classDef ->
            val mutable by lazy { mutableClassDefBy(classDef) }
            classDef.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val insns = impl.instructions.toList()
                var changed = false
                val mm by lazy { mutable.findMutableMethodOf(method) }
                for (i in insns.indices) {
                    val ref = insns[i].getReference<MethodReference>() ?: continue
                    val isPackageNameGetter =
                        (ref.definingClass == "Landroid/content/pm/PackageManager;" && ref.name == "getInstallerPackageName") ||
                            (ref.definingClass == "Landroid/content/pm/InstallSourceInfo;" && (
                                ref.name == "getInstallingPackageName" ||
                                    ref.name == "getInitiatingPackageName" ||
                                    ref.name == "getOriginatingPackageName"
                                ))
                    val isPackageSource = ref.definingClass == "Landroid/content/pm/InstallSourceInfo;" &&
                        ref.name == "getPackageSource"
                    if (!isPackageNameGetter && !isPackageSource) continue
                    val ri = i + 1
                    if (ri >= insns.size) continue
                    val next = insns[ri]
                    if (isPackageNameGetter && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        mm.replaceInstruction(ri, "const-string v$reg, \"$installer\"")
                        patched++
                        changed = true
                    } else if (isPackageSource && next.opcode == Opcode.MOVE_RESULT) {
                        val reg = (next as OneRegisterInstruction).registerA
                        mm.replaceInstruction(ri, "const/4 v$reg, 0x2")
                        patched++
                        changed = true
                    }
                }
                if (changed) return@forEach
            }
        }
        println("ChapChapLustx: Spoof install source $installer patched $patched getter call(s)")
    }
}
