package app.morphe.extension.syncforreddit.settings;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Every setting this bundle adds, gathered in one place.
 *
 * <p><b>Gathered, not moved.</b> Each row still sits where a reader would look for it — the
 * floating button's with the button's, the comments' with the comments' — because that is where
 * somebody who is not thinking about patches will find it. This screen is a second way in, for
 * somebody who is: a reader cannot otherwise tell which rows came from a patch, which is hard to
 * manage and hard to turn off while diagnosing something. Asked for as issue #65.
 *
 * <p><b>The same key in two places is one setting.</b> A preference is backed by its key rather
 * than by the row drawn for it, so a copy on this screen reads and writes exactly what the
 * original does and the two can never disagree. It also costs nothing in a backup: Sync's own
 * Backup walks {@code SharedPreferences.getAll()} rather than the preference tree, so a
 * duplicated row adds no key to what is written out.
 *
 * <p><b>The screens are generated from the rows that were actually injected</b>, after every
 * other patch has run, and grouped the way the patches themselves asked — see the patch. Nothing
 * here is written down twice, so a row added, renamed or dropped by some other patch turns up
 * here, or stops turning up here, without anybody remembering to say so.
 *
 * @noinspection unused
 */
public class SyncUpScreen extends pa.d {
    /**
     * The screen's own number, which has to match what the patch writes into the resources.
     *
     * <p><b>And has to be one nothing else answers.</b> 8100 was taken: the translation screen
     * already answers to it, and the lookup hands back whichever screen answers first — so the
     * row at the top of the settings opened the translation screen, which is a thing to measure
     * rather than to reason about. The numbers in use are 8000 here and 8001 upwards for the
     * groups below it, 8100 for translation, 8200-8213 for the redirects, and 8220 and 8230 for
     * the mirrors.
     */
    private static final int OURS = 8000;

    private static final String THE_XML = "sync_up_all";

    private static final String THE_TITLE = "Sync Up";

    /** Where the names of the grouped screens are, written by the patch in the same order. */
    private static final String THE_TITLES = "sync_up_group_titles";

    /**
     * A screen for each group, as a class of its own.
     *
     * <p><b>Each has to be its own class.</b> Androidx rebuilds a fragment from its class name
     * when the screen rotates or the activity comes back, and nothing looks the id up again at
     * that point — so one class told which group it was would come back not knowing and load
     * the wrong rows. There are more here than any build has needed; the patch fails rather
     * than writing a group it has no screen for.
     */
    private static final Class<?>[] GROUPS = {
            Group1.class, Group2.class, Group3.class, Group4.class,
            Group5.class, Group6.class, Group7.class, Group8.class,
            Group9.class, Group10.class, Group11.class, Group12.class,
    };

    /** @return How many groups this build can carry, which the patch is held to. */
    public static int mostGroups() {
        return GROUPS.length;
    }

    /** @return The screen for this id, or null for every other, so Sync carries on. */
    @Nullable
    public static pa.d screenFor(int screen) {
        if (screen == OURS) {
            return new SyncUpScreen();
        }
        int which = screen - OURS - 1;
        if (which < 0 || which >= GROUPS.length) {
            return null;
        }
        try {
            return (pa.d) GROUPS[which].newInstance();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "sync up: could not open group " + screen + ": " + ex);
            return null;
        }
    }

    /** @return The name at the top of it, or null where the id is not ours. */
    @Nullable
    public static String titleFor(int screen) {
        if (screen == OURS) {
            return THE_TITLE;
        }
        int which = screen - OURS - 1;
        if (which < 0 || which >= GROUPS.length) {
            return null;
        }
        try {
            Context context = Utils.getContext();
            int array = ResourceUtils.getIdentifier(ResourceType.ARRAY, THE_TITLES);
            String[] titles = context.getResources().getStringArray(array);
            return which < titles.length ? titles[which] : THE_TITLE;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "sync up: could not name group " + screen + ": " + ex);
            return THE_TITLE;
        }
    }

    /** @return Which group this screen is, nought being the gathered screen itself. */
    protected int which() {
        return 0;
    }

    @Override
    public void C3(Bundle state, String rootKey) {
        int at = which();
        String xml = at == 0 ? THE_XML : THE_XML + "_group_" + at;
        t3(ResourceUtils.getIdentifier(ResourceType.XML, xml));
        super.C3(state, rootKey);
    }

    /** @noinspection unused */
    public static final class Group1 extends SyncUpScreen {
        @Override protected int which() { return 1; }
    }

    /** @noinspection unused */
    public static final class Group2 extends SyncUpScreen {
        @Override protected int which() { return 2; }
    }

    /** @noinspection unused */
    public static final class Group3 extends SyncUpScreen {
        @Override protected int which() { return 3; }
    }

    /** @noinspection unused */
    public static final class Group4 extends SyncUpScreen {
        @Override protected int which() { return 4; }
    }

    /** @noinspection unused */
    public static final class Group5 extends SyncUpScreen {
        @Override protected int which() { return 5; }
    }

    /** @noinspection unused */
    public static final class Group6 extends SyncUpScreen {
        @Override protected int which() { return 6; }
    }

    /** @noinspection unused */
    public static final class Group7 extends SyncUpScreen {
        @Override protected int which() { return 7; }
    }

    /** @noinspection unused */
    public static final class Group8 extends SyncUpScreen {
        @Override protected int which() { return 8; }
    }

    /** @noinspection unused */
    public static final class Group9 extends SyncUpScreen {
        @Override protected int which() { return 9; }
    }

    /** @noinspection unused */
    public static final class Group10 extends SyncUpScreen {
        @Override protected int which() { return 10; }
    }

    /** @noinspection unused */
    public static final class Group11 extends SyncUpScreen {
        @Override protected int which() { return 11; }
    }

    /** @noinspection unused */
    public static final class Group12 extends SyncUpScreen {
        @Override protected int which() { return 12; }
    }
}
