package app.template.patches.smartlauncher.controls

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SMARTLAUNCHER
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.hevalControlsPatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.smartlauncher.misc.argumentRegisters
import app.template.patches.smartlauncher.misc.signature.spoofSignaturePatch
import app.template.patches.smartlauncher.widgets.smartLauncherExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val SMART_LAUNCHER_SETTINGS_ENTRY = "Lapp/template/extension/smartlauncher/SettingsEntry;"

/** The settings screens (kept name, it is in the manifest). */
internal const val PREF_MENU_ACTIVITY = "Lginlemon/flower/preferences/prefMenu/PrefMenuActivity;"

/** Section titles of the Smart Launcher features. */
internal object SmartLauncherControlsCategory {
    const val HOME_LOCK = "Home screen lock"
}

/**
 * The click handler of the main settings list: takes a row's id and opens its page. The Telegram showcase link is one of
 * the rows; the class is kept.
 */
internal object SettingsRowClickFingerprint : Fingerprint(
    definingClass = PREF_MENU_ACTIVITY,
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("https://t.me/smartlaunchershowcase"),
)

internal fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
internal fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
internal fun Instruction.typeRef() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type
internal fun Instruction.loads(resource: Int) = opcode == Opcode.CONST && (this as NarrowLiteralInstruction).narrowLiteral == resource
internal val MethodReference.smali get() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
internal val FieldReference.smali get() = "$definingClass->$name:$type"

/**
 * The in-app entry point: a "Patch settings" row after "Version info", the last row of the main settings list. The list
 * builder (a void method without parameters, the only code that loads string/version_info) makes every row with
 * `new Row(title, id, icon, true)`, a position and LinkedList.add, and sorts by position at the end. The added row is built
 * the same way, with an id no stock row has; the click handler asks the extension about the id first. Every site is found
 * before the first edit.
 */
private val smartLauncherControlsEntryPatch = bytecodePatch(
    description = "Adds a \"Patch settings\" row to Smart Launcher's settings.",
) {
    compatibleWith(COMPATIBILITY_SMARTLAUNCHER)

    // The app exits at start when its signature is not the original one.
    dependsOn(smartLauncherExtensionPatch, spoofSignaturePatch)

    execute {
        classDefBy(SMART_LAUNCHER_SETTINGS_ENTRY)

        val versionInfo = resourceId(ResourceType.STRING, "version_info").toInt()
        val icon = resourceId(ResourceType.DRAWABLE, "ic_lab").toInt()

        val builders = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (method.returnType == "V" && method.parameterTypes.isEmpty() &&
                    method.implementation?.instructions?.any { it.loads(versionInfo) } == true
                ) {
                    builders += classDef.type to method.name
                }
            }
        }
        val (builderType, builderName) = builders.singleOrNull()
            ?: throw PatchException("Settings list: expected one builder with string/version_info, found $builders")
        val builder = mutableClassDefBy(builderType).methods.single {
            it.name == builderName && it.returnType == "V" && it.parameterTypes.isEmpty()
        }

        // --- The "Version info" row: new, title, icon, id, constructor, position, add. -------------------------------
        val code = builder.instructions.toList()
        val titleAt = code.indices.singleOrNull { code[it].loads(versionInfo) }
            ?: throw PatchException("Settings list: string/version_info is not loaded once")
        val rowType = (titleAt - 1 downTo maxOf(0, titleAt - 4)).firstOrNull { code[it].opcode == Opcode.NEW_INSTANCE }
            ?.let { code[it].typeRef() } ?: throw PatchException("Settings list: no new row before string/version_info")
        val constructorAt = (titleAt + 1..minOf(code.lastIndex, titleAt + 10)).firstOrNull { index ->
            code[index].opcode == Opcode.INVOKE_DIRECT && code[index].methodRef()?.let { ref ->
                ref.name == "<init>" && ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I", "I", "Z")
            } == true
        } ?: throw PatchException("Settings list: no (String, int, int, boolean) row constructor after string/version_info")
        val row = code[constructorAt].argumentRegisters()
        val positionAt = constructorAt + 2
        val position = code[positionAt]
        val positionField = position.fieldRef()
        if (position.opcode != Opcode.IPUT || positionField == null || (position as TwoRegisterInstruction).registerB != row[0]) {
            throw PatchException("Settings list: the row's position is not stored right after its constructor")
        }
        val add = code[positionAt + 1].methodRef()
        val list = code[positionAt + 1].argumentRegisters()
        if (code[positionAt + 1].opcode != Opcode.INVOKE_VIRTUAL || add == null || add.name != "add" || list.size != 2 || list[1] != row[0]) {
            throw PatchException("Settings list: the row is not added right after its position")
        }
        val at = positionAt + 2
        builder.requireNoBranchTargetAt(at, "Patch settings row")
        val positionRegister = (position as OneRegisterInstruction).registerA
        // The list and the last constructor argument are read again after the insertion.
        val keep = listOf(list[0], row[4], positionRegister)
        val free = try {
            builder.getFreeRegisterProvider(at, 4, keep).let { provider -> List(4) { provider.getFreeRegister4Bit() } }
        } catch (e: Exception) {
            throw PatchException("Settings list: no four free registers after the version row", e)
        }
        if (free.distinct().size != 4 || free.any { it in keep } || (keep + free).any { it > 15 }) {
            throw PatchException("Settings list: $free cannot build a row next to $keep")
        }
        val (newRow, title, id, iconRegister) = free

        // --- The click handler. ---------------------------------------------------------------------------------------
        val click = SettingsRowClickFingerprint.method
        if (click.implementation!!.registerCount !in 3..16) {
            throw PatchException("Settings list: the click handler has ${click.implementation!!.registerCount} registers")
        }

        builder.addInstructionsWithLabelsChecked(
            at,
            """
                invoke-static {}, $SMART_LAUNCHER_SETTINGS_ENTRY->visible()Z
                move-result v$newRow
                if-eqz v$newRow, :stock
                new-instance v$newRow, $rowType
                const-string v$title, "Patch settings"
                const/16 v$id, 0x5EE7
                const v$iconRegister, $icon
                invoke-direct {v$newRow, v$title, v$id, v$iconRegister, v${row[4]}}, ${code[constructorAt].methodRef()!!.smali}
                add-int/lit8 v$positionRegister, v$positionRegister, 0x1
                iput v$positionRegister, v$newRow, ${positionField.smali}
                invoke-virtual {v${list[0]}, v$newRow}, ${add.smali}
            """,
            ExternalLabel("stock", builder.getInstruction(at)),
        )

        // p0 is the activity, p1 the id of the tapped row.
        click.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static {p0, p1}, $SMART_LAUNCHER_SETTINGS_ENTRY->handles(Landroid/content/Context;I)Z
                move-result v0
                if-eqz v0, :stock
                return-void
            """,
            ExternalLabel("stock", click.getInstruction(0)),
        )
    }
}

/** The Smart Launcher Patch settings host; the switchable Smart Launcher patches register their features on it. */
internal val smartLauncherControls = hevalControlsPatch(
    COMPATIBILITY_SMARTLAUNCHER,
    dependencies = setOf(smartLauncherControlsEntryPatch),
    mountHost = "ginlemon.flower.about.info.TeamInfoActivity",
)

// Expose the host patch, so Manager lists "Patch settings".
@Suppress("unused")
val smartLauncherHevalControlsPatch = smartLauncherControls.patch
