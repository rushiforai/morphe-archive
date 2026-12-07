package io.github.liongalahad.stremio.patches.identity

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.liongalahad.stremio.patches.shared.Constants.STREMIO_COMPATIBILITY

private const val ORIGINAL_MEDIA_AUTHORITY = "${SideBySideManifest.ORIGINAL_PACKAGE}.content"
private const val MORPHE_MEDIA_AUTHORITY = "${SideBySideManifest.MORPHE_PACKAGE}.content"

private object MediaContentProviderInitializer : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == "Lcom/stremio/tv/providers/MediaContentProvider;" && method.name == "<clinit>"
    }
)

private val mediaContentProviderPatch = bytecodePatch {
    compatibleWith(STREMIO_COMPATIBILITY)

    execute {
        MediaContentProviderInitializer.matchAll(1..1)
        MediaContentProviderInitializer.method.apply {
            val (index, instruction) = implementation!!.instructions.withIndex().single { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? StringReference
                reference?.string == ORIGINAL_MEDIA_AUTHORITY &&
                    instruction.opcode in listOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)
            }
            val register = (instruction as OneRegisterInstruction).registerA
            replaceInstruction(index, "const-string/jumbo v$register, \"$MORPHE_MEDIA_AUTHORITY\"")
        }
    }
}

@Suppress("unused")
val sideBySideInstallationPatch = resourcePatch(
    name = "Stremio side-by-side installation",
    description = "Installs the patched app separately as Stremio Morphe instead of replacing official Stremio.",
    default = true
) {
    compatibleWith(STREMIO_COMPATIBILITY)
    dependsOn(mediaContentProviderPatch)

    finalize {
        document("AndroidManifest.xml").use(SideBySideManifest::transform)
        document("res/xml/searchable.xml").use { document ->
            val searchable = document.documentElement
            val attribute = "android:searchSuggestAuthority"
            check(searchable.tagName == "searchable" && searchable.getAttribute(attribute) == ORIGINAL_MEDIA_AUTHORITY) {
                "Unexpected Stremio search suggestion authority"
            }
            searchable.setAttribute(attribute, MORPHE_MEDIA_AUTHORITY)
        }
    }
}
