/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/HideDeviceIdentifiersPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Spoof Android ID, WiFi & hide VPN

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.replaceStaticWithStatic
import app.zaxor.patches.netflix.shared.replaceVirtualWithStatic
import app.zaxor.patches.netflix.shared.stringConstants
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private val WIFI_SSID_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "getWifiSsid",
    listOf("Landroid/net/wifi/WifiInfo;"),
    "Ljava/lang/String;",
)

private val IS_METERED_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "isActiveNetworkMetered",
    listOf("Landroid/net/ConnectivityManager;"),
    "Z",
)

private val RESTRICT_BG_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "getRestrictBackgroundStatus",
    listOf("Landroid/net/ConnectivityManager;"),
    "I",
)

private val HAS_CAPABILITY_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "hasNetworkCapability",
    listOf("Landroid/net/NetworkCapabilities;", "I"),
    "Z",
)

private val NET_IFACES_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "getFilteredNetworkInterfaces",
    emptyList(),
    "Ljava/util/Enumeration;",
)

private val NET_IFACE_BY_NAME_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "getFilteredNetworkInterfaceByName",
    listOf("Ljava/lang/String;"),
    "Ljava/net/NetworkInterface;",
)

private val WIFI_SCANS_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "getWifiScanResults",
    listOf("Landroid/net/wifi/WifiManager;"),
    "Ljava/util/List;",
)

private val CELL_INFO_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "getAllCellInfo",
    listOf("Landroid/telephony/TelephonyManager;"),
    "Ljava/util/List;",
)

private val TM_NET_OP_NAME = ImmutableMethodReference(RUNTIME_CLASS, "getNetworkOperatorName", listOf("Landroid/telephony/TelephonyManager;"), "Ljava/lang/String;")
private val TM_SIM_OP_NAME = ImmutableMethodReference(RUNTIME_CLASS, "getSimOperatorName", listOf("Landroid/telephony/TelephonyManager;"), "Ljava/lang/String;")
private val TM_NET_OP = ImmutableMethodReference(RUNTIME_CLASS, "getNetworkOperator", listOf("Landroid/telephony/TelephonyManager;"), "Ljava/lang/String;")
private val TM_SIM_OP = ImmutableMethodReference(RUNTIME_CLASS, "getSimOperator", listOf("Landroid/telephony/TelephonyManager;"), "Ljava/lang/String;")
private val TM_SIM_CARRIER_ID = ImmutableMethodReference(RUNTIME_CLASS, "getSimCarrierId", listOf("Landroid/telephony/TelephonyManager;"), "I")
private val TM_SIM_CARRIER_NAME = ImmutableMethodReference(RUNTIME_CLASS, "getSimCarrierIdName", listOf("Landroid/telephony/TelephonyManager;"), "Ljava/lang/CharSequence;")
private val SUB_CARRIER_NAME = ImmutableMethodReference(RUNTIME_CLASS, "getSubscriptionCarrierName", listOf("Landroid/telephony/SubscriptionInfo;"), "Ljava/lang/CharSequence;")

private fun virtualRewriteTarget(ref: MethodReference): ImmutableMethodReference? {
    val params = ref.parameterTypes.map { it.toString() }
    return when (ref.definingClass) {
        "Landroid/net/wifi/WifiInfo;" -> if (ref.name == "getSSID" && params.isEmpty()) WIFI_SSID_TARGET else null
        "Landroid/net/wifi/WifiManager;" -> if (ref.name == "getScanResults" && params.isEmpty()) WIFI_SCANS_TARGET else null
        "Landroid/net/ConnectivityManager;" -> when {
            ref.name == "isActiveNetworkMetered" && params.isEmpty() -> IS_METERED_TARGET
            ref.name == "getRestrictBackgroundStatus" && params.isEmpty() -> RESTRICT_BG_TARGET
            else -> null
        }
        "Landroid/net/NetworkCapabilities;" -> if (ref.name == "hasCapability" && params == listOf("I")) HAS_CAPABILITY_TARGET else null
        "Landroid/telephony/SubscriptionInfo;" -> if (ref.name == "getCarrierName" && params.isEmpty()) SUB_CARRIER_NAME else null
        "Landroid/telephony/TelephonyManager;" -> if (params.isEmpty()) {
            when (ref.name) {
                "getNetworkOperatorName" -> TM_NET_OP_NAME
                "getSimOperatorName" -> TM_SIM_OP_NAME
                "getNetworkOperator" -> TM_NET_OP
                "getSimOperator" -> TM_SIM_OP
                "getSimCarrierId" -> TM_SIM_CARRIER_ID
                "getSimCarrierIdName" -> TM_SIM_CARRIER_NAME
                "getAllCellInfo" -> CELL_INFO_TARGET
                else -> null
            }
        } else null
        else -> null
    }
}

private fun staticRewriteTarget(ref: MethodReference): ImmutableMethodReference? {
    if (ref.definingClass != "Ljava/net/NetworkInterface;") return null
    val params = ref.parameterTypes.map { it.toString() }
    return when {
        ref.name == "getNetworkInterfaces" && params.isEmpty() -> NET_IFACES_TARGET
        ref.name == "getByName" && params == listOf("Ljava/lang/String;") -> NET_IFACE_BY_NAME_TARGET
        else -> null
    }
}

@Suppress("unused")
val hideDeviceIdentifiersPatch = bytecodePatch(
    name = "Hide device identifiers & VPN",
    description = "Spoofs Settings.Secure android_id, zeroes Google Advertising ID (GAID), minimizes local network fingerprint (LAN IP/gateway/SSID), optionally hides carrier/SIM metadata, hides VPN transport, and optionally reports unmetered Wi-Fi. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val spoofAndroidId by booleanOption(
        key = "spoofAndroidId",
        default = true,
        title = "Spoof Android ID",
        description = "Return a zeroed android_id to Netflix SDKs.",
        required = true,
    )
    val zeroAdId by booleanOption(
        key = "zeroAdvertisingId",
        default = true,
        title = "Zero Google Advertising ID (GAID)",
        description = "Return 00000000-0000-0000-0000-000000000000 with limitAdTracking=true.",
        required = true,
    )
    val minimizeNetFp by booleanOption(
        key = "minimizeNetworkFingerprint",
        default = true,
        title = "Minimize local network fingerprint",
        description = "Blank local LAN IP, gateway address, Wi-Fi networkId, and Wi-Fi SSID.",
        required = true,
    )
    val hideCarrier by booleanOption(
        key = "hideCarrier",
        default = false,
        title = "Hide carrier & SIM metadata",
        description = "Blank or spoof TelephonyManager / SubscriptionInfo operator name, MCC/MNC, carrier ID, and SIM info JSON.",
        required = true,
    )
    val customCarrierName by stringOption(
        key = "customCarrierName",
        default = "",
        title = "Spoofed carrier name (optional)",
        description = "Leave blank to hide carrier completely, or specify a custom carrier name when Hide carrier is enabled.",
        required = false,
    )
    val hideVpn by booleanOption(
        key = "hideVpn",
        default = true,
        title = "Hide VPN status",
        description = "Hide TRANSPORT_VPN in NetworkCapabilities.hasTransport(4).",
        required = true,
    )
    val spoofWifi by booleanOption(
        key = "spoofWifi",
        default = false,
        title = "Spoof Wi-Fi connection",
        description = "Report TRANSPORT_WIFI and unmetered Wi-Fi across NetworkCapabilities, ConnectivityManager, and nf_net.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HIDE_DEVICE_IDS)
        applyNetflixDefault("nf_spoof_android_id", (spoofAndroidId == true).toString())
        applyNetflixDefault("nf_zero_ad_id", (zeroAdId == true).toString())
        applyNetflixDefault("nf_minimize_net_fp", (minimizeNetFp == true).toString())
        applyNetflixDefault("nf_hide_carrier", (hideCarrier == true).toString())
        if (!customCarrierName.isNullOrBlank()) {
            applyNetflixDefault("nf_custom_carrier_name", customCarrierName!!.trim())
        }
        applyNetflixDefault("nf_hide_vpn", (hideVpn == true).toString())
        applyNetflixDefault("nf_spoof_wifi", (spoofWifi == true).toString())

        var adIdInfoType: String? = null
        var labelCounter = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            // Discover Google Play Services AdvertisingIdClient$Info return type (o.cJF$b)
            if (adIdInfoType == null) {
                val getAdId = classDef.methods.firstOrNull {
                    it.name == "getAdvertisingIdInfo" &&
                        AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.paramTypeStrings() == listOf("Landroid/content/Context;") &&
                        it.returnType.startsWith("L")
                }
                if (getAdId != null && classDef.methods.any { "com.google.android.gms.ads.identifier.service.START" in it.stringConstants() }) {
                    adIdInfoType = getAdId.returnType
                }
            }

            // Hook Netflix's central network info helper (o.kfI: "nf_net" + "siminfo" + "currentoperator")
            val allStrings = classDef.methods.flatMap { it.stringConstants() }.toSet()
            if ("nf_net" in allStrings && "siminfo" in allStrings && "currentoperator" in allStrings) {
                val mutNetCls = mutableClassDefBy(classDef)
                for (m in mutNetCls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                    val impl = m.implementation ?: continue
                    val params = m.paramTypeStrings()
                    val mStrings = m.stringConstants()
                    val calledRefs = impl.instructions.mapNotNull {
                        (it as? ReferenceInstruction)?.reference as? MethodReference
                    }

                    fun wrapObjectReturn(runtimeMethod: String, sigType: String) {
                        val insns = m.implementation!!.instructions.toList()
                        for (i in insns.indices.reversed()) {
                            if (insns[i].opcode != Opcode.RETURN_OBJECT) continue
                            val reg = (insns[i] as OneRegisterInstruction).registerA
                            m.addInstructions(
                                i,
                                """
                                    invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->$runtimeMethod($sigType)$sigType
                                    move-result-object v$reg
                                """.trimIndent(),
                            )
                        }
                    }

                    fun wrapIntReturn(runtimeMethod: String) {
                        val insns = m.implementation!!.instructions.toList()
                        for (i in insns.indices.reversed()) {
                            if (insns[i].opcode != Opcode.RETURN) continue
                            val reg = (insns[i] as OneRegisterInstruction).registerA
                            m.addInstructions(
                                i,
                                """
                                    invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->$runtimeMethod(I)I
                                    move-result v$reg
                                """.trimIndent(),
                            )
                        }
                    }

                    when {
                        params.isEmpty() && m.returnType == "Ljava/lang/String;" &&
                            calledRefs.any { it.definingClass == "Landroid/text/format/Formatter;" && it.name == "formatIpAddress" } -> {
                            wrapObjectReturn("filterLocalIp", "Ljava/lang/String;")
                        }
                        params == listOf("Z", "Z") && m.returnType == "Ljava/net/InetAddress;" -> {
                            wrapObjectReturn("filterLocalInetAddress", "Ljava/net/InetAddress;")
                        }
                        params.isEmpty() && m.returnType == "I" &&
                            calledRefs.any { it.definingClass == "Landroid/net/wifi/WifiInfo;" && it.name == "getNetworkId" } -> {
                            wrapIntReturn("filterWifiNetworkId")
                        }
                        params.isEmpty() && m.returnType == "Ljava/lang/String;" &&
                            calledRefs.any {
                                it.definingClass == "Landroid/telephony/TelephonyManager;" &&
                                    (it.name == "getNetworkOperatorName" || it.name == "getNetworkOperator")
                            } -> {
                            wrapObjectReturn("filterCarrierString", "Ljava/lang/String;")
                        }
                        params.isEmpty() && m.returnType == "I" &&
                            calledRefs.any { it.definingClass == "Landroid/telephony/TelephonyManager;" && it.name == "getSimCarrierId" } -> {
                            wrapIntReturn("filterSimCarrierId")
                        }
                        params.isEmpty() && m.returnType == "Lorg/json/JSONObject;" && "siminfo" in mStrings -> {
                            wrapObjectReturn("filterCarrierJson", "Lorg/json/JSONObject;")
                        }
                        params.isEmpty() && m.returnType == "Z" && "cdma" in mStrings && "gsm" in mStrings -> {
                            m.wrapBooleanReturn("shouldReportMobileNetwork")
                        }
                        params.isEmpty() && m.returnType == "Z" &&
                            calledRefs.any { it.definingClass == classDef.type && it.parameterTypes.isEmpty() && it.returnType.startsWith("L") } &&
                            !calledRefs.any { it.definingClass == "Landroid/net/ConnectivityManager;" } -> {
                            m.wrapBooleanReturn("shouldReportWifiOrWired")
                        }
                    }
                }
            }

            val candidateMethods = classDef.methods.filter { m ->
                val impl = m.implementation ?: return@filter false
                val hasAndroidId = "android_id" in m.stringConstants() &&
                    impl.instructions.any { ins ->
                        (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == "Landroid/provider/Settings\$Secure;" && ref.name == "getString"
                            } == true
                    }
                val hasNetCall = impl.instructions.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    when (ins.opcode) {
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE ->
                            (ref.definingClass == "Landroid/net/NetworkCapabilities;" && ref.name == "hasTransport") ||
                                virtualRewriteTarget(ref) != null
                        Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE ->
                            staticRewriteTarget(ref) != null
                        else -> false
                    }
                }
                hasAndroidId || hasNetCall
            }
            if (candidateMethods.isEmpty()) return@classDefForEach

            val mutableCls = mutableClassDefBy(classDef)
            for (orig in candidateMethods) {
                val method = mutableCls.methods.first {
                    it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                }
                val insns = method.implementation!!.instructions.toList()
                val hasAndroidIdLiteral = "android_id" in method.stringConstants()

                for (i in insns.indices.reversed()) {
                    val ins = insns[i]
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue

                    if (hasAndroidIdLiteral &&
                        (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ref.definingClass == "Landroid/provider/Settings\$Secure;" &&
                        ref.name == "getString" &&
                        ref.parameterTypes.size == 2 &&
                        ref.parameterTypes[0].toString() == "Landroid/content/ContentResolver;" &&
                        ref.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                        ref.returnType == "Ljava/lang/String;"
                    ) {
                        method.replaceStaticWithStatic(
                            i,
                            ins,
                            ImmutableMethodReference(
                                RUNTIME_CLASS,
                                "filterSecureSetting",
                                listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;"),
                                "Ljava/lang/String;",
                            ),
                        )
                    } else if (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) {
                        staticRewriteTarget(ref)?.let { target ->
                            method.replaceStaticWithStatic(i, ins, target)
                        }
                    } else if ((ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        virtualRewriteTarget(ref) != null
                    ) {
                        method.replaceVirtualWithStatic(i, ins, virtualRewriteTarget(ref)!!)
                    } else if ((ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ref.definingClass == "Landroid/net/NetworkCapabilities;" &&
                        ref.name == "hasTransport" &&
                        i + 1 < insns.size &&
                        insns[i + 1].opcode == Opcode.MOVE_RESULT
                    ) {
                        val argReg = when (ins) {
                            is FiveRegisterInstruction -> ins.registerD
                            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> ins.startRegister + 1
                            else -> continue
                        }
                        val resultReg = (insns[i + 1] as OneRegisterInstruction).registerA
                        if (resultReg >= 16) continue

                        var literal: Int? = null
                        for (j in (i - 1) downTo maxOf(0, i - 4)) {
                            val prev = insns[j]
                            if (prev is NarrowLiteralInstruction && prev is OneRegisterInstruction && prev.registerA == argReg) {
                                literal = prev.narrowLiteral
                                break
                            }
                        }

                        if (literal == 4) { // TRANSPORT_VPN
                            val lbl = "zaxor_vpn_keep_${labelCounter++}"
                            method.addInstructions(
                                i + 2,
                                """
                                    if-eqz v$resultReg, :$lbl
                                    invoke-static {}, $RUNTIME_CLASS->shouldHideVpn()Z
                                    move-result v$resultReg
                                    xor-int/lit8 v$resultReg, v$resultReg, 0x1
                                    :$lbl
                                    nop
                                """.trimIndent(),
                            )
                        } else if (literal == 1) { // TRANSPORT_WIFI
                            val lbl = "zaxor_wifi_keep_${labelCounter++}"
                            method.addInstructions(
                                i + 2,
                                """
                                    if-nez v$resultReg, :$lbl
                                    invoke-static {}, $RUNTIME_CLASS->shouldSpoofWifi()Z
                                    move-result v$resultReg
                                    :$lbl
                                    nop
                                """.trimIndent(),
                            )
                        } else if (literal == 0) { // TRANSPORT_CELLULAR -> false when spoofing Wi-Fi
                            val lbl = "zaxor_cell_keep_${labelCounter++}"
                            method.addInstructions(
                                i + 2,
                                """
                                    if-eqz v$resultReg, :$lbl
                                    invoke-static {}, $RUNTIME_CLASS->shouldSpoofWifi()Z
                                    move-result v$resultReg
                                    xor-int/lit8 v$resultReg, v$resultReg, 0x1
                                    :$lbl
                                    nop
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }

        // Hook AdvertisingIdClient$Info.<init>(String, boolean) to zero GAID cleanly
        adIdInfoType?.takeIf { classDefByOrNull(it) != null }?.let { infoType ->
            val mutInfo = mutableClassDefBy(infoType)
            val ctor = mutInfo.methods.firstOrNull {
                it.name == "<init>" && it.paramTypeStrings() == listOf("Ljava/lang/String;", "Z") && it.implementation != null
            }
            if (ctor != null) {
                val insns = ctor.implementation!!.instructions.toList()
                val superIdx = insns.indexOfFirst { ins ->
                    ins.opcode == Opcode.INVOKE_DIRECT &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>"
                }
                if (superIdx >= 0) {
                    ctor.addInstructions(
                        superIdx + 1,
                        """
                            invoke-static/range { p1 .. p1 }, $RUNTIME_CLASS->filterAdvertisingId(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object p1
                            invoke-static/range { p2 .. p2 }, $RUNTIME_CLASS->shouldLimitAdTracking(Z)Z
                            move-result p2
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}
