package app.ra1nify.f4t.keyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.ra1nify.f4t.shared.installExtensionEntry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SETTINGS_FRAGMENT = "Lcom/oplus/keyboard/settings/SettingsHomeFragment;"
private const val DOCUMENT_ACTIVITY = "Lcom/oplus/keyboard/ai/activity/DocumentEmptyActivity;"
private const val SETTINGS_ENTRY = "Lapp/ra1nify/f4t/extension/keyboard/SettingsEntry;"
private const val KEYBOARD_ENTRY = "Lapp/ra1nify/f4t/extension/keyboard/KeyboardEntry;"

/** Installs the F4T settings entry and page host. */
internal fun installKeyboardSettings() {
        installExtensionEntry(KEYBOARD_ENTRY, "onAppCreate", "keyboard entry")

        val fragmentClass = mutableClassDefByOrNull(SETTINGS_FRAGMENT)
            ?: throw PatchException("settings fragment $SETTINGS_FRAGMENT not found; " +
                "the settings entry cannot be installed")
        val fragmentMethods = fragmentClass.methods.filterIsInstance<MutableMethod>()

        val onCreatePreferences = fragmentMethods.filter { method ->
            method.name == "onCreatePreferences" &&
                method.parameterTypes == listOf("Landroid/os/Bundle;", "Ljava/lang/String;") &&
                method.returnType == "V"
        }
        if (onCreatePreferences.size != 1) {
            throw PatchException(
                "found ${onCreatePreferences.size} onCreatePreferences(Bundle,String) method(s) in " +
                    "$SETTINGS_FRAGMENT, expected exactly 1"
            )
        }
        // Insert right after the preferences are inflated: at that point `this` is the
        // receiver just used by the call, so its register still holds the fragment type.
        val createPrefs = onCreatePreferences.single()
        val inflateIndices = createPrefs.instructions.indices.filter { index ->
            val reference = (createPrefs.instructions[index] as? ReferenceInstruction)?.reference
                as? MethodReference
            reference?.name == "addPreferencesFromResource"
        }
        if (inflateIndices.size != 1) {
            throw PatchException(
                "found ${inflateIndices.size} addPreferencesFromResource call(s) in " +
                    "$SETTINGS_FRAGMENT->onCreatePreferences(), expected exactly 1"
            )
        }
        createPrefs.addInstructions(
            inflateIndices.single() + 1,
            "invoke-static {p0}, $SETTINGS_ENTRY->afterCreatePreferences(Ljava/lang/Object;)V",
        )
        println("[keyboard] settings entry injected into $SETTINGS_FRAGMENT->onCreatePreferences()")

        val onViewCreated = fragmentMethods.filter { method ->
            method.name == "onViewCreated" &&
                method.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                method.returnType == "V"
        }
        if (onViewCreated.size > 1) {
            throw PatchException(
                "found ${onViewCreated.size} onViewCreated(View,Bundle) method(s) in " +
                    "$SETTINGS_FRAGMENT, expected at most 1"
            )
        }
        onViewCreated.singleOrNull()?.let { method ->
            // Head injection: by onViewCreated the preference screen already exists, and
            // `this` is still in its parameter register (the host reuses it by the tail).
            method.addInstructions(
                0,
                "invoke-static {p0}, $SETTINGS_ENTRY->afterCreatePreferences(Ljava/lang/Object;)V",
            )
            println("[keyboard] settings entry injected into $SETTINGS_FRAGMENT->onViewCreated()")
        }

        val documentClass = mutableClassDefByOrNull(DOCUMENT_ACTIVITY)
            ?: throw PatchException("document activity $DOCUMENT_ACTIVITY not found; " +
                "the settings page cannot be hosted")
        val documentOnCreate = documentClass.methods.filterIsInstance<MutableMethod>().filter { method ->
            method.name == "onCreate" &&
                method.parameterTypes == listOf("Landroid/os/Bundle;") &&
                method.returnType == "V"
        }
        if (documentOnCreate.size != 1) {
            throw PatchException(
                "found ${documentOnCreate.size} onCreate(Bundle) method(s) in $DOCUMENT_ACTIVITY, " +
                    "expected exactly 1"
            )
        }
        val onCreate = documentOnCreate.single()
        onCreate.addInstructions(
            0,
            "invoke-static {p0}, $SETTINGS_ENTRY->beforeDocumentCreate(Ljava/lang/Object;)V",
        )
        // Backup capture right after super.onCreate (still inside the head region, where
        // `this` is intact) in case the very first head call ran before the intent was ready.
        val superIndices = onCreate.instructions.indices.filter { index ->
            onCreate.instructions[index].opcode == Opcode.INVOKE_SUPER
        }
        if (superIndices.isEmpty()) {
            throw PatchException("$DOCUMENT_ACTIVITY->onCreate() has no invoke-super call to capture after")
        }
        onCreate.addInstructions(
            superIndices.first() + 1,
            "invoke-static {p0}, $SETTINGS_ENTRY->captureDocumentActivity(Ljava/lang/Object;)V",
        )
        // No-arg tail call before every return/branch to a return (idempotent).
        run {
            val snapshot = onCreate.instructions.toList()
            val returnIndices = snapshot.indices.filter { index ->
                snapshot[index].opcode == Opcode.RETURN_VOID
            }
            if (returnIndices.isEmpty()) {
                throw PatchException("$DOCUMENT_ACTIVITY->onCreate() has no return-void")
            }
            val addressByIndex = mutableListOf<Int>()
            var address = 0
            for (instruction in snapshot) {
                addressByIndex += address
                address += instruction.codeUnits
            }
            val indexByAddress = addressByIndex.withIndex().associate { it.value to it.index }
            val points = mutableListOf<Int>()
            for (returnIndex in returnIndices) {
                points += returnIndex
                snapshot.forEachIndexed { index, instruction ->
                    val offset = (instruction as? OffsetInstruction)?.codeOffset
                        ?: return@forEachIndexed
                    if (indexByAddress[addressByIndex[index] + offset] == returnIndex) {
                        points += index
                    }
                }
            }
            for (pointIndex in points.distinct().sortedDescending()) {
                onCreate.addInstructions(
                    pointIndex,
                    "invoke-static {}, $SETTINGS_ENTRY->afterDocumentCreate()V",
                )
            }
        }
        println("[keyboard] settings page hosted in $DOCUMENT_ACTIVITY->onCreate()")
}

