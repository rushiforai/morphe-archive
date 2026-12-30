package app.template.patches.sofascore.misc.lists

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.previewPicturesPatch
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.countries.DatePopularEventsEndpointFingerprint
import app.template.patches.sofascore.countries.EVENT_LIST_RESPONSE
import app.template.patches.sofascore.countries.requestCallers
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val HIDE_TRENDING_MATCHES = HevalFeature(
    id = "sofascore.hide_trending_matches",
    name = "Hide trending matches",
    description = "Hides the Trending matches block above your pinned leagues.",
    category = SofascoreControlsCategory.DISPLAY,
    default = true,
    restartRequired = true,
)

/**
 * The date page's loader of its Trending matches: the only method that starts the popular events request
 * ([request] is that request's coroutine class) and reads the matches out of its answer.
 */
private fun BytecodePatchContext.trendingLoader(request: String): Method {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.returnType != "Ljava/lang/Object;" || method.parameterTypes.size != 1) return@forEach
            val references = method.implementation?.instructions?.mapNotNull { instruction ->
                (instruction as? ReferenceInstruction)?.let { it.opcode to it.reference }
            } ?: return@forEach
            val starts = references.any { (opcode, reference) -> opcode == Opcode.NEW_INSTANCE && (reference as TypeReference).type == request }
            val reads = references.any { (_, reference) ->
                (reference as? MethodReference)?.let { it.definingClass == EVENT_LIST_RESPONSE && it.name == "getEvents" } == true
            }
            if (starts && reads) found += method
        }
    }
    return found.singleOrNull() ?: throw PatchException("${found.size} methods load the trending matches, expected one")
}

// The Matches tab asks for a date's popular matches and shows the first eight as "Trending matches" above the
// pinned leagues. Its loader may answer null (a failed request does), and the page then leaves the block out,
// title included. The gate answers null before the request is sent.
@Suppress("unused")
val hideTrendingMatchesPatch = bytecodePatch(
    name = "Hide trending matches",
    description = "Hides the Trending matches block on the main screen.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch, previewPicturesPatch("sofascore", "hide_trending_matches"))

    execute {
        val request = requestCallers(listOf(DatePopularEventsEndpointFingerprint.originalMethod)).single().definingClass
        val loader = trendingLoader(request)
        mutableClassDefBy(loader.definingClass).methods.single {
            it.name == loader.name && it.returnType == loader.returnType &&
                it.parameterTypes.map(CharSequence::toString) == loader.parameterTypes.map(CharSequence::toString)
        }.addHevalGate(HIDE_TRENDING_MATCHES.id) { register ->
            """
                const/4 $register, 0x0
                return-object $register
            """
        }

        sofascoreControls.register(HIDE_TRENDING_MATCHES)
    }
}
