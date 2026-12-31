package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

// View stories anonymously (issue 117).
private const val ANONYMOUS_STORIES = "Lapp/template/extension/zalo/story/AnonymousStories;"

/** `o3c.v(source, storyId)`: command 1343, a friend's Story was seen. */
private object StorySeenFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;"),
    filters = listOf(literal(1343)),
)

/** `o3c.w(storyIndex, ownerIndex, storyId)`: command 1356, a Zalo Video Story was seen. */
private object VideoStorySeenFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I", "Ljava/lang/String;"),
    filters = listOf(literal(1356)),
)

/** `um9.h(...)`: starts the view log of a Story (story id, owner id, duration), uploaded later with Zalo's action logs. */
private object StoryImpressionFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("L", "I", "I", "I", "I", "Ljava/lang/String;"),
    filters = listOf(string("0")),
)

/** `ev20.i(story, json)`: reads one Story. */
private object StoryParserFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Lorg/json/JSONObject;"),
    filters = listOf(string("viewCount"), string("seen"), string("listViewer")),
)

/** `ahs(json)`: reads one person of the Story list. */
private object StoryOwnerParserFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;"),
    filters = listOf(string("seen"), string("isIntro"), string("listStory")),
)

@Suppress("unused")
val viewStoriesAnonymouslyPatch = patch(
    name = "View stories anonymously",
    description = "Stops telling Zalo which Stories you have seen, so you do not appear in the viewer list. " +
        "They still show as seen on this phone. Reacting or replying to a Story still reveals you.",
    default = true,
) {
    category("Privacy & security")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.VIEW_STORIES_ANONYMOUSLY)

        val fingerprints = listOf(StorySeenFingerprint, VideoStorySeenFingerprint, StoryImpressionFingerprint,
            StoryParserFingerprint, StoryOwnerParserFingerprint)
        fingerprints.forEach { check(it.matchAll(1..1).size == 1) }

        // Zalo marks the Story as seen when the report succeeds, so a skipped report calls its success callback.
        listOf(StorySeenFingerprint.method, VideoStorySeenFingerprint.method).forEach { report ->
            val request = classDefBy(classDefBy(report.definingClass).superclass!!)
            val callback = request.fields.single { it.type == "Ljava/lang/Object;" }
            val callbackType = request.methods
                .single { it.returnType == "Z" && it.parameterTypes.isEmpty() }
                .implementation!!.instructions.first { it.opcode == Opcode.CHECK_CAST }
                .let { (it as ReferenceInstruction).reference.toString() }
            val onSuccess = classDefBy(callbackType).methods
                .single { it.returnType == "V" && it.parameterTypes == listOf("Ljava/lang/Object;") }
            check(report.implementation!!.registerCount > report.parameters.size + 1) {
                "View stories anonymously: ${report.name} has no free register"
            }
            report.addInstructionsWithLabels(0, """
                invoke-static { p${report.parameters.size} }, $ANONYMOUS_STORIES->skipSeenReport(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :nezumi_send
                iget-object v0, p0, ${callback.definingClass}->${callback.name}:Ljava/lang/Object;
                check-cast v0, $callbackType
                if-eqz v0, :nezumi_done
                invoke-interface { v0, p0 }, $callbackType->${onSuccess.name}(Ljava/lang/Object;)V
                :nezumi_done
                return-void
            """, ExternalLabel("nezumi_send", report.getInstruction(0)))
        }

        val impression = StoryImpressionFingerprint.method
        check(impression.implementation!!.registerCount > impression.parameters.size) {
            "View stories anonymously: ${impression.name} has no free register"
        }
        impression.addInstructionsWithLabels(0, """
            invoke-static { }, $ANONYMOUS_STORIES->isEnabled()Z
            move-result v0
            if-eqz v0, :nezumi_log
            return-void
        """, ExternalLabel("nezumi_log", impression.getInstruction(0)))

        // The server still calls these Stories unseen; correct its answer before Zalo reads it.
        StoryParserFingerprint.method.addInstructions(0,
            "invoke-static/range { p1 .. p1 }, $ANONYMOUS_STORIES->correctStory(Lorg/json/JSONObject;)V")
        StoryOwnerParserFingerprint.method.addInstructions(0,
            "invoke-static/range { p1 .. p1 }, $ANONYMOUS_STORIES->correctOwner(Lorg/json/JSONObject;)V")

        registerHooks(PatchId.VIEW_STORIES_ANONYMOUSLY, *fingerprints.map { it.method }.toTypedArray())
        attachNezumiSettings("attachViewStoriesAnonymously")
    }
}
