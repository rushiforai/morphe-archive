/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import app.morphe.patches.reddit.shared.allClasses
import app.morphe.patches.reddit.shared.mutable
import app.morphe.patches.reddit.shared.params
import app.morphe.patches.reddit.shared.setExtensionString
import app.morphe.patches.reddit.shared.singleMethod
import app.morphe.patches.reddit.shared.usesString
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import org.w3c.dom.Element

internal const val POPULAR_HOME_TAB_VARIANT = "Lcom/reddit/feeds/features/delegates/PopularHomeTabVariant;"
internal const val HOME_PAGER_TAB_UI_MODEL = "Lcom/reddit/feedslegacy/switcher/homepager/model/HomePagerScreenTabUiModel;"
internal const val R_ALL_HELPER = "Lapp/morphe/extension/reddit/RAllFeedHelper;"
internal const val R_ALL_ACTIVITY_NAME = "app.morphe.extension.reddit.RAllActivity"
internal const val R_ALL_OAUTH = "Lapp/morphe/extension/reddit/RAllOAuth;"
internal const val HOME_PAGER_SCREEN = "Lcom/reddit/feedslegacy/switcher/impl/homepager/compose/HomePagerScreen;"

/** Reddit client IDs are short URL-safe tokens (rifpatch enforces 22 chars; allow older/newer lengths). */
internal val R_ALL_CLIENT_ID_REGEX = Regex("^[\\w-]{14,30}$")

/** Escapes a value for use inside a smali `const-string` literal. */
internal fun smaliString(value: String): String = buildString {
    for (c in value) {
        when (c) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            else -> if (c.code in 0x20..0x7e) append(c) else append("\\u%04x".format(c.code))
        }
    }
}

internal data class RestoreRAllTargets(
    val isTabShown: Method,
    val canBeLandingTab: Method,
    val tabUiModelInit: Method,
    /** Presenter tab selection, `k(...)` in build 2649050 and `l(...)` in 2649001. */
    val onTabSelected: Method,
    /** Presenter tab list builder `(List<HomePagerScreenTab>)ArrayList`, `n` / `o`. */
    val buildTabs: Method,
    /** HomePagerScreen's select-tab-by-id `(String)V`, `Z5` / `Q5`; the extension calls it by name. */
    val selectTabById: Method,
)

internal fun resolveRestoreRAllTargets(classes: Collection<ClassDef>): RestoreRAllTargets {
    val byType = classes.associateBy { it.type }

    val variantCls = byType[POPULAR_HOME_TAB_VARIANT]
        ?: throw PatchException("Missing PopularHomeTabVariant: $POPULAR_HOME_TAB_VARIANT")
    val isTabShown = variantCls.methods.singleOrNull {
        it.name == "isTabShown" && it.parameterTypes.isEmpty() && it.returnType == "Z"
    } ?: throw PatchException("Expected unique isTabShown()Z in $POPULAR_HOME_TAB_VARIANT")
    val canBeLandingTab = variantCls.methods.singleOrNull {
        it.name == "canBeLandingTab" && it.parameterTypes.isEmpty() && it.returnType == "Z"
    } ?: throw PatchException("Expected unique canBeLandingTab()Z in $POPULAR_HOME_TAB_VARIANT")

    val uiModelCls = byType[HOME_PAGER_TAB_UI_MODEL]
        ?: throw PatchException("Missing HomePagerScreenTabUiModel: $HOME_PAGER_TAB_UI_MODEL")
    val tabUiModelInit = uiModelCls.methods.singleOrNull {
        it.name == "<init>" &&
            it.parameterTypes.size == 5 &&
            it.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            it.parameterTypes[3].toString() == "Lcom/reddit/feedslegacy/switcher/homepager/model/HomePagerScreenTab;"
    } ?: throw PatchException("Expected unique 5-arg constructor in $HOME_PAGER_TAB_UI_MODEL")

    val presenter = byType[HOME_PAGER_PRESENTER]
        ?: throw PatchException("Missing HomePager presenter: $HOME_PAGER_PRESENTER")
    val onTabSelected = presenter.methods.singleOrNull {
        it.params.size == 4 && it.params[0] == HOME_PAGER_TAB_UI_MODEL && it.returnType == "V"
    } ?: throw PatchException("Expected unique tab selection method (TabUiModel, ...)V in $HOME_PAGER_PRESENTER")
    val buildTabs = presenter.methods.singleOrNull {
        it.params == listOf("Ljava/util/List;") && it.returnType == "Ljava/util/ArrayList;"
    } ?: throw PatchException("Expected unique tab list builder (List)ArrayList in $HOME_PAGER_PRESENTER")

    val screen = byType[HOME_PAGER_SCREEN]
        ?: throw PatchException("Missing HomePagerScreen: $HOME_PAGER_SCREEN")
    val selectTabById = screen.methods.singleOrNull {
        it.params == listOf("Ljava/lang/String;") && it.returnType == "V" && it.usesString("home")
    } ?: throw PatchException("Expected unique select-tab (String)V using \"home\" in $HOME_PAGER_SCREEN")

    return RestoreRAllTargets(isTabShown, canBeLandingTab, tabUiModelInit, onTabSelected, buildTabs, selectTabById)
}

internal const val BASE_SCREEN = "Lcom/reddit/screen/BaseScreen;"

/**
 * HomePagerScreen's onAttach(View) (U3 in 2649050, b4 in 2650001). BaseScreen's own onAttach is the (View)V method
 * that traces "onAttach"; HomePagerScreen overrides it under the same name.
 */
internal fun resolveHomePagerOnAttach(classes: Collection<ClassDef>): Method {
    val view = listOf("Landroid/view/View;")
    val baseOnAttach = classes.singleMethod("BaseScreen onAttach(View)") { cls, m ->
        cls.type == BASE_SCREEN && m.params == view && m.returnType == "V" && m.usesString("onAttach")
    }
    return classes.singleMethod("HomePagerScreen onAttach(View)") { cls, m ->
        cls.type == HOME_PAGER_SCREEN && m.name == baseOnAttach.name && m.params == view && m.returnType == "V"
    }
}

@Suppress("unused")
val restoreRAllPatch = patch(
    name = "Add/restore r/all feed",
    description = "Brings back a real r/all: a RIF-style feed with per-account sign-in, voting, comments, images, GIFs, " +
        "videos, user profiles and Incognito support, opened from the Popular tab (or its own tab).",
    default = true,
) {
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    // r/all sign-in uses rifpatch's login method; these mirror rifpatch's "Spoof client" options.
    val clientIdOption = stringOption(
        key = "rall-client-id",
        default = null,
        title = "r/all OAuth client ID",
        description = "Reddit installed-app client ID used to sign in for r/all. Leave empty to use the " +
            "RedReader 1.27 default (same as rifpatch). Can also be overridden in the r/all setup panel.",
        required = false,
        validator = { it.isNullOrBlank() || R_ALL_CLIENT_ID_REGEX.matches(it.trim()) },
    )
    val redirectUriOption = stringOption(
        key = "rall-redirect-uri",
        default = null,
        title = "r/all OAuth redirect URI",
        description = "Redirect URI registered for the client ID above. Leave empty for the RedReader 1.27 default.",
        required = false,
        validator = { it.isNullOrBlank() || (it.contains("://") && !it.contains('\n') && !it.contains('\r')) },
    )
    val userAgentOption = stringOption(
        key = "rall-user-agent",
        default = null,
        title = "r/all API user agent",
        description = "User agent sent to Reddit's OAuth API for r/all. Leave empty for the RedReader 1.27 default.",
        required = false,
        validator = { it.isNullOrBlank() || it.all { c -> c.code in 0x20..0x7e } },
    )

    execute {
        val oauthClass = mutableClassDefBy(R_ALL_OAUTH)
        for ((methodName, option) in listOf(
            "getDefaultClientId" to clientIdOption,
            "getDefaultRedirectUri" to redirectUriOption,
            "getDefaultUserAgent" to userAgentOption,
        )) {
            val value = option.value?.trim()?.takeIf { it.isNotEmpty() } ?: continue
            val method = oauthClass.methods.firstOrNull {
                it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
            } ?: throw PatchException("Could not find $methodName() in $R_ALL_OAUTH")
            method.addInstructions(
                0,
                """
                    const-string v0, "${smaliString(value)}"
                    return-object v0
                """.trimIndent(),
            )
        }

        val variantClass = mutableClassDefBy(POPULAR_HOME_TAB_VARIANT)
        for (methodName in listOf("isTabShown", "canBeLandingTab")) {
            val method = variantClass.methods.firstOrNull {
                it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "Z"
            } ?: throw PatchException("Could not find $methodName()Z in $POPULAR_HOME_TAB_VARIANT")
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        }

        val uiModelClass = mutableClassDefBy(HOME_PAGER_TAB_UI_MODEL)
        val initMethod = uiModelClass.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameterTypes.size == 5 &&
                it.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                it.parameterTypes[3].toString() == "Lcom/reddit/feedslegacy/switcher/homepager/model/HomePagerScreenTab;"
        } ?: throw PatchException("Could not find 5-arg constructor in $HOME_PAGER_TAB_UI_MODEL")

        initMethod.addInstructions(
            0,
            """
                invoke-static { p2, p4 }, $R_ALL_HELPER->resolveTabTitle(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                move-result-object p2
            """.trimIndent(),
        )

        // Route selection of the r/all tab to Reddit's internal deep-link handler for https://www.reddit.com/r/all.
        val targets = resolveRestoreRAllTargets(allClasses())
        val onTabSelected = mutable(targets.onTabSelected)

        // p0 is the presenter (its view is the HomePagerScreen); p1 is the previous tab (nullable);
        // p2 is the newly selected tab.
        onTabSelected.addInstructions(
            0,
            """
                invoke-static { p0, p1, p2 }, $R_ALL_HELPER->maybeOpenTrueRAll(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :continue_tab_select
                return-void
                :continue_tab_select
                nop
            """.trimIndent(),
        )

        // Optional separate r/all tab next to Popular: let the helper augment the tab UI model list built by
        // the presenter's (List<HomePagerScreenTab>): ArrayList<HomePagerScreenTabUiModel> builder.
        val buildTabs = targets.buildTabs
        var hookedCalls = 0
        fun callsBuildTabs(m: Method) = m.implementation?.instructions?.any { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == HOME_PAGER_PRESENTER && it.name == buildTabs.name &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
            } == true
        } == true
        val callerTypes = buildList {
            classDefForEach { cls ->
                if (cls.type.startsWith("Lcom/reddit/feedslegacy/switcher/impl/homepager/") &&
                    cls.methods.any(::callsBuildTabs)
                ) add(cls.type)
            }
        }
        val callers = callerTypes.flatMap { type -> mutableClassDefBy(type).methods.filter(::callsBuildTabs) }
        for (caller in callers) {
            val impl = caller.implementation ?: continue
            val sites = impl.instructions.withIndex().filter { (_, insn) ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == HOME_PAGER_PRESENTER && it.name == buildTabs.name &&
                            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
                    } == true
            }.map { it.index }
            for (callIndex in sites.asReversed()) {
                val next = caller.instructions.elementAt(callIndex + 1)
                if (next.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                val register = (next as OneRegisterInstruction).registerA
                caller.addInstructions(
                    callIndex + 2,
                    "invoke-static/range { v$register .. v$register }, $R_ALL_HELPER->augmentTabs(Ljava/lang/Object;)V",
                )
                hookedCalls++
            }
        }
        if (hookedCalls == 0) throw PatchException("Could not find callers of tab list builder in $HOME_PAGER_PRESENTER")

        // The extension switches Home tabs through HomePagerScreen's select-tab-by-id method by reflection.
        setExtensionString(R_ALL_HELPER, "selectTabMethodName", targets.selectTabById.name)

        // Reopen r/all when Home re-attaches after closing a post that was opened from r/all.
        val onAttach = mutable(resolveHomePagerOnAttach(allClasses()))
        onAttach.addInstructions(
            0,
            """
                invoke-static { p0 }, $R_ALL_HELPER->onHomePagerAttached(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")

            val activities = manifest.getElementsByTagName("activity")
            var alreadyRegistered = false
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == R_ALL_ACTIVITY_NAME) {
                    alreadyRegistered = true
                    break
                }
            }
            if (!alreadyRegistered) {
                val activity = manifest.createElement("activity")
                activity.setAttribute("android:name", R_ALL_ACTIVITY_NAME)
                activity.setAttribute("android:label", "r/all")
                // Launched only via explicit intents; the OAuth redirect is intercepted inside the login WebView.
                activity.setAttribute("android:exported", "false")
                // Standard launch mode + REORDER_TO_FRONT: never clears Reddit's MainActivity from the task.
                activity.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                activity.setAttribute("android:configChanges", "orientation|screenSize|screenLayout|keyboardHidden")
                application.appendChild(activity)
            }
        }
    }
}
