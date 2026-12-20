package app.bin0culars.patches.reddit.layout.doubletapupvote

import app.bin0culars.patches.reddit.layout.autoscroll.MainActivityResumeFingerprint
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.POSTS_GESTURES
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.POSTS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private fun String.toDotClass(): String = removePrefix("L").removeSuffix(";").replace('/', '.')

private fun fillStub(name: String, value: String) {
    val method = Fingerprint(definingClass = EXTENSION_CLASS, name = name).method
    for (i in method.instructions.indices.reversed()) method.removeInstruction(i)
    val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
    method.addInstructions(0, "const-string v0, \"$escaped\"\nreturn-object v0")
}

private fun resolveVoteRefs(): Triple<String, String, List<String>> {
    val initMatch = VoteButtonLambdaFingerprint.instructionMatches[1]
    val initIdx = initMatch.index
    val ctorRegs = initMatch.instruction.registersUsed
    val instrs = VoteButtonLambdaFingerprint.originalMethod.implementation!!.instructions.toList()
    val fieldReads = instrs.subList(maxOf(0, initIdx - 35), initIdx)
        .asSequence()
        .filter { it.opcode == Opcode.IGET_OBJECT || it.opcode == Opcode.IGET_BOOLEAN }
        .mapNotNull { inst ->
            val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference
            val reg = (inst as? TwoRegisterInstruction)?.registerA
            if (ref != null && reg != null) reg to ref else null
        }
        .toList()
    val regToField = mutableMapOf<Int, FieldReference>()
    fieldReads.forEach { (reg, ref) -> regToField[reg] = ref }
    val sinkRef = fieldReads.lastOrNull { it.second.type == "Lkotlin/jvm/functions/Function1;" }?.second
    val argRefs = if (ctorRegs.size >= 7) listOf(1, 2, 3, 4, 6).mapNotNull { regToField[ctorRegs[it]] } else emptyList()
    if (sinkRef == null) {
        throw PatchException("Could not resolve vote fields from VoteButtonLambdaFingerprint")
    }
    val scoreBarClass = argRefs.firstOrNull()?.definingClass
    val fieldsOk = argRefs.size == 5 && argRefs.all { it.definingClass == scoreBarClass }
    if (!fieldsOk || scoreBarClass == null) {
        throw PatchException("Could not resolve vote fields from VoteButtonLambdaFingerprint")
    }
    val names = listOf(scoreBarClass.toDotClass()) + argRefs.map { it.name }
    return Triple(sinkRef.definingClass, sinkRef.name, names)
}

private fun paramRegister(method: Method, paramIndex: Int): Int {
    val impl = method.implementation ?: return -1
    val totalParamRegs = 1 + method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val p0 = impl.registerCount - totalParamRegs
    return p0 + 1 + method.parameterTypes.take(paramIndex).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
}

private fun iputsWithReg(method: Method, clsDesc: String): List<Pair<Int, FieldReference>> =
    (method.implementation?.instructions?.toList() ?: emptyList())
        .filter { it.opcode == Opcode.IPUT_OBJECT }
        .mapNotNull { inst ->
            val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference
            val reg = (inst as? TwoRegisterInstruction)?.registerA
            if (ref != null && reg != null && ref.definingClass == clsDesc) reg to ref else null
        }

private fun resolveClickLinkNames(): Pair<String, List<String>> {
    val method = OnClickLinkCtorFingerprint.originalMethod
    val boundsType = method.parameterTypes[6].toString()
    val p1 = paramRegister(method, 0)
    val boundsReg = paramRegister(method, 6)
    val iputs = iputsWithReg(method, "Lcom/reddit/feeds/ui/events/OnClickLink;")
    val linkId = iputs.firstOrNull { it.first == p1 && it.second.type == "Ljava/lang/String;" }?.second?.name
    val clickLoc = iputs.firstOrNull { it.second.type == "Lcom/reddit/ads/analytics/ClickLocation;" }?.second?.name
    val bounds = iputs.firstOrNull { it.first == boundsReg && it.second.type == boundsType }?.second?.name
    if (linkId == null || clickLoc == null || bounds == null) {
        throw PatchException("Could not resolve OnClickLink fields")
    }
    return boundsType to listOf(linkId, clickLoc, bounds, boundsType.toDotClass())
}

private fun resolveImageEventFields(clsDesc: String, boundsDesc: String): List<String> {
    val ctor = classDefByOrNull(clsDesc)?.methods?.firstOrNull { m ->
        m.name == "<init>" && m.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;" &&
            m.parameterTypes.any { it.toString() == boundsDesc }
    } ?: throw PatchException("Could not find constructor on $clsDesc")
    val p1 = paramRegister(ctor, 0)
    val boundsReg = paramRegister(ctor, ctor.parameterTypes.indexOfFirst { it.toString() == boundsDesc })
    val iputs = iputsWithReg(ctor, clsDesc)
    val linkId = iputs.firstOrNull { it.first == p1 && it.second.type == "Ljava/lang/String;" }?.second?.name
    val bounds = iputs.firstOrNull { it.first == boundsReg && it.second.type == boundsDesc }?.second?.name
    if (linkId == null || bounds == null) {
        throw PatchException("Could not resolve fields on $clsDesc")
    }
    return listOf(linkId, bounds)
}

private fun hookSinkConstructor(sinkDescriptor: String, sinkFnName: String) {
    val ctor = mutableClassDefBy(sinkDescriptor).methods.firstOrNull { m ->
        val p1 = paramRegister(m, 0)
        m.name == "<init>" && m.parameterTypes.firstOrNull()?.toString() == "Lkotlin/jvm/functions/Function1;" &&
            m.instructions.any { i ->
                i.opcode == Opcode.IPUT_OBJECT &&
                    (i as? TwoRegisterInstruction)?.registerA == p1 &&
                    ((i as? ReferenceInstruction)?.reference as? FieldReference)
                        ?.let { it.definingClass == sinkDescriptor && it.name == sinkFnName } == true
            }
    } ?: throw PatchException("Could not find main constructor on $sinkDescriptor")
    ctor.addInstructions(
        0,
        "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->wrapFeedSink(Lkotlin/jvm/functions/Function1;)Lkotlin/jvm/functions/Function1;\nmove-result-object p1",
    )
}

private fun hookScoreBarConstructors(scoreBarDescriptor: String) {
    var hooked = false
    for (ctor in mutableClassDefBy(scoreBarDescriptor).methods.filter { it.name == "<init>" }) {
        val instrs = ctor.instructions
        val retIdx = instrs.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        val lastIput = (retIdx - 1 downTo 0).firstOrNull { instrs[it].opcode.name.startsWith("iput") } ?: continue
        ctor.addInstructions(lastIput + 1, "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->registerScoreBar(Ljava/lang/Object;)V")
        hooked = true
    }
    if (!hooked) throw PatchException("Could not hook any constructor on $scoreBarDescriptor")
}

@Suppress("unused")
val doubleTapUpvotePatch = patch(
    name = "Double-tap to upvote",
    description = "Double-tap a post in the feed to upvote it and show an upvote animation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(PatchCategory.POSTS)
    dependsOn(binocularsModsSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        addBinocularsModsSetting(
            BinocularsModsSetting(
                key = "double_tap_upvote",
                section = POSTS,
                title = "Double-tap to upvote",
                summary = "Double-tap a post to upvote it. A single tap opens the post a moment later, so Reddit can tell the two apart.",
                aiHint = "Vote on feed cards by tapping twice anywhere on them",
                default = true,
                group = POSTS_GESTURES,
            ),
        )
        val (sinkDesc, sinkFnName, voteNames) = resolveVoteRefs()
        val (boundsDesc, linkNames) = resolveClickLinkNames()
        val imgNames = resolveImageEventFields("Lcom/reddit/feeds/ui/events/OnClickImage;", boundsDesc) +
            resolveImageEventFields("Lcom/reddit/feeds/ui/events/OnClickGalleryImage;", boundsDesc)
        fillStub("resolvedNames", (voteNames + linkNames + imgNames).joinToString(","))
        hookSinkConstructor(sinkDesc, sinkFnName)
        hookScoreBarConstructors("L${voteNames[0].replace('.', '/')};")
        MainActivityResumeFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->onActivityResumed(Landroid/app/Activity;)V",
        )
    }
}
