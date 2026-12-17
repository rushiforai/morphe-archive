/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/shared/SpotifyHookEngine.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room structural DEX engine for Spotify X0R:
//   - Application superclass onCreate() dynamic resolution & isApplied feature registration
//   - Structural Remote-Config List-Builder ()Z getter runtime wrapper (zero hardcoded obfuscation)
//   - Zero-reflection ProtobufList HomeStructure / BrowseStructure section filter injection

package app.zaxor.patches.spotify.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.shared.SpotifyConstants.APPLICATION_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOOKS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.RUNTIME_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

private class SpotifyPatchState {
    var appOnCreateHooked: Boolean = false
    var bootstrapClassType: String? = null
    var homeSectionsHooked: Boolean = false
    var browseSectionsHooked: Boolean = false
    val markedFeatures = mutableSetOf<String>()
    val appliedDefaults = mutableMapOf<String, String>()
    val configuredCaseMaps = mutableSetOf<String>()
    val hookedFlagMethods = mutableSetOf<String>()
}

private val spotifyStates = WeakHashMap<Any, SpotifyPatchState>()

private fun currentSpotifyState(): SpotifyPatchState = synchronized(spotifyStates) {
    spotifyStates.getOrPut(packageMetadata) { SpotifyPatchState() }
}

internal fun escapeSpotifySmali(raw: String): String = buildString(raw.length + 8) {
    for (ch in raw) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            else -> append(ch)
        }
    }
}

/**
 * Walks SpotifyApplication's superclass chain dynamically until finding the concrete onCreate()V,
 * synthesizes a register-isolated `private static zaxorBootstrap(Context)V` helper on that class
 * (so we NEVER clobber any live local register such as StrictMode$ThreadPolicy across super.onCreate()),
 * and inserts a single zero-clobber `invoke-static/range {p0 .. p0}` right after `super.onCreate()`.
 */
internal fun ensureSpotifyApplicationOnCreateHooked(): MutableMethod {
    val state = currentSpotifyState()
    val resolved = state.bootstrapClassType ?: run {
        var curType: String? = APPLICATION_CLASS
        var targetClsType: String? = null
        var depth = 0
        while (curType != null && curType != "Landroid/app/Application;" && depth++ < 8) {
            val cd = classDefByOrNull(curType) ?: break
            val m = cd.methods.firstOrNull {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" &&
                    it.implementation != null
            }
            if (m != null) {
                targetClsType = cd.type
                break
            }
            curType = cd.superclass
        }
        targetClsType
            ?: throw PatchException("Spotify Application onCreate()V not found along $APPLICATION_CLASS hierarchy")
    }
    state.bootstrapClassType = resolved
    val cls = mutableClassDefBy(resolved)
    val bootstrapName = "zaxorBootstrap"

    if (!state.appOnCreateHooked) {
        val bootstrap = ImmutableMethod(
            resolved,
            bootstrapName,
            listOf(ImmutableMethodParameter("Landroid/content/Context;", null, "ctx")),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()
        bootstrap.addInstructions(
            0,
            """
                invoke-static {p0}, $RUNTIME_CLASS->onApplicationCreate(Landroid/content/Context;)V
                return-void
            """.trimIndent(),
        )
        cls.methods.add(bootstrap)

        val onCreate = cls.methods.first {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val superIdx = onCreate.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onCreate"
        }
        val insertIdx = if (superIdx >= 0) superIdx + 1 else 0
        onCreate.addInstruction(
            insertIdx,
            "invoke-static/range {p0 .. p0}, $resolved->$bootstrapName(Landroid/content/Context;)V",
        )
        state.appOnCreateHooked = true
        return bootstrap
    }
    return cls.methods.first { it.name == bootstrapName && it.parameterTypes.size == 1 }
}

private fun indexBeforeOnApplicationCreate(bootstrap: MutableMethod): Int =
    bootstrap.instructions.indexOfFirst {
        (it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onApplicationCreate"
    }.let { if (it >= 0) it else 0 }

internal fun markSpotifyFeatureApplied(featureId: String) {
    val state = currentSpotifyState()
    if (!state.markedFeatures.add(featureId)) return
    val onCreate = ensureSpotifyApplicationOnCreateHooked()
    val insertAt = indexBeforeOnApplicationCreate(onCreate)
    onCreate.addInstructions(
        insertAt,
        """
            const-string v0, "${escapeSpotifySmali(featureId)}"
            invoke-static {v0}, $RUNTIME_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun applySpotifyDefault(key: String, value: String) {
    val state = currentSpotifyState()
    if (state.appliedDefaults[key] == value) return
    state.appliedDefaults[key] = value
    val onCreate = ensureSpotifyApplicationOnCreateHooked()
    val insertAt = indexBeforeOnApplicationCreate(onCreate)
    onCreate.addInstructions(
        insertAt,
        """
            const-string v0, "${escapeSpotifySmali("$key=$value")}"
            invoke-static {v0}, $RUNTIME_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun configureSpotifySectionCaseMap(bucket: String, fieldNumbers: Collection<Int>) {
    if (fieldNumbers.isEmpty()) return
    val csv = fieldNumbers.sorted().distinct().joinToString(",")
    val spec = "$bucket=$csv"
    val state = currentSpotifyState()
    if (!state.configuredCaseMaps.add(spec)) return
    val onCreate = ensureSpotifyApplicationOnCreateHooked()
    val insertAt = indexBeforeOnApplicationCreate(onCreate)
    onCreate.addInstructions(
        insertAt,
        """
            const-string v0, "${escapeSpotifySmali(spec)}"
            invoke-static {v0}, $RUNTIME_CLASS->configureSectionCaseMap(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Pure structural matcher: given a remote-config List() builder method's instructions,
 * extracts same-class ()Z getter method names paired with each target flag key literal.
 */
internal fun resolveFlagGettersByKeys(
    ownerType: String,
    instructions: List<Instruction>,
    flagKeys: Collection<String>,
): Set<String> {
    val found = linkedSetOf<String>()
    for (key in flagKeys) {
        val keyIdx = instructions.indexOfFirst {
            it is ReferenceInstruction && (it.reference as? StringReference)?.string == key
        }
        if (keyIdx < 0) continue
        val window = (keyIdx - 3..keyIdx + 3).filter { it in instructions.indices }
        val getter = window.firstNotNullOfOrNull { idx ->
            ((instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { it.definingClass == ownerType && it.returnType == "Z" && it.parameterTypes.isEmpty() }
                ?.name
        }
        if (getter != null) found += getter
    }
    return found
}

internal fun isFlagListBuilderWithAnyKey(m: Method, keys: Collection<String>): Boolean {
    if (m.returnType != "Ljava/util/List;" || m.parameterTypes.isNotEmpty()) return false
    val insns = m.implementation?.instructions ?: return false
    return insns.any {
        it is ReferenceInstruction && (it.reference as? StringReference)?.string in keys
    }
}

/**
 * Structurally locates Spotify remote-config flag classes matching [flagKeys] and wraps every
 * paired `()Z` getter with a live runtime toggle check (`SpotifyHooks.predicateMethod()`).
 */
internal fun hookRemoteConfigBooleanFlags(
    flagKeys: List<String>,
    predicateMethod: String,
    forceTrue: Boolean = false,
    requireAtLeast: Int = 1,
    labelPrefix: String = "zx_rc",
): Int {
    val state = currentSpotifyState()
    var patched = 0
    val forceLiteral = if (forceTrue) "0x1" else "0x0"

    classDefForEach { cd ->
        if (cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        val builder = cd.methods.firstOrNull { isFlagListBuilderWithAnyKey(it, flagKeys) } ?: return@classDefForEach
        val getters = resolveFlagGettersByKeys(cd.type, builder.implementation!!.instructions.toList(), flagKeys)
        if (getters.isEmpty()) return@classDefForEach
        val mutCls = mutableClassDefBy(cd)
        for (getterName in getters) {
            val sig = "${cd.type}->$getterName"
            if (!state.hookedFlagMethods.add("$sig:$predicateMethod")) continue
            val m = mutCls.methods.firstOrNull {
                it.name == getterName && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
            } ?: continue
            if ((m.implementation?.registerCount ?: 0) < 2) {
                throw PatchException("Not enough registers in remote-config getter $sig")
            }
            val origEntry = m.getInstruction(0)
            val lbl = "${labelPrefix}_${patched}"
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
                    move-result v0
                    if-eqz v0, :$lbl
                    const/4 v0, $forceLiteral
                    return v0
                """.trimIndent(),
                ExternalLabel(lbl, origEntry),
            )
            patched++
        }
    }
    if (patched < requireAtLeast) {
        throw PatchException("Expected at least $requireAtLeast remote-config flag getters for $flagKeys, patched $patched")
    }
    return patched
}

// ---- HomeStructure & BrowseStructure Zero-Reflection ProtobufList Filter ----

private const val CASITA_HOME = "Lcom/spotify/casita/v1/resolved/HomeStructure;"
private const val CASITA_SECTION = "Lcom/spotify/casita/v1/resolved/Section;"
private const val BROWSITA_BROWSE = "Lcom/spotify/browsita/v1/resolved/BrowseStructure;"
private const val BROWSITA_SECTION = "Lcom/spotify/browsita/v1/resolved/Section;"

private val HOME_AD_PROMO_FIELDS = setOf(
    "IMAGE_BRAND_AD_FIELD_NUMBER", "VIDEO_BRAND_AD_FIELD_NUMBER",
    "PROMOTION_V1_FIELD_NUMBER", "PROMOTION_V3_FIELD_NUMBER",
    "PREVIEW_PROMOTION_CAROUSEL_FIELD_NUMBER", "AUDIO_PROMO_FIELD_NUMBER",
    "VIDEO_PROMO_FIELD_NUMBER", "PLAY_LINK_PROMO_FIELD_NUMBER",
    "BANNER_FIELD_NUMBER", "BANNER_WITH_ANIMATIONS_FIELD_NUMBER",
    "FULL_BLEED_BANNER_FIELD_NUMBER", "INLINE_CARD_FIELD_NUMBER",
    "CALL_TO_ACTION_FIELD_NUMBER", "CAMPAIGN_LINK_CAROUSEL_FIELD_NUMBER",
)
private val HOME_WATCH_STORY_FIELDS = setOf(
    "WATCH_FEED_FIELD_NUMBER", "VIDEO_CAROUSEL_FIELD_NUMBER",
    "TOP_STORY_CAROUSEL_FIELD_NUMBER", "TOP_STORY_FEED_CARD_FIELD_NUMBER",
)
private val HOME_CONCERT_FIELDS = setOf("CONCERT_CAMPAIGN_FIELD_NUMBER", "LIVE_EVENT_FIELD_NUMBER")
private val HOME_PODCAST_HERO_FIELDS = setOf("PODCAST_HERO_CAROUSEL_FIELD_NUMBER")

private val BROWSE_AD_PROMO_FIELDS = setOf(
    "BRAND_ADS_FIELD_NUMBER", "PROMOTION_V1_FIELD_NUMBER", "PROMOTION_V3_FIELD_NUMBER",
    "PREVIEW_PROMOTION_CAROUSEL_FIELD_NUMBER", "AUDIO_PROMO_FIELD_NUMBER",
    "VIDEO_PROMO_FIELD_NUMBER", "PLAY_LINK_PROMO_FIELD_NUMBER",
)
private val BROWSE_WATCH_STORY_FIELDS = setOf("WATCH_FEED_FIELD_NUMBER")

private fun readIntFieldNumbers(cd: ClassDef, names: Set<String>): List<Int> =
    cd.staticFields.mapNotNull { f ->
        if (f.name in names) (f.initialValue as? IntEncodedValue)?.value else null
    }

/**
 * Clean-room zero-reflection filter on `HomeStructure.sections_` (`ProtobufList<Section>`).
 * Resolves `sections_`, `featureTypeCase_`, `*_FIELD_NUMBER`, and `ProtobufList.mutableCopyWithCapacity(I)`
 * structurally from DEX, then injects a synthetic static filter helper so `getSectionsList()` keeps
 * its original 1-register frame and returns a genuine `ProtobufList` subtype.
 */
internal fun ensureHomeSectionsFiltered() {
    val state = currentSpotifyState()
    if (state.homeSectionsHooked) return
    val sectionDef = classDefByOrNull(CASITA_SECTION)
        ?: throw PatchException("Spotify Home Section proto not found: $CASITA_SECTION")
    configureSpotifySectionCaseMap("home_ads", readIntFieldNumbers(sectionDef, HOME_AD_PROMO_FIELDS))
    configureSpotifySectionCaseMap("home_watch", readIntFieldNumbers(sectionDef, HOME_WATCH_STORY_FIELDS))
    configureSpotifySectionCaseMap("home_concerts", readIntFieldNumbers(sectionDef, HOME_CONCERT_FIELDS))
    configureSpotifySectionCaseMap("home_podcast", readIntFieldNumbers(sectionDef, HOME_PODCAST_HERO_FIELDS))

    injectProtobufSectionFilter(
        structureClass = CASITA_HOME,
        sectionClass = CASITA_SECTION,
        caseFieldName = "featureTypeCase_",
        activePredicate = "isHomeSectionFilterActive",
        hidePredicate = "shouldHideHomeSection",
    )
    state.homeSectionsHooked = true
}

internal fun ensureBrowseSectionsFiltered() {
    val state = currentSpotifyState()
    if (state.browseSectionsHooked) return
    val sectionDef = classDefByOrNull(BROWSITA_SECTION)
        ?: throw PatchException("Spotify Browse Section proto not found: $BROWSITA_SECTION")
    configureSpotifySectionCaseMap("browse_ads", readIntFieldNumbers(sectionDef, BROWSE_AD_PROMO_FIELDS))
    configureSpotifySectionCaseMap("browse_watch", readIntFieldNumbers(sectionDef, BROWSE_WATCH_STORY_FIELDS))

    injectProtobufSectionFilter(
        structureClass = BROWSITA_BROWSE,
        sectionClass = BROWSITA_SECTION,
        caseFieldName = "sectionTypeCase_",
        activePredicate = "isBrowseSectionFilterActive",
        hidePredicate = "shouldHideBrowseSection",
    )
    state.browseSectionsHooked = true
}

private fun injectProtobufSectionFilter(
    structureClass: String,
    sectionClass: String,
    caseFieldName: String,
    activePredicate: String,
    hidePredicate: String,
) {
    // 1. Make Section's case int field public so our injected helper reads it with zero reflection.
    val sectionMut = mutableClassDefByOrNull(sectionClass)
        ?: throw PatchException("Section class missing: $sectionClass")
    val caseField = sectionMut.fields.firstOrNull { it.name == caseFieldName && it.type == "I" }
        ?: throw PatchException("Field $caseFieldName:I not found on $sectionClass")
    caseField.accessFlags = (caseField.accessFlags and AccessFlags.PRIVATE.value.inv() and AccessFlags.PROTECTED.value.inv()) or
        AccessFlags.PUBLIC.value

    // 2. Locate `sections_` field + getter method on Structure class.
    val structMut = mutableClassDefByOrNull(structureClass)
        ?: throw PatchException("Structure class missing: $structureClass")
    val sectionsField = structMut.fields.firstOrNull { it.name == "sections_" }
        ?: throw PatchException("Field sections_ not found on $structureClass")
    val listType = sectionsField.type

    val listIface = classDefByOrNull(listType)
        ?: throw PatchException("ProtobufList interface $listType not found")
    val mutableCopyMethod = listIface.methods.firstOrNull {
        it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "I" && it.returnType == listType
    } ?: throw PatchException("ProtobufList mutableCopyWithCapacity(I)$listType not found on $listType")

    val getter = structMut.methods.firstOrNull { m ->
        m.parameterTypes.isEmpty() && m.returnType == listType &&
            m.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "sections_"
            } == true
    } ?: throw PatchException("sections_ getter not found on $structureClass")

    // 3. Synthesize `private static zaxorFilterSections(listType)listType` with 7 registers (v0..v5 + p0=v6).
    val helperName = "zaxorFilterSections"
    val helperImpl = MutableMethodImplementation(7)
    val helper = ImmutableMethod(
        structureClass,
        helperName,
        listOf(ImmutableMethodParameter(listType, null, "list")),
        listType,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        helperImpl,
    ).toMutable()

    helper.addInstructions(
        0,
        """
            if-eqz p0, :zx_ret_orig
            :zx_try_start
            invoke-static {}, $HOOKS_CLASS->$activePredicate()Z
            move-result v0
            if-eqz v0, :zx_ret_orig
            invoke-interface {p0}, Ljava/util/List;->size()I
            move-result v0
            if-lez v0, :zx_ret_orig
            add-int/lit8 v5, v0, 0x1
            invoke-interface {p0, v5}, $listType->${mutableCopyMethod.name}(I)$listType
            move-result-object v1
            if-eqz v1, :zx_ret_orig
            add-int/lit8 v2, v0, -0x1
            :zx_loop
            if-ltz v2, :zx_ret_copy
            invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v3
            instance-of v4, v3, $sectionClass
            if-eqz v4, :zx_next
            check-cast v3, $sectionClass
            iget v4, v3, $sectionClass->$caseFieldName:I
            invoke-static {v4}, $HOOKS_CLASS->$hidePredicate(I)Z
            move-result v4
            if-eqz v4, :zx_next
            invoke-interface {v1, v2}, Ljava/util/List;->remove(I)Ljava/lang/Object;
            :zx_next
            add-int/lit8 v2, v2, -0x1
            goto :zx_loop
            :zx_ret_copy
            invoke-interface {v1}, Ljava/util/List;->size()I
            move-result v0
            if-lez v0, :zx_ret_orig
            :zx_try_end
            .catchall {:zx_try_start .. :zx_try_end} :zx_ret_orig
            return-object v1
            :zx_ret_orig
            return-object p0
        """.trimIndent(),
    )
    structMut.methods.add(helper)

    // 4. Route `return-object v0` inside getter through zaxorFilterSections (uses only v0 -> 1-register safe!).
    val insns = getter.instructions.toList()
    for (idx in insns.indices.reversed()) {
        if (insns[idx].opcode != Opcode.RETURN_OBJECT) continue
        val reg = (insns[idx] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        getter.addInstructions(
            idx,
            """
                invoke-static {v$reg}, $structureClass->$helperName($listType)$listType
                move-result-object v$reg
            """.trimIndent(),
        )
    }
}

internal fun Document.spotifyEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}
