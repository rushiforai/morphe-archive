package app.voidhack.patches.applemusic.shared

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchBuilder
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import java.io.File
import java.util.Properties
import java.util.WeakHashMap

// Both contexts share the same identity-based metadata object in Patcher 2.1.
// Weak keys also release aborted runs which never reach resource finalization.
internal object AppliedPatches {
    private val sessions = WeakHashMap<PackageMetadata, MutableSet<String>>()

    @Synchronized fun start(session: PackageMetadata) {
        sessions[session] = sortedSetOf()
    }

    @Synchronized fun record(session: PackageMetadata, name: String) {
        sessions.getValue(session).add(name)
    }

    @Synchronized fun write(session: PackageMetadata, destination: File) {
        try {
            val info = Properties()
            checkNotNull(javaClass.getResourceAsStream("/applemusic/settings/build-info.properties"))
                .bufferedReader().use { info.load(it) }
            val version = quote(info.getProperty("patchVersion"))
            val commit = quote(info.getProperty("gitCommit"))
            val names = sessions.getValue(session).joinToString(transform = ::quote)
            destination.parentFile.mkdirs()
            destination.writeText("""{"patchVersion":$version,"gitCommit":$commit,"appliedPatches":[$names]}""")
        } finally {
            sessions.remove(session)
        }
    }

    private fun quote(value: String) = buildString {
        append('"')
        for (c in value) when {
            c == '"' || c == '\\' -> append('\\').append(c)
            c < ' ' -> append("\\u").append(c.code.toString(16).padStart(4, '0'))
            else -> append(c)
        }
        append('"')
    }
}

// PatchBuilder.finalize replaces its previous block. Register a single block
// and let patches supply their existing finalizer through the finish callback.
internal fun appleMusicBytecodePatch(
    name: String,
    description: String,
    default: Boolean = true,
    configure: BytecodePatchBuilder.(finish: (BytecodePatchContext.() -> Unit) -> Unit) -> Unit,
) = bytecodePatch(name, description, default) {
    dependsOn(appleMusicSettingsPatch)
    var finish: BytecodePatchContext.() -> Unit = {}
    configure { finish = it }
    finalize {
        finish()
        AppliedPatches.record(packageMetadata, name)
    }
}

internal fun appleMusicResourcePatch(
    name: String,
    description: String,
    default: Boolean = true,
    configure: ResourcePatchBuilder.(finish: (ResourcePatchContext.() -> Unit) -> Unit) -> Unit,
) = resourcePatch(name, description, default) {
    dependsOn(appleMusicSettingsPatch)
    var finish: ResourcePatchContext.() -> Unit = {}
    configure { finish = it }
    finalize {
        finish()
        AppliedPatches.record(packageMetadata, name)
    }
}
