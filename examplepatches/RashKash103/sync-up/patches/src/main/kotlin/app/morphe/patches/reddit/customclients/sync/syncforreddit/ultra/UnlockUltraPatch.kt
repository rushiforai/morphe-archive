package app.morphe.patches.reddit.customclients.sync.syncforreddit.ultra

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patcher.Fingerprint
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.links.websitePreviewsPatch
import app.morphe.patches.util.requireExtensionMethods
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PREVIEW_PICTURE_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/posts/WebsitePreviewImagePatch;"

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ultra/UltraFeatures;"

private const val YES_METHOD = "yes()Z"

private const val NO_METHOD = "no()Z"

private const val WEBSITE_PREVIEW_METHOD = "websitePreviewFor(Ljava/lang/String;)Z"

private const val SHOW_ROOT_ROW_METHOD =
    "showRootRow(Landroidx/preference/Preference; Z)V"

/** The main settings screen's own fragment, which decides what it shows. */
private const val THE_MAIN_SCREEN = "Lpa/u0;"

private const val BUILDS_THE_MAIN_SCREEN = "C3"

/** `Preference.setVisible`, which that fragment calls on five of the rows it has just loaded. */
private const val SHOWS_A_ROW = "Landroidx/preference/Preference;"

private const val SHOWS_A_ROW_METHOD = "H0"


/** Whether the copy is paid for. Asked in more than forty places, and answered in six. */
private const val PAID_FOR = "Luc/b;"

private const val PAID_FOR_METHOD = "j"

/**
 * Whether a flag was turned on from afar. There are several; this is the one that stands beside
 * the features that were finished but never given out, and it is off for everyone.
 */
private const val FROM_AFAR = "Lt7/d0;"

private const val FROM_AFAR_METHOD = "d"

/** What the developer's own accounts are named with, which nobody else's are. */
private const val A_DEVELOPER_ACCOUNT = ".AO-"

private const val ASKS_ABOUT_THE_ACCOUNT = "containsIgnoreCase"

/** How far after the first question the other two are asked. */
private const val WITHIN = 8
private const val AND_THE_ACCOUNT_WITHIN = 24

/** Where whether to show a preview of a website is decided. */
private const val DECIDES_A_PREVIEW = "Lwc/q;"

/**
 * Features finished, shipped, and then kept back from everyone: behind the subscription, behind
 * a flag that was never turned on, and behind an account only the developer has. All three are
 * asked together, and none of the three has anything to say about whether the feature works.
 */
private val KEPT_BACK_FROM_EVERYONE = listOf(
    // Reading text out of an image, which a library on the device does.
    "Lcom/laurencedawson/reddit_sync/ui/fragments/ImageViewerFragment;" to "o2",
    // Painting a user, which `Ld8/z;` writes into the per-account settings under
    // `user_paint_ultra` — on the device, the same way `Ld8/m;` keeps tags. What carries
    // either to Sync's own servers is left alone, since those no longer answer.
    //
    // Note that it is *painting* and not tagging: `Tag user` is added to that menu
    // unconditionally a few instructions earlier, with only its wording ("Remove tag") turning
    // on whether a tag is already set. Tagging was never behind the subscription at all.
    "Lt9/s;" to "A4",
    // And whether a user *has* a paint, which is what decides it is drawn. Without this the
    // colour is chosen, stored and never shown: `Lq8/e;` asks this before it lays the span
    // over the name, so painting answers "Painted!" and nothing changes.
    //
    // **This one bites back if it is answered the wrong way round.** Where the flag answers
    // yes and the stored purchase token is not a developer's, the method does not merely say
    // no — it calls `clear()` on the whole paint map first, so every colour the reader has
    // chosen is thrown away. Answering the flag *no*, which is what `no()` is for, jumps past
    // the clear to the local lookup.
    "Ld8/z;" to "r",
    // And the paint chip on a profile's own toolbar, which is the other way in to the same
    // picker: `onPaintClicked` calls `Ld8/z;->F`, which jumps past its own token check where
    // the flag is off and shows the colours. Without this the chip is simply never made
    // visible, so a profile offers `Tag user` and nothing to paint with, while a comment's
    // menu offers both.
    "Lcom/laurencedawson/reddit_sync/sections/posts/toolbar/chip_groups/ProfileChipGroup;" to "y",
)

/**
 * Features behind the subscription alone, each asked about once where it is offered.
 *
 * <p><b>Read what the answer is used for before adding a pair here.</b> The question is asked at
 * forty-three sites and only a handful of them are a feature being withheld. Two must never be
 * answered:
 *
 * <ul>
 *   <li>`Lpa/o1;->C3` closes the settings screen — `if (t7.d0.d()) if (uc.b.j()) if (the account
 *       is not a ".AO-" one) getActivity().finish()`. It is an anti-tamper check, inert only
 *       because the flag beside it is off for everyone. Answering it would take Settings away
 *       the moment that changed. Note that `N3` on the same class <em>is</em> answered below;
 *       the pair is named by method for exactly this reason.
 *   <li>`EditorView.onInfoClicked` prints the answer as `Ultra user: ` into the device
 *       information block a reader pastes into a bug report. Answering it would make every
 *       report from a patched copy claim a subscription.
 * </ul>
 *
 * <p>The rest are left because they need Sync's own servers, which no longer answer — copying
 * paints and tags to those servers, and cloud backup (painting and tagging on the phone both work)
 * — or because they are developer-only paths, or because `translatePatch`
 * already covers them. `CLAUDE.md` carries the whole sweep.
 */
private val BEHIND_THE_SUBSCRIPTION = listOf(
    // Following a link past Google's copy of a page to the page itself.
    "Lmb/d;" to "onClick",
    // Reaching a video without the joke in front of it.
    "Ly7/c;" to "v",
    // Opening the app logged out, which is a setting about this device.
    "Lcom/laurencedawson/reddit_sync/ui/activities/HomeActivity;" to "l0",
    // The offer to buy it, shown to anyone without it — which is everyone, and it cannot be
    // bought through the app any more. Answering yes is what takes the offer away.
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/AccountPickerFragment;" to "o2",
    // The same offer again, as a row in the navigation drawer. It is a second place entirely:
    // the drawer is only built where the reader has chosen drawer navigation, which is off by
    // default, so a build tested with the bottom bar shows the offer gone everywhere it was
    // looked for and still carries it here. Reported as issue #58.
    "Lcom/laurencedawson/reddit_sync/ui/viewholders/drawer/DrawerHeaderHolder;" to "<init>",
)

/**
 * **The question the search asks is never answered as a blanket, and the reasoning is worth
 * keeping.**
 *
 * <p>`Lpa/o1;->N3` filters what goes into the search index and drops every key beginning
 * `ultra_` unless the copy is paid for, which reads exactly like a thing to answer with
 * `uc.b.j()` alongside the rest. It is not. With it answered, searching `cloud` offered *Cloud
 * backup now*, *Restore from cloud backup* and *Remove cloud backup* — three rows taken out of
 * the screen on purpose, because the servers behind them are gone — handed straight back by the
 * search. It was tried and reverted.
 *
 * <p>What is answered instead is that one filter, for the handful of `ultra_` keys this bundle
 * is the reason a reader can reach, and for no others. That is `settingsSearchPatch`, which
 * reads them off what each patch declared it unlocks rather than from a list written down
 * twice.
 *
 * <p>Note also that the filter was never the whole of why *Log out on exit* could not be found.
 * The screens indexed at all are a fixed list of twenty-five, and `cat_analytics` is not among
 * them, so the row was unreachable by search on two counts. That patch answers both.
 */

@Suppress("unused")
val unlockUltraPatch = bytecodePatch(
    name = "Unlock Sync Ultra",
    description = "Turns on the Sync Ultra features that work on the phone alone, including " +
            "painting users and reading text out of images, and removes the offers to buy it. " +
            "Tagging users works without it, and removed comments are restored by " +
            "Automatically undelete Reddit content.",
    default = true,
) {
    category("1. Essentials")

    dependsOn(
        sharedExtensionPatch,
        ultraSettingsPatch,
        websitePreviewsPatch,
        interceptHttpRequests,
    )

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$YES_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$NO_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$SHOW_ROOT_ROW_METHOD",
        )

        val yes = "invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->$YES_METHOD"
        val no = "invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->$NO_METHOD"

        fun asked(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction,
                  where: String, named: String): Boolean {
            val called = instruction.getReference<MethodReference>() ?: return false
            return called.definingClass == where && called.name == named
        }

        /**
         * @param alsoFromAfar Whether the feature is one of those kept back from everyone, which
         *                     is told by the flag being asked about right after the subscription.
         *                     Where it is not, the subscription is the only question there is.
         */
        fun unlock(where: String, named: String, alsoFromAfar: Boolean): Int {
            var answered = 0

            mutableClassDefBy(where).methods
                .filter { it.name == named && it.implementation != null }
                .forEach { method ->
                    val instructions = method.implementation!!.instructions.toList()

                    instructions.forEachIndexed { at, instruction ->
                        if (!asked(instruction, PAID_FOR, PAID_FOR_METHOD)) return@forEachIndexed

                        val flag = (at + 1 until minOf(at + WITHIN, instructions.size))
                            .firstOrNull { asked(instructions[it], FROM_AFAR, FROM_AFAR_METHOD) }

                        // A feature kept back from everyone is told by all three being asked
                        // together. One question on its own is guarding something else, which
                        // is not for this patch to answer.
                        if (alsoFromAfar != (flag != null)) return@forEachIndexed

                        method.replaceInstruction(at, yes)
                        answered++

                        if (flag == null) return@forEachIndexed

                        // **The flag is answered no, not yes.** It does not gate the feature:
                        // it arms the check after it, and `if-eqz` on a false flag jumps
                        // straight past that check to the branch that turns the feature on —
                        // which is how a real subscriber gets it today, since the flag is off
                        // for everyone. What follows a true flag is `isEmpty(the stored
                        // purchase token)`, and a patched copy has no token, so answering yes
                        // sends it to the branch that leaves the feature off. That is what hid
                        // `Select text from images` and `Paint user` in every release up to
                        // this one: the patch applied, reported success, and changed nothing a
                        // reader could see.
                        method.replaceInstruction(flag, no)
                        answered++

                        // The developer-account check after it is deliberately left alone: it
                        // is unreachable once the flag answers no, and pinning the flag is what
                        // keeps it unreachable even if Sync ever turns the flag on. It is still
                        // looked for, because its being there is what says the shape read out
                        // of the bytecode is the shape in front of us.
                        val theAccount =
                            (flag + 1 until minOf(flag + AND_THE_ACCOUNT_WITHIN, instructions.size))
                                .firstOrNull { about ->
                                    instructions[about].getReference<MethodReference>()?.name ==
                                            ASKS_ABOUT_THE_ACCOUNT &&
                                            about > 0 &&
                                            instructions[about - 1].getReference<StringReference>()
                                                ?.string == A_DEVELOPER_ACCOUNT
                                }
                        if (theAccount == null) {
                            throw PatchException(
                                "$where->$named asks the flag without asking about the " +
                                        "account after it, so what the flag means here is not " +
                                        "what this patch was written against",
                            )
                        }
                    }
                }

            return answered
        }

        KEPT_BACK_FROM_EVERYONE.forEach { (where, named) ->
            if (unlock(where, named, true) == 0) {
                throw PatchException("Nothing is kept back from everyone in $where->$named")
            }
        }

        BEHIND_THE_SUBSCRIPTION.forEach { (where, named) ->
            if (unlock(where, named, false) == 0) {
                throw PatchException("Nothing is behind the subscription in $where->$named")
            }
        }

        // The picture beside a previewed link is asked of Sync's own proxy, which refuses
        // everything. What answers instead reads the page and asks it what picture it names.
        Fingerprint(
            definingClass = PREVIEW_PICTURE_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // Paints are drawn once this patch has applied, so the list of them is worth offering.
        // Without it, `Lists of painted and tagged users` offers only the tags.
        Fingerprint(
            definingClass = "Lapp/morphe/extension/syncforreddit/ultra/PaintsAndTags;",
            name = "paintsAreDrawn",
        ).method.returnEarly(true)


        // *Restore purchases* is shown by the main screen's own fragment whatever the XML says,
        // so hiding it there is undone a moment later. Every one of that fragment's five
        // visibility calls is sent through a static of ours instead, which hides that row and
        // passes the rest through — the same shape and the same two registers, so no branch in
        // the method moves and nothing has to be worked out about what they hold.
        var sentThrough = 0
        mutableClassDefBy(THE_MAIN_SCREEN).methods
            .filter { it.name == BUILDS_THE_MAIN_SCREEN && it.implementation != null }
            .forEach { method ->
                method.implementation!!.instructions.toList().forEachIndexed { at, instruction ->
                    val called = instruction.getReference<MethodReference>()
                        ?: return@forEachIndexed
                    if (called.definingClass != SHOWS_A_ROW ||
                        called.name != SHOWS_A_ROW_METHOD
                    ) {
                        return@forEachIndexed
                    }
                    val call = instruction as FiveRegisterInstruction
                    method.replaceInstruction(
                        at,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                                "$EXTENSION_CLASS_DESCRIPTOR->$SHOW_ROOT_ROW_METHOD",
                    )
                    sentThrough++
                }
            }

        if (sentThrough == 0) {
            throw PatchException("The main settings screen shows none of its own rows")
        }

        // Showing a preview of a website asks all three and then asks the setting for it. Only
        // the setting is worth asking, so it is asked on its own.
        mutableClassDefBy(DECIDES_A_PREVIEW).methods
            .single { it.name == "a" && it.parameters.size == 1 && it.returnType == "Z" }
            .addInstructions(
                0,
                """
                invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$WEBSITE_PREVIEW_METHOD
                move-result v0
                return v0
                """
            )
    }
}
