/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Disable all telemetry.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.cloneMutable
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val TELEMETRY = "Lme/toidicakhia/extension/locket/privacy/LocketTelemetry;"

private val TELEMETRY_META_DATA = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",

    "com.locket.sdk.amplitude" to "false",
    "com.locket.sdk.sentry" to "false",
    "com.locket.sdk.nimbus" to "false",
    "com.locket.sdk.appsflyer" to "false",
    "io.sentry.auto-init" to "false"
)

internal val locketTelemetryManifestPatch = resourcePatch {
    execute {
        document(ANDROID_MANIFEST).use { manifest ->
            TELEMETRY_META_DATA.forEach { (name, value) -> manifest.addMetaData(name, value) }
        }
    }
}

internal enum class BlockedReturn {
    VOID,
    SELF,
    NULL_OBJECT
}

internal fun MutableMethod.prependTelemetryGuard(
    mutableClass: MutableClass,
    blockedReturn: BlockedReturn
): MutableMethod {
    val initialImpl = implementation
        ?: throw PatchException("$definingClass->$name has no mutable implementation")

    val isStatic = AccessFlags.STATIC.isSet(accessFlags)
    val paramRegisterWidth = (if (isStatic) 0 else 1) + parameters.sumOf { param ->
        if (param.type == "J" || param.type == "D") 2 else 1
    }

    val targetMethod = if (initialImpl.registerCount > paramRegisterWidth) {
        this
    } else {
        cloneMutable(additionalRegisters = 1).also { cloned ->
            mutableClass.methods.remove(this)
            mutableClass.methods.add(cloned)
        }
    }
    val targetImpl = targetMethod.implementation
        ?: throw PatchException("${targetMethod.definingClass}->${targetMethod.name} has no mutable implementation")

    // v0 is guaranteed to be a local register (< targetImpl.registerCount - paramRegisterWidth),
    // so writing the isTelemetryBlocked() result never clobbers any live parameter register.
    val scratch = 0
    val originalStart = targetImpl.newLabelForIndex(0)
    val isBlocked = ImmutableMethodReference(SETTINGS, "isTelemetryBlocked", emptyList(), "Z")

    targetImpl.addInstruction(
        0,
        BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, isBlocked)
    )
    targetImpl.addInstruction(1, BuilderInstruction11x(Opcode.MOVE_RESULT, scratch))
    targetImpl.addInstruction(2, BuilderInstruction21t(Opcode.IF_EQZ, scratch, originalStart))

    val index = 3

    when (blockedReturn) {
        // 🐉 disable-telemetry-patch-6d9c8d
        BlockedReturn.VOID ->
            targetImpl.addInstruction(index, BuilderInstruction10x(Opcode.RETURN_VOID))

        BlockedReturn.SELF -> {
            if (isStatic) {
                throw PatchException("${targetMethod.definingClass}->${targetMethod.name} is static and cannot return self (p0)")
            }
            val p0 = targetImpl.registerCount - paramRegisterWidth
            targetImpl.addInstruction(index, BuilderInstruction11x(Opcode.RETURN_OBJECT, p0))
        }

        BlockedReturn.NULL_OBJECT -> {
            val helper = ImmutableMethodReference(
                TELEMETRY,
                "nullResult",
                emptyList(),
                "Ljava/lang/Object;"
            )
            var currentIndex = index
            targetImpl.addInstruction(
                currentIndex++,
                BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, helper)
            )
            targetImpl.addInstruction(currentIndex++, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, scratch))

            targetImpl.addInstruction(
                currentIndex++,
                BuilderInstruction21c(Opcode.CHECK_CAST, scratch, ImmutableTypeReference(returnType))
            )
            targetImpl.addInstruction(currentIndex, BuilderInstruction11x(Opcode.RETURN_OBJECT, scratch))
        }
    }

    return targetMethod
}

@Suppress("unused")
val locketDisableTelemetryPatch = bytecodePatch(
    name = "Disable all telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Performance, Sentry, AppsFlyer, " +
        "Amplitude and Locket telemetry. The Locket Extra switch can turn Firebase " +
        "telemetry back on; the third-party SDKs stay off while this patch is applied.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketTelemetryManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {

        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markTelemetryPatchApplied()V")
            addInstruction(2, "invoke-static {p0}, $TELEMETRY->apply(Landroid/content/Context;)V")
        }

        LocketAmplitudeTrackFingerprint.matchSingle().let { match ->
            match.method.prependTelemetryGuard(match.classDef, BlockedReturn.VOID)
        }

        LocketAppsFlyerInitFingerprint.matchSingle().let { match ->
            match.method.prependTelemetryGuard(match.classDef, BlockedReturn.SELF)
        }

        LocketSentryAndroidInitFingerprint.matchSingle().let { match ->
            match.method.prependTelemetryGuard(match.classDef, BlockedReturn.NULL_OBJECT)
        }
    }
}
