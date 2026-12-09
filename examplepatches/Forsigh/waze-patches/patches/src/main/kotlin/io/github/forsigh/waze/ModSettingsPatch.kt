package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE
import org.w3c.dom.Element

/** The runtime half of Alert distances, shipped as an extension dex. */
internal const val ALERT_DISTANCES_EXT = "Lio/github/forsigh/waze/extension/alertdistances/AlertDistances;"
internal const val ALERT_DISTANCES_MPE = "extensions/waze/alert-distances.mpe"
private const val SHEET_ACTIVITY = "io.github.forsigh.waze.extension.alertdistances.AlertDistancesActivity"

/*
 * Waze 5.29's settings tree. A page or section is a group (`tree.g`) built from an id and a list of
 * rows; every node (`tree.f`) keeps its id and hands its view out through `k(page)`; the plain row
 * (`tree.d.i`) is the one Waze uses for a title with a subtitle; the page entry (`tree.d.o`) is a row
 * with an icon (`tree.b` from a Drawable, `tree.c.a` for none) that opens a page of its own rows;
 * `bh.d(String)` turns a raw string into Waze's text type. Checked by shape
 * at patch time: a build that moved them fails here, not on the device.
 */
private const val SETTINGS_GROUP = "Lcom/waze/settings/tree/g;"
private const val SETTINGS_NODE = "Lcom/waze/settings/tree/f;"
private const val PLAIN_ROW = "Lcom/waze/settings/tree/d/i;"
private const val PAGE = "Lcom/waze/settings/tree/d/o;"
private const val PAGE_TYPE = "Lcom/waze/settings/bi;"
private const val ICON = "Lcom/waze/settings/tree/d;"
private const val DRAWABLE_ICON = "Lcom/waze/settings/tree/b;"
private const val NO_ICON = "Lcom/waze/settings/tree/c;"
private const val TEXT = "Lcom/waze/ui/aa/n;"
private const val TEXT_FACTORY = "Lcom/waze/ui/x/bh;"

/** The sheet is an activity; extensions ship no manifest, so it is declared here. */
private val modSettingsSheetPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", SHEET_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            })
        }
    }
}

/**
 * The "Mod settings" entry of Waze's main settings page, right below Voice & sound: a row with its own
 * icon, like Voice & sound, opening a page that holds the Alert distances row, which opens its sheet.
 * Not a row of its own: Alert distances depends on it.
 *
 * 5.29 only: on 5.28 (told apart by [hasPartnerModel529], the check the audio-partner rows use) it
 * changes nothing, and Alert distances keeps its fixed, patch-time values there.
 *
 * Three hooks:
 * - every settings group passes its id and rows through `children()`, which adds the entry to the
 *   main page;
 * - the entry, its page and its rows are Waze's own (`newPage`, `newRow` stubs), so Waze draws and
 *   navigates them like its own, in every language and theme;
 * - every row view passes through `decorate()`, which gives ours (found by the id Waze tags it with) a
 *   tap that opens the sheet instead of Waze's navigation to a page that does not exist.
 */
internal val modSettingsPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_WAZE)
    dependsOn(modSettingsSheetPatch)
    extendWith(ALERT_DISTANCES_MPE)

    execute {
        if (!hasPartnerModel529()) {
            println("modSettingsPatch: not Waze 5.29 - no Mod settings entry")
            return@execute
        }
        val extension = mutableClassDefBy(ALERT_DISTANCES_EXT)

        val factory = mutableClassDefBy(TEXT_FACTORY).methods.firstOrNull {
            it.name == "d" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && it.returnType == TEXT
        } ?: throw PatchException("modSettingsPatch: $TEXT_FACTORY.d(String) is gone")
        val text = "$TEXT_FACTORY->${factory.name}(Ljava/lang/String;)$TEXT"

        val rowParameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", TEXT, TEXT, "Lcom/waze/settings/tree/d;", "I")
        requireConstructor(PLAIN_ROW, rowParameters)
        // i(id, analytic, title, subtitle, icon, mask): mask 16 = Waze's default (no) icon.
        extension.replaceStub(
            "newRow", 7,
            """
                invoke-static {p1}, $text
                move-result-object v3
                const/4 v4, 0x0
                if-eqz p2, :plain
                invoke-static {p2}, $text
                move-result-object v4
                :plain
                new-instance v0, $PLAIN_ROW
                move-object v1, p0
                move-object v2, v1
                const/4 v5, 0x0
                const/16 v6, 0x10
                invoke-direct/range {v0 .. v6}, $PLAIN_ROW-><init>(${rowParameters.joinToString("")})V
                return-object v0
            """,
        )

        val pageParameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", TEXT, ICON, PAGE_TYPE, "Ljava/util/List;")
        requireConstructor(PAGE, pageParameters)
        requireConstructor(DRAWABLE_ICON, listOf("Landroid/graphics/drawable/Drawable;"))
        mutableClassDefBy(NO_ICON).fields.firstOrNull { it.name == "a" && it.type == NO_ICON }
            ?: throw PatchException("modSettingsPatch: $NO_ICON.a (no icon) is gone")
        mutableClassDefBy(PAGE_TYPE).fields.firstOrNull { it.name == "a" && it.type == PAGE_TYPE }
            ?: throw PatchException("modSettingsPatch: $PAGE_TYPE.a (plain page type) is gone")
        // o(id, analytic, title, icon, type, rows): an entry with an icon that opens a page of its own,
        // like Voice & sound. A null icon draws none (Waze's empty icon).
        extension.replaceStub(
            "newPage", 7,
            """
                new-instance v0, $PAGE
                move-object v1, p0
                const-string v2, "FORSIGH_MOD_SETTINGS"
                invoke-static {p1}, $text
                move-result-object v3
                if-eqz p2, :no_icon
                new-instance v4, $DRAWABLE_ICON
                invoke-direct {v4, p2}, $DRAWABLE_ICON-><init>(Landroid/graphics/drawable/Drawable;)V
                goto :typed
                :no_icon
                sget-object v4, $NO_ICON->a:$NO_ICON
                :typed
                sget-object v5, $PAGE_TYPE->a:$PAGE_TYPE
                move-object v6, p3
                invoke-direct/range {v0 .. v6}, $PAGE-><init>(${pageParameters.joinToString("")})V
                return-object v0
            """,
        )

        // A node's id: the field its constructor fills from its first parameter, read by its getter.
        val node = mutableClassDefBy(SETTINGS_NODE)
        val nodeConstructor = node.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;" &&
                it.implementation?.instructions?.any { i -> i.opcode == Opcode.INVOKE_DIRECT } == true &&
                it.implementation?.instructions?.none { i -> i.opcode == Opcode.INVOKE_DIRECT_RANGE } == true
        } ?: throw PatchException("modSettingsPatch: $SETTINGS_NODE has no (id, ...) constructor")
        val firstParameter = nodeConstructor.implementation!!.registerCount - nodeConstructor.parameterTypes.size
        val idField = nodeConstructor.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
            if (instruction.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
            val field = (instruction as ReferenceInstruction).reference as FieldReference
            field.takeIf { (instruction as TwoRegisterInstruction).registerA == firstParameter && it.type == "Ljava/lang/String;" }
        } ?: throw PatchException("modSettingsPatch: $SETTINGS_NODE no longer stores its id")
        val idGetter = node.methods.firstOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Ljava/lang/String;" &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.implementation?.instructions?.toList()?.let { body ->
                    body.size == 2 && body[0].opcode == Opcode.IGET_OBJECT &&
                        ((body[0] as ReferenceInstruction).reference as FieldReference).name == idField.name &&
                        body[1].opcode == Opcode.RETURN_OBJECT
                } == true
        } ?: throw PatchException("modSettingsPatch: no getter returns $SETTINGS_NODE.${idField.name}")
        extension.replaceStub(
            "nodeId", 1,
            """
                instance-of v0, p0, $SETTINGS_NODE
                if-eqz v0, :none
                check-cast p0, $SETTINGS_NODE
                invoke-virtual {p0}, $SETTINGS_NODE->${idGetter.name}()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // The group-constructor hook that put a "Mod settings" entry into Waze's settings page is gone
        // on purpose: the bundle already has one entry, Forsigh Patches, and two top-level entries that
        // write the same keys disagree with each other. The panel's Alert distances row opens the sheet
        // directly, so only the page model below (and the sheet's activity) is still needed.

        // Node view: k(page) { return z() ? O(page) : null }. The built view goes through decorate().
        val viewMethod = node.methods.singleOrNull {
            it.returnType == "Landroid/view/View;" && it.parameterTypes.size == 1 &&
                !AccessFlags.ABSTRACT.isSet(it.accessFlags) && AccessFlags.FINAL.isSet(it.accessFlags)
        } ?: throw PatchException("modSettingsPatch: $SETTINGS_NODE has no single final view getter")
        val instructions = viewMethod.implementation!!.instructions.toList()
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        if (returns.size != 1) throw PatchException(
            "modSettingsPatch: ${viewMethod.name}() has ${returns.size} returns, expected 1",
        )
        val viewRegister = (instructions[returns.single()] as OneRegisterInstruction).registerA
        viewMethod.addInstructions(
            returns.single(),
            "invoke-static {v$viewRegister}, $ALERT_DISTANCES_EXT->decorate(Landroid/view/View;)V",
        )
        println("modSettingsPatch: alert-distances sheet wired (no separate settings entry)")
    }
}

private fun BytecodePatchContext.requireConstructor(type: String, parameters: List<String>) {
    mutableClassDefBy(type).methods.firstOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == parameters
    } ?: throw PatchException("modSettingsPatch: $type no longer takes $parameters")
}

/**
 * Swaps the body of an extension stub for [smali], with [locals] registers before the parameters.
 * The stubs are compiled with no room for the calls Waze needs, hence a new method, not an insert.
 */
internal fun MutableClass.replaceStub(name: String, locals: Int, smali: String) {
    val old = methods.singleOrNull { it.name == name }
        ?: throw PatchException("extension stub $name not found in $type")
    val parameterRegisters = old.parameterTypes.sumOf { if (it.toString() in setOf("J", "D")) 2 else 1 }
    val method = MutableMethod(
        ImmutableMethod(
            type, name, old.parameters, old.returnType, old.accessFlags,
            emptySet(), emptySet(),
            ImmutableMethodImplementation(locals + parameterRegisters, emptyList(), emptyList(), emptyList()),
        ),
    )
    method.addInstructions(0, smali.trimIndent())
    methods.remove(old)
    methods.add(method)
}
