package app.pcx.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.Opcode

/** OkHttpClient(Builder) (R8 name Yu.H); its first instructions are the Kotlin null check of the builder. */
internal object OkHttpClientInitFingerprint : Fingerprint(
    definingClass = "LYu/H;", name = "<init>", parameters = listOf("LYu/G;"),
)

@Suppress("unused")
val catalogueCachePatch = bytecodePatch(
    name = "Catalogue cache",
    description = "Product pages, searches, category pages and the home page seen in the last 5 minutes open from memory (refreshed in the " +
        "background after 30 seconds). Only these read-only catalogue requests are kept; cart, checkout, account and order requests never are.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    extendWith("extensions/pcxcache.mpe")

    execute {
        val m = OkHttpClientInitFingerprint.method
        val first = m.instructionList().firstOrNull() ?: throw PatchException("OkHttpClient(Builder) has no code")
        if (first.opcode != Opcode.CONST_STRING) throw PatchException("OkHttpClient(Builder): unexpected first instruction ${first.opcode}")
        // p1 = the builder; the cache is appended to its application interceptors before the client copies the list
        m.addInstructions(0, "invoke-static { p1 }, Lapp/pcx/ext/PcxCache;->attach(Ljava/lang/Object;)V")
    }
}
