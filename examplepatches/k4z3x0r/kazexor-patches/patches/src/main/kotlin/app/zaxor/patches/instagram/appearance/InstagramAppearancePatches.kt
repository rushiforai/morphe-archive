// patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAppearancePatches.kt
// Kotlin / Morphe Patcher 2.7 / 12 Appearance, Theme, Display & Navigation patches for Instagram X0R

package app.zaxor.patches.instagram.appearance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.APPEARANCE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.BASE_PRISM_COLORS
import app.zaxor.patches.instagram.shared.InstagramConstants.BASE_PRISM_COLORS_V2
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureTabListHook
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igEnsureStyleOverlay
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igIndexInTryBlock
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igManifestApplication
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamPReg
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igWrittenRegs
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.threads.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private val BASE_PRISM_BLACK_LITERALS = setOf(
    0x00000000ff0c1014L,
    -0x00F3EFEC00000000L, // 0xFF0C101400000000L (R8-inlined Compose Color ULong)
)

private val amoledOverlayResourcePatch = resourcePatch {
    execute {
        document("res/values/styles.xml").use { doc ->
            val existingAttrs = HashSet<String>()
            val items = doc.getElementsByTagName("item")
            for (i in 0 until items.length) {
                val el = items.item(i) as? org.w3c.dom.Element ?: continue
                val n = el.getAttribute("name")
                if (n.isNotEmpty()) existingAttrs.add(n)
            }
            val candidates = linkedMapOf(
                "igds_color_primary_background" to "@color/bds_black",
                "igds_color_secondary_background" to "@color/bds_black",
                "status_bar_background" to "@color/bds_black",
                "igds_color_elevated_background" to "@color/bds_black",
                "igds_color_media_background" to "@color/bds_black",
                "igds_color_clips_tab_bar_background" to "@color/bds_black",
                "igds_color_stories_loading_background" to "@color/bds_black",
                "igds_color_highlight_background" to "@color/bds_black",
                "igds_color_elevated_highlight_background" to "@color/bds_black",
                "android:windowBackground" to "@color/bds_black",
                "android:statusBarColor" to "@color/bds_black",
                "android:navigationBarColor" to "@color/bds_black",
            )
            val validAttrs = candidates.filterKeys { it.startsWith("android:") || it in existingAttrs }
            doc.igEnsureStyleOverlay("X0rAmoledOverlay", validAttrs)
        }
    }
}

// ── 86. True AMOLED Pure Black Theme (Reversible View + Compose Prism) ───────

@Suppress("unused")
val amoledPureBlackPatch = bytecodePatch(
    name = "True AMOLED pure-black theme",
    description = "Applies a reversible #000000 pure-black overlay across both View styles (X0rAmoledOverlay) and Compose BasePrismColors/BasePrismColorsV2 without mutating stock colors. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch, amoledOverlayResourcePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.AMOLED_PURE_BLACK)

        fun hookComposeBlack(descriptor: String, fieldName: String) {
            val cls = mutableClassDefByOrNull(descriptor) ?: return
            val clinit = cls.methods.singleOrNull { it.name == "<clinit>" && it.parameterTypes.isEmpty() } ?: return
            val code = clinit.instructions.toList()
            val sputIdx = code.indices.singleOrNull { i ->
                code[i].opcode == Opcode.SPUT_WIDE && code[i].igFieldRef()?.let { f ->
                    f.definingClass == descriptor && f.name == fieldName && f.type == "J"
                } == true
            } ?: return
            val reg = (code[sputIdx] as? OneRegisterInstruction)?.registerA ?: return
            val hasNearBlack = (0 until sputIdx).any { i ->
                code[i].opcode == Opcode.CONST_WIDE &&
                    (code[i] as? WideLiteralInstruction)?.wideLiteral in BASE_PRISM_BLACK_LITERALS &&
                    (code[i] as? OneRegisterInstruction)?.registerA == reg
            }
            if (hasNearBlack && reg < 15) {
                clinit.addInstructions(
                    sputIdx,
                    """
                        invoke-static { v$reg, v${reg + 1} }, $APPEARANCE_CLASS->composeBlack(J)J
                        move-result-wide v$reg
                    """.trimIndent(),
                )
            }
        }

        hookComposeBlack(BASE_PRISM_COLORS, "BLACK")
        hookComposeBlack(BASE_PRISM_COLORS_V2, "GRAY_1600")

        // Also intercept NoteBubbleView.setBubbleBackgroundColor(I)V for pure-black Direct Notes bubbles
        mutableClassDefByOrNull("Lcom/instagram/direct/inbox/notes/ui/NoteBubbleView;")?.methods?.firstOrNull {
            it.name == "setBubbleBackgroundColor" && it.returnType == "V" &&
                it.parameterTypes.map(Any::toString) == listOf("I") && it.implementation != null
        }?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $APPEARANCE_CLASS->filterAmoledColor(I)I
                move-result p1
            """.trimIndent(),
        )
    }
}

// ── 87. Custom Accent Color Studio ───────────────────────────────────────────

@Suppress("unused")
val accentColorStudioPatch = bytecodePatch(
    name = "Custom Accent Color Studio",
    description = "Customizes accent highlight colors across both Instagram DSP ColorData tokens and Instagram X0R controls with custom hex presets. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.ACCENT_COLOR_STUDIO)

        // Hook kept com.facebook.dsp.core.ColorData.<init> integer color parameters (replaces exact IG accent blues)
        mutableClassDefByOrNull("Lcom/facebook/dsp/core/ColorData;")?.methods?.filter {
            it.name == "<init>" && it.implementation != null && it.parameterTypes.count { p -> p.toString() == "I" } >= 2
        }?.forEach { ctor ->
            val intIndices = ctor.parameterTypes.indices.filter { ctor.parameterTypes[it].toString() == "I" }
            val snippet = intIndices.joinToString("\n") { idx ->
                val p = ctor.igParamPReg(idx)
                """
                    invoke-static/range { p$p .. p$p }, $APPEARANCE_CLASS->tintAccentColor(I)I
                    move-result p$p
                """.trimIndent()
            }
            if (snippet.isNotEmpty()) {
                ctor.addInstructions(0, snippet)
            }
        }
    }
}

// ── 88. Liquid Glass Navigation Bar & TextureView Surface ────────────────────

@Suppress("unused")
val liquidGlassTabBarPatch = bytecodePatch(
    name = "Liquid Glass navigation bar",
    description = "Applies a floating Liquid Glass pill over the bottom tab bar and optionally switches videos to TextureView (via getEnforceTextureView) for smooth translucency. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.LIQUID_GLASS_TAB_BAR)

        // Hook getEnforceTextureView callers so TextureView refraction is runtime-toggleable
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    it.igMethodRef()?.let { r -> r.name == "getEnforceTextureView" && r.returnType == "Z" } == true
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                for (i in code.indices.reversed()) {
                    if (code[i].igMethodRef()?.let { r -> r.name == "getEnforceTextureView" && r.returnType == "Z" } == true &&
                        code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT
                    ) {
                        val reg = (code[i + 1] as OneRegisterInstruction).registerA
                        if (reg < 16) {
                            m.addInstructions(
                                i + 2,
                                """
                                    invoke-static { v$reg }, $APPEARANCE_CLASS->shouldForceTextureView(Z)Z
                                    move-result v$reg
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }

        // Settings-screen hide polish (jellyfinsta 3.13.4 parity): hide floating Liquid Glass tab bar on native Settings screens
        val settingsScreenCls = Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
            parameters = listOf("L", "Ljava/lang/String;"),
            strings = listOf("screen_id", "entry_point"),
        ).classDefOrNull
        if (settingsScreenCls != null) {
            mutableClassDefBy(settingsScreenCls).methods.forEach { m ->
                val pts = m.parameterTypes.map(Any::toString)
                val isOpenHook = (m.name == "onViewCreated" && pts == listOf("Landroid/view/View;", "Landroid/os/Bundle;") && m.returnType == "V") ||
                    (m.name == "onResume" && pts.isEmpty() && m.returnType == "V")
                if (isOpenHook && m.implementation != null && !m.igBranchesToEntry()) {
                    m.addInstructions(
                        0,
                        "invoke-static/range { p0 .. p0 }, $APPEARANCE_CLASS->onSettingsScreenOpened(Ljava/lang/Object;)V",
                    )
                }
            }
        }
        Fingerprint(
            name = "onDestroy",
            parameters = emptyList(),
            returnType = "V",
            strings = listOf("IgFragment.onDestroy"),
        ).methodOrNull?.let { m ->
            if (!m.igBranchesToEntry()) {
                m.addInstructions(
                    0,
                    "invoke-static/range { p0 .. p0 }, $APPEARANCE_CLASS->onSettingsScreenDestroyed(Ljava/lang/Object;)V",
                )
            }
        }
        Fingerprint(
            name = "onResume",
            parameters = emptyList(),
            returnType = "V",
            strings = listOf("IgTabHostFragment.onResume"),
        ).methodOrNull?.let { m ->
            if (!m.igBranchesToEntry()) {
                m.addInstructions(
                    0,
                    "invoke-static/range { p0 .. p0 }, $APPEARANCE_CLASS->onTabHostResumed(Ljava/lang/Object;)V",
                )
            }
        }
    }
}

// ── 89. Customize Bottom Navigation Tabs ─────────────────────────────────────

@Suppress("unused")
val customizeNavTabsPatch = bytecodePatch(
    name = "Customize bottom navigation tabs",
    description = "Hide or customize bottom navigation tabs (Reels, Create, Search) and choose your start tab structurally. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOMIZE_NAV_TABS)
        ensureTabListHook()
    }
}

// ── 77. Force SDR Display (Fix Washed-Out OLED HDR Blacks) ───────────────────

@Suppress("unused")
val forceSdrDisplayPatch = bytecodePatch(
    name = "Force SDR display mode",
    description = "Reroutes every Window.setColorMode(int) call across the DEX to pin windows to SDR so OLED dark blacks stay deep instead of washing out under HDR. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FORCE_SDR_DISPLAY)

        val hdrSurfaceBridge = "${EXTENSION_PREFIX}InstagramHdrSurfaceBridge;"
        val hdrTargets = mapOf(
            "Landroid/view/Window;->setColorMode(I)V"
                to "$APPEARANCE_CLASS->setColorMode(Landroid/view/Window;I)V",
            "Landroid/view/Window;->setDesiredHdrHeadroom(F)V"
                to "$APPEARANCE_CLASS->setWindowDesiredHdrHeadroom(Landroid/view/Window;F)V",
            "Landroid/view/SurfaceView;->setDesiredHdrHeadroom(F)V"
                to "$APPEARANCE_CLASS->setSurfaceDesiredHdrHeadroom(Landroid/view/SurfaceView;F)V",
            "Landroid/view/SurfaceControl\$Transaction;->setDesiredHdrHeadroom(Landroid/view/SurfaceControl;F)Landroid/view/SurfaceControl\$Transaction;"
                to "$hdrSurfaceBridge->setTransactionDesiredHdrHeadroom(Landroid/view/SurfaceControl\$Transaction;Landroid/view/SurfaceControl;F)Landroid/view/SurfaceControl\$Transaction;",
            "Landroid/view/SurfaceControl\$Transaction;->setExtendedRangeBrightness(Landroid/view/SurfaceControl;FF)Landroid/view/SurfaceControl\$Transaction;"
                to "$hdrSurfaceBridge->setTransactionExtendedRangeBrightness(Landroid/view/SurfaceControl\$Transaction;Landroid/view/SurfaceControl;FF)Landroid/view/SurfaceControl\$Transaction;",
        )

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ins.igMethodRef()?.toString() in hdrTargets
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    val target = ins.igMethodRef()?.toString()?.let(hdrTargets::get) ?: return@forEachIndexed
                    val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                    val regList = ins.igRegisterList()
                    m.replaceInstruction(
                        idx,
                        "invoke-static${if (isRange) "/range" else ""} { $regList }, $target",
                    )
                }
            }
        }
    }
}

// ── 92. High Refresh Rate Display Lock (120Hz / 90Hz / 60Hz) ─────────────────

@Suppress("unused")
val screenRefreshRatePatch = bytecodePatch(
    name = "High refresh rate display lock",
    description = "Locks Instagram windows to the highest supported refresh rate (120Hz/90Hz/60Hz) for ultra-smooth scrolling. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SCREEN_REFRESH_RATE)
    }
}

// ── 93. AMOLED Night Dimmer & Blue-Light Filter ──────────────────────────────

@Suppress("unused")
val amoledNightDimmerPatch = bytecodePatch(
    name = "AMOLED night dimmer and blue filter",
    description = "Adds a touch-transparent sub-1% night dimming overlay and optional warm amber filter for dark rooms. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.AMOLED_NIGHT_DIMMER)
    }
}

// ── 94. Custom Home Header Text ──────────────────────────────────────────────

@Suppress("unused")
val customHomeHeaderPatch = bytecodePatch(
    name = "Custom Home header text",
    description = "Lets you personalize the Home feed header wordmark text inside Instagram X0R. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_HOME_HEADER)
    }
}

// ── 81. Suppress Noisy Refresh Error Toasts ("Couldn't refresh feed") ────────

@Suppress("unused")
val hideInstagramPopupsPatch = bytecodePatch(
    name = "Suppress noisy refresh error toasts",
    description = "Intercepts Instagram's Toast subclass show() to silence repeated network-block error pills cleanly (toggleable live; disabled by default inside X0R). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_INSTAGRAM_POPUPS)
        classDefForEach { cls ->
            if (cls.superclass != "Landroid/widget/Toast;") return@classDefForEach
            val hasShow = cls.methods.any { it.name == "show" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
            if (!hasShow) return@classDefForEach
            mutableClassDefBy(cls).methods
                .firstOrNull { it.name == "show" && it.parameterTypes.isEmpty() && it.returnType == "V" }
                ?.let { m ->
                    if (m.igLocalCount() >= 1) {
                        m.igReturnVoidIf(NETWORK_FEED_CLASS, "shouldSuppressToast")
                    }
                }
        }
    }
}

// ── 82. Hide Threads Button & Bio Chip on Profiles ───────────────────────────

@Suppress("unused")
val hideProfileThreadsButtonPatch = bytecodePatch(
    name = "Hide Threads button on profiles",
    description = "Removes the Threads shortcut from the profile top action bar (resolved dynamically by resource entry name, zero hardcoded IDs) and hides the Threads bio badge. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PROFILE_THREADS_BUTTON)

        // 1) ProfileActionBar top-bar button list (resolves icon by runtime entry name "instagram_app_threads*")
        val barCls = mutableClassDefByOrNull("Lcom/instagram/profile/actionbar/ProfileActionBar;")
        val igLin = "Lcom/instagram/common/ui/base/IgLinearLayout;"
        if (barCls != null) {
            for (m in barCls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                val builderCallIdx = code.indices.firstOrNull { i ->
                    val ins = code[i]
                    (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ins.igMethodRef()?.let { r ->
                            val pts = r.parameterTypes.map(Any::toString)
                            pts.count { it == igLin } == 2 && pts.count { it == "Ljava/util/List;" } == 1
                        } == true
                } ?: continue
                val builderRef = code[builderCallIdx].igMethodRef()!!
                val listParamPos = builderRef.parameterTypes.indexOfFirst { it.toString() == "Ljava/util/List;" }
                val listReg = when (val ins = code[builderCallIdx]) {
                    is FiveRegisterInstruction -> listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG).getOrNull(listParamPos) ?: -1
                    is RegisterRangeInstruction -> ins.startRegister + listParamPos
                    else -> -1
                }
                if (listReg < 0) continue

                // Inspect builder method to discover buttonType and its int icon resource ID field
                val builderMethod = classDefByOrNull(builderRef.definingClass)?.methods?.singleOrNull {
                    it.name == builderRef.name && it.parameterTypes.map(Any::toString) == builderRef.parameterTypes.map(Any::toString)
                }
                val bCode = builderMethod?.implementation?.instructions?.toList().orEmpty()
                val buttonType = bCode.indices.firstNotNullOfOrNull { j ->
                    if (bCode[j].igMethodRef()?.toString() == "Ljava/util/Iterator;->next()Ljava/lang/Object;" &&
                        bCode.getOrNull(j + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                        bCode.getOrNull(j + 2)?.opcode == Opcode.CHECK_CAST
                    ) {
                        ((bCode[j + 2] as? ReferenceInstruction)?.reference as? TypeReference)?.type
                    } else null
                }
                val iconField = buttonType?.let { bt ->
                    classDefByOrNull(bt)?.fields?.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I" }
                }
                if (buttonType != null && iconField != null && builderMethod != null) {
                    val mutBuilder = mutableClassDefBy(builderRef.definingClass).methods.single {
                        it.name == builderMethod.name && it.parameterTypes == builderMethod.parameterTypes && it.returnType == builderMethod.returnType
                    }
                    val listP = mutBuilder.igParamPReg(listParamPos)
                    val listV = mutBuilder.igParamVReg(listParamPos)
                    if (!mutBuilder.igBranchesToEntry() && listV < 256) {
                        igMakeClassPublic(buttonType)
                        igMakeFieldPublic(iconField)
                        igRewriteStaticStub(
                            APPEARANCE_CLASS, "profileButtonIconId", listOf("Ljava/lang/Object;"), "I", 1,
                            """
                                instance-of v0, p0, $buttonType
                                if-eqz v0, :zero_id
                                check-cast p0, $buttonType
                                iget v0, p0, $iconField
                                return v0
                                :zero_id
                                const/4 v0, 0x0
                                return v0
                            """,
                        )
                        // Hook at entry of static builderMethod on its List parameter (never clobbers ArrayList register in caller)
                        mutBuilder.addInstructions(
                            0,
                            """
                                invoke-static/range { p$listP .. p$listP }, $APPEARANCE_CLASS->filterProfileActionButtons(Ljava/util/List;)Ljava/util/List;
                                move-result-object p$listP
                            """.trimIndent(),
                        )
                        break
                    }
                }
            }
        }

        // 2) Threads bio chip ("tap_threads_banner" & "impression_threads_banner")
        var chipType: String? = null
        classDefForEach { cls ->
            if (chipType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasCtor = cls.methods.any { m ->
                m.name == "<init>" && m.igLoadsString("tap_threads_banner") && m.igLoadsString("impression_threads_banner")
            }
            if (hasCtor) chipType = cls.type
        }
        chipType?.let { ct ->
            var adder: com.android.tools.smali.dexlib2.iface.Method? = null
            classDefForEach { cls ->
                if (adder != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" || m.parameterTypes.size != 4) continue
                    if (m.parameterTypes[0].toString() != USER_SESSION || m.parameterTypes[3].toString() != "Ljava/util/List;") continue
                    val code = m.implementation?.instructions?.toList() ?: continue
                    val makesChip = code.any {
                        it.opcode == Opcode.NEW_INSTANCE && ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == ct
                    }
                    val addsToList = code.any { it.igMethodRef()?.toString() == "Ljava/util/List;->add(Ljava/lang/Object;)Z" }
                    if (makesChip && addsToList) {
                        adder = m
                        break
                    }
                }
            }
            adder?.let { found ->
                mutableClassDefBy(found.definingClass).methods.single {
                    it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType
                }.igReturnVoidIf(APPEARANCE_CLASS, "shouldHideThreadsButton")
            }
        }
    }
}

// ── 83. Allow Landscape & Split-Screen Multi-Window ──────────────────────────

private val resizeableManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.igManifestApplication().setAttribute("android:resizeableActivity", "true")
        }
    }
}

@Suppress("unused")
val allowLandscapeSplitScreenPatch = bytecodePatch(
    name = "Allow landscape and split-screen",
    description = "Enables multi-window resizing in AndroidManifest and routes Activity.setRequestedOrientation(int) so forced portrait locks relax when enabled. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch, resizeableManifestPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.ALLOW_LANDSCAPE_SPLIT_SCREEN)

        val setOrientSig = "Landroid/app/Activity;->setRequestedOrientation(I)V"
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ins.igMethodRef()?.toString() == setOrientSig
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    if (ins.igMethodRef()?.toString() != setOrientSig) return@forEachIndexed
                    val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                    m.replaceInstruction(
                        idx,
                        "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $APPEARANCE_CLASS->setRequestedOrientationBridge(Landroid/app/Activity;I)V",
                    )
                }
            }
        }
    }
}

// ── 84. Show If a Profile Follows You (Profile Header Pronouns Slot) ─────────

@Suppress("unused")
val showFollowsYouBadgePatch = bytecodePatch(
    name = "Show if a profile follows you",
    description = "Displays Follows you, Mutual, or Doesn't follow you directly beside the name on other accounts' profiles using fresh profile-screen Pando & RelationshipInfoDict state. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_FOLLOWS_YOU_BADGE)

        val viewModelType = "Lcom/instagram/profile/fragment/UserDetailViewModel;"
        val profileFragType = "Lcom/instagram/profile/fragment/UserDetailFragment;"
        val relationshipType = "Lcom/instagram/api/schemas/RelationshipInfoDict;"
        val boolObjType = "Ljava/lang/Boolean;"
        val strType = "Ljava/lang/String;"
        val objType = "Ljava/lang/Object;"
        val viewType = "Landroid/view/View;"
        val textViewType = "Landroid/widget/TextView;"
        val constOps = setOf(Opcode.CONST, Opcode.CONST_16, Opcode.CONST_HIGH16, Opcode.CONST_4)
        val moveOps = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)

        fun Instruction.isSetVis(slotType: String, reg: Int): Boolean {
            val r = igMethodRef() ?: return false
            return (opcode == Opcode.INVOKE_INTERFACE || opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                r.definingClass == slotType && r.name == "setVisibility" &&
                r.parameterTypes.map(Any::toString) == listOf("I") &&
                igArgRegs().firstOrNull() == reg
        }

        // Single pass: find bindFullName binder + RelationshipInfoDict dump getters
        val binders = ArrayList<Pair<String, com.android.tools.smali.dexlib2.iface.Method>>()
        val dumpedGetters = HashMap<String, MutableSet<String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.igLoadsString("bindFullName")) {
                    binders += cls.type to m
                }
                if (m.parameterTypes.any { it.toString() == relationshipType }) {
                    val c = m.implementation?.instructions?.toList() ?: continue
                    for (at in c.indices) {
                        val ins = c[at]
                        if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) continue
                        val key = ((ins as ReferenceInstruction).reference as? StringReference)?.string ?: continue
                        val next = c.getOrNull(at + 1) ?: continue
                        val ref = next.igMethodRef() ?: continue
                        if ((next.opcode == Opcode.INVOKE_INTERFACE || next.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                            ref.definingClass == relationshipType && ref.parameterTypes.isEmpty() && ref.returnType == boolObjType
                        ) {
                            dumpedGetters.getOrPut(key) { LinkedHashSet() } += ref.name
                        }
                    }
                }
            }
        }

        val (binderType, binderRo) = binders.singleOrNull() ?: return@execute
        val bCode = binderRo.implementation?.instructions?.toList() ?: return@execute
        val namedAt = bCode.indices.firstOrNull { igStringLoadedAt(bCode, it) == "bindFullName" } ?: return@execute
        val namedEnd = when (bCode[namedAt].opcode) {
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> namedAt
            else -> if (bCode.getOrNull(namedAt + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) namedAt + 1 else return@execute
        }
        val beginAt = (namedEnd + 1 until bCode.size).firstOrNull { bCode[it].opcode == Opcode.INVOKE_STATIC } ?: return@execute
        val startRef = bCode[beginAt].igMethodRef() ?: return@execute
        val namedReg = (bCode[namedEnd] as? OneRegisterInstruction)?.registerA ?: return@execute
        if (startRef.parameterTypes.firstOrNull()?.toString() != strType || bCode[beginAt].igArgRegs().firstOrNull() != namedReg) {
            return@execute
        }
        val endAt = (beginAt + 1 until bCode.size).firstOrNull { bCode[it].igMethodRef()?.toString() == startRef.toString() } ?: bCode.size
        val section = (beginAt + 1) until endAt

        data class ShownSlot(val call: Int, val field: FieldReference, val slotReg: Int, val guard: Int?)
        val shownSites = section.mapNotNull { at ->
            val read = bCode[at]
            if (read.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            val field = read.igFieldRef() ?: return@mapNotNull null
            val slotReg = (read as OneRegisterInstruction).registerA
            val check = bCode.getOrNull(at + 1)
            val guarded = check != null && (check.opcode == Opcode.IF_EQZ || check.opcode == Opcode.IF_NEZ) &&
                (check as OneRegisterInstruction).registerA != slotReg
            val askAt = if (guarded) at + 2 else at + 1
            val askRef = bCode.getOrNull(askAt)?.igMethodRef() ?: return@mapNotNull null
            if (bCode[askAt].opcode != Opcode.INVOKE_INTERFACE || askRef.definingClass != field.type ||
                askRef.name != "getView" || askRef.parameterTypes.isNotEmpty() || askRef.returnType != viewType ||
                bCode[askAt].igArgRegs() != listOf(slotReg)
            ) return@mapNotNull null
            val mov = bCode.getOrNull(askAt + 1) ?: return@mapNotNull null
            if (mov.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapNotNull null
            val viewReg = (mov as OneRegisterInstruction).registerA
            val cast = bCode.getOrNull(askAt + 2) ?: return@mapNotNull null
            if (cast.opcode != Opcode.CHECK_CAST || (cast as OneRegisterInstruction).registerA != viewReg ||
                ((cast as ReferenceInstruction).reference as? TypeReference)?.type != textViewType
            ) return@mapNotNull null
            val setTxt = bCode.getOrNull(askAt + 3)?.igMethodRef() ?: return@mapNotNull null
            if (setTxt.name != "setText" || setTxt.parameterTypes.map(Any::toString) != listOf("Ljava/lang/CharSequence;") ||
                bCode[askAt + 3].igArgRegs().firstOrNull() != viewReg
            ) return@mapNotNull null
            if (bCode.getOrNull(askAt + 4)?.isSetVis(field.type, slotReg) != true) return@mapNotNull null
            ShownSlot(askAt + 4, field, slotReg, if (guarded) at + 1 else null)
        }
        val shownSite = shownSites.singleOrNull() ?: return@execute
        val slotField = shownSite.field
        val slotType = slotField.type

        val hiddenAt = section.mapNotNull { at ->
            if (bCode[at].opcode != Opcode.IGET_OBJECT || bCode[at].igFieldRef()?.toString() != slotField.toString()) {
                return@mapNotNull null
            }
            val reg = (bCode[at] as OneRegisterInstruction).registerA
            (at + 1..minOf(at + 3, bCode.size - 1)).firstOrNull { bCode[it].isSetVis(slotType, reg) }?.takeIf { callAt ->
                (at + 1 until callAt).all { bCode[it].opcode in moveOps && (bCode[it] as OneRegisterInstruction).registerA != reg }
            }
        }.singleOrNull() ?: return@execute

        val hides = LinkedHashMap<Int, Int>()
        hides[hiddenAt] = bCode[hiddenAt].igArgRegs().first()
        shownSite.guard?.let { gIdx ->
            val addrs = IntArray(bCode.size + 1)
            for (i in bCode.indices) addrs[i + 1] = addrs[i] + bCode[i].codeUnits
            val targetAddr = addrs[gIdx] + (bCode[gIdx] as OffsetInstruction).codeOffset
            val tgtIdx = (0 until bCode.size).firstOrNull { addrs[it] == targetAddr }
            if (tgtIdx != null) {
                val hideAt = (tgtIdx until minOf(tgtIdx + 3, bCode.size)).firstOrNull { i ->
                    bCode[i].opcode !in moveOps || (bCode[i] as OneRegisterInstruction).registerA == shownSite.slotReg
                }
                if (hideAt != null && bCode[hideAt].isSetVis(slotType, shownSite.slotReg)) {
                    hides[hideAt] = shownSite.slotReg
                }
            }
        }

        // Resolve header parameter -> UserDetailViewModel -> User (supports direct field & IG 453-457 LiveData/StateFlow holder)
        val headerTriple = binderRo.parameterTypes.withIndex().mapNotNull { (idx, p) ->
            val pType = p.toString()
            val vmField = classDefByOrNull(pType)?.fields?.singleOrNull {
                it.type == viewModelType && !AccessFlags.STATIC.isSet(it.accessFlags)
            }
            vmField?.let { Triple(idx, pType, it) }
        }.singleOrNull() ?: return@execute
        val (headerParamIdx, headerType, viewModelField) = headerTriple

        val vmCls = classDefByOrNull(viewModelType) ?: return@execute
        fun findLiveValue(type: String): Pair<MethodReference, Boolean>? {
            val seen = HashSet<String>()
            fun walk(cur: String): Pair<MethodReference, Boolean>? {
                if (!seen.add(cur)) return null
                val c = classDefByOrNull(cur) ?: return null
                c.methods.firstOrNull {
                    it.name == "getValue" && it.parameterTypes.isEmpty() && it.returnType == objType
                }?.let {
                    val isIface = AccessFlags.INTERFACE.isSet(c.accessFlags)
                    return ImmutableMethodReference(cur, it.name, emptyList(), it.returnType) to isIface
                }
                for (iface in c.interfaces) walk(iface.toString())?.let { return it }
                c.superclass?.let { sc -> walk(sc)?.let { return it } }
                return null
            }
            return walk(type)
        }

        val userCls = classDefByOrNull(USER_CLASS_IG) ?: return@execute
        val userSuperTypes = HashSet<String>().apply {
            add(USER_CLASS_IG)
            add(objType)
            val q = ArrayDeque<String>()
            q.add(USER_CLASS_IG)
            while (q.isNotEmpty()) {
                val cur = q.removeFirst()
                val c = classDefByOrNull(cur) ?: continue
                c.superclass?.let { if (add(it)) q.add(it) }
                for (iface in c.interfaces) {
                    val itype = iface.toString()
                    if (add(itype)) q.add(itype)
                }
            }
        }

        val directUserField: FieldReference? = vmCls.fields.singleOrNull {
            it.type == USER_CLASS_IG && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        var liveField: FieldReference? = null
        var liveGetValue: MethodReference? = null
        var liveGetValueIsInterface = true
        var userHolderField: FieldReference? = null
        if (directUserField == null) {
            val userSetter = vmCls.methods.singleOrNull { m ->
                val pts = m.parameterTypes.map(Any::toString)
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.implementation != null &&
                    (pts == listOf(viewModelType, USER_CLASS_IG) ||
                        (pts.size == 2 && pts[1] == viewModelType && pts[0].startsWith("L") && pts[0] != viewModelType))
            } ?: return@execute
            val sCode = userSetter.implementation!!.instructions.toList()
            liveField = sCode.indices.mapNotNull { at ->
                val r = sCode[at]
                val f = r.igFieldRef() ?: return@mapNotNull null
                if (r.opcode != Opcode.IGET_OBJECT || f.definingClass != viewModelType || findLiveValue(f.type) == null) {
                    return@mapNotNull null
                }
                val setVal = sCode.getOrNull(at + 1)?.igMethodRef()
                f.takeIf { setVal?.parameterTypes?.map(Any::toString) == listOf(objType) && setVal.returnType == "Z" }
            }.singleOrNull() ?: return@execute
            val livePair = findLiveValue(liveField.type) ?: return@execute
            liveGetValue = livePair.first
            liveGetValueIsInterface = livePair.second
            fun holderReads(insns: List<Instruction>, receiver: Int?): List<FieldReference> = insns.mapNotNull { ins ->
                ins.igFieldRef()?.takeIf { f ->
                    ins.opcode == Opcode.IGET_OBJECT && f.definingClass != viewModelType &&
                        (receiver == null || (ins as? TwoRegisterInstruction)?.registerB == receiver) &&
                        f.type in userSuperTypes
                }
            }
            val made = sCode.filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }.toSet()
            val getters = sCode.mapNotNull { ins ->
                ins.igMethodRef()?.takeIf { ins.opcode == Opcode.INVOKE_VIRTUAL && it.definingClass in made && it.parameterTypes.isEmpty() }
            }.mapNotNull { ref ->
                classDefByOrNull(ref.definingClass)?.methods?.singleOrNull {
                    it.name == ref.name && it.parameterTypes.isEmpty() && it.returnType == ref.returnType && it.implementation != null
                }
            }
            userHolderField = holderReads(sCode, null).ifEmpty {
                getters.flatMap { g -> holderReads(g.implementation!!.instructions.toList(), g.igLocalCount()) }
            }.singleOrNull() ?: return@execute
        }

        // Optional UserCache fallback for IG 457+ when StateFlow holds a non-User Pando tree node
        val userCacheType = "Lcom/instagram/user/model/UserCache;"
        val vmUserIdGetter = vmCls.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty() &&
                m.returnType == strType && m.igLoadsString("INVALID_USER_ID")
        }
        val userCacheCls = classDefByOrNull(userCacheType)
        val userCacheGetInstance = userCacheCls?.methods?.singleOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == userCacheType &&
                m.parameterTypes.map(Any::toString) == listOf(USER_SESSION)
        }
        val userCacheGetById = vmCls.methods.firstOrNull { it.name == "<init>" }?.implementation?.instructions?.toList()?.let { initCode ->
            initCode.indices.firstNotNullOfOrNull { idx ->
                val ref = initCode[idx].igMethodRef() ?: return@firstNotNullOfOrNull null
                if (initCode[idx].opcode != Opcode.INVOKE_VIRTUAL || ref.definingClass != userCacheType ||
                    ref.returnType != USER_CLASS_IG || ref.parameterTypes.map(Any::toString) != listOf(strType)
                ) return@firstNotNullOfOrNull null
                val uidReg = initCode[idx].igArgRegs().getOrNull(1) ?: return@firstNotNullOfOrNull null
                val comparedWithSessionId = (idx + 1 until minOf(idx + 15, initCode.size)).any { j ->
                    initCode[j].opcode == Opcode.IGET_OBJECT && initCode[j].igFieldRef()?.let { f ->
                        f.definingClass == USER_SESSION && f.name == "userId"
                    } == true && (j + 1..minOf(j + 2, initCode.size - 1)).any { k ->
                        uidReg in initCode[k].igArgRegs()
                    }
                }
                if (comparedWithSessionId) {
                    userCacheCls?.methods?.singleOrNull { m ->
                        m.name == ref.name && m.returnType == USER_CLASS_IG && m.parameterTypes.map(Any::toString) == listOf(strType)
                    }
                } else null
            }
        }
        val hasUserCacheFallback = vmUserIdGetter != null && userCacheGetInstance != null && userCacheGetById != null &&
            igMakeMethodPublic(vmUserIdGetter) && igMakeMethodPublic(userCacheGetInstance) && igMakeMethodPublic(userCacheGetById)

        val userFollowedBy = userCls.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() &&
                it.returnType == boolObjType && it.igLoadsString("followed_by")
        } ?: return@execute
        val userFriendship = userCls.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() &&
                it.returnType == relationshipType && it.igLoadsString("friendship_status")
        } ?: return@execute
        val relFollowedBy = dumpedGetters["followed_by"]?.singleOrNull() ?: return@execute
        val relFollowing = dumpedGetters["following"]?.singleOrNull()

        // User ID getter via User.hashCode() (supports direct call and 454+ Redex-inlined field reads)
        val userHash = userCls.methods.singleOrNull {
            it.name == "hashCode" && it.parameterTypes.isEmpty() && it.returnType == "I" && !AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: return@execute
        val hashCodeInsns = userHash.implementation?.instructions?.filter { it.opcode != Opcode.NOP }.orEmpty()
        val idGetterNames = hashCodeInsns.mapNotNull { it.igMethodRef() }
            .filter { it.definingClass == USER_CLASS_IG && it.parameterTypes.isEmpty() && it.returnType == strType }
            .map { it.name }.distinct().ifEmpty {
                val hashAt = hashCodeInsns.indexOfFirst {
                    it.igMethodRef()?.let { r -> r.definingClass == strType && r.name == "hashCode" } == true
                }
                if (hashAt <= 0) emptyList() else {
                    val reads = hashCodeInsns.subList(0, hashAt).map { it.opcode to (it as? ReferenceInstruction)?.reference }
                    userCls.methods.filter { m ->
                        val body = m.implementation?.instructions?.filter { it.opcode != Opcode.NOP }
                        !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty() && m.returnType == strType &&
                            body != null && body.lastOrNull()?.opcode == Opcode.RETURN_OBJECT &&
                            body.dropLast(1).map { it.opcode to (it as? ReferenceInstruction)?.reference } == reads
                    }.map { it.name }.distinct()
                }
            }
        val userIdGetterName = idGetterNames.singleOrNull() ?: return@execute
        val userIdGetter = userCls.methods.singleOrNull {
            it.name == userIdGetterName && it.parameterTypes.isEmpty() && it.returnType == strType
        } ?: return@execute

        val sessionField = classDefByOrNull(headerType)?.fields?.singleOrNull {
            it.type == USER_SESSION && !AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: return@execute

        // Optional fresh profile-screen Pando answer discovery (from UserDetailFragment options sheet)
        data class ScreenAnswer(
            val answerField: FieldReference,
            val valueCall: String,
            val holderType: String,
            val treeField: FieldReference,
            val reinterpret: String,
            val retype: String,
            val subtree: String,
            val flag: String,
            val typeConst: Int,
            val clientName: String,
        )
        var screenAnswer: ScreenAnswer? = null
        classDefByOrNull(profileFragType)?.let { fragCls ->
            data class AnsGetter(val name: String, val ret: String, val ans: FieldReference, val valRef: MethodReference)
            val ansGetters = fragCls.methods.mapNotNull { m ->
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() || !m.returnType.startsWith("L")) return@mapNotNull null
                val c = m.implementation?.instructions?.toList() ?: return@mapNotNull null
                if (c.firstOrNull()?.opcode != Opcode.IGET_OBJECT || c[0].igFieldRef()?.type != viewModelType) return@mapNotNull null
                for (i in 1 until c.size - 4) {
                    val af = c[i].igFieldRef() ?: continue
                    if (c[i].opcode != Opcode.IGET_OBJECT || af.definingClass != viewModelType) continue
                    val vr = c[i + 1].igMethodRef() ?: continue
                    if (c[i + 1].opcode != Opcode.INVOKE_INTERFACE || vr.name != "getValue" ||
                        vr.parameterTypes.isNotEmpty() || vr.returnType != objType ||
                        c[i + 1].igArgRegs() != listOf((c[i] as TwoRegisterInstruction).registerA)
                    ) continue
                    val cast = c[i + 3]
                    if (c[i + 2].opcode == Opcode.MOVE_RESULT_OBJECT && cast.opcode == Opcode.CHECK_CAST &&
                        ((cast as ReferenceInstruction).reference as? TypeReference)?.type == m.returnType &&
                        c[i + 4].opcode == Opcode.RETURN_OBJECT
                    ) return@mapNotNull AnsGetter(m.name, m.returnType, af, vr)
                }
                null
            }
            if (ansGetters.isNotEmpty()) {
                val getterByName = ansGetters.associateBy { it.name }
                fun keeps(sub: String, superType: String): Boolean =
                    generateSequence(sub) { classDefByOrNull(it)?.superclass }.take(16).any { it == superType }
                fun keyedCalls(c: List<Instruction>, fieldName: String, treeType: String, retType: String): Set<String> {
                    val h = fieldName.hashCode()
                    val out = LinkedHashSet<String>()
                    for (at in c.indices) {
                        val load = c[at]
                        if (load !is NarrowLiteralInstruction || load.opcode !in constOps || load.narrowLiteral != h) continue
                        val call = c.getOrNull(at + 1) ?: continue
                        val ref = call.igMethodRef() ?: continue
                        val args = call.igArgRegs()
                        if (call.opcode == Opcode.INVOKE_INTERFACE && ref.definingClass == treeType && ref.returnType == retType &&
                            ref.parameterTypes.map(Any::toString) == listOf("I") && args.size == 2 &&
                            args[1] == (load as OneRegisterInstruction).registerA
                        ) out += ref.toString()
                    }
                    return out
                }
                val foundScreens = ArrayList<ScreenAnswer>()
                classDefForEach { cls ->
                    if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                    for (m in cls.methods) {
                        val c = m.implementation?.instructions?.toList() ?: continue
                        if (c.none { it.opcode == Opcode.INVOKE_VIRTUAL && it.igMethodRef()?.let { r -> r.definingClass == profileFragType && r.name in getterByName } == true }) continue
                        for (at in c.indices) {
                            if (c[at].opcode != Opcode.INVOKE_VIRTUAL) continue
                            val ref = c[at].igMethodRef() ?: continue
                            if (ref.definingClass != profileFragType) continue
                            val ag = getterByName[ref.name] ?: continue
                            if (ref.parameterTypes.isNotEmpty() || ref.returnType != ag.ret) continue
                            val mov = c.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } ?: continue
                            val ansReg = (mov as OneRegisterInstruction).registerA
                            var readAt = at + 2
                            if (c.getOrNull(readAt)?.let { it.opcode == Opcode.IF_EQZ && (it as OneRegisterInstruction).registerA == ansReg } == true) readAt++
                            if (readAt + 4 >= c.size) continue
                            val treeField = c[readAt].igFieldRef() ?: continue
                            if (c[readAt].opcode != Opcode.IGET_OBJECT || (c[readAt] as TwoRegisterInstruction).registerB != ansReg ||
                                !keeps(ag.ret, treeField.definingClass) ||
                                classDefByOrNull(treeField.type)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } != true
                            ) continue
                            val treeReg = (c[readAt] as TwoRegisterInstruction).registerA
                            val typeIns = c[readAt + 1]
                            if (typeIns !is NarrowLiteralInstruction || typeIns.opcode !in constOps) continue
                            val typeReg = (typeIns as OneRegisterInstruction).registerA
                            val reint = c[readAt + 2].igMethodRef() ?: continue
                            if (c[readAt + 2].opcode != Opcode.INVOKE_INTERFACE || reint.definingClass != treeField.type ||
                                reint.returnType != treeField.type || reint.parameterTypes.map(Any::toString) != listOf("I") ||
                                c[readAt + 2].igArgRegs() != listOf(treeReg, typeReg) || c[readAt + 3].opcode != Opcode.MOVE_RESULT_OBJECT
                            ) continue
                            val fragReg = (c[readAt + 3] as OneRegisterInstruction).registerA
                            val retype = c[readAt + 4].igMethodRef() ?: continue
                            val retypeArgs = c[readAt + 4].igArgRegs()
                            if (c[readAt + 4].opcode != Opcode.INVOKE_INTERFACE || retype.definingClass != treeField.type ||
                                retype.returnType != treeField.type || retype.parameterTypes.map(Any::toString) != listOf(strType, "I") ||
                                retypeArgs.size != 3 || retypeArgs[0] != fragReg || retypeArgs[2] != typeReg
                            ) continue
                            val clientReg = retypeArgs[1]
                            val clientWriter = (at - 1 downTo 0).firstOrNull { idx ->
                                c[idx].opcode.setsRegister() && (c[idx] as? OneRegisterInstruction)?.registerA == clientReg
                            } ?: continue
                            val clientStr = if (c[clientWriter].opcode == Opcode.MOVE_RESULT_OBJECT && clientWriter > 0) {
                                igStringLoadedAt(c, clientWriter - 1)
                            } else {
                                igStringLoadedAt(c, clientWriter)
                            }?.takeIf { it.isNotEmpty() && it.all { ch -> ch.isLetterOrDigit() || ch in "-_." } } ?: continue
                            val sub = keyedCalls(c, "friendship_status", treeField.type, treeField.type).singleOrNull() ?: continue
                            val flg = keyedCalls(c, "followed_by", treeField.type, boolObjType).singleOrNull() ?: continue
                            foundScreens += ScreenAnswer(
                                ag.ans, "${ag.ans.type}->${ag.valRef.name}()$objType", treeField.definingClass, treeField,
                                reint.toString(), retype.toString(), sub, flg, typeIns.narrowLiteral, clientStr,
                            )
                        }
                    }
                }
                screenAnswer = foundScreens.singleOrNull()?.takeIf { sa ->
                    classDefByOrNull(sa.answerField.type)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } == true
                }
            }
        }

        // Hook bindFullName at shown + all hide sites using liveness-verified register pairs
        val mutBinder = mutableClassDefBy(binderType).methods.single {
            it.name == binderRo.name && it.parameterTypes == binderRo.parameterTypes && it.returnType == binderRo.returnType
        }
        val headerReg = mutBinder.igParamVReg(headerParamIdx)
        val hookEntries = (listOf(Triple(shownSite.call, shownSite.slotReg, "besidePronouns")) +
            hides.entries.map { (hAt, sReg) -> Triple(hAt, sReg, "inPlaceOfPronouns") })
        val mCode = mutBinder.instructions.toList()
        if (hookEntries.any { (at, _, _) -> (0..at).any { headerReg in mCode[it].igWrittenRegs() } }) return@execute
        val liveness = try {
            RegisterLiveness.of(mutBinder)
        } catch (_: Throwable) {
            return@execute
        }
        val maxLocal = minOf(mutBinder.igLocalCount() - 1, 255)
        val planned = hookEntries.map { (at, sReg, fn) ->
            // Union liveInto(at) when `at` sits inside a try block so catch-handler registers are never clobbered
            val live = if (mutBinder.igIndexInTryBlock(at)) {
                liveness.liveInto(at) + liveness.liveInto(at + 1)
            } else {
                liveness.liveInto(at + 1)
            }
            val pairFirst = (0 until maxLocal).firstOrNull { it !in live && (it + 1) !in live } ?: return@execute
            Triple(at, sReg, fn to pairFirst)
        }

        // Resolve UserSession viewer ID accessor: prefer getUserId() method, fall back to userId String field
        val sessionCls = classDefByOrNull(USER_SESSION) ?: return@execute
        val sessionGetUserIdMethod = sessionCls.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.name == "getUserId" &&
                it.parameterTypes.isEmpty() && it.returnType == strType
        }
        val sessionUserIdField = if (sessionGetUserIdMethod == null) {
            sessionCls.fields.singleOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.name == "userId" && it.type == strType
            } ?: return@execute
        } else null

        // Make every accessed type/field/method public before emitting hooks & stubs
        if (!igMakeMethodPublic(userFollowedBy) || !igMakeMethodPublic(userFriendship) || !igMakeMethodPublic(userIdGetter)) {
            return@execute
        }
        if (sessionGetUserIdMethod != null && !igMakeMethodPublic(sessionGetUserIdMethod)) return@execute
        listOf(headerType, viewModelType, USER_CLASS_IG, slotType, relationshipType, USER_SESSION).forEach(::igMakeClassPublic)
        igMakeFieldPublic(viewModelField)
        igMakeFieldPublic(sessionField)
        sessionUserIdField?.let(::igMakeFieldPublic)
        directUserField?.let(::igMakeFieldPublic)
        liveField?.let { igMakeFieldPublic(it); igMakeClassPublic(it.type) }
        liveGetValue?.let { igMakeClassPublic(it.definingClass) }
        userHolderField?.let { igMakeFieldPublic(it); igMakeClassPublic(it.definingClass) }

        // Apply bindFullName hooks from bottom up so earlier indices remain valid
        for ((at, sReg, fnPair) in planned.sortedByDescending { it.first }) {
            val (fnName, first) = fnPair
            mutBinder.addInstructions(
                at + 1,
                """
                    move-object/from16 v$first, v$sReg
                    move-object/from16 v${first + 1}, v$headerReg
                    invoke-static/range { v$first .. v${first + 1} }, $APPEARANCE_CLASS->$fnName($objType$objType)V
                """.trimIndent(),
            )
        }

        // Populate all 10 extension stubs (instance-of guarded + optional UserCache fallback for IG 457+ Pando trees)
        val cacheFallbackLabel = if (hasUserCacheFallback) ":ig_pu_cache" else ":ig_pu_none"
        val userLoadBody = if (directUserField != null) {
            "iget-object v0, v1, $directUserField"
        } else {
            val liveOp = if (liveGetValueIsInterface) "invoke-interface" else "invoke-virtual"
            """
                iget-object v0, v1, $liveField
                if-eqz v0, $cacheFallbackLabel
                $liveOp { v0 }, $liveGetValue
                move-result-object v0
                instance-of v2, v0, ${userHolderField!!.definingClass}
                if-eqz v2, $cacheFallbackLabel
                check-cast v0, ${userHolderField.definingClass}
                iget-object v0, v0, $userHolderField
                instance-of v2, v0, $USER_CLASS_IG
                if-eqz v2, $cacheFallbackLabel
                check-cast v0, $USER_CLASS_IG
            """.trimIndent()
        }
        val cacheFallbackBody = if (hasUserCacheFallback) {
            igMakeClassPublic(userCacheType)
            """
                :ig_pu_cache
                invoke-virtual { v1 }, $viewModelType->${vmUserIdGetter!!.name}()$strType
                move-result-object v2
                if-eqz v2, :ig_pu_none
                iget-object v0, p0, $sessionField
                if-eqz v0, :ig_pu_none
                invoke-static { v0 }, $userCacheType->${userCacheGetInstance!!.name}($USER_SESSION)$userCacheType
                move-result-object v0
                if-eqz v0, :ig_pu_none
                invoke-virtual { v0, v2 }, $userCacheType->${userCacheGetById!!.name}($strType)$USER_CLASS_IG
                move-result-object v0
                return-object v0
            """.trimIndent()
        } else ""
        igRewriteStaticStub(
            APPEARANCE_CLASS, "profileUser", listOf(objType), objType, 3,
            """
                instance-of v0, p0, $headerType
                if-eqz v0, :ig_pu_none
                check-cast p0, $headerType
                iget-object v1, p0, $viewModelField
                if-eqz v1, :ig_pu_none
                $userLoadBody
                return-object v0
                $cacheFallbackBody
                :ig_pu_none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        igRewriteStaticStub(
            APPEARANCE_CLASS, "friendshipFollowedBy", listOf(objType), boolObjType, 0,
            """
                check-cast p0, $USER_CLASS_IG
                invoke-virtual { p0 }, $USER_CLASS_IG->${userFriendship.name}()$relationshipType
                move-result-object p0
                if-nez p0, :ig_ffb_known
                const/4 p0, 0x0
                return-object p0
                :ig_ffb_known
                invoke-interface { p0 }, $relationshipType->$relFollowedBy()$boolObjType
                move-result-object p0
                return-object p0
            """,
        )
        if (relFollowing != null) {
            igRewriteStaticStub(
                APPEARANCE_CLASS, "friendshipFollowing", listOf(objType), boolObjType, 0,
                """
                    check-cast p0, $USER_CLASS_IG
                    invoke-virtual { p0 }, $USER_CLASS_IG->${userFriendship.name}()$relationshipType
                    move-result-object p0
                    if-nez p0, :ig_ffg_known
                    const/4 p0, 0x0
                    return-object p0
                    :ig_ffg_known
                    invoke-interface { p0 }, $relationshipType->$relFollowing()$boolObjType
                    move-result-object p0
                    return-object p0
                """,
            )
        }
        igRewriteStaticStub(
            APPEARANCE_CLASS, "userFollowedBy", listOf(objType), boolObjType, 0,
            """
                check-cast p0, $USER_CLASS_IG
                invoke-virtual { p0 }, $USER_CLASS_IG->${userFollowedBy.name}()$boolObjType
                move-result-object p0
                return-object p0
            """,
        )
        igRewriteStaticStub(
            APPEARANCE_CLASS, "profileUserId", listOf(objType), strType, 0,
            """
                check-cast p0, $USER_CLASS_IG
                invoke-virtual { p0 }, $USER_CLASS_IG->${userIdGetter.name}()$strType
                move-result-object p0
                return-object p0
            """,
        )
        val readViewerId = if (sessionGetUserIdMethod != null) {
            "invoke-virtual { p0 }, $USER_SESSION->getUserId()$strType\nmove-result-object p0"
        } else {
            "iget-object p0, p0, $sessionUserIdField"
        }
        igRewriteStaticStub(
            APPEARANCE_CLASS, "profileViewerId", listOf(objType), strType, 0,
            """
                check-cast p0, $headerType
                iget-object p0, p0, $sessionField
                if-nez p0, :ig_vid_ok
                const/4 p0, 0x0
                return-object p0
                :ig_vid_ok
                $readViewerId
                return-object p0
            """,
        )
        igRewriteStaticStub(
            APPEARANCE_CLASS, "pronounsSlotView", listOf(objType), viewType, 0,
            """
                check-cast p0, $slotType
                invoke-interface { p0 }, $slotType->getView()$viewType
                move-result-object p0
                return-object p0
            """,
        )
        igRewriteStaticStub(
            APPEARANCE_CLASS, "setPronounsSlotVisibility", listOf(objType, "I"), "Z", 0,
            """
                check-cast p0, $slotType
                invoke-interface { p0, p1 }, $slotType->setVisibility(I)V
                const/4 p0, 0x1
                return p0
            """,
        )
        screenAnswer?.let { sa ->
            igMakeFieldPublic(sa.answerField)
            igMakeFieldPublic(sa.treeField)
            listOf(sa.answerField.type, sa.holderType, sa.treeField.type).forEach(::igMakeClassPublic)
            igRewriteStaticStub(
                APPEARANCE_CLASS, "screenFriendship", listOf(objType), objType, 2,
                """
                    check-cast p0, $headerType
                    iget-object p0, p0, $viewModelField
                    if-eqz p0, :ig_sf_none
                    iget-object p0, p0, ${sa.answerField}
                    if-eqz p0, :ig_sf_none
                    invoke-interface { p0 }, ${sa.valueCall}
                    move-result-object p0
                    instance-of v0, p0, ${sa.holderType}
                    if-eqz v0, :ig_sf_none
                    check-cast p0, ${sa.holderType}
                    iget-object p0, p0, ${sa.treeField}
                    if-eqz p0, :ig_sf_none
                    const v0, ${sa.typeConst}
                    invoke-interface { p0, v0 }, ${sa.reinterpret}
                    move-result-object p0
                    if-eqz p0, :ig_sf_none
                    const-string v1, "${sa.clientName}"
                    invoke-interface { p0, v1, v0 }, ${sa.retype}
                    move-result-object p0
                    if-eqz p0, :ig_sf_none
                    const v0, ${"friendship_status".hashCode()}
                    invoke-interface { p0, v0 }, ${sa.subtree}
                    move-result-object p0
                    return-object p0
                    :ig_sf_none
                    const/4 p0, 0x0
                    return-object p0
                """,
            )
            igRewriteStaticStub(
                APPEARANCE_CLASS, "screenStatusFlag", listOf(objType, "I"), boolObjType, 0,
                """
                    check-cast p0, ${sa.treeField.type}
                    invoke-interface { p0, p1 }, ${sa.flag}
                    move-result-object p0
                    return-object p0
                """,
            )
        }
    }
}

// ── 13. Glass Over Videos via TextureView (Wave 4) ───────────────────────────

@Suppress("unused")
val videoTextureGlassPatch = bytecodePatch(
    name = "Glass over videos (TextureView)",
    description = "Forces video playback onto TextureView instead of SurfaceView when enabled so Liquid Glass bars refract live videos cleanly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.VIDEO_TEXTURE_GLASS)
        val markedMatches = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        val modelSdkMatches = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Z" || m.implementation == null) continue
                if (m.parameterTypes.map(Any::toString) != listOf(USER_SESSION, "Ljava/lang/String;")) continue
                if (m.igLoadsString("Pixel 10")) {
                    markedMatches += m
                }
                var readsModel = false
                var readsSdk = false
                for (ins in m.implementation!!.instructions) {
                    if (ins.opcode != Opcode.SGET && ins.opcode != Opcode.SGET_OBJECT) continue
                    val f = ins.igFieldRef() ?: continue
                    if (f.definingClass == "Landroid/os/Build;" && f.name == "MODEL") readsModel = true
                    if (f.definingClass == "Landroid/os/Build\$VERSION;" && f.name == "SDK_INT") readsSdk = true
                }
                if (readsModel && readsSdk) modelSdkMatches += m
            }
        }
        val candidates = if (markedMatches.isNotEmpty()) markedMatches else modelSdkMatches
        val stock = candidates.singleOrNull()
            ?: throw PatchException("Glass over videos (TextureView): Expected 1 surface choice method (Pixel 10 or Build.MODEL+SDK_INT), found ${candidates.size}.")
        val sig = stock.parameterTypes.map(Any::toString)
        val mut = mutableClassDefBy(stock.definingClass).methods.single {
            it.name == stock.name && it.returnType == stock.returnType && it.parameterTypes.map(Any::toString) == sig
        }
        if (mut.igLocalCount() < 1 || mut.igBranchesToEntry()) {
            throw PatchException("Glass over videos (TextureView): ${mut.definingClass}->${mut.name} unsafe for entry guard.")
        }
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $APPEARANCE_CLASS->shouldForceVideoTextureView()Z
                move-result v0
                if-eqz v0, :ig_orig_video_surface
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("ig_orig_video_surface", mut.getInstruction(0)),
        )
    }
}

// ── 14. Remove Empty Space Under Bottom Bar (Wave 4) ─────────────────────────

private const val IG_SHOW_NAV_BAR = "config_showNavigationBar"
private const val IG_NAV_BAR_NOT_FOUND = "_hasNavigationBar_notFound"
private const val IG_NAV_BAR_DIMEN = "navigation_bar_height"
private const val IG_CONTEXT_DESC = "Landroid/content/Context;"

@Suppress("unused")
val removeBottomSpacePatch = bytecodePatch(
    name = "Remove empty space under bottom bar",
    description = "Removes the guessed navigation-bar gap Instagram reserves beneath its bottom tab bar when gesture hints are hidden or in pop-up view. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REMOVE_BOTTOM_SPACE)

        fun readsNavDimen(ref: com.android.tools.smali.dexlib2.iface.reference.MethodReference): Boolean {
            val helper = classDefByOrNull(ref.definingClass)?.methods?.firstOrNull {
                it.name == ref.name && AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == ref.returnType &&
                    it.parameterTypes.map(Any::toString) == ref.parameterTypes.map(Any::toString)
            } ?: return false
            return helper.igLoadsString(IG_NAV_BAR_DIMEN)
        }

        fun methodRefMatches(
            ref: com.android.tools.smali.dexlib2.iface.reference.MethodReference,
            target: com.android.tools.smali.dexlib2.iface.Method,
        ): Boolean =
            ref.definingClass == target.definingClass &&
                ref.name == target.name &&
                ref.returnType == target.returnType &&
                ref.parameterTypes.map(Any::toString) == target.parameterTypes.map(Any::toString)

        fun guessesIn(
            m: com.android.tools.smali.dexlib2.iface.Method,
            skipping: com.android.tools.smali.dexlib2.iface.Method? = null,
        ): List<Int> {
            val code = m.implementation?.instructions?.toList().orEmpty()
            return code.indices.filter { idx ->
                val ins = code[idx]
                if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) return@filter false
                val ref = ins.igMethodRef() ?: return@filter false
                ref.returnType == "I" &&
                    ref.parameterTypes.map(Any::toString) == listOf(IG_CONTEXT_DESC) &&
                    (skipping == null || !methodRefMatches(ref, skipping)) &&
                    readsNavDimen(ref)
            }
        }

        val holders = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation != null && m.igLoadsString(IG_SHOW_NAV_BAR) && m.igLoadsString(IG_NAV_BAR_NOT_FOUND)) {
                    holders += m
                }
            }
        }
        val holder = holders.singleOrNull()
            ?: throw PatchException("Remove empty space under bottom bar: Expected 1 method loading $IG_SHOW_NAV_BAR & $IG_NAV_BAR_NOT_FOUND, found ${holders.size}.")

        val movedCheck = AccessFlags.STATIC.isSet(holder.accessFlags) &&
            guessesIn(holder).isEmpty() &&
            holder.returnType != "I" &&
            !holder.igLoadsString(IG_NAV_BAR_DIMEN)

        val listener = if (movedCheck) {
            val callers = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
            classDefForEach { cls ->
                if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    val callsHolder = m.implementation?.instructions?.any { ins ->
                        (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                            ins.igMethodRef()?.let { methodRefMatches(it, holder) } == true
                    } == true
                    if (callsHolder) callers += m
                }
            }
            callers.singleOrNull()
                ?: throw PatchException("Remove empty space under bottom bar: Expected 1 caller of moved nav-bar check, found ${callers.size}.")
        } else {
            holder
        }

        val sig = listener.parameterTypes.map(Any::toString)
        val mut = mutableClassDefBy(listener.definingClass).methods.single {
            it.name == listener.name && it.returnType == listener.returnType && it.parameterTypes.map(Any::toString) == sig
        }
        val code = mut.instructions.toList()
        val guessIdx = guessesIn(mut, skipping = holder.takeIf { movedCheck }).singleOrNull()
            ?: throw PatchException("Remove empty space under bottom bar: Expected 1 navigation_bar_height guess call in ${mut.definingClass}->${mut.name}.")
        val moveRes = code.getOrNull(guessIdx + 1)
        if (moveRes?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Remove empty space under bottom bar: Expected move-result right after guess call.")
        }
        val reg = (moveRes as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        if (guessIdx + 2 in mut.igJumpTargets()) {
            throw PatchException("Remove empty space under bottom bar: Branch targets instruction immediately after guess move-result.")
        }
        mut.addInstructions(
            guessIdx + 2,
            """
                invoke-static/range { v$reg .. v$reg }, $APPEARANCE_CLASS->filterGuessedNavBarHeight(I)I
                move-result v$reg
            """.trimIndent(),
        )
    }
}
