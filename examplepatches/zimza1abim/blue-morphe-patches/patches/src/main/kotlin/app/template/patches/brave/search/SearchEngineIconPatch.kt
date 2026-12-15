package app.template.patches.brave.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.brave.braveCompatibility
import app.template.patches.brave.braveNightlyCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SEARCH_ENGINE_SERVICE = "Lorg/chromium/chrome/browser/omnibox/SearchEngineService;"
private const val FAVICON_CALLBACK = "Lorg/chromium/chrome/browser/ui/favicon/FaviconHelper\$FaviconImageCallback;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val GURL = "Lorg/chromium/url/GURL;"
private const val RUNTIME = "Lapp/fontism/extension/brave/BraveSearchEngineIcons;"
private const val PROFILE = "Lorg/chromium/chrome/browser/profiles/Profile;"
private const val IMAGE_VIEW = "Landroid/widget/ImageView;"

@Suppress("unused")
val searchEngineIconPatch = bytecodePatch(
    name = "Brave search engine icons",
    description = "Shows site icons for search engines without one, such as Naver and Daum.",
    default = true,
) {
    compatibleWith(braveCompatibility(), braveNightlyCompatibility())
    extendWith("extensions/extension.mpe")

    execute {
        // SearchEngineService asks the local favicon store for the default engine's icon and
        // passes this callback; a null bitmap leaves the address bar without an icon.
        val service = classDefByOrNull(SEARCH_ENGINE_SERVICE)
            ?: throw PatchException("SearchEngineService not found")
        val callbacks = service.methods.flatMap { method ->
            method.implementation?.instructions?.toList().orEmpty()
                .filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { ((it as ReferenceInstruction).reference as TypeReference).type }
        }.distinct().filter { type ->
            classDefByOrNull(type)?.interfaces?.contains(FAVICON_CALLBACK) == true
        }
        val callbackType = callbacks.singleOrNull()
            ?: throw PatchException("Expected one search engine favicon callback: ${callbacks.size}")

        val method = mutableClassDefBy(callbackType).methods.singleOrNull {
            it.name == "onFaviconAvailable" && it.parameterTypes.map(CharSequence::toString) == listOf(BITMAP, GURL)
        } ?: throw PatchException("Search engine favicon callback method not found")
        val implementation = method.implementation ?: throw PatchException("Favicon callback has no code")
        // p0..p2 must fit a non-range invoke.
        if (implementation.registerCount > 16) throw PatchException("Favicon callback uses too many registers")

        quickSearchBarHook()

        method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $RUNTIME->icon(Ljava/lang/Object;${BITMAP}Ljava/lang/Object;)$BITMAP
                move-result-object p1
            """,
        )
    }
}

/**
 * The quick search engine bar loads each button's icon in a static (Profile, ImageView, keyword)
 * helper of the class that logs "cr_QSESerializer", which asks Google's favicon server. Right
 * after it stores the engine GURL in its icon request, hand the view and the GURL to the runtime.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.quickSearchBarHook() {
    var owner: String? = null
    classDefForEach { classDef ->
        if (classDef.methods.any { m ->
                m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)
                        ?.string == "cr_QSESerializer"
                } == true
            }
        ) owner = classDef.type
    }
    val type = owner ?: throw PatchException("Quick search engine serializer not found")
    val method = mutableClassDefBy(type).methods.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(PROFILE, IMAGE_VIEW, "Ljava/lang/String;")
    } ?: throw PatchException("Quick search engine icon loader not found")
    val instructions = method.implementation!!.instructions.toList()
    val store = instructions.indexOfLast {
        it.opcode == Opcode.IPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).type == GURL
    }
    if (store < 0) throw PatchException("Quick search engine icon request not found")
    val gurl = (instructions[store] as TwoRegisterInstruction).registerA
    // R8 reuses the ImageView parameter register later in the method, so take the view at entry.
    val view = method.implementation!!.registerCount - 2 // p1
    if (gurl > 15 || view > 15) throw PatchException("Quick search engine icon loader uses too many registers")
    method.addInstructions(store + 1, "invoke-static {v$gurl}, $RUNTIME->quick(Ljava/lang/Object;)V")
    method.addInstructions(0, "invoke-static {p1}, $RUNTIME->quickView($IMAGE_VIEW)V")
}
