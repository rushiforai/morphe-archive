package app.spotifybyd.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Spotify's player (SpotifyMediaBrowserService) answers only apps on its own list, checked by package name and
// signing certificate, each with the setup Spotify keeps for it (Waze, the Google app, Android Auto, ...).
// A patch lets one of our apps in as an app on that list: onGetRoot first passes the calling package through the
// extension's callerName(package, uid), which renames our app (checked by the calling app's user id) to the listed
// one, and the caller check onGetRoot calls first accepts it through the extension's trusted(uid, package).
// Used by "Assistant autoplay" and "Live card: Now playing support" (from the Maps patches, where they were until
// 1.2.9). Spotify's onGetRoot is OnGetRootFingerprint.
// Spotify 8.9 has no such caller check of its own in that class: onGetRoot asks another class about the caller
// (Context, caller) and keeps the answer, which the extension's trustedCaller(package, uid) can turn into a yes.

/** Spotify's onGetRoot (package, user id, hints): it ignores callers its check doesn't trust. */
internal object OnGetRootFingerprint : Fingerprint(
    filters = listOf(
        // 9.2 has "MBS: " before it, 8.9 doesn't.
        string("onGetRoot: IGNORING request from untrusted package %s", StringComparisonType.ENDS_WITH),
    ),
)

/**
 * Lets Spotify see [packages] (Android 11+ package visibility; Spotify's manifest lists only a few apps). The checks
 * above look up the calling app by its user id, which finds nothing for an app Spotify can't see.
 */
internal fun spotifySees(vararg packages: String) = resourceXml("AndroidManifest.xml").use { manifest ->
    val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
    for (p in packages) {
        if (queries.children("package").none { it.attribute("android:name") == p }) {
            queries.appendChild("package") { setAttribute("android:name", p) }
        }
    }
}

/**
 * Lets the app [extensionClass] recognizes connect to Spotify's player: its callerName(String, int) String at the
 * start of onGetRoot, its trusted(int, String) boolean at the start of the caller check (9.2), or its
 * trustedCaller(String, int) boolean after the check said no (8.9). [patchName] for errors.
 */
internal fun allowSpotifyCaller(root: MutableMethod, extensionClass: String, patchName: String) {
    if (root.parameterTypes.size < 2 || root.parameterTypes[0].toString() != "Ljava/lang/String;" ||
        root.parameterTypes[1].toString() != "I" || AccessFlags.STATIC.isSet(root.accessFlags)
    ) {
        throw PatchException("$patchName: unexpected Spotify onGetRoot $root")
    }
    fun isCheck(ref: MethodReference) = ref.definingClass == root.definingClass && ref.returnType == "Z" &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;")
    val check = root.instructions.firstNotNullOfOrNull { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref?.takeIf { ins.opcode == Opcode.INVOKE_VIRTUAL && isCheck(it) }
    }
    if (check == null) {
        trustAfterCheck(root, extensionClass, patchName)
    } else {
        mutableClassDefBy(check.definingClass).methods.single { it.name == check.name && isCheck(it) }.apply {
            addInstructionsAtControlFlowLabel(
                0,
                """
                    invoke-static { p1, p2 }, $extensionClass->trusted(ILjava/lang/String;)Z
                    move-result t0
                    if-eqz t0, :check
                    return t0
                """,
                ExternalLabel("check", getInstruction(0)),
            )
        }
    }
    root.addInstructions(
        0,
        """
            invoke-static/range { p1 .. p2 }, $extensionClass->callerName(Ljava/lang/String;I)Ljava/lang/String;
            move-result-object p1
        """,
    )
}

/** Spotify 8.9: onGetRoot's own call of the caller check, (Context, caller) boolean, is followed by ours. */
private fun trustAfterCheck(root: MutableMethod, extensionClass: String, patchName: String) {
    val code = root.instructions.toList()
    val call = code.indexOfFirst { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_INTERFACE) && ref != null &&
            ref.returnType == "Z" && ref.parameterTypes.size == 2 &&
            ref.parameterTypes[0].toString() == "Landroid/content/Context;"
    }
    val result = code.getOrNull(call + 1)
    if (call < 0 || result?.opcode != Opcode.MOVE_RESULT) {
        throw PatchException("$patchName: no caller check in Spotify's $root")
    }
    val answer = (result as OneRegisterInstruction).registerA
    root.addInstructions(
        call + 2,
        """
            if-nez v$answer, :known
            invoke-static/range { p1 .. p2 }, $extensionClass->trustedCaller(Ljava/lang/String;I)Z
            move-result v$answer
        """,
        ExternalLabel("known", root.getInstruction(call + 2)),
    )
}

private const val COMMAND_CALLER = "Lapp/spotifybyd/extension/SpotifyCommandCaller;"
private const val REMOTE_USER_INFO = "Landroidx/media3/session/legacy/MediaSessionManager\$RemoteUserInfo;"

/**
 * Spotify's "package of this controller", used for every command its player gets (play from search, play, pause, ...):
 * the media notification (as Bluetooth or System UI), else the controller's RemoteUserInfo.getPackageName().
 */
internal object CommandCallerFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string("androidx.media3.session.MediaNotificationManager"),
        string("com.android.bluetooth"),
        string("com.android.systemui"),
    ),
)

/**
 * Spotify sends each command to the session it made for the connected app, found by that app's package name. The
 * apps let in by [allowSpotifyCaller] connect under another name, so without this Spotify finds no session for their
 * commands and drops them without a word (the assistant could connect and search, but nothing played). Their
 * commands go under the name they connected with: SpotifyCommandCaller.packageName(RemoteUserInfo) replaces that
 * getPackageName() call. Shared by "Assistant autoplay" and "Live card: Now playing support"; done once.
 */
internal fun renameSpotifyCommandCaller(patchName: String) {
    renameLegacyCommandCaller(patchName)
    // Spotify 8.9 has the older player session only.
    val method = CommandCallerFingerprint.methodOrNull ?: return
    fun MethodReference.isOurs() = definingClass == COMMAND_CALLER && name == "packageName"
    val all = method.instructions.toList()
    if (all.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.isOurs() == true }) return
    val index = all.indexOfLast { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == REMOTE_USER_INFO && ref.name == "getPackageName"
    }
    if (index < 0) throw PatchException("$patchName: no controller package call in Spotify's $method")
    val info = (all[index] as FiveRegisterInstruction).registerC
    method.replaceInstruction(
        index,
        "invoke-static { v$info }, $COMMAND_CALLER->packageName(Ljava/lang/Object;)Ljava/lang/String;",
    )
}

/**
 * The package of the controller sending a command to Spotify's older player session (SpotifyMediaBrowserService's,
 * which the apps connecting to the MediaBrowserService, like the assistant, talk to): it checks the controller info
 * and its package name for null.
 */
internal object LegacyCommandCallerFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string("Controller Info is Null"),
        string("Calling package name is Null"),
    ),
)

/**
 * The same as [renameSpotifyCommandCaller], for that older session: right after it reads the controller's package
 * name, SpotifyCommandCaller.legacyPackageName(name) gives the name the app connected with.
 */
private fun renameLegacyCommandCaller(patchName: String) {
    val method = LegacyCommandCallerFingerprint.method
    val all = method.instructions.toList()
    if (all.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
            r.definingClass == COMMAND_CALLER && r.name == "legacyPackageName"
        } == true }) return
    val call = all.indexOfFirst { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_VIRTUAL && ref?.returnType == "Ljava/lang/String;" && ref.parameterTypes.isEmpty()
    }
    if (call < 0) {
        // Spotify 8.9 reads the name from a field, and returns it at one place.
        val end = all.indices.singleOrNull { all[it].opcode == Opcode.RETURN_OBJECT }
            ?: throw PatchException("$patchName: no controller package read in Spotify's $method")
        val name = (all[end] as OneRegisterInstruction).registerA
        method.addInstructionsAtControlFlowLabel(
            end,
            """
                invoke-static { v$name }, $COMMAND_CALLER->legacyPackageName(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$name
            """,
        )
        return
    }
    val result = all.getOrNull(call + 1)
    if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("$patchName: no controller package read in Spotify's $method")
    }
    val register = (result as OneRegisterInstruction).registerA
    method.addInstructions(
        call + 2,
        """
            invoke-static { v$register }, $COMMAND_CALLER->legacyPackageName(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$register
        """,
    )
}
