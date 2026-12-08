// patches/src/main/kotlin/app/zaxor/patches/facebook/ads/FacebookAdsSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 4 Wave M Ad & Commercial Superset patches for Facebook X0R
// Adapted from SysAdminDoc/HushFacebook (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.BASE_MODEL_WITH_TREE_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_ADS
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.GRAPHQL_STORY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.SUPERSET_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.fbParamRegisterName
import app.zaxor.patches.facebook.shared.fbTreeFieldKey
import app.zaxor.patches.facebook.shared.fbTreeTypeTag
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

// ==================== 1. Disable Audience Network ====================

private val AUDIENCE_NETWORK_COMPONENTS = setOf(
    "com.facebook.ads.internal.ipc.AudienceNetworkRemoteService",
    "com.facebook.ads.internal.ipc.AudienceNetworkRemoteActivity",
    "com.facebook.ads.internal.ipc.AudienceNetworkExportedActivity",
    "com.facebook.ads.AudienceNetworkActivity",
    "com.facebook.audiencenetwork.AudienceNetworkService",
)

private val COMPONENT_TAGS = listOf("activity", "activity-alias", "service", "receiver", "provider")

private val disableAudienceNetworkManifestPatch = resourcePatch {
    execute {
        var disabled = 0
        document("AndroidManifest.xml").use { doc ->
            for (tag in COMPONENT_TAGS) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("android:name")
                    if (name !in AUDIENCE_NETWORK_COMPONENTS) continue
                    el.setAttribute("android:enabled", "false")
                    // Set default-state=false meta-data so AppComponentManager never turns it back on
                    val metas = el.getElementsByTagName("meta-data")
                    var foundMeta = false
                    for (m in 0 until metas.length) {
                        val meta = metas.item(m) as? Element ?: continue
                        if (meta.getAttribute("android:name") == "default-state") {
                            meta.setAttribute("android:value", "false")
                            foundMeta = true
                            break
                        }
                    }
                    if (!foundMeta) {
                        val meta = doc.createElement("meta-data")
                        meta.setAttribute("android:name", "default-state")
                        meta.setAttribute("android:value", "false")
                        el.appendChild(meta)
                    }
                    disabled++
                }
            }
        }
        if (disabled == 0) {
            throw PatchException("Facebook Disable Audience Network: Expected Audience Network components in AndroidManifest.xml, found 0.")
        }
    }
}

@Suppress("unused")
val facebookDisableAudienceNetworkPatch = patch(
    name = "Disable Audience Network",
    description = "Disables all 5 Audience Network IPC components in AndroidManifest.xml and intercepts AudienceNetworkRemoteAPIsSetup so Facebook stops serving ads inside other apps.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch, disableAudienceNetworkManifestPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val setupDesc = "Lcom/facebook/audiencenetwork/AudienceNetworkRemoteAPIsSetup;"
        val setCompSig = "Landroid/content/pm/PackageManager;->setComponentEnabledSetting(Landroid/content/ComponentName;II)V"
        val hookSig = "$SUPERSET_HOOKS_CLASS->setAudienceNetworkComponentState(Landroid/content/pm/PackageManager;Landroid/content/ComponentName;II)V"
        val setup = classDefByOrNull(setupDesc)
            ?: throw PatchException("Facebook Disable Audience Network: $setupDesc not found.")
        val mut = mutableClassDefBy(setup.type)
        var rewritten = 0
        for (m in mut.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            val sites = insns.withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    (insn as? ReferenceInstruction)?.reference?.toString() == setCompSig
            }
            for ((idx, insn) in sites.asReversed()) {
                val call = insn as? FiveRegisterInstruction ?: continue
                if (call.registerCount != 4) continue
                m.replaceInstruction(
                    idx,
                    "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF} }, $hookSig",
                )
                rewritten++
            }
        }
        if (rewritten == 0) {
            throw PatchException("Facebook Disable Audience Network: No PackageManager.setComponentEnabledSetting calls matched in $setupDesc.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_AUDIENCE_NETWORK)
    }
}

// ==================== 2. Block Instant Games Ads ====================

private val GAME_AD_MARKERS = listOf(
    "getinterstitialadasync",
    "getrewardedvideoasync",
    "loadadasync",
    "loadbanneradasync",
    "showadasync",
)

private const val GAME_REJECT_LOG =
    "Unexpected exception while constructing JSONObject to be dispatched to Javascript: rejectPromise"

@Suppress("unused")
val facebookBlockInstantGamesAdsPatch = patch(
    name = "Block Instant Games ads",
    description = "Rejects interstitial, banner, and rewarded ad requests in Facebook Instant Games' Quicksilver bridge with standard ADS_NO_FILL responses.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val stringDesc = "Ljava/lang/String;"
        val bridgeCandidates = mutableListOf<Pair<ClassDef, Method>>()
        val rejectBuilders = mutableListOf<Method>()

        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "V") continue
                val params = m.parameterTypes.map { it.toString() }
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == "postMessage" &&
                    params == listOf(stringDesc, stringDesc) &&
                    GAME_AD_MARKERS.all { methodContainsString(m, it) }
                ) {
                    bridgeCandidates += cd to m
                }
                if (params == listOf(stringDesc, stringDesc, stringDesc) && methodContainsString(m, GAME_REJECT_LOG)) {
                    rejectBuilders += m
                }
            }
        }

        val (bridgeClass, postMsg) = bridgeCandidates.singleOrNull()
            ?: throw PatchException("Facebook Instant Games Ads: Expected 1 Quicksilver postMessage bridge, found ${bridgeCandidates.size}.")

        val rejectOnBridge = bridgeClass.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(stringDesc, stringDesc, stringDesc) &&
                m.implementation?.instructions?.any { insn ->
                    val ref = insn.fbMethodRef() ?: return@any false
                    rejectBuilders.any { rb ->
                        rb.definingClass == ref.definingClass &&
                            rb.name == ref.name &&
                            rb.parameterTypes.map { it.toString() } == ref.parameterTypes.map { it.toString() }
                    }
                } == true
        } ?: throw PatchException("Facebook Instant Games Ads: Expected 1 rejectPromise(String,String,String)V on ${bridgeClass.type}.")

        val mutPost = findMutableFbMethod(postMsg)
        val locals = mutPost.fbLocalRegisterCount()
        if (locals < 3 || locals + 1 > 15) {
            throw PatchException("Facebook Instant Games Ads: postMessage locals=$locals out of safe 3..14 range.")
        }
        val rejectInvoke = if (AccessFlags.PRIVATE.isSet(rejectOnBridge.accessFlags)) "invoke-direct" else "invoke-virtual"
        val first = mutPost.getInstruction(0)
        mutPost.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, $SUPERSET_HOOKS_CLASS->heldGameAdPromise(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :zaxor_game_post
                invoke-static { p1 }, $SUPERSET_HOOKS_CLASS->gameAdRejectionCode(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v2
                const-string v1, "No ad is available."
                $rejectInvoke { p0, v0, v1, v2 }, ${rejectOnBridge.definingClass}->${rejectOnBridge.name}($stringDesc$stringDesc$stringDesc)V
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_game_post", first),
        )
        markFacebookFeatureApplied(FacebookFeatureId.BLOCK_INSTANT_GAMES_ADS)
    }
}

// ==================== 3. Hide Sponsored Profile Posts ====================

@Suppress("unused")
val facebookHideSponsoredProfilePostsPatch = patch(
    name = "Hide sponsored profile posts",
    description = "Removes sponsored ads inserted between posts on user profiles and Pages using schema-invariant GraphQLStory sponsored_data lookup.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val storyClass = classDefByOrNull(GRAPHQL_STORY_DESC)
            ?: throw PatchException("Facebook Hide Sponsored Profile Posts: $GRAPHQL_STORY_DESC not found.")

        val fieldKey = fbTreeFieldKey("sponsored_data")
        val typeTag = fbTreeTypeTag("SponsoredData")
        val accessors = storyClass.methods.filter { m ->
            AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.isEmpty() &&
                m.returnType.startsWith("L") &&
                m.implementation != null &&
                run {
                    val insns = m.implementation!!.instructions.toList()
                    val callsCached = insns.any { i ->
                        val ref = i.fbMethodRef()
                        ref != null && ref.definingClass == BASE_MODEL_WITH_TREE_DESC && ref.name == "getCachedModel"
                    }
                    val hasFieldKey = insns.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == fieldKey }
                    val hasTypeTag = insns.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == typeTag }
                    callsCached && hasFieldKey && hasTypeTag
                }
        }
        val sponsoredAccessor = accessors.singleOrNull()
            ?: throw PatchException("Facebook Hide Sponsored Profile Posts: Expected 1 GraphQLStory sponsored_data accessor, found ${accessors.size}.")

        val renders = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation != null &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType.startsWith("L") &&
                    methodContainsString(m, "sponsored_timeline_stories_test_key") &&
                    methodContainsString(m, "timeline_stories_test_key") &&
                    methodContainsString(m, "TimelineStoryComponent")
                ) {
                    renders += m
                }
            }
        }
        val render = renders.singleOrNull()
            ?: throw PatchException("Facebook Hide Sponsored Profile Posts: Expected 1 TimelineStoryComponent render, found ${renders.size}.")

        // Collect GraphQLStory + all its superinterfaces
        val storyTypes = linkedSetOf(GRAPHQL_STORY_DESC)
        val queue = ArrayDeque<String>()
        var cur: String? = GRAPHQL_STORY_DESC
        while (cur != null) {
            val cd = classDefByOrNull(cur) ?: break
            queue.addAll(cd.interfaces)
            cur = cd.superclass
        }
        while (queue.isNotEmpty()) {
            val iface = queue.removeFirst()
            if (storyTypes.add(iface)) {
                classDefByOrNull(iface)?.let { queue.addAll(it.interfaces) }
            }
        }

        val compClass = classDefByOrNull(render.definingClass)
            ?: throw PatchException("Facebook Hide Sponsored Profile Posts: Missing component class ${render.definingClass}.")
        val unitFields = compClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type in storyTypes }
        val unitParams = render.parameterTypes.withIndex().filter { it.value.toString() in storyTypes }.map { it.index }

        val loadUnit = when {
            unitFields.size == 1 && unitParams.isEmpty() -> {
                val f = unitFields.single()
                "move-object/from16 v0, p0\niget-object v0, v0, ${f.definingClass}->${f.name}:${f.type}"
            }
            unitParams.size == 1 && unitFields.isEmpty() -> {
                "move-object/from16 v0, ${render.fbParamRegisterName(unitParams.single())}"
            }
            else -> throw PatchException(
                "Facebook Hide Sponsored Profile Posts: Ambiguous story unit carrier (fields=${unitFields.size}, params=${unitParams.size}).",
            )
        }

        // Wire readStorySponsoredData(Object)Object stub on FacebookSupersetHooks
        val stub = mutableClassDefBy(SUPERSET_HOOKS_CLASS).methods.single {
            it.name == "readStorySponsoredData" && it.returnType == "Ljava/lang/Object;"
        }
        stub.addInstructions(
            0,
            """
                check-cast p0, $GRAPHQL_STORY_DESC
                invoke-virtual { p0 }, $GRAPHQL_STORY_DESC->${sponsoredAccessor.name}()${sponsoredAccessor.returnType}
                move-result-object p0
                return-object p0
            """.trimIndent(),
        )

        val mutRender = findMutableFbMethod(render)
        if (mutRender.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Hide Sponsored Profile Posts: Render method lacks 1 local register.")
        }
        val first = mutRender.getInstruction(0)
        mutRender.addInstructionsWithLabels(
            0,
            """
                $loadUnit
                invoke-static { v0 }, $SUPERSET_HOOKS_CLASS->hideSponsoredProfilePost(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :zaxor_profile_keep
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_profile_keep", first),
        )

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_SPONSORED_PROFILE_POSTS)
    }
}

// ==================== 4. Block Promotional Notifications ====================

@Suppress("unused")
val facebookBlockPromoNotificationsPatch = patch(
    name = "Block promotional notifications",
    description = "Suppresses noisy promotional push notifications (trending videos, memories, PYMK, highlights, registration nags) by NotificationType while keeping messages, comments, friend requests, and login alerts.",
    default = false,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val trayMgrDesc = "Lcom/facebook/notifications/tray/SystemTrayNotificationManager;"
        val trayNotifDesc = "Lcom/facebook/notifications/push/model/SystemTrayNotification;"
        val logObjDesc = "Lcom/facebook/notifications/logging/NotificationLogObject;"
        val compDesc = "Lcom/facebook/notifications/logging/NotificationsLogger\$Component;"

        val mgr = classDefByOrNull(trayMgrDesc)
            ?: throw PatchException("Facebook Block Promo Notifications: $trayMgrDesc not found.")

        val postMethod = mgr.methods.singleOrNull { m ->
            val params = m.parameterTypes.map { it.toString() }
            m.implementation != null &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                params.size == 5 &&
                params[0] == "Landroid/content/Intent;" &&
                params[1] == logObjDesc &&
                params[2] == compDesc &&
                params[3].startsWith("L") &&
                params[4] == "I" &&
                methodContainsString(m, "show_notif_start")
        } ?: throw PatchException("Facebook Block Promo Notifications: SystemTrayNotificationManager post method not found.")

        val builderDesc = postMethod.parameterTypes[3].toString()
        val builderClass = classDefByOrNull(builderDesc)
            ?: throw PatchException("Facebook Block Promo Notifications: Builder $builderDesc not found.")
        val notifField = builderClass.instanceFields.singleOrNull { it.type == trayNotifDesc }
            ?: throw PatchException("Facebook Block Promo Notifications: Expected 1 $trayNotifDesc field on $builderDesc.")
        val notifClass = classDefByOrNull(trayNotifDesc)
            ?: throw PatchException("Facebook Block Promo Notifications: $trayNotifDesc not found.")
        if (notifClass.instanceFields.none { it.name == "mType" && it.type == "Ljava/lang/String;" }) {
            throw PatchException("Facebook Block Promo Notifications: $trayNotifDesc lacks mType:String.")
        }

        // Ensure cross-class iget-object targets are PUBLIC so ART never throws IllegalAccessError.
        val visMask = (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()
        if (builderDesc != trayMgrDesc) {
            mutableClassDefBy(builderDesc).fields.firstOrNull { it.name == notifField.name }?.let { mf ->
                mf.accessFlags = (mf.accessFlags and visMask) or AccessFlags.PUBLIC.value
            }
        }
        if (trayNotifDesc != trayMgrDesc) {
            mutableClassDefBy(trayNotifDesc).fields.firstOrNull { it.name == "mType" }?.let { mf ->
                mf.accessFlags = (mf.accessFlags and visMask) or AccessFlags.PUBLIC.value
            }
        }

        val mutPost = findMutableFbMethod(postMethod)
        if (mutPost.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Block Promo Notifications: Post method lacks 1 local register.")
        }
        val builderReg = mutPost.fbParamRegisterName(3)
        val first = mutPost.getInstruction(0)
        mutPost.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, $builderReg
                if-eqz v0, :zaxor_notif_allow
                iget-object v0, v0, ${notifField.definingClass}->${notifField.name}:${notifField.type}
                if-eqz v0, :zaxor_notif_allow
                iget-object v0, v0, $trayNotifDesc->mType:Ljava/lang/String;
                invoke-static { v0 }, $SUPERSET_HOOKS_CLASS->blockPromoNotification(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :zaxor_notif_allow
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_notif_allow", first),
        )

        markFacebookFeatureApplied(FacebookFeatureId.BLOCK_PROMO_NOTIFICATIONS)
    }
}
