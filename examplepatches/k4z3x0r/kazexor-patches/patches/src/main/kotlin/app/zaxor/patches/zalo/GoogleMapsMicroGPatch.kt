/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MAPS_CONTAINER_ERR = "Unable to load maps module, maps container context is null"

private object MapsDynamiteLoaderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/content/Context;",
    parameters = listOf("Landroid/content/Context;", "L"),
    filters = listOf(
        string("com.google.android.gms.maps_legacy_dynamite"),
        string("com.google.android.gms.maps_core_dynamite"),
        string("com.google.android.gms.maps_dynamite"),
        string(MAPS_CONTAINER_ERR),
    ),
)

private object EmbeddedMapAddMarkerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("Lcom/google/android/gms/maps/model/MarkerOptions;"),
    filters = listOf(
        instanceOf("Lcom/google/android/gms/maps/model/AdvancedMarkerOptions;"),
        string("MarkerOptions must not be null."),
        string("com.google.android.gms.maps.model.internal.IMarkerDelegate"),
    ),
)

private object EmbeddedMapCtorFingerprint : Fingerprint(
    classFingerprint = EmbeddedMapAddMarkerFingerprint,
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(opcode(Opcode.IPUT_OBJECT)),
)

private object EmbeddedMapMyLocationFingerprint : Fingerprint(
    classFingerprint = EmbeddedMapAddMarkerFingerprint,
    name = null,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/location/Location;",
    parameters = listOf(),
    filters = listOf(
        literal(0x17),
        fieldAccess(definingClass = "Landroid/location/Location;", name = "CREATOR"),
    ),
)

internal val googleMapsMicroGPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, driveMicroGManifest)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.GOOGLE_MAPS_VIA_MICROG)

        val loaderMethod = MapsDynamiteLoaderFingerprint.methodOrNull
        val mapCtor = EmbeddedMapCtorFingerprint.methodOrNull
        val myLocMethod = EmbeddedMapMyLocationFingerprint.methodOrNull

        if (loaderMethod != null) {
            bindMicroGMapsContainer(loaderMethod)
        }
        if (mapCtor != null) {
            attachLocationSourceBridge(mapCtor)
        }
        if (myLocMethod != null) {
            guardMyLocationRuntimeFault(myLocMethod)
            registerTouched(PatchId.GOOGLE_MAPS_VIA_MICROG, myLocMethod)
        }

        val hooked = listOfNotNull(loaderMethod, mapCtor).toTypedArray()
        if (hooked.isNotEmpty()) {
            registerHooks(PatchId.GOOGLE_MAPS_VIA_MICROG, *hooked)
        }
        attachZaxorSettings("attachGoogleMapsMicroG")
    }
}

private fun bindMicroGMapsContainer(loaderMethod: MutableMethod) {
    val impl = loaderMethod.implementation ?: return
    val insns = impl.instructions
    if (insns.any {
            val ref = (it as? ReferenceInstruction)?.reference
            ref != null && ref.toString().contains(MAPS_MICROG)
        }
    ) {
        return
    }
    val entryInsn = insns.firstOrNull { insn ->
        if (insn.opcode != Opcode.SGET_OBJECT) return@firstOrNull false
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstOrNull false
        ref.definingClass == loaderMethod.definingClass && ref.type == "Landroid/content/Context;"
    } ?: return
    val cacheFieldRef = (entryInsn as ReferenceInstruction).reference as FieldReference

    val reg = (entryInsn as? OneRegisterInstruction)?.registerA ?: return
    if (reg >= 16) return

    val errIndex = insns.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == MAPS_CONTAINER_ERR
    }
    val cacheStores = insns.withIndex().filter { (_, insn) ->
        if (insn.opcode != Opcode.SPUT_OBJECT) return@filter false
        val ref = (insn as ReferenceInstruction).reference as? FieldReference ?: return@filter false
        ref.definingClass == cacheFieldRef.definingClass && ref.name == cacheFieldRef.name && ref.type == cacheFieldRef.type
    }
    if (cacheStores.isEmpty() || (errIndex >= 0 && cacheStores.first().index >= errIndex)) {
        return
    }

    val fieldSpec = "${cacheFieldRef.definingClass}->${cacheFieldRef.name}:${cacheFieldRef.type}"
    loaderMethod.addInstructionsWithLabels(
        0,
        """
            sget-object v$reg, $fieldSpec
            if-nez v$reg, :kazexor_stock_maps_loader
            invoke-static/range { p0 .. p0 }, $MAPS_MICROG->getMapsContext(Landroid/content/Context;)Landroid/content/Context;
            move-result-object v$reg
            if-eqz v$reg, :kazexor_stock_maps_loader
            sput-object v$reg, $fieldSpec
            return-object v$reg
        """.trimIndent(),
        ExternalLabel("kazexor_stock_maps_loader", insns.first()),
    )
}

private fun attachLocationSourceBridge(mapCtor: MutableMethod) {
    val owner = classDefByOrNull(mapCtor.definingClass) ?: return
    if (mapCtor.parameterTypes.size != 1) return
    val delegateDesc = mapCtor.parameterTypes.single().toString()
    if (!implementsBinderInterface(delegateDesc)) return

    val impl = mapCtor.implementation ?: return
    if (impl.instructions.any {
            val ref = (it as? ReferenceInstruction)?.reference
            ref != null && ref.toString().contains(MAPS_LOCATION_SOURCE)
        }
    ) {
        return
    }
    val delegateParamReg = impl.registerCount - 1
    val fieldWrite = impl.instructions.filter { it.opcode == Opcode.IPUT_OBJECT }.firstOrNull { insn ->
        val two = insn as? TwoRegisterInstruction ?: return@firstOrNull false
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstOrNull false
        ref.definingClass == owner.type && ref.type == delegateDesc && two.registerA == delegateParamReg
    }
    if (fieldWrite == null) return

    insertSafeReturnVoidHook(
        mapCtor,
        "invoke-static/range { p1 .. p1 }, $MAPS_LOCATION_SOURCE->install(Ljava/lang/Object;)V",
        "Zalo/GoogleMapCtor",
        1,
    )
}

private fun implementsBinderInterface(typeDesc: String): Boolean {
    var cursor: String? = typeDesc
    var hops = 0
    while (cursor != null && cursor != "Ljava/lang/Object;" && hops++ < 16) {
        val def = classDefByOrNull(cursor) ?: return false
        if ("Landroid/os/IInterface;" in def.interfaces) return true
        cursor = def.superclass
    }
    return false
}

private fun guardMyLocationRuntimeFault(myLocMethod: MutableMethod) {
    val impl = myLocMethod.implementation ?: return
    val blocks = impl.tryBlocks
    if (blocks.any { it.exceptionHandler.exceptionType == "Ljava/lang/RuntimeException;" }) {
        return
    }
    val remoteTry = blocks.firstOrNull {
        it.exceptionHandler.exceptionType == "Landroid/os/RemoteException;"
    } ?: return
    if (impl.registerCount < 1) return
    val catchIndex = impl.instructions.size
    myLocMethod.addInstructions(catchIndex, "const/4 v0, 0x0\nreturn-object v0")
    impl.addCatch(
        "Ljava/lang/RuntimeException;",
        remoteTry.start,
        remoteTry.end,
        impl.newLabelForIndex(catchIndex),
    )
}
