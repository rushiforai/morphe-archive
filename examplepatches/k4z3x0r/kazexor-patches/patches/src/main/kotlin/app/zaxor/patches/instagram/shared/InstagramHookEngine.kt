/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramHookEngine.kt
// Kotlin / Morphe Patcher / Register-isolated zero-clobber bootstrap & feature registration engine

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.instagram.shared.InstagramConstants.APP_SHELL_TYPE
import app.zaxor.patches.instagram.shared.InstagramConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val BOOTSTRAP_HELPER_NAME = "zaxorIgBootstrap"
private const val TIGON_BUILDER_TYPE = "Lcom/facebook/tigon/iface/TigonRequestBuilder;"
private const val LOCATION_PLUGIN_TYPE = "Lcom/instagram/location/impl/LocationPluginImpl;"
private const val SYSTEM_CHAT_ENGINE_CLASS = "${InstagramConstants.EXTENSION_PREFIX}InstagramSystemAndChatEngine;"
private const val RECALLED_DM_KEEPER_CLASS = "${InstagramConstants.EXTENSION_PREFIX}InstagramRecalledDmKeeper;"
private const val APP_LOCK_CLASS = "${InstagramConstants.EXTENSION_PREFIX}InstagramAppLock;"
private const val SQLITE_DB_TYPE = "Landroid/database/sqlite/SQLiteDatabase;"
private const val WINDOW_TYPE = "Landroid/view/Window;"
private const val SURFACE_VIEW_TYPE = "Landroid/view/SurfaceView;"

/**
 * Ensures a register-isolated {@code private static zaxorIgBootstrap(Context)V} helper exists on
 * {@code com.instagram.app.InstagramAppShell} and is invoked via a single zero-clobber
 * {@code invoke-static/range {p0 .. p0}} immediately after {@code super.onCreate()}.
 */
internal fun BytecodePatchContext.ensureInstagramBootstrap(): MutableMethod {
    val shellClass = mutableClassDefBy(APP_SHELL_TYPE)
    val existing = shellClass.methods.firstOrNull {
        it.name == BOOTSTRAP_HELPER_NAME &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
            it.returnType == "V"
    }
    if (existing != null) return existing

    val onCreate = shellClass.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Instagram X0R: $APP_SHELL_TYPE.onCreate()V not found")

    val helper = ImmutableMethod(
        shellClass.type,
        BOOTSTRAP_HELPER_NAME,
        listOf(ImmutableMethodParameter("Landroid/content/Context;", null, "ctx")),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(2),
    ).toMutable()

    helper.addInstructions(
        0,
        """
            invoke-static {p0}, $HOOKS_CLASS->onAppCreate(Landroid/content/Context;)V
            return-void
        """.trimIndent(),
    )
    shellClass.methods.add(helper)

    val insns = onCreate.implementation?.instructions?.toList().orEmpty()
    val superIdx = insns.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_SUPER &&
            ((ins as ReferenceInstruction).reference as? MethodReference)?.name == "onCreate"
    }
    val insertAt = if (superIdx >= 0) superIdx + 1 else 0
    onCreate.addInstructions(
        insertAt,
        "invoke-static/range {p0 .. p0}, ${shellClass.type}->$BOOTSTRAP_HELPER_NAME(Landroid/content/Context;)V",
    )
    return helper
}

/** Registers a Morphe patch feature ID inside the register-isolated bootstrap helper. */
internal fun BytecodePatchContext.markInstagramFeatureApplied(featureId: String) {
    val helper = ensureInstagramBootstrap()
    helper.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $HOOKS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Hooks {@code com.facebook.tigon.iface.TigonRequestBuilder.<init>(String, String)} once so all
 * outbound Instagram REST/Tigon requests pass through {@code InstagramHooks.filterTigonUrl(String)}.
 */
internal fun BytecodePatchContext.ensureInstagramTigonFilterHook() {
    val builderDef = classDefByOrNull(TIGON_BUILDER_TYPE) ?: return
    val mutCls = mutableClassDefBy(builderDef.type)
    val ctor = mutCls.methods.firstOrNull {
        it.name == "<init>" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
            it.returnType == "V" &&
            it.implementation != null
    } ?: return

    val alreadyHooked = ctor.implementation?.instructions?.any { ins ->
        ins is ReferenceInstruction &&
            (ins.reference as? MethodReference)?.let { ref ->
                ref.definingClass == HOOKS_CLASS && ref.name == "filterTigonUrl"
            } == true
    } == true
    if (alreadyHooked) return

    val regCount = ctor.implementation!!.registerCount
    val urlReg = regCount - 1
    if (urlReg < 0 || urlReg >= 256) return

    ctor.addInstructions(
        0,
        """
            invoke-static/range {p2 .. p2}, $HOOKS_CLASS->filterTigonUrl(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p2
        """.trimIndent(),
    )
}

/**
 * Hooks all {@code getLastLocation(...)Landroid/location/Location;} overloads on
 * {@code com.instagram.location.impl.LocationPluginImpl} (zero hardcoded R8 names) so
 * {@code Instagram Virtual GPS Location Spoofer} returns a genuine spoofed Location when active.
 */
internal fun BytecodePatchContext.ensureInstagramLocationSpoofHook() {
    val pluginDef = classDefByOrNull(LOCATION_PLUGIN_TYPE) ?: return
    val mutCls = mutableClassDefBy(pluginDef.type)
    val targets = mutCls.methods.filter {
        it.name == "getLastLocation" &&
            it.returnType == "Landroid/location/Location;" &&
            it.implementation != null
    }
    for (m in targets) {
        val impl = m.implementation ?: continue
        val alreadyHooked = impl.instructions.any { ins ->
            ins is ReferenceInstruction &&
                (ins.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == SYSTEM_CHAT_ENGINE_CLASS && ref.name == "getSpoofedLocationOrNull"
                } == true
        }
        if (alreadyHooked) continue
        val paramRegs = 1 + m.parameterTypes.sumOf { p ->
            val t = p.toString()
            if (t == "J" || t == "D") 2 else 1
        }
        if (impl.registerCount - paramRegs < 1) continue
        m.addInstructions(
            0,
            """
                invoke-static {}, $SYSTEM_CHAT_ENGINE_CLASS->getSpoofedLocationOrNull()Landroid/location/Location;
                move-result-object v0
                if-eqz v0, :kazexor_real_loc
                return-object v0
                :kazexor_real_loc
                nop
            """.trimIndent(),
        )
    }
}

/**
 * Intercepts {@code SQLiteDatabase.delete(String, String, String[])I} calls across Instagram DEX
 * (including R8-minified Direct stores and {@code com.instagram.direct.}, zero hardcoded R8 names)
 * and routes them through {@code InstagramRecalledDmKeeper.guardedSqliteDelete(...)} so single-message
 * unsends remain preserved in SQLite and render inline with {@code [Đã thu hồi • HH:mm]}.
 */
internal fun BytecodePatchContext.ensureInstagramRecalledDmSqliteHook() {
    val targetClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(InstagramConstants.EXTENSION_PREFIX) ||
            cls.type.startsWith("Lapp/zaxor/")
        ) {
            return@classDefForEach
        }
        val hasDelete = cls.methods.any { m ->
            m.implementation?.instructions?.any { ins ->
                (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ins is ReferenceInstruction &&
                    (ins.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == SQLITE_DB_TYPE &&
                            ref.name == "delete" &&
                            ref.parameterTypes.map { it.toString() } ==
                            listOf("Ljava/lang/String;", "Ljava/lang/String;", "[Ljava/lang/String;") &&
                            ref.returnType == "I"
                    } == true
            } == true
        }
        if (hasDelete) targetClasses += cls.type
    }

    for (clsType in targetClasses) {
        val mutCls = mutableClassDefBy(clsType)
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (idx in insns.indices) {
                val ins = insns[idx]
                if (ins !is ReferenceInstruction) continue
                val ref = ins.reference as? MethodReference ?: continue
                if (ref.definingClass != SQLITE_DB_TYPE ||
                    ref.name != "delete" ||
                    ref.returnType != "I" ||
                    ref.parameterTypes.map { it.toString() } !=
                    listOf("Ljava/lang/String;", "Ljava/lang/String;", "[Ljava/lang/String;")
                ) {
                    continue
                }
                val sig = "$RECALLED_DM_KEEPER_CLASS->guardedSqliteDelete($SQLITE_DB_TYPE" +
                    "Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I"
                if (ins.opcode == Opcode.INVOKE_VIRTUAL && ins is FiveRegisterInstruction) {
                    m.replaceInstruction(
                        idx,
                        "invoke-static {v${ins.registerC}, v${ins.registerD}, v${ins.registerE}, v${ins.registerF}}, $sig",
                    )
                } else if (ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE && ins is RegisterRangeInstruction) {
                    val start = ins.startRegister
                    val end = start + ins.registerCount - 1
                    m.replaceInstruction(
                        idx,
                        "invoke-static/range {v$start .. v$end}, $sig",
                    )
                }
            }
        }
    }
}

/**
 * Intercepts {@code Window.addFlags(I)V}, {@code Window.setFlags(II)V}, and
 * {@code SurfaceView.setSecure(Z)V} across Instagram DEX (zero hardcoded R8 names) so
 * {@code Screenshot & Flag-Secure Unlocker} reliably strips {@code FLAG_SECURE} on View-Once,
 * Vanish Mode, and protected DM screens (#205).
 */
internal fun BytecodePatchContext.ensureInstagramFlagSecureUnlockHook() {
    val targetClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(InstagramConstants.EXTENSION_PREFIX) ||
            cls.type.startsWith("Lapp/zaxor/")
        ) {
            return@classDefForEach
        }
        val hasSecureCall = cls.methods.any { m ->
            m.implementation?.instructions?.any { ins ->
                (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ins is ReferenceInstruction &&
                    (ins.reference as? MethodReference)?.let { ref ->
                        (ref.definingClass == WINDOW_TYPE &&
                            ref.returnType == "V" &&
                            ((ref.name == "addFlags" && ref.parameterTypes.map { it.toString() } == listOf("I")) ||
                                (ref.name == "setFlags" && ref.parameterTypes.map { it.toString() } == listOf("I", "I")))) ||
                            (ref.definingClass == SURFACE_VIEW_TYPE &&
                                ref.name == "setSecure" &&
                                ref.returnType == "V" &&
                                ref.parameterTypes.map { it.toString() } == listOf("Z"))
                    } == true
            } == true
        }
        if (hasSecureCall) targetClasses += cls.type
    }

    for (clsType in targetClasses) {
        val mutCls = mutableClassDefBy(clsType)
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (idx in insns.indices) {
                val ins = insns[idx]
                if (ins !is ReferenceInstruction) continue
                val ref = ins.reference as? MethodReference ?: continue
                val params = ref.parameterTypes.map { it.toString() }
                val sig = when {
                    ref.definingClass == WINDOW_TYPE && ref.name == "addFlags" && ref.returnType == "V" && params == listOf("I") ->
                        "$APP_LOCK_CLASS->guardedAddFlags(${WINDOW_TYPE}I)V"
                    ref.definingClass == WINDOW_TYPE && ref.name == "setFlags" && ref.returnType == "V" && params == listOf("I", "I") ->
                        "$APP_LOCK_CLASS->guardedSetFlags(${WINDOW_TYPE}II)V"
                    ref.definingClass == SURFACE_VIEW_TYPE && ref.name == "setSecure" && ref.returnType == "V" && params == listOf("Z") ->
                        "$APP_LOCK_CLASS->guardedSetSecure(${SURFACE_VIEW_TYPE}Z)V"
                    else -> continue
                }
                if (ins.opcode == Opcode.INVOKE_VIRTUAL && ins is FiveRegisterInstruction) {
                    val regs = when (params.size) {
                        1 -> "v${ins.registerC}, v${ins.registerD}"
                        2 -> "v${ins.registerC}, v${ins.registerD}, v${ins.registerE}"
                        else -> continue
                    }
                    m.replaceInstruction(idx, "invoke-static {$regs}, $sig")
                } else if (ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE && ins is RegisterRangeInstruction) {
                    val start = ins.startRegister
                    val end = start + ins.registerCount - 1
                    m.replaceInstruction(idx, "invoke-static/range {v$start .. v$end}, $sig")
                }
            }
        }
    }
}
