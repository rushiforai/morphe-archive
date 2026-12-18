package tutto.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI = "Lorg/ungoogled/ui/"
private const val PLACE = "${UI}SavedStore\$Place;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val CONTEXT = "Landroid/content/Context;"

private fun requireCompatible(ok: Boolean, reason: String) {
    if (!ok) throw PatchException("Tutto Enhancements: $reason. Use the supported Maps version with " +
        "bearinmind patches and Offline saved places enabled; do not enable a microG variant.")
}

private fun BytecodePatchContext.method(owner: String, name: String, result: String, vararg params: String): MutableMethod {
    val matches = mutableClassDefByOrNull(owner)?.methods?.filter {
        it.name == name && it.returnType == result && it.parameterTypes.map(CharSequence::toString) == params.toList()
    }.orEmpty()
    requireCompatible(matches.size == 1, "Required method changed: $owner->$name")
    return matches.single()
}

private fun BytecodePatchContext.field(owner: String, name: String, type: String) {
    requireCompatible(classDefByOrNull(owner)?.fields?.any { it.name == name && it.type == type } == true,
        "Required field changed: $owner->$name")
}

private fun Method.calls(owner: String, name: String? = null) = implementation?.instructions?.any {
    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
    ref?.definingClass == owner && (name == null || ref.name == name)
} == true

private fun BytecodePatchContext.checkBindings() {
    requireCompatible(classDefByOrNull("${UI}SavedStore;") != null, "Local saved extension is missing")
    val microg = classDefByOrNull("${UI}Shapes;")?.methods?.singleOrNull { it.name == "microgPatched" }
    if (microg != null) requireCompatible(
        (microg.implementation?.instructions?.firstOrNull() as? NarrowLiteralInstruction)?.narrowLiteral == 0,
        "The microG variant is not supported")

    // Merely finding SavedStore is insufficient: upstream includes it even when saving is disabled.
    var savingEnabled = false
    classDefForEach { c ->
        if (!savingEnabled && !c.type.startsWith(UI))
            savingEnabled = c.methods.any { it.calls("${UI}SavedPlaces;", "save") }
    }
    requireCompatible(savingEnabled, "Offline saved places was not applied")
    val store = "${UI}SavedStore;"
    field(store, "home", PLACE); field(store, "work", PLACE)
    field(PLACE, "lat", "D"); field(PLACE, "lng", "D")
    method(store, "load", "V", CONTEXT)
}

/** Calls [helper]'s resume/pause from Local saved's activity callbacks. */
private fun BytecodePatchContext.hookLifecycle(helper: String) {
    for ((event, action) in listOf("Resumed" to "resume", "Paused" to "pause", "Destroyed" to "pause")) {
        val m = method("${UI}SavedPlaces\$Front;", "onActivity$event", "V", ACTIVITY)
        // LocalMarkers and LocalLabels were 1.3.x helpers that already drew labels.
        requireCompatible(!m.calls(helper) && !m.calls("${UI}LocalMarkers;") && !m.calls("${UI}LocalLabels;"),
            "The input already contains our enhancements; start from the original APK")
        m.addInstructions(0, """
            invoke-static {p1}, $helper->$action($ACTIVITY)V
        """)
    }
}

private val maps = Compatibility(name = "Google Maps", packageName = "com.google.android.apps.maps",
    apkFileType = ApkFileType.APKM, appIconColor = 0xFFFFFF,
    targets = listOf(AppTarget(version = "26.44.06.1006895251")))

// Unnamed: merges our helper DEX once, whichever of the patches below are selected.
private val tuttoExtensionPatch = bytecodePatch {
    extendWith("extensions/tutto.mpe")
}

@Suppress("unused")
val tuttoEnhancementsPatch = bytecodePatch(
    name = "Home and Work shortcuts",
    description = "Adds Home and Work shortcut chips beside Maps' category carousel, with clean Back " +
        "navigation. Select alongside bearinmind's Offline saved places, which draws saved places, " +
        "labels and starred places on the map. Built for bearinmind 2.10.4 and Maps " +
        "26.44.06.1006895251. Does not support the microG variants.",
    default = true,
) {
    compatibleWith(maps)
    dependsOn(tuttoExtensionPatch)
    // A cross-source dependsOn would bundle/execute another copy of upstream patches.
    // Finalize runs after ALL execute blocks; validate upstream ABI before touching its methods.
    finalize {
        checkBindings()
        method("${UI}SavedPlaces;", "directions", "V", CONTEXT, PLACE)
        hookLifecycle("${UI}HomeWorkShortcuts;")
    }
}

@Suppress("unused")
val labelSuggestionsPatch = bytecodePatch(
    name = "Label search suggestions",
    description = "Shows your Local saved places above Maps' search suggestions: while you type, matching " +
        "Home, Work and labels, saved places (by name, note or category) and recent places. Nothing is added " +
        "while the search box is empty. Case and accents are ignored and nothing " +
        "is sent to Google. Tap one to open the place, or in directions to set the stop being edited. Select " +
        "alongside bearinmind's Offline saved places. Built for bearinmind 2.10.4 and Maps 26.44.06.1006895251. " +
        "Does not support the microG variants.",
    default = true,
) {
    compatibleWith(maps)
    dependsOn(tuttoExtensionPatch)
    finalize {
        checkBindings()
        val store = "${UI}SavedStore;"
        field(store, "labels", "Ljava/util/Map;"); field(store, "lists", "Ljava/util/Map;")
        field(store, "places", "Ljava/util/Map;")
        for (name in listOf("name", "ftid", "note", "category")) field(PLACE, name, "Ljava/lang/String;")
        field(PLACE, "lists", "Ljava/util/Set;")
        method(PLACE, "located", "Z"); method(PLACE, "<init>", "V")
        val history = "${UI}HistoryStore;"
        val entry = "${UI}HistoryStore\$Entry;"
        method(history, "enabled", "Z", CONTEXT); method(history, "load", "V", CONTEXT)
        method(history, "newestFirst", "Ljava/util/List;")
        for (name in listOf("ftid", "name", "category")) field(entry, name, "Ljava/lang/String;")
        field(entry, "lat", "D"); field(entry, "lng", "D")
        // A tapped row is submitted through Maps' search box; these turn its text into the place.
        method("${UI}SavedPlaces;", "searchLabel", "Z", "Ljava/lang/String;")
        method("${UI}SavedPlaces;", "labelWaypoint", "V", "Ljava/lang/Object;", "Ljava/lang/String;")
        // Both look the text up here: a saved or recent place just tapped answers first.
        val labelled = method(store, "labelled", PLACE, "Ljava/lang/String;")
        val helper = "${UI}LabelSuggestions;"
        requireCompatible(!labelled.calls(helper), "The input already contains our enhancements; start from the original APK")
        requireCompatible((labelled.implementation?.registerCount ?: 0) > 1, "Required method changed: $store->labelled")
        labelled.addInstructionsWithLabels(0, """
            invoke-static {p0}, $helper->picked(Ljava/lang/String;)$PLACE
            move-result-object v0
            if-eqz v0, :original
            return-object v0
        """, ExternalLabel("original", labelled.getInstruction(0)))
        hookLifecycle(helper)
    }
}

private const val SEARCH_RESULT_MERGE = "SearchResult#merge called with deserialized searchResult."

@Suppress("unused")
val sponsoredResultsPatch = bytecodePatch(
    name = "Hide sponsored results",
    description = "Hides the sponsored places that bearinmind's Hide ads and clutter (2.10.4) still lets through: " +
        "the \"Sponsored\" card at the top of search results (often with a \"Visit Site\" ad) and its square pin on the " +
        "map, whose tap opens a \"Sponsored\" place sheet. Follows the Customization screen's Hide sponsored content " +
        "switch and needs Hide ads and clutter. Untick it once bearinmind hides these itself. Built for bearinmind " +
        "2.10.4 and Maps 26.44.06.1006895251.",
    default = true,
) {
    compatibleWith(maps)
    // Edits what bearinmind's Hide ads and clutter adds while it executes, so this runs after it.
    finalize {
        val shapes = "${UI}Shapes;"
        field(shapes, "HIDE_ADS", "Z")
        var resultType: String? = null
        classDefForEach { c ->
            if (resultType == null && c.methods.any { m -> m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == SEARCH_RESULT_MERGE } == true })
                resultType = c.type
        }
        requireCompatible(resultType != null, "Maps' search result class not found")
        val result = mutableClassDefBy(resultType!!)
        requireCompatible(result.methods.none { it.name == "tuttoDropSponsored" }, "The input already contains our enhancements; start from the original APK")
        // The results screen draws the response's rows. bearinmind's filter (uaDropAds) drops the ad rows
        // (oneof case 5) from the rows getter; sponsored listings come as another case and pass through.
        val dropAds = result.methods.singleOrNull { it.name == "uaDropAds" }
        requireCompatible(dropAds != null, "Hide sponsored results needs bearinmind's Hide ads and clutter")
        val dropCode = dropAds!!.implementation!!.instructions.toList()
        val row = dropCode.firstNotNullOfOrNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type
                ?.takeIf { insn.opcode == Opcode.INSTANCE_OF }
        }
        val case = dropCode.firstNotNullOfOrNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { insn.opcode == Opcode.IGET && it.definingClass == row && it.type == "I" }
        }
        requireCompatible(row != null && case != null, "bearinmind's sponsored row filter changed")
        // The sponsored listing's case: Maps' ad list walks the rows and, besides the ad case (5), reads one
        // other case (10, a sponsored listing) for its ad logging.
        // (the ad list, as bearinmind finds it: an instance method `List adList(response, results)` building an ImmutableList)
        val adLists = result.methods.filter { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Ljava/util/List;" && m.parameterTypes.size == 2 &&
                m.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                    r.definingClass == "Lcom/google/common/collect/ImmutableList;" && r.name == "builder" } == true } == true
        }
        requireCompatible(adLists.size == 1, "Maps' sponsored placemark list changed (found ${adLists.size})")
        val cases = adLists.flatMap { m ->
            val code = m.implementation?.instructions?.toList() ?: return@flatMap emptyList()
            code.indices.mapNotNull { i ->
                val read = (code[i] as? ReferenceInstruction)?.reference as? FieldReference
                if (code[i].opcode != Opcode.IGET || read?.definingClass != row || read?.name != case?.name) return@mapNotNull null
                (i + 1 until minOf(code.size, i + 4)).firstNotNullOfOrNull { j ->
                    (code[j] as? NarrowLiteralInstruction)?.narrowLiteral?.takeIf {
                        code[j].opcode in listOf(Opcode.CONST_4, Opcode.CONST_16) && code.getOrNull(j + 1)?.opcode in listOf(Opcode.IF_NE, Opcode.IF_EQ)
                    }
                }
            }
        }.filter { it != 5 }.distinct()
        requireCompatible(cases == listOf(10), "Maps' sponsored listing row changed (cases $cases)")
        val getter = result.methods.filter { m -> m.parameterTypes.isEmpty() && m.returnType == "Ljava/util/List;" &&
            m.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "uaDropAds" } == true }
        requireCompatible(getter.size == 1, "bearinmind's rows getter changed (found ${getter.size})")
        val list = "Ljava/util/List;"
        result.methods.add(ImmutableMethod(
            result.type, "tuttoDropSponsored", listOf(ImmutableMethodParameter(list, null, null)), list,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(6),
        ).toMutable().apply {
            addInstructions(0, """
                sget-boolean v0, $shapes->HIDE_ADS:Z
                if-eqz v0, :keep
                if-eqz p0, :keep
                new-instance v1, Ljava/util/ArrayList;
                invoke-direct { v1 }, Ljava/util/ArrayList;-><init>()V
                invoke-interface { p0 }, $list->iterator()Ljava/util/Iterator;
                move-result-object v2
                :loop
                invoke-interface { v2 }, Ljava/util/Iterator;->hasNext()Z
                move-result v0
                if-eqz v0, :done
                invoke-interface { v2 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v3
                instance-of v0, v3, $row
                if-eqz v0, :add
                move-object v4, v3
                check-cast v4, $row
                iget v0, v4, $row->${case!!.name}:I
                const/16 v4, 0xa
                if-eq v0, v4, :loop
                :add
                invoke-interface { v1, v3 }, $list->add(Ljava/lang/Object;)Z
                goto :loop
                :done
                invoke-static { v1 }, Lcom/google/common/collect/ImmutableList;->copyOf(Ljava/util/Collection;)Lcom/google/common/collect/ImmutableList;
                move-result-object v1
                return-object v1
                :keep
                return-object p0
            """)
        })
        val rows = getter.single()
        val returns = rows.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
        for (r in returns.reversed()) {
            val insn = rows.implementation!!.instructions.elementAt(r)
            requireCompatible(insn.location.labels.isEmpty(), "bearinmind's rows getter changed (branch to its return)")
            val reg = (insn as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
            rows.addInstructions(r, """
                invoke-static/range { v$reg .. v$reg }, ${result.type}->tuttoDropSponsored($list)$list
                move-result-object v$reg
            """)
        }
        hideSponsoredPins(shapes)
    }
}

/** The map label extension that marks a label as a local ad (field 25000003 of the label style). */
private const val AD_LABEL_EXTENSION = 25000003

/**
 * The sponsored listing's map pin (a square pin, its tap opens a "Sponsored" place sheet) is an ordinary map label:
 * the labeler hands each label proto to one factory, which builds the drawn label and returns null for a label it
 * can't draw; every caller then drops it. Labels carrying the local-ad style extension get null while hiding ads.
 */
private fun BytecodePatchContext.hideSponsoredPins(shapes: String) {
    // The extension: `ext = newSingularGeneratedExtension(container, default, ..., 25000003, ...)` in a static initializer.
    var adExtension: FieldReference? = null
    var container: String? = null
    var adExtensions = 0
    classDefForEach { c ->
        val init = c.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        val code = init.implementation?.instructions?.toList() ?: return@classDefForEach
        for (i in code.indices) {
            if ((code[i] as? NarrowLiteralInstruction)?.narrowLiteral != AD_LABEL_EXTENSION || code[i].opcode != Opcode.CONST) continue
            val call = (i + 1 until minOf(code.size, i + 4)).firstOrNull { j ->
                ((code[j] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "newSingularGeneratedExtension"
            } ?: continue
            val store = code.getOrNull(call + 2)?.takeIf { it.opcode == Opcode.SPUT_OBJECT } ?: continue
            adExtension = (store as ReferenceInstruction).reference as FieldReference
            // (its first argument, the style's default instance, is read first)
            container = (i - 6 until i).firstNotNullOfOrNull { j ->
                ((code.getOrNull(j) as? ReferenceInstruction)?.reference as? FieldReference)
                    ?.takeIf { code[j].opcode == Opcode.SGET_OBJECT && it.definingClass == it.type }?.type
            }
            adExtensions++
        }
    }
    requireCompatible(adExtensions == 1 && container != null, "Maps' local-ad label style changed (found $adExtensions)")
    val ext = adExtension!!
    // Maps' own has-extension test on a label style: `checkIsLite(ext); style.verify(ext); style.extensions.has(ext.descriptor)`.
    data class HasExtension(val checkIsLite: MethodReference, val verify: MethodReference, val extensions: FieldReference,
                            val descriptor: FieldReference, val has: MethodReference)
    val tests = mutableSetOf<HasExtension>()
    val readers = mutableListOf<Pair<String, Method>>()
    classDefForEach { c ->
        for (m in c.methods) {
            val code = m.implementation?.instructions?.toList() ?: continue
            for (i in 0 until code.size - 6) {
                val read = (code[i] as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (code[i].opcode != Opcode.SGET_OBJECT || read.definingClass != ext.definingClass || read.name != ext.name) continue
                val refs = (1..6).map { (code[i + it] as? ReferenceInstruction)?.reference }
                val ops = (1..6).map { code[i + it].opcode }
                if (ops != listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.IGET_OBJECT,
                        Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL)) continue
                val has = refs[5] as MethodReference
                if (has.returnType != "Z") continue
                tests += HasExtension(refs[0] as MethodReference, refs[2] as MethodReference, refs[3] as FieldReference,
                    refs[4] as FieldReference, has)
                readers += c.type to m
            }
        }
    }
    requireCompatible(tests.size == 1, "Maps' label style extension test changed (found ${tests.size})")
    val test = tests.single()
    // The drawn label that styles a local ad: its constructor takes the label proto first and tests the extension.
    val wrappers = readers.filter { (_, m) -> m.name == "<init>" && m.parameterTypes.isNotEmpty() }.map { it.first }.distinct()
    requireCompatible(wrappers.size == 1, "Maps' ad label style reader changed (found $wrappers)")
    val wrapper = wrappers.single()
    val label = classDefByOrNull(wrapper)!!.methods.single { it.name == "<init>" && it.implementation?.instructions?.any { insn ->
        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let { it.definingClass == ext.definingClass && it.name == ext.name } == true
    } == true }.parameterTypes[0].toString()
    // The label's style: its field of the extension's container type.
    val styles = classDefByOrNull(label)!!.fields.filter { f -> f.type == container }
    requireCompatible(styles.size == 1, "Maps' label style field changed (found ${styles.size})")
    val style = styles.single()
    // The factory: builds the drawn label (this one among others) from the label proto, null when it can't.
    val factories = mutableListOf<Pair<String, Method>>()
    classDefForEach { c ->
        for (m in c.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.firstOrNull()?.toString() != label || !m.returnType.startsWith("L")) continue
            if (m.implementation?.instructions?.any { it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.TypeReference).type == wrapper } == true)
                factories += c.type to m
        }
    }
    requireCompatible(factories.size == 1, "Maps' map label factory changed (found ${factories.size})")
    val (owner, found) = factories.single()
    val factory = mutableClassDefBy(owner).methods.single { it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType }
    val impl = factory.implementation!!
    requireCompatible(impl.registerCount - (factory.parameterTypes.size + 1) >= 2, "Maps' map label factory has no free registers")
    requireCompatible(impl.instructions.none { insn -> ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "HIDE_ADS" },
        "The input already contains our enhancements; start from the original APK")
    factory.addInstructionsWithLabels(0, """
        sget-boolean v0, $shapes->HIDE_ADS:Z
        if-eqz v0, :tutto_draw
        move-object/from16 v0, p1
        iget-object v0, v0, $label->${style.name}:${style.type}
        if-eqz v0, :tutto_draw
        sget-object v1, ${ext.definingClass}->${ext.name}:${ext.type}
        invoke-static { v1 }, ${test.checkIsLite.definingClass}->${test.checkIsLite.name}(${test.checkIsLite.parameterTypes.joinToString("")})${test.checkIsLite.returnType}
        move-result-object v1
        invoke-virtual { v0, v1 }, ${test.verify.definingClass}->${test.verify.name}(${test.verify.parameterTypes.joinToString("")})${test.verify.returnType}
        iget-object v0, v0, ${test.extensions.definingClass}->${test.extensions.name}:${test.extensions.type}
        iget-object v1, v1, ${test.descriptor.definingClass}->${test.descriptor.name}:${test.descriptor.type}
        invoke-virtual { v0, v1 }, ${test.has.definingClass}->${test.has.name}(${test.has.parameterTypes.joinToString("")})Z
        move-result v0
        if-eqz v0, :tutto_draw
        const/4 v0, 0x0
        return-object v0
    """, ExternalLabel("tutto_draw", impl.instructions.first()))
}
