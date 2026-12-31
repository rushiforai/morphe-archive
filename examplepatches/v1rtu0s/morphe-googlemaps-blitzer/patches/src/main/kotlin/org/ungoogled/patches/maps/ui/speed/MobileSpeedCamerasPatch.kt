package org.ungoogled.patches.maps.ui.speed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.ungoogled.patches.maps.saved.mapMarkersPatch
import org.ungoogled.patches.maps.ui.activityContextHookPatch
import org.ungoogled.patches.maps.ui.mapsId
import org.ungoogled.patches.maps.ui.markPatched
import org.ungoogled.patches.maps.ui.navzoom.navigationCameraHookPatch
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import org.ungoogled.patches.shared.addInstructionsAtLabel
import org.w3c.dom.Element

private const val MOBILE_CAMERAS = "Lorg/ungoogled/ui/MobileSpeedCameras;"
private const val BLITZER_CAR_OVERLAY = "Lorg/ungoogled/ui/BlitzerCarOverlay;"

private val HEART_ICON get() = mapsId(ResourceType.DRAWABLE, "ic_qu_placelist_heart")
private val SUITCASE_ICON get() = mapsId(ResourceType.DRAWABLE, "ic_suitcase")

private fun smaliTypeToDotName(desc: String): String =
    if (desc.startsWith("L") && desc.endsWith(";")) desc.substring(1, desc.length - 1).replace('/', '.') else ""

private fun MutableMethod.parameterRegister(index: Int): Int {
    val receiver = if (AccessFlags.STATIC.isSet(accessFlags)) emptyList() else listOf(1)
    val sizes = receiver + parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    return implementation!!.registerCount - sizes.sum() + sizes.take(index).sum()
}

private fun isInstancePutOpcode(op: Opcode): Boolean =
    op == Opcode.IPUT ||
        op == Opcode.IPUT_OBJECT ||
        op == Opcode.IPUT_BOOLEAN ||
        op == Opcode.IPUT_BYTE ||
        op == Opcode.IPUT_CHAR ||
        op == Opcode.IPUT_SHORT ||
        op == Opcode.IPUT_WIDE

/**
 * Hooks constructors of [cls] AFTER the last field assignment (`iput*` to [cls.type]) so all
 * instance fields are initialized when [callbackMethod] runs, falling back to right after `super.<init>()`.
 */
private fun hookConstructorsAfterInit(
    cls: MutableClass,
    callbackMethod: String,
    targetClass: String = MOBILE_CAMERAS,
): Int {
    val superType = cls.superclass ?: "Ljava/lang/Object;"
    var hooked = 0
    for (ctor in cls.methods.filter { it.name == "<init>" && it.implementation != null }) {
        val insns = ctor.implementation!!.instructions.toList()
        val superIdx = insns.indexOfFirst { insn ->
            (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == superType && it.name == "<init>"
                } == true
        }
        if (superIdx < 0) continue

        var lastIputIdx = -1
        var lastIputThisReg = -1
        for (i in insns.indices) {
            val insn = insns[i]
            if (!isInstancePutOpcode(insn.opcode)) continue
            val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (fRef.definingClass == cls.type && insn is TwoRegisterInstruction) {
                lastIputIdx = i
                lastIputThisReg = insn.registerB
            }
        }

        val insertIdx = if (lastIputIdx > superIdx) lastIputIdx + 1 else superIdx + 1
        val thisReg = if (lastIputIdx > superIdx && lastIputThisReg >= 0) lastIputThisReg else ctor.parameterRegister(0)
        ctor.addInstruction(
            insertIdx,
            "invoke-static/range { v$thisReg .. v$thisReg }, $targetClass->$callbackMethod(Ljava/lang/Object;)V",
        )
        hooked++
    }
    return hooked
}

/**
 * Zero-extra-register return hook using `invoke-static/range` + `addInstructionsAtLabel`.
 */
private fun hookReturnValue(
    method: MutableMethod,
    entryCallback: String?,
    entryParamIndex: Int = 0,
    returnCallback: String,
    returnDescriptor: String = "Ljava/lang/String;",
) {
    val impl = method.implementation ?: return
    val insns = impl.instructions.toList()
    val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
    if (retIndices.isEmpty()) return

    for (retIdx in retIndices.asReversed()) {
        val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
        method.addInstructionsAtLabel(
            retIdx,
            """
                invoke-static/range { v$retReg .. v$retReg }, $MOBILE_CAMERAS->$returnCallback($returnDescriptor)$returnDescriptor
                move-result-object v$retReg
            """,
        )
    }

    if (entryCallback != null) {
        val reg = method.parameterRegister(entryParamIndex)
        method.addInstruction(
            0,
            "invoke-static/range { v$reg .. v$reg }, $MOBILE_CAMERAS->$entryCallback(Ljava/lang/Object;)V",
        )
    }
}

private object NavCameraUpdateFingerprint : Fingerprint(
    returnType = "Lj\$/util/Optional;",
    filters = listOf(string("NavigationCameraControllerImpl.updateSharedCameraMode")),
)

private fun MethodReference.isSharedCameraRetarget() =
    returnType == "Lj\$/util/Optional;" && parameterTypes.size == 3 && parameterTypes.last() == "Z"

private object LatLngToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("lat/lng: (")),
)

private object LatLngBoundsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("southwest"), string("northeast")),
)

private object SaveButtonIconFingerprint : Fingerprint(
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        literal({ SUITCASE_ICON.toLong() }),
        literal({ HEART_ICON.toLong() }),
    ),
)

private object PlaceSummaryFingerprint : Fingerprint(
    filters = listOf(string("PlacemarkPlaceSummaryViewModel")),
)

private val mobileSpeedCamerasManifestPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        document("AndroidManifest.xml").use { dom ->
            val manifest = dom.documentElement
            val existingPerms = hashSetOf<String>()
            val permNodes = manifest.getElementsByTagName("uses-permission")
            for (i in 0 until permNodes.length) {
                val el = permNodes.item(i) as? Element ?: continue
                val perm = el.getAttribute("android:name")
                if (perm.isNotEmpty()) existingPerms.add(perm)
            }
            for (neededPerm in listOf(
                "android.permission.WAKE_LOCK",
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_LOCATION",
                "android.permission.POST_NOTIFICATIONS",
            )) {
                if (neededPerm !in existingPerms) {
                    val permEl = dom.createElement("uses-permission")
                    permEl.setAttribute("android:name", neededPerm)
                    manifest.appendChild(permEl)
                }
            }

            val appEl = manifest.getElementsByTagName("application").item(0) as? Element ?: return@use
            val services = appEl.getElementsByTagName("service")
            var hasWatcherService = false
            for (i in 0 until services.length) {
                val el = services.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "org.ungoogled.ui.MobileWatcherService") {
                    hasWatcherService = true
                    break
                }
            }
            if (!hasWatcherService) {
                val svcEl = dom.createElement("service")
                svcEl.setAttribute("android:name", "org.ungoogled.ui.MobileWatcherService")
                svcEl.setAttribute("android:exported", "false")
                svcEl.setAttribute("android:foregroundServiceType", "location")
                appEl.appendChild(svcEl)
            }

            // Ensure Android Auto notification capability is declared so MessagingStyle trap cards surface on head units.
            var carDescRes: String? = null
            val metaNodes = appEl.getElementsByTagName("meta-data")
            for (i in 0 until metaNodes.length) {
                val el = metaNodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "com.google.android.gms.car.application") {
                    carDescRes = el.getAttribute("android:resource")
                    break
                }
            }
            if (carDescRes == null) {
                val descFile = get("res/xml/ua_automotive_app_desc.xml")
                descFile.parentFile?.mkdirs()
                descFile.writeText(
                    """<?xml version="1.0" encoding="utf-8"?>
<automotiveApp>
    <uses name="notification" />
</automotiveApp>
"""
                )
                val metaEl = dom.createElement("meta-data")
                metaEl.setAttribute("android:name", "com.google.android.gms.car.application")
                metaEl.setAttribute("android:resource", "@xml/ua_automotive_app_desc")
                appEl.appendChild(metaEl)
            } else if (carDescRes.startsWith("@xml/")) {
                val xmlPath = "res/xml/${carDescRes.removePrefix("@xml/")}.xml"
                val xmlFile = get(xmlPath)
                if (xmlFile.isFile) {
                    runCatching {
                        document(xmlPath).use { carDom ->
                            val root = carDom.documentElement ?: return@use
                            val usesNodes = root.getElementsByTagName("uses")
                            var hasNotif = false
                            for (i in 0 until usesNodes.length) {
                                val u = usesNodes.item(i) as? Element ?: continue
                                if (u.getAttribute("name") == "notification") {
                                    hasNotif = true
                                    break
                                }
                            }
                            if (!hasNotif) {
                                val uEl = carDom.createElement("uses")
                                uEl.setAttribute("name", "notification")
                                root.appendChild(uEl)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val mobileSpeedCamerasPatch = bytecodePatch(
    name = "(Blitzer.de) Live Speed Cameras & Smart Alerts",
    description = "Turns Google Maps into a live Blitzer.de speed-trap & hazard detector — no separate app or floating widgets needed. " +
        "Displays real-time mobile speed traps, enforcement trailers, fixed cameras, and traffic alerts directly on the map at all times: " +
        "while browsing, comparing routes in Directions preview, and throughout Turn-by-Turn Navigation (on-route traps highlighted, off-route traps subtly softened). " +
        "Includes route-locked approach warnings with voice/chime alerts, a live distance rail & top HUD, tap-to-inspect Place Sheet trap details & confirmations, " +
        "and road-matched background Watcher Mode with automatic screen-on wakeup and OLED Power Saving support.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    dependsOn(
        sharedExtensionPatch,
        activityContextHookPatch,
        navigationCameraHookPatch,
        wazeFeaturesRowPatch,
        mapMarkersPatch,
        navigationMuteHookPatch,
        steerHookPatch,
        mobileSpeedCamerasManifestPatch,
    )

    execute {
        markPatched("mobileSpeedCamerasPatched")

        // 0. Dynamically resolve LatLng, LatLngBounds, CameraPosition, and BoundsConverter classes
        //    so every Maps version works with zero hardcoded obfuscated type names.
        val latLngType = LatLngToStringFingerprint.method.definingClass
        val latLngClass = classDefByOrNull(latLngType)
        val latLngDoubleFields = latLngClass?.fields
            ?.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "D" }
            ?.map { it.name }
            .orEmpty()
        val llLatField = latLngDoubleFields.getOrNull(0) ?: "a"
        val llLngField = latLngDoubleFields.getOrNull(1) ?: "b"

        var boundsType = LatLngBoundsToStringFingerprint.methodOrNull?.definingClass ?: ""
        if (boundsType.isEmpty()) {
            classDefForEach { cd ->
                if (boundsType.isNotEmpty()) return@classDefForEach
                val llFields = cd.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == latLngType }
                if (llFields < 2) return@classDefForEach
                val hasSwNe = cd.methods.any { m ->
                    m.name == "toString" &&
                        m.implementation?.instructions?.any { insn ->
                            insn.opcode == Opcode.CONST_STRING &&
                                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                                    ?.contains("southwest", ignoreCase = true) == true
                        } == true
                }
                if (hasSwNe) boundsType = cd.type
            }
        }
        val boundsClass = if (boundsType.isNotEmpty()) classDefByOrNull(boundsType) else null
        var boundsSwField = "a"
        var boundsNeField = "b"
        if (boundsClass != null) {
            val llFields = boundsClass.fields
                .filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == latLngType }
                .map { it.name }
            if (llFields.size >= 2) {
                boundsSwField = llFields[0]
                boundsNeField = llFields[1]
            }
            val toStr = boundsClass.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.name == "toString" && it.implementation != null
            }
            if (toStr != null) {
                val insns = toStr.implementation!!.instructions.toList()
                fun resolveBoundsFieldNear(label: String): String? {
                    for (idx in insns.indices) {
                        val s = ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                        if (!s.contains(label, ignoreCase = true)) continue
                        for (off in 1..8) {
                            val k = idx + off
                            if (k >= insns.size) break
                            val fRef = (insns[k] as? ReferenceInstruction)?.reference as? FieldReference
                            if (fRef != null && fRef.definingClass == boundsType && fRef.type == latLngType) {
                                return fRef.name
                            }
                        }
                    }
                    return null
                }
                resolveBoundsFieldNear("southwest")?.let { boundsSwField = it }
                resolveBoundsFieldNear("northeast")?.let { boundsNeField = it }
            }
        }

        var camPosType = ""
        classDefForEach { cd ->
            if (camPosType.isNotEmpty()) return@classDefForEach
            val floatCount = cd.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "F" }
            if (floatCount < 3) return@classDefForEach
            val toStr = cd.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "toString" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "Ljava/lang/String;" &&
                    it.implementation != null
            } ?: return@classDefForEach
            val strings = toStr.implementation!!.instructions
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.lowercase() }
            if (strings.any { "target" in it } && strings.any { "zoom" in it } &&
                (strings.any { "tilt" in it } || strings.any { "bearing" in it })
            ) {
                camPosType = cd.type
            }
        }
        if (camPosType.isEmpty()) {
            throw PatchException("CameraPosition class not found dynamically")
        }

        var boundsConvType = ""
        if (boundsType.isNotEmpty()) {
            var fallbackConv = ""
            classDefForEach { cd ->
                val hasRectMethod = cd.methods.any { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.parameterTypes.size == 2 &&
                        m.parameterTypes[0].toString().startsWith("L") &&
                        m.parameterTypes[1].toString() == "Landroid/graphics/RectF;" &&
                        m.returnType == boundsType
                }
                if (!hasRectMethod) return@classDefForEach
                val hasLongCap = cd.fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "J" }
                if (hasLongCap && boundsConvType.isEmpty()) {
                    boundsConvType = cd.type
                } else if (fallbackConv.isEmpty()) {
                    fallbackConv = cd.type
                }
            }
            if (boundsConvType.isEmpty()) boundsConvType = fallbackConv
        }

        // 1. Publish SharedCameraControllerImpl after its fields (including camReader) are initialized.
        val navCamUpdate = NavCameraUpdateFingerprint.method
        val updateInsns = navCamUpdate.implementation!!.instructions.toList()
        val retargetInsn = updateInsns.indices
            .asSequence()
            .filter { i ->
                val insn = updateInsns[i]
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as ReferenceInstruction).reference as MethodReference).isSharedCameraRetarget() &&
                    updateInsns.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
            }
            .map { updateInsns[it] as ReferenceInstruction }
            .singleOrNull()
            ?: throw PatchException("SharedCameraControllerImpl re-target call not found in updateSharedCameraMode")
        val sharedCamType = (retargetInsn.reference as MethodReference).definingClass
        val sharedCamClass = mutableClassDefBy(sharedCamType)
        val hookedCtors = hookConstructorsAfterInit(sharedCamClass, "onSharedCamera")
        if (hookedCtors == 0) {
            throw PatchException("SharedCameraControllerImpl ($sharedCamType) constructor super-call not found")
        }

        // 2. Hook the live camera-position reader both on construction and immediately after every
        //    write to its Optional<CameraPosition> field (refreshed from nativeGetCameraAnimatedPosition).
        val readerCandidates = sharedCamClass.fields.filter { f ->
            if (AccessFlags.STATIC.isSet(f.accessFlags) || !f.type.startsWith("L")) return@filter false
            val rc = classDefByOrNull(f.type) ?: return@filter false
            rc.fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Lj\$/util/Optional;" }
        }
        val camReaderFieldObj = readerCandidates.firstOrNull { f ->
            val rc = classDefByOrNull(f.type)
            rc?.methods?.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    (ref is MethodReference && (ref.definingClass == camPosType || ref.returnType == camPosType)) ||
                        (ref is FieldReference && ref.type == camPosType) ||
                        (ref is TypeReference && ref.type == camPosType)
                } == true
            } == true
        } ?: readerCandidates.firstOrNull { it.name == "x" } ?: readerCandidates.firstOrNull()
        val sharedReaderFieldName = camReaderFieldObj?.name ?: "x"
        val camReaderType = camReaderFieldObj?.type ?: ""
        var readerOptionalFieldName = "d"

        if (camReaderType.isNotEmpty()) {
            runCatching {
                val readerClass = mutableClassDefBy(camReaderType)
                readerOptionalFieldName = readerClass.fields.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Lj\$/util/Optional;"
                }?.name ?: "d"
                hookConstructorsAfterInit(readerClass, "onCameraReader")
                for (method in readerClass.methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null }) {
                    val insns = method.implementation!!.instructions.toList()
                    val putIndices = mutableListOf<Pair<Int, Int>>()
                    for (i in insns.indices) {
                        val insn = insns[i]
                        if (insn.opcode != Opcode.IPUT_OBJECT || insn !is TwoRegisterInstruction) continue
                        val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                        if (fRef.definingClass == camReaderType && fRef.type == "Lj\$/util/Optional;") {
                            readerOptionalFieldName = fRef.name
                            putIndices.add(i to insn.registerB)
                        }
                    }
                    for ((putIdx, objReg) in putIndices.asReversed()) {
                        method.addInstruction(
                            putIdx + 1,
                            "invoke-static/range { v$objReg .. v$objReg }, $MOBILE_CAMERAS->onCameraReader(Ljava/lang/Object;)V",
                        )
                    }
                }
            }
        }

        // 3. Hook Google Maps' screen RectF -> LatLngBounds converter and the live main-map camera
        //    interface/implementation it queries so screen coordinates match Maps' native pin projection.
        val mapCamGetters = linkedSetOf<String>()
        var gtsSpec = ""
        var stgSpec = ""
        var aoqaFieldsSpec = ""
        var convLongField = "b"
        var pointType = ""
        var ptLatMethod = "b"
        var ptLngMethod = "d"

        fun isTwoDoublePointType(typeDesc: String): Boolean {
            if (!typeDesc.startsWith("L") || typeDesc.startsWith("Ljava/") || typeDesc == latLngType) return false
            val cd = classDefByOrNull(typeDesc) ?: return false
            val doubleGetters = cd.methods.count {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "D"
            }
            val doubleFields = cd.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "D" }
            return doubleGetters >= 2 || doubleFields >= 2
        }

        if (boundsConvType.isNotEmpty()) {
            runCatching {
                val convClass = mutableClassDefBy(boundsConvType)
                hookConstructorsAfterInit(convClass, "onBoundsConverter")
                aoqaFieldsSpec = convClass.fields
                    .filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
                    .joinToString(",") { "${it.name}:${it.type}" }
                convLongField = convClass.fields
                    .firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "J" }
                    ?.name ?: "b"

                val rectMethod = convClass.methods.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.parameterTypes.size == 2 &&
                        it.parameterTypes[1].toString() == "Landroid/graphics/RectF;" &&
                        it.returnType == boundsType
                } ?: convClass.methods.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.parameterTypes.size == 2 &&
                        it.parameterTypes[1].toString() == "Landroid/graphics/RectF;"
                }
                val camParamType = rectMethod?.parameterTypes?.get(0)?.toString() ?: ""

                // Hook rectMethod entry so any native Maps call to BoundsConverter refreshes both refs.
                if (rectMethod?.implementation != null) {
                    val thisReg = rectMethod.parameterRegister(0)
                    val camReg = rectMethod.parameterRegister(1)
                    rectMethod.addInstructions(
                        0,
                        """
                            invoke-static/range { v$thisReg .. v$thisReg }, $MOBILE_CAMERAS->onBoundsConverter(Ljava/lang/Object;)V
                            invoke-static/range { v$camReg .. v$camReg }, $MOBILE_CAMERAS->onAoqaCamera(Ljava/lang/Object;)V
                        """,
                    )
                }

                if (camParamType.startsWith("L")) {
                    val firstHop = linkedSetOf<String>()
                    classDefForEach { cd ->
                        if (cd.type == camParamType || cd.superclass == camParamType || cd.interfaces.contains(camParamType)) {
                            firstHop.add(cd.type)
                        }
                    }
                    val targetClasses = linkedSetOf<String>()
                    targetClasses.addAll(firstHop)
                    classDefForEach { cd ->
                        if (cd.superclass in firstHop || cd.interfaces.any { it in firstHop }) {
                            targetClasses.add(cd.type)
                        }
                    }

                    // Inspect rectMethod for any screen->geo method called on camParamType or a helper
                    rectMethod?.implementation?.instructions?.forEach { insn ->
                        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                        val ptList = mr.parameterTypes.map { it.toString() }
                        val isStgParams = ptList == listOf("Landroid/graphics/PointF;") ||
                            ptList == listOf("Landroid/graphics/Point;") ||
                            ptList == listOf("F", "F") ||
                            ptList == listOf("F", "F", "Z") ||
                            ptList == listOf("I", "I")
                        if (isStgParams &&
                            (mr.definingClass == camParamType || mr.definingClass in targetClasses) &&
                            (mr.returnType == latLngType || isTwoDoublePointType(mr.returnType))
                        ) {
                            if (mr.returnType != latLngType && pointType.isEmpty()) {
                                pointType = mr.returnType
                            }
                            if (stgSpec.isEmpty()) {
                                stgSpec = "${mr.definingClass}:${mr.name}:${mr.parameterTypes.joinToString(",")}:${mr.returnType}"
                            }
                        }
                    }

                    for (tType in targetClasses) {
                        runCatching {
                            val mc = mutableClassDefBy(tType)
                            hookConstructorsAfterInit(mc, "onMapCamera")
                            for (m in mc.methods) {
                                if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                                val pts = m.parameterTypes.map { it.toString() }
                                if (pts.isEmpty() && m.returnType == camPosType) {
                                    mapCamGetters.add(m.name)
                                    if (m.implementation != null) {
                                        val thisReg = m.parameterRegister(0)
                                        m.addInstruction(
                                            0,
                                            "invoke-static/range { v$thisReg .. v$thisReg }, $MOBILE_CAMERAS->onMapCamera(Ljava/lang/Object;)V",
                                        )
                                    }
                                } else if (pts.isEmpty() && m.returnType == boundsType && m.implementation != null) {
                                    val thisReg = m.parameterRegister(0)
                                    m.addInstruction(
                                        0,
                                        "invoke-static/range { v$thisReg .. v$thisReg }, $MOBILE_CAMERAS->onMapCamera(Ljava/lang/Object;)V",
                                    )
                                } else if (
                                    (pts == listOf(latLngType) || (pts.size == 1 && (pts[0] == pointType || isTwoDoublePointType(pts[0])))) &&
                                    (
                                        m.returnType == "Landroid/graphics/PointF;" ||
                                            m.returnType == "Landroid/graphics/Point;" ||
                                            m.returnType == "[F"
                                    )
                                ) {
                                    if (pts[0] != latLngType && pointType.isEmpty()) pointType = pts[0]
                                    if (gtsSpec.isEmpty()) gtsSpec = "$tType:${m.name}:${pts[0]}:${m.returnType}"
                                } else if (
                                    pts.size == 2 &&
                                    (pts[0] == latLngType || pts[0] == pointType || isTwoDoublePointType(pts[0])) &&
                                    (
                                        pts[1] == "Landroid/graphics/PointF;" ||
                                            pts[1] == "Landroid/graphics/Point;" ||
                                            pts[1] == "[F"
                                    ) &&
                                    (m.returnType == "Z" || m.returnType == "V")
                                ) {
                                    if (pts[0] != latLngType && pointType.isEmpty()) pointType = pts[0]
                                    if (gtsSpec.isEmpty()) gtsSpec = "$tType:${m.name}:${pts[0]}:${pts[1]}"
                                }
                            }
                        }
                    }
                }
            }
        }
        val mapCamGetter = mapCamGetters.joinToString(",")

        if (pointType.isNotEmpty()) {
            classDefByOrNull(pointType)?.let { ptCls ->
                val dGetters = ptCls.methods
                    .filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "D" }
                    .map { it.name }
                if (dGetters.size >= 2 && ("b" !in dGetters || "d" !in dGetters)) {
                    ptLatMethod = dGetters[0]
                    ptLngMethod = dGetters[1]
                }
            }
        }

        // 4. Hook SaveButtonIconFingerprint stateClass.<init> (at entry with live place param),
        //    plus $placeType's exact name/category getters and PlacemarkPlaceSummaryViewModel's categoryHelper
        //    so tapping any speed trap icon on the map displays its exact type, speed limit, confirmations,
        //    and street without touching unrelated ViewModel/PlaceSheetHeader getters or clobbering ctor registers.
        var placePosMethod = ""
        var placeFidMethod = ""
        var placeNameMethod = ""
        var placeCatMethod = ""
        runCatching {
            val stateClass = mutableClassDefBy(SaveButtonIconFingerprint.method.definingClass)
            val ctor = stateClass.methods.single { it.name == "<init>" && it.implementation != null }
            val placeType = ctor.parameterTypes.lastOrNull()?.toString() ?: ""
            if (placeType.startsWith("L")) {
                fun printsLatLng(type: String): Boolean {
                    val cls = runCatching { mutableClassDefBy(type) }.getOrNull() ?: return false
                    return cls.methods.any { m ->
                        val impl = m.implementation ?: return@any false
                        impl.instructions.any { insn ->
                            insn.opcode == Opcode.CONST_STRING &&
                                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains("lat/lng") == true
                        }
                    }
                }

                val placeCalls = ctor.implementation!!.instructions
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    .filter { it.definingClass == placeType && it.parameterTypes.isEmpty() }

                val positionGetter = placeCalls.firstOrNull { printsLatLng(it.returnType) }
                    ?: placeCalls.firstOrNull { it.returnType == latLngType || (pointType.isNotEmpty() && it.returnType == pointType) }
                val featureIdGetter = placeCalls.firstOrNull {
                    it != positionGetter && it.returnType.startsWith("L") && !it.returnType.startsWith("Ljava/")
                }
                val nameGetter = stateClass.methods
                    .asSequence()
                    .mapNotNull { it.implementation }
                    .flatMap { it.instructions.asSequence() }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    .filter {
                        it.definingClass == placeType &&
                            it.returnType == "Ljava/lang/String;" &&
                            it.parameterTypes.isEmpty()
                    }
                    .distinctBy { it.name }
                    .firstOrNull()

                if (positionGetter != null) placePosMethod = positionGetter.name
                if (featureIdGetter != null) placeFidMethod = featureIdGetter.name
                if (nameGetter != null) placeNameMethod = nameGetter.name

                val summary = runCatching { mutableClassDefBy(PlaceSummaryFingerprint.method.definingClass) }.getOrNull()
                val categoryHelper = summary?.methods?.firstOrNull {
                    AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.returnType == "Ljava/lang/String;" &&
                        it.parameterTypes == listOf(placeType, "Landroid/app/Activity;") &&
                        it.implementation != null
                }
                val categoryGetter = categoryHelper?.implementation?.instructions
                    ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    ?.lastOrNull {
                        it.definingClass == placeType &&
                            it.returnType == "Ljava/lang/String;" &&
                            it.parameterTypes.isEmpty()
                    }
                if (categoryGetter != null) placeCatMethod = categoryGetter.name

                // Collect every zero-arg String getter on $placeType referenced by the Save-button state class
                // or PlacemarkPlaceSummaryViewModel (excluding featureId, categoryGetter, and toString).
                // resolvePlaceName() only replaces blank / raw-coordinate / generic-pin / short-pin strings,
                // so hooking all display-name candidates prevents Maps from showing raw coordinates regardless
                // of which getter renders the Place Sheet title in a given Maps version.
                val candidateNameGetters = linkedSetOf<String>()
                if (placeNameMethod.isNotEmpty()) candidateNameGetters.add(placeNameMethod)
                listOfNotNull(stateClass, summary).forEach { cls ->
                    cls.methods
                        .asSequence()
                        .mapNotNull { it.implementation }
                        .flatMap { it.instructions.asSequence() }
                        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                        .filter {
                            it.definingClass == placeType &&
                                it.returnType == "Ljava/lang/String;" &&
                                it.parameterTypes.isEmpty() &&
                                it.name != placeFidMethod &&
                                it.name != placeCatMethod &&
                                it.name != "toString"
                        }
                        .forEach { candidateNameGetters.add(it.name) }
                }

                // Hook stateClass.<init> at entry (index 0) where the $placeType argument register is guaranteed live
                // and cannot conflict with OfflineSavedPlacesPatchKt's RETURN_VOID hook.
                if (ctor.parameterTypes.isNotEmpty()) {
                    val placeReg = ctor.parameterRegister(ctor.parameterTypes.size)
                    ctor.addInstruction(
                        0,
                        "invoke-static/range { v$placeReg .. v$placeReg }, $MOBILE_CAMERAS->onPlaceSheetShown(Ljava/lang/Object;)V",
                    )
                }

                runCatching {
                    val placeClass = mutableClassDefBy(placeType)
                    for (m in placeClass.methods) {
                        if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                        if (!m.parameterTypes.isEmpty() || m.returnType != "Ljava/lang/String;" || m.name == "toString") continue
                        if (m.name in candidateNameGetters && m.name != placeFidMethod) {
                            hookReturnValue(
                                method = m,
                                entryCallback = "onPlaceRead",
                                entryParamIndex = 0,
                                returnCallback = "resolvePlaceName",
                            )
                        } else if (m.name == placeCatMethod && placeCatMethod.isNotEmpty() && m.name != placeFidMethod) {
                            hookReturnValue(
                                method = m,
                                entryCallback = "onPlaceRead",
                                entryParamIndex = 0,
                                returnCallback = "resolvePlaceCategory",
                            )
                        }
                    }
                }

                // Hook categoryHelper on PlacemarkPlaceSummaryViewModel
                if (categoryHelper != null) {
                    hookReturnValue(
                        method = categoryHelper,
                        entryCallback = "onPlaceRead",
                        entryParamIndex = 0,
                        returnCallback = "resolvePlaceCategory",
                    )
                }
            }
        }

        // 5. Hook CameraPosition constructors AFTER all fields (zoom, target, bearing, tilt) are initialized,
        //    and build cameraSpec() with exact class/field/method names discovered dynamically.
        runCatching {
            val camPos = mutableClassDefBy(camPosType)
            hookConstructorsAfterInit(camPos, "onCameraPosition")

            val allFloatFields = camPos.fields
                .filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "F" }
                .map { it.name }

            fun resolveDirectGetterField(mRef: MethodReference): String? {
                if (mRef.definingClass != camPosType || mRef.parameterTypes.isNotEmpty()) return null
                val gm = camPos.methods.firstOrNull {
                    it.name == mRef.name && it.parameterTypes.isEmpty() && it.implementation != null
                } ?: return null
                return gm.implementation!!.instructions
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .firstOrNull { it.definingClass == camPosType }?.name
            }

            var zoomField = ""
            var targetField = ""
            var bearingField = ""
            var tiltField = ""
            var bjowSrc = ""

            // Pass A: Inspect CameraPosition.toString() for "target", "zoom", "tilt", "bearing" labels
            val toStringMethod = camPos.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "toString" &&
                    it.parameterTypes.isEmpty() &&
                    it.implementation != null
            }
            if (toStringMethod != null) {
                val insns = toStringMethod.implementation!!.instructions.toList()
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val rawLabel = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                        ?.lowercase()?.trim() ?: continue
                    val key = when {
                        "target" in rawLabel -> "target"
                        "zoom" in rawLabel -> "zoom"
                        "tilt" in rawLabel -> "tilt"
                        "bearing" in rawLabel -> "bearing"
                        else -> continue
                    }
                    // Look nearby (-10 .. +10) for IGET / IGET_OBJECT or getter on camPosType
                    var foundField = ""
                    val lo = maxOf(0, i - 10)
                    val hi = minOf(insns.size - 1, i + 10)
                    for (dist in 1..10) {
                        for (idx in intArrayOf(i + dist, i - dist)) {
                            if (idx < lo || idx > hi) continue
                            val nearby = insns[idx]
                            val ref = (nearby as? ReferenceInstruction)?.reference
                            if (ref is FieldReference && ref.definingClass == camPosType) {
                                if (key == "target" && (ref.type == latLngType || (pointType.isNotEmpty() && ref.type == pointType) || ref.type.startsWith("L"))) {
                                    foundField = ref.name
                                    break
                                } else if (key != "target" && ref.type == "F") {
                                    foundField = ref.name
                                    break
                                }
                            } else if (ref is MethodReference && ref.definingClass == camPosType) {
                                val gf = resolveDirectGetterField(ref)
                                if (gf != null) {
                                    foundField = gf
                                    break
                                }
                            }
                        }
                        if (foundField.isNotEmpty()) break
                    }
                    if (foundField.isNotEmpty()) {
                        when (key) {
                            "target" -> if (targetField.isEmpty()) targetField = foundField
                            "zoom" -> if (zoomField.isEmpty()) zoomField = foundField
                            "tilt" -> if (tiltField.isEmpty()) tiltField = foundField
                            "bearing" -> if (bearingField.isEmpty()) bearingField = foundField
                        }
                        bjowSrc = "toStr"
                    }
                }
            }

            // Pass B: Inspect writeToParcel(Parcel, int) canonical order: target, zoom, tilt, bearing
            val parcelMethod = camPos.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/os/Parcel;", "I") &&
                    it.implementation != null
            }
            if (parcelMethod != null) {
                val pInsns = parcelMethod.implementation!!.instructions.toList()
                val parcelFloats = mutableListOf<String>()
                var parcelTarget = ""
                for (insn in pInsns) {
                    val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (fRef.definingClass != camPosType) continue
                    if (fRef.type == "F" && fRef.name !in parcelFloats) {
                        parcelFloats.add(fRef.name)
                    } else if ((fRef.type == latLngType || (pointType.isNotEmpty() && fRef.type == pointType)) && parcelTarget.isEmpty()) {
                        parcelTarget = fRef.name
                    }
                }
                if (targetField.isEmpty() && parcelTarget.isNotEmpty()) targetField = parcelTarget
                if (parcelFloats.size >= 3) {
                    if (zoomField.isEmpty()) zoomField = parcelFloats[0]
                    if (tiltField.isEmpty() && parcelFloats[1] != zoomField && parcelFloats[1] != bearingField) {
                        tiltField = parcelFloats[1]
                    }
                    if (bearingField.isEmpty() && parcelFloats[2] != zoomField && parcelFloats[2] != tiltField) {
                        bearingField = parcelFloats[2]
                    }
                    bjowSrc = if (bjowSrc.isEmpty()) "parcel" else "$bjowSrc+parcel"
                }
            }

            if (zoomField.isEmpty()) {
                zoomField = camPos.fields.firstOrNull { it.name == "q" && it.type == "F" }?.name
                    ?: allFloatFields.firstOrNull()
                    ?: "q"
            }

            // Pass C: Constructor target/bearing/tilt heuristics as additional confirmation/fallback
            if (targetField.isEmpty()) {
                targetField = camPos.fields.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == latLngType
                }?.name ?: ""
            }
            if (targetField.isEmpty()) {
                for (ctor in camPos.methods.filter { it.name == "<init>" && it.implementation != null }) {
                    val code = ctor.implementation!!.instructions.toList()
                    val writesZoom = code.any { insn ->
                        insn.opcode == Opcode.IPUT &&
                            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                                it.definingClass == camPosType && it.name == zoomField
                            } == true
                    }
                    if (!writesZoom) continue
                    for (insn in code) {
                        if (insn.opcode != Opcode.IPUT_OBJECT) continue
                        val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                        if (fRef.definingClass == camPosType &&
                            (fRef.type == latLngType || (pointType.isNotEmpty() && fRef.type == pointType))
                        ) {
                            targetField = fRef.name
                            break
                        }
                    }
                    if (targetField.isNotEmpty()) break
                }
            }
            if (targetField.isEmpty()) {
                targetField = camPos.fields.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        ((pointType.isNotEmpty() && it.type == pointType) || it.type == latLngType)
                }?.name ?: ""
            }

            val targetMethod = camPos.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == latLngType
            }?.name ?: camPos.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.parameterTypes.isEmpty() &&
                    pointType.isNotEmpty() &&
                    it.returnType == pointType
            }?.name ?: ""

            if (bearingField.isEmpty()) {
                for (ctor in camPos.methods.filter { it.name == "<init>" && it.implementation != null }) {
                    val code = ctor.implementation!!.instructions.toList()
                    for (i in code.indices) {
                        val insn = code[i]
                        if (insn.opcode != Opcode.IPUT) continue
                        val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                        if (fRef.definingClass != camPosType || fRef.type != "F" || fRef.name == zoomField) continue
                        val windowStart = maxOf(0, i - 28)
                        val has360 = (windowStart until i).any { k ->
                            val prev = code[k]
                            prev.opcode == Opcode.REM_FLOAT || prev.opcode == Opcode.REM_FLOAT_2ADDR ||
                                (prev is NarrowLiteralInstruction && (prev.narrowLiteral == 0x43b40000 || prev.narrowLiteral == 0x43340000))
                        }
                        if (has360) {
                            bearingField = fRef.name
                            break
                        }
                    }
                    if (bearingField.isNotEmpty()) break
                }
            }

            if (tiltField.isEmpty()) {
                for (ctor in camPos.methods.filter { it.name == "<init>" && it.implementation != null }) {
                    val code = ctor.implementation!!.instructions.toList()
                    for (i in code.indices) {
                        val insn = code[i]
                        if (insn.opcode != Opcode.IPUT) continue
                        val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                        if (fRef.definingClass != camPosType || fRef.type != "F" || fRef.name == zoomField || fRef.name == bearingField) continue
                        val windowStart = maxOf(0, i - 28)
                        val hasTiltLimit = (windowStart until i).any { k ->
                            val prev = code[k]
                            prev is NarrowLiteralInstruction && (
                                prev.narrowLiteral == 0x42b40000 ||
                                    prev.narrowLiteral == 0x42870000 ||
                                    prev.narrowLiteral == 0x42340000 ||
                                    prev.narrowLiteral == 0x42a00000
                            )
                        }
                        if (hasTiltLimit) {
                            tiltField = fRef.name
                            break
                        }
                    }
                    if (tiltField.isNotEmpty()) break
                }
            }

            // Fallback ONLY if one of bearing/tilt is resolved and a single other distinct float remains
            if (tiltField.isEmpty() && bearingField.isNotEmpty()) {
                tiltField = allFloatFields.firstOrNull { it != zoomField && it != bearingField } ?: ""
            } else if (bearingField.isEmpty() && tiltField.isNotEmpty()) {
                bearingField = allFloatFields.firstOrNull { it != zoomField && it != tiltField } ?: ""
            }

            val objFields = camPos.fields
                .filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type.startsWith("L") }
                .joinToString(",") { "${it.name}:${it.type}" }
            val objMethods = camPos.methods
                .filter {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.name != "<init>" &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType.startsWith("L")
                }
                .joinToString(",") { "${it.name}:${it.returnType}" }

            val bcDot = smaliTypeToDotName(boundsConvType)
            val bdsDot = smaliTypeToDotName(boundsType)
            val llDot = smaliTypeToDotName(latLngType)
            val ptDot = smaliTypeToDotName(pointType)
            val cpDot = smaliTypeToDotName(camPosType)

            val spec = "zf=$zoomField;tf=$targetField;tm=$targetMethod;bf=$bearingField;tlf=$tiltField;" +
                "crx=$sharedReaderFieldName;crd=$readerOptionalFieldName;cm=$mapCamGetter;" +
                "pm=$placePosMethod;fm=$placeFidMethod;nm=$placeNameMethod;cmg=$placeCatMethod;" +
                "gts=$gtsSpec;stg=$stgSpec;aoqaf=$aoqaFieldsSpec;ff=${allFloatFields.joinToString(",")};" +
                "bc=$bcDot;bcf=$convLongField;bds=$bdsDot;bdssf=$boundsSwField;bdsnf=$boundsNeField;" +
                "ll=$llDot;llaf=$llLatField;llbf=$llLngField;pt=$ptDot;ptm=$ptLatMethod,$ptLngMethod;cp=$cpDot;" +
                "bsrc=$bjowSrc;of=$objFields;om=$objMethods"
            val extClass = mutableClassDefBy(MOBILE_CAMERAS)
            extClass.methods.remove(extClass.methods.single { it.name == "cameraSpec" })
            extClass.methods.add(
                ImmutableMethod(
                    MOBILE_CAMERAS,
                    "cameraSpec",
                    emptyList(),
                    "Ljava/lang/String;",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(1),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            const-string v0, "$spec"
                            return-object v0
                        """,
                    )
                },
            )
        }

        // 6. Keep PersonalPlaceLabelGenerator active during Directions route planning and Turn-by-Turn
        //    Navigation (maps hides the generator via its owner + a controller (Z)V visibility toggle
        //    whenever any route is drawn). Also upgrade uaRefresh() with SavedOnMap.placesFor() so
        //    Maps' own saved places return cleanly once the route is dismissed.
        run {
            val savedOnMap = "Lorg/ungoogled/ui/SavedOnMap;"
            val immutableList = "Lcom/google/common/collect/ImmutableList;"
            fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.ref() =
                (this as? ReferenceInstruction)?.reference
            fun paramsOf(m: Method) = m.parameterTypes.map(CharSequence::toString)

            var generatorType: String? = null
            classDefForEach { cd ->
                if (generatorType == null && cd.methods.any { m ->
                        m.implementation?.instructions?.any { insn ->
                            insn.opcode == Opcode.CONST_STRING &&
                                (insn.ref() as? StringReference)
                                    ?.string?.contains("PersonalPlaceLabelGenerator.onUpdateLabels") == true
                        } == true
                    }
                ) {
                    generatorType = cd.type
                }
            }
            val genType = generatorType ?: throw PatchException("PersonalPlaceLabelGenerator not found")
            val generator = mutableClassDefBy(genType)
            if (!AccessFlags.PUBLIC.isSet(generator.accessFlags)) {
                generator.accessFlags = generator.accessFlags or AccessFlags.PUBLIC.value
            }

            // Find the real on/off switch: (Z)Z on PersonalPlaceLabelGenerator.
            val switchMethod = generator.methods.singleOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "Z" &&
                    paramsOf(it) == listOf("Z") &&
                    it.implementation != null
            }

            // Upgrade uaRefresh() (created by mapMarkersPatch) to:
            //  1) re-enable the generator via switchMethod(true) if Maps disabled it before nav/route started,
            //  2) restore Maps' places via SavedOnMap.placesFor() once a route closes.
            val uaRefresh = generator.methods.firstOrNull { it.name == "uaRefresh" && it.implementation != null }
            if (uaRefresh != null) {
                val insns = uaRefresh.implementation!!.instructions.toList()
                val alreadyHasPlacesFor = insns.any {
                    ((it.ref() as? MethodReference)?.let { r ->
                        r.definingClass == savedOnMap && r.name == "placesFor"
                    }) == true
                }
                if (!alreadyHasPlacesFor) {
                    val igetIdx = insns.indexOfFirst { insn ->
                        insn.opcode == Opcode.IGET_OBJECT &&
                            (insn.ref() as? FieldReference)?.let { f ->
                                f.definingClass == genType && f.type == immutableList
                            } == true
                    }
                    if (igetIdx >= 0) {
                        uaRefresh.addInstructions(
                            igetIdx + 1,
                            """
                                invoke-static { p0, v0 }, $savedOnMap->placesFor(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                                move-result-object v0
                                check-cast v0, $immutableList
                            """,
                        )
                    }
                }
                if (switchMethod != null) {
                    val alreadyHasNeedsEnable = uaRefresh.implementation!!.instructions.any {
                        ((it.ref() as? MethodReference)?.let { r ->
                            r.definingClass == savedOnMap && r.name == "needsEnable"
                        }) == true
                    }
                    if (!alreadyHasNeedsEnable) {
                        uaRefresh.addInstructions(
                            0,
                            """
                                invoke-static { p0 }, $savedOnMap->needsEnable(Ljava/lang/Object;)Z
                                move-result v0
                                if-eqz v0, :ua_already_on
                                const/4 v1, 0x1
                                invoke-virtual { p0, v1 }, $genType->${switchMethod.name}(Z)Z
                                :ua_already_on
                            """,
                        )
                    }
                }
            }

            // Locate the generator's owner (its constructor parameter) BEFORE adding constructor hooks.
            val ctorParams = generator.methods
                .filter { it.name == "<init>" }
                .singleOrNull()
                ?.let { paramsOf(it) }
                .orEmpty()
            val ownerType = ctorParams.singleOrNull()?.takeIf { it.startsWith("L") }
                ?: ctorParams.firstOrNull { p ->
                    p.startsWith("L") &&
                        classDefByOrNull(p)?.fields?.any {
                            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == genType
                        } == true
                }

            hookConstructorsAfterInit(generator, "registerGenerator", savedOnMap)

            var hookedToggle = false
            if (switchMethod != null && ownerType != null) {
                val owner = mutableClassDefBy(ownerType)
                if (!AccessFlags.PUBLIC.isSet(owner.accessFlags)) {
                    owner.accessFlags = owner.accessFlags or AccessFlags.PUBLIC.value
                }
                val ownerGenerator = owner.fields.singleOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == genType
                }
                if (ownerGenerator != null) {
                    val hidden = AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value
                    if (!AccessFlags.PUBLIC.isSet(ownerGenerator.accessFlags)) {
                        ownerGenerator.accessFlags = (ownerGenerator.accessFlags and hidden.inv()) or AccessFlags.PUBLIC.value
                    }

                    fun switchesTo(m: Method): Set<Int> {
                        val code = m.implementation?.instructions?.toList() ?: return emptySet()
                        return code.indices.mapNotNull { i ->
                            val call = code[i].ref() as? MethodReference ?: return@mapNotNull null
                            if (call.definingClass != genType || call.name != switchMethod.name) return@mapNotNull null
                            val register = when (code[i].opcode) {
                                Opcode.INVOKE_VIRTUAL -> (code[i] as Instruction35c).registerD
                                Opcode.INVOKE_VIRTUAL_RANGE -> (code[i] as Instruction3rc).startRegister + 1
                                else -> return@mapNotNull null
                            }
                            (i - 1 downTo 0).map { code[it] }.firstOrNull {
                                (it as? OneRegisterInstruction)?.registerA == register && it.opcode.setsRegister()
                            }?.let { (it as? NarrowLiteralInstruction)?.narrowLiteral }
                        }.toSet()
                    }

                    val enable = owner.methods.singleOrNull {
                        it.returnType == "V" && it.parameterTypes.isEmpty() && switchesTo(it) == setOf(1)
                    }
                    val disable = owner.methods.singleOrNull {
                        it.returnType == "V" && it.parameterTypes.isEmpty() && switchesTo(it) == setOf(0)
                    }
                    if (enable != null && disable != null) {
                        class RouteToggle(
                            val type: String,
                            val method: String,
                            val created: FieldReference,
                            val holder: FieldReference,
                        )
                        val toggles = mutableListOf<RouteToggle>()
                        classDefForEach { c ->
                            for (m in c.methods) {
                                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" || paramsOf(m) != listOf("Z")) continue
                                val code = m.implementation?.instructions?.toList() ?: continue
                                val calls = code.mapNotNull {
                                    (it.ref() as? MethodReference)?.takeIf { r -> r.definingClass == ownerType }?.name
                                }.toSet()
                                if (calls != setOf(enable.name, disable.name)) continue
                                if (code.none { it.opcode == Opcode.CHECK_CAST && (it.ref() as? TypeReference)?.type == ownerType }) continue
                                val created = code.mapNotNull { insn ->
                                    (insn.ref() as? FieldReference)?.takeIf { insn.opcode == Opcode.IGET_BOOLEAN && it.definingClass == c.type }
                                }.distinct().singleOrNull() ?: continue
                                val holder = code.mapNotNull { insn ->
                                    (insn.ref() as? FieldReference)?.takeIf { insn.opcode == Opcode.IGET_OBJECT && it.definingClass == c.type }
                                }.distinct().singleOrNull() ?: continue
                                toggles += RouteToggle(c.type, m.name, created, holder)
                            }
                        }

                        val toggle = toggles.singleOrNull()
                        if (toggle != null) {
                            val toggleClass = mutableClassDefBy(toggle.type)
                            if (toggleClass.methods.none { it.name == "uaGenerator" }) {
                                toggleClass.methods.add(
                                    ImmutableMethod(
                                        toggle.type,
                                        "uaGenerator",
                                        emptyList(),
                                        "Ljava/lang/Object;",
                                        AccessFlags.PUBLIC.value,
                                        null,
                                        null,
                                        MutableMethodImplementation(3),
                                    ).toMutable().apply {
                                        addInstructions(
                                            0,
                                            """
                                                iget-boolean v0, p0, ${toggle.created.definingClass}->${toggle.created.name}:Z
                                                if-eqz v0, :none
                                                iget-object v0, p0, ${toggle.holder.definingClass}->${toggle.holder.name}:${toggle.holder.type}
                                                instance-of v1, v0, $ownerType
                                                if-eqz v1, :none
                                                check-cast v0, $ownerType
                                                iget-object v0, v0, $ownerType->${ownerGenerator.name}:$genType
                                                return-object v0
                                                :none
                                                const/4 v0, 0x0
                                                return-object v0
                                            """,
                                        )
                                    },
                                )
                            }
                            val toggleMethod = toggleClass.methods.single {
                                it.name == toggle.method && paramsOf(it) == listOf("Z") && it.returnType == "V"
                            }
                            val impl = toggleMethod.implementation!!
                            if (impl.registerCount - 2 >= 1 && impl.registerCount <= 16) {
                                toggleMethod.addInstructions(
                                    0,
                                    """
                                        invoke-virtual { p0 }, ${toggle.type}->uaGenerator()Ljava/lang/Object;
                                        move-result-object v0
                                        invoke-static { v0, p1 }, $savedOnMap->visible(Ljava/lang/Object;Z)Z
                                        move-result p1
                                    """,
                                )
                                hookedToggle = true
                            }
                        }
                    }
                }
            }

            // Always hook switchMethod(Z)Z with overrideShown() as defense-in-depth so no secondary
            // navigation controller can disable PersonalPlaceLabelGenerator during active Turn-by-Turn Navigation.
            if (switchMethod != null) {
                val thisReg = switchMethod.parameterRegister(0)
                val argReg = switchMethod.parameterRegister(1)
                switchMethod.addInstructions(
                    0,
                    """
                        invoke-static/range { v$thisReg .. v$argReg }, $savedOnMap->overrideShown(Ljava/lang/Object;Z)Z
                        move-result v$argReg
                    """,
                )
            }
        }

        // 7. Wire native Directions TravelMode introspection from Steer's already-rewritten methods
        //    (provided by dependsOn(steerHookPatch)): zero hardcoded obfuscated names, zero UI text scraping.
        runCatching {
            val steerType = "Lorg/ungoogled/ui/Steer;"
            val steerClass = mutableClassDefBy(steerType)

            fun insnsOf(name: String) = steerClass.methods
                .firstOrNull { it.name == name && it.implementation != null }
                ?.implementation?.instructions?.toList().orEmpty()

            fun invokeTwoObjArgs(regA: Int, regB: Int, target: String): String? = when {
                regA <= 15 && regB <= 15 -> "invoke-static { v$regA, v$regB }, $target"
                regB == regA + 1 -> "invoke-static/range { v$regA .. v$regB }, $target"
                else -> null
            }

            // requestMode(params): check-cast p0, $params; iget-object a; iget-object g:$reqTm; iget c:I
            val reqModeInsns = insnsOf("requestMode")
            val reqModeFieldRef = reqModeInsns.asReversed()
                .firstOrNull { it.opcode == Opcode.IGET }
                ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
            val reqTravelModeType = reqModeFieldRef?.definingClass.orEmpty()
            val reqTravelModeField = reqModeFieldRef?.name.orEmpty()

            // tripMode(response, i): ...; invoke-virtual Lcqmm;->A()$tripTm; iget c:I
            val tripModeInsns = insnsOf("tripMode")
            val tripModeFieldRef = tripModeInsns.asReversed()
                .firstOrNull { it.opcode == Opcode.IGET }
                ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
            val tripTravelModeType = tripModeFieldRef?.definingClass.orEmpty()
            val tripTravelModeField = tripModeFieldRef?.name.orEmpty()

            // counts(request): check-cast p0, $request; iget-object c:$requestBody
            val countsInsns = insnsOf("counts")
            val reqBodyFieldRef = countsInsns
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .firstOrNull { it.type.startsWith("L") && !it.type.startsWith("Ljava/") }
            val requestType = reqBodyFieldRef?.definingClass.orEmpty()
            val requestBodyField = reqBodyFieldRef?.name.orEmpty()
            val requestBodyType = reqBodyFieldRef?.type.orEmpty()

            // sessionActive(session) & refetch(session):
            //   check-cast p0, $sess; iget-object g:$ctrl; iget-object k:$rec;
            //   iget-object d:$builder; invoke-virtual $builder->c($rec)$subParam; invoke-virtual $ctrl->b($subParam)V
            val refetchInsns = insnsOf("refetch")
            val sessionType = refetchInsns
                .firstOrNull { it.opcode == Opcode.CHECK_CAST }
                ?.let { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
                .orEmpty()
            val sessCtrlFieldRef = refetchInsns
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .firstOrNull { it.definingClass == sessionType }
            val controllerField = sessCtrlFieldRef?.name.orEmpty()
            val controllerType = sessCtrlFieldRef?.type.orEmpty()

            val ctrlCalls = refetchInsns
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            val submitRef = ctrlCalls.lastOrNull {
                it.definingClass == controllerType && it.parameterTypes.size == 1
            }
            val submitMethod = submitRef?.name.orEmpty()
            val submitParamType = submitRef?.parameterTypes?.firstOrNull()?.toString().orEmpty()

            val builderCallRef = ctrlCalls.firstOrNull {
                it.definingClass != controllerType &&
                    it.returnType == submitParamType &&
                    it.parameterTypes.size == 1
            }
            val recordType = builderCallRef?.parameterTypes?.firstOrNull()?.toString().orEmpty()
            val recordField = refetchInsns
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .firstOrNull { it.definingClass == controllerType && it.type == recordType }
                ?.name.orEmpty()

            val spec = "rtm=$reqTravelModeType:$reqTravelModeField;" +
                "ttm=$tripTravelModeType:$tripTravelModeField;" +
                "req=$requestType:$requestBodyField:$requestBodyType;" +
                "sess=$sessionType:$controllerField:$controllerType;" +
                "rec=$recordField:$recordType;" +
                "sub=$submitMethod:$submitParamType"

            steerClass.methods.firstOrNull { it.name == "travelModeSpec" }?.let { oldMethod ->
                steerClass.methods.remove(oldMethod)
                steerClass.methods.add(
                    ImmutableMethod(
                        steerType,
                        "travelModeSpec",
                        emptyList(),
                        "Ljava/lang/String;",
                        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                        null,
                        null,
                        MutableMethodImplementation(1),
                    ).toMutable().apply {
                        addInstructions(
                            0,
                            """
                                const-string v0, "$spec"
                                return-object v0
                            """,
                        )
                    },
                )
            }

            val modeTypes = setOf(reqTravelModeType, tripTravelModeType).filter { it.startsWith("L") }.toSet()

            // Hook Directions controller ($controllerType = Lwkw;):
            //  a) submitMethod($submitParamType)V entry -> Steer.onDirectionsSubmit(controller, request)
            //  b) every write to recordField ($recordType = Laxrl;) -> Steer.onDirectionsRecord(controller, record)
            //  c) any method taking a TravelMode enum -> Steer.onModeUpdated(owner, modeObj)
            if (controllerType.startsWith("L")) {
                runCatching {
                    val ctrlClass = mutableClassDefBy(controllerType)
                    for (m in ctrlClass.methods) {
                        if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                        val pts = m.parameterTypes.map { it.toString() }

                        if (submitMethod.isNotEmpty() && m.name == submitMethod && pts == listOf(submitParamType)) {
                            val thisReg = m.parameterRegister(0)
                            val argReg = m.parameterRegister(1)
                            invokeTwoObjArgs(
                                thisReg,
                                argReg,
                                "$steerType->onDirectionsSubmit(Ljava/lang/Object;Ljava/lang/Object;)V",
                            )?.let { insn -> m.addInstruction(0, insn) }
                        } else if (pts.size == 1 && pts[0] in modeTypes) {
                            val thisReg = m.parameterRegister(0)
                            val modeReg = m.parameterRegister(1)
                            invokeTwoObjArgs(
                                thisReg,
                                modeReg,
                                "$steerType->onModeUpdated(Ljava/lang/Object;Ljava/lang/Object;)V",
                            )?.let { insn -> m.addInstruction(0, insn) }
                        }

                        if (recordField.isNotEmpty() && recordType.isNotEmpty()) {
                            val insns = m.implementation!!.instructions.toList()
                            val putSites = mutableListOf<Triple<Int, Int, Int>>()
                            for (i in insns.indices) {
                                val insn = insns[i]
                                if (insn.opcode != Opcode.IPUT_OBJECT || insn !is TwoRegisterInstruction) continue
                                val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                                if (fRef.definingClass == controllerType && fRef.name == recordField && fRef.type == recordType) {
                                    putSites.add(Triple(i, insn.registerB, insn.registerA))
                                }
                            }
                            for ((idx, objReg, valReg) in putSites.asReversed()) {
                                val call = invokeTwoObjArgs(
                                    objReg,
                                    valReg,
                                    "$steerType->onDirectionsRecord(Ljava/lang/Object;Ljava/lang/Object;)V",
                                )
                                if (call != null) {
                                    m.addInstruction(idx + 1, call)
                                }
                            }
                        }
                    }
                }
            }

            // Hook any TravelMode setter on Directions session as well.
            if (sessionType.startsWith("L") && modeTypes.isNotEmpty()) {
                runCatching {
                    val sessClass = mutableClassDefBy(sessionType)
                    for (m in sessClass.methods) {
                        if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                        val pts = m.parameterTypes.map { it.toString() }
                        if (pts.size == 1 && pts[0] in modeTypes) {
                            val thisReg = m.parameterRegister(0)
                            val modeReg = m.parameterRegister(1)
                            invokeTwoObjArgs(
                                thisReg,
                                modeReg,
                                "$steerType->onModeUpdated(Ljava/lang/Object;Ljava/lang/Object;)V",
                            )?.let { insn -> m.addInstruction(0, insn) }
                        }
                    }
                }
            }
        }

        // 8. Bridge Android Auto FrameRelay surface rendering into BlitzerCarOverlay so active speed-trap
        //    warnings render directly onto the car display inside uncovered (safe) bounds.
        mutableClassDefByOrNull("Lorg/ungoogled/car/FrameRelay;")?.let { frameRelay ->
            hookConstructorsAfterInit(frameRelay, "onFrameRelay", BLITZER_CAR_OVERLAY)
            val drawMethod = frameRelay.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "draw" &&
                    it.parameterTypes.isEmpty() &&
                    it.implementation != null
            }
            if (drawMethod != null) {
                val insns = drawMethod.implementation!!.instructions.toList()
                val drawBitmapIdx = insns.indexOfFirst { insn ->
                    val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        mr?.definingClass == "Landroid/graphics/Canvas;" &&
                        mr.name == "drawBitmap"
                }
                if (drawBitmapIdx >= 0) {
                    val insn = insns[drawBitmapIdx] as? Instruction35c
                    val thisReg = drawMethod.parameterRegister(0)
                    if (insn != null && thisReg <= 15 && insn.registerC <= 15 && insn.registerF <= 15) {
                        drawMethod.addInstruction(
                            drawBitmapIdx + 1,
                            "invoke-static { v$thisReg, v${insn.registerC}, v${insn.registerF} }, $BLITZER_CAR_OVERLAY->drawFrame(Ljava/lang/Object;Landroid/graphics/Canvas;Landroid/graphics/Rect;)V",
                        )
                    }
                }
            }
        }
    }
}



