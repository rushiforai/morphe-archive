// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/VietnameseLanguagePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Vietnamese UI resources & live SDUI label localization
// Portions derived from longthree1/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.EXTENSION_PREFIX
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.VI_LABELS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

@Suppress("unused")
val vietnameseLanguagePatch = patch(
    name = "Vietnamese language & UI labels",
    description = "Adds full Vietnamese UI resources (strings, plurals, arrays, locale config) and live translation for server-driven Home/Search section headers and system playlists while preserving track and artist titles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.VIETNAMESE_LANGUAGE)

        // 1. Add <locale android:name="vi" /> to res/xml/locales_config.xml
        val localesConfigPath = "res/xml/locales_config.xml"
        if (resourceFile(localesConfigPath).isFile) {
            document(localesConfigPath).use { doc ->
                val locales = doc.getElementsByTagName("locale")
                var hasVi = false
                for (i in 0 until locales.length) {
                    val el = locales.item(i) as? Element ?: continue
                    if (el.getAttribute("android:name") == "vi") {
                        hasVi = true
                        break
                    }
                }
                if (!hasVi) {
                    val viEl = doc.createElement("locale")
                    viEl.setAttribute("android:name", "vi")
                    doc.documentElement.appendChild(viEl)
                }
            }
        }

        fun filterToDefinedResources(basePath: String, localizedPath: String, tagName: String) {
            if (!resourceFile(basePath).isFile) return
            val defined = buildSet {
                document(basePath).use { doc ->
                    val nodes = doc.getElementsByTagName(tagName)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        add(el.getAttribute("name"))
                    }
                }
            }
            document(localizedPath).use { doc ->
                val nodes = doc.getElementsByTagName(tagName)
                val toRemove = mutableListOf<Element>()
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("name")
                    // Always preserve Zaxor injected Vietnamese keys regardless of patch execution order.
                    if (!name.startsWith("zaxor_") && name !in defined) toRemove += el
                }
                for (el in toRemove) el.parentNode?.removeChild(el)
            }
        }

        fun writeLocalized(bundlePath: String, targetPath: String, basePath: String, tagName: String) {
            val stream = object {}.javaClass.getResourceAsStream(bundlePath)
                ?: throw PatchException("Vietnamese resource missing in patch bundle ($bundlePath)")
            val xml = stream.bufferedReader().use { it.readText() }
            val outFile = resourceFile(targetPath)
            outFile.parentFile?.mkdirs()
            outFile.writeText(xml)
            filterToDefinedResources(basePath, targetPath, tagName)
        }

        writeLocalized("/soundcloud/strings-vi.xml", "res/values-vi/strings.xml", "res/values/strings.xml", "string")
        writeLocalized("/soundcloud/plurals-vi.xml", "res/values-vi/plurals.xml", "res/values/plurals.xml", "plurals")
        writeLocalized("/soundcloud/arrays-vi.xml", "res/values-vi/arrays.xml", "res/values/arrays.xml", "string-array")

        // 2. Hook consumer reads of verified server-driven UI label fields + Playlist.getTitle()
        fun fieldKey(field: FieldReference) = "${field.definingClass}->${field.name}:${field.type}"
        val fieldsByModel = mapOf(
            "sdui/components/SDUIView\$Header" to listOf("b", "c"),
            "sdui/components/SDUIView\$Banner" to listOf("b", "c"),
            "sdui/components/SDUIView\$Shortcuts" to listOf("c", "d"),
            "sdui/components/SDUIView\$Suggestions" to listOf("b", "c"),
            "sdui/components/SDUIView\$PromoCarousel" to listOf("e", "g"),
            "sdui/components/HeaderAction" to listOf("b"),
            "sdui/components/FilterAction" to listOf("b"),
            "sdui/components/BannerAction" to listOf("b"),
            "sdui/components/ImageBannerAction" to listOf("b"),
            "sdui/components/ShortcutAction" to listOf("b"),
            "sdui/components/UpdateCarouselAction" to listOf("b"),
            "sdui/components/composables/listpreview/HeaderInfo" to listOf("a", "b"),
            "sdui/components/supportingmodels/CarouselItem" to listOf("b"),
            "sdui/components/supportingmodels/PairItem" to listOf("b"),
            "sdui/components/supportingmodels/SuggestionReason" to listOf("a"),
            "sections/ui/models/GridViewItem" to listOf("c"),
            "sections/ui/models/PillItem" to listOf("c"),
            "sections/ui/models/SectionItem\$Banner" to listOf("b", "c"),
            "sections/ui/models/SectionItem\$Header" to listOf("b", "c"),
            "sections/ui/models/SectionItem\$Headline" to listOf("b"),
            "sections/ui/models/SectionItem\$PageHeader" to listOf("b"),
            "sections/ui/models/SectionItem\$PromoCampaign" to listOf("d", "e", "j"),
            "sections/ui/models/SectionItem\$Shortcuts" to listOf("c", "d"),
            "sections/ui/models/SectionItem\$Suggestions" to listOf("c", "d"),
            "sections/domain/Choice" to listOf("b"),
            "sections/domain/ContentWallFilter" to listOf("a"),
            "sections/domain/GridItem" to listOf("b"),
            "sections/domain/Pill" to listOf("b"),
            "sections/domain/LinkAction" to listOf("b"),
            "sections/domain/CarouselMetadata" to listOf("a", "b"),
            "sections/domain/PairMetadata" to listOf("a"),
            "sections/domain/PromoHeader" to listOf("b"),
            "sections/domain/Reason\$Match" to listOf("a"),
            "sections/domain/Reason\$Mutual" to listOf("a"),
            "sections/domain/SuggestionsReason" to listOf("b"),
        )

        val displayFields = mutableMapOf<String, String>()
        val models = fieldsByModel.keys.map { "$SC_ROOT$it;" }.toSet()
        for ((model, names) in fieldsByModel) {
            val type = "$SC_ROOT$model;"
            val klass = classDefByOrNull(type) ?: continue
            for (name in names) {
                val field = klass.fields.singleOrNull { it.name == name && it.type == "Ljava/lang/String;" } ?: continue
                displayFields[fieldKey(field)] = if (model == "sections/domain/Choice") "translateChoice" else "translate"
            }
        }

        val playlistType = "${SC_ROOT}foundation/domain/playlists/Playlist;"
        val playlistTitleKey = classDefByOrNull(playlistType)?.fields?.singleOrNull {
            it.name == "title" && it.type == "Ljava/lang/String;"
        }?.let(::fieldKey)

        data class Hook(val index: Int, val register: Int, val function: String)
        val targets = mutableListOf<Pair<Method, List<Hook>>>()

        classDefForEach { klass ->
            if (klass.type == playlistType && playlistTitleKey != null) {
                val getTitle = klass.methods.singleOrNull {
                    it.name == "getTitle" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
                } ?: return@classDefForEach
                val insns = getTitle.implementation?.instructions?.toList().orEmpty()
                val hooks = insns.withIndex().mapNotNull { (index, insn) ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    if (insn.opcode == Opcode.IGET_OBJECT && ref is FieldReference && fieldKey(ref) == playlistTitleKey) {
                        Hook(index + 1, (insn as TwoRegisterInstruction).registerA, "translateSystemPlaylist")
                    } else null
                }
                if (hooks.isNotEmpty()) targets += getTitle to hooks
            } else if (klass.type !in models &&
                !klass.type.contains("/data/") &&
                !klass.type.contains("/domain/") &&
                !klass.type.startsWith("Lcom/fasterxml/") &&
                !klass.type.startsWith(EXTENSION_PREFIX)
            ) {
                for (method in klass.methods) {
                    val insns = method.implementation?.instructions?.toList() ?: continue
                    val hooks = mutableListOf<Hook>()
                    for ((index, insn) in insns.withIndex()) {
                        val ref = (insn as? ReferenceInstruction)?.reference
                        if (insn.opcode == Opcode.IGET_OBJECT && ref is FieldReference) {
                            displayFields[fieldKey(ref)]?.let { fn ->
                                hooks += Hook(index + 1, (insn as TwoRegisterInstruction).registerA, fn)
                            }
                        }
                    }
                    if (hooks.isNotEmpty()) targets += method to hooks
                }
            }
        }

        var hooked = 0
        for ((method, hooks) in targets) {
            val mutable = mutableClassDefBy(method.definingClass).methods.single {
                it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
            }
            for (hook in hooks.sortedByDescending { it.index }) {
                val reg = "v${hook.register}"
                mutable.addInstructions(
                    hook.index,
                    """
                        invoke-static/range {$reg .. $reg}, $VI_LABELS_CLASS->${hook.function}(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object $reg
                    """.trimIndent(),
                )
                hooked++
            }
        }
        if (hooked < 10) {
            throw PatchException("SoundCloud Vietnamese UI label consumers changed ($hooked hooks found)")
        }
    }
}
