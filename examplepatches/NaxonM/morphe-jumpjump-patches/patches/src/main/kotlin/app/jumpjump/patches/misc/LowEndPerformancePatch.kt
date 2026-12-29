package app.jumpjump.patches.misc

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.recordFeature
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

private const val GO_SEQ_CLASS = "Lgo/Seq;"
private const val IMPELLER_META = "io.flutter.embedding.android.EnableImpeller"

@Suppress("unused")
val lowEndPerformancePatch = patch(
    name = "Low-RAM & performance tuning",
    description = "Optionally switch Flutter to Skia (EnableImpeller=false) for older GPUs. Go env options (GOGC/GOMEMLIMIT/GOMAXPROCS) are left blank by default because Android Go c-shared libgojni.so passes envv=NULL to runtime.goenvs_unix, so Os.setenv is ignored by the Go runtime.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    val goMemLimitOption = stringOption(
        key = "goMemLimit",
        default = "",
        title = "Go memory limit (GOMEMLIMIT, unverified/ineffective on c-shared)",
        description = "Sets GOMEMLIMIT via Os.setenv before loadLibrary. Confirmed ignored by Android Go 1.26 c-shared startup (envv=NULL); leave blank.",
        required = false,
    )

    val goGcOption = stringOption(
        key = "goGc",
        default = "",
        title = "Go GC target (GOGC, unverified/ineffective on c-shared)",
        description = "Sets GOGC via Os.setenv before loadLibrary. Confirmed ignored by Android Go 1.26 c-shared startup (envv=NULL); leave blank.",
        required = false,
    )

    val goMaxProcsOption = stringOption(
        key = "goMaxProcs",
        default = "",
        title = "Go max OS threads (GOMAXPROCS, unverified/ineffective on c-shared)",
        description = "Sets GOMAXPROCS via Os.setenv before loadLibrary. Confirmed ignored by Android Go 1.26 c-shared startup (envv=NULL); leave blank.",
        required = false,
    )

    val disableImpellerOption = booleanOption(
        key = "disableImpeller",
        default = false,
        title = "Use Skia renderer (disable Impeller)",
        description = "Set EnableImpeller=false for older GPUs or lower graphics memory.",
    )

    execute {
        val memLimit = goMemLimitOption.value?.trim().orEmpty()
        val goGc = goGcOption.value?.trim().orEmpty()
        val goMaxProcs = goMaxProcsOption.value?.trim().orEmpty()
        val disableImpeller = disableImpellerOption.value ?: false

        // 1. Apply GOGC / GOMEMLIMIT / GOMAXPROCS right at start of go.Seq.<clinit>, before System.loadLibrary("gojni").
        if (memLimit.isNotEmpty() || goGc.isNotEmpty() || goMaxProcs.isNotEmpty()) {
            val seqClass = mutableClassDefBy(GO_SEQ_CLASS)
            val clinit = seqClass.methods.firstOrNull { it.name == "<clinit>" }
                ?: error("go.Seq.<clinit> not found")
            val snippets = mutableListOf<String>()
            if (goGc.isNotEmpty()) {
                val safe = goGc.replace("\"", "")
                snippets.add(
                    """
                        const-string v0, "GOGC"
                        const-string v1, "$safe"
                        const/4 v2, 0x0
                        invoke-static {v0, v1, v2}, Landroid/system/Os;->setenv(Ljava/lang/String;Ljava/lang/String;Z)V
                    """.trimIndent()
                )
            }
            if (memLimit.isNotEmpty()) {
                val safe = memLimit.replace("\"", "")
                snippets.add(
                    """
                        const-string v0, "GOMEMLIMIT"
                        const-string v1, "$safe"
                        const/4 v2, 0x0
                        invoke-static {v0, v1, v2}, Landroid/system/Os;->setenv(Ljava/lang/String;Ljava/lang/String;Z)V
                    """.trimIndent()
                )
            }
            if (goMaxProcs.isNotEmpty()) {
                val safe = goMaxProcs.replace("\"", "")
                snippets.add(
                    """
                        const-string v0, "GOMAXPROCS"
                        const-string v1, "$safe"
                        const/4 v2, 0x0
                        invoke-static {v0, v1, v2}, Landroid/system/Os;->setenv(Ljava/lang/String;Ljava/lang/String;Z)V
                    """.trimIndent()
                )
            }
            clinit.addInstructions(0, snippets.joinToString("\n"))
        }

        // 2. Manifest flag for Skia fallback on older GPUs.
        if (disableImpeller) {
            document("AndroidManifest.xml").use { doc ->
                val appNodes = doc.documentElement.getElementsByTagName("application")
                check(appNodes.length > 0) { "Missing <application> in AndroidManifest.xml" }
                val app = appNodes.item(0) as Element

                val metas = app.getElementsByTagName("meta-data")
                var updated = false
                for (i in 0 until metas.length) {
                    val el = metas.item(i) as Element
                    if (el.getAttribute("android:name") == IMPELLER_META) {
                        el.setAttribute("android:value", "false")
                        updated = true
                        break
                    }
                }
                if (!updated) {
                    val metaEl = doc.createElement("meta-data")
                    metaEl.setAttribute("android:name", IMPELLER_META)
                    metaEl.setAttribute("android:value", "false")
                    app.insertBefore(metaEl, app.firstChild)
                }
            }
        }

        recordFeature("perf")
    }
}
