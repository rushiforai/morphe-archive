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

        check(MapsDynamiteLoaderFingerprint.matchAll(1..1).size == 1)
        check(EmbeddedMapAddMarkerFingerprint.matchAll(1..1).size == 1)
        check(EmbeddedMapCtorFingerprint.matchAll(1..1).size == 1)
        check(EmbeddedMapMyLocationFingerprint.matchAll(1..1).size == 1)

        bindMicroGMapsContainer(MapsDynamiteLoaderFingerprint.method)
        attachLocationSourceBridge(EmbeddedMapCtorFingerprint.method)
        guardMyLocationRuntimeFault(EmbeddedMapMyLocationFingerprint.method)

        registerTouched(PatchId.GOOGLE_MAPS_VIA_MICROG, EmbeddedMapMyLocationFingerprint.method)
        registerHooks(
            PatchId.GOOGLE_MAPS_VIA_MICROG,
            MapsDynamiteLoaderFingerprint.method,
            EmbeddedMapCtorFingerprint.method,
        )
        attachZaxorSettings("attachGoogleMapsMicroG")
    }
}

private fun bindMicroGMapsContainer(loaderMethod: MutableMethod) {
    val insns = loaderMethod.implementation!!.instructions
    val entryInsn = insns.first()
    val cacheFieldRef = (entryInsn as? ReferenceInstruction)?.reference as? FieldReference
    check(
        entryInsn.opcode == Opcode.SGET_OBJECT &&
            cacheFieldRef != null &&
            cacheFieldRef.definingClass == loaderMethod.definingClass &&
            cacheFieldRef.type == "Landroid/content/Context;",
    ) { "Maps Dynamite loader does not begin with static Context cache read" }

    val reg = (entryInsn as OneRegisterInstruction).registerA
    check(reg < 16) { "Maps Dynamite cache register v$reg exceeds 4-bit encoding" }

    val errIndex = insns.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == MAPS_CONTAINER_ERR
    }
    val cacheStores = insns.withIndex().filter { (_, insn) ->
        if (insn.opcode != Opcode.SPUT_OBJECT) return@filter false
        val ref = (insn as ReferenceInstruction).reference as? FieldReference ?: return@filter false
        ref.definingClass == cacheFieldRef.definingClass && ref.name == cacheFieldRef.name && ref.type == cacheFieldRef.type
    }
    check(cacheStores.size == 1 && cacheStores.single().index < errIndex) {
        "Unexpected static Context cache writes in Maps loader"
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
        ExternalLabel("kazexor_stock_maps_loader", entryInsn),
    )
}

private fun attachLocationSourceBridge(mapCtor: MutableMethod) {
    val owner = classDefBy(mapCtor.definingClass)
    check(owner.methods.count { it.name == "<init>" } == 1) { "Embedded GoogleMap wrapper has multiple constructors" }
    val delegateDesc = mapCtor.parameterTypes.single().toString()
    check(implementsBinderInterface(delegateDesc)) { "GoogleMap delegate $delegateDesc is not an IInterface" }

    val impl = mapCtor.implementation!!
    check(impl.tryBlocks.isEmpty()) { "Embedded GoogleMap constructor has unexpected try blocks" }
    val fieldWrite = impl.instructions.filter { it.opcode == Opcode.IPUT_OBJECT }.singleOrNull() as? TwoRegisterInstruction
    val fieldRef = (fieldWrite as? ReferenceInstruction)?.reference as? FieldReference
    val delegateParamReg = impl.registerCount - 1
    check(
        fieldWrite != null &&
            fieldRef != null &&
            fieldRef.definingClass == owner.type &&
            fieldRef.type == delegateDesc &&
            fieldWrite.registerA == delegateParamReg,
    ) { "GoogleMap constructor does not assign its delegate parameter" }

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
    val impl = myLocMethod.implementation!!
    val blocks = impl.tryBlocks
    check(blocks.size == 1 && blocks.single().exceptionHandler.exceptionType == "Landroid/os/RemoteException;") {
        "GoogleMap.getMyLocation does not have expected single RemoteException try block"
    }
    check(impl.registerCount >= 1) { "GoogleMap.getMyLocation lacks register v0" }
    val remoteTry = blocks.single()
    val catchIndex = impl.instructions.size
    myLocMethod.addInstructions(catchIndex, "const/4 v0, 0x0\nreturn-object v0")
    impl.addCatch(
        "Ljava/lang/RuntimeException;",
        remoteTry.start,
        remoteTry.end,
        impl.newLabelForIndex(catchIndex),
    )
}
