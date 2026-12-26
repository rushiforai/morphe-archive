package app.aqua.patches.mihome

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File

private const val CLEAR_DEVICE_TRACE =
    "com.xiaomi.smarthome.core.server.internal.plugin.PluginDeviceManager->clearDeviceInfoInternal"
private const val CLEAR_DEV_TRACE =
    "com.xiaomi.smarthome.core.server.internal.plugin.PluginDeviceManager->clearDeveloperInfoInternal"
private const val PARSE_CONFIG_TRACE =
    "com.xiaomi.smarthome.core.server.internal.plugin.PluginDeviceManager->parseConfigInfo"
private const val INCOMPATIBLE_ACTIVITY =
    "Lcom/xiaomi/smarthome/international/ServerLocationIncompatibleActivity;"

/**
 * Merges the bundled Mainland China device & developer catalog (`plugin_config_cn-*`) into
 * every other regional config asset (`sg`, `de`, `ru`, `us`, `i2`) so CN-only devices appear
 * when logged in to a single non-CN region (similar to Mi Home by Vevs).
 *
 * Existing regional entries keep priority so global devices retain their localized strings.
 */
private val mergeChinaDeviceConfigAssetsPatch = resourcePatch {
    compatibleWith(Constants.COMPATIBILITY_MIHOME)

    execute {
        val configDir = get("assets/device_config")
        if (!configDir.isDirectory) {
            throw PatchException("assets/device_config directory not found in APK.")
        }

        val files = configDir.listFiles()?.filter { it.isFile && it.name.startsWith("plugin_config_") }
            ?: throw PatchException("No plugin_config_* files found in assets/device_config.")

        val cnFile = files.firstOrNull { it.name.startsWith("plugin_config_cn-") }
            ?: throw PatchException("China config asset (plugin_config_cn-*) not found in APK.")

        val cnText = cnFile.readText(Charsets.UTF_8)
        val cnDevicesSlice = findSectionListRange(cnText, "\"devices\"")
            ?: throw PatchException("Could not locate devices.list in ${cnFile.name}.")
        val cnDevsSlice = findSectionListRange(cnText, "\"developers\"")
            ?: throw PatchException("Could not locate developers.list in ${cnFile.name}.")

        val cnDevices = parseJsonObjectsWithKey(cnText, cnDevicesSlice.first, cnDevicesSlice.second, "model")
        val cnDevs = parseJsonObjectsWithKey(cnText, cnDevsSlice.first, cnDevsSlice.second, "developer_id")

        if (cnDevices.isEmpty()) {
            throw PatchException("Parsed 0 devices from ${cnFile.name}.")
        }

        for (target in files) {
            if (target.name == cnFile.name) continue
            val merged = mergeRegionConfig(target, cnDevices, cnDevs)
            target.writeText(merged, Charsets.UTF_8)
        }
    }
}

/**
 * Unlocks Mainland China devices across all regions by:
 * 1. Merging China's bundled `device_config` (~10,300+ devices) into every non-CN region.
 * 2. Preventing `PluginDeviceManager` from wiping the merged catalog during online "full" syncs.
 */
@Suppress("unused")
val unlockChinaDevicesPatch = patch(
    name = "Unlock China Devices in All Regions",
    description = "Merges Mainland China devices and developer entries into all other regions (SG/VN/DE/US/RU/IN) and keeps them across online config syncs (Vevs-style single-app setup). Note: devices with hard server-side region locks still require China Mainland server.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MIHOME)
    dependsOn(mergeChinaDeviceConfigAssetsPatch)

    execute {
        var pluginManagerType: String? = null
        classDefForEach { classDef ->
            if (pluginManagerType != null) return@classDefForEach
            var hasClearDevice = false
            var hasParseConfig = false
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions ?: continue
                for (ins in insns) {
                    if (ins is ReferenceInstruction && ins.reference is StringReference) {
                        when ((ins.reference as StringReference).string) {
                            CLEAR_DEVICE_TRACE -> hasClearDevice = true
                            PARSE_CONFIG_TRACE -> hasParseConfig = true
                        }
                    }
                    if (hasClearDevice && hasParseConfig) {
                        pluginManagerType = classDef.type
                        return@classDefForEach
                    }
                }
            }
        }
        val managerType = pluginManagerType
            ?: throw PatchException("Could not find PluginDeviceManager class in target APK.")
        val mutableManager = mutableClassDefBy(managerType)

        // 1. Neutralize clearDeviceInfoInternal so "full" server updates merge (putAll)
        //    on top of the bundled CN+regional catalog instead of clearing it.
        var neutralizedClearDevice = false
        for (method in mutableManager.methods) {
            val insns = method.implementation?.instructions ?: continue
            val isClearDevice = insns.any {
                it is ReferenceInstruction &&
                    it.reference is StringReference &&
                    (it.reference as StringReference).string == CLEAR_DEVICE_TRACE
            }
            if (!isClearDevice) continue
            // Ensure we are patching the dedicated clear helper, not parseConfigInfo.
            val isParseConfig = insns.any {
                it is ReferenceInstruction &&
                    it.reference is StringReference &&
                    (it.reference as StringReference).string == PARSE_CONFIG_TRACE
            }
            if (isParseConfig) continue

            if (method.returnType == "V") {
                method.addInstructions(0, "return-void")
                neutralizedClearDevice = true
            }
        }
        if (!neutralizedClearDevice) {
            throw PatchException("Could not find PluginDeviceManager->clearDeviceInfoInternal method.")
        }

        // 2. Skip developerInfoMap.clear() inside parseConfigInfo so CN developer keys persist.
        var skippedDevClear = false
        for (method in mutableManager.methods) {
            val insns = method.implementation?.instructions ?: continue
            val isParseConfig = insns.any {
                it is ReferenceInstruction &&
                    it.reference is StringReference &&
                    (it.reference as StringReference).string == PARSE_CONFIG_TRACE
            }
            if (!isParseConfig) continue

            val traceIdx = insns.indexOfFirst {
                it is ReferenceInstruction &&
                    it.reference is StringReference &&
                    (it.reference as StringReference).string == CLEAR_DEV_TRACE
            }
            if (traceIdx == -1) continue

            // Find the nearest preceding Map.clear() call before the clearDeveloperInfoInternal trace.
            val clearIdx = (traceIdx - 1 downTo 0).firstOrNull { idx ->
                val ins = insns[idx]
                ins is ReferenceInstruction &&
                    ins.reference is MethodReference &&
                    (ins.reference as MethodReference).let { ref ->
                        ref.name == "clear" &&
                            ref.parameterTypes.isEmpty() &&
                            ref.returnType == "V" &&
                            (ref.definingClass == "Ljava/util/Map;" ||
                                ref.definingClass == "Ljava/util/HashMap;" ||
                                ref.definingClass == "Ljava/util/concurrent/ConcurrentHashMap;")
                    }
            }
            if (clearIdx != null) {
                method.replaceInstruction(clearIdx, "nop")
                skippedDevClear = true
            }
        }
        if (!skippedDevClear) {
            throw PatchException("Could not find developerInfoMap.clear() inside PluginDeviceManager->parseConfigInfo.")
        }
    }
}

/**
 * Dismisses the automatic ServerLocationIncompatibleActivity popup that prompts users
 * to switch servers when opening a mismatched device or location.
 */
@Suppress("unused")
val suppressRegionMismatchDialogPatch = patch(
    name = "Suppress Region Mismatch Dialog",
    description = "Automatically dismisses the incompatible server/location warning dialog without forcing a server switch.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MIHOME)

    execute {
        val classDef = classDefByOrNull { it.type == INCOMPATIBLE_ACTIVITY }
            ?: throw PatchException("Could not find $INCOMPATIBLE_ACTIVITY in APK.")
        val mutableClass = mutableClassDefBy(classDef.type)

        val onCreate = mutableClass.methods.firstOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/os/Bundle;"
        } ?: throw PatchException("Could not find onCreate(Bundle) on $INCOMPATIBLE_ACTIVITY.")

        val insns = onCreate.implementation?.instructions
            ?: throw PatchException("onCreate has no implementation.")

        // Insert finish() + return-void right after super.onCreate(bundle).
        val superIdx = insns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_SUPER &&
                ins is ReferenceInstruction &&
                ins.reference is MethodReference &&
                (ins.reference as MethodReference).name == "onCreate"
        }
        if (superIdx == -1) {
            throw PatchException("Could not find super.onCreate() call in $INCOMPATIBLE_ACTIVITY.")
        }

        // p0 is `this` for an instance method onCreate(Bundle).
        onCreate.addInstructions(
            superIdx + 1,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """.trimIndent(),
        )
    }
}

private const val EXPECTED_SIGN_MD5 = "d52e033c39b6f47a0248b2505a2d6a91"
private const val EXPECTED_SIGN_SHA1 = "1da20e2bdfa678ae888e81e5ca0ec4744ebbbbbd"
private const val STRING_EQUALS_DESCRIPTOR = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"

/**
 * Bypasses Xiaomi Home's startup MobileSafeHelper integrity/signature check that shows
 * "If the app's integrity check fails, it will quit automatically." and terminates the app
 * after 3 seconds when the APK has been re-signed.
 */
@Suppress("unused")
val bypassIntegrityCheckPatch = patch(
    name = "Bypass App Integrity Check",
    description = "Prevents Xiaomi Home from quitting after 3 seconds when the APK signature integrity check fails on re-signed builds.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MIHOME)

    execute {
        var targetClassType: String? = null
        var targetMethodName: String? = null
        var targetReturnType: String? = null
        var targetParams: List<String>? = null

        classDefForEach { classDef ->
            if (targetClassType != null) return@classDefForEach
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions ?: continue
                var hasMd5 = false
                var hasSha1 = false
                for (ins in insns) {
                    if (ins is ReferenceInstruction && ins.reference is StringReference) {
                        when ((ins.reference as StringReference).string) {
                            EXPECTED_SIGN_MD5 -> hasMd5 = true
                            EXPECTED_SIGN_SHA1 -> hasSha1 = true
                        }
                    }
                    if (hasMd5 && hasSha1) {
                        targetClassType = classDef.type
                        targetMethodName = method.name
                        targetReturnType = method.returnType
                        targetParams = method.parameterTypes.map { it.toString() }
                        return@classDefForEach
                    }
                }
            }
        }

        val classType = targetClassType
            ?: throw PatchException("Could not find MobileSafeHelper signature check method in target APK.")
        val mutableClass = mutableClassDefBy(classType)
        val method = mutableClass.methods.firstOrNull {
            it.name == targetMethodName &&
                it.returnType == targetReturnType &&
                it.parameterTypes.map { p -> p.toString() } == targetParams
        } ?: throw PatchException("Could not resolve mutable signature check method on $classType.")

        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("Signature check method has no implementation.")

        val moveResultIndices = mutableListOf<Int>()
        for (i in insns.indices) {
            val ins = insns[i]
            if (ins is ReferenceInstruction && ins.reference is StringReference) {
                val s = (ins.reference as StringReference).string
                if (s != EXPECTED_SIGN_MD5 && s != EXPECTED_SIGN_SHA1) continue

                val upper = minOf(i + 8, insns.size)
                for (j in i + 1 until upper) {
                    val callIns = insns[j]
                    if (callIns is ReferenceInstruction &&
                        callIns.reference is MethodReference &&
                        callIns.reference.toString() == STRING_EQUALS_DESCRIPTOR
                    ) {
                        if (j + 1 < insns.size && insns[j + 1].opcode == Opcode.MOVE_RESULT) {
                            moveResultIndices.add(j + 1)
                        }
                        break
                    }
                }
            }
        }

        if (moveResultIndices.size < 2) {
            throw PatchException(
                "Expected 2 signature equals() checks in $classType->$targetMethodName, found ${moveResultIndices.size}.",
            )
        }

        moveResultIndices.distinct().sortedDescending().forEach { moveIdx ->
            val reg = (insns[moveIdx] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("move-result instruction at index $moveIdx has no registerA.")
            val constInsn = if (reg <= 15) "const/4 v$reg, 0x1" else "const/16 v$reg, 0x1"
            method.addInstructions(moveIdx + 1, constInsn)
        }
    }
}

/**
 * Finds the exclusive `(startIndex, endIndex)` inside the JSON array for `"list"` under
 * a top-level section key like `"devices"` or `"developers"`.
 */
private fun findSectionListRange(text: String, sectionKey: String): Pair<Int, Int>? {
    val secIdx = text.indexOf(sectionKey)
    if (secIdx == -1) return null
    val listKeyIdx = text.indexOf("\"list\"", secIdx)
    if (listKeyIdx == -1) return null
    val openBracket = text.indexOf('[', listKeyIdx)
    if (openBracket == -1) return null

    var depth = 0
    var inStr = false
    var escaped = false
    for (i in openBracket until text.length) {
        val c = text[i]
        if (inStr) {
            if (escaped) {
                escaped = false
            } else if (c == '\\') {
                escaped = true
            } else if (c == '"') {
                inStr = false
            }
            continue
        }
        when (c) {
            '"' -> inStr = true
            '[' -> depth++
            ']' -> {
                depth--
                if (depth == 0) {
                    return Pair(openBracket + 1, i)
                }
            }
        }
    }
    return null
}

/**
 * Splits a JSON array slice `[start, end)` of flat/nested JSON objects into a LinkedHashMap
 * keyed by the value of [keyName] (string or integer).
 */
private fun parseJsonObjectsWithKey(
    text: String,
    start: Int,
    end: Int,
    keyName: String,
): LinkedHashMap<String, String> {
    val result = LinkedHashMap<String, String>()
    var i = start
    while (i < end) {
        val objStart = text.indexOf('{', i)
        if (objStart == -1 || objStart >= end) break

        var depth = 0
        var inStr = false
        var escaped = false
        var objEnd = -1
        for (j in objStart until end) {
            val c = text[j]
            if (inStr) {
                if (escaped) {
                    escaped = false
                } else if (c == '\\') {
                    escaped = true
                } else if (c == '"') {
                    inStr = false
                }
                continue
            }
            when (c) {
                '"' -> inStr = true
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) {
                        objEnd = j + 1
                        break
                    }
                }
            }
        }
        if (objEnd == -1) break
        val objText = text.substring(objStart, objEnd)
        val keyVal = extractTopLevelKeyValue(objText, keyName)
        if (keyVal != null && !result.containsKey(keyVal)) {
            result[keyVal] = objText
        }
        i = objEnd
    }
    return result
}

private fun extractTopLevelKeyValue(objText: String, keyName: String): String? {
    val needle = "\"$keyName\""
    var idx = 0
    while (idx < objText.length) {
        val found = objText.indexOf(needle, idx)
        if (found == -1) return null
        var p = found + needle.length
        while (p < objText.length && objText[p].isWhitespace()) p++
        if (p < objText.length && objText[p] == ':') {
            p++
            while (p < objText.length && objText[p].isWhitespace()) p++
            if (p >= objText.length) return null
            return if (objText[p] == '"') {
                p++
                val sb = StringBuilder()
                var escaped = false
                while (p < objText.length) {
                    val c = objText[p++]
                    if (escaped) {
                        sb.append(c)
                        escaped = false
                    } else if (c == '\\') {
                        escaped = true
                    } else if (c == '"') {
                        break
                    } else {
                        sb.append(c)
                    }
                }
                sb.toString()
            } else {
                val valStart = p
                while (p < objText.length && (objText[p].isDigit() || objText[p] == '-')) p++
                if (p > valStart) objText.substring(valStart, p) else null
            }
        }
        idx = found + needle.length
    }
    return null
}

private fun mergeRegionConfig(
    target: File,
    cnDevices: LinkedHashMap<String, String>,
    cnDevs: LinkedHashMap<String, String>,
): String {
    var text = target.readText(Charsets.UTF_8)

    // Merge developers first (or track shifted indices by re-scanning).
    findSectionListRange(text, "\"developers\"")?.let { (s, e) ->
        val existing = parseJsonObjectsWithKey(text, s, e, "developer_id").keys
        val missing = cnDevs.filterKeys { it !in existing }.values
        if (missing.isNotEmpty()) {
            val hasExisting = text.substring(s, e).any { !it.isWhitespace() }
            val insertion = (if (hasExisting) "," else "") + missing.joinToString(",")
            text = text.substring(0, e) + insertion + text.substring(e)
        }
    }

    findSectionListRange(text, "\"devices\"")?.let { (s, e) ->
        val existing = parseJsonObjectsWithKey(text, s, e, "model").keys
        val missing = cnDevices.filterKeys { it !in existing }.values
        if (missing.isNotEmpty()) {
            val hasExisting = text.substring(s, e).any { !it.isWhitespace() }
            val insertion = (if (hasExisting) "," else "") + missing.joinToString(",")
            text = text.substring(0, e) + insertion + text.substring(e)
        }
    }

    return text
}
