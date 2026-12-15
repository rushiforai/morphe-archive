package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FB_FLAG_SECURE = 8192L

// 1. Central Facebook Activity FLAG_SECURE helper (LX/0C0H;->A00(Activity, boolean)V).
private object FbActivityFlagSecureHelperFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Z"),
    filters = listOf(
        literal(FB_FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
            parameters = listOf("I"),
        ),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "clearFlags",
            parameters = listOf("I"),
        ),
    ),
)

// 2. Profile Picture Guard query builder (sets should_block_screenshot & should_show_profile_picture_guard).
// Lives in ProfilePictureMediaQuery (590.0) or PaginatedMediaQuery (590.1+).
private object FbProfileGuardQueryFingerprint : Fingerprint(
    filters = listOf(
        string("should_block_screenshot"),
        string("should_show_profile_picture_guard"),
    ),
    custom = { _, classDef ->
        classDef.type.startsWith("Lcom/facebook/photos/mediafetcher/query/")
    },
)

// 3. Fullscreen photo viewer FLAG_SECURE hook.
private object FbFullScreenPhotoSecureFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/xapp/messaging/threadview/renderer/photo/components/FullScreenPhotoFragment;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(FB_FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
            parameters = listOf("I"),
        ),
    ),
)

// 4. Quicksnap / Instants sheet FLAG_SECURE hook.
private object FbQuicksnapSecureSheetFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/quicksnap/consumption/viewer/uicomponents/MsgrInstantsFilterDetailsSheet;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(FB_FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
            parameters = listOf("I"),
        ),
    ),
)

private fun stripWindowSecureFlags(method: MutableMethod) {
    val insns = method.implementation!!.instructions.toList()
    val targets = insns.withIndex().filter { (_, insn) ->
        if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@filter false
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
        ref.definingClass == "Landroid/view/Window;" &&
            (ref.name == "setFlags" || ref.name == "addFlags")
    }
    check(targets.isNotEmpty()) { "No Window.setFlags/addFlags calls found in $method" }

    targets.asReversed().forEach { (idx, insn) ->
        val invoke = insn as FiveRegisterInstruction
        val flagReg = invoke.registerD
        val stripCall = if (flagReg < 16) {
            """
                invoke-static {v$flagReg}, $FB_PRIVACY->stripSecureFlag(I)I
                move-result v$flagReg
            """.trimIndent()
        } else {
            """
                invoke-static/range {v$flagReg .. v$flagReg}, $FB_PRIVACY->stripSecureFlag(I)I
                move-result v$flagReg
            """.trimIndent()
        }
        method.addInstructions(idx, stripCall)
    }
}

@Suppress("unused")
val facebookBypassProfileGuardAndScreenshotsPatch = patch(
    name = "Allow screenshots & bypass Profile Picture Guard",
    description = "Removes FLAG_SECURE restrictions and bypasses Profile Picture Guard so you can take screenshots, record screens, and view guarded profile pictures freely. Supports live toggling in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("allowScreenshotsRegistered")

        // 1. Central Activity FLAG_SECURE toggle helper: force secure=false when enabled.
        check(FbActivityFlagSecureHelperFingerprint.matchAll(1..1).size == 1)
        val helper = FbActivityFlagSecureHelperFingerprint.method
        val boolParam = if (AccessFlags.STATIC.isSet(helper.accessFlags)) "p1" else "p2"
        helper.addInstructions(
            0,
            """
                invoke-static {}, $FB_PRIVACY->shouldAllowScreenshots()Z
                move-result v0
                if-eqz v0, :aqua_keep_secure_flag
                const/4 $boolParam, 0x0
                :aqua_keep_secure_flag
                nop
            """.trimIndent(),
        )

        // 2. Profile Picture Guard query: override the boolean feeding both
        //    "should_block_screenshot" and "should_show_profile_picture_guard" to false.
        check(FbProfileGuardQueryFingerprint.matchAll(1..1).size == 1)
        val profileMethod = FbProfileGuardQueryFingerprint.method
        val insns = profileMethod.implementation!!.instructions.toList()
        val guardStrIdx = insns.indexOfFirst { insn ->
            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "should_block_screenshot"
        }
        check(guardStrIdx >= 0) { "Missing \"should_block_screenshot\" in ProfilePictureMediaQuery" }
        val scratchReg = (insns[guardStrIdx] as OneRegisterInstruction).registerA
        val setBoolIdx = (guardStrIdx + 1 until minOf(guardStrIdx + 5, insns.size)).firstOrNull { idx ->
            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.parameterTypes == listOf("Ljava/lang/String;", "Z")
        }
        check(setBoolIdx != null) { "Missing boolean setter after \"should_block_screenshot\"" }
        val boolReg = (insns[setBoolIdx] as FiveRegisterInstruction).registerE
        profileMethod.addInstructions(
            guardStrIdx,
            """
                invoke-static {}, $FB_PRIVACY->shouldBypassProfileGuard()Z
                move-result v$scratchReg
                if-eqz v$scratchReg, :aqua_keep_profile_guard
                const/4 v$boolReg, 0x0
                :aqua_keep_profile_guard
                nop
            """.trimIndent(),
        )

        // 3. Fullscreen photo & Quicksnap viewers.
        check(FbFullScreenPhotoSecureFingerprint.matchAll(1..1).size == 1)
        stripWindowSecureFlags(FbFullScreenPhotoSecureFingerprint.method)

        check(FbQuicksnapSecureSheetFingerprint.matchAll(1..1).size == 1)
        stripWindowSecureFlags(FbQuicksnapSecureSheetFingerprint.method)
    }
}
