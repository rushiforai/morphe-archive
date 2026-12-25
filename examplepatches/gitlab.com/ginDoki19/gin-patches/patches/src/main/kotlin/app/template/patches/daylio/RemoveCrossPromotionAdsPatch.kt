package app.template.patches.daylio

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_DAYLIO
import app.template.patches.shared.patching.addOptionMarker
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x

private const val PACKAGE = "net.daylio"
private const val VERSION_NAME = "1.74.0"
private const val VERSION_CODE = "297"
private const val APP_BANNER_TYPE = "Lnet/daylio/views/entities/AppBannerType;"
private const val MORE_BANNER_CONTROLLER = "Lpr;"
private const val BETTER_HELP_ICON_CALLBACK = "Lw89;"
private const val BETTER_HELP_CLICK_CALLBACK = "Lv89;"

private const val HOME_MARKER_PREFIX = "ginDaylioHideHomePromos174"
private const val MORE_MARKER_PREFIX = "ginDaylioHideMorePromos174"
private const val HELP_ICON_MARKER_PREFIX = "ginDaylioHideBetterHelpIcon174"
private const val HELP_POPUP_MARKER_PREFIX = "ginDaylioBlockBetterHelpPopup174"
private const val PATCH_VERSION = "v1"

private fun Method.safeInstructions(): List<Instruction> = try {
    implementation?.instructions?.toList().orEmpty()
} catch (_: Throwable) {
    emptyList()
}

private fun Instruction.stringConstant(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}

private fun Method.referencesMethod(owner: String, name: String, descriptor: String): Boolean =
    safeInstructions().any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
        reference.definingClass == owner && methodDescriptor(reference) == descriptor
    }

private fun methodDescriptor(method: MethodReference): String =
    method.name + "(" + method.parameterTypes.joinToString("") + ")" + method.returnType

private fun methodDescriptor(method: Method): String =
    method.name + "(" + method.parameterTypes.joinToString("") + ")" + method.returnType

private fun BytecodePatchContext.requiredMethod(owner: String, descriptor: String): Method {
    val matches = classDefByOrNull(owner)?.methods?.filter { methodDescriptor(it) == descriptor }?.toList().orEmpty()
    if (matches.size != 1) {
        throw PatchException("Daylio cross-promotion suppression: expected one $owner->$descriptor method; found ${matches.size}.")
    }
    return matches.single()
}

private fun BytecodePatchContext.existingMarkers(owner: String, prefix: String): List<String> =
    classDefByOrNull(owner)?.methods?.filter { it.name.startsWith(prefix) }?.map { it.name }?.toList().orEmpty()

/** Replace a body without leaving unreachable code or growing it on repatch. */
private fun BytecodePatchContext.replaceBody(method: Method, registerCount: Int, smali: String) {
    val owner = mutableClassDefBy(method.definingClass)
    @Suppress("UNCHECKED_CAST")
    val methods = owner.methods as MutableSet<MutableMethod>
    val current = methods.singleOrNull { methodDescriptor(it) == methodDescriptor(method) }
        ?: throw PatchException("Daylio cross-promotion suppression: method ${method.definingClass}->${methodDescriptor(method)} is not unique.")
    val replacement = ImmutableMethod(
        current.definingClass,
        current.name,
        current.parameters,
        current.returnType,
        current.accessFlags,
        current.annotations,
        current.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            listOf(ImmutableInstruction10x(Opcode.NOP)),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    replacement.addInstructions(0, smali)
    replacement.removeInstruction(replacement.instructions.lastIndex)
    check(methods.remove(current)) { "Daylio cross-promotion suppression: could not replace $method." }
    check(methods.add(replacement)) { "Daylio cross-promotion suppression: could not install replacement for $method." }
}

/**
 * Removes Daylio's in-app cross-promotion surfaces without changing Daylio
 * Premium/paywall flows or the independent MicroG-RE sign-in patch.
 *
 * Static 1.74.0 analysis established:
 * - AppBannerType.c() supplies the rotating Entries/home app-promo candidates.
 * - Lpr;->p(Z)V controls the separate app-promo container and chooses among
 *   the app-banner enum values used on the More screen.
 * - Lw89;->onResult(Object) uses ds4.i() to decide whether the BetterHelp
 *   corner icon is visible. That same utility has unrelated callers, so this
 *   patch changes only the result at its call site in w89.
 * - Lv89;->onClick(View) dispatches discriminator zero to the BetterHelp
 *   corner-button popup (the branch contains the bh_corner_button_clicked
 *   event). A narrow guard blocks only that discriminator; other click paths
 *   in the shared synthetic callback remain intact.
 */
@Suppress("unused")
val removeDaylioCrossPromotionAdsPatch = bytecodePatch(
    name = "Hide in-app app promotions",
    description = "Hides Daylio app-promotion banners and the BetterHelp corner icon and popup. On by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DAYLIO)

    execute {
        check(
            packageMetadata.packageName == PACKAGE &&
                packageMetadata.versionName == VERSION_NAME &&
                packageMetadata.versionCode == VERSION_CODE,
        ) {
            "Daylio cross-promotion suppression supports only net.daylio 1.74.0 (297); got " +
                "${packageMetadata.packageName} ${packageMetadata.versionName} (${packageMetadata.versionCode})."
        }

        val markers = listOf(
            Triple(APP_BANNER_TYPE, HOME_MARKER_PREFIX, HOME_MARKER_PREFIX + PATCH_VERSION),
            Triple(MORE_BANNER_CONTROLLER, MORE_MARKER_PREFIX, MORE_MARKER_PREFIX + PATCH_VERSION),
            Triple(BETTER_HELP_ICON_CALLBACK, HELP_ICON_MARKER_PREFIX, HELP_ICON_MARKER_PREFIX + PATCH_VERSION),
            Triple(BETTER_HELP_CLICK_CALLBACK, HELP_POPUP_MARKER_PREFIX, HELP_POPUP_MARKER_PREFIX + PATCH_VERSION),
        )
        val markerStates = markers.map { (owner, prefix, expected) ->
            val existing = existingMarkers(owner, prefix)
            when {
                existing.isEmpty() -> false
                existing == listOf(expected) -> true
                else -> throw PatchException("Daylio cross-promotion suppression found a conflicting or duplicate marker in $owner.")
            }
        }
        if (markerStates.any { it } && !markerStates.all { it }) {
            throw PatchException("Daylio cross-promotion suppression is only partially present; use the verified stock APK.")
        }
        if (markerStates.all { it }) {
            println("Daylio cross-promotion suppression: matching markers found; all four edits are already present.")
            return@execute
        }

        val homeCandidates = requiredMethod(APP_BANNER_TYPE, "c()Ljava/util/ArrayList;")
        val moreBanner = requiredMethod(MORE_BANNER_CONTROLLER, "p(Z)V")
        val betterHelpVisibility = requiredMethod(BETTER_HELP_ICON_CALLBACK, "onResult(Ljava/lang/Object;)V")
        val betterHelpClick = requiredMethod(BETTER_HELP_CLICK_CALLBACK, "onClick(Landroid/view/View;)V")

        if (!homeCandidates.referencesMethod("Ljava/util/Collections;", "shuffle", "shuffle(Ljava/util/List;)V") ||
            homeCandidates.safeInstructions().none { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString()?.contains("AppBannerType;->O") == true
            }) {
            throw PatchException("Daylio home app-banner selector is not the verified 1.74.0 implementation.")
        }
        if (!moreBanner.referencesMethod(APP_BANNER_TYPE, "values", "values()[Lnet/daylio/views/entities/AppBannerType;") ||
            moreBanner.safeInstructions().none { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString()?.contains("Lpr;->r()V") == true
            }) {
            throw PatchException("Daylio More-screen app-banner controller is not the verified 1.74.0 implementation.")
        }
        if (betterHelpVisibility.safeInstructions().none { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString()?.contains("Lx88;->h4:Lw88;") == true
            }) {
            throw PatchException("Daylio BetterHelp icon visibility anchor is missing.")
        }
        if (betterHelpClick.safeInstructions().none { it.stringConstant() == "bh_corner_button_clicked" }) {
            throw PatchException("Daylio BetterHelp popup click anchor is missing.")
        }

        // Return no home-screen app recommendations. The caller already handles
        // an empty list by selecting its normal no-banner state.
        replaceBody(
            homeCandidates,
            registerCount = 1,
            smali = """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                return-object v0
            """.trimIndent(),
        )

        // Keep the More-screen promotion container GONE on every visibility
        // update. This controller is dedicated to the cross-promotion choices.
        replaceBody(
            moreBanner,
            registerCount = 3,
            smali = """
                iget-object v0, p0, Lpr;->G:Ljava/lang/Object;
                check-cast v0, Landroid/view/ViewGroup;
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                return-void
            """.trimIndent(),
        )

        // Do not globally alter ds4.i(): it has unrelated Daylio callers. Force
        // only its result in w89's BetterHelp icon-visibility callback to false.
        val iconInstructions = betterHelpVisibility.safeInstructions()
        val iconGateCalls = iconInstructions.indices.filter { index ->
            val reference = (iconInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            reference != null && reference.definingClass == "Lds4;" &&
                methodDescriptor(reference) == "i()Z" && reference.name == "i"
        }
        if (iconGateCalls.size != 1) {
            throw PatchException("Daylio BetterHelp icon callback has ${iconGateCalls.size} verified eligibility calls; expected one.")
        }
        val iconResultIndex = iconGateCalls.single() + 1
        val iconResult = iconInstructions.getOrNull(iconResultIndex) as? OneRegisterInstruction
        if (iconInstructions.getOrNull(iconResultIndex)?.opcode != Opcode.MOVE_RESULT || iconResult == null) {
            throw PatchException("Daylio BetterHelp icon eligibility result is not in the expected form.")
        }
        val mutableVisibility = mutableClassDefBy(BETTER_HELP_ICON_CALLBACK).methods
            .single { methodDescriptor(it) == "onResult(Ljava/lang/Object;)V" }
        mutableVisibility.replaceInstruction(iconResultIndex, "const/4 v${iconResult.registerA}, 0x0")

        // v89 is a shared callback. Discriminator zero is the verified
        // BetterHelp corner-button branch; leave all other UI actions intact.
        val mutableClick = mutableClassDefBy(BETTER_HELP_CLICK_CALLBACK).methods
            .single { methodDescriptor(it) == "onClick(Landroid/view/View;)V" }
        mutableClick.addInstructions(
            0,
            """
                iget v0, p0, Lv89;->q:I
                if-nez v0, :ginDaylioKeepNonBetterHelpClick
                return-void
                :ginDaylioKeepNonBetterHelpClick
            """.trimIndent(),
        )

        markers.forEach { (owner, _, expected) -> addOptionMarker(owner, expected) }
        println("Daylio cross-promotion suppression: disabled home and More app banners; hid the BetterHelp icon and blocked its popup click path.")
    }
}
