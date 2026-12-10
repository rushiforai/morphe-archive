/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/UnlockCatalogLanguagesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Catalog locale override & Profile Languages shortcut

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.setup.bypassTamperProtectionPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val defaultCatalogLocaleOption = stringOption(
    key = "defaultCatalogLocale",
    default = "en-US",
    values = mapOf(
        "English (US)" to "en-US",
        "English (UK)" to "en-GB",
        "Japanese (ja)" to "ja",
        "Korean (ko)" to "ko",
        "Traditional Chinese (zh-Hant)" to "zh-Hant",
        "French (fr)" to "fr",
        "Spanish (es)" to "es",
        "German (de)" to "de",
    ),
    title = "Default catalog locale",
    description = "Locale tag sent on GraphQL/Falkor/manifest requests when 'Unlock catalog languages' is enabled in Netflix X0R.",
    required = true,
) { it in setOf("en-US", "en-GB", "ja", "ko", "zh-Hant", "fr", "es", "de") }

@Suppress("unused")
val unlockCatalogLanguagesPatch = bytecodePatch(
    name = "Unlock catalog languages",
    description = "Overrides Netflix GraphQL, Falkor, and playback manifest locale headers (en-US, ja, ko, etc.) to surface titles hidden from your current UI language without VPN while preserving original subtitles, plus a 1-tap shortcut to native Profile Languages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NETFLIX)
    category(CATEGORY_APPEARANCE)
    dependsOn(bypassTamperProtectionPatch, netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    defaultCatalogLocaleOption()

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.UNLOCK_CATALOG_LANGUAGES)
        applyNetflixDefault("nf_catalog_locale", defaultCatalogLocaleOption.value ?: "en-US")

        var hookedContextLocales = 0
        var hookedClientLanguages = 0
        var hookedFalkorParams = 0
        var hookedManifest = 0
        var hookedProfileGuid = 0
        var profileDetailsClass: String? = null

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            // Resolve ProfileDetailsActivity (o.oTT on 9.95.0) structurally for 1-tap Profile Languages shortcut
            if (profileDetailsClass == null && cls.methods.any { "ProfileDetailsActivity" in it.stringConstants() }) {
                val raw = cls.type
                if (raw.startsWith("L") && raw.endsWith(";")) {
                    profileDetailsClass = raw.substring(1, raw.length - 1).replace('/', '.')
                }
            }

            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val strings = m.stringConstants()
                if (strings.isEmpty()) continue

                // 1) GraphQL & API context headers builder (o.kfc.b): "x-netflix.context.locales"
                val isContextLocales = "x-netflix.context.locales" in strings &&
                    "x-netflix.context.ui-flavor" in strings &&
                    "x-netflix.context.form-factor" in strings &&
                    (m.returnType == "Ljava/util/LinkedHashMap;" || m.returnType == "Ljava/util/Map;")

                // 2) NetflixAppApiParamsProvider (o.hHa.c): "x-netflix.request.client.languages"
                val isClientLanguages = "x-netflix.request.client.languages" in strings &&
                    "x-netflix.request.client.supportstop10" in strings &&
                    m.parameterTypes.isEmpty() &&
                    (m.returnType == "Ljava/util/LinkedHashMap;" || m.returnType == "Ljava/util/Map;")

                // 3) Falkor legacy API params provider (o.kpF.e): "netflixClientPlatform" + "languages"
                val isFalkorParams = "netflixClientPlatform" in strings &&
                    "androidNative" in strings &&
                    "languages" in strings &&
                    "isPlayBillingEnabled" in strings &&
                    m.returnType == "Ljava/util/Map;"

                // 4) Playback licensedManifest languages JSON builder (o.kGy.b(JSONObject))
                val isManifestLanguages = "languages" in strings &&
                    "widevine" in strings &&
                    "cadToken" in strings &&
                    m.returnType == "V" &&
                    m.paramTypeStrings() == listOf("Lorg/json/JSONObject;")

                // 5) Base MSL Volley request headers (o.jXJ.j()): capture active profile GUID
                val isProfileGuidHeaders = "x-netflix.client.current-profile-guid" in strings &&
                    "X-Netflix.Request.Client.Context" in strings &&
                    "TEMP_PROFILE_ID" in strings &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "Ljava/util/Map;"

                if (!isContextLocales && !isClientLanguages && !isFalkorParams && !isManifestLanguages && !isProfileGuidHeaders) {
                    continue
                }

                val mutableCls = mutableClassDefBy(cls)
                val target = mutableCls.methods.firstOrNull {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                } ?: continue
                val insns = target.instructions.toList()

                if (isContextLocales || isClientLanguages || isFalkorParams) {
                    var hookedReturn = false
                    for (i in insns.indices.reversed()) {
                        if (insns[i].opcode == Opcode.RETURN_OBJECT) {
                            val reg = (insns[i] as OneRegisterInstruction).registerA
                            target.addInstruction(
                                i,
                                "invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->overrideCatalogLocaleMap(Ljava/util/Map;)V",
                            )
                            hookedReturn = true
                        }
                    }
                    if (hookedReturn) {
                        if (isContextLocales) hookedContextLocales++
                        if (isClientLanguages) hookedClientLanguages++
                        if (isFalkorParams) hookedFalkorParams++
                    }
                } else if (isManifestLanguages) {
                    // Insert immediately after each JSONObject.put("languages", JSONArray) using its receiver register.
                    var lastLangConstIdx = -100
                    val insertSites = mutableListOf<Pair<Int, Int>>()
                    for (i in insns.indices) {
                        val ins = insns[i]
                        if (ins.stringConstantOrNull() == "languages") {
                            lastLangConstIdx = i
                            continue
                        }
                        if (i - lastLangConstIdx <= 12 &&
                            (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE)
                        ) {
                            val ref = (ins as ReferenceInstruction).reference as? MethodReference
                            if (ref?.definingClass == "Lorg/json/JSONObject;" &&
                                ref.name == "put" &&
                                ref.parameterTypes.size == 2
                            ) {
                                val recvReg = when (ins) {
                                    is FiveRegisterInstruction -> ins.registerC
                                    is RegisterRangeInstruction -> ins.startRegister
                                    else -> -1
                                }
                                if (recvReg >= 0) {
                                    // Skip trailing move-result-object if present so bytecode stays well-formed
                                    val nextIdx = if (i + 1 < insns.size && insns[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
                                        i + 2
                                    } else {
                                        i + 1
                                    }
                                    insertSites.add(nextIdx to recvReg)
                                    lastLangConstIdx = -100
                                }
                            }
                        }
                    }
                    for ((idx, recvReg) in insertSites.reversed()) {
                        target.addInstruction(
                            idx,
                            "invoke-static/range {v$recvReg .. v$recvReg}, $RUNTIME_CLASS->overrideManifestLanguages(Lorg/json/JSONObject;)V",
                        )
                    }
                    if (insertSites.isNotEmpty()) {
                        hookedManifest++
                    }
                } else if (isProfileGuidHeaders) {
                    var hookedReturn = false
                    for (i in insns.indices.reversed()) {
                        if (insns[i].opcode == Opcode.RETURN_OBJECT) {
                            val reg = (insns[i] as OneRegisterInstruction).registerA
                            target.addInstruction(
                                i,
                                "invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->captureActiveProfileFromHeaders(Ljava/util/Map;)V",
                            )
                            hookedReturn = true
                        }
                    }
                    if (hookedReturn) {
                        hookedProfileGuid++
                    }
                }
            }
        }

        profileDetailsClass?.let { applyNetflixDefault("nf_profile_details_class", it) }

        if (hookedContextLocales == 0 || hookedClientLanguages == 0) {
            throw PatchException(
                "Netflix: Unlock catalog languages failed to hook core locale providers " +
                    "(contextLocales=$hookedContextLocales, clientLanguages=$hookedClientLanguages, " +
                    "falkor=$hookedFalkorParams, manifest=$hookedManifest, profileGuid=$hookedProfileGuid).",
            )
        }
    }
}
