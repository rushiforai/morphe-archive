package app.template.patches.actionlauncher.lock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_ACTIONLAUNCHER
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val PATCH = "Lock desktop when screen turns off"
private const val PREFERENCES = "Landroid/content/SharedPreferences;"
private const val DRAG_LAYER = "Lcom/android/launcher3/dragndrop/DragLayer;"
private const val SCREEN_OFF = "android.intent.action.SCREEN_OFF"
private const val USER_PRESENT = "android.intent.action.USER_PRESENT"
internal const val ACTION_LAUNCHER = "Lcom/actionlauncher/ActionLauncherActivity;"
internal const val DESKTOP_LOCK_KEY = "preference_lock_desktop"
internal const val LOCK_AGAIN_METHOD = "hevalLockDesktopAgain"

// The launcher's own screen receiver. Other receivers know both actions, only this one closes the launcher's menus.
internal object LauncherScreenReceiverFingerprint : Fingerprint(
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    strings = listOf(SCREEN_OFF, USER_PRESENT),
    filters = listOf(methodCall(definingClass = DRAG_LAYER)),
)

/**
 * The launcher already hears when the screen turns off, to go back to the home screen. Right behind that it
 * now also locks the desktop, with the app's own lock switch, when the saved setting exists and is off. The
 * setting is only written when someone uses the lock, so a desktop that was never locked stays as it is.
 *
 * The lock switch is the launcher activity's only method with both of its messages. The way to the
 * settings is read from its code.
 */
@Suppress("unused")
val lockDesktopAgainPatch = bytecodePatch(
    name = PATCH,
    description = "Locks an unlocked desktop again when the screen turns off, if you have used the desktop lock before.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ACTIONLAUNCHER)

    execute {
        val launcher = mutableClassDefBy(ACTION_LAUNCHER)

        // ── 1. The app's lock switch, and the settings behind it ─────────────────────────────
        val messages = listOf("desktop_locked", "desktop_unlocked").map { resourceId(ResourceType.STRING, it).toInt() }
        val switch = launcher.methods.singleOrNull { method ->
            method.returnType == "V" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
                    ?.containsAll(messages) == true
        } ?: throw PatchException("$PATCH: the lock switch was not found once in $ACTION_LAUNCHER")

        // this.component -> cast -> .settings: the settings class is the one with the preferences.
        val code = switch.implementation!!.instructions.toList()
        fun field(index: Int) = ((code.getOrNull(index) as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { code[index].opcode == Opcode.IGET_OBJECT }
        val component = code.indices.firstOrNull { field(it)?.definingClass == ACTION_LAUNCHER }
            ?: throw PatchException("$PATCH: the lock switch reads no field of $ACTION_LAUNCHER")
        val settings = (component + 1..component + 3).firstNotNullOfOrNull { field(it) }
            ?: throw PatchException("$PATCH: the lock switch does not reach the settings")
        val settingsClass = classDefBy(settings.type)
        val preferences = settingsClass.fields.singleOrNull { it.type == PREFERENCES }
            ?: throw PatchException("$PATCH: ${settings.type} has not exactly one $PREFERENCES")

        // The settings are built from the class that names the lock's key.
        val definitions = settingsClass.methods.singleOrNull { it.name == "<init>" }?.parameterTypes?.firstOrNull()?.toString()
        val namesKey = definitions?.startsWith("L") == true && classDefBy(definitions).methods.any { method ->
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == DESKTOP_LOCK_KEY
            } == true
        }
        if (!namesKey) throw PatchException("$PATCH: ${settings.type} does not hold $DESKTOP_LOCK_KEY")

        // ── 2. Lock again: a new method of the launcher activity ─────────────────────────────
        val componentField = field(component)!!
        launcher.methods.add(
            ImmutableMethod(
                ACTION_LAUNCHER, LOCK_AGAIN_METHOD, listOf(), "V",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null, null, MutableMethodImplementation(4),
            ).toMutable().apply {
                // No saved value reads as locked, so a lock that was never used stays off.
                addInstructionsWithLabelsChecked(
                    0,
                    """
                        iget-object v0, p0, $ACTION_LAUNCHER->${componentField.name}:${componentField.type}
                        check-cast v0, ${settings.definingClass}
                        iget-object v0, v0, ${settings.definingClass}->${settings.name}:${settings.type}
                        iget-object v0, v0, ${settings.type}->${preferences.name}:$PREFERENCES
                        const-string v1, "$DESKTOP_LOCK_KEY"
                        const/4 v2, 0x1
                        invoke-interface {v0, v1, v2}, $PREFERENCES->getBoolean(Ljava/lang/String;Z)Z
                        move-result v0
                        if-nez v0, :done
                        invoke-virtual {p0}, $ACTION_LAUNCHER->${switch.name}()V
                        :done
                        return-void
                    """,
                )
            },
        )

        // ── 3. Call it when the screen has turned off ────────────────────────────────────────
        LauncherScreenReceiverFingerprint.method.apply {
            val receiver = implementation!!.instructions.toList()
            fun indexOf(action: String) = receiver.indices.singleOrNull {
                ((receiver[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == action
            } ?: throw PatchException("$PATCH: $action is not in $definingClass->$name once")

            // ... launcher.showWorkspace(false); goto end; "USER_PRESENT"
            val end = indexOf(USER_PRESENT) - 1
            val show = receiver.getOrNull(end - 1)
            val call = (show as? ReferenceInstruction)?.reference as? MethodReference
            if (indexOf(SCREEN_OFF) >= end || receiver[end].opcode != Opcode.GOTO || show?.opcode != Opcode.INVOKE_VIRTUAL ||
                call?.returnType != "V" || call.definingClass != launcher.superclass
            ) {
                throw PatchException("$PATCH: the screen off branch of $definingClass->$name does not end with a call on the launcher")
            }
            requireNoBranchTargetAt(end, PATCH)
            val activity = (show as FiveRegisterInstruction).registerC // only the return comes behind the goto
            addInstructionsChecked(
                end,
                """
                    check-cast v$activity, $ACTION_LAUNCHER
                    invoke-virtual {v$activity}, $ACTION_LAUNCHER->$LOCK_AGAIN_METHOD()V
                """,
            )
        }
    }
}
