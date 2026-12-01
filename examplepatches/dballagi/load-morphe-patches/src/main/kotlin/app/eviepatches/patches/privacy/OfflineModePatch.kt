package app.eviepatches.patches.privacy

import app.eviepatches.patches.backup.localBackupPatch
import app.eviepatches.shared.ANDROID
import app.eviepatches.shared.evieBackupCompatibility
import app.eviepatches.shared.evieSettingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val OFFLINE = "Lapp/eviepatches/extension/EvieOffline;"
private const val ANALYTICS = "Lcom/voxel/simplesearchlauncher/analytics/AnalyticsHandler;"
private const val SEARCH = "Lcom/evie/search/SearchPresenter;"

private val offlineResourcesPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { xml ->
            val permissions = xml.getElementsByTagName("uses-permission")
            for (i in permissions.length - 1 downTo 0) {
                val permission = permissions.item(i) as Element
                if (permission.getAttributeNS(ANDROID, "name") in setOf(
                        "android.permission.INTERNET",
                        "com.google.android.c2dm.permission.RECEIVE",
                        "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
                    )) {
                    permission.parentNode.removeChild(permission)
                }
            }
            val application = xml.getElementsByTagName("application").item(0) as Element
            application.setAttributeNS(ANDROID, "android:allowBackup", "false")
            application.removeAttributeNS(ANDROID, "backupAgent")
            val retiredComponents = setOf(
                "com.evie.sidescreen.personalize.PersonalizeActivity",
                "com.evie.sidescreen.personalize.PersonalizeSearchActivity",
                "com.evie.sidescreen.personalize.onboarding.PersonalizeOnboardingActivity",
                "com.evie.sidescreen.topicdetail.TopicDetailActivity",
                "com.evie.sidescreen.relatedcontent.RelatedArticlesActivity",
                "com.evie.sidescreen.relatedcontent.RelatedVideosActivity",
                "com.evie.sidescreen.webviewer.WebViewerActivity",
                "com.evie.sidescreen.webviewer.RelatedTopicsActivity",
                "com.evie.sidescreen.youtube.YouTubeWarmerIntentService",
            ).toMutableSet()
            val children = application.childNodes
            for (i in children.length - 1 downTo 0) {
                val child = children.item(i) as? Element ?: continue
                val name = child.getAttributeNS(ANDROID, "name")
                if (retiredComponents.remove(name)) {
                    child.setAttributeNS(ANDROID, "android:enabled", "false")
                }
                if (name.startsWith("com.google.firebase.") ||
                    name.startsWith("com.google.android.gms.measurement.") ||
                    name.startsWith("com.google.android.gms.auth.api.signin.") ||
                    name == "com.google.android.gms.common.api.GoogleApiActivity" ||
                    name.startsWith("com.evie.sidescreen.firebase.") ||
                    name.startsWith("com.crashlytics.") ||
                    name.startsWith("com.facebook.sdk.") ||
                    name.startsWith("com.onemobilesdk.") ||
                    name == "com.google.android.gms.ads.AdActivity" ||
                    name == "com.aol.mobile.sdk.controls.view.TargetUrlActivity") {
                    application.removeChild(child)
                }
            }
            check(retiredComponents.isEmpty()) { "Evie's retired feed/browser/video components were not found: $retiredComponents" }
            document("res/values/strings.xml").use { xml ->
                val labels = mapOf(
                    "app_settings_item_search_engine" to "External search engine",
                    "app_settings_item_search_engine_dialog_title" to "External search engine",
                    "app_settings_item_search_auto_complete_title" to "Open external searches in browser",
                )
                val strings = xml.getElementsByTagName("string")
                for (i in 0 until strings.length) {
                    val string = strings.item(i) as Element
                    labels[string.getAttribute("name")]?.let { string.textContent = it }
                }
            }
            val promotions = listApkEntries("res/").filter {
                it.substringAfterLast('/').startsWith("upgrade_") &&
                    (it.startsWith("res/raw/") || it.startsWith("res/drawable"))
            }
            check(promotions.isNotEmpty()) { "Evie's upgrade promotional assets were not found." }
            for (path in promotions) delete(path)
            document("res/layout/upgrade_fragment.xml").use { xml ->
                val replacement = xml.createElement("FrameLayout").apply {
                    setAttributeNS(ANDROID, "android:layout_width", "match_parent")
                    setAttributeNS(ANDROID, "android:layout_height", "match_parent")
                }
                xml.replaceChild(replacement, xml.documentElement)
            }
        }
    }
}

@Suppress("unused")
val offlineModePatch = bytecodePatch(
    name = "Offline mode",
    description = "Removes Evie's network permission, telemetry, crash reporting, push and ads; keeps local launching and ZIP backups. Requires Android 11+.",
    default = false,
) {
    category("Privacy")
    compatibleWith(evieBackupCompatibility)
    dependsOn(localBackupPatch, optionalPermissionsPatch, evieSettingsPatch, offlineResourcesPatch)
    execute {
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/search/SearchUiHelper;")
            .methods.single { it.name == "showFeedbackItemIfNeeded" }
            .addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/settings/SettingsFragment;")
            .methods.single { it.name == "onViewCreated" }.addInstructions(0,
                "invoke-static {p0, p1}, Lapp/eviepatches/extension/EvieSettings;->offline(Ljava/lang/Object;Landroid/view/View;)V")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/utils/ConnectionPoolKiller;")
            .methods.single { it.name == "registerReceiver" }.addInstructions(0, "return-void")
        val launcher = mutableClassDefBy("Lcom/voxel/launcher3/Launcher;")
        val resume = launcher.methods.single { it.name == "onResume" }
        val upgradeGate = resume.implementation!!.instructions.withIndex().single {
            it.value.opcode == Opcode.IGET_BOOLEAN && it.value is ReferenceInstruction &&
                (it.value as ReferenceInstruction).reference.toString() ==
                    "Lcom/voxel/launcher3/Launcher;->mShowUpgradeNotice:Z"
        }
        val upgradeRegister = (upgradeGate.value as TwoRegisterInstruction).registerA
        resume.replaceInstruction(upgradeGate.index, "const/16 v$upgradeRegister, 0x0")
        val upgrade = mutableClassDefBy("Lcom/voxel/simplesearchlauncher/upgrade/UpgradeFragment;")
        // A fragment saved before updating must not bind views or load deleted promo assets.
        upgrade.methods.single { it.name == "onViewCreated" }.addInstructions(0, """
            invoke-super {p0, p1, p2}, Lcom/voxel/simplesearchlauncher/fragment/LauncherStackableFragment;->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V
            invoke-static {p0, p1}, $OFFLINE->dismissUpgrade(Ljava/lang/Object;Landroid/view/View;)V
            return-void
        """)
        upgrade.methods.single { it.name == "runExitAnimation" }.addInstructions(0, """
            invoke-virtual {p0}, Lcom/voxel/simplesearchlauncher/fragment/LauncherStackableFragment;->notifyFragmentWillRequestClose()V
            invoke-virtual {p0}, Lcom/voxel/simplesearchlauncher/fragment/LauncherStackableFragment;->notifyFragmentRequestClose()V
            return-void
        """)
        mutableClassDefBy("Lcom/voxel/launcher3/FlavorInitializer;")
            .methods.single { it.name == "fabricInit" }.addInstructions(0, "return-void")
        val crashlytics = mutableClassDefBy("Lcom/crashlytics/android/Crashlytics;")
        crashlytics.methods.filter { it.name == "log" || it.name == "logException" }.forEach { method ->
            val parameters = method.parameterTypes.joinToString("")
            method.addInstructions(0, """
                invoke-static/range {p0 .. p${method.parameterTypes.size - 1}}, $OFFLINE->${method.name}($parameters)V
                return-void
            """)
        }
        crashlytics.methods.filter { it.name.startsWith("set") && it.returnType == "V" }
            .forEach { it.addInstructions(0, "return-void") }
        val analytics = mutableClassDefBy(ANALYTICS)
        val analyticsConstructor = analytics.methods.single { it.name == "<init>" }
        val identity = analyticsConstructor.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.IPUT_OBJECT && it is ReferenceInstruction &&
                it.reference.toString().startsWith("$ANALYTICS->distinctUserId:")
        }
        check(identity >= 0) { "Analytics initialization boundary was not found." }
        analyticsConstructor.addInstructions(identity + 1, "return-void")
        for (name in listOf("startScreenView", "finishScreenView", "requestLogsSync",
                "loadDeviceInfo", "saveLogToDatabase", "uploadLogs", "saveDistinctUserId")) {
            analytics.methods.filter { it.name == name }.also { check(it.isNotEmpty()) { "Missing analytics method: $name" } }
                .forEach { it.addInstructions(0, "return-void") }
        }
        analytics.methods.single { it.name == "getDistinctUserId" }.addInstructions(0, """
            const-string v0, "offline"
            return-object v0
        """)
        // Keep the local frequent-app filter, without building or storing a telemetry envelope.
        analytics.methods.single { it.name == "generateEventLog" }.addInstructions(0, """
            move-object/from16 v3, p0
            move-object/from16 v4, p1
            move-object/from16 v5, p2
            new-instance v0, Lorg/json/JSONObject;
            invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
            const-string v1, "event"
            invoke-virtual {v0, v1, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            if-eqz v5, :local_filter
            invoke-virtual {v5}, ${ANALYTICS.removeSuffix(";")}${'$'}EventProp;->getProps()Lorg/json/JSONObject;
            move-result-object v2
            const-string v1, "properties"
            invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            :local_filter
            iget-object v1, v3, $ANALYTICS->mAnalyticsFilter:Lcom/voxel/simplesearchlauncher/analytics/AnalyticsFilter;
            invoke-virtual {v1, v0}, Lcom/voxel/simplesearchlauncher/analytics/AnalyticsFilter;->filter(Lorg/json/JSONObject;)Lorg/json/JSONObject;
            move-result-object v0
            return-object v0
        """)
        mutableClassDefBy("Lokhttp3/RealCall;").methods.single { it.name == "getResponseWithInterceptorChain" }
            .addInstructions(0, """
                invoke-static {}, $OFFLINE->networkBlocked()Ljava/io/IOException;
                move-result-object v0
                throw v0
            """)
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/api/network/HttpRequestUtil;")
            .methods.single { it.name == "isConnected" }.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/model/managers/SettingsStorage;")
            .methods.single { it.name == "getSideScreenEnabled" }.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        val location = mutableClassDefBy("Lcom/voxel/simplesearchlauncher/api/LocationHandler;")
        val locationConstructor = location.methods.single { it.name == "<init>" }
        val locationInstructions = locationConstructor.implementation!!.instructions.toList()
        val clientStart = locationInstructions.indexOfFirst {
            it.opcode == Opcode.NEW_INSTANCE && it is ReferenceInstruction &&
                it.reference.toString() == "Lcom/google/android/gms/common/api/GoogleApiClient\$Builder;"
        }
        val clientEnd = locationInstructions.indexOfFirst {
            it.opcode == Opcode.IPUT_OBJECT && it is ReferenceInstruction &&
                it.reference.toString().contains("LocationHandler;->mGoogleApi:")
        }
        check(clientStart >= 0 && clientEnd > clientStart) { "Google location client construction was not found." }
        // Keep the handler, client map and request initialized for normal launcher lifecycle calls.
        for (index in clientStart..clientEnd) locationConstructor.replaceInstruction(index, "nop")
        location.methods.single { it.name == "hasLocationPermission" }
            .addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        for (name in listOf("acquireLocation", "updateCurrentLocation", "connectToGms", "onLocationChanged")) {
            location.methods.filter { it.name == name }.forEach { it.addInstructions(0, "return-void") }
        }
        val search = mutableClassDefBy(SEARCH)
        val searchConstructor = search.methods.single { it.name == "<init>" }
        for ((type, parameters) in mapOf(
            "Lcom/evie/search/remote/RemoteSearchManager;" to "Ljava/lang/String;",
            "Lcom/evie/search/web/WebSearchManager;" to "",
        )) {
            val instructions = searchConstructor.implementation!!.instructions.toList()
            val allocation = instructions.withIndex().single {
                it.value.opcode == Opcode.NEW_INSTANCE && it.value is ReferenceInstruction &&
                    (it.value as ReferenceInstruction).reference.toString() == type
            }
            val init = instructions.withIndex().single {
                it.value is ReferenceInstruction &&
                    (it.value as ReferenceInstruction).reference.toString() == "$type-><init>($parameters)V"
            }
            val register = (allocation.value as OneRegisterInstruction).registerA
            searchConstructor.replaceInstruction(allocation.index, "const/16 v$register, 0x0")
            searchConstructor.replaceInstruction(init.index, "nop")
        }
        val observable = search.methods.single { it.name == "getSearchObservable" }
        val onlineFlags = observable.implementation!!.instructions.withIndex().filter {
            it.value.opcode == Opcode.IGET_BOOLEAN && it.value is ReferenceInstruction &&
                (it.value as ReferenceInstruction).reference.toString() in setOf(
                    "$SEARCH->mRemoteAllowed:Z", "$SEARCH->mWebSearchAllowed:Z")
        }.toList()
        check(onlineFlags.size == 2) { "Expected both online-search gates." }
        for ((index, instruction) in onlineFlags) {
            val register = (instruction as TwoRegisterInstruction).registerA
            observable.replaceInstruction(index, "const/16 v$register, 0x0")
        }
        val bindWeb = mutableClassDefBy("Lcom/evie/search/recyclerview/viewholder/WebSearchItemViewHolder;")
            .methods.single { it.name == "bindItem" }
        val label = bindWeb.implementation!!.instructions.indexOfFirst {
            it is ReferenceInstruction &&
                it.reference.toString() == "Lcom/evie/search/model/WebSearchItem;->getLabel()Ljava/lang/String;"
        }
        check(label >= 0)
        val result = bindWeb.implementation!!.instructions.elementAt(label + 1)
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
        val labelRegister = (result as OneRegisterInstruction).registerA
        bindWeb.addInstructions(label + 2, """
            invoke-static/range {v$labelRegister .. v$labelRegister}, $OFFLINE->externalSearchLabel(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$labelRegister
        """)
        mutableClassDefBy("Lcom/voxel/launcher3/Launcher;").methods.single { it.name == "setupViews" }
            .addInstructions(0, "invoke-static/range {p0 .. p0}, $OFFLINE->searchUi(Landroid/app/Activity;)V")
        val tiles = mutableClassDefBy("Lcom/evie/sidescreen/tiles/TopLevelTilePresenterFactory;")
            .methods.single { it.name == "create" }
        tiles.addInstructionsWithLabels(0, """
            move-object/from16 v0, p3
            instance-of v0, v0, Lorg/schema/evie/ads/Ad;
            if-eqz v0, :non_ad_tile
            invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v0
            return-object v0
        """, ExternalLabel("non_ad_tile", tiles.implementation!!.instructions.first()))
        mutableClassDefBy("Lcom/evie/sidescreen/dagger/external/OathPlayerModule;")
            .methods.single { it.name == "providesPlayerRequestor" }.addInstructions(0, """
                move-object/from16 v1, p0
                iget-object v1, v1, Lcom/evie/sidescreen/dagger/external/OathPlayerModule;->mPlayerBuilderRequestor:Lcom/evie/sidescreen/dagger/external/PlayerBuilderRequestor;
                invoke-static {}, $OFFLINE->networkBlocked()Ljava/io/IOException;
                move-result-object v0
                invoke-virtual {v1, v0}, Lcom/evie/sidescreen/dagger/external/PlayerBuilderRequestor;->failRequests(Ljava/lang/Exception;)V
                return-object v1
            """)
    }
}
