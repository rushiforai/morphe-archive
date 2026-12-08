// patches/src/main/kotlin/app/zaxor/patches/tinder/privacy/TinderPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 7 Original Privacy & Stealth patches (Zero scratch-register clobbering)

package app.zaxor.patches.tinder.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.tinder.settings.tinderSettingsMenuPatch
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_PRIVACY
import app.zaxor.patches.tinder.shared.TinderConstants.COMPATIBILITY_TINDER
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_FILE
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_PREFIX
import app.zaxor.patches.tinder.shared.TinderConstants.PRIVACY_BRIDGE_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.WINDOW_CONTROLLER_CLASS
import app.zaxor.patches.tinder.shared.TinderFeatureId
import app.zaxor.patches.tinder.shared.hookTinderEarlyReturnVoid
import app.zaxor.patches.tinder.shared.isTinderSubtypeOf
import app.zaxor.patches.tinder.shared.markTinderFeatureApplied
import app.zaxor.patches.tinder.shared.tinderLocalRegisterCount
import app.zaxor.patches.tinder.shared.tinderMethodRef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private fun invokeArgsFor(insn: Instruction): String? = when (insn) {
    is FiveRegisterInstruction -> {
        val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            .take(insn.registerCount)
        "{ ${regs.joinToString(", ") { "v$it" }} }"
    }
    is RegisterRangeInstruction -> {
        val start = insn.startRegister
        val end = start + insn.registerCount - 1
        "{ v$start .. v$end }"
    }
    else -> null
}

private fun isVirtualCall(op: Opcode): Boolean =
    op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE

private fun isVirtualOrInterfaceCall(op: Opcode): Boolean =
    op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE ||
        op == Opcode.INVOKE_INTERFACE || op == Opcode.INVOKE_INTERFACE_RANGE

private fun isStaticCall(op: Opcode): Boolean =
    op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE

// ---------------------------------------------------------------------------
// 1. Block Screenshot & Screen-Recording Detection (Android 14+ & 15+ zero-scratch call-site wrappers)
// ---------------------------------------------------------------------------
@Suppress("unused")
val blockScreenshotDetectionPatch = patch(
    name = "Block screenshot & screen-recording detection",
    description = "Prevents Tinder from registering Android 14+ ScreenCaptureCallback and Android 15+ ScreenRecordingCallback while keeping live ON/OFF toggling crash-free.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.BLOCK_SCREENSHOT_DETECTION)

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val r = insn.tinderMethodRef() ?: return@any false
                    (isVirtualCall(insn.opcode) &&
                        (r.name == "registerScreenCaptureCallback" || r.name == "unregisterScreenCaptureCallback") &&
                        isTinderSubtypeOf(r.definingClass, "Landroid/app/Activity;")) ||
                        (isVirtualOrInterfaceCall(insn.opcode) &&
                            r.definingClass == "Landroid/view/WindowManager;" &&
                            (r.name == "addScreenRecordingCallback" || r.name == "removeScreenRecordingCallback"))
                } == true
            }
            if (hit) targetClasses += cls.type
        }

        var replaced = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    val r = insn.tinderMethodRef() ?: continue
                    val args = invokeArgsFor(insn) ?: continue
                    val isRange = insn is RegisterRangeInstruction
                    val replacement = when {
                        isVirtualCall(insn.opcode) && isTinderSubtypeOf(r.definingClass, "Landroid/app/Activity;") &&
                            r.name == "registerScreenCaptureCallback" && r.parameterTypes.size == 2 && r.returnType == "V" ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->registerScreenCaptureCallback(Landroid/app/Activity;Ljava/util/concurrent/Executor;Ljava/lang/Object;)V"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->registerScreenCaptureCallback(Landroid/app/Activity;Ljava/util/concurrent/Executor;Ljava/lang/Object;)V"
                            }
                        isVirtualCall(insn.opcode) && isTinderSubtypeOf(r.definingClass, "Landroid/app/Activity;") &&
                            r.name == "unregisterScreenCaptureCallback" && r.parameterTypes.size == 1 && r.returnType == "V" ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->unregisterScreenCaptureCallback(Landroid/app/Activity;Ljava/lang/Object;)V"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->unregisterScreenCaptureCallback(Landroid/app/Activity;Ljava/lang/Object;)V"
                            }
                        isVirtualOrInterfaceCall(insn.opcode) && r.definingClass == "Landroid/view/WindowManager;" &&
                            r.name == "addScreenRecordingCallback" && r.parameterTypes.size == 2 && r.returnType == "I" ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->addScreenRecordingCallback(Landroid/view/WindowManager;Ljava/util/concurrent/Executor;Ljava/lang/Object;)I"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->addScreenRecordingCallback(Landroid/view/WindowManager;Ljava/util/concurrent/Executor;Ljava/lang/Object;)I"
                            }
                        isVirtualOrInterfaceCall(insn.opcode) && r.definingClass == "Landroid/view/WindowManager;" &&
                            r.name == "removeScreenRecordingCallback" && r.parameterTypes.size == 1 && r.returnType == "V" ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->removeScreenRecordingCallback(Landroid/view/WindowManager;Ljava/lang/Object;)V"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->removeScreenRecordingCallback(Landroid/view/WindowManager;Ljava/lang/Object;)V"
                            }
                        else -> null
                    }
                    if (replacement != null) {
                        m.replaceInstruction(i, replacement)
                        replaced++
                    }
                }
            }
        }
        if (replaced == 0) {
            throw PatchException("Tinder: No ScreenCaptureCallback or ScreenRecordingCallback call sites found.")
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Ghost Typing Indicator (Scarlet WebSocket sendTypingIndicator & sendRoomTypingIndicator)
// ---------------------------------------------------------------------------
@Suppress("unused")
val ghostTypingIndicatorPatch = patch(
    name = "Ghost typing indicator",
    description = "Blocks outgoing typing and room-typing indicator frames over Tinder's Scarlet WebSocket so matches never see 'typing…'.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.GHOST_TYPING_INDICATOR)

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (!isVirtualOrInterfaceCall(insn.opcode)) return@any false
                    val r = insn.tinderMethodRef() ?: return@any false
                    (r.returnType == "V" || r.returnType == "Z") && (
                        (r.name == "sendTypingIndicator" &&
                            r.parameterTypes.map(CharSequence::toString) == listOf("Lcom/tinder/proto/keepalive/TypingIndicator;")) ||
                            (r.name == "sendRoomTypingIndicator" &&
                                r.parameterTypes.map(CharSequence::toString) == listOf("Lcom/tinder/proto/keepalive/RoomTypingIndicator;"))
                    )
                } == true
            }
            if (hit) targetClasses += cls.type
        }

        var replaced = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (!isVirtualOrInterfaceCall(insn.opcode)) continue
                    val r = insn.tinderMethodRef() ?: continue
                    val args = invokeArgsFor(insn) ?: continue
                    val isRange = insn is RegisterRangeInstruction
                    val replacement = when {
                        r.name == "sendTypingIndicator" &&
                            r.parameterTypes.map(CharSequence::toString) == listOf("Lcom/tinder/proto/keepalive/TypingIndicator;") &&
                            r.returnType == "V" ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->sendTypingIndicator(Ljava/lang/Object;Ljava/lang/Object;)V"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->sendTypingIndicator(Ljava/lang/Object;Ljava/lang/Object;)V"
                            }
                        r.name == "sendTypingIndicator" &&
                            r.parameterTypes.map(CharSequence::toString) == listOf("Lcom/tinder/proto/keepalive/TypingIndicator;") &&
                            r.returnType == "Z" ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->sendTypingIndicatorBool(Ljava/lang/Object;Ljava/lang/Object;)Z"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->sendTypingIndicatorBool(Ljava/lang/Object;Ljava/lang/Object;)Z"
                            }
                        r.name == "sendRoomTypingIndicator" &&
                            r.parameterTypes.map(CharSequence::toString) == listOf("Lcom/tinder/proto/keepalive/RoomTypingIndicator;") &&
                            r.returnType == "V" ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->sendRoomTypingIndicator(Ljava/lang/Object;Ljava/lang/Object;)V"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->sendRoomTypingIndicator(Ljava/lang/Object;Ljava/lang/Object;)V"
                            }
                        r.name == "sendRoomTypingIndicator" &&
                            r.parameterTypes.map(CharSequence::toString) == listOf("Lcom/tinder/proto/keepalive/RoomTypingIndicator;") &&
                            r.returnType == "Z" ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->sendRoomTypingIndicatorBool(Ljava/lang/Object;Ljava/lang/Object;)Z"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->sendRoomTypingIndicatorBool(Ljava/lang/Object;Ljava/lang/Object;)Z"
                            }
                        else -> null
                    }
                    if (replacement != null) {
                        m.replaceInstruction(i, replacement)
                        replaced++
                    }
                }
            }
        }
        if (replaced == 0) {
            throw PatchException("Tinder: Could not locate any sendTypingIndicator/sendRoomTypingIndicator call sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Block Ad & Attribution Trackers (Strip 4 Ad/Referrer permissions + short-circuit AppsFlyer & Meta AN)
// ---------------------------------------------------------------------------
@Suppress("unused")
val blockTrackersPatch = patch(
    name = "Block ad & attribution trackers",
    description = "Strips AD_ID, AdServices, and Install Referrer permissions from AndroidManifest.xml and short-circuits AppsFlyer & Meta Audience Network initialization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.BLOCK_TRACKERS)

        // 1. Strip advertising / attribution permissions from manifest.
        val blockedPermissions = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        )
        document("AndroidManifest.xml").use { manifest ->
            val nodes = manifest.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in blockedPermissions) {
                    toRemove += el
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }

        // 2. Short-circuit AppsFlyerLib & Meta AudienceNetworkAds init/tracking methods (live toggleable).
        var hooked = 0
        val afTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.superclass == "Lcom/appsflyer/AppsFlyerLib;" ||
                cls.type == "Lcom/facebook/ads/AudienceNetworkAds;"
            ) {
                afTypes += cls.type
            }
        }
        for (clsType in afTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                if (m.implementation == null || AccessFlags.ABSTRACT.isSet(m.accessFlags)) continue
                val isTarget = when (clsType) {
                    "Lcom/facebook/ads/AudienceNetworkAds;" -> m.name == "initialize" && m.returnType == "V"
                    else -> (m.name == "start" || m.name == "logEvent") && m.returnType == "V"
                }
                if (isTarget && m.tinderLocalRegisterCount() >= 1) {
                    hookTinderEarlyReturnVoid(m, "shouldBlockTrackers")
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Tinder: Could not locate AppsFlyerLib or AudienceNetworkAds tracking entrypoints.")
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Sanitize Sharing & Copied Links (ClipData.newPlainText + Intent.putExtra(EXTRA_TEXT))
// ---------------------------------------------------------------------------
@Suppress("unused")
val sanitizeSharingLinksPatch = patch(
    name = "Sanitize sharing & copied links",
    description = "Strips utm_*, fbclid, gclid, af_*, and referral tracking parameters from shared and copied Tinder URLs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.SANITIZE_SHARING_LINKS)

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val r = insn.tinderMethodRef() ?: return@any false
                    (r.definingClass == "Landroid/content/ClipData;" && r.name == "newPlainText" &&
                        r.parameterTypes.size == 2) ||
                        (r.definingClass == "Landroid/content/Intent;" && r.name == "putExtra" &&
                            r.parameterTypes.size == 2 && r.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                            (r.parameterTypes[1].toString() == "Ljava/lang/String;" ||
                                r.parameterTypes[1].toString() == "Ljava/lang/CharSequence;"))
                } == true
            }
            if (hit) targetClasses += cls.type
        }

        var replaced = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    val r = insn.tinderMethodRef() ?: continue
                    val args = invokeArgsFor(insn) ?: continue
                    val isRange = insn is RegisterRangeInstruction
                    val replacement = when {
                        isStaticCall(insn.opcode) && r.definingClass == "Landroid/content/ClipData;" && r.name == "newPlainText" &&
                            r.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;") ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;"
                            }
                        isVirtualCall(insn.opcode) && r.definingClass == "Landroid/content/Intent;" && r.name == "putExtra" &&
                            r.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;") ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->putExtraString(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->putExtraString(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;"
                            }
                        isVirtualCall(insn.opcode) && r.definingClass == "Landroid/content/Intent;" && r.name == "putExtra" &&
                            r.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/CharSequence;") ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->putExtraCharSequence(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/CharSequence;)Landroid/content/Intent;"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->putExtraCharSequence(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/CharSequence;)Landroid/content/Intent;"
                            }
                        else -> null
                    }
                    if (replacement != null) {
                        m.replaceInstruction(i, replacement)
                        replaced++
                    }
                }
            }
        }
        if (replaced == 0) {
            throw PatchException("Tinder: Could not locate ClipData.newPlainText or Intent.putExtra call sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Biometric / PIN App Lock (Opt-In OFF — Fail-closed Wave F security)
// ---------------------------------------------------------------------------
@Suppress("unused")
val biometricAppLockPatch = patch(
    name = "Biometric / PIN app lock",
    description = "Locks Tinder on background resume using BiometricPrompt (BIOMETRIC_STRONG) and/or salted PBKDF2-HMAC-SHA256 PIN with exponential lockout (immune to Master Pause).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.BIOMETRIC_APP_LOCK)
        // Stock Tinder already declares android.permission.USE_BIOMETRIC & USE_FINGERPRINT; ensure USE_BIOMETRIC exists.
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val nodes = manifest.getElementsByTagName("uses-permission")
            val hasBio = (0 until nodes.length).any {
                (nodes.item(it) as? Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
            }
            if (!hasBio) {
                val el = manifest.createElement("uses-permission")
                el.setAttribute("android:name", "android.permission.USE_BIOMETRIC")
                root.appendChild(el)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Hide App in Recents / FLAG_SECURE Privacy Shield (Opt-In OFF)
// ---------------------------------------------------------------------------
@Suppress("unused")
val privacyRecentsShieldPatch = patch(
    name = "Hide app in Recents (FLAG_SECURE)",
    description = "Applies per-window tracked FLAG_SECURE across Tinder activities to hide thumbnails in Recents and prevent screenshots.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.PRIVACY_RECENTS_SHIELD)
    }
}

// ---------------------------------------------------------------------------
// 7. Double-Back to Exit (Fragment-safe MainActivity root back-stack guard)
// ---------------------------------------------------------------------------
@Suppress("unused")
val doubleBackExitPatch = patch(
    name = "Double-back to exit",
    description = "Requires pressing Back twice within 2 seconds at the root of Tinder's MainActivity to prevent accidental exits without interfering with child screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DOUBLE_BACK_EXIT)

        // Hook or synthesize onBackPressed()V directly on MainActivity (checks Fragment back-stack & OnBackPressedDispatcher before intercepting).
        val mainDef = classDefByOrNull("Lcom/tinder/main/internal/MainActivity;")
            ?: throw PatchException("Tinder: MainActivity not found for Double-back to exit.")
        val mainCls = mutableClassDefBy(mainDef.type)
        val existing = mainCls.methods.firstOrNull {
            it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        if (existing != null && existing.tinderLocalRegisterCount() >= 1) {
            val orig = existing.getInstruction(0)
            existing.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $WINDOW_CONTROLLER_CLASS->shouldInterceptMainBackPress(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :tinder_x0r_normal_back
                    return-void
                """.trimIndent(),
                ExternalLabel("tinder_x0r_normal_back", orig),
            )
        } else if (existing == null) {
            val superType = mainCls.superclass ?: "Landroid/app/Activity;"
            val synth = ImmutableMethod(
                mainCls.type,
                "onBackPressed",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable()
            synth.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $WINDOW_CONTROLLER_CLASS->shouldInterceptMainBackPress(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :tinder_x0r_super_back
                    return-void
                    :tinder_x0r_super_back
                    invoke-super { p0 }, $superType->onBackPressed()V
                    return-void
                """.trimIndent(),
            )
            mainCls.methods.add(synth)
        } else {
            throw PatchException("Tinder: MainActivity->onBackPressed()V exists with 0 local registers.")
        }
    }
}
