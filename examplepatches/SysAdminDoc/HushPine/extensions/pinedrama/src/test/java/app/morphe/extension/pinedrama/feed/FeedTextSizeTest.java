/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.settings.PausedProcess;

import com.ss.android.ugc.aweme.main.MainActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/**
 * Drives the entry points the Feed text sizes patch calls from PineDrama's own description builder
 * and author row: the size goes in before PineDrama measures, and comes back out to PineDrama's
 * size on 0, on Pause and on a recycled cell.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "mdpi")
public class FeedTextSizeTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private int previousAuthor;
    private int previousDescription;

    @Before public void setUp() {
        FeedTextSize.resetForTests();
        PausedProcess.set(false);
        previousAuthor = Settings.FEED_AUTHOR_TEXT_SIZE.savedValue();
        previousDescription = Settings.FEED_DESCRIPTION_TEXT_SIZE.savedValue();
        Settings.FEED_AUTHOR_TEXT_SIZE.save(0);
        Settings.FEED_DESCRIPTION_TEXT_SIZE.save(0);
    }

    @After public void reset() {
        FeedTextSize.resetForTests();
        PausedProcess.set(false);
        Settings.FEED_AUTHOR_TEXT_SIZE.save(previousAuthor);
        Settings.FEED_DESCRIPTION_TEXT_SIZE.save(previousDescription);
    }

    /** The builder's own Paint takes the size, so PineDrama's line breaking measures at it. */
    @Test public void theDescriptionBuilderTakesTheSizeOnlyWhileOneIsSet() {
        try (var activity = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            View view = text(activity.get(), 16, "A description");
            Paint paint = new Paint();
            paint.setTextSize(11);
            assertFalse("PineDrama's size keeps PineDrama's cache", FeedTextSize.descriptionPaint(paint, view));
            assertEquals(11, paint.getTextSize(), 0);

            Settings.FEED_DESCRIPTION_TEXT_SIZE.save(24);
            assertTrue(FeedTextSize.descriptionPaint(paint, view));
            assertEquals(24, paint.getTextSize(), 0);

            PausedProcess.set(true);
            paint.setTextSize(11);
            assertFalse("Paused, the builder keeps PineDrama's size", FeedTextSize.descriptionPaint(paint, view));
            assertEquals(11, paint.getTextSize(), 0);
        }
    }

    @Test public void aTitleStoredByViewCreationReleasesTheOldTitleBeforeItsFirstBind() {
        try (var activity = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            final class Owner {
                TextView view;
                Object currentItem;
                int refreshes;
            }
            Owner owner = new Owner();
            FeedTextSize.nativeForTests = new FeedTextSize.Native() {
                @Override public View descriptionViewOf(Object value) { return null; }
                @Override public TextView authorViewOf(Object value) { return value == owner ? owner.view : null; }
                @Override public void resizeDescriptionBuilder(Object builder, View value) { }
                @Override public void refreshDescription(Object value) { }
                @Override public void refreshAuthor(Object value, Object item) {
                    owner.refreshes++;
                    owner.view.setText((CharSequence) item);
                }
            };
            TextView first = text(activity.get(), 17, "First creator");
            owner.view = first;
            owner.currentItem = "First creator";
            activity.get().setContentView(first);
            FeedTextSize.authorBinding(owner, owner.currentItem);
            FeedTextSize.authorOwnerBound(owner);
            // onViewCreated stores a new title; nothing has been bound into it yet.
            TextView created = text(activity.get(), 19, "");
            owner.view = created;
            activity.get().setContentView(created);
            FeedTextSize.authorOwnerBound(owner);
            Settings.FEED_AUTHOR_TEXT_SIZE.save(24);
            FeedTextSize.onSettingChanged();
            FeedTextSize.applyTo(activity.get());
            idle();
            assertEquals("The old title's item must not be bound into the new title", 0, owner.refreshes);
            assertEquals("", created.getText().toString());
            assertEquals(24, created.getTextSize(), 0);
            assertEquals("The released title returns to its native size", 17, first.getTextSize(), 0);
        }
    }

    @Test public void aReplacementDescriptionViewKeepsTheSizeItsOwnersLayoutsWereBuiltAt() {
        try (var activity = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            final class Owner {
                View view;
                int refreshes;
            }
            Owner owner = new Owner();
            FeedTextSize.nativeForTests = new FeedTextSize.Native() {
                @Override public View descriptionViewOf(Object value) { return value == owner ? owner.view : null; }
                @Override public TextView authorViewOf(Object value) { return null; }
                @Override public void resizeDescriptionBuilder(Object builder, View value) { }
                @Override public void refreshDescription(Object value) { owner.refreshes++; }
                @Override public void refreshAuthor(Object value, Object item) { }
            };
            View first = text(activity.get(), 16, "Built at 24");
            owner.view = first;
            activity.get().setContentView(first);
            Settings.FEED_DESCRIPTION_TEXT_SIZE.save(24);
            FeedTextSize.descriptionBuilder(owner, new Object());
            // Back to native while that View is detached, so no refresh reaches it.
            activity.get().setContentView(new android.widget.FrameLayout(activity.get()));
            Settings.FEED_DESCRIPTION_TEXT_SIZE.save(0);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals(0, owner.refreshes);
            View replacement = text(activity.get(), 16, "Reuses the cached layout");
            owner.view = replacement;
            activity.get().setContentView(replacement);
            assertFalse("Native size may use the cache on this dispatch", FeedTextSize.freshDescription(owner));
            FeedTextSize.applyTo(activity.get());
            assertEquals("The layout cached at 24 must be rebuilt at the native size", 1, owner.refreshes);
        }
    }

    @Test public void aRecycledAuthorOwnerCannotBindItsOldItemIntoItsReplacementTitle() {
        try (var activity = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            final class Owner {
                TextView view;
                Object currentItem;
                int refreshes;
                void bind() {
                    FeedTextSize.authorBinding(this, currentItem);
                    view.setText((CharSequence) currentItem);
                    FeedTextSize.authorOwnerBound(this);
                }
            }
            Owner owner = new Owner();
            FeedTextSize.nativeForTests = new FeedTextSize.Native() {
                @Override public View descriptionViewOf(Object value) { return null; }
                @Override public TextView authorViewOf(Object value) { return value == owner ? owner.view : null; }
                @Override public void resizeDescriptionBuilder(Object builder, View value) { }
                @Override public void refreshDescription(Object value) { }
                @Override public void refreshAuthor(Object value, Object item) {
                    assertSame("A stale title must never rebind the replacement owner's old item", owner.currentItem, item);
                    owner.refreshes++;
                    owner.bind();
                }
            };
            TextView first = text(activity.get(), 17, "First creator");
            owner.view = first;
            owner.currentItem = "First creator";
            activity.get().setContentView(first);
            owner.bind();
            TextView replacement = text(activity.get(), 19, "Second creator");
            owner.view = replacement;
            owner.currentItem = "Second creator";
            activity.get().setContentView(replacement);
            owner.bind();
            assertFalse(first.isAttachedToWindow());
            Settings.FEED_AUTHOR_TEXT_SIZE.save(24);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals(1, owner.refreshes);
            assertEquals("Second creator", replacement.getText().toString());
            assertEquals(24, replacement.getTextSize(), 0);
            assertEquals("The replaced title returns to its native size", 17, first.getTextSize(), 0);
            Settings.FEED_AUTHOR_TEXT_SIZE.save(0);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals(19, replacement.getTextSize(), 0);
            assertEquals("Second creator", replacement.getText().toString());
        }
    }

    /** The name and the post date beside it, owned by one row the way PineDrama's author owner holds them. */
    private static final class AuthorRow {
        TextView name;
        TextView date;
        Object item;
        int binds;
        float measuredDate;

        void bind() {
            FeedTextSize.authorBinding(this, item);
            // Models the native binder measuring the date beside the name before setText.
            measuredDate = date.getPaint().getTextSize();
            binds++;
            name.setText((CharSequence) item);
            FeedTextSize.authorOwnerBound(this);
        }

        FeedTextSize.Native stand() {
            AuthorRow row = this;
            return new FeedTextSize.Native() {
                @Override public View descriptionViewOf(Object value) { return null; }
                @Override public TextView authorViewOf(Object value) { return value == row ? row.name : null; }
                @Override public TextView postDateViewOf(Object value) { return value == row ? row.date : null; }
                @Override public void resizeDescriptionBuilder(Object builder, View value) { }
                @Override public void refreshDescription(Object value) { }
                @Override public void refreshAuthor(Object value, Object bound) { assertSame(row.item, bound); row.bind(); }
            };
        }

        void showIn(Activity activity) {
            LinearLayout root = new LinearLayout(activity);
            root.addView(name);
            root.addView(date);
            activity.setContentView(root);
        }
    }

    @Test public void thePostDateFollowsTheAuthorSizeAndKeepsItsTextSpansAndVisibility() {
        try (var activity = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            AuthorRow row = new AuthorRow();
            row.name = text(activity.get(), 17, "Initial name");
            row.date = text(activity.get(), 17, "");
            SpannableString posted = new SpannableString("2d ago");
            StyleSpan weight = new StyleSpan(Typeface.BOLD);
            posted.setSpan(weight, 0, posted.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            row.date.setText(posted);
            CharSequence nativeDate = row.date.getText();
            row.date.setVisibility(View.VISIBLE);
            row.item = "A creator";
            row.showIn(activity.get());
            FeedTextSize.nativeForTests = row.stand();
            row.bind();
            assertEquals(17, row.date.getTextSize(), 0);

            Settings.FEED_DESCRIPTION_TEXT_SIZE.save(40);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals("The description size leaves the date alone", 17, row.date.getTextSize(), 0);

            Settings.FEED_AUTHOR_TEXT_SIZE.save(32);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals(32, row.name.getTextSize(), 0);
            assertEquals(32, row.date.getTextSize(), 0);
            assertEquals("The native measurement sees the date's new size", 32, row.measuredDate, 0);
            assertEquals("Only the name's entry rebinds the row", 2, row.binds);
            assertSame(nativeDate, row.date.getText());
            assertSame(weight, ((Spanned) row.date.getText()).getSpans(0, nativeDate.length(), StyleSpan.class)[0]);
            assertEquals(View.VISIBLE, row.date.getVisibility());

            // PineDrama sets the date's font again when its text changes; the next pass sizes it back.
            row.date.setTextSize(TypedValue.COMPLEX_UNIT_PX, 15);
            FeedTextSize.applyTo(activity.get());
            assertEquals(32, row.date.getTextSize(), 0);

            PausedProcess.set(true);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals("Paused, the date is PineDrama's latest size", 15, row.date.getTextSize(), 0);
            assertEquals(17, row.name.getTextSize(), 0);
            PausedProcess.set(false);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals(32, row.date.getTextSize(), 0);

            Settings.FEED_AUTHOR_TEXT_SIZE.save(0);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals(15, row.date.getTextSize(), 0);
            assertEquals(17, row.name.getTextSize(), 0);
            assertSame(nativeDate, row.date.getText());
        }
    }

    @Test public void aRecycledRowReleasesItsOldPostDate() {
        try (var activity = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            AuthorRow row = new AuthorRow();
            row.name = text(activity.get(), 17, "First creator");
            row.date = text(activity.get(), 13, "1d ago");
            row.item = "First creator";
            row.showIn(activity.get());
            FeedTextSize.nativeForTests = row.stand();
            Settings.FEED_AUTHOR_TEXT_SIZE.save(24);
            row.bind();
            assertEquals(24, row.date.getTextSize(), 0);
            TextView firstDate = row.date;

            // The owner is reused for another cell: onViewCreated stores a new name and date.
            row.name = text(activity.get(), 19, "");
            row.date = text(activity.get(), 14, "");
            row.showIn(activity.get());
            FeedTextSize.authorOwnerBound(row);
            assertEquals("The released date returns to its native size", 13, firstDate.getTextSize(), 0);
            assertEquals(24, row.date.getTextSize(), 0);

            row.item = "Second creator";
            row.bind();
            Settings.FEED_AUTHOR_TEXT_SIZE.save(30);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals(30, row.date.getTextSize(), 0);
            assertEquals("A released date is never sized again", 13, firstDate.getTextSize(), 0);
            Settings.FEED_AUTHOR_TEXT_SIZE.save(0);
            FeedTextSize.onSettingChanged();
            idle();
            assertEquals(14, row.date.getTextSize(), 0);
        }
    }

    private static TextView text(Activity activity, int size, String label) {
        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        return text;
    }

    private static void idle() { Shadows.shadowOf(Looper.getMainLooper()).idle(); }
}
