/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/PreferredLanguagePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Default preferred audio & subtitle language on playback start

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.escapeSmali
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val preferredLanguagePatch = bytecodePatch(
    name = "Default audio & subtitle language",
    description = "Automatically selects your preferred audio language (Original, EN, JA, KO, VI, ZH...) and subtitle language (or Off) when starting playback without interfering with manual switching. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val defaultAudioLang by stringOption(
        key = "defaultAudioLanguage",
        default = "original",
        values = mapOf(
            "Default (Netflix)" to "default",
            "Original Audio" to "original",
            "English (en)" to "en",
            "Japanese (ja)" to "ja",
            "Korean (ko)" to "ko",
            "Vietnamese (vi)" to "vi",
            "Chinese (zh)" to "zh",
        ),
        title = "Preferred audio language",
        description = "Initial preferred audio track when enabled (changeable live in Settings).",
        required = true,
    ) { !it.isNullOrBlank() }

    val defaultSubtitleLang by stringOption(
        key = "defaultSubtitleLanguage",
        default = "default",
        values = mapOf(
            "Default (Netflix)" to "default",
            "Vietnamese (vi)" to "vi",
            "English (en)" to "en",
            "Japanese (ja)" to "ja",
            "Korean (ko)" to "ko",
            "Chinese (zh)" to "zh",
            "Off (None)" to "off",
        ),
        title = "Preferred subtitle language",
        description = "Initial preferred subtitle track when enabled (changeable live in Settings).",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.PREFERRED_LANGUAGE)
        applyNetflixDefault("nf_pref_audio_lang", defaultAudioLang ?: "original")
        applyNetflixDefault("nf_pref_sub_lang", defaultSubtitleLang ?: "default")

        // 1. Locate nf_language_manager (o.pHP)
        var langMgrCls: ClassDef? = null
        classDefForEach { cls ->
            if (langMgrCls != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val strings = cls.methods.flatMap { it.stringConstants() }.toSet()
            if ("nf_language_manager" in strings && "prefs_user_selected_language" in strings) {
                langMgrCls = cls
            }
        }
        val langMgr = langMgrCls
            ?: throw PatchException("Netflix nf_language_manager class not found")

        // 2. Identify default audio getter (b(): o.jWm) & default subtitle getter (d(): o.kBv)
        var defaultAudioMethodName: String? = null
        var defaultSubMethodName: String? = null
        var audioType: String? = null
        var subType: String? = null

        for (m in langMgr.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty()) continue
            val ret = m.returnType
            if (!ret.startsWith("L") || ret == "Ljava/lang/String;" || ret == "Ljava/lang/Object;") continue
            val retCls = classDefByOrNull(ret) ?: continue
            if (AccessFlags.INTERFACE.isSet(retCls.accessFlags)) {
                val hasSubEnum = retCls.methods.any { sm ->
                    sm.parameterTypes.isEmpty() && sm.returnType.startsWith("L") && sm.returnType != "Ljava/lang/String;" &&
                        classDefByOrNull(sm.returnType)?.methods?.any { em ->
                            "PRIMARY_SUBTITLE" in em.stringConstants()
                        } == true
                }
                if (hasSubEnum) {
                    subType = ret
                    defaultSubMethodName = m.name
                }
            } else {
                val isAudioSource = retCls.methods.any { am ->
                    am.name == "toString" && am.stringConstants().any { it.contains("AudioSource [id=") }
                }
                if (isAudioSource) {
                    audioType = ret
                    defaultAudioMethodName = m.name
                }
            }
        }

        val resolvedAudioType = audioType ?: throw PatchException("Netflix AudioSource type not resolved from ${langMgr.type}")
        val resolvedSubType = subType ?: throw PatchException("Netflix Subtitle interface not resolved from ${langMgr.type}")
        val resolvedDefaultAudioMethod = defaultAudioMethodName.orEmpty()
        val resolvedDefaultSubMethod = defaultSubMethodName.orEmpty()

        val audioSelectedField = langMgr.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == resolvedAudioType }?.name
            ?: throw PatchException("Netflix selected audio field not found on ${langMgr.type}")
        val subSelectedField = langMgr.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == resolvedSubType }?.name
            ?: throw PatchException("Netflix selected subtitle field not found on ${langMgr.type}")

        // 3. Resolve AudioSource fields (`language`, `channels`, `rank`, `trackType`) & subtitle compatibility method
        val audioCls = classDefByOrNull(resolvedAudioType)
            ?: throw PatchException("AudioSource class $resolvedAudioType missing")

        var audioCodeField = ""
        var audioChannelsField = ""
        var audioRankField = ""
        var audioTrackTypeField = ""

        val jsonMethod = audioCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "Lorg/json/JSONObject;" && it.implementation != null
        }
        if (jsonMethod != null) {
            val insns = jsonMethod.implementation!!.instructions.toList()
            val regToString = mutableMapOf<Int, String>()
            val regToField = mutableMapOf<Int, FieldReference>()
            for (ins in insns) {
                when (ins.opcode) {
                    Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                        val reg = (ins as OneRegisterInstruction).registerA
                        ins.stringConstantOrNull()?.let { regToString[reg] = it }
                    }
                    Opcode.IGET, Opcode.IGET_OBJECT -> {
                        val reg = (ins as TwoRegisterInstruction).registerA
                        val f = (ins as ReferenceInstruction).reference as? FieldReference
                        if (f != null && f.definingClass == resolvedAudioType) {
                            regToField[reg] = f
                        }
                    }
                    Opcode.INVOKE_VIRTUAL -> {
                        val ref = (ins as ReferenceInstruction).reference as? MethodReference
                        if (ref != null && ref.definingClass == "Lorg/json/JSONObject;" && ref.name == "put" && ref.parameterTypes.size == 2) {
                            val five = ins as FiveRegisterInstruction
                            val key = regToString[five.registerD]
                            val fld = regToField[five.registerE]
                            if (key != null && fld != null) {
                                when (key) {
                                    "language" -> if (fld.type == "Ljava/lang/String;") audioCodeField = fld.name
                                    "channels" -> if (fld.type == "I") audioChannelsField = fld.name
                                    "rank" -> if (fld.type == "I") audioRankField = fld.name
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            }
        }
        // `trackType` int field is returned by the unique 0-arg `()I` getter on AudioSource (`e()I -> this.k`)
        for (m in audioCls.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty() && m.returnType == "I" && m.implementation != null) {
                val fld = m.implementation!!.instructions.firstNotNullOfOrNull { ins ->
                    if (ins.opcode != Opcode.IGET) null
                    else ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                        it.definingClass == resolvedAudioType && it.type == "I"
                    }
                }
                if (fld != null) {
                    audioTrackTypeField = fld.name
                    break
                }
            }
        }
        val audioCompatMethod = audioCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Z" && it.paramTypeStrings() == listOf(resolvedSubType)
        }?.name.orEmpty()

        if (audioCodeField.isEmpty()) {
            throw PatchException("Netflix AudioSource language field not resolved in $resolvedAudioType")
        }

        // 4. Resolve Subtitle interface `languageCodeBcp47` & `trackType` getter methods
        val subIface = classDefByOrNull(resolvedSubType)
            ?: throw PatchException("Subtitle interface $resolvedSubType missing")
        val subTrackTypeMethod = subIface.methods.firstOrNull {
            it.parameterTypes.isEmpty() && it.returnType.startsWith("L") && it.returnType != "Ljava/lang/String;"
        }?.name.orEmpty()

        var subCodeMethod = ""
        classDefForEach { cls ->
            if (subCodeMethod.isNotEmpty() || !cls.interfaces.contains(resolvedSubType)) return@classDefForEach
            val toStr = cls.methods.firstOrNull {
                it.name == "toString" && it.parameterTypes.isEmpty() && it.implementation != null &&
                    it.stringConstants().any { s -> s.contains("languageCodeBcp47=") }
            } ?: return@classDefForEach
            val insns = toStr.implementation!!.instructions.toList()
            val lblIdx = insns.indexOfFirst { it.stringConstantOrNull()?.contains("languageCodeBcp47=") == true }
            if (lblIdx < 0) return@classDefForEach
            var langFieldName: String? = null
            for (i in (lblIdx + 1) until minOf(insns.size, lblIdx + 10)) {
                if (insns[i].opcode == Opcode.IGET_OBJECT) {
                    val f = (insns[i] as ReferenceInstruction).reference as? FieldReference
                    if (f != null && f.definingClass == cls.type && f.type == "Ljava/lang/String;") {
                        langFieldName = f.name
                        break
                    }
                }
            }
            if (langFieldName != null) {
                val getter = cls.methods.firstOrNull { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.parameterTypes.isEmpty() &&
                        m.returnType == "Ljava/lang/String;" &&
                        m.implementation?.instructions?.any { ins ->
                            ins.opcode == Opcode.IGET_OBJECT &&
                                ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                                    it.definingClass == cls.type && it.name == langFieldName
                                } == true
                        } == true
                }
                if (getter != null) {
                    subCodeMethod = getter.name
                }
            }
        }
        if (subCodeMethod.isEmpty()) {
            throw PatchException("Netflix Subtitle languageCodeBcp47 getter not resolved for $resolvedSubType")
        }

        // 5. Resolve audiosListField (`this.a`) & subsListField (`this.m`) structurally from pHP's lookup helpers,
        //    then hook pHP.<init> (using `move-object/from16 v3, p0` so it works at any register count!) AND pHP.b()/pHP.d()!
        val mutLangMgr = mutableClassDefBy(langMgr.type)
        val ctor = mutLangMgr.methods.firstOrNull { m ->
            m.name == "<init>" &&
                m.implementation != null &&
                m.parameterTypes.size >= 3 &&
                m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                m.parameterTypes[1].toString() == "Ljava/util/List;" &&
                m.parameterTypes[2].toString() == "Ljava/util/List;"
        } ?: throw PatchException("Netflix nf_language_manager constructor not found")

        fun findListFieldInLookup(returnDescriptor: String): String {
            for (m in langMgr.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                if (m.paramTypeStrings() != listOf("Ljava/lang/String;") || m.returnType != returnDescriptor) continue
                val f = m.implementation?.instructions?.firstNotNullOfOrNull { ins ->
                    if (ins.opcode != Opcode.IGET_OBJECT) null
                    else ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                        it.definingClass == langMgr.type && it.type == "Ljava/util/List;"
                    }?.name
                }
                if (!f.isNullOrEmpty()) return f
            }
            return ""
        }

        val audiosListField = findListFieldInLookup(resolvedAudioType)
        val subsListField = findListFieldInLookup(resolvedSubType)
        if (subsListField.isEmpty() || audiosListField.isEmpty()) {
            throw PatchException("Netflix nf_language_manager List fields not resolved (subs='$subsListField', audios='$audiosListField')")
        }

        val ctorImpl = ctor.implementation!!
        val ctorParamSlots = 1 + ctor.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
        if (ctorImpl.registerCount - ctorParamSlots < 4) {
            throw PatchException("Netflix nf_language_manager ctor lacks 4 local scratch registers (regs=${ctorImpl.registerCount}, params=$ctorParamSlots)")
        }
        val ctorInsns = ctorImpl.instructions.toList()
        var hookedReturns = 0
        for (i in ctorInsns.indices.reversed()) {
            if (ctorInsns[i].opcode != Opcode.RETURN_VOID) continue
            ctor.addInstructions(
                i,
                """
                    move-object/from16 v3, p0
                    iget-object v0, v3, ${langMgr.type}->$audioSelectedField:$resolvedAudioType
                    iget-object v2, v3, ${langMgr.type}->$audiosListField:Ljava/util/List;
                    invoke-static {v3, v0, v2}, $RUNTIME_CLASS->selectPreferredAudio(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/List;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, $resolvedAudioType
                    iput-object v0, v3, ${langMgr.type}->$audioSelectedField:$resolvedAudioType
                    iget-object v1, v3, ${langMgr.type}->$subSelectedField:$resolvedSubType
                    iget-object v2, v3, ${langMgr.type}->$subsListField:Ljava/util/List;
                    invoke-static {v1, v2, v0}, $RUNTIME_CLASS->selectPreferredSubtitle(Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v1
                    check-cast v1, $resolvedSubType
                    iput-object v1, v3, ${langMgr.type}->$subSelectedField:$resolvedSubType
                """.trimIndent(),
            )
            hookedReturns++
        }
        if (hookedReturns == 0) {
            throw PatchException("Netflix nf_language_manager constructor missing return-void")
        }

        // Hook streaming manifest default audio getter pHP.b() and default subtitle getter pHP.d()!
        var getterHooked = 0
        if (resolvedDefaultAudioMethod.isNotEmpty()) {
            mutLangMgr.methods.firstOrNull {
                it.name == resolvedDefaultAudioMethod && it.parameterTypes.isEmpty() && it.returnType == resolvedAudioType && it.implementation != null
            }?.let { m ->
                if (app.zaxor.patches.shared.isParamRegisterClobbered(m, 0)) return@let
                val insns = m.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    if (insns[i].opcode != Opcode.RETURN_OBJECT) continue
                    val reg = (insns[i] as OneRegisterInstruction).registerA
                    val callBlock = if (reg < 16 && m.implementation!!.registerCount < 16) {
                        """
                            invoke-static {p0, v$reg}, $RUNTIME_CLASS->selectPreferredAudioFromMgr(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$reg
                            check-cast v$reg, $resolvedAudioType
                        """.trimIndent()
                    } else {
                        val locals = (m.implementation!!.registerCount) - 1
                        if (locals < 2) {
                            throw PatchException("Netflix default audio getter $m lacks 2 local registers for high-reg fallback")
                        }
                        """
                            move-object/from16 v1, v$reg
                            move-object/from16 v0, p0
                            invoke-static {v0, v1}, $RUNTIME_CLASS->selectPreferredAudioFromMgr(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$reg
                            check-cast v$reg, $resolvedAudioType
                        """.trimIndent()
                    }
                    m.addInstructions(i, callBlock)
                    getterHooked++
                }
            }
        }
        if (resolvedDefaultSubMethod.isNotEmpty()) {
            mutLangMgr.methods.firstOrNull {
                it.name == resolvedDefaultSubMethod && it.parameterTypes.isEmpty() && it.returnType == resolvedSubType && it.implementation != null
            }?.let { m ->
                if (app.zaxor.patches.shared.isParamRegisterClobbered(m, 0)) return@let
                val insns = m.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    if (insns[i].opcode != Opcode.RETURN_OBJECT) continue
                    val reg = (insns[i] as OneRegisterInstruction).registerA
                    val callBlock = if (reg < 16 && m.implementation!!.registerCount < 16) {
                        """
                            invoke-static {p0, v$reg}, $RUNTIME_CLASS->selectPreferredSubtitleFromMgr(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$reg
                            check-cast v$reg, $resolvedSubType
                        """.trimIndent()
                    } else {
                        val locals = (m.implementation!!.registerCount) - 1
                        if (locals < 2) {
                            throw PatchException("Netflix default subtitle getter $m lacks 2 local registers for high-reg fallback")
                        }
                        """
                            move-object/from16 v1, v$reg
                            move-object/from16 v0, p0
                            invoke-static {v0, v1}, $RUNTIME_CLASS->selectPreferredSubtitleFromMgr(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$reg
                            check-cast v$reg, $resolvedSubType
                        """.trimIndent()
                    }
                    m.addInstructions(i, callBlock)
                    getterHooked++
                }
            }
        }
        if (getterHooked == 0) {
            throw PatchException("Netflix nf_language_manager default audio/subtitle getters not hooked")
        }

        // 6. Configure resolved metadata once in Application.onCreate()
        val onCreate = ensureApplicationOnCreateHooked()
        val insertAt = onCreate.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onApplicationCreate"
        }.let { if (it >= 0) it + 1 else 0 }

        onCreate.addInstructions(
            insertAt,
            """
                const-string v0, "${escapeSmali("$resolvedDefaultAudioMethod|$audioCodeField|$audioTrackTypeField|$audioRankField|$audioChannelsField|$audioCompatMethod|$subCodeMethod|$subTrackTypeMethod|$audiosListField|$subsListField")}"
                invoke-static {v0}, $RUNTIME_CLASS->configureLanguageManagerPacked(Ljava/lang/String;)V
            """.trimIndent(),
        )
    }
}
