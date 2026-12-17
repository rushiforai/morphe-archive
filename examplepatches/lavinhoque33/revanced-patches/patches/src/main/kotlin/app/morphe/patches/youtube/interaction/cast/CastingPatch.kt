/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5441
 * https://github.com/MorpheApp/morphe-patches/pull/5484
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.interaction.cast

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.patches.youtube.utils.auth.authHookPatch
import app.morphe.patches.youtube.utils.auth.watchedAccountHookInstalled
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.CASTING
import app.morphe.patches.youtube.utils.playservice.is_21_23_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_28_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_30_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_47_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.asSequence
import app.morphe.util.insertLiteralOverride
import app.morphe.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

private const val EXTENSION_SERVICE = "app.morphe.extension.youtube.cast.CastAdFreeService"
private const val LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"

private const val LOUNGE = "Lapp/morphe/extension/youtube/cast/CastMenuLounge;"
private const val SCREEN_MANAGER = "Lapp/morphe/extension/youtube/cast/CastMenuLounge\$ScreenManagerInterface;"
private const val SCREEN = "Lapp/morphe/extension/youtube/cast/CastMenuLounge\$ScreenInterface;"
private const val SCREEN_INFO = "Lapp/morphe/extension/youtube/cast/CastMenuLounge\$ScreenInfoInterface;"
private const val CLOUD_CHANNEL = "Lapp/morphe/extension/youtube/cast/CastMenuLounge\$CloudChannelInterface;"

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val JSON = "Lorg/json/JSONObject;"
private const val MAP = "Ljava/util/Map;"
private const val FUTURE = "Lcom/google/common/util/concurrent/ListenableFuture;"

// Default the screen info constructor's list, two optional IDs and lounge token (parameters 4 to 7).
private const val SCREEN_INFO_DEFAULTS_MASK = 0xF0

private val castingResources = resourcePatch {
    dependsOn(versionCheckPatch, authHookPatch)

    execute {
        if (!is_21_23_or_greater || !watchedAccountHookInstalled) return@execute

        document("AndroidManifest.xml").use { manifest ->
            val permissions = manifest.getElementsByTagName("uses-permission").asSequence()
            if (permissions.none { (it as Element).getAttribute("android:name") == LOCAL_NETWORK_PERMISSION }) {
                // Android 17 requires local network access to find and connect to Cast devices.
                manifest.documentElement.appendChild(manifest.createElement("uses-permission").apply {
                    setAttribute("android:name", LOCAL_NETWORK_PERMISSION)
                })
            }

            // YouTube already declares the permissions for a media playback foreground service.
            manifest.getElementsByTagName("application").item(0).appendChild(manifest.createElement("service").apply {
                setAttribute("android:name", EXTENSION_SERVICE)
                setAttribute("android:exported", "false")
                setAttribute("android:foregroundServiceType", "mediaPlayback")
            })
        }
    }
}

@Suppress("unused")
val castingPatch = bytecodePatch(CASTING.title, CASTING.summary) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        versionCheckPatch,
        castingResources,
        castVideoSelectionPatch,
        authHookPatch,
        fixProtoLibraryPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        val keepsCastOnVideoSelect = enableCastingVideoSelection()
        if (!keepsCastOnVideoSelect) {
            printWarn("Casting: the native Cast video selection decision was not found.")
        }

        val keepsCastOnPlayerClose = hookPlayerClose()
        val minimizesPlayerOnSwipe = hookPlayerSwipe()

        val castWithoutAds = is_21_23_or_greater && watchedAccountHookInstalled
        when {
            castWithoutAds -> {
                installScreenHooks()
                installCloudChannelHooks()
            }
            !is_21_23_or_greater -> printWarn("Casting: casting without ads requires YouTube 21.23 or newer.")
            else -> printWarn("Casting: casting without ads is unavailable because the selected account is not tracked.")
        }

        if (castWithoutAds || keepsCastOnVideoSelect || keepsCastOnPlayerClose || minimizesPlayerOnSwipe) {
            addCastingPreferences(castWithoutAds, keepsCastOnVideoSelect, keepsCastOnPlayerClose, minimizesPlayerOnSwipe)
        }
    }
}

private fun BytecodePatchContext.hookPlayerClose(): Boolean {
    if (!is_21_28_or_greater) return false

    var installed = false
    CastDisconnectOnPlayerCloseFeatureFlagFingerprint.matchAllMethodIndicesForEach(requireMatches = false) { index ->
        insertLiteralOverride(index, "$CAST_EXTENSION->disconnectCastOnPlayerClose(Z)Z")
        installed = true
    }
    if (!installed) printWarn("Casting: the native Cast player close decision was not found.")

    return installed
}

private fun BytecodePatchContext.hookPlayerSwipe(): Boolean {
    if (!is_21_30_or_greater) return false

    val match = CastSwipeDownTargetFingerprint.matchOrNull()
    if (match == null) {
        printWarn("Casting: the native Cast player swipe decision was not found.")
        return false
    }

    match.method.insertLiteralOverride(
        match.instructionMatches.first().index,
        "$CAST_EXTENSION->dismissPlayerOnSwipeWhileCasting(Z)Z",
    )
    return true
}

/** Exposes the MDX screen manager and observes the scan driven by YouTube's native Cast menu. */
private fun BytecodePatchContext.installScreenHooks() {
    val addScreen = ScreenManagerAddScreenFingerprint.method
    val screenType = addScreen.parameterTypes.single().toString()
    val screenConstructor = screenConstructorFingerprint(screenType)
    val screen = screenConstructor.classDef
    val screenInfoType = screenConstructor.method.parameterTypes.first().toString()
    val screenInfoMatch = screenInfoConstructorFingerprint(screenInfoType)
    val screenInfo = screenInfoMatch.classDef
    val screenInfoConstructor = screenInfoMatch.method
    val pairingInfoType = screenInfoConstructor.parameterTypes[0]
    val screenIdType = screenInfoConstructor.parameterTypes[2]
    val loungeDeviceIdType = screenInfoConstructor.parameterTypes[3]
    val screenInfoField = screen.fields.single { it.type == screenInfoType }
    val loungeDeviceIdField = screenInfo.fields.single { it.type == loungeDeviceIdType }

    screen.interfaces.add(SCREEN)
    screen.addBridge("patch_getScreenInfo", emptyList(), OBJECT, 2, """
        iget-object v0, p0, $screenInfoField
        return-object v0
    """)

    screenInfo.interfaces.add(SCREEN_INFO)
    screenInfo.addBridge("patch_getLoungeDeviceId", emptyList(), STRING, 2, """
        iget-object v0, p0, $loungeDeviceIdField
        if-eqz v0, :none
        invoke-virtual { v0 }, $OBJECT->toString()$STRING
        move-result-object v0
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """)

    val screenManager = ScreenManagerFingerprint.classDef
    val removeScreen = screenManagerRemoveScreenFingerprint(screenType).method
    screenManager.interfaces.add(SCREEN_MANAGER)
    screenManager.addBridge("patch_addScreen", listOf(STRING, STRING, STRING), OBJECT, 18, """
        move-object/from16 v6, p1
        move-object/from16 v2, p2
        move-object/from16 v3, p3
        const/4 v1, 0x0
        new-instance v5, $pairingInfoType
        invoke-direct { v5, v1, v1 }, $pairingInfoType-><init>(IZ)V
        new-instance v7, $screenIdType
        invoke-direct { v7, v2 }, $screenIdType-><init>($STRING)V
        new-instance v8, $loungeDeviceIdType
        invoke-direct { v8, v3 }, $loungeDeviceIdType-><init>($STRING)V
        const/4 v9, 0x0
        const/4 v10, 0x0
        const/4 v11, 0x0
        const/4 v12, 0x0
        const/16 v13, $SCREEN_INFO_DEFAULTS_MASK
        new-instance v4, $screenInfoType
        invoke-direct/range { v4 .. v13 }, $screenInfoConstructor
        new-instance v0, $screenType
        invoke-direct { v0, v4, v1 }, $screenType-><init>(${screenInfoType}Z)V
        move-object/from16 v2, p0
        invoke-virtual { v2, v0 }, $addScreen
        return-object v0
    """)
    screenManager.addBridge("patch_removeScreen", listOf(OBJECT), "V", 2, """
        check-cast p1, $screenType
        invoke-virtual { p0, p1 }, $removeScreen
        return-void
    """)

    ScreenManagerConstructorFingerprint.let {
        it.method.addInstruction(
            it.instructionMatches.last().index,
            "invoke-static/range { p0 .. p0 }, $LOUNGE->setScreenManager($SCREEN_MANAGER)V",
        )
    }
    removeScreen.addCastEntryHook("""
        move-object/from16 v0, p1
        iget-object v0, v0, $screenInfoField
        invoke-static { v0 }, $LOUNGE->keepScreen($SCREEN_INFO)Z
        move-result v0
        if-eqz v0, :original
        return-void
    """)

    // Only our paired routes lose the native "Playing YouTube" description.
    val routes = mediaRouteProviderRoutesFingerprint(screenManager.type)
    routes.let {
        val screenRegister = it.instructionMatches[2].getInstruction<OneRegisterInstruction>().registerA
        val description = it.instructionMatches.last()
        val descriptionRegister = description.getInstruction<FiveRegisterInstruction>().registerD
        if (screenRegister > 15 || descriptionRegister > 15) {
            throw PatchException("Unexpected registers of the Cast route description")
        }
        val descriptionHook = "$LOUNGE->getRouteDescription($OBJECT$STRING)$STRING"
        it.method.addInstructions(description.index, """
            invoke-static { v$screenRegister, v$descriptionRegister }, $descriptionHook
            move-result-object v$descriptionRegister
        """)
    }

    val request = MediaRouteDiscoveryRequestConstructorFingerprint.classDef
    val bundle = request.fields.single { it.type == "Landroid/os/Bundle;" }
    val discovery = mediaRouteProviderDiscoveryRequestFingerprint(routes, request.type).method
    discovery.addInstructionsWithLabels(0, """
        move-object/from16 v0, p1
        if-eqz v0, :no_request
        iget-object v0, v0, $bundle
        goto :request
        :no_request
        const/4 v0, 0x0
        :request
        invoke-static { v0 }, $LOUNGE->onRouteDiscoveryRequest(Landroid/os/Bundle;)V
    """)
}

/** Leaves stock channels alone and delegates only the ad-free Cast channels to the extension. */
private fun BytecodePatchContext.installCloudChannelHooks() {
    val channel = CloudChannelTerminateFingerprint.classDef
    val listenerType = CloudSessionMessageHandlerFingerprint.classDef.interfaces.single()
    val listenerMethod = classDefBy(listenerType).methods.single()
    val messageType = listenerMethod.parameterTypes.single()
    val listenerField = channel.fields.single { it.type == listenerType }
    val sendMethod = CloudChannelSendFingerprint.method
    val methodEnumType = sendMethod.parameterTypes[0]
    val paramsType = sendMethod.parameterTypes[1]
    val paramsFields = buildList {
        var type = paramsType.toString()
        while (type != MAP) {
            val field = classDefBy(type).instanceFields.single()
            add(field)
            type = field.type
        }
    }
    val sessionConnect = cloudSessionConnectFingerprint(channel.type)
    val connectParams = sessionConnect.instructionMatches.last().fieldReference
    val connectParamsMap = classDefBy(connectParams.type).fields.single { it.type == paramsType }

    channel.interfaces.add(CLOUD_CHANNEL)
    channel.addBridge("patch_receiveMessage", listOf(STRING, JSON), "V", 6, """
        iget-object v0, p0, $listenerField
        if-eqz v0, :done
        const-class v1, $methodEnumType
        invoke-static { v1, p1 }, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;$STRING)Ljava/lang/Enum;
        move-result-object v1
        check-cast v1, $methodEnumType
        new-instance v2, $messageType
        invoke-direct { v2, v1, p2 }, $messageType-><init>($methodEnumType$JSON)V
        invoke-interface { v0, v2 }, $listenerMethod
        :done
        return-void
    """)
    channel.addBridge("patch_getConnectParams", emptyList(), MAP, 2, """
        iget-object v0, p0, $connectParams
        if-eqz v0, :no_connect_params
        iget-object v0, v0, $connectParamsMap
        ${loadParamsMap(paramsFields, "v0")}
        return-object v0
        :no_connect_params
        const/4 v0, 0x0
        return-object v0
    """)

    sessionConnect.let {
        val channelField = it.classDef.fields.single { field -> field.type == channel.type }
        it.method.addInstructions(0, """
            move-object/from16 v0, p0
            iget-object v0, v0, $channelField
            move-object/from16 v1, p1
            invoke-static { v0, v1 }, $LOUNGE->onSessionConnect($CLOUD_CHANNEL$SCREEN_INFO)V
        """)
    }

    // 21.47 combines listener setup and connection in one method. Older apps call a separate connect().
    if (is_21_47_or_greater) {
        cloudChannelConnectFingerprint(listenerType).method.addCastEntryHook("""
            move-object/from16 v0, p0
            invoke-static { v0 }, $LOUNGE->isOurChannel($OBJECT)Z
            move-result v1
            if-eqz v1, :original
            move-object/from16 v1, p1
            if-eqz v1, :connect
            iput-object v1, v0, $listenerField
            :connect
            invoke-static { v0 }, $LOUNGE->connect($OBJECT)V
            return-void
        """)
    } else {
        val connect = cloudChannelSetListenerFingerprint(listenerType).instructionMatches.first().getMethodCalled()
        connect.addCastEntryHook("""
            move-object/from16 v0, p0
            invoke-static { v0 }, $LOUNGE->isOurChannel($OBJECT)Z
            move-result v1
            if-eqz v1, :original
            invoke-static { v0 }, $LOUNGE->connect($OBJECT)V
            return-void
        """)
    }

    CloudChannelStateFingerprint.method.addCastEntryHook("""
        move-object/from16 v0, p0
        invoke-static { v0 }, $LOUNGE->state($OBJECT)I
        move-result v0
        if-ltz v0, :original
        return v0
    """)
    sendMethod.addCastEntryHook("""
        move-object/from16 v0, p0
        move-object/from16 v1, p1
        move-object/from16 v2, p2
        ${loadParamsMap(paramsFields, "v2")}
        invoke-static { v0, v1, v2 }, $LOUNGE->send(${OBJECT}Ljava/lang/Enum;$MAP)$FUTURE
        move-result-object v0
        if-eqz v0, :original
        return-object v0
    """)
    CloudChannelDisconnectFingerprint.method.addCastEntryHook("""
        move-object/from16 v0, p0
        invoke-static { v0 }, $LOUNGE->disconnect($OBJECT)Z
        move-result v0
        if-eqz v0, :original
        return-void
    """)
}

private fun MutableMethod.addCastEntryHook(smali: String) =
    addInstructionsWithLabels(0, smali, ExternalLabel("original", getInstruction(0)))

/** Loads the parameter map, leaving null in the register if there is no map. */
private fun loadParamsMap(fields: List<FieldReference>, register: String): String {
    if (fields.isEmpty()) return ""

    return fields.joinToString("\n") { field ->
        """
            if-eqz $register, :no_map
            iget-object $register, $register, $field
        """
    } + """
        goto :map_loaded
        :no_map
        const/4 $register, 0x0
        :map_loaded
    """
}
