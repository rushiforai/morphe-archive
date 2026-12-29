package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// Adapted from gusruben/swiftkey-mods, GPL-3.0; Morphe integration by ElectroUndead.
private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/visual/KeyDrawHook;"
private const val EXTENSION_KEY_DRAWABLE_INTERFACE =
    "Lapp/morphe/extension/swiftkey/mods/visual/KeyDrawHook\$KeyDrawable;"
private const val MOD_SETTINGS =
    "Lapp/morphe/extension/swiftkey/mods/settings/ModSettings;"

private const val LAYER_DRAWABLE = "Landroid/graphics/drawable/LayerDrawable;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STATE_FIELD_NAME = "patch_keyDrawState"

// Builds a key's drawable for the theme: a LayerDrawable subclass holding the theme's key
// background (layer 0) and the label rendered from the key's content (layer 1).
// Its Kotlin null checks keep the parameter names. The exact parameter types are validated below.
private object KeyDrawableFactory : Fingerprint(strings = listOf("area", "styleId", "subStyle"))

/**
 * Routes the key drawable's draw through the extension, which records where each key's
 * background really draws and can draw between its layers. Used by the ripple and the watermark.
 */
internal val keyDrawHookPatch = bytecodePatch(
    description = "Hooks the drawing of every keyboard key.",
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(modsToolbarPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        // ModSettings is also inited by Capital I / rainbow; init() is idempotent, and this
        // patch's consumers must read live settings even if those were not selected.
        mutableClassDefBy("Lcom/touchtype/KeyboardService;")
            .methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
            .addInstructions(0, "invoke-static {p0}, $MOD_SETTINGS->init(Landroid/content/Context;)V")

        // Every key, whether drawn by the keyboard view's onDraw or as a key child view's
        // background, is one of these: layer 0 the theme background, layer 1 the label.
        val factoryMethod = KeyDrawableFactory.method
        val factoryParameters = factoryMethod.parameterTypes.map(CharSequence::toString)
        if (!factoryMethod.returnType.startsWith("L") || factoryParameters.size != 5 ||
            factoryParameters.any { !it.startsWith("L") }) {
            throw PatchException("Key drawable factory signature changed: $factoryMethod")
        }
        val keyDrawableClass = mutableClassDefBy(factoryMethod.returnType)
        val keyDrawableType = keyDrawableClass.type
        val factory = mutableClassDefBy(factoryMethod.definingClass).methods.single { it.toString() == factoryMethod.toString() }
        val init = factory.instructions.withIndex().single {
            (it.value as? ReferenceInstruction)?.reference?.toString() == "$keyDrawableType-><init>([Landroid/graphics/drawable/Drawable;)V"
        }
        val instance = (init.value as FiveRegisterInstruction).registerC
        // The factory reuses p4 after construction. Capture the style while it is still an enum.
        val padField = "Lxc0/u0;->patch_numberPad:Z"
        val modelFactory = if (factoryParameters[2] == "Lxc0/u0;") {
            runCatching { mutableClassDefBy("Lob0/c1;") }.getOrNull()?.methods?.singleOrNull {
                it.toString().endsWith("->a(Lsj0/f;Lxc0/a1;Lxc0/u0;Lxc0/d1;Lob0/w0;Le30/e;)Lxc0/w1;")
            }
        } else null
        if (modelFactory != null) {
            val areaClass = mutableClassDefBy(factoryParameters[2])
            areaClass.instanceFields.add(MutableField(ImmutableField(
                areaClass.type, "patch_numberPad", "Z", AccessFlags.PUBLIC.value, null, null, null,
            )))
            // SwiftKey keeps the alphabet's layout ID even for the symbols layer and
            // clears parsed widths after layout. The positioned area still holds the slot.
            modelFactory.addInstructions(0, """
                move-object/from16 v0, p0
                iget v1, v0, Lsj0/f;->h:I
                move-object/from16 v2, p2
                iget-object v3, v2, Lxc0/u0;->a:Landroid/graphics/RectF;
                invoke-virtual {v3}, Landroid/graphics/RectF;->width()F
                move-result v3
                invoke-static {v1, v3}, $EXTENSION_CLASS_DESCRIPTOR->isNumberPadKey(IF)Z
                move-result v1
                iput-boolean v1, v2, $padField
            """.trimIndent())
            factory.addInstructions(init.index + 1, """
                iget-boolean v2, p3, $padField
                invoke-static {v$instance, p4, v2}, $EXTENSION_CLASS_DESCRIPTOR->markKey($LAYER_DRAWABLE${OBJECT}Z)V
            """.trimIndent())
        } else {
            factory.addInstructions(init.index + 1, "invoke-static {v$instance, p4}, $EXTENSION_CLASS_DESCRIPTOR->markSpace($LAYER_DRAWABLE$OBJECT)V")
        }
        if (keyDrawableClass.superclass != LAYER_DRAWABLE) {
            throw PatchException("The key drawable $keyDrawableType is not a direct LayerDrawable subclass")
        }
        if (keyDrawableClass.methods.any { it.name == "draw" && it.parameterTypes.map(CharSequence::toString) == listOf(CANVAS) }) {
            throw PatchException("The key drawable $keyDrawableType already overrides draw")
        }
        if (keyDrawableClass.fields.any { it.name == STATE_FIELD_NAME }) {
            throw PatchException("The key drawable $keyDrawableType already has a $STATE_FIELD_NAME field")
        }
        if (keyDrawableClass.interfaces.contains(EXTENSION_KEY_DRAWABLE_INTERFACE)) {
            throw PatchException("The key drawable $keyDrawableType already implements the key draw hook")
        }

        (keyDrawableClass.interfaces as MutableList<String>).add(EXTENSION_KEY_DRAWABLE_INTERFACE)

        keyDrawableClass.instanceFields.add(
            MutableField(
                ImmutableField(
                    keyDrawableType,
                    STATE_FIELD_NAME,
                    OBJECT,
                    AccessFlags.PRIVATE.value,
                    null,
                    null,
                    null,
                ),
            ),
        )
        val stateField = "$keyDrawableType->$STATE_FIELD_NAME:$OBJECT"

        fun addMethod(name: String, parameterTypes: List<String>, returnType: String, registers: Int, smali: String) {
            val method = MutableMethod(
                ImmutableMethod(
                    keyDrawableType,
                    name,
                    parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
                    returnType,
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
                ),
            ).apply { addInstructions(0, smali) }
            keyDrawableClass.methods.add(method)
        }

        addMethod(
            "patch_getKeyDrawState",
            emptyList(),
            OBJECT,
            2,
            """
                iget-object v0, p0, $stateField
                return-object v0
            """,
        )

        addMethod(
            "patch_setKeyDrawState",
            listOf(OBJECT),
            "V",
            2,
            """
                iput-object p1, p0, $stateField
                return-void
            """,
        )

        addMethod(
            "patch_drawLayers",
            listOf(CANVAS),
            "V",
            2,
            """
                invoke-super { p0, p1 }, $LAYER_DRAWABLE->draw($CANVAS)V
                return-void
            """,
        )

        addMethod(
            "draw",
            listOf(CANVAS),
            "V",
            2,
            """
                invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->draw($LAYER_DRAWABLE$CANVAS)V
                return-void
            """,
        )
    }
}
