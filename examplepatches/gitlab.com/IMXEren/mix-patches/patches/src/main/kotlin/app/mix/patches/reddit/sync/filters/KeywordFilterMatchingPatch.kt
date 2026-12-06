/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.filters

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.settings.references
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.fragmentActivityPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val KEYWORD_FILTERS = "Lapp/mix/extension/syncforreddit/filters/KeywordFilters;"
private const val FILTER_LIST = "Lapp/mix/extension/syncforreddit/filters/FilterList;"
private const val FRAGMENT = "Lcom/laurencedawson/reddit_sync/ui/fragments/preferences/filters/FilterFragment;"

@Suppress("unused")
val keywordFilterMatchingPatch = patch(
    name = "Keyword filter matching",
    description = "Adds whole-word, regex and loose matching to keyword filters, with per-filter toggles and bulk editing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch, fragmentActivityPatch)

    execute {
        addResources()
        hookMatching()
        hookFilterScreen()
    }
}

private fun addResources() {
    document("res/xml/cat_filters.xml").use { document ->
        val all = document.getElementsByTagName("*")
        val keywords = (0 until all.length).map { all.item(it) as Element }
            .single { it.getAttribute("android:key") == "filters_keywords" }
        keywords.setAttribute(
            "android:summary",
            "Hide posts by title keywords. \"word\" matches a whole word, /pattern/ is a regular expression",
        )
        listOf(
            Triple(
                "morphe_keyword_filters_loose", "Loose keyword matching",
                "Keywords also match with spaces, hyphens, dots or underscores between their letters, " +
                    "and with accented or styled letters",
            ),
            Triple("morphe_keyword_filters_text", "Match keywords in post text", "Not only in titles"),
        ).reversed().forEach { (key, title, summary) ->
            document.createElement("com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference").apply {
                setAttribute("android:key", key)
                setAttribute("android:title", title)
                setAttribute("android:summary", summary)
                setAttribute("android:defaultValue", "false")
            }.let { keywords.parentNode.insertBefore(it, keywords.nextSibling) }
        }
    }
    document("res/layout/fragment_filter_row.xml").use { document ->
        val row = document.documentElement
        (row.getElementsByTagName("TextView").item(0) as Element)
            .setAttribute("android:layout_toLeftOf", "@+id/mix_filter_toggle")
        document.createElement("CheckBox").apply {
            setAttribute("android:id", "@+id/mix_filter_toggle")
            setAttribute("android:tag", "mix_filter_toggle")
            setAttribute("android:layout_width", "wrap_content")
            setAttribute("android:layout_height", "wrap_content")
            setAttribute("android:layout_alignParentRight", "true")
            setAttribute("android:layout_centerVertical", "true")
            setAttribute("android:layout_marginRight", "8.0dp")
            setAttribute("android:focusable", "false")
            setAttribute("android:visibility", "gone")
        }.let(row::appendChild)
    }
    // Several filters can be added at once, one per line, such as a copied list.
    document("res/layout/fragment_filter_add.xml").use { document ->
        (document.getElementsByTagName("EditText").item(0) as Element).apply {
            removeAttribute("android:singleLine")
            removeAttribute("android:imeOptions")
            setAttribute("android:inputType", "textMultiLine|textNoSuggestions")
            setAttribute("android:maxLines", "8")
        }
    }
    document("res/menu/filters.xml").use { document ->
        document.createElement("item").apply {
            setAttribute("android:id", "@+id/mix_filter_select")
            setAttribute("android:icon", "@drawable/ic_mode_edit_white_24dp")
            setAttribute("android:orderInCategory", "1")
            setAttribute("android:title", "Edit")
            setAttribute("app:showAsAction", "always")
        }.let(document.documentElement::appendChild)
    }
}

/** Replaces Sync's "title contains keyword" loop with [KEYWORD_FILTERS]. */
private fun hookMatching() {
    val helper = classDefBy { it.sourceFile == "FilterHelper.java" }
    val instance = helper.methods.single {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == helper.type
    }
    val list = helper.methods.single {
        AccessFlags.PUBLIC.isSet(it.accessFlags) && it.parameterTypes == listOf("I") &&
            it.returnType == "Ljava/util/ArrayList;"
    }
    val parser = mutableClassDefBy { it.sourceFile == "PostParserHelper.java" }.methods.single { method ->
        method.implementation?.instructions?.any {
            it.getReference<StringReference>()?.string == "Keyword filter excluded a post: "
        } == true
    }
    val instructions = parser.implementation!!.instructions.toList()
    val excluded = instructions.indexOfFirst {
        it.getReference<StringReference>()?.string == "Keyword filter excluded a post: "
    }
    // The keyword loop starts by getting Sync's filter lists, right after the title is read.
    val start = (excluded downTo 0).first { i ->
        instructions[i].getReference<MethodReference>()?.let { it.definingClass == helper.type && it.name == instance.name } == true
    }
    val kept = (excluded until instructions.size).first { instructions[it].opcode == Opcode.RETURN_VOID } + 1
    val title = (instructions[start - 1] as OneRegisterInstruction).registerA
    val scratch = (instructions[start + 1] as OneRegisterInstruction).registerA
    val mode = (instructions[start + 2] as OneRegisterInstruction).registerA
    val post = (start downTo 0).map { instructions[it] }.first {
        it.getReference<MethodReference>()?.let { ref ->
            ref.definingClass == "Lorg/json/JSONObject;" && ref.name == "optString"
        } == true
    }.let { (it as FiveRegisterInstruction).registerC }
    check(listOf(title, scratch, mode, post).all { it < 16 })
    parser.addInstructions(
        start,
        """
            invoke-static {}, ${helper.type}->${instance.name}()${helper.type}
            move-result-object v$scratch
            const/4 v$mode, 0x0
            invoke-virtual {v$scratch, v$mode}, ${helper.type}->${list.name}(I)Ljava/util/ArrayList;
            move-result-object v$scratch
            invoke-static {v$title, v$post, v$scratch}, $KEYWORD_FILTERS->excludes(Ljava/lang/String;Lorg/json/JSONObject;Ljava/util/List;)Z
            move-result v$scratch
            if-eqz v$scratch, :mix_keyword_kept
            return-void
        """.trimIndent(),
        ExternalLabel("mix_keyword_kept", parser.getInstruction(kept)),
    )
}

/** Adds the keyword switches and the Edit action to Sync's filter list screen. */
private fun hookFilterScreen() {
    val fragment = mutableClassDefBy(FRAGMENT)
    val modeField = fragment.fields.single { it.type == "I" }
    val accessors = fragment.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.firstOrNull() == FRAGMENT }
    val modeOf = accessors.single { it.parameterTypes.size == 1 && it.returnType == "I" }
    val itemsOf = accessors.single { it.parameterTypes.size == 1 && it.returnType == "Ljava/util/ArrayList;" }
    val helper = classDefBy { it.sourceFile == "FilterHelper.java" }
    // Sync's add and remove both take the filter text. Remove is the one calling the helper's (I, String)V.
    val (add, remove) = listOf("Z", "V").map { result ->
        fragment.methods.single { method ->
            AccessFlags.PRIVATE.isSet(method.accessFlags) && method.parameterTypes == listOf("Ljava/lang/String;") &&
                method.references().any { it.definingClass == helper.type && it.parameterTypes == listOf("I", "Ljava/lang/String;") && it.returnType == result }
        }
    }
    val (addOf, removeOf) = listOf(add, remove).map { target ->
        accessors.single { accessor ->
            accessor.parameterTypes.size == 2 && accessor.references().any { it.name == target.name && it.definingClass == FRAGMENT }
        }
    }

    // A keyword is checked before Sync saves it.
    add.addInstructions(0, "nop")
    add.addInstructions(
        0,
        """
            iget t0, p0, $FRAGMENT->${modeField.name}:I
            invoke-static {p0, t0, p1}, $KEYWORD_FILTERS->accepts(Ljava/lang/Object;ILjava/lang/String;)Z
            move-result t0
            if-nez t0, :mix_add
            return-void
        """.trimIndent(),
        ExternalLabel("mix_add", add.getInstruction(0)),
    )

    val adapter = mutableClassDefBy { it.type.startsWith(FRAGMENT.removeSuffix(";") + "$") && it.superclass == "Landroid/widget/BaseAdapter;" }
    val owner = adapter.fields.single { it.type == FRAGMENT }
    val getView = adapter.methods.single { it.name == "getView" }
    val returned = getView.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    val row = (getView.getInstruction(returned) as OneRegisterInstruction).registerA
    getView.addInstructions(
        returned,
        """
            iget-object t0, p0, ${adapter.type}->${owner.name}:$FRAGMENT
            invoke-static {t0}, $FRAGMENT->${modeOf.name}($FRAGMENT)I
            move-result t0
            invoke-static {t0, v$row}, $FILTER_LIST->bindRow(ILandroid/view/View;)V
        """.trimIndent(),
    )

    val menu = mutableClassDefBy { candidate ->
        candidate.type.startsWith(FRAGMENT.removeSuffix(";") + "$") && candidate.methods.any { it.name == "onMenuItemClick" }
    }
    val menuOwner = menu.fields.single { it.type == FRAGMENT }
    val click = menu.methods.single { it.name == "onMenuItemClick" }
    click.addInstructions(0, "nop")
    click.addInstructions(
        0,
        """
            iget-object t0, p0, ${menu.type}->${menuOwner.name}:$FRAGMENT
            invoke-static {t0, p1}, $FILTER_LIST->onMenu(Ljava/lang/Object;Landroid/view/MenuItem;)Z
            move-result t0
            if-eqz t0, :mix_menu
            return t0
        """.trimIndent(),
        ExternalLabel("mix_menu", click.getInstruction(0)),
    )

    // The bridges below call Sync's package-private accessors from another package.
    listOf(itemsOf, addOf, removeOf).forEach { it.accessFlags = it.accessFlags or AccessFlags.PUBLIC.value }
    val bridges = mutableClassDefBy(FILTER_LIST)
    val static = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
    bridges.define("itemsNative", listOf("Ljava/lang/Object;"), "Ljava/util/ArrayList;", """
        check-cast p0, $FRAGMENT
        invoke-static {p0}, $FRAGMENT->${itemsOf.name}($FRAGMENT)Ljava/util/ArrayList;
        move-result-object p0
        return-object p0
    """.trimIndent(), static)
    bridges.define("removeNative", listOf("Ljava/lang/Object;", "Ljava/lang/String;"), "V", """
        check-cast p0, $FRAGMENT
        invoke-static {p0, p1}, $FRAGMENT->${removeOf.name}(${FRAGMENT}Ljava/lang/String;)V
        return-void
    """.trimIndent(), static)
    bridges.define("addNative", listOf("Ljava/lang/Object;", "Ljava/lang/String;"), "V", """
        check-cast p0, $FRAGMENT
        invoke-static {p0, p1}, $FRAGMENT->${addOf.name}(${FRAGMENT}Ljava/lang/String;)V
        return-void
    """.trimIndent(), static)
}
