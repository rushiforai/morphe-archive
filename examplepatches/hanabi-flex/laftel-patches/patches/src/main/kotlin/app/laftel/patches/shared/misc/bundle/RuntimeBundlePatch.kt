package app.laftel.patches.shared.misc.bundle

import app.laftel.patches.misc.codepush.codePushPinPatch
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val EXTENSION_CLASS = "Lapp/laftel/extension/bundle/RuntimeBundle;"

/** Source URL the embedded bundle runs under. JS resolves bundled images relative to it. */
private const val EMBEDDED_SOURCE_URL = "assets://index.android.bundle"

private class RuntimeEdit(
    val group: String,
    val offset: Int,
    val original: ByteArray,
    val replacement: ByteArray,
    val params: String?,
)

/** Filled by dependent patches during execute, written into the extension in finalize. */
private val runtimeEdits = mutableListOf<RuntimeEdit>()

/**
 * Registers same-length Hermes bundle edits that the app applies at start-up, only while the
 * patch setting [group] is on (see RuntimeBundle and PatchSettings in the extension).
 *
 * Call from the execute block of a patch that depends on [runtimeBundlePatch]. Every pattern must
 * occur exactly once in the bundle; the offset is found here and stored in the APK.
 *
 * [params] is passed to the extension with every edit of this call. The extension may use it to
 * change the replacement bytes at start-up (for example the tab order); the default replacement
 * is the one given here.
 */
internal fun registerRuntimeBundleEdits(
    group: String,
    patterns: Collection<Pair<String, String>>,
    params: String? = null,
) {
    if (group.isEmpty() || group.contains('|') || group.contains('\n')) {
        throw PatchException("Invalid runtime bundle group: $group")
    }
    if (params != null && (params.isEmpty() || params.contains('|') || params.contains('\n'))) {
        throw PatchException("Invalid runtime bundle params for $group: $params")
    }
    val bundle = readHermesBundle()
    val offsets = requireUniquePatterns(bundle, patterns, "Runtime bundle group $group")
    patterns.forEachIndexed { index, (pattern, replacement) ->
        val edit = RuntimeEdit(group, offsets[index], hexBytes(pattern), hexBytes(replacement), params)
        val overlap = runtimeEdits.firstOrNull {
            edit.offset < it.offset + it.original.size && it.offset < edit.offset + edit.original.size
        }
        if (overlap != null) {
            throw PatchException("Runtime bundle edit of $group overlaps an edit of ${overlap.group}")
        }
        runtimeEdits.add(edit)
    }
}

/**
 * Internal patch: lets the app run a patched copy of the embedded JS bundle that it builds at
 * start-up, so bundle edits can be switched on and off without patching the APK again.
 *
 * `getJsBundleLoader()` first asks `RuntimeBundle.getPatchedBundlePath()`. With a path it returns
 * `JSBundleLoader.createFileLoader(path, "assets://index.android.bundle", true)`; with null the
 * original code runs and loads the embedded asset. The source URL stays the asset URL so bundled
 * images resolve exactly as before.
 *
 * Depends on [codePushPinPatch]: an OTA bundle would otherwise replace the embedded bundle that
 * the edits were computed for.
 */
internal val runtimeBundlePatch = patch {
    dependsOn(sharedExtensionPatch, codePushPinPatch)

    execute {
        // Dependents register their edits after this (dependencies execute first).
        runtimeEdits.clear()

        GetJsBundleLoaderFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->getPatchedBundlePath()Ljava/lang/String;
                move-result-object t0
                if-eqz t0, :embedded
                const-string t1, "$EMBEDDED_SOURCE_URL"
                const/4 t2, 0x1
                invoke-static { t0, t1, t2 }, Lcom/facebook/react/bridge/JSBundleLoader;->createFileLoader(Ljava/lang/String;Ljava/lang/String;Z)Lcom/facebook/react/bridge/JSBundleLoader;
                move-result-object t0
                return-object t0
                :embedded
                nop
            """,
        )
    }

    finalize {
        if (runtimeEdits.isEmpty()) return@finalize
        val spec = runtimeEdits.joinToString(SMALI_NEWLINE) {
            val line = "${it.group}|${it.offset}|${it.original.toHex()}|${it.replacement.toHex()}"
            if (it.params == null) line else "$line|${it.params}"
        }
        RuntimeBundleSpecStubFingerprint.method.returnEarly(spec)
    }
}
