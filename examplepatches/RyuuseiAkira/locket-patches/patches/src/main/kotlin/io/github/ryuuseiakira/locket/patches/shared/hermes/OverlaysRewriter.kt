// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/OverlaysRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock caption overlays & inject Akira Patches shortcuts into OverlaySheet

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_EXCEPTION_HANDLER
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED

/**
 * Unlocks all supported local caption overlays (Music, Weather, Location, Review, Streak, Time,
 * Standard) and removes date/clock-window restrictions on remote decorative overlays (`Good morning`,
 * `Goodnight`, `Party Time!`, `OOTD`, `Miss you`, seasonal items) inside `useOverlays -> isItemEnabled`.
 */
internal object OverlaysRewriter {

    fun applyUnlockAllCaptionOverlays(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockAllCaptionOverlays,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "isItemEnabled",
            requiredStrings = listOf("parseAndroidOverlayItemsEnabled", "local", "source"),
        )
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val sourceId = stringIds.getValue("source")
        val localId = stringIds.getValue("local")
        val captionId = stringIds.getValue("caption")
        val typeId = stringIds.getValue("type")
        val hasId = stringIds.getValue("has")
        val startDateId = stringIds.getValue("startDate")
        val endDateId = stringIds.getValue("endDate")

        // Dynamically locate the closure env slot holding `supportedLocalTypes` (Set<LocalCaptionType>):
        // `LoadFromEnvironment rX, rEnv, slot` immediately followed by `GetById* ..., "has"`.
        val supportedTypesSlot = findSupportedLocalTypesEnvSlot(origCode, hasId)

        return RNFBConfigGuardRewriter.guardFunctionBodyWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm, lblOrig, _ ->
            val lblLocal = asm.createLabel("localOverlay")

            asm.loadParam(0, 1) // r0 = item
            asm.jmpFalse(0, lblOrig)
            asm.getById(1, 0, sourceId) // r1 = item.source
            asm.loadConstString(2, localId) // r2 = "local"
            asm.jStrictEqual(1, 2, lblLocal)

            // Holiday / date-windowed remote overlays fall through to stock `isItemEnabled` so
            // `KeepHolidayCaptions` independently controls them instead of being shadowed here.
            // Use GetByVal (not GetById) so KeepHolidayCaptions still finds the unique stock
            // GetById('startDate') anchor regardless of mutation order.
            asm.loadConstString(2, startDateId)
            asm.getByVal(1, 0, 2)
            asm.jmpTrue(1, lblOrig)
            asm.loadConstString(2, endDateId)
            asm.getByVal(1, 0, 2)
            asm.jmpTrue(1, lblOrig)

            // Non-dated remote decorative overlay: unlock regardless of dailyStartHour/rollout flags.
            asm.loadConstOp(OP_LOAD_CONST_TRUE, 0)
            asm.ret(0)

            // Local overlay: verify client supports item.caption.type via closure's supportedLocalTypes Set.
            asm.bind(lblLocal)
            asm.getEnvironment(1, 0)
            asm.loadFromEnv(2, 1, supportedTypesSlot) // r2 = supportedLocalTypes
            asm.getById(1, 2, hasId) // r1 = supportedLocalTypes.has
            asm.getById(0, 0, captionId) // r0 = item.caption
            asm.getById(0, 0, typeId) // r0 = item.caption.type
            asm.call2(dst = 0, callee = 1, thisArg = 2, arg0 = 0)
            asm.ret(0)
        }
    }

    private fun findSupportedLocalTypesEnvSlot(code: ByteArray, hasId: Int): Int {
        var foundSlot = -1
        var pos = 0
        while (pos < code.size) {
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            val envLoad = HbcDecoder.decodeLoadFromEnvironment(code, pos, code.size)
            if (envLoad != null) {
                val nextPos = pos + step
                if (nextPos < code.size) {
                    val nextGet = HbcDecoder.decodeGetById(code, nextPos, code.size)
                    if (nextGet != null && nextGet.objReg == envLoad.dstReg && nextGet.stringId == hasId) {
                        if (foundSlot >= 0) {
                            require(foundSlot == envLoad.slot) {
                                "Ambiguous supportedLocalTypes.has environment slots in isItemEnabled ($foundSlot vs ${envLoad.slot})."
                            }
                        } else {
                            foundSlot = envLoad.slot
                        }
                    }
                }
            }
            pos += step
        }
        require(foundSlot >= 0) {
            "Could not locate supportedLocalTypes.has environment slot in isItemEnabled."
        }
        return foundSlot
    }

    private const val CALL4_OUTGOING_SLOTS: Int = CALL_HEADER_SLOTS + 4 // 10 slots

    /**
     * Injects a native-styled `"Akira Patches"` section at the top of Locket's Captions bottom
     * sheet (`OverlaySheet`, structurally located via `overlays_sheet_title` +
     * `contentContainerStyle` + `children`) containing `"✨ Custom Captions"` and
     * `"📍 Weather & Location"` shortcut pills wired to `VolumeKeyModule.addListener`
     * (`"locket:open:caption"` / `"locket:open:weather"`).
     *
     * Gated dynamically on `RNFBConfigModule["overlayItemsConfig"]` (Custom Captions) and
     * `RNFBConfigModule["weatherCaptionData"]` (Weather & Location spoofer); leaves original
     * `children` untouched when both flags are falsy or `VolumeKeyModule` is unavailable, and
     * never mutates `overlayItemsConfig`.
     */
    fun applyInjectCaptionsPickerShortcuts(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        siteLabel: String,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("overlays_sheet_title", "contentContainerStyle", "children"),
        )
        require(!orig.overflowed) {
            "OverlaySheet fn#${orig.index} ($siteLabel) unexpectedly uses overflowed header."
        }
        require((orig.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "OverlaySheet fn#${orig.index} ($siteLabel) unexpectedly carries exception handlers."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "OverlaySheet fn#${orig.index} ($siteLabel) unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "OverlaySheet fn#${orig.index} ($siteLabel) unexpectedly contains a stack-top call op."
        }

        val childrenId = stringIds.getValue("children")
        val contentContainerStyleId = stringIds.getValue("contentContainerStyle")
        val sectionTitleId = stringIds.getValue("sectionTitle")
        val sectionItemsContainerId = stringIds.getValue("sectionItemsContainer")
        val akiraPatchesId = stringIds.getValue("Akira Patches")
        val viewId = stringIds.getValue("View")
        val textId = stringIds.getValue("Text")
        val hapticPressableId = stringIds.getValue("HapticPressable")
        val jsxId = stringIds.getValue("jsx")
        val jsxsId = stringIds.getValue("jsxs")
        val styleId = stringIds.getValue("style")
        val onPressId = stringIds.getValue("onPress")
        val overlayItemsConfigId = stringIds.getValue("overlayItemsConfig")
        val weatherCaptionDataId = stringIds.getValue("weatherCaptionData")
        val nativeModulesId = stringIds["NativeModules"]
        val turboProxyId = stringIds["__turboModuleProxy"]
        val legacyProxyId = stringIds["nativeModuleProxy"]
        val volModId = stringIds.getValue("VolumeKeyModule")
        val addListenerId = stringIds.getValue("addListener")
        val applyId = stringIds.getValue("apply")
        val bindId = stringIds.getValue("bind")
        val locketId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")
        val openId = stringIds.getValue("open")
        val captionId = stringIds.getValue("caption")
        val weatherId = stringIds.getValue("weather")
        val sparkleId = stringIds.getValue("\u2728")
        val spaceId = stringIds.getValue(" ")
        val customWordId = stringIds.getValue("Custom")
        val captionsWordId = stringIds.getValue("Captions")
        val pinId = stringIds.getValue("\uD83D\uDCCD")
        val weatherWordId = stringIds.getValue("Weather")
        val ampId = stringIds.getValue("&")
        val locationWordId = stringIds.getValue("Location")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val pillBgHexId = stringIds.getValue("#2C2C2E")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val borderWidthId = stringIds.getValue("borderWidth")
        val borderColorId = stringIds.getValue("borderColor")
        val goldHexId = stringIds.getValue("#FFB800")
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")
        val paddingVerticalId = stringIds.getValue("paddingVertical")
        val colorId = stringIds.getValue("color")
        val whiteHexId = stringIds.getValue("#FFFFFF")
        val fontSizeId = stringIds.getValue("fontSize")
        val fontWeightId = stringIds.getValue("fontWeight")
        val weight700Id = stringIds.getValue("700")

        // 1. Structurally locate `PutNewOwnById* rProps, rChildren, 'children'`.
        var insertPc = -1
        var rChildren = -1
        var pos = 0
        while (pos < origCode.size) {
            val put = HbcDecoder.decodePutNewOwnById(origCode, pos, origCode.size)
            if (put != null && put.stringId == childrenId) {
                require(insertPc < 0) {
                    "Ambiguous 'children' PutNewOwnById in OverlaySheet fn#${orig.index}."
                }
                insertPc = pos
                rChildren = put.valReg
            }
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        require(insertPc >= 0 && rChildren >= 0) {
            "Could not locate 'children' PutNewOwnById in OverlaySheet fn#${orig.index}."
        }

        // 2. Structurally resolve module environment slots (`jsx`, `styles`, `react-native`, `HapticPressable`).
        val slotJsx = findModEnvSlotForProp(doc, origCode, 0, jsxId, maxDepth = 1)
            ?: throw IllegalArgumentException("Could not resolve jsx module env slot in OverlaySheet fn#${orig.index}.")
        val slotStyles = findModEnvSlotForProp(doc, origCode, 0, contentContainerStyleId, maxDepth = 1)
            ?: throw IllegalArgumentException("Could not resolve styles module env slot in OverlaySheet fn#${orig.index}.")
        val slotRn = findModEnvSlotForProp(doc, origCode, 0, viewId, maxDepth = 2)
            ?: throw IllegalArgumentException("Could not resolve react-native module env slot in OverlaySheet fn#${orig.index}.")
        val slotHaptic = findModEnvSlotForProp(doc, origCode, 0, hapticPressableId, maxDepth = 2)
            ?: throw IllegalArgumentException("Could not resolve HapticPressable module env slot in OverlaySheet fn#${orig.index}.")

        // 3. Allocate 15 dedicated scratch registers strictly above original locals & below Call4 outgoing slots.
        val baseScratch = maxOf(HbcDecoder.maxUsedLocalRegister(origCode), rChildren) + 1
        val rModEnv = baseScratch + 0
        val rShowCap = baseScratch + 1
        val rShowWeather = baseScratch + 2
        val rBoundApply = baseScratch + 3
        val rPills = baseScratch + 4
        val rPillIdx = baseScratch + 5
        val rJsxFn = baseScratch + 6
        val rJsxsFn = baseScratch + 7
        val rTextComp = baseScratch + 8
        val rUndef = baseScratch + 9
        val rProps = baseScratch + 10
        val rStyle = baseScratch + 11
        val rTmp0 = baseScratch + 12
        val rTmp1 = baseScratch + 13
        val rTmp2 = baseScratch + 14

        val newFrameSize = maxOf(orig.frameSize, (baseScratch + 15) + CALL4_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "OverlaySheet fn#${orig.index} newFrameSize=$newFrameSize exceeds SmallFuncHeader max ($MAX_SMALL_FRAME_SIZE)."
        }

        // 4. Splice 5-byte placeholder JmpLong immediately before `PutNewOwnById* ..., 'children'`.
        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = placeholderJmp,
            label = siteLabel,
            redirectTargetsAtInsertOff = true,
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 640)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblConfigLoaded = asm.createLabel("ovCfgLoaded")
        val lblAnyFlag = asm.createLabel("ovAnyFlag")
        val lblTryTurbo = asm.createLabel("ovTryTurbo")
        val lblTryLegacy = asm.createLabel("ovTryLegacy")
        val lblHaveVolMod = asm.createLabel("ovHaveVolMod")
        val lblAfterCap = asm.createLabel("ovAfterCap")
        val lblAfterWeather = asm.createLabel("ovAfterWeather")
        val lblBack = asm.createLabel("ovBack")

        // A. Read RNFBConfigModule["overlayItemsConfig"] & RNFBConfigModule["weatherCaptionData"].
        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rTmp0,
            r1 = rTmp1,
            r2 = rTmp2,
            onLoaded = lblConfigLoaded,
            onMissing = lblBack,
        )
        asm.bind(lblConfigLoaded)
        asm.loadConstString(rTmp0, overlayItemsConfigId)
        asm.getByVal(rShowCap, rTmp1, rTmp0)
        asm.loadConstString(rTmp0, weatherCaptionDataId)
        asm.getByVal(rShowWeather, rTmp1, rTmp0)
        asm.jmpTrue(rShowCap, lblAnyFlag)
        asm.jmpFalse(rShowWeather, lblBack)

        // B. 3-tier global VolumeKeyModule lookup (NativeModules / __turboModuleProxy / nativeModuleProxy).
        asm.bind(lblAnyFlag)
        asm.getGlobalObject(rTmp0)
        if (nativeModulesId != null) {
            asm.getProp(rTmp1, rTmp0, rTmp2, nativeModulesId)
            asm.jmpFalse(rTmp1, lblTryTurbo)
            asm.getProp(rStyle, rTmp1, rTmp2, volModId)
            asm.jmpTrue(rStyle, lblHaveVolMod)
        }
        asm.bind(lblTryTurbo)
        if (turboProxyId != null) {
            asm.getProp(rTmp1, rTmp0, rTmp2, turboProxyId)
            asm.jmpFalse(rTmp1, lblTryLegacy)
            asm.loadConstString(rTmp2, volModId)
            asm.call2(rStyle, rTmp1, rTmp0, rTmp2)
            asm.jmpTrue(rStyle, lblHaveVolMod)
        }
        asm.bind(lblTryLegacy)
        if (legacyProxyId != null) {
            asm.getProp(rTmp1, rTmp0, rTmp2, legacyProxyId)
            asm.jmpFalse(rTmp1, lblBack)
            asm.getProp(rStyle, rTmp1, rTmp2, volModId)
            asm.jmpTrue(rStyle, lblHaveVolMod)
        }
        asm.jmp(lblBack)

        // C. Pre-bind rBoundApply = mod.addListener.apply.bind(mod.addListener, mod).
        asm.bind(lblHaveVolMod)
        asm.getProp(rTmp0, rStyle, rTmp2, addListenerId)
        asm.jmpFalse(rTmp0, lblBack)
        asm.getProp(rTmp1, rTmp0, rTmp2, applyId)
        asm.jmpFalse(rTmp1, lblBack)
        asm.getProp(rTmp2, rTmp1, rProps, bindId)
        asm.jmpFalse(rTmp2, lblBack)
        asm.call3(rBoundApply, rTmp2, rTmp1, rTmp0, rStyle)

        // D. Re-acquire module env via GetEnvironment(0) (fn#55354 overwrote r11 at +0494!).
        asm.getEnvironment(rModEnv, 0)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rUndef)
        asm.loadFromEnv(rTmp0, rModEnv, slotJsx)
        asm.getById(rJsxFn, rTmp0, jsxId)
        asm.jmpFalse(rJsxFn, lblBack)
        asm.getById(rJsxsFn, rTmp0, jsxsId)
        asm.jmpFalse(rJsxsFn, lblBack)
        asm.loadFromEnv(rTmp0, rModEnv, slotRn)
        asm.getById(rTextComp, rTmp0, textId)
        asm.jmpFalse(rTextComp, lblBack)

        asm.newArray(rPills, 0)
        asm.loadConstInt(rPillIdx, 0)

        fun emitShortcutPill(
            flagReg: Int,
            skipLabel: HbcAssembler.Label,
            actionTagId: Int,
            labelPartIds: IntArray,
        ) {
            asm.jmpFalse(flagReg, skipLabel)

            // rTmp0 = "locket:open:" + actionTag
            asm.loadConstString(rTmp0, locketId)
            asm.loadConstString(rTmp1, colonId)
            asm.add(rTmp0, rTmp0, rTmp1)
            asm.loadConstString(rTmp2, openId)
            asm.add(rTmp0, rTmp0, rTmp2)
            asm.add(rTmp0, rTmp0, rTmp1)
            asm.loadConstString(rTmp2, actionTagId)
            asm.add(rTmp0, rTmp0, rTmp2)

            // rTmp1 = [payload]
            asm.newArray(rTmp1, 1)
            asm.putOwnByIndex(rTmp1, rTmp0, 0)

            // rTmp0 = rBoundApply.bind(undefined, [payload])
            asm.getProp(rTmp2, rBoundApply, rProps, bindId)
            asm.jmpFalse(rTmp2, lblBack)
            asm.call3(rTmp0, rTmp2, rBoundApply, rUndef, rTmp1)

            // rStyle = { color: "#FFFFFF", fontSize: 15, fontWeight: "700" }
            asm.newObject(rStyle)
            asm.loadConstString(rTmp1, whiteHexId)
            asm.putNewOwnById(rStyle, rTmp1, colorId)
            asm.loadConstInt(rTmp1, 15)
            asm.putNewOwnById(rStyle, rTmp1, fontSizeId)
            asm.loadConstString(rTmp1, weight700Id)
            asm.putNewOwnById(rStyle, rTmp1, fontWeightId)

            // rTmp1 = composed pill text label
            asm.loadConstString(rTmp1, labelPartIds[0])
            for (i in 1 until labelPartIds.size) {
                asm.loadConstString(rTmp2, labelPartIds[i])
                asm.add(rTmp1, rTmp1, rTmp2)
            }

            // rTmp1 = jsx(Text, { style: textStyle, children: label })
            asm.newObject(rProps)
            asm.putNewOwnById(rProps, rStyle, styleId)
            asm.putNewOwnById(rProps, rTmp1, childrenId)
            asm.call3(rTmp1, rJsxFn, rUndef, rTextComp, rProps)

            // rStyle = { backgroundColor: "#2C2C2E", borderRadius: 999, borderWidth: 1,
            //            borderColor: "#FFB800", paddingHorizontal: 14, paddingVertical: 10 }
            asm.newObject(rStyle)
            asm.loadConstString(rTmp2, pillBgHexId)
            asm.putNewOwnById(rStyle, rTmp2, backgroundColorId)
            asm.loadConstInt(rTmp2, 999)
            asm.putNewOwnById(rStyle, rTmp2, borderRadiusId)
            asm.loadConstInt(rTmp2, 1)
            asm.putNewOwnById(rStyle, rTmp2, borderWidthId)
            asm.loadConstString(rTmp2, goldHexId)
            asm.putNewOwnById(rStyle, rTmp2, borderColorId)
            asm.loadConstInt(rTmp2, 14)
            asm.putNewOwnById(rStyle, rTmp2, paddingHorizontalId)
            asm.loadConstInt(rTmp2, 10)
            asm.putNewOwnById(rStyle, rTmp2, paddingVerticalId)

            // rProps = { style: pillStyle, onPress: rTmp0, children: textElem }
            asm.newObject(rProps)
            asm.putNewOwnById(rProps, rStyle, styleId)
            asm.putNewOwnById(rProps, rTmp0, onPressId)
            asm.putNewOwnById(rProps, rTmp1, childrenId)

            // rTmp1 = jsx(HapticPressable, rProps, actionTag)
            asm.loadFromEnv(rTmp0, rModEnv, slotHaptic)
            asm.getById(rTmp0, rTmp0, hapticPressableId)
            asm.jmpFalse(rTmp0, lblBack)
            asm.loadConstString(rTmp2, actionTagId)
            asm.call4(rTmp1, rJsxFn, rUndef, rTmp0, rProps, rTmp2)

            // pills[pillIdx++] = pillElem
            asm.putByVal(rPills, rPillIdx, rTmp1)
            asm.inc(rPillIdx, rPillIdx)

            asm.bind(skipLabel)
        }

        // E1. "✨ Custom Captions" -> "locket:open:caption"
        emitShortcutPill(
            flagReg = rShowCap,
            skipLabel = lblAfterCap,
            actionTagId = captionId,
            labelPartIds = intArrayOf(sparkleId, spaceId, customWordId, spaceId, captionsWordId),
        )

        // E2. "📍 Weather & Location" -> "locket:open:weather"
        emitShortcutPill(
            flagReg = rShowWeather,
            skipLabel = lblAfterWeather,
            actionTagId = weatherId,
            labelPartIds = intArrayOf(pinId, spaceId, weatherWordId, spaceId, ampId, spaceId, locationWordId),
        )

        // F. Wrap section: <View><Text style={styles.sectionTitle}>{"Akira Patches"}</Text>
        //                  <View style={styles.sectionItemsContainer}>{pills}</View></View>
        // Reuse rShowCap as rStyles and rShowWeather as rViewComp.
        val rStyles = rShowCap
        val rViewComp = rShowWeather
        asm.loadFromEnv(rStyles, rModEnv, slotStyles)
        asm.loadFromEnv(rViewComp, rModEnv, slotRn)
        asm.getById(rViewComp, rViewComp, viewId)
        asm.jmpFalse(rViewComp, lblBack)

        // rStyle = jsx(Text, { style: styles.sectionTitle, children: "Akira Patches" })
        asm.newObject(rProps)
        asm.getById(rTmp0, rStyles, sectionTitleId)
        asm.putNewOwnById(rProps, rTmp0, styleId)
        asm.loadConstString(rTmp0, akiraPatchesId)
        asm.putNewOwnById(rProps, rTmp0, childrenId)
        asm.call3(rStyle, rJsxFn, rUndef, rTextComp, rProps)

        // rTmp1 = jsx(View, { style: styles.sectionItemsContainer, children: pills })
        asm.newObject(rProps)
        asm.getById(rTmp0, rStyles, sectionItemsContainerId)
        asm.putNewOwnById(rProps, rTmp0, styleId)
        asm.putNewOwnById(rProps, rPills, childrenId)
        asm.call3(rTmp1, rJsxFn, rUndef, rViewComp, rProps)

        // rTmp0 = [titleText, pillsContainer]
        asm.newArray(rTmp0, 2)
        asm.putOwnByIndex(rTmp0, rStyle, 0)
        asm.putOwnByIndex(rTmp0, rTmp1, 1)

        // rTmp1 = jsxs(View, { children: [titleText, pillsContainer] }, "Akira Patches")
        asm.newObject(rProps)
        asm.putNewOwnById(rProps, rTmp0, childrenId)
        asm.loadConstString(rTmp2, akiraPatchesId)
        asm.call4(rTmp1, rJsxsFn, rUndef, rViewComp, rProps, rTmp2)

        // rChildren = [akiraSectionView, rChildren]
        asm.newArray(rTmp0, 2)
        asm.putOwnByIndex(rTmp0, rTmp1, 0)
        asm.putOwnByIndex(rTmp0, rChildren, 1)
        asm.mov(rChildren, rTmp0)

        asm.bind(lblBack)
        val backPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Wires instant zero-restart live reload of caption overlays into Locket's `useOverlays` hook
     * (`fn#54438`) and its `useEffect([], ...)` mount (`fn#54439`) / cleanup (`fn#54441`) closures:
     *
     * 1. Mount (`fn#54439`): right after creating the `setInterval` tick closure `rTick`
     *    (`fn#54440`, calling `setNow(new Date())`), publishes `globalThis.overlayItems = rTick`.
     * 2. Cleanup (`fn#54441`): clears `globalThis.overlayItems = undefined` on unmount.
     * 3. `useOverlays` (`fn#54438`): right before `parseOverlayItemsConfig(rawJson)`, splices a
     *    tail trampoline checking `rLive = globalThis.overlay_items`; when truthy (non-empty JSON
     *    string), invokes `parseOverlayItemsConfig(rLive)` instead of `rawJson` without clobbering
     *    `rawJson` so setting `globalThis.overlay_items = ""` cleanly reverts to stock Firebase
     *    Remote Config.
     *
     * Preserves `useOverlays.frameSize` unchanged (safe alongside `OP_CONSTRUCT` `new Date()`),
     * never touches `Home` (`fn#52236`), and commutes cleanly with `UnlockAllCaptionOverlays`,
     * `KeepHolidayCaptions`, and `InjectCaptionsPickerShortcuts`.
     */
    fun applyLiveReloadCaptionOverlays(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        siteLabel: String = HermesMutation.LiveReloadCaptionOverlays.label,
    ): RelocationResult {
        val parseOverlayItemsConfigId = stringIds.getValue("parseOverlayItemsConfig")
        val overlayItemsKeyId = stringIds.getValue("overlay_items")
        val overlayItemsFnId = stringIds.getValue("overlayItems")
        val setIntervalId = stringIds.getValue("setInterval")
        val clearIntervalId = stringIds.getValue("clearInterval")

        // 1. Structurally locate `useOverlays` (fn#54438).
        val useOverlays = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "useOverlays",
            requiredStrings = listOf("overlayItems", "overlayItemsConfig", "parseOverlayItemsConfig"),
        )
        require(!useOverlays.overflowed) {
            "useOverlays fn#${useOverlays.index} ($siteLabel) unexpectedly uses overflowed header."
        }
        require((useOverlays.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "useOverlays fn#${useOverlays.index} ($siteLabel) unexpectedly carries exception handlers."
        }
        require((useOverlays.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useOverlays fn#${useOverlays.index} ($siteLabel) unexpectedly carries debug info."
        }
        val useOverlaysCode = doc.copySlice(useOverlays.codeOffset, useOverlays.codeSize)

        // 2. Locate `useEffect` mount closure (fn#54439) inside `useOverlays` referencing `setInterval`.
        val effectCandidates = HbcDecoder.collectChildClosures(useOverlaysCode, generatorsOnly = false)
            .distinct()
            .filter { it in 0 until doc.functionCount }
            .map { doc.readFunctionMeta(it) }
            .filter { HbcDecoder.containsAllStringRefs(doc, it, listOf(setIntervalId)) }
        require(effectCandidates.size == 1) {
            "Expected 1 setInterval useEffect closure inside useOverlays fn#${useOverlays.index}, found ${effectCandidates.size}."
        }
        val effectFn = effectCandidates.single()
        require(!effectFn.overflowed) {
            "useOverlays useEffect fn#${effectFn.index} ($siteLabel) unexpectedly uses overflowed header."
        }
        require((effectFn.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "useOverlays useEffect fn#${effectFn.index} ($siteLabel) unexpectedly carries exception handlers."
        }
        require((effectFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useOverlays useEffect fn#${effectFn.index} ($siteLabel) unexpectedly carries debug info."
        }
        val effectCode = doc.copySlice(effectFn.codeOffset, effectFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(effectCode)) {
            "useOverlays useEffect fn#${effectFn.index} ($siteLabel) unexpectedly contains a stack-top call op."
        }

        // 3. Inside `effectFn`, locate cleanup closure (fn#54441, references `clearInterval`)
        //    and tick closure (fn#54440, the other CreateClosure in `effectFn`).
        data class ClosureSite(val pos: Int, val match: ClosureMatch, val meta: FunctionMeta)
        val effectClosures = ArrayList<ClosureSite>(2)
        run {
            var pos = 0
            while (pos < effectCode.size) {
                val closure = HbcDecoder.decodeCreateClosure(effectCode, pos, effectCode.size, generatorsOnly = false)
                if (closure != null && closure.funcIdx in 0 until doc.functionCount) {
                    effectClosures.add(ClosureSite(pos, closure, doc.readFunctionMeta(closure.funcIdx)))
                }
                pos += HbcOpcodes.stepInstruction(effectCode, pos, effectCode.size)
            }
        }
        val cleanupSites = effectClosures.filter {
            HbcDecoder.containsAllStringRefs(doc, it.meta, listOf(clearIntervalId))
        }
        require(cleanupSites.size == 1) {
            "Expected 1 clearInterval cleanup closure inside useOverlays useEffect fn#${effectFn.index}, found ${cleanupSites.size}."
        }
        val cleanupFn = cleanupSites.single().meta
        require(!cleanupFn.overflowed) {
            "useOverlays cleanup fn#${cleanupFn.index} ($siteLabel) unexpectedly uses overflowed header."
        }
        require((cleanupFn.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "useOverlays cleanup fn#${cleanupFn.index} ($siteLabel) unexpectedly carries exception handlers."
        }
        require((cleanupFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useOverlays cleanup fn#${cleanupFn.index} ($siteLabel) unexpectedly carries debug info."
        }
        val cleanupCode = doc.copySlice(cleanupFn.codeOffset, cleanupFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(cleanupCode)) {
            "useOverlays cleanup fn#${cleanupFn.index} ($siteLabel) unexpectedly contains a stack-top call op."
        }

        val tickSites = effectClosures.filter { it.meta.index != cleanupFn.index }
        require(tickSites.size == 1) {
            "Expected 1 tick closure inside useOverlays useEffect fn#${effectFn.index}, found ${tickSites.size}."
        }
        val tickSite = tickSites.single()

        val appliedSites = ArrayList<AppliedSite>(3)

        // 4. Relocate `effectFn` (fn#54439): right after `CreateClosure rTick`, store `globalThis.overlayItems = rTick`.
        run {
            val rTick = tickSite.match.dstReg
            val insertOff = tickSite.pos + tickSite.match.len
            val baseScratch = maxOf(HbcDecoder.maxUsedLocalRegister(effectCode), rTick) + 1
            val rGlob = baseScratch
            val rKey = baseScratch + 1
            val effectCallSlots = maxFixedCallOutgoingSlots(effectCode)
            val newEffectFrameSize = maxOf(effectFn.frameSize, (baseScratch + 2) + effectCallSlots)
            require(newEffectFrameSize <= MAX_SMALL_FRAME_SIZE) {
                "useOverlays useEffect fn#${effectFn.index} frameSize=$newEffectFrameSize exceeds SmallFuncHeader max ($MAX_SMALL_FRAME_SIZE)."
            }

            val patchAsm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 16)
            patchAsm.getGlobalObject(rGlob)
            patchAsm.loadConstString(rKey, overlayItemsFnId)
            patchAsm.putByVal(rGlob, rKey, rTick)

            val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
                origCode = effectCode,
                insertOff = insertOff,
                insertedBlock = patchAsm.finish(),
                label = "$siteLabel:mount",
            )
            val res = HbcRelocator.relocateSmallFunction(
                doc = doc,
                orig = effectFn,
                newCode = inserted.code,
                newFrameSize = newEffectFrameSize,
                newHighestReadCacheIndex = maxOf(effectFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(inserted.code)),
                siteLabel = "$siteLabel:mount",
                exceptionHandlerMap = inserted.origToNewPc,
                exceptionHandlerEndMap = inserted.origEndToNewPc,
            )
            appliedSites.addAll(res.sites)
        }

        // 5. Relocate `cleanupFn` (fn#54441): clear `globalThis.overlayItems = undefined` on unmount.
        run {
            val cleanupCallSlots = maxFixedCallOutgoingSlots(cleanupCode)
            val newCleanupFrameSize = maxOf(cleanupFn.frameSize, 3 + cleanupCallSlots)
            require(newCleanupFrameSize <= MAX_SMALL_FRAME_SIZE) {
                "useOverlays cleanup fn#${cleanupFn.index} frameSize=$newCleanupFrameSize exceeds SmallFuncHeader max ($MAX_SMALL_FRAME_SIZE)."
            }
            val baseCache = maxOf(cleanupFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(cleanupCode)) + 1
            val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = cleanupCode.size + 24)
            asm.getGlobalObject(0)
            asm.loadConstString(1, overlayItemsFnId)
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
            asm.putByVal(0, 1, 2)
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 1)
            val prefixLen = asm.pc
            asm.emitRaw(cleanupCode)

            val res = HbcRelocator.relocateSmallFunction(
                doc = doc,
                orig = cleanupFn,
                newCode = asm.finish(),
                newFrameSize = newCleanupFrameSize,
                newHighestReadCacheIndex = maxOf(cleanupFn.highestReadCacheIndex, asm.highestReadCacheIndex),
                siteLabel = "$siteLabel:cleanup",
                exceptionHandlerDelta = prefixLen,
            )
            appliedSites.addAll(res.sites)
        }

        // 6. Relocate `useOverlays` (fn#54438): splice trampoline before `Call2 rDst, rParse, rThis, rRawJson`
        //    so a truthy `globalThis.overlay_items` overrides `rRawJson` without mutating `rRawJson`.
        run {
            var callSitePc = -1
            var callLen = 0
            var rDst = -1
            var rParse = -1
            var rThis = -1
            var rRawJson = -1
            var pos = 0
            while (pos < useOverlaysCode.size) {
                val get = HbcDecoder.decodeGetById(useOverlaysCode, pos, useOverlaysCode.size)
                if (get != null && get.stringId == parseOverlayItemsConfigId) {
                    val nextPos = pos + get.len
                    if (nextPos < useOverlaysCode.size && useOverlaysCode[nextPos] == OP_CALL2) {
                        val call = HbcDecoder.decodeCall(useOverlaysCode, nextPos, useOverlaysCode.size)
                        if (call != null && call.calleeReg == get.dstReg && call.argRegs.size == 2) {
                            require(callSitePc < 0) {
                                "Ambiguous parseOverlayItemsConfig Call2 in useOverlays fn#${useOverlays.index}."
                            }
                            callSitePc = nextPos
                            callLen = call.len
                            rDst = call.dstReg
                            rParse = call.calleeReg
                            rThis = call.argRegs[0]
                            rRawJson = call.argRegs[1]
                        }
                    }
                }
                pos += HbcOpcodes.stepInstruction(useOverlaysCode, pos, useOverlaysCode.size)
            }
            require(callSitePc >= 0) {
                "Could not locate Call2 to parseOverlayItemsConfig in useOverlays fn#${useOverlays.index}."
            }

            // Allocate dead scratch register(s) strictly below `frameSize - CALL2_OUTGOING_SLOTS` so
            // `useOverlays.frameSize` stays unchanged (preserving OP_CONSTRUCT stack-top argument layout).
            val needsKeyScratch = !doc.isIdentifier(overlayItemsKeyId)
            val neededScratchCount = if (needsKeyScratch) 2 else 1
            val excludedRegs = setOf(rDst, rParse, rThis, rRawJson)
            val safeCall2Limit = useOverlays.frameSize - CALL2_OUTGOING_SLOTS
            var targetFrameSize = useOverlays.frameSize
            val scratchRegs = try {
                require(safeCall2Limit > 0) { "Insufficient frameSize=${useOverlays.frameSize} for Call2." }
                HbcDecoder.findUnusedRegistersInRange(
                    code = useOverlaysCode,
                    hasExceptionHandlers = false,
                    fromRelPc = callSitePc,
                    maxLocalRegs = safeCall2Limit,
                    count = neededScratchCount,
                    excluded = excludedRegs,
                    frameSize = useOverlays.frameSize,
                )
            } catch (ex: IllegalArgumentException) {
                require(!HbcDecoder.containsStackTopCallOp(useOverlaysCode)) {
                    "useOverlays fn#${useOverlays.index} contains a stack-top call op and lacks $neededScratchCount dead register(s) below $safeCall2Limit: ${ex.message}"
                }
                val freshBase = maxOf(HbcDecoder.maxUsedLocalRegister(useOverlaysCode), rDst, rParse, rThis, rRawJson) + 1
                targetFrameSize = maxOf(
                    useOverlays.frameSize,
                    (freshBase + neededScratchCount) + maxOf(CALL2_OUTGOING_SLOTS, maxFixedCallOutgoingSlots(useOverlaysCode)),
                )
                require(targetFrameSize <= MAX_SMALL_FRAME_SIZE) {
                    "useOverlays fn#${useOverlays.index} frameSize=$targetFrameSize exceeds SmallFuncHeader max ($MAX_SMALL_FRAME_SIZE)."
                }
                List(neededScratchCount) { freshBase + it }
            }
            val rLive = scratchRegs[0]
            val rKeyScratch = if (needsKeyScratch) scratchRegs[1] else -1

            val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
            val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
                origCode = useOverlaysCode,
                insertOff = callSitePc,
                insertedBlock = placeholderJmp,
                label = "$siteLabel:useOverlays",
                redirectTargetsAtInsertOff = true,
            )
            val newBody = inserted.code
            val jmpSitePc = inserted.insertedAtPc
            val resumeCallPc = inserted.origToNewPc.getValue(callSitePc)
            val resumeAfterCallPc = inserted.origToNewPc.getValue(callSitePc + callLen)

            val baseCache = maxOf(useOverlays.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
            val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 48)
            asm.emitRaw(newBody)

            val trampStartPc = asm.pc
            val lblStockFallback = asm.createLabel("liveOvStock")
            if (doc.isIdentifier(overlayItemsKeyId)) {
                asm.getGlobalObject(rLive)
                asm.getById(rLive, rLive, overlayItemsKeyId)
            } else {
                asm.getGlobalObject(rKeyScratch)
                asm.loadConstString(rLive, overlayItemsKeyId)
                asm.getByVal(rLive, rKeyScratch, rLive)
            }
            asm.jmpFalse(rLive, lblStockFallback)
            asm.call2(dst = rDst, callee = rParse, thisArg = rThis, arg0 = rLive)
            val afterLivePc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeAfterCallPc - afterLivePc)

            asm.bind(lblStockFallback)
            val backStockPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeCallPc - backStockPc)

            val finalCode = asm.finish()
            HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

            val res = HbcRelocator.relocateSmallFunction(
                doc = doc,
                orig = useOverlays,
                newCode = finalCode,
                newFrameSize = targetFrameSize,
                newHighestReadCacheIndex = maxOf(useOverlays.highestReadCacheIndex, asm.highestReadCacheIndex),
                siteLabel = "$siteLabel:useOverlays",
                exceptionHandlerMap = inserted.origToNewPc,
                exceptionHandlerEndMap = inserted.origEndToNewPc,
            )
            appliedSites.addAll(res.sites)
        }

        return RelocationResult(appliedSites)
    }

    private fun maxFixedCallOutgoingSlots(code: ByteArray): Int {
        var maxSlots = CALL2_OUTGOING_SLOTS
        var pos = 0
        while (pos < code.size) {
            val slots = HbcOpcodes.fixedCallOutgoingSlots(code[pos])
            if (slots > maxSlots) maxSlots = slots
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return maxSlots
    }

    private fun findModEnvSlotForProp(
        doc: HbcDocument,
        code: ByteArray,
        currentDepth: Int,
        propId: Int,
        maxDepth: Int,
    ): Int? {
        val modEnvRegs = HashSet<Int>()
        val loadedSlots = HashMap<Int, Int>()
        var pos = 0
        while (pos < code.size) {
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            val op = code[pos]
            if (op == OP_GET_ENVIRONMENT && pos + 3 <= code.size) {
                val dst = code[pos + 1].toInt() and 0xff
                val level = code[pos + 2].toInt() and 0xff
                loadedSlots.remove(dst)
                if (level == currentDepth) {
                    modEnvRegs.add(dst)
                } else {
                    modEnvRegs.remove(dst)
                }
                pos += step
                continue
            }
            val envLoad = HbcDecoder.decodeLoadFromEnvironment(code, pos, code.size)
            if (envLoad != null) {
                val fromModEnv = envLoad.envReg in modEnvRegs
                modEnvRegs.remove(envLoad.dstReg)
                if (fromModEnv) {
                    loadedSlots[envLoad.dstReg] = envLoad.slot
                } else {
                    loadedSlots.remove(envLoad.dstReg)
                }
                pos += step
                continue
            }
            val get = HbcDecoder.decodeGetById(code, pos, code.size)
            if (get != null) {
                val slot = loadedSlots[get.objReg]
                if (slot != null && get.stringId == propId) {
                    return slot
                }
                modEnvRegs.remove(get.dstReg)
                loadedSlots.remove(get.dstReg)
                pos += step
                continue
            }
            val access = HbcOpcodes.instructionRegAccess(code, pos, code.size)
            for (w in access.writes) {
                modEnvRegs.remove(w)
                loadedSlots.remove(w)
            }
            pos += step
        }
        if (currentDepth < maxDepth) {
            for (childIdx in HbcDecoder.collectChildClosures(code, generatorsOnly = false).distinct()) {
                if (childIdx !in 0 until doc.functionCount) continue
                val childMeta = doc.readFunctionMeta(childIdx)
                val childCode = doc.copySlice(childMeta.codeOffset, childMeta.codeSize)
                val found = findModEnvSlotForProp(doc, childCode, currentDepth + 1, propId, maxDepth)
                if (found != null) return found
            }
        }
        return null
    }
}
