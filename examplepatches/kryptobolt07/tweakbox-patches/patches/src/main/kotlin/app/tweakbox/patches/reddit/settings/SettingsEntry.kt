package app.tweakbox.patches.reddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ENTRY = "Lapp/tweakbox/extension/reddit/SettingsEntry;"
private const val HOOKS = "Lapp/tweakbox/extension/reddit/TweakboxSettings;"
private const val SECTION = "Lcom/reddit/settings/usersettings/UserSettingsSection;"

/** The registry of Reddit's settings rows. It is the only class that rejects two rows with the same key. */
private object SettingsRowsFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Ljava/util/Set;", "Ljava/util/Set;"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lcom/reddit/settings/usersettings/UserSettingsContributionException;", name = "<init>"),
    ),
)

/**
 * Adds "Extra features" to Reddit's settings list, as one more row of Reddit's own kind. `SettingsEntry` is made to
 * implement Reddit's row interface, so the list draws it with every default Reddit gives its rows.
 */
internal fun installSettingsEntry() {
    val rows = SettingsRowsFingerprint.match()
    val row = rows.method.body.instructions.firstNotNullOf { instruction ->
        if (instruction.opcode != Opcode.INVOKE_INTERFACE) return@firstNotNullOf null
        val call = (instruction as ReferenceInstruction).reference as MethodReference
        call.definingClass.takeIf { call.returnType == "Ljava/lang/String;" && call.parameterTypes.isEmpty() }
    }
    // The row interface's one no-argument String method (its key) is how the registry code found the interface.
    val contract = Fingerprint(definingClass = row, returnType = "Ljava/lang/String;", parameters = emptyList())
        .match().classDef
    rows.method.addInstructions(
        0,
        """
            invoke-static {p1}, $HOOKS->withEntry(Ljava/util/Set;)Ljava/util/Set;
            move-result-object p1
        """,
    )

    val entry = Fingerprint(definingClass = ENTRY, name = "draw").match().classDef
    @Suppress("UNCHECKED_CAST")
    (entry.interfaces as MutableList<String>).add(row)
    for (method in contract.methods.filter { AccessFlags.ABSTRACT.isSet(it.accessFlags) }) {
        entry.methods.add(implement(entry, method.name, method.parameterTypes.map { it.toString() }, method.returnType))
    }
}

private fun implement(entry: ClassDef, name: String, parameters: List<String>, returns: String): MutableMethod {
    val body = when {
        returns == "Ljava/util/Set;" -> """
            invoke-static {}, $ENTRY->sessions()Ljava/util/Set;
            move-result-object v0
            return-object v0
        """
        returns == SECTION -> """
            sget-object v0, $SECTION->General:$SECTION
            return-object v0
        """
        returns == "Ljava/lang/String;" -> """
            const-string v0, "tweakbox_extra_features"
            return-object v0
        """
        returns == "I" -> """
            const/16 v0, 0x3e8
            return v0
        """
        // The row's drawing method takes the list's context, the composer and Compose's change flags.
        returns == "V" && parameters.size == 3 && parameters[2] == "I" -> """
            invoke-static {p2}, $ENTRY->draw(Ljava/lang/Object;)V
            return-void
        """
        else -> error("Unknown settings row method $name")
    }
    val method = MutableMethod(
        ImmutableMethod(
            entry.type, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returns,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null,
            MutableMethodImplementation(1 + parameters.size + 1),
        ),
    )
    method.addInstructions(0, body)
    return method
}
