package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import java.util.logging.Logger

// Nezumi entries in Zalo's native Settings search (issue #95, part 2). Part of the always-on Nezumi core,
// not a patch of its own. Five hooks, installed ALL-OR-NOTHING (see installNezumiSearch):
//  1. index builder   (j820.h)               SearchIndex.append(nsb.d, descriptor) right before nsb.b.set(true)
//  2. settings click  (SearchSettingView.U6) SearchIndex.onClick(syn, this), return when Nezumi's
//  3. global click    (vkc.run)              SearchIndex.onClick(syn), return when Nezumi's
//  4. group icon      (j820.d)               SearchIndex.iconFor(id), optional: only the icon is lost without it
//  5. result icon     (l9n.P)                SearchIndex.iconOf(icon, syn), optional: each option's own icon
// Hooks 1-3 are required: indexing without click handling would list entries that do nothing, and click
// handling without the index is dead code. When any of them cannot be found or derived, the whole cluster
// is skipped with a patch-time warning and everything else still applies.
// Every Zalo name used (syn class, nsb index field, syn field names) is derived from the bytecode at patch
// time; see planNezumiSearch.

private val LOG: Logger = Logger.getLogger("NezumiSearch")

private const val SEARCH_INDEX = "Lapp/template/extension/zalo/settings/SearchIndex;"
private const val SEARCH_TITLE_RESOURCE = "nezumi_search_title"
private const val SEARCH_TITLE = "Nezumi"
private const val ATOMIC_BOOLEAN = "Ljava/util/concurrent/atomic/AtomicBoolean;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val MAP_TYPE = "Ljava/util/Map;"
private val SYN_CONSTRUCTOR = listOf("Z", "I", "I", "I", "I")

// j820.h(): the one-time builder of the settings search index (static, no parameters). It builds the
// atomic "built" flag check, reads the language codes array, `new syn(Z,I,I,I,I)` for every entry,
// fills each entry's per-language titles with Context.getText and finally sets the flag.
private object SearchIndexBuilderFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = ATOMIC_BOOLEAN),
        methodCall(definingClass = ATOMIC_BOOLEAN, name = "get"),
        methodCall(definingClass = "Landroid/content/res/Resources;", name = "getStringArray"),
        methodCall(name = "<init>", parameters = SYN_CONSTRUCTOR, returnType = "V"),
        methodCall(definingClass = "Landroid/content/Context;", name = "getText"),
        methodCall(definingClass = ATOMIC_BOOLEAN, name = "set"),
    ),
)

// SearchSettingView.U6(int): click on a Settings-search result. Only method of the class with this extra key.
private object SearchSettingClickFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/zviews/SearchSettingView;",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(string("EXTRA_HIGHTLIGHT_SETTING_ID")),
)

// vkc.run(): click on a global-search result (session data, bound view, "Search.Result.ClickItem",
// then a switch over the settings entry id).
private object GlobalSearchClickFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("GET_BOUND_ZALO_VIEW"),
        string("Search.Result.ClickItem"),
        string("ACTION_ON_CREATE_DIALOG_SETTING"),
    ),
)

// j820.d(int): group id to icon drawable (switch returning the zds_ic_* resource constants). Optional.
private object SearchGroupIconFingerprint : Fingerprint(
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("I"),
    // Instruction order is up to the compiler (the two early-exit ids come after the switch), so test membership.
    custom = { method, _ ->
        val icons = (method.implementation?.instructions ?: emptyList<Instruction>())
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name }.toSet()
        "zds_ic_storage_line_24" in icons && "zds_ic_help_circle_line_24" in icons
    },
)

// l9n.P(syn): binds a Settings-search result row. Only method of the row's holder; reads syn's icon field. Optional.
private object SearchResultBindFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Lcom/zing/zalo/ui/moduleview/searchsetting/SettingSearchItemModuleView;"),
        fieldAccess(opcode = Opcode.SGET, name = "icn_list_remove"),
    ),
)

private class SearchPlan(
    val builder: MutableMethod,
    val builderAnchor: Int,
    val builderIndexField: FieldReference,
    val builderRegisters: Pair<Int, Int>,
    val descriptor: String,
    val settingsClick: MutableMethod,
    val settingsClickAnchor: Int,
    val settingsClickRegisters: Pair<Int, Int>,
    val globalClick: MutableMethod,
    val globalClickAnchor: Int,
    val globalClickRegisters: Pair<Int, Int>,
    val icon: MutableMethod?,
    val iconRegister: Int?,
    val bind: MutableMethod?,
    val bindIconRead: Int,
)

private val Instruction.reference get() = (this as? ReferenceInstruction)?.reference
private val Instruction.methodRef get() = reference as? MethodReference
private val Instruction.fieldRef get() = reference as? FieldReference

/** Shell-free form of a type descriptor for `Class.forName`: `Lp/q;` -> `p.q`. */
private fun String.forName() = removePrefix("L").removeSuffix(";").replace('/', '.')

/**
 * Installs the whole search cluster, or none of it. Called once per patching run from installNezumiCore.
 * Anything the planning step cannot find or derive is a warning, not a failure.
 */
internal fun installNezumiSearch() {
    val plan = try {
        planNezumiSearch()
    } catch (failure: Exception) {
        LOG.warning("Nezumi entries in Zalo's Settings search are skipped: ${failure.message}")
        return
    }
    // Resource first: the extension skips everything when the group title is missing.
    addSearchTitleResource()

    val appended = """
        sget-object v${plan.builderRegisters.first}, ${plan.builderIndexField}
        const-string v${plan.builderRegisters.second}, "${plan.descriptor}"
        invoke-static {v${plan.builderRegisters.first}, v${plan.builderRegisters.second}}, $SEARCH_INDEX->append(Ljava/lang/Object;Ljava/lang/String;)V
    """.trimIndent()
    plan.builder.addInstructions(plan.builderAnchor, appended)

    val settingsSyn = plan.settingsClickRegisters.second
    val settingsTemp = plan.settingsClickRegisters.first
    plan.settingsClick.addInstructionsWithLabels(
        plan.settingsClickAnchor,
        """
            move-object/from16 v$settingsTemp, p0
            invoke-static {v$settingsSyn, v$settingsTemp}, $SEARCH_INDEX->onClick(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v$settingsTemp
            if-eqz v$settingsTemp, :nezumi_search_continue
            return-void
        """.trimIndent(),
        ExternalLabel("nezumi_search_continue", plan.settingsClick.getInstruction(plan.settingsClickAnchor)),
    )

    val globalSyn = plan.globalClickRegisters.second
    val globalTemp = plan.globalClickRegisters.first
    plan.globalClick.addInstructionsWithLabels(
        plan.globalClickAnchor,
        """
            invoke-static {v$globalSyn}, $SEARCH_INDEX->onClick(Ljava/lang/Object;)Z
            move-result v$globalTemp
            if-eqz v$globalTemp, :nezumi_search_continue
            return-void
        """.trimIndent(),
        ExternalLabel("nezumi_search_continue", plan.globalClick.getInstruction(plan.globalClickAnchor)),
    )

    if (plan.icon != null && plan.iconRegister != null) {
        val temp = plan.iconRegister
        plan.icon.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $SEARCH_INDEX->iconFor(I)I
                move-result v$temp
                if-eqz v$temp, :nezumi_search_original
                return v$temp
            """.trimIndent(),
            ExternalLabel("nezumi_search_original", plan.icon.getInstruction(0)),
        )
        registerTouched(PatchId.CORE, plan.icon)
    }
    if (plan.bind != null) {
        val read = plan.bind.getInstruction<TwoRegisterInstruction>(plan.bindIconRead)
        plan.bind.addInstructions(
            plan.bindIconRead + 1,
            """
                invoke-static {v${read.registerA}, v${read.registerB}}, $SEARCH_INDEX->iconOf(ILjava/lang/Object;)I
                move-result v${read.registerA}
            """.trimIndent(),
        )
        registerTouched(PatchId.CORE, plan.bind)
    }
    registerTouched(PatchId.CORE, plan.builder)
    registerTouched(PatchId.CORE, plan.settingsClick)
    registerTouched(PatchId.CORE, plan.globalClick)
}

/**
 * Read-only: finds the three required methods (and the optional icon one), derives every name the
 * descriptor needs and picks a dead register for each hook. Throws with the reason when anything is
 * missing, ambiguous or unexpected; nothing has been modified at that point.
 */
private fun planNezumiSearch(): SearchPlan {
    fun <T : Fingerprint> single(fingerprint: T, what: String) = fingerprint.matchAllOrNull().orEmpty().let {
        check(it.size == 1) { "$what: ${it.size} matches, expected 1" }
        it.single()
    }

    // ---- index builder + the syn model ----
    val builderMatch = single(SearchIndexBuilderFingerprint, "index builder")
    val builder = builderMatch.method
    val builderInstructions = builder.implementation!!.instructions.toList()
    val synType = builderInstructions.firstNotNullOfOrNull {
        it.methodRef?.takeIf { ref -> ref.name == "<init>" && ref.parameterTypes == SYN_CONSTRUCTOR }?.definingClass
    } ?: error("index builder: no syn constructor call")
    val synClass = classDefByOrNull(synType) ?: error("syn class $synType not found")
    val fields = deriveSynFields(synClass)

    // Cross-check against how the builder itself uses the model: the locale loop reads the title
    // resource id (int field) into Context.getText and stores the result into the language map.
    val loopTitleRes = builderInstructions.withIndex().firstOrNull { (index, instruction) ->
        instruction.opcode == Opcode.IGET && instruction.fieldRef?.definingClass == synType &&
            builderInstructions.getOrNull(index + 1)?.methodRef?.name == "getText"
    }?.value?.fieldRef?.name
    check(loopTitleRes == fields.titleRes) { "title resource field mismatch (ctor ${fields.titleRes}, loop $loopTitleRes)" }
    val loopMap = builderInstructions.firstOrNull {
        it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.definingClass == synType && it.fieldRef?.type == MAP_TYPE
    }?.fieldRef?.name
    check(loopMap == fields.languages) { "language map field mismatch (ctor ${fields.languages}, loop $loopMap)" }

    // The index collection: the static field (next to the built flag) of the type the builder calls
    // `add(syn)` on.
    val flagField = builderInstructions.firstNotNullOfOrNull {
        it.fieldRef?.takeIf { ref -> it.opcode == Opcode.SGET_OBJECT && ref.type == ATOMIC_BOOLEAN }
    } ?: error("index builder: built flag not found")
    val collectionType = builderInstructions.firstNotNullOfOrNull {
        it.methodRef?.takeIf { ref -> ref.parameterTypes == listOf(synType) && ref.returnType == "Z" }?.definingClass
    } ?: error("index builder: no add(syn) call")
    val indexField = builderInstructions.firstNotNullOfOrNull {
        it.fieldRef?.takeIf { ref ->
            it.opcode == Opcode.SGET_OBJECT && ref.definingClass == flagField.definingClass && ref.type == collectionType
        }
    } ?: error("index builder: index field of type $collectionType not found")

    // Insertion: between `sget-object flag` and `invoke-virtual {flag, true}, AtomicBoolean.set`. The locale loop
    // jumps to the sget, so code inserted before it would be skipped on the normal path (labels stay with the
    // original instruction); after it, every path to the set runs the append. The flag register is live
    // across the insertion, so both scratch registers must be other, dead ones.
    val setIndex = builderInstructions.indexOfFirst {
        it.methodRef?.let { ref -> ref.definingClass == ATOMIC_BOOLEAN && ref.name == "set" } == true
    }
    check(setIndex > 0 && builderInstructions[setIndex - 1].fieldRef == flagField) { "index builder: flag set not found" }
    check(builderInstructions.count { it.methodRef?.let { ref -> ref.definingClass == ATOMIC_BOOLEAN && ref.name == "set" } == true } == 1)
    val flagRegister = (builderInstructions[setIndex - 1] as OneRegisterInstruction).registerA
    val first = builder.deadRegister(setIndex, exclude = setOf(flagRegister))
        ?: error("index builder: no free register")
    val second = builder.deadRegister(setIndex, exclude = setOf(flagRegister, first))
        ?: error("index builder: no second free register")

    val descriptor = listOf(
        synType.forName(), fields.id, fields.parent, fields.title, fields.titleRes, fields.icon, fields.languages,
    ).joinToString(";")
    check(descriptor.none { it == '"' || it == '\\' || it.code > 0x7e }) { "descriptor has unsafe characters: $descriptor" }

    // ---- Settings-search click ----
    val settingsMatch = single(SearchSettingClickFingerprint, "Settings search click")
    val settingsClick = settingsMatch.method
    val settingsInstructions = settingsClick.implementation!!.instructions.toList()
    val lookup = settingsInstructions.indexOfFirst {
        it.methodRef?.let { ref -> ref.returnType == synType && ref.parameterTypes == listOf("I") } == true
    }
    check(lookup >= 0 && settingsInstructions.getOrNull(lookup + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
        "Settings search click: syn lookup not found"
    }
    val settingsSyn = (settingsInstructions[lookup + 1] as OneRegisterInstruction).registerA
    check(settingsSyn < 16) { "Settings search click: syn register out of invoke range" }
    val settingsTemp = settingsClick.deadRegister(lookup + 2, exclude = setOf(settingsSyn))
        ?: error("Settings search click: no free register")

    // ---- global-search click ----
    val globalMatch = single(GlobalSearchClickFingerprint, "global search click")
    val globalClick = globalMatch.method
    val globalInstructions = globalClick.implementation!!.instructions.toList()
    val synGets = globalInstructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IGET_OBJECT && instruction.fieldRef?.type == synType
    }
    check(synGets.size == 1) { "global search click: ${synGets.size} syn reads, expected 1" }
    val globalGet = synGets.single().index
    check(globalInstructions.subList(globalGet + 1, minOf(globalInstructions.size, globalGet + 8)).any {
        it.opcode == Opcode.IGET && it.fieldRef?.definingClass == synType && it.fieldRef?.name == fields.id
    }) { "global search click: the syn id is not read right after the syn" }
    val globalSyn = (globalInstructions[globalGet] as TwoRegisterInstruction).registerA
    check(globalSyn < 16) { "global search click: syn register out of invoke range" }
    val globalTemp = globalClick.deadRegister(globalGet + 1, exclude = setOf(globalSyn))
        ?: error("global search click: no free register")

    // ---- optional icon ----
    val iconMatch = SearchGroupIconFingerprint.matchAllOrNull().orEmpty().singleOrNull()
    val iconTemp = iconMatch?.method?.deadRegister(0, exclude = emptySet())
    if (iconMatch == null || iconTemp == null) {
        LOG.warning("Nezumi group icon hook skipped: j820.d-like icon method not found; Nezumi search results show no group icon")
    }

    // ---- optional icon of each result ----
    val bind = SearchResultBindFingerprint.matchAllOrNull().orEmpty().map { it.method }
        .singleOrNull { it.parameterTypes.map { type -> type.toString() } == listOf(synType) }
    val iconReads = bind?.implementation?.instructions.orEmpty().withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IGET && instruction.fieldRef?.definingClass == synType &&
            instruction.fieldRef?.name == fields.icon
    }
    val iconRead = iconReads.singleOrNull()?.takeIf { (_, instruction) ->
        (instruction as TwoRegisterInstruction).registerA < 16 && instruction.registerB < 16
    }
    if (iconRead == null) LOG.warning("Nezumi result icon hook skipped: Settings search results show the group icon only")

    return SearchPlan(
        builder = builder,
        builderAnchor = setIndex,
        builderIndexField = indexField,
        builderRegisters = first to second,
        descriptor = descriptor,
        settingsClick = settingsClick,
        settingsClickAnchor = lookup + 2,
        settingsClickRegisters = settingsTemp to settingsSyn,
        globalClick = globalClick,
        globalClickAnchor = globalGet + 1,
        globalClickRegisters = globalTemp to globalSyn,
        icon = iconMatch?.takeIf { iconTemp != null }?.method,
        iconRegister = iconTemp,
        bind = bind?.takeIf { iconRead != null },
        bindIconRead = iconRead?.index ?: -1,
    )
}

private class SynFields(
    val id: String, val parent: String, val title: String, val titleRes: String, val icon: String, val languages: String,
)

/**
 * Names of the syn model's fields, read from its `(ZIIII)V` constructor (`new syn(boolean, parentId, id,
 * titleRes, <analytics id>)`): the parameter stores name parent/id/titleRes; the first String store is the
 * title (initialised to ""); the first int store that is not one of the parameters is the group icon (initialised
 * to 0, set later from j820.d); the only Map field is the per-language title map.
 */
private fun deriveSynFields(synClass: ClassDef): SynFields {
    val constructor = synClass.methods.singleOrNull { it.name == "<init>" && it.parameterTypes == SYN_CONSTRUCTOR }
        ?: error("syn constructor (ZIIII)V not found")
    val implementation = constructor.implementation ?: error("syn constructor has no code")
    val instructions = implementation.instructions.toList()
    val firstParameter = implementation.registerCount - (SYN_CONSTRUCTOR.size + 1)
    val thisRegister = firstParameter
    fun storeOfParameter(index: Int): String {
        val register = firstParameter + 1 + index
        return instructions.singleOrNull {
            it.opcode == Opcode.IPUT && (it as TwoRegisterInstruction).registerA == register &&
                it.registerB == thisRegister && it.fieldRef?.type == "I"
        }?.fieldRef?.name ?: error("syn constructor: no single int store of parameter $index")
    }
    val parent = storeOfParameter(1)
    val id = storeOfParameter(2)
    val titleRes = storeOfParameter(3)
    val analytics = storeOfParameter(4)
    val title = instructions.firstOrNull { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef?.type == STRING_TYPE }
        ?.fieldRef?.name ?: error("syn constructor: no title store")
    val icon = instructions.firstOrNull {
        it.opcode == Opcode.IPUT && it.fieldRef?.type == "I" && it.fieldRef?.name !in setOf(parent, id, titleRes, analytics)
    }?.fieldRef?.name ?: error("syn constructor: no icon store")
    val maps = synClass.instanceFields.filter { it.type == MAP_TYPE }
    check(maps.size == 1) { "syn has ${maps.size} Map fields, expected 1" }
    val names = listOf(id, parent, title, titleRes, icon, maps.single().name)
    check(names.toSet().size == names.size) { "syn field names are not distinct: $names" }
    check(synClass.instanceFields.any { it.name == id && AccessFlags.FINAL.isSet(it.accessFlags) }) { "syn id field is not final" }
    return SynFields(id, parent, title, titleRes, icon, maps.single().name)
}

/** A non-parameter register below 16 that is dead from [start] on, or null. */
private fun MutableMethod.deadRegister(start: Int, exclude: Set<Int>): Int? {
    val implementation = implementation ?: return null
    var parameterRegisters = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    parameterTypes.forEach { parameterRegisters += if (it == "J" || it == "D") 2 else 1 }
    val locals = implementation.registerCount - parameterRegisters
    return (0 until minOf(locals, 16)).firstOrNull { it !in exclude && registerDeadAt(start, setOf(it)) == null }
}

private fun addSearchTitleResource() {
    val file = resourceFile("res/values/strings.xml")
    if (!file.exists()) {
        file.parentFile.mkdirs()
        file.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
    }
    document("res/values/strings.xml").use { document ->
        val strings = document.getElementsByTagName("string")
        if ((0 until strings.length).any { (strings.item(it) as Element).getAttribute("name") == SEARCH_TITLE_RESOURCE }) return@use
        document.documentElement.appendChild(document.createElement("string").apply {
            setAttribute("name", SEARCH_TITLE_RESOURCE)
            textContent = SEARCH_TITLE
        })
    }
}

/**
 * Adds [methodName] to the baked `NezumiBuildInfo.appliedFeatures()` (comma separated, no duplicates).
 * Reads the list already baked into the stub, so it accumulates over every attachNezumiSettings call of
 * the run, whatever the patch order, and needs no state of its own.
 */
internal fun bakeAppliedFeature(methodName: String) {
    val stub = mutableClassDefBy(NEZUMI_BUILD_INFO).methods.single {
        it.name == "appliedFeatures" && it.parameterTypes.isEmpty() && it.returnType == STRING_TYPE
    }
    val baked = stub.implementation!!.instructions.firstOrNull { it.opcode == Opcode.CONST_STRING }
        ?.let { (it.reference as? StringReference)?.string }.orEmpty()
    val features = baked.split(',').filter { it.isNotEmpty() }
    if (methodName in features) return
    bakeStringStub(NEZUMI_BUILD_INFO, "appliedFeatures", (features + methodName).joinToString(","))
}
