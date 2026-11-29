package io.github.sabopura.violatv.rewards

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.Result
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.bannerCountdown
import io.github.sabopura.violatv.targets.inTwitch
import io.github.sabopura.violatv.targets.DROPS_CLAIM
import io.github.sabopura.violatv.targets.POINTS_MODEL
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.dropsNotice
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.pointsUpdate
import io.github.sabopura.violatv.targets.switchKeyReaching

private const val DROPS_BANNER = "Lio/github/sabopura/violatv/rewards/DropsBanner;"
private const val CHANNEL_POINTS = "Lio/github/sabopura/violatv/rewards/ChannelPoints;"
private const val DROPS = "Lio/github/sabopura/violatv/rewards/Drops;"

/** What the chat was doing when a claim was tapped. R8 keeps its name. */
private const val CHAT_MODE = "Ltv/twitch/android/shared/one/chat/pub/ChatModeMetadata;"

@Suppress("unused")
val rewardsPatch = bytecodePatch(name = Group.REWARDS.patchName, description = Group.REWARDS.description) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        applyFeature(Registry.channelPoints) {
            // The provider's update lambda stores each new model in the provider. The provider's claim
            // (claim ID, chat mode) is what a tap on the chest calls; Twitch reads the chat mode only
            // for its analytics after a claim, behind a null check, so a claim goes without one.
            val update = find(pointsUpdate)
            val lambda = update.method.definingClass
            val stored = update.method.implementation!!.instructions.first { it.opcode == Opcode.IPUT_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == POINTS_MODEL }
            val provider = ((stored as ReferenceInstruction).reference as FieldReference).definingClass
            val held = classDefBy(lambda).fields.singleOrNull { it.type == provider }
                ?: throw PatchException("the points update holds no single provider")
            val claim = classDefBy(provider).methods.singleOrNull { m ->
                m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", CHAT_MODE)
            } ?: throw PatchException("the points provider has no single claim")
            val getClaim = classDefBy(POINTS_MODEL).methods.singleOrNull { it.name == "getClaim" && it.parameterTypes.isEmpty() }
                ?: throw PatchException("the points model has no getClaim()")
            val offer = getClaim.returnType
            val id = classDefBy(offer).fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/String;" }
                ?: throw PatchException("the bonus on offer has no single ID")
            bridge(Ext(CHANNEL_POINTS, "provider"), "$lambda->${held.name}:$provider")
            bridge(Ext(CHANNEL_POINTS, "offer"), "$POINTS_MODEL->getClaim()$offer")
            bridge(Ext(CHANNEL_POINTS, "offerId"), "$offer->${id.name}:Ljava/lang/String;")
            bridge(Ext(CHANNEL_POINTS, "claim"), "$provider->${claim.name}(Ljava/lang/String;$CHAT_MODE)V")
            hook(update.method, Hook.SkipIf(Ext(CHANNEL_POINTS, "update"), listOf(Arg.This, Arg.Param(0)), Result.Null))
        }
        applyFeature(Registry.drops) {
            // The notice's lambda shows a claimable Drop by pushing a state that holds it (new state(DropsClaim),
            // then the presenter's u2, past R8's null checks); its taps arrive as events, and the claim tap is the event that holds the
            // Drop and leads to its instance ID. ViolaTV hands the presenter that claim event, as a tap does.
            val notice = find(dropsNotice)
            val code = notice.method.implementation!!.instructions.toList()
            val push = code.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .filter { it.name == "u2" && it.returnType == "V" && it.parameterTypes.size == 1 }.map { it.descriptor() }.distinct()
                .singleOrNull() ?: throw PatchException("the Drops notice pushes its states in more than one way")
            fun holdsClaim(type: String) = classDefBy(type).methods.any { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(DROPS_CLAIM) }
            val claimable = code.indices.firstNotNullOfOrNull { i ->
                val made = (code[i].takeIf { it.opcode == Opcode.NEW_INSTANCE } as? ReferenceInstruction)?.reference as? TypeReference
                made?.type?.takeIf { type -> holdsClaim(type) &&
                    code.drop(i + 1).firstNotNullOfOrNull {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { m -> m.name != "<init>" && m.name != "getClass" }
                    }?.descriptor() == push }
            } ?: throw PatchException("the Drops notice shows no claimable Drop")
            val reads = code.withIndex().filter { (_, it) -> it.opcode == Opcode.IGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == DROPS_CLAIM }
            val tap = reads.firstOrNull { (i, it) ->
                val owner = ((it as ReferenceInstruction).reference as FieldReference).definingClass
                owner != claimable && holdsClaim(owner) && code.drop(i + 1).takeWhile { next ->
                    !(next.opcode == Opcode.IGET_OBJECT && ((next as ReferenceInstruction).reference as FieldReference).type == DROPS_CLAIM)
                }.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getDropInstanceId" }
            } ?: throw PatchException("the Drops notice has no claim tap")
            val tapType = ((tap.value as ReferenceInstruction).reference as FieldReference).definingClass
            val tapCase = notice.switchKeyReaching(tap.index)
            val lambda = notice.method.definingClass
            val maker = classDefBy(lambda).methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == 2 && it.parameterTypes[1].toString() == "I" }
                ?: throw PatchException("the Drops notice's lambda is not made from (presenter, case)")
            val claimField = classDefBy(claimable).fields.singleOrNull { it.type == DROPS_CLAIM }
                ?: throw PatchException("the claimable state holds no single Drop")
            bridge(Ext(DROPS, "push"), push)
            bridge(Ext(DROPS, "claimOf"), "$claimable->${claimField.name}:$DROPS_CLAIM")
            bridge(Ext(DROPS, "handler"), "$lambda-><init>(${maker.parameterTypes[0]}I)V")
            bridge(Ext(DROPS, "tap"), "$tapType-><init>($DROPS_CLAIM)V")
            bridge(Ext(DROPS, "handle"), "$lambda->invoke(Ljava/lang/Object;)Ljava/lang/Object;")
            bridge(Ext(DROPS, "tapCase"), "=$tapCase")
            bridge(Ext(DROPS, "instanceId"), "$DROPS_CLAIM->getDropInstanceId()Ljava/lang/String;")
            hook(notice.method, Hook.ReplaceCalls(push, Ext(DROPS, "state")))
        }

        applyFeature(Registry.dropsBanner) {
            // The Drops banner's state is made in one lambda (it reads the campaign's image and makes the
            // countdown, the time left being Math.max(end - now, 0)); the highlight view starts a countdown in
            // one method of its own, called twice by its render.
            val countdown = find(bannerCountdown).method.definingClass
            val fields = classDefBy(countdown).fields.filter { it.type == "J" && !AccessFlags.STATIC.isSet(it.accessFlags) }
            if (fields.size != 2) throw PatchException("a banner countdown holds ${fields.size} times")
            val makers = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { call -> call.name == "getImageUrl" && call.definingClass.endsWith("UserDropCampaignModel;") } == true
                } == true && method.implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == countdown
                } == true
            }).matchAllOrNull().orEmpty()
            val maker = makers.singleOrNull()?.method ?: throw PatchException("${makers.size} lambdas make the Drops banner")
            val starters = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(countdown) &&
                    !AccessFlags.STATIC.isSet(method.accessFlags)
            }).matchAllOrNull().orEmpty().map { it.method }
            val start = starters.singleOrNull { starter ->
                val call = starter.descriptor()
                classDefBy(starter.definingClass).methods.any { method ->
                    method.implementation?.instructions?.count { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == call } == 2
                }
            } ?: throw PatchException("no single highlight view starts a countdown twice")
            val render = mutableClassDefBy(start.definingClass).methods.single { method ->
                method.implementation?.instructions?.count { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == start.descriptor() } == 2
            }
            bridge(Ext(DROPS_BANNER, "countdown"), start.descriptor())
            bridge(Ext(DROPS_BANNER, "durationOf"), "$countdown->${fields[0].name}:J")
            bridge(Ext(DROPS_BANNER, "remainingOf"), "$countdown->${fields[1].name}:J")
            hook(maker, Hook.ReplaceCalls("Ljava/lang/Math;->max(JJ)J", Ext(DROPS_BANNER, "remaining")))
            hook(render, Hook.ReplaceCalls(start.descriptor(), Ext(DROPS_BANNER, "start")))
        }
    }
}
