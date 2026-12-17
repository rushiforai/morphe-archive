/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/fblite/shared/FbLiteHookEngine.kt
// Kotlin / Morphe Patcher / Zero-obfuscation bootstrap & StartupAppComponentFactory hook engine for Facebook Lite

package app.zaxor.patches.fblite.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.fblite.shared.FbLiteConstants.APP_SHELL_TYPE
import app.zaxor.patches.fblite.shared.FbLiteConstants.CLASS_COVERAGE_LOGGER_TYPE
import app.zaxor.patches.fblite.shared.FbLiteConstants.CLASS_TRACING_LOGGER_FBLITE_TYPE
import app.zaxor.patches.fblite.shared.FbLiteConstants.COMPONENT_FACTORY_TYPE
import app.zaxor.patches.fblite.shared.FbLiteConstants.HOOKS_CLASS
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val BOOTSTRAP_HELPER_NAME = "zaxorFbLiteBootstrap"

/**
 * Ensures a register-isolated {@code private static zaxorFbLiteBootstrap(Context)V} helper exists on
 * {@code com.facebook.lite.ClientApplicationSplittedShell} and is invoked via a single zero-clobber
 * {@code invoke-static/range {p0 .. p0}} immediately after {@code super.onCreate()}.
 */
internal fun BytecodePatchContext.ensureFbLiteBootstrap(): MutableMethod {
    val shellClass = mutableClassDefBy(APP_SHELL_TYPE)
    val existing = shellClass.methods.firstOrNull {
        it.name == BOOTSTRAP_HELPER_NAME &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
            it.returnType == "V"
    }
    if (existing != null) return existing

    val onCreate = shellClass.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Facebook Lite X0R: $APP_SHELL_TYPE.onCreate()V not found")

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

    // Also wire attachBaseContext() right after super.attachBaseContext(Context) so Tier-2 secondary DEX
    // micro-patches run before SecondaryDexLoader maps prog-*.dex into ART.
    val attachMethod = shellClass.methods.firstOrNull {
        it.name == "attachBaseContext" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
            it.returnType == "V" &&
            it.implementation != null
    }
    if (attachMethod != null) {
        val attachInsns = attachMethod.implementation?.instructions?.toList().orEmpty()
        val superAttachIdx = attachInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_SUPER &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.name == "attachBaseContext"
        }
        val attachInsertAt = if (superAttachIdx >= 0) superAttachIdx + 1 else 0
        attachMethod.addInstructions(
            attachInsertAt,
            "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onAttachBaseContext(Landroid/content/Context;)V",
        )
    }

    return helper
}

/** Registers a Morphe patch feature ID inside the register-isolated bootstrap helper. */
internal fun BytecodePatchContext.markFbLiteFeatureApplied(featureId: String) {
    val helper = ensureFbLiteBootstrap()
    helper.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $HOOKS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Hooks {@code com.facebook.lite.splitdex.StartupAppComponentFactory.instantiateActivity(ClassLoader, String, Intent)}
 * once so all activity launch intents (including BrowserLite and deep links) pass through
 * {@code FbLiteHooks.onInstantiateActivity(String, Intent)} without touching obfuscated secondary DEX code.
 */
internal fun BytecodePatchContext.ensureFbLiteComponentFactoryHook() {
    val factoryDef = classDefByOrNull(COMPONENT_FACTORY_TYPE) ?: return
    val mutCls = mutableClassDefBy(factoryDef.type)
    val instantiate = mutCls.methods.firstOrNull {
        it.name == "instantiateActivity" &&
            it.parameterTypes.map { p -> p.toString() } == listOf(
                "Ljava/lang/ClassLoader;",
                "Ljava/lang/String;",
                "Landroid/content/Intent;",
            ) &&
            it.returnType == "Landroid/app/Activity;" &&
            it.implementation != null
    } ?: return

    val alreadyHooked = instantiate.implementation?.instructions?.any { ins ->
        ins is ReferenceInstruction &&
            (ins.reference as? MethodReference)?.let { ref ->
                ref.definingClass == HOOKS_CLASS && ref.name == "onInstantiateActivity"
            } == true
    } == true
    if (alreadyHooked) return

    instantiate.addInstructions(
        0,
        """
            invoke-static/range {p2 .. p3}, $HOOKS_CLASS->onInstantiateActivity(Ljava/lang/String;Landroid/content/Intent;)Landroid/content/Intent;
            move-result-object p3
        """.trimIndent(),
    )
}

private val CLASS_TRACING_VOID_METHODS = setOf(
    "initialize",
    "beginClassLoad",
    "classLoaded",
    "classNotFound",
    "logClassNameInTrace",
    "logNonClassLoad",
    "logQPLMarkerStart",
    "logQPLMarkerEnd",
)

private val CLASS_COVERAGE_VOID_METHODS = setOf(
    "classLoaded",
    "checkThrowOnLoad",
)

private fun MutableMethod.hasHookReference(methodName: String): Boolean =
    implementation?.instructions?.any { ins ->
        ins is ReferenceInstruction &&
            (ins.reference as? MethodReference)?.let { ref ->
                ref.definingClass == HOOKS_CLASS && ref.name == methodName
            } == true
    } == true

/**
 * Guards primary-DEX {@code ClassTracingLoggerFbLite} and {@code ClassCoverageLogger} void logging
 * entrypoints with {@code FbLiteHooks.shouldBlockTelemetry()} via register-safe entry guards.
 */
internal fun BytecodePatchContext.ensureFbLitePrimaryTelemetryHook() {
    mutableClassDefByOrNull(CLASS_TRACING_LOGGER_FBLITE_TYPE)?.methods
        ?.filter {
            it.name in CLASS_TRACING_VOID_METHODS &&
                it.returnType == "V" &&
                it.implementation != null &&
                !it.hasHookReference("shouldBlockTelemetry")
        }
        ?.forEach { method ->
            method.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldBlockTelemetry",
                "zaxor_fbl_allow_trace",
            )
        }

    mutableClassDefByOrNull(CLASS_COVERAGE_LOGGER_TYPE)?.methods
        ?.filter {
            it.name in CLASS_COVERAGE_VOID_METHODS &&
                it.returnType == "V" &&
                it.implementation != null &&
                !it.hasHookReference("shouldBlockTelemetry")
        }
        ?.forEach { method ->
            method.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldBlockTelemetry",
                "zaxor_fbl_allow_cov",
            )
        }
}
