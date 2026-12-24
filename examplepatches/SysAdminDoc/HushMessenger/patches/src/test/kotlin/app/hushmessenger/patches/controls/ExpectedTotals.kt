package app.hushmessenger.patches.controls

/**
 * Catalog-wide totals the tests check, kept in one place so a new control changes one file. They're set by hand on
 * purpose: a control that drops out or a hook set that changes size has to show up here as a failing test.
 */
internal object ExpectedTotals {
    /** Settings controls, each its own patch. */
    const val CONTROLS = 133
    /** Controls whose description sends people to HushMessenger settings > Controls. */
    const val DIRECTED_CONTROLS = 132
    /** Controls declared through controlPatch, whose injection HookInjectionReplayTest replays on the real builds. */
    const val REPLAYED_CONTROLS = 128
    /**
     * Hook methods per 591 build, as many as 590 had: 591 picks Roboto in three places (590: one), shows its growth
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
     * Messenger's queued lookup of an encrypted chat's new media (#70).
     */
    const val HOOKS_591 = 381
    /** The complete synthetic discovery fixture, one method per expected hook. */
    const val DISCOVERY_FIXTURE_HOOKS = 347
}
