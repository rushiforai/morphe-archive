package sofabaton.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.xml.XmlElement
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.*

private const val SETTINGS = "Lwww/romateck/com/x/ui/activity/x2setting/X2SettingActivity;"
private const val SETTINGS_LAYOUT = "res/layout/x_activity_x2_setting.xml"
private const val POLICY = "Lorg/local/x2/FeaturePolicy;"
private const val IDS = "Lwww/romateck/com/x/R\$id;->"

internal fun <T> List<T>.uniqueSite(label: String): T = singleOrNull()
    ?: throw PatchException("$label: expected exactly one candidate, got $size: ${take(5)}")

private fun method(owner: String, signature: String): MutableMethod =
    mutableClassDefBy(owner).methods.filter {
        "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == signature &&
            it.implementation != null
    }.uniqueSite("$owner->$signature")

private fun MutableMethod.anchor(opcode: Opcode, descriptor: String): Int {
    val code = implementation!!.instructions
    return code.indices.filter { index ->
        val insn = code[index]
        insn.opcode == opcode && (insn as? ReferenceInstruction)?.reference.toString() == descriptor
    }.uniqueSite("$this: $descriptor")
}

private fun declareActivity(name: String, label: String) {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val app = manifest.root.children("application").uniqueSite("manifest application")
        val type = "org.local.x2.$name"
        if (app.children("activity").any { it.attribute("android:name") == type })
            throw PatchException("$type already registered")
        app.appendChild("activity") {
            setAttribute("android:name", type)
            setAttribute("android:exported", "false")
            setAttribute("android:label", "@string/$label")
        }
    }
}

private fun XmlElement.byId(id: String) = elements()
    .filter { it.attribute("android:id") == "@id/$id" }.toList().uniqueSite("Layout @$id")

private fun XmlElement.rowStyle(label: String) {
    setAttribute("android:layout_width", "match_parent")
    setAttribute("android:layout_height", "wrap_content")
    setAttribute("android:minHeight", "48dp")
    setAttribute("android:text", "@string/$label")
    setAttribute("android:textSize", "@dimen/x_m_text_size")
    setAttribute("android:textColor", "@color/text_color_title")
    setAttribute("android:gravity", "center_vertical")
    setAttribute("android:padding", "@dimen/common_margin_8")
    setAttribute("android:focusable", "true")
    setAttribute("android:drawableEnd", "@mipmap/x_gray_in")
    setAttribute("android:background", "?android:attr/selectableItemBackground")
}

private fun addEntry(layout: String, chooser: Boolean) {
    resourceXml(layout).use { xml ->
        val anchor = if (chooser) xml.root.byId("iv_u1").parent else xml.root.byId("tv_backup")
        val parent = anchor?.parent ?: throw PatchException("$layout: missing preference row container")
        if (parent.tag != "LinearLayout" || xml.elements().any { it.attribute("android:tag") == "x2.preferences" })
            throw PatchException("$layout: unexpected preference container or duplicate row")
        parent.insertChild(anchor.index, "TextView") {
            rowStyle("x2_preferences_title")
            setAttribute("android:tag", "x2.preferences")
            if (chooser) setAttribute("android:layout_margin", "@dimen/common_margin_8")
        }
    }
}

internal fun installPreferences() {
    addStrings("preferences")
    declareActivity("PreferencesActivity", "x2_preferences_title")
    addEntry("res/layout/activity_choose_product.xml", true)
    addEntry(SETTINGS_LAYOUT, false)
    method("Lwww/romateck/com/u1/SofabatonApp;", "onCreate()V").apply {
        val index = anchor(Opcode.INVOKE_SUPER, "Landroid/app/Application;->onCreate()V")
        val receiver = (implementation!!.instructions[index] as FiveRegisterInstruction).registerC
        addInstruction(index + 1, "invoke-static {v$receiver}, ${POLICY}->init(Landroid/content/Context;)V")
    }
    val attach = "invoke-static {p0}, ${POLICY}->attach(Landroid/app/Activity;)V"
    method("Lwww/romateck/com/u1/ChooseProductActivity;", "bindEvent()V").apply {
        val index = anchor(Opcode.INVOKE_SUPER, "Lwww/thl/mvp/mvp/XActivity;->bindEvent()V")
        addInstruction(index + 1, attach)
    }
    method(SETTINGS, "bindUI(Landroid/view/View;)V").apply {
        addInstruction(anchor(Opcode.SGET, "${IDS}tv_hub_name:I"), attach)
    }
}

internal fun enableGroup(group: String) {
    addStrings(group)
    val flag = method("Lorg/local/x2/AppliedFeatures;", "$group()Z")
    val code = flag.implementation!!.instructions
    if (code.size != 2 || code[0].opcode != Opcode.CONST_4 ||
        (code[0] as NarrowLiteralInstruction).narrowLiteral != 0 || code[1].opcode != Opcode.RETURN)
        throw PatchException("Invalid or already enabled feature marker: $group")
    val register = (code[1] as OneRegisterInstruction).registerA
    flag.replaceInstruction(0, "const/4 v$register, 0x1")
}

internal fun installBackupEntry() {
    declareActivity("BackupActivity", "x2_local_backup")
    resourceXml(SETTINGS_LAYOUT).use { xml ->
        xml.root.byId("tv_backup").apply {
            removeAttribute("android:drawableRight")
            rowStyle("x2_local_backup")
        }
    }
    // Replace only the fall-through arm. The next case is also a jump target.
    method(SETTINGS, "onClick(Landroid/view/View;)V").apply {
        val body = implementation!!.instructions
        val row = anchor(Opcode.SGET, "${IDS}tv_backup:I")
        val target = anchor(Opcode.CONST_CLASS, "Lwww/romateck/com/x/backup/ui/BackupListActivity;")
        val branch = body[row + 1] as? BuilderOffsetInstruction
        if (branch?.opcode != Opcode.IF_NE || target != row + 4 || branch.target.location.index != row + 8 ||
            body[row + 7].opcode != Opcode.RETURN_VOID ||
            (branch as TwoRegisterInstruction).registerB != (body[row] as OneRegisterInstruction).registerA)
            throw PatchException("Unexpected backup click path in $SETTINGS")
        replaceInstruction(row + 2, "invoke-static {p0}, Lorg/local/x2/BackupActivity;->open(Landroid/app/Activity;)V")
        removeInstructions(row + 3, 4)
    }
}
