/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowSettings;

/** Issue #252: the "Pick Any Emoji" sheet inside chat heads and its heavy look inside chats. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class EmojiReactionDialogRobolectricTest {

    @Test
    public void opensAsAnOverlayWindowFromAChatHead() {
        // A chat head draws its reaction bar from Zalo's service, so no Activity is behind it,
        // and chat heads only run with the "display over other apps" permission granted.
        ShadowSettings.setCanDrawOverlays(true);
        Context chatHead = new ContextThemeWrapper(RuntimeEnvironment.getApplication(), 0);

        EmojiReactionDialog.show(chatHead, true, true, emoji -> { });

        assertEquals(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, shownWindow().type);
    }

    @Test
    public void staysAnOrdinaryAppDialogInsideAChat() {
        Activity chat = Robolectric.buildActivity(Activity.class).setup().get();
        Context pickerContext = new ContextThemeWrapper(chat, 0);

        EmojiReactionDialog.show(pickerContext, true, true, emoji -> { });

        assertEquals(WindowManager.LayoutParams.TYPE_APPLICATION, shownWindow().type);
    }

    @Test
    public void keepsTheChatBehindBrightAndSharp() {
        Activity chat = Robolectric.buildActivity(Activity.class).setup().get();

        EmojiReactionDialog.show(chat, true, true, emoji -> { });

        WindowManager.LayoutParams window = shownWindow();
        assertEquals("chat behind must not be blurred",
            0, window.flags & WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        assertTrue("dim amount was " + window.dimAmount, window.dimAmount <= 0.1f);
    }

    @Test
    public void emojiGridSpreadsAcrossTheWholePanelWidth() {
        Activity chat = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout content = new LinearLayout(chat);
        content.setOrientation(LinearLayout.VERTICAL);

        EmojiReactionDialog.addSection(content, chat, true, "Phổ biến",
            Arrays.asList("🔥", "💀", "😭", "🤣", "🥹", "😍"), emoji -> { });
        int width = 1000;
        content.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        content.layout(0, 0, width, content.getMeasuredHeight());

        ViewGroup grid = (ViewGroup) content.getChildAt(1);
        View lastInRow = grid.getChildAt(5);
        assertTrue("last emoji ends at " + lastInRow.getRight() + " of " + width,
            lastInRow.getRight() >= width - 6);
    }

    @Test
    public void shortRecentRowKeepsTheSameColumnsAsFullRows() {
        Activity chat = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout content = new LinearLayout(chat);
        content.setOrientation(LinearLayout.VERTICAL);

        EmojiReactionDialog.addSection(content, chat, true, "Gần đây",
            Arrays.asList("🥹", "🌝", "🤩", "🤣"), emoji -> { });
        int width = 1200;
        content.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        content.layout(0, 0, width, content.getMeasuredHeight());

        ViewGroup grid = (ViewGroup) content.getChildAt(1);
        View fourth = grid.getChildAt(3);
        assertEquals("4th of 6 columns ends at 4/6 of the width", width * 4 / 6, fourth.getRight(), 6);
    }

    @Test
    public void emojisDrawAtFullStrengthUnderADarkTheme() {
        Activity chat = Robolectric.buildActivity(Activity.class).setup().get();
        // Dark themes give plain text a ~70% secondary colour; colour emojis inherit that alpha.
        Context dark = new ContextThemeWrapper(chat, android.R.style.Theme_Material);
        LinearLayout content = new LinearLayout(dark);

        EmojiReactionDialog.addSection(content, dark, true, "Phổ biến",
            Arrays.asList("🔥", "❤️"), emoji -> { });

        ViewGroup grid = (ViewGroup) content.getChildAt(1);
        for (int i = 0; i < 2; i++) {
            int color = ((TextView) grid.getChildAt(i)).getCurrentTextColor();
            assertEquals("emoji " + i + " alpha", 0xFF, Color.alpha(color));
        }
    }

    @Test
    public void panelHidesTheChatBehindIt() {
        Activity chat = Robolectric.buildActivity(Activity.class).setup().get();

        EmojiReactionDialog.show(chat, true, true, emoji -> { });

        View title = findText(ShadowDialog.getLatestDialog().getWindow().getDecorView(), "✨ Thả Emoji Bất Kỳ");
        assertNotNull("title not found", title);
        GradientDrawable panel = (GradientDrawable) ((View) title.getParent()).getBackground();
        assertEquals("panel alpha", 0xFF, Color.alpha(panel.getColor().getDefaultColor()));
    }

    @Test
    public void allTabSitsRightAfterPopular() {
        Activity chat = Robolectric.buildActivity(Activity.class).setup().get();

        EmojiReactionDialog.show(chat, true, true, emoji -> { });

        View popular = findText(ShadowDialog.getLatestDialog().getWindow().getDecorView(), "🔥 Phổ biến");
        assertNotNull("popular tab not found", popular);
        ViewGroup tabs = (ViewGroup) popular.getParent();
        assertEquals("😀 Tất cả", ((TextView) tabs.getChildAt(1)).getText().toString());
    }

    @Test
    public void catalogCoversTheWholeUnicodeEmojiSet() {
        int total = 0;
        java.util.Set<String> all = new java.util.HashSet<>();
        java.util.List<String> rejected = new java.util.ArrayList<>();
        for (EmojiCatalog.Group group : EmojiCatalog.groups()) {
            total += group.emojis.length;
            for (String emoji : group.emojis) {
                all.add(emoji);
                if (!emoji.equals(EmojiReactionDialog.sanitizeSingleEmoji(emoji))) rejected.add(emoji);
            }
        }
        assertEquals("tapping these would not send them unchanged", "[]", rejected.toString());
        assertEquals(9, EmojiCatalog.groups().size());
        assertTrue("only " + total + " emojis", total >= 1900);
        for (String expected : new String[] { "🦄", "🧑‍💻", "🇻🇳", "🫨", "❤️‍🔥", "#️⃣" }) {
            assertTrue("missing " + expected, all.contains(expected));
        }
    }

    @Test
    public void allTabFillsInEveryGroupWithoutBlockingTheFirstFrame() {
        Activity chat = Robolectric.buildActivity(Activity.class).setup().get();
        EmojiReactionDialog.show(chat, true, true, emoji -> { });
        View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        View popular = findText(decor, "🔥 Phổ biến");
        View allTab = ((ViewGroup) popular.getParent()).getChildAt(1);

        allTab.performClick();
        assertNotNull("first group shows at once", findText(decor, "Mặt cười & cảm xúc"));
        assertEquals("later groups wait for the next frames", null, findText(decor, "Cờ"));

        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        for (EmojiCatalog.Group group : EmojiCatalog.groups()) {
            assertNotNull("missing group " + group.labelVi, findText(decor, group.labelVi));
        }
        assertNotNull("a flag is listed", findText(decor, "🇻🇳"));
    }

    private static View findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findText(group.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static WindowManager.LayoutParams shownWindow() {
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull("emoji sheet was not shown", dialog);
        assertTrue(dialog.isShowing());
        return dialog.getWindow().getAttributes();
    }
}
