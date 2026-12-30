package app.morphe.extension.tiktok.plus.social;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import com.ss.android.ugc.aweme.im.contacts.api.model.IMUser;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class SocialToolsTest {
    private static final long NOW = 1_800_000_000_000L;
    private Context context;

    @Before public void setup() {
        context = RuntimeEnvironment.getApplication();
        ShareLedger.clear(context);
    }

    @After public void cleanup() {
        SocialTools.clear(context);
    }

    private static class BasePackage {
        private final String itemType;
        private final String identifier;
        BasePackage(String type, String id) {
            itemType = type;
            identifier = id;
        }
    }

    private static final class TestPackage extends BasePackage {
        TestPackage(String type, String id) { super(type, id); }
    }

    private static final class Panel {
        private final TestPackage LL;
        Panel(String type, String id) { LL = new TestPackage(type, id); }
    }

    @Test public void onlyNativeVideoSharesCanProvideTheSheetVideo() {
        assertEquals("98123", ShareContacts.videoFromPanel(new Panel("aweme", "98123")));
        assertEquals("98765", ShareContacts.videoFromPanel(new Panel("video", "98765")));
        assertEquals("", ShareContacts.videoFromPanel(new Panel("user", "123")));
        assertEquals("", ShareContacts.videoFromPanel(new Panel("music", "123")));
        assertEquals("", ShareContacts.videoFromPanel(new Panel("video", "0")));
        assertEquals("", ShareContacts.videoFromPanel(new Panel("aweme", null)));
        assertEquals("", ShareContacts.videoFromPanel(new Object()));
    }

    private GuardBadge guardRow(FrameLayout root, View row) {
        SocialTools.Session screen = new SocialTools.Session(root, false, true, "999");
        screen.recipient(row, null, false);
        screen.finish();
        assertEquals(1, screen.retained.size());
        return screen.retained.iterator().next();
    }

    private static void simulateRelease(GuardBadge badge) throws ReflectiveOperationException {
        // BlueTools.nativeAccount is only injected into an actual patched app.
        java.lang.reflect.Field deadline = GuardBadge.class.getDeclaredField("releaseAt");
        deadline.setAccessible(true);
        deadline.setLong(badge, Long.MAX_VALUE);
        badge.setVisibility(View.INVISIBLE);
    }

    @Test public void guardAloneRearmsOnRecycledContactsEvenWithoutVideo() throws Exception {
        SocialTools.useAccount(context, "101");
        FrameLayout root = new FrameLayout(context);
        Button row = new Button(context);
        root.addView(row);
        row.setClickable(true);
        row.layout(0, 0, 100, 100);
        Panel profile = new Panel("user", "123");
        IMUser first = new IMUser("one"), second = new IMUser("two");
        ShareContacts.bind(row, first, profile);
        GuardBadge badge = guardRow(root, row);
        simulateRelease(badge);
        assertSame(badge, guardRow(root, row));
        ShareContacts.bind(row, second, profile);
        assertEquals(View.VISIBLE, badge.getVisibility());
        GuardBadge next = guardRow(root, row);
        assertNotSame(badge, next);
        assertNull(badge.getParent());
        assertSame(root, next.getParent());
        assertEquals("", ShareLedger.summary(context, "101", "999", NOW));
        simulateRelease(next);
        ShareContacts.bind(row, null, null);
        assertEquals(View.VISIBLE, next.getVisibility());
    }

    @Test public void onlyButtonsInsideTheReboundRecipientAreRearmed() throws Exception {
        FrameLayout row = new FrameLayout(context);
        FrameLayout inner = new FrameLayout(context);
        Button send = new Button(context);
        row.addView(inner);
        inner.addView(send);
        GuardBadge badge = new GuardBadge(context, send, GuardBadge.CONFIRM, "Confirm",
                "Example", "102", "video/u:one", Color.BLUE);
        simulateRelease(badge);
        badge.recipientRebound(new FrameLayout(context));
        assertEquals(View.INVISIBLE, badge.getVisibility());
        badge.recipientRebound(row);
        assertEquals(View.VISIBLE, badge.getVisibility());
    }

    @Test public void preferencesRefreshKeepsBindingsUntilAccountChanges() {
        SocialTools.useAccount(context, "103");
        FrameLayout root = new FrameLayout(context);
        Button row = new Button(context);
        root.addView(row);
        row.setClickable(true);
        row.layout(0, 0, 100, 100);
        IMUser contact = new IMUser("one");
        ShareContacts.bind(row, contact, new Panel("aweme", "98123"));
        GuardBadge original = guardRow(root, row);
        context.getSharedPreferences("blueit_account_guard_v1", Context.MODE_PRIVATE).edit()
                .putString(ShareLedger.key("103") + ".alias", "New label").apply();
        SocialTools.optionsChanged();
        assertNull(original.getParent());
        SocialTools.useAccount(context, "103");
        assertSame(contact, ShareContacts.bound(row));
        assertEquals("98123", ShareContacts.video(row, ""));
        assertEquals("Confirm · New label", guardRow(root, row).getContentDescription());
        SocialTools.useAccount(context, "104");
        assertTrue(ShareContacts.rows().isEmpty());
        assertEquals("", ShareContacts.video(row, ""));
    }

    @Test public void actualSendIsRequiredAndOnlyUpdatesTheBoundRecipient() {
        PendingShares pending = new PendingShares();
        Object user = new Object();
        pending.observe(user, "owner", "video", "u:one", 250L);
        assertNull(pending.confirmed(user, "owner", "u:one", false, 260L));
        assertNull(pending.confirmed(user, "other", "u:one", true, 265L));
        assertNull(pending.confirmed(user, "owner", "u:other", true, 265L));
        assertNull(pending.confirmed(new Object(), "owner", "u:one", true, 265L));
        assertEquals("video", pending.confirmed(user, "owner", "u:one", true, 270L));
        assertNull(pending.confirmed(user, "owner", "u:one", true, 275L));
    }

    @Test public void oldOrAmbiguousShareSheetNeverAttributesSuccessToAnotherVideo() {
        PendingShares pending = new PendingShares();
        Object user = new Object();
        pending.observe(user, "owner", "video1", "u:one", 100L);
        pending.observe(user, "owner", "video2", "u:one", 110L);
        assertNull(pending.confirmed(user, "owner", "u:one", true, 160L));
        assertNull(pending.confirmed(user, "owner", "u:one", true, 110L + PendingShares.TTL));
        pending.reset();
        pending.observe(user, "owner", "video3", "u:one", 550L);
        pending.observe(user, "owner2", "video4", "u:one", 560L);
        assertNull(pending.confirmed(user, "owner", "u:one", true, 570L));
    }

    @Test public void videoSummaryCountsOnlyDistinctConfirmedRecipientsForTheActiveAccount() {
        ShareLedger.sent(context, "account", "movie", "u:one", NOW);
        ShareLedger.sent(context, "account", "movie", "u:one", NOW + 100);
        ShareLedger.sent(context, "account", "movie", "g:two", NOW);
        ShareLedger.sent(context, "other", "movie", "u:one", NOW);
        assertEquals("Sent now · 2 recipients", ShareLedger.summary(context, "account", "movie", NOW + 200));
        assertEquals("Sent now · 1 recipient", ShareLedger.summary(context, "other", "movie", NOW + 200));
        assertEquals("", ShareLedger.summary(context, "other", "unknown", NOW + 200));
        assertEquals("", ShareLedger.summary(context, "account", "movie", NOW + ShareLedger.RETENTION + 200));
    }

    @Test public void localIndexIsPrivateAndScopedByAccountVideoAndRecipient() {
        ShareLedger.sent(context, "account", "movie", "u:recipient", NOW);
        assertEquals(NOW, ShareLedger.last(context, "account", "movie", "u:recipient", NOW));
        assertEquals(0, ShareLedger.last(context, "account", "movie", "g:recipient", NOW));
        assertEquals(0, ShareLedger.last(context, "another", "movie", "u:recipient", NOW));
        assertEquals(0, ShareLedger.last(context, "account", "other", "u:recipient", NOW));
        ShareLedger.sent(context, "", "movie", "u:recipient", NOW);
        ShareLedger.sent(context, "account", null, "u:recipient", NOW);
        ShareLedger.sent(context, "account", "movie", "0", NOW);
        SharedPreferences prefs = context.getSharedPreferences("blueit_share_history_v1", Context.MODE_PRIVATE);
        assertEquals(1, prefs.getAll().size());
        String key = prefs.getAll().keySet().iterator().next();
        assertFalse(key.contains("account"));
        assertFalse(key.contains("movie"));
        assertFalse(key.contains("recipient"));
        assertEquals(NOW, prefs.getLong(key, 0));
        assertEquals(0, ShareLedger.last(context, "account", "movie", "u:recipient", NOW + ShareLedger.RETENTION));
        ShareLedger.prune(context, NOW + ShareLedger.RETENTION);
        assertTrue(prefs.getAll().isEmpty());
    }

    @Test public void boundedLedgerDropsOldestAndCanBeCleared() {
        SharedPreferences prefs = context.getSharedPreferences("blueit_share_history_v1", Context.MODE_PRIVATE);
        SharedPreferences.Editor seed = prefs.edit();
        for (int i = 0; i < ShareLedger.CAPACITY; i++) seed.putLong("entry" + i, NOW + i);
        seed.apply();
        ShareLedger.sent(context, "a", "m", "u:r", NOW + 1001L);
        assertFalse(prefs.contains("entry0"));
        assertTrue(prefs.contains("entry1"));
        assertEquals(ShareLedger.CAPACITY, prefs.getAll().size());
        SocialTools.clear(context);
        assertTrue(prefs.getAll().isEmpty());
    }

    @Test public void relativeTimesAndFixedControlLabels() {
        assertEquals("Sent now", ShareLedger.relative(NOW, NOW));
        assertEquals("Sent 5m ago", ShareLedger.relative(NOW, NOW + 300_000L));
        assertEquals("Sent 3d ago", ShareLedger.relative(NOW, NOW + 3 * ShareLedger.DAY));
        assertEquals("", ShareLedger.relative(NOW, NOW - 1));
        assertTrue(SocialTools.actionLabel("senden (2)", true));
        assertTrue(SocialTools.actionLabel("post", false));
        assertFalse(SocialTools.actionLabel("sent", true));
        assertFalse(SocialTools.actionLabel("post", true));
        assertFalse(SocialTools.actionLabel("do not send", true));
    }

    @Test public void accountBadgeNeverInvokesOrReplacesNativeListener() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout root = new FrameLayout(activity);
        activity.setContentView(root);
        Button button = new Button(activity);
        final int[] count = {0};
        button.setOnClickListener(v -> count[0]++);
        root.addView(button);
        root.layout(0, 0, 400, 800);
        button.layout(20, 200, 190, 275);
        GuardBadge badge = new GuardBadge(activity, button, GuardBadge.CONFIRM, "Confirm",
                "Example", "inactive-account", "post", Color.BLUE);
        badge.install(root);
        assertEquals(root, badge.getParent());
        badge.performClick();
        assertEquals(0, count[0]);
        badge.remove();
        assertTrue(button.isEnabled());
        button.performClick();
        assertEquals(1, count[0]);
    }
}
