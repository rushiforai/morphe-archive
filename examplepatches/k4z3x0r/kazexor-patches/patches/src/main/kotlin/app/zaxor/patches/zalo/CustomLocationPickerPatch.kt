/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LOCATION_PICKER_VIEW = "Lcom/zing/zalo/ui/picker/location/LocationPickerView;"
private const val ZALO_MAP_VIEW = "Lcom/zing/zalo/location/widget/ZaloMapView;"
private const val CUSTOM_LOCATION_PICKER = "Lapp/zaxor/extension/zalo/chat/CustomLocationPicker;"
private const val CUSTOM_LOCATION_BRIDGE = "Lapp/zaxor/extension/zalo/chat/CustomLocationBridge;"
private const val LAT_LNG_TYPE = "Lcom/google/android/gms/maps/model/LatLng;"
private const val CAMERA_POS_TYPE = "Lcom/google/android/gms/maps/model/CameraPosition;"

private object GoogleMapWrapperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("Lcom/google/android/gms/maps/model/MarkerOptions;"),
    filters = listOf(
        string("MarkerOptions must not be null."),
        string("com.google.android.gms.maps.model.internal.IMarkerDelegate"),
    ),
)

private data class ResolvedLocationModel(
    val sendMethodName: String,
    val itemType: String,
    val latFieldName: String,
    val lngFieldName: String,
    val currentItemFieldName: String?,
)

private fun resolveLocationModel(pickerCls: ClassDef): ResolvedLocationModel? {
    for (m in pickerCls.methods) {
        if (m.returnType != "V" || m.parameterTypes.size != 1) continue
        val paramType = m.parameterTypes[0].toString()
        if (!paramType.startsWith("L") || paramType.startsWith("Landroid/") || paramType.startsWith("Ljava/")) continue
        val itemCls = classDefByOrNull(paramType) ?: continue
        val hasSixArgCtor = itemCls.methods.any { ctor ->
            ctor.name == "<init>" &&
                ctor.returnType == "V" &&
                ctor.parameterTypes.map { it.toString() } == listOf(
                    "D", "D",
                    "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"
                )
        }
        if (!hasSixArgCtor) continue
        val doubleFields = itemCls.fields.filter { it.type == "D" && !AccessFlags.STATIC.isSet(it.accessFlags) }
        if (doubleFields.size < 2) continue
        val currentField = pickerCls.fields.firstOrNull {
            it.type == paramType && !AccessFlags.STATIC.isSet(it.accessFlags)
        }?.name
        return ResolvedLocationModel(
            sendMethodName = m.name,
            itemType = paramType,
            latFieldName = doubleFields[1].name,
            lngFieldName = doubleFields[0].name,
            currentItemFieldName = currentField,
        )
    }
    return null
}

private fun findSetAdapterCall(method: MutableMethod): Pair<Int, Int>? {
    val insns = method.implementation?.instructions ?: return null
    for ((idx, insn: Instruction) in insns.withIndex()) {
        if (insn.opcode != Opcode.INVOKE_VIRTUAL) continue
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass == "Landroid/widget/ListView;" &&
            ref.name == "setAdapter" &&
            ref.parameterTypes.size == 1
        ) {
            val reg = (insn as? Instruction35c)?.registerC ?: continue
            return idx to reg
        }
    }
    return null
}

private fun MutableMethod.replaceEntireBody(smali: String) {
    val origCount = implementation!!.instructions.size
    addInstructions(0, smali)
    val addedCount = implementation!!.instructions.size - origCount
    removeInstructions(addedCount, origCount)
}

internal val customLocationPickerPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CUSTOM_LOCATION_PICKER)

        val pickerMutable = mutableClassDefBy(LOCATION_PICKER_VIEW)
        val model = resolveLocationModel(pickerMutable)
            ?: error("CustomLocationPickerPatch: could not resolve Zalo LocationItem model on LocationPickerView")

        // 1. Hook LocationPickerView right after ListView.setAdapter(...) to inject our header row.
        var hookedMethod: MutableMethod? = null
        for (m in pickerMutable.methods) {
            val hit = findSetAdapterCall(m) ?: continue
            val (idx, listReg) = hit
            val already = m.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == CUSTOM_LOCATION_PICKER
            } == true
            if (!already && listReg <= 15) {
                m.addInstructions(
                    idx + 1,
                    """
                    invoke-static {p0, v$listReg}, $CUSTOM_LOCATION_PICKER->attachToPicker(Ljava/lang/Object;Landroid/widget/ListView;)V
                    """.trimIndent(),
                )
                hookedMethod = m
                break
            }
        }
        checkNotNull(hookedMethod) { "CustomLocationPickerPatch: ListView.setAdapter hook site not found" }
        registerHooks(PatchId.CUSTOM_LOCATION_PICKER, hookedMethod)

        // 2. Wire CustomLocationBridge without hardcoded R8 names.
        val bridgeCls = mutableClassDefBy(CUSTOM_LOCATION_BRIDGE)
        bridgeCls.methods.first { it.name == "isDispatchReady" }.replaceEntireBody(
            """
            const/4 v0, 0x1
            return v0
            """.trimIndent(),
        )

        bridgeCls.methods.first { it.name == "dispatchLocation" }.replaceEntireBody(
            """
            instance-of v0, p0, $LOCATION_PICKER_VIEW
            if-eqz v0, :fail
            check-cast p0, $LOCATION_PICKER_VIEW
            new-instance v0, ${model.itemType}
            move-wide v1, p3
            move-wide v3, p1
            const-string v5, "vitrihientai"
            move-object v6, p5
            move-object v7, p6
            const-string v8, ""
            invoke-direct/range {v0 .. v8}, ${model.itemType}-><init>(DDLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            invoke-virtual {p0, v0}, $LOCATION_PICKER_VIEW->${model.sendMethodName}(${model.itemType})V
            const/4 v0, 0x1
            return v0
            :fail
            const/4 v0, 0x0
            return v0
            """.trimIndent(),
        )

        if (model.currentItemFieldName != null) {
            bridgeCls.methods.first { it.name == "readInitialCoordinates" }.replaceEntireBody(
                """
                instance-of v0, p0, $LOCATION_PICKER_VIEW
                if-eqz v0, :fail
                check-cast p0, $LOCATION_PICKER_VIEW
                iget-object v0, p0, $LOCATION_PICKER_VIEW->${model.currentItemFieldName}:${model.itemType}
                if-eqz v0, :fail
                iget-wide v1, v0, ${model.itemType}->${model.latFieldName}:D
                iget-wide v3, v0, ${model.itemType}->${model.lngFieldName}:D
                const/4 v5, 0x0
                aput-wide v1, p1, v5
                const/4 v5, 0x1
                aput-wide v3, p1, v5
                const/4 v0, 0x1
                return v0
                :fail
                const/4 v0, 0x0
                return v0
                """.trimIndent(),
            )
        }

        // 3. Wire ZaloMapView camera bridge when ZaloMapView + GoogleMap wrapper are present.
        val zaloMapCls = classDefByOrNull(ZALO_MAP_VIEW)
        val googleMapCls = GoogleMapWrapperFingerprint.classDefOrNull
        if (zaloMapCls != null && googleMapCls != null) {
            val getGoogleMapMethod = zaloMapCls.methods.firstOrNull {
                it.name == "getGoogleMap" && it.parameterTypes.isEmpty()
            }
            val moveCameraMethod = zaloMapCls.methods.firstOrNull {
                it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == listOf("D", "D", "Z", "Z")
            }
            val getCamPosMethod = googleMapCls.methods.firstOrNull {
                it.returnType == CAMERA_POS_TYPE && it.parameterTypes.isEmpty()
            }

            if (getGoogleMapMethod != null && moveCameraMethod != null && getCamPosMethod != null) {
                bridgeCls.methods.first { it.name == "isMapBridgeReady" }.replaceEntireBody(
                    """
                    const/4 v0, 0x1
                    return v0
                    """.trimIndent(),
                )

                bridgeCls.methods.first { it.name == "createMapView" }.replaceEntireBody(
                    """
                    new-instance v0, $ZALO_MAP_VIEW
                    invoke-direct {v0, p0}, $ZALO_MAP_VIEW-><init>(Landroid/content/Context;)V
                    const/4 v1, 0x0
                    invoke-virtual {v0, v1}, $ZALO_MAP_VIEW->setTrackMyLocation(Z)V
                    invoke-virtual {v0, v1}, $ZALO_MAP_VIEW->setShowMyLocationMarker(Z)V
                    invoke-virtual {v0, v1}, $ZALO_MAP_VIEW->setShowPresetLocationMarker(Z)V
                    const/high16 v1, 0x41800000
                    invoke-virtual {v0, v1}, $ZALO_MAP_VIEW->setDefaultZoomLevel(F)V
                    new-instance v1, $LAT_LNG_TYPE
                    move-wide v2, p1
                    move-wide v4, p3
                    invoke-direct/range {v1 .. v5}, $LAT_LNG_TYPE-><init>(DD)V
                    invoke-virtual {v0, v1}, $ZALO_MAP_VIEW->setPresetLatLng($LAT_LNG_TYPE)V
                    return-object v0
                    """.trimIndent(),
                )

                bridgeCls.methods.first { it.name == "moveMapCamera" }.replaceEntireBody(
                    """
                    instance-of v0, p0, $ZALO_MAP_VIEW
                    if-eqz v0, :fail
                    move-object v0, p0
                    check-cast v0, $ZALO_MAP_VIEW
                    move-wide v1, p1
                    move-wide v3, p3
                    const/4 v5, 0x1
                    const/4 v6, 0x0
                    invoke-virtual/range {v0 .. v6}, $ZALO_MAP_VIEW->${moveCameraMethod.name}(DDZZ)V
                    const/4 v0, 0x1
                    return v0
                    :fail
                    const/4 v0, 0x0
                    return v0
                    """.trimIndent(),
                )

                bridgeCls.methods.first { it.name == "readMapCenter" }.replaceEntireBody(
                    """
                    instance-of v0, p0, $ZALO_MAP_VIEW
                    if-eqz v0, :fail
                    check-cast p0, $ZALO_MAP_VIEW
                    invoke-virtual {p0}, $ZALO_MAP_VIEW->${getGoogleMapMethod.name}()${getGoogleMapMethod.returnType}
                    move-result-object v0
                    if-eqz v0, :fail
                    invoke-virtual {v0}, ${googleMapCls.type}->${getCamPosMethod.name}()$CAMERA_POS_TYPE
                    move-result-object v0
                    if-eqz v0, :fail
                    iget-object v0, v0, $CAMERA_POS_TYPE->target:$LAT_LNG_TYPE
                    if-eqz v0, :fail
                    iget-wide v1, v0, $LAT_LNG_TYPE->latitude:D
                    iget-wide v3, v0, $LAT_LNG_TYPE->longitude:D
                    const/4 v5, 0x0
                    aput-wide v1, p1, v5
                    const/4 v5, 0x1
                    aput-wide v3, p1, v5
                    const/4 v0, 0x1
                    return v0
                    :fail
                    const/4 v0, 0x0
                    return v0
                    """.trimIndent(),
                )
            }
        }

        attachZaxorSettings("attachCustomLocationPicker")
    }
}
