package app.template.patches.brave.ntp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.brave.braveCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import java.io.File

private const val LAYOUT = "Lorg/chromium/chrome/browser/ntp/BraveNewTabPageLayout;"
private const val IMAGE_VIEW = "Landroid/widget/ImageView;"
private const val VIEW = "Landroid/view/View;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val GLOBAL_LAYOUT = "onGlobalLayout"
private const val APPLY_CROP = "morpheApplyBackgroundCrop"
private const val RUN = "run"
private const val SETTLE_DELAY_MS = 0x60L
private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val NTP_CREDIT_LAYOUT_ID = "ntp_image_credit_layout"

/** Hides the "Photo by ..." credit badge at the bottom of the new tab background. */
private val hideNtpPhotoCreditPatch = resourcePatch(
    name = "Brave hide new tab photo credit",
    description = "Hides the photo credit label on the new tab background.",
    default = false,
) {
    compatibleWith(braveCompatibility())

    execute {
        decode("res/layout")
        val candidates = get("res/layout").listFiles { file ->
            if (!file.isFile || file.extension != "xml") return@listFiles false
            val content = file.readText()
            content.contains(NTP_CREDIT_LAYOUT_ID) && content.contains("credit_text")
        }.orEmpty()
        if (candidates.size != 1) {
            throw PatchException(
                "New tab photo credit layout not found: ${candidates.map(File::getName)}",
            )
        }
        val path = "res/layout/${candidates.single().name}"
        document(path).use { document ->
            document.documentElement.setAttributeNS(
                ANDROID_NAMESPACE,
                "android:visibility",
                "gone",
            )
        }
    }
}

/**
 * Brave's new tab page re-crops its background wallpaper on every global layout pass whose
 * measured size or position changed, so opening a new tab, refreshing it, or opening the
 * omnibox makes the background jump between crops.
 *
 * The original listener body becomes a private apply method. The new listener only schedules
 * that apply until layout passes stop for a short moment; once the apply stored its size in
 * the width field (state 0 -> 1), every later layout pass is ignored, so the background stays
 * fixed for the lifetime of the page.
 */
@Suppress("unused")
val braveStableBackgroundCropPatch = bytecodePatch(
    name = "Brave stable new tab background",
    description = "Applies the new tab background crop once and then keeps it fixed.",
    default = true,
) {
    compatibleWith(braveCompatibility())
    dependsOn(hideNtpPhotoCreditPatch)

    execute {
        var target: ClassDef? = null
        var layoutField: String? = null
        classDefForEach { classDef ->
            if (classDef.instanceFields.none { it.type == LAYOUT }) return@classDefForEach
            val method = classDef.methods.singleOrNull {
                it.name == GLOBAL_LAYOUT && it.parameterTypes.isEmpty() && it.returnType == "V"
            } ?: return@classDefForEach
            val instructions = method.implementation?.instructions?.toList() ?: return@classDefForEach
            val readsImageView = instructions.any { instruction ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                field?.definingClass == LAYOUT && field.type == IMAGE_VIEW
            }
            val readsRootView = instructions.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == VIEW && ref.name == "getRootView"
            }
            val takesMax = instructions.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Ljava/lang/Math;" && ref.name == "max" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("I", "I")
            }
            if (!readsImageView || !readsRootView || !takesMax) return@classDefForEach
            if (target != null) throw PatchException(
                "Multiple new tab background layout listeners: ${target?.type} and ${classDef.type}",
            )
            val field = classDef.instanceFields.singleOrNull { it.type == LAYOUT }
                ?: throw PatchException("Expected one BraveNewTabPageLayout field in ${classDef.type}")
            target = classDef
            layoutField = field.name
        }
        val listener = target ?: throw PatchException("New tab background layout listener not found")
        val type = listener.type
        val field = layoutField ?: throw PatchException("New tab background layout field not found")

        val mutable = mutableClassDefBy(type)
        if (mutable.methods.any { it.name == APPLY_CROP || it.name == RUN }) {
            throw PatchException("New tab background listener already patched: $type")
        }
        val original = mutable.methods.singleOrNull {
            it.name == GLOBAL_LAYOUT && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("New tab background listener method not found")
        val originalImpl = original.implementation
            ?: throw PatchException("New tab background listener has no implementation")

        // The listener stores the applied crop width in the first int instance field it reads;
        // zero means "crop not applied yet", any other value means "frozen". Require the field
        // to be written by the same method, so a read-only field cannot latch it at launch.
        val widthField = originalImpl.instructions.mapNotNull { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            ref?.takeIf { it.definingClass == type && it.type == "I" }?.name
        }.firstOrNull() ?: throw PatchException("New tab background width field not found in $type")
        val widthStored = originalImpl.instructions.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IPUT &&
                ref?.definingClass == type && ref.name == widthField && ref.type == "I"
        }
        if (!widthStored) {
            throw PatchException(
                "New tab background width field $widthField is read but not stored in $type",
            )
        }

        // Keep the original computation under a private name; run() calls it once layout settles.
        val applyCrop = MutableMethod(original).apply { name = APPLY_CROP }
        mutable.methods.remove(original)
        mutable.methods.add(applyCrop)

        // New listener: ignored once the width field is set (frozen), otherwise debounced.
        val schedule = MutableMethod(
            ImmutableMethod(
                type,
                GLOBAL_LAYOUT,
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList()),
            ),
        )
        schedule.addInstructions(
            0,
            """
                iget v1, p0, $type->$widthField:I
                if-eqz v1, :morphe_first
                return-void
                :morphe_first
                iget-object v0, p0, $type->$field:$LAYOUT
                if-eqz v0, :morphe_done
                invoke-virtual {v0, p0}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z
                const-wide/16 v1, $SETTLE_DELAY_MS
                invoke-virtual {v0, p0, v1, v2}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
                :morphe_done
                return-void
            """,
        )
        mutable.methods.add(schedule)

        val run = MutableMethod(
            ImmutableMethod(
                type,
                RUN,
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
            ),
        )
        run.addInstructions(
            0,
            """
                invoke-virtual {p0}, $type->$APPLY_CROP()V
                return-void
            """,
        )
        mutable.methods.add(run)

        val interfaces = mutable.interfaces
        if (RUNNABLE !in interfaces) {
            (interfaces as? MutableList<String>
                ?: throw PatchException("New tab background listener interfaces are immutable")).add(RUNNABLE)
        }
    }
}
