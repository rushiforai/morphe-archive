package app.variablenine.patches.archive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil
import java.util.logging.Logger

/** The same last sentence for all three: where what a patch does can be switched off (SettingsHook.kt). */
private const val SWITCHES =
    " Its parts can be switched off in the Morphe settings inside Reddit, which are there if " +
        "an official Morphe patch for Reddit is applied as well."

private const val DESCRIPTION =
    "Fills the Posts and Comments tabs of a profile from the Arctic Shift archive: what the " +
        "person keeps off their profile is shown, and so are removed and deleted posts and " +
        "comments, each marked with what happened to it as far as that can be known; a " +
        "profile that keeps things off it gets a sign behind its name. Every " +
        "profile you look at, except your own, is looked up at arctic-shift.photon-reddit.com, " +
        "a service not run by Reddit or by the authors of this patch: with every page of those " +
        "tabs it is sent the profile's name, and it sees your network address. Not selected by " +
        "default for that reason." + SWITCHES

private const val THREAD_DESCRIPTION =
    "Fills gaps on the page of a post from the Arctic Shift archive: a removed or deleted post " +
        "that Reddit still shows without its text gets the text back; a removed or deleted " +
        "comment gets its text and author back, after a reload also one that nobody answered and " +
        "that Reddit therefore lists no more; all are marked with what " +
        "happened to them; a post or comment by a deleted account gets the name the archive saw; an " +
        "edited post or comment shows the archive's earlier text below it; suspended accounts are marked. " +
        "The id of every post whose comments you open, and the ids of the posts and comments this " +
        "concerns, are sent to " +
        "arctic-shift.photon-reddit.com, a service not run by Reddit or by the authors of this " +
        "patch, which also sees your network address. A post or comments that wait for its answer " +
        "are shown up to three seconds later. Not selected by default for that reason." + SWITCHES

private const val SUBREDDIT_DESCRIPTION =
    "Fills gaps in a community's list of posts from the Arctic Shift archive, where the list is " +
        "sorted by New: removed and deleted posts stand where they stood, each marked with what " +
        "happened to it. Only posts of which Reddit itself says that they are gone are added. " +
        "The sort menu of a community gets an entry \"Removed\" that lists nothing but those. " +
        "For every page of such a list, the name of the community is sent to " +
        "arctic-shift.photon-reddit.com, a service not run by Reddit or by the authors of this " +
        "patch, which also sees your network address. A page waits up to three seconds for its " +
        "answer. Not selected by default for that reason." + SWITCHES

internal const val EXTENSION = "extensions/profilearchive.mpe"

/** The class of the extension in which each patch switches on its part. */
internal const val FEATURES = "Lapp/variablenine/archive/core/Features;"

private const val BUILDER = "Lokhttp3/OkHttpClient\$Builder;"
private const val HOOK_CLASS = "Lapp/variablenine/archive/net/ClientHook;"
private const val HOOK = "$HOOK_CLASS->onClientBuild($BUILDER)V"

private const val PROVIDER_CLASS = "app.variablenine.archive.ArchiveProvider"

/**
 * The provider authority is the app's package name plus this suffix.
 *
 * It is derived from the package rather than fixed because other patches rename
 * packages (Clone app renames anything) and rewrite the authorities that start with the
 * old name. An authority built this way follows along whichever patch runs first, so two
 * differently named copies of one app never end up claiming the same authority, which
 * Android would refuse to install.
 */
internal const val AUTHORITY_SUFFIX = ".profilearchive"

// These patches change code of the app, in two places.
//
// One instruction is added to OkHttp's client builder. OkHttp keeps its class and method
// names inside Reddit, so that place is found by name. What can change is OkHttp itself,
// and the way the app reads the answers these patches write into. Both are checked while
// patching (OkHttpCheck.kt, RowCheck.kt).
//
// And the object that keeps the account's settings is made to report to the extension
// when it is made, so that the extension can ask it whether mature content is shown.
// Its class has a different name in every version of Reddit and is found by what one of
// its methods does (ViewerHook.kt). That is the one thing here that is matched by shape.
//
// All of it is looked at before anything is changed, so that an app that would crash,
// show errors or show somebody what they are not to see is never produced. Until the
// last check has passed, the app's classes are only read.
//
// A third change is not to the app but to another bundle's code in it: where the official
// Morphe patches have put their settings screen, these patches add their switches to it
// (SettingsHook.kt). That is done last and nothing depends on it.
//
// The patches share one extension and the two places above. Each does all of it by
// itself, so that any one of them can be chosen alone, and each leaves alone what
// another has done already. What differs is the part of the extension a patch switches
// on at the end, and the answers it checks the app's reading of.

/**
 * Declares a provider in the app's manifest, for no other reason than that Android hands
 * it the app's context at start-up. Without a context no message can be shown on screen
 * and no switch can be read. A provider that is declared already is left alone.
 */
internal fun declareProvider() {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val root = manifest.root
        val packageName = root.attribute("package")?.takeIf { it.isNotBlank() }
            ?: throw PatchException("The app manifest declares no package name")
        val application = root.children("application").firstOrNull()
            ?: throw PatchException("The app manifest has no <application> element")
        if (application.children("provider").none { it.attribute("android:name") == PROVIDER_CLASS }) {
            application.appendChild("provider") {
                setAttribute("android:name", PROVIDER_CLASS)
                setAttribute("android:authorities", packageName + AUTHORITY_SUFFIX)
                setAttribute("android:exported", "false")
            }
        }
    }
}

/**
 * @param part       the part of the extension the patch stands for, as Written.java names it
 * @param operations the names under which the app asks for what that part changes
 * @param loads      what those requests load, for the message of a refusal
 * @param switch     the method of Features.java that says whether the part is on
 * @param menu       whether the patch adds an entry to the app's sort menu (SortMenuHook.kt)
 */
private fun archivePatch(
    name: String,
    description: String,
    part: String,
    operations: List<String>,
    loads: String,
    switch: String,
    menu: Boolean = false,
) = patch(
    name = name,
    description = description,
    default = false,
) {
    compatibleWith(Compatibility(name = "Reddit", packageName = "com.reddit.frontpage"))

    extendWith(EXTENSION)

    execute {
        val builder = classDefByOrNull(BUILDER)
            ?: throw PatchException("This app does not contain the OkHttp network library under its own name")
        val build = builder.methods.firstOrNull { method ->
            method.name == "build" && method.parameterTypes.isEmpty() && method.returnType == "Lokhttp3/OkHttpClient;"
        } ?: throw PatchException("OkHttpClient.Builder has no build() method in this app")
        val code = build.implementation
            ?: throw PatchException("OkHttpClient.Builder.build() has no code in this app")

        // Before a single line is changed: does the app's OkHttp have everything the extension calls?
        val missing = missingFromTheApp()
        if (missing.isNotEmpty()) {
            throw PatchException(
                "The OkHttp inside this version of Reddit differs from the one this patch was written " +
                    "for, so the patch was not applied. It needs an update. Not found: " + missing.joinToString("; "),
            )
        }

        // And does the app read an answer the way this patch writes into it? (RowCheck.kt)
        val rows = checkRows(part, operations)
        if (rows.problems.isNotEmpty()) {
            throw PatchException(
                "This version of Reddit loads $loads differently from the versions " +
                    "this patch was written for, so the patch was not applied. It needs an update. In this " +
                    "app: " + rows.problems.joinToString("; "),
            )
        }

        // And can the app be asked whether it shows mature content? (ViewerHook.kt)
        val keeper = settingsKeeper()

        // And is the switch where it is looked for? It is the extension's own, so this is about the build.
        val isSwitch = { method: com.android.tools.smali.dexlib2.iface.Method ->
            method.name == switch && method.parameterTypes.isEmpty() && method.returnType == "Z"
        }
        val off = classDefByOrNull(FEATURES)?.methods?.firstOrNull(isSwitch)
            ?: throw PatchException("The extension of this patch has no switch named $switch")

        // And the sort menu, for the patch that adds to it. Nothing else depends on it: an
        // app without one that fits is patched without the entry.
        val sortMenu = if (menu) sortMenu() else null
        if (menu && sortMenu == null) {
            Logger.getLogger("Subreddit archive").warning(
                "The sort menu of this version of Reddit is not the one this patch was written for. " +
                    "The patch is applied without the entry \"Removed\" in that menu.",
            )
        }

        // From here on the app is changed.

        // Every client the app builds passes through here and gets the interceptor.
        // Applying the patch twice, or two of these patches, must not add the call twice.
        val first = (code.instructions.firstOrNull() as? ReferenceInstruction)?.reference
        val hooked = first is MethodReference && first.definingClass == HOOK_CLASS
        if (!hooked) {
            mutableClassDefBy(builder).methods.first { MethodUtil.methodSignaturesMatch(it, build) }
                .addInstruction(0, "invoke-static { p0 }, $HOOK")
        }

        // The keeper of the account's settings tells the extension where it is.
        keeper.report()

        declareProvider()

        // Last: the part this patch stands for is switched on. The method says yes from now on.
        val on = (off.implementation?.instructions?.firstOrNull() as? NarrowLiteralInstruction)?.narrowLiteral == 1
        if (!on) {
            mutableClassDefBy(FEATURES).methods.first(isSwitch).addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        sortMenu?.hook()
    }

    // When every patch has run, of whatever bundle: the settings screen of the official
    // Morphe patches is in the app by now if it ever will be (SettingsHook.kt). Nothing
    // depends on it: without it everything this patch does is on.
    finalize {
        when (addSwitchesToTheSettingsScreen()) {
            InSettings.UNKNOWN -> Logger.getLogger(name).warning(
                "The Morphe settings screen in this app is not built the way this patch was written " +
                    "for. The patch is applied without its switches on that screen: everything it does is on.",
            )
            InSettings.NO_SCREEN -> Logger.getLogger(name).info(
                "This app has no Morphe settings screen (none of the official Morphe patches for Reddit " +
                    "was applied with this one), so this patch has no switches: everything it does is on.",
            )
            else -> Unit
        }
    }
}

@Suppress("unused")
val profileArchivePatch = archivePatch(
    name = "Profile archive",
    description = DESCRIPTION,
    part = "profile",
    operations = listOf("SubmittedPostsFeedSdui", "SubmittedComments"),
    loads = "a profile's posts and comments",
    switch = "profilePatch",
)

@Suppress("unused")
val threadArchivePatch = archivePatch(
    name = "Thread archive",
    description = THREAD_DESCRIPTION,
    part = "thread",
    operations = listOf("PostComments", "GetCommentByIdWithChildren"),
    loads = "the comments of a post",
    switch = "threadPatch",
)

@Suppress("unused")
val subredditArchivePatch = archivePatch(
    name = "Subreddit archive",
    description = SUBREDDIT_DESCRIPTION,
    part = "community",
    operations = listOf("SubredditFeedSdui"),
    loads = "the posts of a community",
    switch = "communityPatch",
    menu = true,
)
