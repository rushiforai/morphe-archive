package app.hushmessenger.patches.controls

/**
 * Catalog-wide totals the tests check, kept in one place so a new control changes one file. They're set by hand on
 * purpose: a control that drops out or a hook set that changes size has to show up here as a failing test.
 */
internal object ExpectedTotals {
    /** Settings controls, each its own patch. */
    const val CONTROLS = 169
    /** Controls whose description sends people to HushMessenger settings > Controls. */
    const val DIRECTED_CONTROLS = 168
    /** Controls declared through controlPatch, whose injection HookInjectionReplayTest replays on the real builds. */
    const val REPLAYED_CONTROLS = 164
    /**
     * Hook methods per 591 build, not counting Keep the old icons, whose 14 or 15 follow where Redex copied one flag read
     * (#386), as many as 590 had: 591 picks Roboto in three places (590: one), shows its growth
     * banners from one gate (590: two) and has no Turn off row left on the storage page (590: one). 590 reads the emoji drawer flag in one instance getter the renderer calls
     * straight (589: three readers). 589 read the inbox search icon flag in one shared getter (588: five readers), added
     * a static builder to the instant capture (588: one hook) and hooked six message row classes for each of the two
     * unsent marks, its constructor-less rows included (588: three each), as 590 does. Three hold back the active status (#243), one picks how a sent video
     * draws (#104), one opens the chat sounds (#224), five send the words before a photo the editor sends by itself
     * or hands back, the attachment chip's editor included (#236), two send a preview card's TikTok and Instagram links past the link player (#246), one holds the first send to someone who isn't a friend (#207), eight hand
     * Remove contact the four contact menus' rows and taps (#253), four read the flags that move the chat bar's
     * buttons into the + menu (#241), and four keep a screen recording out of the bubble's and Instants sheet's window
     * locks and the recording notices (#262), one answers the flag that picks the Menu tab over the side menu (#207),
     * six gate the Customize button on the six kinds of chat details page (#207), one gives an encrypted chat's video
     * or voice clip the in-app address a picture gets (#239), and three add Select all to the bar you get while picking
     * chats: the selection broadcast, the bar's button list and its tap handler (#207), and four add Pick more to the
     * Unsend dialog: its params, its middle button, and the unsend's success and failure (#207), and one answers the
     * games gate a video call asks before it offers games (#265), and one hands the keyboard check a bubble's own
     * height (#249), and one hands the log an encrypted chat's looked-up media address (#239), and one hands the log
     * Messenger's queued lookup of an encrypted chat's new media (#70), and one quiets the chat heads notice before the
     * tray starts its service with it (#410), and one counts the chat list's new messages line from a read on this
     * phone (#395), and one lets a press ready the chat preview (#294), and one keeps Add people off the call screen
     * (#304), and two ask before Call again on a call bubble calls back (#310), and one starts the next voice message
     * when one finishes (#309), and three keep a voice message playing once its screen closes: the voice player manager's pause and its stop, and a bubble's pause (#308), and three take the
     * quick reaction button off the message box (#329), and one hands Jump to the chat's read point (#312), and two
     * answer Messenger's plugin gate and the search bar's QR code check (#207), and two add Select all to Delete
     * messages: the circle tap's call and the Delete bar's event handler (#207), and one adds a + to the story reaction
     * row (#359), and one rounds or squares the chat bubbles' corners (#299), and one hands the chat list's time to the
     * extension right after Messenger writes it (#372), and three give the Status screen the longer note limit: its text
     * box and the two places its view model builds the screen state (#405), and five read Litho's visible rect in its
     * mounting views, so a tile of the smaller stories row mounts its name (#240), and one answers the second flag of
     * the redesigned emoji drawer (#348), and one more for Send Instants from your gallery, which now holds the shutter
     * and gates the photo's sender where it used to answer at the capture callback (#375), and one hands the browser
     * launcher's reason check, which a link card takes, the Open web links externally answer (#358), and two pass the
     * Facebook app hand-off in the chat link opener and the Facebook links helper through the person's link choices
     * (#415), and one more hands an HD photo's JPEG quality to the extension (#324), and one holds back an Instant's
     * seen (#331), and two hand the reaction bar's Mailbox and encrypted senders over, so a reaction shows Seen (#287),
     * and one hands the log a voice message's clip from its chat's voice bubble (#239), and two take a photo's details
     * out: the resizer's tag save, and the transcode config Send photos at original quality hooks too (#276), and two
     * more for the chat sounds: the stream a prepared sound plays on, and the open chat's delivery receipt (#224), and
     * one keeps typed emoticons as text at Messenger's table of typed faces (#306), and one sends the gallery tray's
     * words ahead of its photos (#195), and two keep a chat's recent themes: the theme delta handler's call once the
     * chat's new theme is built, and the theme picker's list on its way in (#282), and one asks the extension before
     * the chat's forward screen opens (#398), and one hands Pin more chats the chat list's time, from the method the
     * exact times hook writes it in (#422), and one hands the push token registration's notifications answers to Log
     * chats that don't notify (#377), and one hands the SDK text binder's send params to Send every message with an
     * effect (#438), and one more hands the chat list's time to the extension where the chat row writes it itself, when
     * Messenger's flag skips the timestamp plugin (#372), and one hands the Calls list's call sheet to the extension as
     * its view is made, for Find recordings in Calls and chats (#443), and three put the chat folders in the inbox tabs:
     * the row's chip list, its tap listener and the binder's lookup of the chip to light (#447), and one asks the
     * extension at the top of the in-app browser strategy whether the Facebook app takes a Facebook link (#450), and one
     * hands each chat row's snippet and its thread to Chat tags right after the snippet plugins answer (#448), and one
     * hands the Instants shutter ring to the extension as it's laid out, for the gallery button beside it (#427), and
     * one hands MailboxSendBinder's call to the binder it picked to Log messages you send (#441), and one starts the
     * round button some composers draw the quick reaction in, so a hidden one takes its circle with it (#439).
     */
    const val HOOKS_591 = 442
    /** The complete synthetic discovery fixture, one method per expected hook. */
    const val DISCOVERY_FIXTURE_HOOKS = 403
}
