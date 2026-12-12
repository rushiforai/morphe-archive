package app.badfella.patches.wisprflow

import app.badfella.patches.wisprflow.Constants.COMPATIBILITY_WISPR_FLOW
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val THEME_CLASS = "Lcom/wispr/design/ThemeKt;"
private const val COLOR_CLASS = "Lcom/wispr/design/ColorKt;"
private const val TYPE_CLASS = "Lcom/wispr/design/TypeKt;"

internal object FlowAppThemeFingerprint : Fingerprint(
    definingClass = THEME_CLASS,
    name = "FlowAppTheme",
    returnType = "V",
)

internal object ColorKtClinitFingerprint : Fingerprint(
    definingClass = COLOR_CLASS,
    name = "<clinit>",
    returnType = "V",
)

internal object TypeKtClinitFingerprint : Fingerprint(
    definingClass = TYPE_CLASS,
    name = "<clinit>",
    returnType = "V",
)

internal object AuthSsoComposableFingerprint : Fingerprint(
    definingClass = "Lcom/wispr/ui/auth/AuthSsoScreenKt;",
    name = "AuthSsoComposable",
    returnType = "V",
)

private val DARK_COLOR_OVERRIDES = linkedMapOf(
    // Primary backgrounds & surfaces (keep Lumen light for button/video text; screens use WHITE_SURFACE_CLASSES)
    "SurfaceLight" to 0xFF1B1922L,
    "SurfaceContainerHigh" to 0xFF23202BL,
    "ProfileCardBackground" to 0xFF1F1C26L,
    "PlanPageBackground" to 0xFF141219L,
    "BottomNavBarBackground" to 0xFF18161EL,
    "PageNavigationBarBackground" to 0xFF1C1A24L,
    "PlayStoreReviewNudgeBackground" to 0xFF221F2AL,
    "PlayStoreReviewNudgeCream" to 0xFF26222EL,
    "CelebrationBannerBackground" to 0xFF28231DL,
    "ErrorCardBackground" to 0xFF3A1D20L,
    "ControlSurface" to 0xFF26232EL,
    "EducationDismissBackground" to 0xFF2E2A36L,
    "ShimmerBaseColor" to 0xFF2A2732L,
    // Borders, dividers & tracks
    "BorderLight" to 0xFF2E2A38L,
    "CardBorder" to 0xFF322D3DL,
    "ControlBorder" to 0xFF3A3545L,
    "DividerGray" to 0xFF2F2B38L,
    "UsageBarTrack" to 0xFF2D263BL,
    "PlanCardHighlightBorder" to 0xFF6E56A6L,
    "SecondaryContainer" to 0xFF322D3CL,
    "IndicatorInactive" to 0xFF4A4752L,
    // Neutrals & text ramp (keep Vast dark for primary buttons; TypeKt.<clinit> replaces Vast text separately)
    "M3Gray" to 0xFFB8B3BEL,
    "Neutral50" to 0xFF18161EL,
    "Neutral100" to 0xFF221F2AL,
    "Neutral200" to 0xFF34303EL,
    "Neutral300" to 0xFF323836L,
    "Neutral400" to 0xFF6E6878L,
    "Neutral500" to 0xFFB0ABB6L,
    "Neutral600" to 0xFFC2BDC9L,
    "Neutral800" to 0xFFE4E1EAL,
    "Neutral850" to 0xFFECEAF0L,
    "Neutral900" to 0xFFF4F2F7L,
    "Vast" to 0xFF2A2438L,
    // Tinted surfaces
    "Dawn" to 0xFF2E2142L,
    "Primary200" to 0xFF1E1A29L,
    "Primary300" to 0xFF261E38L,
    "Primary400" to 0xFF32264AL,
    "Primary800" to 0xFFA974D6L,
    "EmptyStateTextColor" to 0xFFFF6B8BL,
    "M3Pink" to 0xFF35284AL,
    // Stats & word count accents
    "BetaGreen" to 0xFF4ADE80L,
    "StatsGreen" to 0xFF4ADE80L,
)

private val WHITE_SCREEN_AND_CONTAINER_CLASSES = setOf(
    "Lcom/wispr/design/components/AuthStatusPanelKt;",
    "Lcom/wispr/design/components/FlowModalBottomSheetKt;",
    "Lcom/wispr/design/components/OverlayBottomSheetKt;",
    "Lcom/wispr/design/components/PlanCardKt;",
    "Lcom/wispr/design/components/SearchComponentsKt;",
    "Lcom/wispr/design/components/SelectableComponentsKt;",
    "Lcom/wispr/design/components/SelectionFieldComponentsKt;",
    "Lcom/wispr/design/components/StyleCardKt;",
    "Lcom/wispr/design/components/TakeoverScaffoldKt;",
    "Lcom/wispr/design/components/WordLimitCardKt;",
    "Lcom/wispr/flowapp/activity/AccessibilityShortcutInfoActivity;",
    "Lcom/wispr/ui/account/AccountScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailOtpScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailSignInScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailSignUpScreenKt;",
    "Lcom/wispr/ui/auth/AuthEmailVerificationScreenKt;",
    "Lcom/wispr/ui/auth/AuthExistingProviderScreenKt;",
    "Lcom/wispr/ui/auth/AuthForgotPasswordScreenKt;",
    "Lcom/wispr/ui/auth/AuthSsoScreenKt;",
    "Lcom/wispr/ui/auth/composable/AuthComposableKt;",
    "Lcom/wispr/ui/composable/ListScreenComponentsKt;",
    "Lcom/wispr/ui/dashboard/DashboardScreenKt;",
    "Lcom/wispr/ui/dictionary/ComposableSingletons\$DictionaryScreenKt;",
    "Lcom/wispr/ui/dictionary/DictionaryScreenKt;",
    "Lcom/wispr/ui/feedbackreport/FeedbackReportScreenKt;",
    "Lcom/wispr/ui/home/composable/TranscriptLogCardKt;",
    "Lcom/wispr/ui/home/HomeScreenKt;",
    "Lcom/wispr/ui/home/composable/ComposableSingletons\$EducationCardPagerKt;",
    "Lcom/wispr/ui/home/composable/EducationCardPagerKt;",
    "Lcom/wispr/ui/home/composable/TranscriptLogCardKt;",
    "Lcom/wispr/ui/linkedin/LinkedInConnectScreenKt;",
    "Lcom/wispr/ui/onboarding/composable/AccessibilityPermissionComposableKt;",
    "Lcom/wispr/ui/onboarding/composable/BatteryGuidanceComposableKt;",
    "Lcom/wispr/ui/onboarding/composable/OnboardingCompletedComposableKt;",
    "Lcom/wispr/ui/onboarding/composable/OnboardingTiyValueRepComposableKt;",
    "Lcom/wispr/ui/onboarding/composable/RequestBackgroundExecutionComposableKt;",
    "Lcom/wispr/ui/onboarding/composable/work/RolePickerDialogKt;",
    "Lcom/wispr/ui/payment/internaltools/BillingPlanOverrideInternalScreenKt;",
    "Lcom/wispr/ui/payment/internaltools/WeeklyLimitOverrideInternalScreenKt;",
    "Lcom/wispr/ui/referrals/ComposableSingletons\$ReferralShareSheetKt;",
    "Lcom/wispr/ui/referrals/ReferralsScreenKt;",
    "Lcom/wispr/ui/reporttranscription/ReportTranscriptionScreenKt;",
    "Lcom/wispr/ui/settings/BubbleOpacityScreenKt;",
    "Lcom/wispr/ui/settings/BubbleSizeScreenKt;",
    "Lcom/wispr/ui/settings/LanguagesScreenKt;",
    "Lcom/wispr/ui/settings/SettingsItemKt;",
    "Lcom/wispr/ui/settings/SettingsScreenKt;",
    "Lcom/wispr/ui/snippets/ComposableSingletons\$SnippetsScreenKt;",
    "Lcom/wispr/ui/snippets/SnippetsScreenKt;",
    "Lcom/wispr/ui/styles/PersonalizationStepScreenKt;",
    "Lcom/wispr/ui/styles/StylePersonalizationScreenKt;",
    "Lcom/wispr/ui/styles/StyleSelectionBottomSheetKt;",
    "Lcom/wispr/ui/upgrade/composable/UpgradeComposableKt;",
    "Lcom/wispr/ui/view/BorderedCheckedItemKt;",
    "Lcom/wispr/ui/view/IconifiedInstructionParagraphKt;",
    "Lcom/wispr/ui/view/PromoCardKt;",
)

private val BLACK_TEXT_CLASSES = setOf(
    "Lcom/wispr/ui/account/AccountScreenKt;",
    "Lcom/wispr/ui/composable/ListScreenComponentsKt;",
    "Lcom/wispr/ui/dashboard/ComposableSingletons\$DashboardScreenKt;",
    "Lcom/wispr/ui/feedbackreport/FeedbackReportScreenKt;",
    "Lcom/wispr/ui/home/composable/TranscriptLogCardKt;",
    "Lcom/wispr/ui/onboarding/composable/AccessibilityPermissionComposableKt;",
    "Lcom/wispr/ui/referrals/ComposableSingletons\$ReferralShareSheetKt;",
    "Lcom/wispr/ui/styles/SegmentedPickerKt;",
    "Lcom/wispr/ui/view/RoundedBorderSquareKt;",
)

private val HARDCODED_DARK_COLOR_MAP = mapOf(
    // Light screens/cards/containers -> dark surfaces
    0xFFF5F5F5L to 0xFF121116L,
    0xFFF1F1F1L to 0xFF1B1922L,
    0xFFEBE9ECL to 0xFF221F2AL,
    0xFFFCFCFEL to 0xFF1B1922L,
    0xFFE0E0E0L to 0xFF2E2A38L,
    0xFFF4F2F5L to 0xFF26232EL,
    0xFFDFDDE0L to 0xFF2E2A38L,
    // Dark text -> readable light text
    0xFF000000L to 0xFFF4F2F7L,
    0xFF191521L to 0xFFF4F2F7L,
    0xFF1D1B20L to 0xFFF4F2F7L,
    0xFF656067L to 0xFFB8B3BEL,
    0xFF7F7B82L to 0xFFA39EA8L,
)

private fun packedComposeColor(argb: Long): String =
    "0x${(argb shl 32).toULong().toString(16)}L"

/**
 * Forces dark theme in `FlowAppTheme` and replaces `ColorKt`, `TypeKt`, and white/black
 * screen & container literals with a readable dark palette.
 */
@Suppress("unused")
val wisprFlowDarkModePatch = bytecodePatch(
    name = "Dark mode",
    description = "Enables dark theme and replaces hard-coded light surfaces and text colors with a dark palette.",
) {
    compatibleWith(COMPATIBILITY_WISPR_FLOW)

    execute {
        val themeMethod = FlowAppThemeFingerprint.method
        val themeInsns = themeMethod.implementation!!.instructions.toList()
        val isSystemDarkRef = themeInsns
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? MethodReference }
            .firstOrNull { it.returnType == "Z" && it.parameterTypes.size == 1 && it.parameterTypes[0] != "Z" }
        if (isSystemDarkRef != null) {
            val darkCls = mutableClassDefBy(isSystemDarkRef.definingClass)
            val darkMethod = darkCls.methods.first {
                it.name == isSystemDarkRef.name && it.parameterTypes == isSystemDarkRef.parameterTypes && it.returnType == "Z"
            }
            darkMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
        themeMethod.addInstructions(0, "const/4 p0, 0x1")

        // 1. Update ColorKt.<clinit> palette constants.
        val clinit = ColorKtClinitFingerprint.method
        val instructions = clinit.implementation!!.instructions
        val packColorRef = instructions
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? MethodReference }
            .firstOrNull { it.returnType == "J" && it.parameterTypes == listOf("J") }
            ?: error("Could not find Compose Color(long) helper in ColorKt.<clinit>")
        val packColorCall = "${packColorRef.definingClass}->${packColorRef.name}(J)J"

        val returnIdx = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(returnIdx >= 0) { "ColorKt.<clinit> missing return-void" }

        val sb = StringBuilder()
        for ((fieldName, argb) in DARK_COLOR_OVERRIDES) {
            sb.appendLine("const-wide v0, 0x${argb.toString(16)}L")
            sb.appendLine("invoke-static {v0, v1}, $packColorCall")
            sb.appendLine("move-result-wide v0")
            sb.appendLine("sput-wide v0, $COLOR_CLASS->$fieldName:J")
        }
        clinit.addInstructions(returnIdx, sb.toString())

        // 2. Replace ColorKt.getVast() and getNeutral200() (transcriptTimeStyle) in TypeKt.<clinit> with readable light colors.
        val typeClinit = TypeKtClinitFingerprint.method
        val typeInsns = typeClinit.implementation!!.instructions.toList()
        val lightTextPacked = packedComposeColor(0xFFF4F2F7L)
        val mutedTextPacked = packedComposeColor(0xFFB0ABB6L)
        for (i in typeInsns.indices.reversed()) {
            val ins = typeInsns[i]
            if (ins.opcode != Opcode.INVOKE_STATIC || ins !is ReferenceInstruction) continue
            val ref = ins.reference as? MethodReference ?: continue
            if (ref.definingClass != COLOR_CLASS) continue
            val replacement = when (ref.name) {
                "getVast" -> lightTextPacked
                "getNeutral200" -> mutedTextPacked
                else -> null
            } ?: continue
            val next = typeInsns.getOrNull(i + 1) ?: continue
            if (next.opcode == Opcode.MOVE_RESULT_WIDE) {
                val reg = (next as OneRegisterInstruction).registerA
                typeClinit.addInstructions(i + 2, "const-wide v$reg, $replacement")
            }
        }

        // 2b. In ButtonComponentsKt.AuthButton, contentColor reads ColorKt.getNeutral50(); keep it light on dark Vast.
        classDefByOrNull("Lcom/wispr/design/components/ButtonComponentsKt;")?.let { btnCls ->
            val mutableBtn = mutableClassDefBy(btnCls)
            mutableBtn.methods.filter { it.name.startsWith("AuthButton") }.forEach { m ->
                val insns = m.implementation?.instructions?.toList() ?: return@forEach
                for (i in insns.indices.reversed()) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.INVOKE_STATIC || ins !is ReferenceInstruction) continue
                    val ref = ins.reference as? MethodReference ?: continue
                    if (ref.definingClass == COLOR_CLASS && ref.name == "getNeutral50") {
                        val next = insns.getOrNull(i + 1) ?: continue
                        if (next.opcode == Opcode.MOVE_RESULT_WIDE) {
                            val reg = (next as OneRegisterInstruction).registerA
                            m.addInstructions(i + 2, "const-wide v$reg, $lightTextPacked")
                        }
                    }
                }
            }
        }

        // 3. Resolve Compose Color.White / Color.Black dynamically from AuthSsoComposable / Color$Companion.
        val colorWhiteField = AuthSsoComposableFingerprint.method.implementation!!.instructions
            .filter { it.opcode == Opcode.SGET_WIDE }
            .filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? FieldReference }
            .firstOrNull { !it.definingClass.startsWith("Lcom/wispr/") && it.type == "J" }
        if (colorWhiteField != null) {
            val colorCompanionClass = colorWhiteField.definingClass
            val whiteSig = "$colorCompanionClass->${colorWhiteField.name}:J"
            // In Compose Color$Companion.<clinit>, Black is the first sput-wide (0xff000000).
            val blackField = classDefByOrNull(colorCompanionClass)?.methods
                ?.firstOrNull { it.name == "<clinit>" }
                ?.implementation?.instructions
                ?.filter { it.opcode == Opcode.SPUT_WIDE }
                ?.filterIsInstance<ReferenceInstruction>()
                ?.mapNotNull { it.reference as? FieldReference }
                ?.firstOrNull { it.definingClass == colorCompanionClass && it.type == "J" }
            val blackSig = blackField?.let { "$colorCompanionClass->${it.name}:J" }

            classDefForEach { classDef ->
                val isWisprUiOrDesign = classDef.type.startsWith("Lcom/wispr/") &&
                    !classDef.type.startsWith(COLOR_CLASS) &&
                    !classDef.type.startsWith("Lcom/wispr/design/FlowColors") &&
                    !classDef.type.startsWith("Lcom/wispr/nano/NanoColorsKt")
                val isWhiteSurface = classDef.type in WHITE_SCREEN_AND_CONTAINER_CLASSES
                val isBlackText = blackSig != null && classDef.type in BLACK_TEXT_CLASSES
                if (!isWisprUiOrDesign && !isWhiteSurface && !isBlackText) return@classDefForEach

                var mc: MutableClass? = null
                classDef.methods.forEach { m ->
                    val insns = m.implementation?.instructions?.toList() ?: return@forEach
                    val edits = mutableListOf<Pair<Int, String>>()
                    for (i in insns.indices) {
                        val ins = insns[i]
                        // Replace hardcoded Color(0x...) literals passed to Compose Color(long) helper.
                        if (isWisprUiOrDesign && ins is com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction) {
                            val next = insns.getOrNull(i + 1)
                            if (next != null && next.opcode == Opcode.INVOKE_STATIC && next is ReferenceInstruction) {
                                val mref = next.reference as? MethodReference
                                if (mref != null && "${mref.definingClass}->${mref.name}(J)J" == packColorCall) {
                                    val mapped = HARDCODED_DARK_COLOR_MAP[ins.wideLiteral]
                                    if (mapped != null) {
                                        val reg = (ins as OneRegisterInstruction).registerA
                                        edits.add(i to "const-wide v$reg, 0x${mapped.toString(16)}L")
                                        continue
                                    }
                                }
                            }
                        }
                        if (ins.opcode != Opcode.SGET_WIDE || ins !is ReferenceInstruction) continue
                        val ref = ins.reference as? FieldReference ?: continue
                        val sig = "${ref.definingClass}->${ref.name}:J"
                        val reg = (ins as OneRegisterInstruction).registerA
                        if (isWhiteSurface && sig == whiteSig) {
                            val argb = if (classDef.type.contains("Card") || classDef.type.contains("Sheet")
                                || classDef.type.contains("Search") || classDef.type.contains("Item")
                                || classDef.type.contains("Field") || classDef.type.contains("Dialog")
                            ) {
                                0xFF1B1922L
                            } else {
                                0xFF121116L
                            }
                            edits.add(i to "const-wide v$reg, ${packedComposeColor(argb)}")
                        } else if (isBlackText && sig == blackSig) {
                            edits.add(i to "const-wide v$reg, $lightTextPacked")
                        }
                    }
                    if (edits.isNotEmpty()) {
                        val mutableCls = mc ?: mutableClassDefBy(classDef).also { mc = it }
                        val mutableMethod = mutableCls.methods.first {
                            it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                        }
                        for ((idx, smali) in edits) {
                            mutableMethod.replaceInstruction(idx, smali)
                        }
                    }
                }
            }
        }
    }
}
