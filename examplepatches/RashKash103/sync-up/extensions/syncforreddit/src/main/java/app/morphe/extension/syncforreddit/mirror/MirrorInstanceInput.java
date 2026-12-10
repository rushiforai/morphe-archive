package app.morphe.extension.syncforreddit.mirror;

import androidx.fragment.app.FragmentManager;

import com.laurencedawson.reddit_sync.ui.fragment_dialogs.bottom.material_dialogs.base.AbstractInputDialogBottomSheet;

import app.morphe.extension.shared.Logger;

/**
 * Asking for the address of the instance the reader runs, in Sync's own sheet.
 *
 * <p>A subclass of the panel Sync types one thing into, so the box is the app's rather than
 * ours — the same field, button and keyboard behaviour as its own <i>Report</i> box.
 *
 * <p><b>It must stay public with a public no-argument constructor.</b> Sync's sheet helper
 * builds a sheet with {@code Class.newInstance()}, and androidx rebuilds a fragment from its
 * class name after the process has been away. The patch checks both before injecting anything.
 *
 * <p>Which site it is asking about therefore travels in the sheet's own arguments — a static
 * would not survive that rebuild — as the site's key prefix, looked up again here.
 *
 * @noinspection unused
 */
public final class MirrorInstanceInput extends AbstractInputDialogBottomSheet {
    /** Required: a public no-argument constructor is how Sync's helper builds a sheet. */
    public MirrorInstanceInput() {}

    /** What to run once this has saved, for whatever put it up. One at a time, as above. */
    private static Runnable afterwards;

    /** Shows it, the way Sync shows every one of its own sheets. */
    public static void show(FragmentManager manager, MirrorSite site, Runnable then) {
        // A field holding a secret is not put on a screen that is being recorded.
        if (app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.refuseEditing(null)) {
            return;
        }
        afterwards = then;
        s9.g.g(MirrorInstanceInput.class, manager, site.keyPrefix());
    }

    private MirrorSite site() {
        return MirrorSites.byPrefix(V3());
    }

    public String getTitle() {
        MirrorSite site = site();
        return "Your " + (site == null ? "instance" : site.frontEnd());
    }

    public String b() {
        return "Save";
    }

    public String c() {
        return "Address of the instance you host";
    }

    /**
     * Called once the sheet is built, which is where the field is given what is already set.
     *
     * <p>The row beneath says what is set, so a reader opening this to change a port should not
     * have to type the whole address again — and pressing <i>Save</i> over an empty field would
     * clear it, since an empty address is how a site is turned off.
     */
    @Override
    public void E4() {
        MirrorSite site = site();
        String set = site == null ? null : MirrorAddress.instance(site);
        if (set != null && !set.isEmpty()) {
            H4(set);
        }
    }

    @Override
    public void F4(String typed) {
        try {
            MirrorSite site = site();
            if (site != null) {
                // Emptied on purpose is how a site is turned off again, so nothing is rejected
                // here: an address that cannot be one is stored as nothing at all.
                MirrorAddress.setInstance(site, typed);
                String set = MirrorAddress.instance(site);
                Logger.printInfo(() -> "mirror: the reader "
                        + (set == null ? "cleared " : "set ") + site.frontEnd());
            }
            told();
            x3();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirror: could not save the instance: " + ex);
            told();
            x3();
        }
    }

    /** Tells whoever put the sheet up, once, so a screen behind it can say what is set now. */
    private static void told() {
        Runnable what = afterwards;
        afterwards = null;
        if (what == null) {
            return;
        }
        try {
            what.run();
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: nothing to tell about the address: " + ex);
        }
    }
}
