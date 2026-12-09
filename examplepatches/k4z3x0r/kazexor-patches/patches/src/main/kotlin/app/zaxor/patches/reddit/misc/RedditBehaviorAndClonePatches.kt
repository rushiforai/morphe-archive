// patches/src/main/kotlin/app/zaxor/patches/reddit/misc/RedditBehaviorAndClonePatches.kt
// Kotlin / Morphe Patcher 2.7 / Home Redirect, Auto-Refresh, Guest Mode, Display Comfort & Side-by-Side Clone for Reddit X0R
// Portions derived from jkennethcarino/adobo & Santodan/santodan-patches (GPL-3.0).

package app.zaxor.patches.reddit.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.reddit.settings.redditSettingsMenuPatch
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_BEHAVIOR
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_SYSTEM
import app.zaxor.patches.reddit.shared.RedditConstants.COMPATIBILITY_REDDIT
import app.zaxor.patches.reddit.shared.RedditConstants.HOOKS_CLASS
import app.zaxor.patches.reddit.shared.RedditFeatureId
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnBool
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnVoid
import app.zaxor.patches.reddit.shared.markRedditFeatureApplied
import app.zaxor.patches.reddit.shared.redditLocalRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

private val VALID_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val redditClonePackageOption = stringOption(
    key = "clonePackageName",
    default = "",
    title = "Clone package name (blank = com.reddit.frontpage.x0r)",
    description = "Target package ID for side-by-side install alongside stock Reddit.",
    required = false,
)

private val redditCustomAppNameOption = stringOption(
    key = "customAppName",
    default = "Reddit X0R",
    title = "Custom app name",
    description = "Launcher display name for the cloned Reddit X0R installation.",
    required = false,
)

// 1. Disable Home Screen Redirect
@Suppress("unused")
val redditDisableHomeRedirectPatch = patch(
    name = "Disable home screen redirect",
    description = "Live-toggleable block on automatic redirects back to the Home screen after returning from background (GPL-3.0 credit: jkennethcarino/adobo).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_BEHAVIOR)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_HOME_REDIRECT)
        val resumeAction = Fingerprint(
            returnType = "V",
            parameters = listOf("L"),
            filters = listOf(
                fieldAccess(definingClass = "Lcom/reddit/screen/AppResumeAction;", name = "REDIRECT_TO_HOME"),
                literal(0x10008000),
            ),
        ).methodOrNull
        if (resumeAction != null && hookRedditEarlyReturnVoid(resumeAction, "isDisableHomeRedirectActive")) {
            return@execute
        }

        val onResumeFp = Fingerprint(
            returnType = "V",
            name = "onResume",
            filters = listOf(
                methodCall(name = "onResume", location = InstructionLocation.MatchFirst()),
                fieldAccess(definingClass = "Lcom/reddit/screen/AppResumeAction;", name = "REDIRECT_TO_HOME"),
                literal(0x10008000),
            ),
        )
        val match = onResumeFp.matchOrNull() ?: throw PatchException("Reddit: AppResumeAction.REDIRECT_TO_HOME target not found.")
        val idx = match.instructionMatches.first().index + 1
        if (match.method.redditLocalRegisterCount() >= 1) {
            val orig = match.method.getInstruction(idx)
            match.method.addInstructionsWithLabels(
                idx,
                """
                    invoke-static {}, $HOOKS_CLASS->isDisableHomeRedirectActive()Z
                    move-result v0
                    if-eqz v0, :zaxor_resume_keep
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_resume_keep", orig),
            )
        }
    }
}

// 2. Disable Home Feed Auto-Refresh
@Suppress("unused")
val redditDisableAutoRefreshPatch = patch(
    name = "Disable home feed auto-refresh",
    description = "Stops automatic home feed resets after reading a post or returning to Reddit (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_BEHAVIOR)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_AUTO_REFRESH)
        val fp = Fingerprint(
            name = "invoke",
            filters = listOf(
                newInstance(type = "Lcom/reddit/feeds/ui/events/OnAutoRefreshFeed;"),
                methodCall(definingClass = "Lcom/reddit/feeds/ui/events/OnAutoRefreshFeed;", name = "<init>", location = MatchAfterImmediately()),
                methodCall(name = "onEvent", location = MatchAfterImmediately()),
            ),
        )
        val match = fp.matchOrNull() ?: throw PatchException("Reddit: OnAutoRefreshFeed dispatch not found.")
        match.instructionMatches.reversed().forEach { im ->
            match.method.removeInstruction(im.index)
        }
    }
}

// 3. Enable Guest Mode
@Suppress("unused")
val redditEnableGuestModePatch = patch(
    name = "Enable guest mode",
    description = "Live-toggleable guest browsing bypass allowing Reddit browsing without forced sign-in (GPL-3.0 credit: jkennethcarino/adobo, Santodan/santodan-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_BEHAVIOR)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.ENABLE_GUEST_MODE)
        val prefsFp = Fingerprint(
            name = "<init>",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
            returnType = "V",
            parameters = listOf("L"),
            filters = listOf(
                anyInstruction(
                    string("com.reddit.frontpage.autologin_budget_exceeded"),
                    string("com.reddit.frontpage.seen_introduction"),
                ),
                methodCall(definingClass = "Lcom/reddit/preferences/"),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
                opcode(Opcode.IPUT_OBJECT, MatchAfterImmediately()),
                opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
            ),
        )
        val m = Fingerprint(
            classFingerprint = prefsFp,
            returnType = "Z",
            filters = listOf(
                checkCast("Ljava/lang/Boolean;"),
                methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue", returnType = "Z"),
            ),
        ).methodOrNull ?: throw PatchException("Reddit: Guest mode IsIntroductionSeen target not found.")
        if (!hookRedditEarlyReturnBool(m, "isEnableGuestModeActive", true)) {
            throw PatchException("Reddit: IsIntroductionSeen lacks local register.")
        }
    }
}

// 4. OLED Comfort Dimmer, Keep Screen Awake & 120Hz+ Refresh Rate
@Suppress("unused")
val redditDisplayComfortPatch = patch(
    name = "OLED comfort dimmer, Keep awake & 120Hz+",
    description = "Adds a live-adjustable warm OLED eye-comfort tint dimmer (0–65%), Keep Screen Awake while reading, and automatic highest display refresh rate selection.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_SYSTEM)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.DISPLAY_COMFORT)
    }
}

// 5. Clone Package & Custom App Name (Side-by-Side Install)
@Suppress("unused")
val redditClonePackagePatch = patch(
    name = "Clone package & custom app name",
    description = "Rewrites package name, custom permissions, FileProvider/ContentProvider authorities, and launcher label so Reddit X0R installs side-by-side alongside stock Reddit.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_SYSTEM)
    dependsOn(redditSettingsMenuPatch)
    redditClonePackageOption()
    redditCustomAppNameOption()

    execute {
        markRedditFeatureApplied(RedditFeatureId.CLONE_PACKAGE_BRANDING)
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val origPkg = root.getAttribute("package").trim()
            if (origPkg.isEmpty()) throw PatchException("Reddit: AndroidManifest.xml missing package attribute.")

            val requested = redditClonePackageOption.value?.trim().orEmpty()
            val newPkg = if (requested.isNotEmpty()) requested else "$origPkg.x0r"
            if (!VALID_PKG_REGEX.matches(newPkg)) {
                throw PatchException("Reddit: Invalid clone package name '$newPkg'.")
            }

            if (newPkg != origPkg) {
                root.setAttribute("package", newPkg)
                for (attr in listOf("android:isolatedSplits", "android:requiredSplitTypes", "android:splitTypes", "android:isSplitRequired")) {
                    root.removeAttribute(attr)
                }
                for (tag in listOf("permission", "uses-permission", "uses-permission-sdk-23")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm.startsWith("$origPkg.")) {
                            el.setAttribute("android:name", newPkg + nm.removePrefix(origPkg))
                        }
                    }
                }
                val providers = manifest.getElementsByTagName("provider")
                for (i in 0 until providers.length) {
                    val prov = providers.item(i) as? Element ?: continue
                    val auth = prov.getAttribute("android:authorities")
                    if (auth.contains(origPkg)) {
                        prov.setAttribute("android:authorities", auth.replace(origPkg, newPkg))
                    }
                    for (pAttr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                        val pv = prov.getAttribute(pAttr)
                        if (pv.startsWith("$origPkg.")) {
                            prov.setAttribute(pAttr, newPkg + pv.removePrefix(origPkg))
                        }
                    }
                }
                for (tag in listOf("activity", "activity-alias", "service", "receiver")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm.startsWith(".")) el.setAttribute("android:name", origPkg + nm)
                        val ta = el.getAttribute("android:targetActivity")
                        if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                        val perm = el.getAttribute("android:permission")
                        if (perm.startsWith("$origPkg.")) el.setAttribute("android:permission", newPkg + perm.removePrefix(origPkg))
                    }
                }
                for (tag in listOf("category", "action")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm == origPkg) el.setAttribute("android:name", newPkg)
                        else if (nm.startsWith("$origPkg.")) el.setAttribute("android:name", newPkg + nm.removePrefix(origPkg))
                    }
                }
            }

            val label = redditCustomAppNameOption.value?.trim().orEmpty()
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null && label.isNotEmpty()) {
                app.setAttribute("android:label", label)
            }
        }
    }
}
