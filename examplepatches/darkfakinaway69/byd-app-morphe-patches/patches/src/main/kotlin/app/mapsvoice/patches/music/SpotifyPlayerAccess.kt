package app.mapsvoice.patches.music

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Spotify's player (SpotifyMediaBrowserService) answers only apps on its own list, checked by package name and
// signing certificate, each with the setup Spotify keeps for it (Google Maps, the Google app, Android Auto, ...).
// A patch lets one of our apps in as an app on that list: onGetRoot first passes the calling package through the
// extension's callerName(package, uid), which renames our app (checked by the calling app's user id) to the listed
// one, and the caller check onGetRoot calls first accepts it through the extension's trusted(uid, package).

/**
 * Spotify as modified for BYD head units by BYD Multi Patcher (https://github.com/AR-D-R/BYD-Multi-Patcher,
 * "musia-cluster"): its own package, com.spotify.musia, signed with BYD Multi Patcher's key. Patched as the .apkm it
 * saves. 9.1.82 checks callers like 9.2.8; 8.9.76 checks them inside onGetRoot (see [allowSpotifyCaller]).
 */
internal val COMPATIBILITY_SPOTIFY_BYD = Compatibility(
    name = "Spotify (BYD Multi Patcher)",
    packageName = "com.spotify.musia",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x1DB954,
    signatures = setOf("c1df0e8b7f4a5ef2e3df8c11376f783971a6ce831e99de0cc6290d8252b998ee"),
    targets = listOf(
        AppTarget(version = "9.1.82.2161", minSdk = 26),
        AppTarget(version = "8.9.76.538", minSdk = 21),
    ),
)

/**
 * The same Spotify, 9.1.82 only: for the patches that change its manifest. BYD Multi Patcher renamed 8.9.76 in its
 * manifest only (its resources still say com.spotify.music), and Morphe can't rebuild resources like that.
 */
internal val COMPATIBILITY_SPOTIFY_BYD_9 = Compatibility(
    name = "Spotify (BYD Multi Patcher)",
    packageName = "com.spotify.musia",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x1DB954,
    signatures = setOf("c1df0e8b7f4a5ef2e3df8c11376f783971a6ce831e99de0cc6290d8252b998ee"),
    targets = listOf(AppTarget(version = "9.1.82.2161", minSdk = 26)),
)

/** Spotify's onGetRoot (package, user id, ...): it ignores callers its check doesn't trust. */
internal object SpotifyOnGetRootFingerprint : Fingerprint(
    filters = listOf(
        string("MBS: onGetRoot: IGNORING request from untrusted package %s"),
    ),
)

/** The same in Spotify 8.9 (SpotifyMediaBrowserService's own onGetRoot, its log line without "MBS: "). */
internal object SpotifyOldOnGetRootFingerprint : Fingerprint(
    filters = listOf(
        string("onGetRoot: IGNORING request from untrusted package %s"),
    ),
)

/**
 * BYD Multi Patcher's Spotify 8.9 (renamed com.spotify.musia in its manifest only; its resources still say
 * com.spotify.music): Morphe can't rebuild its resources, so the patches leave its manifest alone. Known by its older
 * onGetRoot.
 */
internal fun spotifyResourcesMismatch() = SpotifyOnGetRootFingerprint.methodOrNull == null &&
    SpotifyOldOnGetRootFingerprint.methodOrNull != null

/** onGetRoot in either Spotify, or null (not Spotify). */
internal val spotifyOnGetRoot: MutableMethod?
    get() = SpotifyOnGetRootFingerprint.methodOrNull ?: SpotifyOldOnGetRootFingerprint.methodOrNull

/**
 * Lets the app [extensionClass] recognizes connect to Spotify's player: its callerName(String, int) String at the
 * start of onGetRoot, its trusted(int, String) boolean at the start of the caller check. [patchName] for errors.
 */
/**
 * Lets Spotify see [packages] (Android 11+ package visibility; Spotify's manifest only lists Google Maps). The checks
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
        allowSpotifyCallerOld(root, extensionClass, patchName)
        return
    }

    root.addInstructions(
        0,
        """
            invoke-static { p1, p2 }, $extensionClass->callerName(Ljava/lang/String;I)Ljava/lang/String;
            move-result-object p1
        """,
    )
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

/**
 * Spotify 8.9: onGetRoot checks the caller itself: the name on its list, then the caller's identity (package, user
 * id; a small class it builds with new X(package, uid, service name)) by its signing certificate, in a
 * (Context, X) boolean method. The identity check accepts our app first, through trusted(uid, package).
 */
private fun allowSpotifyCallerOld(root: MutableMethod, extensionClass: String, patchName: String) {
    val code = root.instructions.toList()
    // The identity class: built with (String, int, String) just before the check.
    val identity = code.firstNotNullOfOrNull { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref?.takeIf {
            ins.opcode == Opcode.INVOKE_DIRECT && it.name == "<init>" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I", "Ljava/lang/String;")
        }?.definingClass
    } ?: throw PatchException("$patchName: no caller identity in Spotify's $root")
    val check = code.firstNotNullOfOrNull { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref?.takeIf {
            ins.opcode == Opcode.INVOKE_VIRTUAL && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", identity)
        }
    } ?: throw PatchException("$patchName: no caller check in Spotify's $root")
    val fields = mutableClassDefBy(identity).fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val packageField = fields.singleOrNull { it.type == "Ljava/lang/String;" && it.name == "a" }
        ?: fields.firstOrNull { it.type == "Ljava/lang/String;" }
        ?: throw PatchException("$patchName: no package in Spotify's $identity")
    val uidField = fields.singleOrNull { it.type == "I" }
        ?: throw PatchException("$patchName: no user id in Spotify's $identity")

    root.addInstructions(
        0,
        """
            invoke-static { p1, p2 }, $extensionClass->callerName(Ljava/lang/String;I)Ljava/lang/String;
            move-result-object p1
        """,
    )
    mutableClassDefBy(check.definingClass).methods.single {
        it.name == check.name && it.returnType == "Z" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", identity)
    }.apply {
        if (implementation!!.registerCount - 3 < 2) throw PatchException("$patchName: no room in Spotify's $this")
        addInstructionsAtControlFlowLabel(
            0,
            """
                iget v0, p2, $identity->${uidField.name}:I
                iget-object v1, p2, $identity->${packageField.name}:Ljava/lang/String;
                invoke-static { v0, v1 }, $extensionClass->trusted(ILjava/lang/String;)Z
                move-result v0
                if-eqz v0, :check
                return v0
            """,
            ExternalLabel("check", getInstruction(0)),
        )
    }
}
