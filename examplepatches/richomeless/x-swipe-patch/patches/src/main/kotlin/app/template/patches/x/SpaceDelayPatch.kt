package app.template.patches.x

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val SPACE_DELAY_CLASS = "Lapp/template/extension/xswipe/SpaceDelay;"

/**
 * Adds a send hook that has its own scratch register.
 *
 * The bus methods have no spare local, so writing v0 overwrote `this` and the class failed
 * verification. The method gets one more register, and after the hook the parameters are
 * moved back to the registers the original code expects.
 *
 * For instance methods with object parameters only.
 */
private fun MutableClass.addSendHook(method: MutableMethod, returnHeld: String) {
    val implementation = method.implementation!!
    val parameterCount = method.parameterTypes.size + 1 // Including "this".
    val oldFirstParameter = implementation.registerCount - parameterCount

    val clone = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            implementation.registerCount + 1,
            implementation.instructions,
            implementation.tryBlocks,
            implementation.debugItems
        )
    ).toMutable()

    val restore = (0 until parameterCount).joinToString("\n") {
        "move-object/from16 v${oldFirstParameter + it}, p$it"
    }

    clone.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p1}, $SPACE_DELAY_CLASS->hold(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :xs_send
            $returnHeld
            :xs_send
            $restore
        """
    )

    methods.remove(method)
    methods.add(clone)
}

@Suppress("unused")
val spaceMicSyncPatch = patch(
    name = "Sync Spaces mic with audio",
    description = "When listening to a Space, mic on/off changes appear when the matching audio is heard.",
    default = true
) {
    category("Spaces")
    compatibleWith(COMPATIBILITY_X)

    // Brings in the shared extension code.
    dependsOn(xExtensionPatch)

    execute {
        // The stream metadata carries the time it was sent. The callback is
        // com.x.spaces.audio.c.b(media3/common/c1) in X 12.53.0-prod.01 and
        // c.c(media3/common/b1) in 12.54.3-prod.01 (the Metadata class and
        // the method both shifted by one letter; body and strings are the
        // same). Either parameter type picks it out uniquely in its class.
        val onMetadata = mutableClassDefBy("Lcom/x/spaces/audio/c;").methods.first { method ->
            val parameters = method.parameterTypes.map { it.toString() }
            parameters == listOf("Landroidx/media3/common/c1;") ||
                parameters == listOf("Landroidx/media3/common/b1;")
        }
        onMetadata.addInstructions(0, "invoke-static/range {p1 .. p1}, $SPACE_DELAY_CLASS->metadata(Ljava/lang/Object;)V")

        val bus = mutableClassDefBy("Lcom/x/utils/b;")

        // The bus methods are picked by signature, not name: in 12.53 the
        // non-suspending send is c(Object)Z and the suspending send is
        // b(Object, Continuation); in 12.54.3 both shifted by one letter
        // (d and c) and a new b(ContinuationImpl) close method appeared,
        // which must not be hooked. Register counts are the same in both.
        // Non-suspending send.
        bus.addSendHook(
            bus.methods.first {
                it.returnType == "Z" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/Object;")
            },
            "return v0"
        )

        // Suspending send.
        bus.addSendHook(
            bus.methods.first {
                it.parameterTypes.map { type -> type.toString() } ==
                    listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;")
            },
            """
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v0
            """
        )
    }
}
