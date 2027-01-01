package app.morphe.patches.googleapp.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val CALLBACK_DESCRIPTOR =
    "com.google.android.libraries.launcherclient.ILauncherOverlayCallback"

// Transaction code beyond every provider-defined code of the historical
// ILauncherOverlayCallback (observed in use on 17.32/17.83: 1 scroll, 2 status, 3 bundle).
private const val RELAY_TRANSACTION_CODE = 30

private const val KEY_INTENT = "gdiscover_relay_intent"
private const val KEY_OPTIONS = "gdiscover_relay_options"

/**
 * Android 17 QPR2 (CP4A+) added DifferentDisplayLaunchCheck: a launch carrying an explicit
 * launch display id (which Android 17's ContextImpl stamps on every start) is blocked unless
 * the launching uid was focused on the target display within the last 3 s, or is exempt
 * (home app, active IME, recents, privileged uids, START_ACTIVITIES_FROM_BACKGROUND, non-app
 * visible window, ...). The Discover overlay renders inside the launcher's window and the
 * provider uid never has focus, so card-tap launches fail there even with
 * BIND_ALLOW_ACTIVITY_STARTS.
 *
 * The home app is explicitly exempt from that check, so ask the hosting launcher (via an
 * extended ILauncherOverlayCallback transaction, code 30, that supported launchers honor)
 * to perform the launch with its own uid. Any failure or unsupported launcher falls back to
 * the original direct launch, preserving pre-QPR2 behavior (covered there by the launcher's
 * BIND_ALLOW_ACTIVITY_STARTS bind, see the Luncher-side change).
 *
 * Version-robust discovery against obfuscation:
 *  - proxy P: class whose <init>(IBinder) references the callback descriptor string;
 *  - holder Z: class with exactly two instance fields {app-like class, P};
 *  - session Y: class with a field of type Z;
 *  - wrapper X: class with a field of type Y;
 *  - target T: ContextWrapper subclass with a field of type X whose startActivity(Intent,
 *    Bundle) override force-adds FLAG_ACTIVITY_NEW_TASK via Intent.addFlags.
 * Chain at runtime: T.targetField -> X.sessionField -> Y.holderField -> Z.callbackField,
 * whose asBinder() is the live launcher ILauncherOverlayCallback binder.
 */
@Suppress("unused")
val qprLauncherRelayPatch = patch(
    name = "Launcher relay for link launches",
    description = "Android 17 QPR2+: ask the hosting launcher (home app uid, exempt from the new different-display focus check) to open Discover card links; direct launch fallback elsewhere.",
) {
    compatibleWith(Compatibility(packageName = "com.google.android.googlequicksearchbox", name = "Google"))

    execute {
        val classes = buildList<ClassDef> { classDefForEach(::add) }

        // 1. Callback proxy P: thin proxy constructed as super(IBinder, descriptor).
        val proxyClass = classes.firstOrNull { clazz ->
            clazz.superclass != null &&
                !clazz.superclass!!.startsWith("Landroid/") &&
                clazz.methods.any { method ->
                    method.name == "<init>" &&
                        method.parameterTypes == listOf("Landroid/os/IBinder;") &&
                        (method.implementation?.instructions?.toList() ?: emptyList()).any { insn ->
                            insn.opcode == Opcode.CONST_STRING &&
                                (insn as ReferenceInstruction).reference.toString() == CALLBACK_DESCRIPTOR
                        }
                }
        } ?: throw PatchException("Could not find ILauncherOverlayCallback proxy class")
        val binderBase = proxyClass.superclass
            ?: throw PatchException("Callback proxy has no superclass")

        // 2. Holder Z: two reference instance fields {app class, P}, optionally plus an int field (17.86+).
        val holders = classes.filter { clazz ->
            val fields = clazz.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
            val refFields = fields.filter { it.type.startsWith("L") }
            (fields.size == 2 || (fields.size == 3 && fields.any { it.type == "I" })) &&
                refFields.size == 2 &&
                refFields.any { it.type == proxyClass.type } &&
                refFields.any {
                    it.type != proxyClass.type &&
                        !it.type.startsWith("Landroid/") && !it.type.startsWith("Ljava/") &&
                        !it.type.startsWith("Lkotlin") && !it.type.startsWith("Lj\$")
                }
        }
        if (holders.isEmpty()) throw PatchException("Could not find callback holder class (proxy=${proxyClass.type})")

        data class Found(
            val target: ClassDef,
            val targetField: String,         // T -> X
            val targetFieldType: String,
            val sessionField: String,        // X -> Y
            val sessionFieldType: String,
            val holderField: String,         // Y -> Z
            val holderFieldType: String,
            val callbackField: String,       // Z -> P
            val callbackFieldType: String,
            val binderBase: String,          // P superclass providing asBinder()
        )

        var found: Found? = null
        outer@ for (holder in holders) {
            val cbField = holder.fields.first { it.type == proxyClass.type }
            // 3. Session Y: class with a field of type Z.
            val sessions = classes.filter { c -> c.fields.any { it.type == holder.type } }
            for (session in sessions) {
                // 4. Wrapper X: class with a field of type Y.
                val wrappers = classes.filter { c -> c.fields.any { it.type == session.type } }
                for (wrapper in wrappers) {
                    // 5. Target T: ContextWrapper subclass with a field of type X.
                    val t = classes.firstOrNull { c ->
                        c.superclass == "Landroid/content/ContextWrapper;" &&
                            c.fields.any { it.type == wrapper.type }
                    } ?: continue

                    val startActivityWithBundle = t.methods.firstOrNull { m ->
                        m.name == "startActivity" && m.returnType == "V" &&
                            m.parameterTypes == listOf("Landroid/content/Intent;", "Landroid/os/Bundle;")
                    } ?: continue

                    // Sanity: the override force-adds FLAG_ACTIVITY_NEW_TASK via Intent.addFlags.
                    val forcesNewTask = startActivityWithBundle.implementation?.instructions?.toList().orEmpty()
                        .windowed(2).any { pair ->
                            pair.size == 2 &&
                                pair[0].opcode == Opcode.CONST_HIGH16 &&
                                (pair[1] as? ReferenceInstruction)?.reference?.toString()
                                    ?.startsWith("Landroid/content/Intent;->addFlags(I)") == true
                        }
                    if (!forcesNewTask) continue

                    found = Found(
                        target = t,
                        targetField = t.fields.first { it.type == wrapper.type }.name,
                        targetFieldType = wrapper.type,
                        sessionField = wrapper.fields.first { it.type == session.type }.name,
                        sessionFieldType = session.type,
                        holderField = session.fields.first { it.type == holder.type }.name,
                        holderFieldType = holder.type,
                        callbackField = cbField.name,
                        callbackFieldType = proxyClass.type,
                        binderBase = binderBase,
                    )
                    break@outer
                }
            }
        }

        val f = found ?: throw PatchException("Could not find feed overlay ContextWrapper (relay target)")

        val mutable = mutableClassDefBy(f.target)
        val targetMethod = mutable.methods.first { m ->
            m.name == "startActivity" && m.returnType == "V" &&
                m.parameterTypes == listOf("Landroid/content/Intent;", "Landroid/os/Bundle;")
        }

        val origImpl = targetMethod.implementation
            ?: throw PatchException("Relay target method has no implementation")
        val origInsns = origImpl.instructions.toList()
        // The fallback below is rebuilt from the known shape; refuse if it drifted.
        val expectedFallback = origInsns.count { insn ->
            (insn as? ReferenceInstruction)?.reference?.toString()
                ?.startsWith("Landroid/content/ContextWrapper;->startActivity(Landroid/content/Intent;Landroid/os/Bundle;)V") == true
        } == 1 && origInsns.none {
            it is com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
        }
        if (!expectedFallback) {
            throw PatchException("Relay target body shape changed; refusing to rebuild")
        }

        // Rebuild the implementation with fixed 9 registers: v0..v5 scratch, v6..v8 params
        // (total - 3 .. total - 1). Using a fixed count keeps all 4-bit register ops (iget-object,
        // invoke-*) safely under v16 regardless of original method register count. Scratch: v0 relayed
        // flag, v1 chain, v2/v3 parcels, v4 code/tx/reply, v5 keys/Intent flags.
        val total = 9
        val thisR = total - 3
        val intentR = total - 2
        val bundleR = total - 1

        // Relay block; ends falling through to the guard with v0 = relayed flag.
        val relay = """
            const/4 v0, 0x0

            iget-object v1, v$thisR, ${f.target.type}->${f.targetField}:${f.targetFieldType}

            if-eqz v1, :done_relay

            iget-object v1, v1, ${f.targetFieldType}->${f.sessionField}:${f.sessionFieldType}

            if-eqz v1, :done_relay

            iget-object v1, v1, ${f.sessionFieldType}->${f.holderField}:${f.holderFieldType}

            if-eqz v1, :done_relay

            iget-object v1, v1, ${f.holderFieldType}->${f.callbackField}:${f.callbackFieldType}

            if-eqz v1, :done_relay

            invoke-virtual {v1}, ${f.binderBase}->asBinder()Landroid/os/IBinder;

            move-result-object v1

            if-eqz v1, :done_relay

            invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

            move-result-object v2

            invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

            move-result-object v3

            const-string v4, "$CALLBACK_DESCRIPTOR"

            invoke-virtual {v2, v4}, Landroid/os/Parcel;->writeInterfaceToken(Ljava/lang/String;)V

            new-instance v4, Landroid/os/Bundle;

            invoke-direct {v4}, Landroid/os/Bundle;-><init>()V

            const-string v5, "$KEY_INTENT"

            invoke-virtual {v4, v5, v$intentR}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

            if-eqz v$bundleR, :null_bundle_relay

            const-string v5, "$KEY_OPTIONS"

            invoke-virtual {v4, v5, v$bundleR}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

            :null_bundle_relay
            invoke-virtual {v4, v2, v0}, Landroid/os/Bundle;->writeToParcel(Landroid/os/Parcel;I)V

            const/16 v4, $RELAY_TRANSACTION_CODE

            invoke-interface {v1, v4, v2, v3, v0}, Landroid/os/IBinder;->transact(ILandroid/os/Parcel;Landroid/os/Parcel;I)Z

            move-result v4

            if-eqz v4, :recycle_relay

            invoke-virtual {v3}, Landroid/os/Parcel;->readException()V

            invoke-virtual {v3}, Landroid/os/Parcel;->readInt()I

            move-result v4

            :recycle_relay
            invoke-virtual {v2}, Landroid/os/Parcel;->recycle()V

            invoke-virtual {v3}, Landroid/os/Parcel;->recycle()V

            if-eqz v4, :done_relay

            const/4 v0, 0x1

            :done_relay
        """.trimIndent()

        // Guard + the original fallback body (super.startActivity(intent.addFlags(NEW_TASK), bundle)).
        val tail = """
            if-eqz v0, :fallback_relay

            return-void

            :fallback_relay
            const/high16 v5, 0x10000000

            invoke-virtual {v$intentR, v5}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

            move-result-object v5

            invoke-super {v$thisR, v5, v$bundleR}, Landroid/content/ContextWrapper;->startActivity(Landroid/content/Intent;Landroid/os/Bundle;)V

            return-void
        """.trimIndent()

        // Compile relay and tail as ONE unit: labels must resolve within a single
        // assembly pass (merged per-fragment compiles corrupt branch targets).
        val relayInsns = relay.toInstructions(targetMethod)
        val bodyInsns = (relay + "\n\n" + tail).toInstructions(targetMethod)

        val newImpl = MutableMethodImplementation(total)
        newImpl.addInstructions(0, bodyInsns)

        // Any Throwable inside the relay block (unsupported launcher, dead binder,
        // unexpected payload) resumes at the guard with v0 = 0 -> direct launch.
        newImpl.addCatch(
            "Ljava/lang/Throwable;",
            newImpl.newLabelForIndex(0),
            newImpl.newLabelForIndex(relayInsns.size),
            newImpl.newLabelForIndex(relayInsns.size),
        )

        mutable.replaceMethodImplementation(targetMethod, newImpl)

        // Route the one-argument overload through the patched two-argument override so card
        // taps that pass no Bundle also get relayed.
        val oneArg = mutable.methods.firstOrNull { m ->
            m.name == "startActivity" && m.returnType == "V" &&
                m.parameterTypes == listOf("Landroid/content/Intent;")
        }
        if (oneArg != null) {
            val oneArgImpl = oneArg.implementation
            if (oneArgImpl != null &&
                oneArgImpl.instructions.none { it is com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction }
            ) {
                // Fixed 3 registers (v0 = null bundle, v1 = this, v2 = Intent) so 2-register
                // methods with zero locals never have v0 (this) clobbered.
                val delegate = """
                    const/4 v0, 0x0

                    invoke-virtual {v1, v2, v0}, ${f.target.type}->startActivity(Landroid/content/Intent;Landroid/os/Bundle;)V

                    return-void
                """.trimIndent()
                val oneArgNew = MutableMethodImplementation(3)
                oneArgNew.addInstructions(0, delegate.toInstructions(oneArg))
                mutable.replaceMethodImplementation(oneArg, oneArgNew)
            }
        }

        "Launcher relay installed on ${f.target.type} (chain: ${f.targetField} -> ${f.sessionField} -> ${f.holderField} -> ${f.callbackField})"
    }
}

private fun MutableClass.replaceMethodImplementation(
    method: MutableMethod,
    newImpl: MutableMethodImplementation,
) {
    val updated = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        newImpl,
    ).toMutable()
    methods.remove(method)
    methods.add(updated)
}
