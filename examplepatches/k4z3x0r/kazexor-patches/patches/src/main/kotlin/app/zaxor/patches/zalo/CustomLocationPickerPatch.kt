/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val LOCATION_PICKER_VIEW = "Lcom/zing/zalo/ui/picker/location/LocationPickerView;"
private const val ZALO_MAP_VIEW = "Lcom/zing/zalo/location/widget/ZaloMapView;"
private const val GMS_MAP_VIEW = "Lcom/google/android/gms/maps/MapView;"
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
            latFieldName = doubleFields[0].name,
            lngFieldName = doubleFields[1].name,
            currentItemFieldName = currentField,
        )
    }
    return null
}

private data class ResolvedMapLifecycle(
    val createMethodName: String,
    val createTakesBundle: Boolean,
    val getMapAsyncMethodName: String?,
    val onMapReadyCallbackType: String?,
    val helperFieldName: String?,
    val helperFieldType: String?,
    val deferredHelperType: String?,
    val enqueueMethodName: String?,
    val actionType: String?,
    val delegateFieldName: String?,
    val delegateFieldType: String?,
    val lifecycleDelegateType: String?,
    val hasDirectLifecycle: Boolean,
)

private fun resolveMapViewLifecycle(
    zaloMapCls: ClassDef,
): ResolvedMapLifecycle? {
    val mapViewCls = classDefByOrNull(GMS_MAP_VIEW) ?: return null

    // Find getMapAsync(OnMapReadyCallback)
    val getMapAsyncMethod = mapViewCls.methods.firstOrNull { m ->
        m.returnType == "V" &&
            m.parameterTypes.size == 1 &&
            (m.name == "getMapAsync" || m.implementation?.instructions?.any { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                    ?.contains("getMapAsync()") == true
            } == true)
    }
    val callbackParam = getMapAsyncMethod?.parameterTypes?.firstOrNull()?.toString()
    val validCallback = if (callbackParam != null && zaloMapCls.interfaces.contains(callbackParam)) {
        callbackParam
    } else {
        null
    }

    // Unobfuscated MapView fast-path
    val directOnCreate = mapViewCls.methods.firstOrNull {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/os/Bundle;")
    }
    val hasDirectStart = mapViewCls.methods.any { it.name == "onStart" && it.parameterTypes.isEmpty() }
    val hasDirectResume = mapViewCls.methods.any { it.name == "onResume" && it.parameterTypes.isEmpty() }
    val hasDirectPause = mapViewCls.methods.any { it.name == "onPause" && it.parameterTypes.isEmpty() }
    val hasDirectStop = mapViewCls.methods.any { it.name == "onStop" && it.parameterTypes.isEmpty() }
    val hasDirectDestroy = mapViewCls.methods.any { it.name == "onDestroy" && it.parameterTypes.isEmpty() }
    if (directOnCreate != null && hasDirectStart && hasDirectResume &&
        hasDirectPause && hasDirectStop && hasDirectDestroy
    ) {
        return ResolvedMapLifecycle(
            createMethodName = directOnCreate.name,
            createTakesBundle = true,
            getMapAsyncMethodName = if (validCallback != null) getMapAsyncMethod?.name else null,
            onMapReadyCallbackType = validCallback,
            helperFieldName = null,
            helperFieldType = null,
            deferredHelperType = null,
            enqueueMethodName = null,
            actionType = null,
            delegateFieldName = null,
            delegateFieldType = null,
            lifecycleDelegateType = null,
            hasDirectLifecycle = true,
        )
    }

    // R8-obfuscated MapView: resolve onCreate() via StrictMode.permitAll(), then extract DeferredLifecycleHelper
    val obfCreate = mapViewCls.methods.firstOrNull { m ->
        m.returnType == "V" && m.parameterTypes.isEmpty() &&
            m.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroid/os/StrictMode\$ThreadPolicy\$Builder;" &&
                    ref.name == "permitAll"
            } == true
    } ?: return null

    val insns = obfCreate.implementation?.instructions?.toList() ?: return null
    val helperField = insns.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
        if (ref.definingClass == GMS_MAP_VIEW) ref else null
    } ?: return null

    val actionType = insns.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.NEW_INSTANCE) return@firstNotNullOfOrNull null
        val ref = (insn as? ReferenceInstruction)?.reference as? TypeReference ?: return@firstNotNullOfOrNull null
        if (ref.type.startsWith("Landroid/")) null else ref.type
    } ?: return null

    val actionCtor = insns.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.INVOKE_DIRECT) return@firstNotNullOfOrNull null
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
        if (ref.definingClass == actionType && ref.name == "<init>" &&
            ref.parameterTypes.size == 2 && ref.parameterTypes[1].toString() == "I"
        ) {
            ref
        } else {
            null
        }
    } ?: return null
    val deferredHelperType = actionCtor.parameterTypes[0].toString()

    val enqueueMethod = insns.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
        if (ref.definingClass == deferredHelperType &&
            ref.returnType == "V" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == actionType
        ) {
            ref
        } else {
            null
        }
    } ?: return null

    var delegateField: FieldReference? = null
    var lifecycleDelegateType: String? = null
    for (i in 0 until insns.size - 1) {
        val cur = insns[i]
        val next = insns[i + 1]
        if (cur.opcode == Opcode.IGET_OBJECT && next.opcode == Opcode.CHECK_CAST) {
            val fRef = (cur as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            val tRef = (next as? ReferenceInstruction)?.reference as? TypeReference ?: continue
            if (fRef.definingClass == deferredHelperType) {
                val ifaceCls = classDefByOrNull(tRef.type) ?: continue
                val hasPauseStopDestroy = ifaceCls.methods.any { it.name == "onPause" && it.parameterTypes.isEmpty() } &&
                    ifaceCls.methods.any { it.name == "onStop" && it.parameterTypes.isEmpty() } &&
                    ifaceCls.methods.any { it.name == "onDestroy" && it.parameterTypes.isEmpty() }
                if (hasPauseStopDestroy) {
                    delegateField = fRef
                    lifecycleDelegateType = tRef.type
                    break
                }
            }
        }
    }

    return ResolvedMapLifecycle(
        createMethodName = obfCreate.name,
        createTakesBundle = false,
        getMapAsyncMethodName = if (validCallback != null) getMapAsyncMethod?.name else null,
        onMapReadyCallbackType = validCallback,
        helperFieldName = helperField.name,
        helperFieldType = helperField.type,
        deferredHelperType = deferredHelperType,
        enqueueMethodName = enqueueMethod.name,
        actionType = actionType,
        delegateFieldName = delegateField?.name,
        delegateFieldType = delegateField?.type,
        lifecycleDelegateType = lifecycleDelegateType,
        hasDirectLifecycle = false,
    )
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
        bridgeCls.methods.first { it.name == "isDispatchReady" }.addInstructions(
            0,
            """
            const/4 v0, 0x1
            return v0
            """.trimIndent(),
        )

        bridgeCls.methods.first { it.name == "dispatchLocation" }.addInstructions(
            0,
            """
            instance-of v0, p0, $LOCATION_PICKER_VIEW
            if-eqz v0, :fail
            check-cast p0, $LOCATION_PICKER_VIEW
            new-instance v0, ${model.itemType}
            # Ln9f.<init>(DD, id, title, "", address) takes (longitude, latitude) in Zalo 26.12.x!
            move-wide v1, p3
            move-wide v3, p1
            # Keep picker in p4 (upper half of longitude already copied to v2) before writing v5..v8.
            move-object p4, p0
            const-string v5, ""
            move-object v6, p5
            const-string v7, ""
            move-object v8, p6
            invoke-direct/range {v0 .. v8}, ${model.itemType}-><init>(DDLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            invoke-virtual {p4, v0}, $LOCATION_PICKER_VIEW->${model.sendMethodName}(${model.itemType})V
            const/4 v0, 0x1
            return v0
            :fail
            const/4 v0, 0x0
            return v0
            """.trimIndent(),
        )

        if (model.currentItemFieldName != null) {
            bridgeCls.methods.first { it.name == "readInitialCoordinates" }.addInstructions(
                0,
                """
                instance-of v0, p0, $LOCATION_PICKER_VIEW
                if-eqz v0, :fail
                check-cast p0, $LOCATION_PICKER_VIEW
                iget-object v0, p0, $LOCATION_PICKER_VIEW->${model.currentItemFieldName}:${model.itemType}
                if-eqz v0, :fail
                # doubleFields[0] (f) is longitude, doubleFields[1] (g) is latitude in Ln9f.
                iget-wide v1, v0, ${model.itemType}->${model.lngFieldName}:D
                iget-wide v3, v0, ${model.itemType}->${model.latFieldName}:D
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
            val camPosCls = classDefByOrNull(CAMERA_POS_TYPE)
            val latLngCls = classDefByOrNull(LAT_LNG_TYPE)
            val camTargetField = camPosCls?.fields?.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == LAT_LNG_TYPE
            }?.name ?: "target"
            val latLngDoubleFields = latLngCls?.fields?.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "D"
            } ?: emptyList()
            val latFieldName = latLngDoubleFields.getOrNull(0)?.name ?: "latitude"
            val lngFieldName = latLngDoubleFields.getOrNull(1)?.name ?: "longitude"

            if (getGoogleMapMethod != null && moveCameraMethod != null && getCamPosMethod != null) {
                bridgeCls.methods.first { it.name == "isMapBridgeReady" }.addInstructions(
                    0,
                    """
                    const/4 v0, 0x1
                    return v0
                    """.trimIndent(),
                )

                bridgeCls.methods.first { it.name == "createMapView" }.addInstructions(
                    0,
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

                bridgeCls.methods.first { it.name == "moveMapCamera" }.addInstructions(
                    0,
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

                bridgeCls.methods.first { it.name == "readMapCenter" }.addInstructions(
                    0,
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
                    iget-object v0, v0, $CAMERA_POS_TYPE->$camTargetField:$LAT_LNG_TYPE
                    if-eqz v0, :fail
                    iget-wide v1, v0, $LAT_LNG_TYPE->$latFieldName:D
                    iget-wide v3, v0, $LAT_LNG_TYPE->$lngFieldName:D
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

                val lifecycle = resolveMapViewLifecycle(zaloMapCls)
                if (lifecycle != null) {
                    val createInsn = if (lifecycle.createTakesBundle) {
                        "invoke-virtual {p0, p2}, $GMS_MAP_VIEW->${lifecycle.createMethodName}(Landroid/os/Bundle;)V"
                    } else {
                        "invoke-virtual {p0}, $GMS_MAP_VIEW->${lifecycle.createMethodName}()V"
                    }
                    val getMapAsyncInsn = if (lifecycle.getMapAsyncMethodName != null && lifecycle.onMapReadyCallbackType != null) {
                        "invoke-virtual {p0, p0}, $GMS_MAP_VIEW->${lifecycle.getMapAsyncMethodName}(${lifecycle.onMapReadyCallbackType})V"
                    } else {
                        ""
                    }

                    val lifecycleBody = if (lifecycle.hasDirectLifecycle) {
                        """
                        instance-of v0, p0, $ZALO_MAP_VIEW
                        if-eqz v0, :done
                        check-cast p0, $ZALO_MAP_VIEW
                        const/4 v0, 0x0
                        if-ne p1, v0, :check_start
                        $createInsn
                        $getMapAsyncInsn
                        return-void
                        :check_start
                        const/4 v0, 0x1
                        if-ne p1, v0, :check_resume
                        invoke-virtual {p0}, $GMS_MAP_VIEW->onStart()V
                        return-void
                        :check_resume
                        const/4 v0, 0x2
                        if-ne p1, v0, :check_pause
                        invoke-virtual {p0}, $GMS_MAP_VIEW->onResume()V
                        return-void
                        :check_pause
                        const/4 v0, 0x3
                        if-ne p1, v0, :check_stop
                        invoke-virtual {p0}, $GMS_MAP_VIEW->onPause()V
                        return-void
                        :check_stop
                        const/4 v0, 0x4
                        if-ne p1, v0, :check_destroy
                        invoke-virtual {p0}, $GMS_MAP_VIEW->onStop()V
                        return-void
                        :check_destroy
                        const/4 v0, 0x5
                        if-ne p1, v0, :done
                        invoke-virtual {p0}, $GMS_MAP_VIEW->onDestroy()V
                        :done
                        return-void
                        """.trimIndent()
                    } else {
                        val helperField = "${GMS_MAP_VIEW}->${lifecycle.helperFieldName}:${lifecycle.helperFieldType}"
                        val deferredType = lifecycle.deferredHelperType!!
                        val actionType = lifecycle.actionType!!
                        val enqueueMethod = lifecycle.enqueueMethodName!!
                        val teardownSmali = if (lifecycle.delegateFieldName != null &&
                            lifecycle.delegateFieldType != null &&
                            lifecycle.lifecycleDelegateType != null
                        ) {
                            val delField = "$deferredType->${lifecycle.delegateFieldName}:${lifecycle.delegateFieldType}"
                            val delType = lifecycle.lifecycleDelegateType
                            """
                            :check_pause
                            const/4 v0, 0x3
                            if-ne p1, v0, :check_stop
                            iget-object v0, p0, $helperField
                            if-eqz v0, :done
                            iget-object v0, v0, $delField
                            if-eqz v0, :done
                            check-cast v0, $delType
                            invoke-interface {v0}, $delType->onPause()V
                            return-void
                            :check_stop
                            const/4 v0, 0x4
                            if-ne p1, v0, :check_destroy
                            iget-object v0, p0, $helperField
                            if-eqz v0, :done
                            iget-object v0, v0, $delField
                            if-eqz v0, :done
                            check-cast v0, $delType
                            invoke-interface {v0}, $delType->onStop()V
                            return-void
                            :check_destroy
                            const/4 v0, 0x5
                            if-ne p1, v0, :done
                            iget-object v0, p0, $helperField
                            if-eqz v0, :done
                            iget-object v0, v0, $delField
                            if-eqz v0, :done
                            check-cast v0, $delType
                            invoke-interface {v0}, $delType->onDestroy()V
                            """.trimIndent()
                        } else {
                            ""
                        }

                        """
                        instance-of v0, p0, $ZALO_MAP_VIEW
                        if-eqz v0, :done
                        check-cast p0, $ZALO_MAP_VIEW
                        const/4 v0, 0x0
                        if-ne p1, v0, :check_start
                        $createInsn
                        $getMapAsyncInsn
                        return-void
                        :check_start
                        const/4 v0, 0x1
                        if-ne p1, v0, :check_resume
                        iget-object v0, p0, $helperField
                        if-eqz v0, :done
                        new-instance v1, $actionType
                        const/4 v2, 0x1
                        invoke-direct {v1, v0, v2}, $actionType-><init>(${deferredType}I)V
                        invoke-virtual {v0, v1}, $deferredType->$enqueueMethod($actionType)V
                        return-void
                        :check_resume
                        const/4 v0, 0x2
                        if-ne p1, v0, :check_pause
                        iget-object v0, p0, $helperField
                        if-eqz v0, :done
                        new-instance v1, $actionType
                        const/4 v2, 0x2
                        invoke-direct {v1, v0, v2}, $actionType-><init>(${deferredType}I)V
                        invoke-virtual {v0, v1}, $deferredType->$enqueueMethod($actionType)V
                        return-void
                        $teardownSmali
                        :done
                        return-void
                        """.trimIndent()
                    }
                    bridgeCls.methods.first { it.name == "dispatchMapLifecycle" }.addInstructions(0, lifecycleBody)
                }
            }
        }

        attachZaxorSettings("attachCustomLocationPicker")
    }
}
