package io.github.jordanwoodson.patches.twitch.home

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.settings.isEnabled
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.twitch.shared.replaceInstruction
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchHermes
import io.github.jordanwoodson.patches.twitch.shared.twitchHermesPatch
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val REFRESH = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchFeedRefresh;"

/**
 * Twitch empties and loads Home again when the app comes back after 15 minutes, and Browse's lists after 5. Following
 * and the notifications keep their timers: those show what is new.
 */
@Suppress("unused")
val noFeedRefreshPatch = bytecodePatch(
    name = "No automatic feed refresh",
    description = "Keeps Twitch's Home and Browse as you left them when you come back to the app.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, twitchHermesPatch)

    execute {
        val timer = ListTimerFingerprint.twitchMatch("list timer")
        val loaded = timer.instructionMatches[1].getInstruction<ReferenceInstruction>().reference as FieldReference
        fun Method.asks() = implementation?.instructions?.toList().orEmpty().let { code ->
            code.indices.filter { (code[it] as? ReferenceInstruction)?.reference?.toString() == timer.originalMethod.toString() }
        }
        fun MutableMethod.askExtension(what: String) {
            val index = asks().singleOrNull() ?: throw PatchException("Twitch: $what no longer asks its timer once")
            replaceInstruction(index, invokeStatic("$REFRESH->due(Ljava/lang/Object;)Z", getInstruction<FiveRegisterInstruction>(index).registerC))
        }

        FeedSessionFingerprint.twitchMatch("feed session").method.askExtension("Home")
        BrowseCategoriesStartFingerprint.twitchMatch("Browse categories start").method.askExtension("Browse's Categories")
        BrowseStreamsStartFingerprint.twitchMatch("Browse streams start").method.askExtension("Browse's Live Channels")
        // A category's Videos, and one kind of them behind View all: the fragment's presenter when it becomes active,
        // which a channel's videos share.
        for (fragment in listOf(CATEGORY_VIDEOS, CATEGORY_VIDEO_KIND)) {
            val presenters = classDefBy(fragment).fields.mapNotNull { classDefByOrNull(it.type) }
                .flatMap { type -> generateSequence(type) { it.superclass?.let(::classDefByOrNull) } }.distinctBy { it.type }
            val active = presenters.flatMap { it.methods }
                .singleOrNull { it.returnType == "V" && it.parameterTypes.isEmpty() && it.asks().isNotEmpty() }
                ?: throw PatchException("Twitch: a category's videos no longer ask a timer")
            mutableClassDefBy(active.definingClass).methods.single { it.toString() == active.toString() }.askExtension("a category's videos")
        }
        keepCategoryClips()

        bridge(REFRESH, "stale", """
            check-cast p0, ${loaded.definingClass}
            invoke-virtual { p0 }, ${timer.originalMethod}
            move-result p0
            return p0
        """)
        bridge(REFRESH, "loaded", """
            check-cast p0, ${loaded.definingClass}
            iget-object p0, p0, $loaded
            return-object p0
        """)
        // For the probe, which makes a timer of its own.
        Locators.record("twitch.refresh.loaded", loaded.toString())

        twitchHermes.keepFeedOnReturn()

        twitchSettings.add(SwitchSetting(NO_FEED_REFRESH, "No automatic feed refresh",
            "Twitch reloads Home when you return after 15 minutes, and Browse after 5. This keeps them as you left them " +
                "until you pull down to refresh. Following still updates.",
            Section.INTERFACE, default = false, restart = true))
    }
}

/**
 * A category's Clips have no timer. Their page listens to the list (and to the chosen filter) while it is started, and
 * starts over each time the app comes back, which loads the first clips again. While the switch is on it listens from
 * the moment it is created until it is closed.
 */
private fun BytecodePatchContext.keepCategoryClips() {
    val opened = CategoryClipsOpenedFingerprint.twitchMatch("category clips opened").originalMethod
    val listener = opened.implementation!!.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }.distinct().singleOrNull()
        ?: throw PatchException("Twitch: a category's clips are no longer listened to in one place")
    val listen = mutableClassDefBy(listener).methods.single { it.name == "invokeSuspend" }
    val states = listen.implementation!!.instructions.toList().mapIndexedNotNull { index, instruction ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        if (instruction.opcode == Opcode.SGET_OBJECT && field?.name == "STARTED" && field.type == field.definingClass) index to field else null
    }
    if (states.size != 2) throw PatchException("Twitch: a category's clips listen ${states.size} times while started")
    // From the last one, so the indexes before it stay.
    for ((index, started) in states.reversed()) {
        if (classDefBy(started.definingClass).fields.none { it.name == "CREATED" && it.type == started.type }) {
            throw PatchException("Twitch: a page has no created state")
        }
        val state = listen.getInstruction<OneRegisterInstruction>(index).registerA
        listen.requireNotBranchTarget(index, "category clips")
        listen.addInstructionsWithLabels(
            index,
            isEnabled(NO_FEED_REFRESH, "v$state") + """
                if-eqz v$state, :started
                sget-object v$state, ${started.definingClass}->CREATED:${started.type}
                goto :listen
            """,
            ExternalLabel("started", listen.getInstruction(index)),
            ExternalLabel("listen", listen.getInstruction(index + 1)),
        )
    }
}
