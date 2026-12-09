// patches/src/main/kotlin/app/zaxor/patches/reddit/privacy/RedditAdsAndPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 / Reddit Ads, Telemetry, Outbound Links, Share Sanitizer, Screenshot & QUIC patches
// Portions derived from jkennethcarino/adobo, bryceaspringfield/morphe & TahmidSummy/proxy-patches (GPL-3.0).

package app.zaxor.patches.reddit.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.zaxor.patches.reddit.settings.redditSettingsMenuPatch
import app.zaxor.patches.reddit.shared.RedditConstants.AD_INTERCEPTOR_CLASS
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_PRIVACY
import app.zaxor.patches.reddit.shared.RedditConstants.COMPATIBILITY_REDDIT
import app.zaxor.patches.reddit.shared.RedditConstants.HOOKS_CLASS
import app.zaxor.patches.reddit.shared.RedditFeatureId
import app.zaxor.patches.reddit.shared.RedditLinkToStringFingerprint
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnBool
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnNull
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnParamObj
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnVoid
import app.zaxor.patches.reddit.shared.hookRedditReturnFilterBool
import app.zaxor.patches.reddit.shared.hookRedditReturnFilterObj
import app.zaxor.patches.reddit.shared.markRedditFeatureApplied
import app.zaxor.patches.reddit.shared.redditMethodRef
import app.zaxor.patches.reddit.shared.redditTypeRef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

// 1. Remove Ads & Telemetry (OkHttp GraphQL Interceptor + AdElement nullifier + Comment Ads + Firebase Analytics/Perf off)
@Suppress("unused")
val redditRemoveAdsAndTelemetryPatch = patch(
    name = "Remove ads and telemetry",
    description = "Live-toggleable removal of GraphQL feed, search, and comment ads plus blocking Reddit/Branch telemetry and deactivating Firebase Analytics/Perf (GPL-3.0 credit: jkennethcarino/adobo).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_PRIVACY)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.REMOVE_ADS_TELEMETRY)
        var hooked = 0

        // (a) Manifest: deactivate Firebase Analytics & Performance Monitoring
        document("AndroidManifest.xml").use { manifest ->
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
            if (appEl != null) {
                val metaPairs = listOf(
                    "firebase_analytics_collection_deactivated" to "true",
                    "firebase_performance_collection_deactivated" to "true",
                    "google_analytics_adid_collection_enabled" to "false",
                )
                for ((key, value) in metaPairs) {
                    val existing = appEl.getElementsByTagName("meta-data")
                    var updated = false
                    for (i in 0 until existing.length) {
                        val el = existing.item(i) as? Element ?: continue
                        if (el.getAttribute("android:name") == key) {
                            el.setAttribute("android:value", value)
                            updated = true
                        }
                    }
                    if (!updated) {
                        val md = manifest.createElement("meta-data")
                        md.setAttribute("android:name", key)
                        md.setAttribute("android:value", value)
                        appEl.appendChild(md)
                    }
                }
            }
        }

        // (b) Inject RedditAdBlockInterceptor into OkHttpClient.<init>(Builder)
        val okHttpFp = Fingerprint(
            definingClass = "Lokhttp3/OkHttpClient;",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
            parameters = listOf("Lokhttp3/OkHttpClient\$Builder;"),
            filters = listOf(
                opcode(Opcode.MOVE_RESULT_OBJECT),
                opcode(Opcode.IPUT_OBJECT, MatchAfterImmediately()),
                anyInstruction(
                    opcode(Opcode.INVOKE_VIRTUAL),
                    opcode(Opcode.INVOKE_VIRTUAL_RANGE),
                    location = MatchAfterImmediately(),
                ),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            ),
        )
        okHttpFp.matchOrNull()?.let { match ->
            val m = match.method
            val interceptorsIdx = match.instructionMatches.last().index
            val interceptorsReg = (m.getInstruction(interceptorsIdx) as OneRegisterInstruction).registerA
            val tempReg = interceptorsReg + 1
            if (tempReg < 16) {
                m.addInstructions(
                    interceptorsIdx + 1,
                    """
                        invoke-static {}, $AD_INTERCEPTOR_CLASS->getInstance()$AD_INTERCEPTOR_CLASS
                        move-result-object v$tempReg
                        invoke-virtual { v$tempReg, v$interceptorsReg }, $AD_INTERCEPTOR_CLASS->inject(Ljava/util/List;)V
                    """.trimIndent(),
                )
                hooked++
            }
        }

        // (c) Dynamically rewrite obfuscated Okio references inside RedditAdBlockInterceptor.intercept
        val rbsFp = Fingerprint(
            returnType = "J",
            parameters = listOf("B", "J", "J"),
            filters = listOf(string("fromIndex=0 toIndex="), string("closed")),
        )
        val bufFp = Fingerprint(
            parameters = listOf("L"),
            filters = listOf(string("already attached to a buffer")),
        )
        val rbsMatch = rbsFp.matchOrNull()
        val bufMatch = bufFp.matchOrNull()
        val interceptMethod = mutableClassDefByOrNull(AD_INTERCEPTOR_CLASS)?.methods?.firstOrNull {
            it.name == "intercept" && it.implementation != null
        }
        if (rbsMatch != null && bufMatch != null && interceptMethod != null) {
            val bufferedSource = rbsMatch.originalClassDef.interfaces.firstOrNull()?.toString()
            val bufferType = bufMatch.originalClassDef.type
            val getBufferName = Fingerprint(
                classFingerprint = rbsFp,
                returnType = bufferType,
                parameters = emptyList(),
                filters = listOf(opcode(Opcode.RETURN_OBJECT)),
            ).methodOrNull?.name
            val cloneName = Fingerprint(
                classFingerprint = bufFp,
                name = "clone",
                accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.BRIDGE, AccessFlags.SYNTHETIC),
                filters = listOf(opcode(Opcode.INVOKE_VIRTUAL)),
            ).matchOrNull()?.instructionMatches?.firstOrNull()?.instruction?.redditMethodRef()?.name
            val readStringName = Fingerprint(
                classFingerprint = bufFp,
                returnType = "Ljava/lang/String;",
                parameters = listOf("Ljava/nio/charset/Charset;"),
            ).methodOrNull?.name

            if (bufferedSource != null && getBufferName != null && cloneName != null && readStringName != null) {
                val insns = interceptMethod.instructions.toList()
                for (i in insns.indices) {
                    val insn = insns[i] as? FiveRegisterInstruction ?: continue
                    val ref = insn.redditMethodRef() ?: continue
                    val replacement = when {
                        ref.definingClass == "Lokhttp3/ResponseBody;" && ref.name == "source" ->
                            "invoke-virtual { v${insn.registerC} }, Lokhttp3/ResponseBody;->source()$bufferedSource"
                        ref.definingClass == "Lokio/BufferedSource;" && ref.name == "request" ->
                            "invoke-interface { v${insn.registerC}, v${insn.registerD}, v${insn.registerE} }, $bufferedSource->request(J)Z"
                        ref.definingClass == "Lokio/BufferedSource;" && ref.name == "getBuffer" ->
                            "invoke-interface { v${insn.registerC} }, $bufferedSource->$getBufferName()$bufferType"
                        ref.definingClass == "Lokio/Buffer;" && ref.name == "clone" ->
                            "invoke-virtual { v${insn.registerC} }, $bufferType->$cloneName()$bufferType"
                        ref.definingClass == "Lokio/Buffer;" && ref.name == "readString" ->
                            "invoke-virtual { v${insn.registerC}, v${insn.registerD} }, $bufferType->$readStringName(Ljava/nio/charset/Charset;)Ljava/lang/String;"
                        else -> null
                    }
                    if (replacement != null) {
                        interceptMethod.replaceInstruction(i, replacement)
                    }
                }
                hooked++
            }
        }

        // (d) Nullify AdElement converter & comment-page ad eligibility
        Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            filters = listOf(string("AdElement(linkId=")),
        ).methodOrNull?.definingClass?.let { adElemType ->
            val converterClasses = mutableListOf<ClassDef>()
            classDefForEach { cls ->
                val hasInit = cls.methods.any { m ->
                    m.name == "<init>" && m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.CONST_CLASS && insn.redditTypeRef()?.type == adElemType
                    } == true
                }
                if (hasInit) converterClasses += cls
            }
            for (cls in converterClasses) {
                val mut = mutableClassDefBy(cls.type)
                mut.methods.firstOrNull {
                    it.parameterTypes.size == 2 && it.returnType.startsWith("L") && !it.name.startsWith("<") && it.implementation != null
                }?.let { conv ->
                    if (hookRedditEarlyReturnNull(conv, "isRemoveAdsActive")) hooked++
                }
            }
        }

        Fingerprint(
            definingClass = "Lcom/reddit/ads/impl/commentspage/placeholder/",
            returnType = "Z",
            parameters = listOf("Ljava/lang/String;"),
            filters = listOf(
                fieldAccess(definingClass = "Lcom/reddit/type/PostAdEligibilityStatus;", name = "ELIGIBLE"),
                fieldAccess(definingClass = "Lcom/reddit/type/UserAdEligibilityStatus;", name = "ELIGIBLE"),
            ),
        ).methodOrNull?.let { m ->
            if (hookRedditEarlyReturnBool(m, "isRemoveAdsActive", false)) hooked++
        }

        if (hooked == 0) {
            throw PatchException("Reddit: Could not locate ad/telemetry targets.")
        }
    }
}

// 2. Open External Links Directly (Bypass out.reddit.com Click Tracking)
@Suppress("unused")
val redditOpenLinksDirectlyPatch = patch(
    name = "Open external links directly",
    description = "Live-toggleable bypass of out.reddit.com click-tracking redirects when opening external URLs (GPL-3.0 credit: jkennethcarino/adobo, ineednotitle/Proteus-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_PRIVACY)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.OPEN_LINKS_DIRECTLY)
        var hooked = 0

        val acctPrefsFp = Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            filters = listOf(string("AccountPreferences(over18=")),
        )
        Fingerprint(classFingerprint = acctPrefsFp, name = "getAllowClickTracking", returnType = "Z")
            .methodOrNull?.let { if (hookRedditReturnFilterBool(it, "isOpenLinksDirectlyActive", "filterOpenLinksDirectlyBool", false)) hooked++ }

        val acctFp = Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            filters = listOf(string("Account(id="), string(", outboundClickTracking=")),
        )
        Fingerprint(classFingerprint = acctFp, name = "getOutboundClickTracking", returnType = "Z")
            .methodOrNull?.let { if (hookRedditReturnFilterBool(it, "isOpenLinksDirectlyActive", "filterOpenLinksDirectlyBool", false)) hooked++ }

        Fingerprint(classFingerprint = RedditLinkToStringFingerprint, name = "getOutboundLink", returnType = "L", parameters = emptyList())
            .methodOrNull?.let { if (hookRedditReturnFilterObj(it, "isOpenLinksDirectlyActive", "filterOpenLinksDirectlyObj")) hooked++ }

        if (hooked == 0) {
            throw PatchException("Reddit: Could not locate outbound link click-tracking targets.")
        }
    }
}

// 3. Sanitize Share Links (Unshorten & Strip Tracking Parameters)
@Suppress("unused")
val redditSanitizeShareLinkPatch = patch(
    name = "Sanitize share links",
    description = "Live-toggleable unshortening and tracking-parameter removal for shared Reddit URLs (GPL-3.0 credit: jkennethcarino/adobo).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_PRIVACY)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.SANITIZE_SHARE_LINKS)
        var hooked = 0

        Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
            filters = listOf(
                methodCall(
                    definingClass = "Landroid/net/Uri\$Builder;",
                    name = "clearQuery",
                    returnType = "Landroid/net/Uri\$Builder;",
                ),
            ),
        ).methodOrNull?.let { m ->
            val argReg = if (AccessFlags.STATIC.isSet(m.accessFlags)) "p0" else "p1"
            if (hookRedditEarlyReturnParamObj(m, "isSanitizeShareLinksActive", argReg)) hooked++
        }

        Fingerprint(
            returnType = "L",
            parameters = listOf("Ljava/lang/String;", "L"),
            filters = listOf(instanceOf("RemoteGqlSharingDataSource\$getShortUrl")),
        ).methodOrNull?.let { m ->
            if (hookRedditEarlyReturnParamObj(m, "isSanitizeShareLinksActive", "p1")) hooked++
        }

        setOf(
            "/ShareLinkFactory\$getShortUrl\$1;",
            "/ShareLinkFactory\$getShortUrlLegacy\$1;",
            "/ShareLinkFactory\$getShortUrlObserved\$1;",
        ).forEach { marker ->
            Fingerprint(
                returnType = "L",
                parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "L"),
                filters = listOf(instanceOf(marker, MatchFirst())),
            ).methodOrNull?.let { m ->
                if (hookRedditEarlyReturnParamObj(m, "isSanitizeShareLinksActive", "p2")) hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Reddit: Could not locate share-link sanitizer targets.")
        }
    }
}

// 4. Disable Screenshot Banner & Detection
@Suppress("unused")
val redditDisableScreenshotBannerPatch = patch(
    name = "Disable screenshot banner & detection",
    description = "Removes Android 14+ DETECT_SCREEN_CAPTURE permission and live-toggleably disables Reddit's screenshot callback banner (GPL-3.0 credit: jkennethcarino/adobo).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_PRIVACY)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_SCREENSHOT_BANNER)

        document("AndroidManifest.xml").use { manifest ->
            val nodes = manifest.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "android.permission.DETECT_SCREEN_CAPTURE") {
                    drop += el
                }
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }

        Fingerprint(
            interfaces = listOf("Landroid/app/Activity\$ScreenCaptureCallback;"),
            name = "onScreenCaptured",
            returnType = "V",
            parameters = emptyList(),
        ).matchAllOrNull()?.forEach { match ->
            hookRedditEarlyReturnVoid(match.method, "isDisableScreenshotBannerActive")
        }
    }
}

// 5. Disable QUIC / Force TCP (Cronet Network Compatibility)
@Suppress("unused")
val redditDisableQuicPatch = patch(
    name = "Disable QUIC (Force TCP)",
    description = "Live-toggleable hook on CronetEngine.Builder.enableQuic(Z) routing Reddit requests over TCP for VPN/proxy stability (GPL-3.0 credit: bryceaspringfield/morphe, TahmidSummy/proxy-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_PRIVACY)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_QUIC)
        val cronetBuilder = mutableClassDefByOrNull("Lorg/chromium/net/CronetEngine\$Builder;")
        val enableQuic = cronetBuilder?.methods?.firstOrNull {
            it.name == "enableQuic" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.implementation != null
        } ?: throw PatchException("Reddit: CronetEngine.Builder.enableQuic(Z) not found.")

        enableQuic.addInstructions(
            0,
            """
                invoke-static { p1 }, $HOOKS_CLASS->filterQuicEnabled(Z)Z
                move-result p1
            """.trimIndent(),
        )
    }
}

// 6. Privacy Recents Shield & Floating X0R Pill
@Suppress("unused")
val redditPrivacyAndPillPatch = patch(
    name = "Privacy recents shield & Floating X0R pill",
    description = "Adds an opt-in FLAG_SECURE recents privacy shield, draggable non-blocking floating Aurora X0R pill, and redacted CrashGuard Safe Mode diagnostics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_PRIVACY)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.PRIVACY_RECENTS_SHIELD)
        markRedditFeatureApplied(RedditFeatureId.FLOATING_PILL_AND_DIAG)
    }
}
