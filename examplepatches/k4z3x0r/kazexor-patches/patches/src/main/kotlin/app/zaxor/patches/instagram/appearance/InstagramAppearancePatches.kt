// patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAppearancePatches.kt
// Kotlin / Morphe Patcher 2.7 / 12 Appearance, Theme, Display & Navigation patches for Instagram X0R

package app.zaxor.patches.instagram.appearance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureTabListHook
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igEnsureStyleOverlay
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igManifestApplication
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamPReg
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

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

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ins.igMethodRef()?.let { r -> r.definingClass == "Landroid/view/Window;" && r.name == "setColorMode" } == true
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    val ref = ins.igMethodRef() ?: return@forEachIndexed
                    if (ref.definingClass == "Landroid/view/Window;" && ref.name == "setColorMode") {
                        val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                        val regList = ins.igRegisterList()
                        m.replaceInstruction(
                            idx,
                            "invoke-static${if (isRange) "/range" else ""} { $regList }, $APPEARANCE_CLASS->setColorMode(Landroid/view/Window;I)V",
                        )
                    }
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
