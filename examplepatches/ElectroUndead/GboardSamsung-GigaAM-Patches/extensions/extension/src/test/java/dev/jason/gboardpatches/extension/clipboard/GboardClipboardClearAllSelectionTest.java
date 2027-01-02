package dev.jason.gboardpatches.extension.clipboard;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardClipboardClearAllSelectionTest {

    @Test
    public void hidesClearAllButtonWhenSelectionHeaderTextOrHiddenSwitchAppears() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout root = new FrameLayout(activity);
        LinearLayout fullHeader = new LinearLayout(activity);
        TextView title = new TextView(activity);
        title.setText("Буфер обмена");
        fullHeader.addView(title);

        Switch masterSwitch = new Switch(activity);
        fullHeader.addView(masterSwitch);

        LinearLayout rightButtons = new LinearLayout(activity);
        ImageButton clearAll = new ImageButton(activity);
        clearAll.setTag(GboardClipboardClearAllButton.BUTTON_TAG);
        clearAll.setContentDescription("Очистить буфер обмена полностью");
        rightButtons.addView(clearAll);
        fullHeader.addView(rightButtons);
        root.addView(fullHeader);

        // Installing watcher must never throw on Android framework IDs.
        GboardClipboardClearAllButton.installSelectionWatcher(clearAll, rightButtons, root);

        // Normal mode: title has no digits, master switch is visible -> Clear All stays visible.
        GboardClipboardClearAllButton.updateButtonVisibility(clearAll, rightButtons, root);
        assertFalse(GboardClipboardClearAllButton.isSelectionModeActive(rightButtons, root));
        assertEquals(View.VISIBLE, clearAll.getVisibility());

        // Selection mode: title changes to "Выбрано: 2" and switch hides -> Clear All hides.
        title.setText("Выбрано: 2");
        masterSwitch.setVisibility(View.GONE);
        GboardClipboardClearAllButton.updateButtonVisibility(clearAll, rightButtons, root);
        assertTrue(GboardClipboardClearAllButton.isSelectionModeActive(rightButtons, root));
        assertEquals(View.GONE, clearAll.getVisibility());

        // Exit selection mode -> Clear All returns.
        title.setText("Буфер обмена");
        masterSwitch.setVisibility(View.VISIBLE);
        GboardClipboardClearAllButton.updateButtonVisibility(clearAll, rightButtons, root);
        assertFalse(GboardClipboardClearAllButton.isSelectionModeActive(rightButtons, root));
        assertEquals(View.VISIBLE, clearAll.getVisibility());

        // Floating Backspace button in Russian ("Удалить символ") must NOT hide Clear All.
        ImageButton backspaceFab = new ImageButton(activity);
        backspaceFab.setTag(GboardClipboardBackspaceButton.BUTTON_TAG);
        backspaceFab.setContentDescription("Удалить символ");
        root.addView(backspaceFab);
        GboardClipboardClearAllButton.updateButtonVisibility(clearAll, rightButtons, root);
        assertFalse(GboardClipboardClearAllButton.isSelectionModeActive(rightButtons, root));
        assertEquals(View.VISIBLE, clearAll.getVisibility());

        // Selection mode via CheckBox on clipboard cards -> Clear All hides.
        CheckBox cardCheck = new CheckBox(activity);
        root.addView(cardCheck);
        GboardClipboardClearAllButton.updateButtonVisibility(clearAll, rightButtons, root);
        assertTrue(GboardClipboardClearAllButton.isSelectionModeActive(rightButtons, root));
        assertEquals(View.GONE, clearAll.getVisibility());

        // Search button mirrors Clear All selection-mode hiding and never triggers false selection mode.
        ImageButton searchBtn = new ImageButton(activity);
        searchBtn.setTag(GboardClipboardSearchButton.BUTTON_TAG);
        searchBtn.setContentDescription("Поиск в буфере обмена");
        rightButtons.addView(searchBtn);
        GboardClipboardClearAllButton.updateButtonVisibility(searchBtn, rightButtons, root);
        assertEquals(View.GONE, searchBtn.getVisibility());

        root.removeView(cardCheck);
        GboardClipboardClearAllButton.updateButtonVisibility(clearAll, rightButtons, root);
        GboardClipboardClearAllButton.updateButtonVisibility(searchBtn, rightButtons, root);
        assertFalse(GboardClipboardClearAllButton.isSelectionModeActive(rightButtons, root));
        assertEquals(View.VISIBLE, clearAll.getVisibility());
        assertEquals(View.VISIBLE, searchBtn.getVisibility());
    }

    @Test
    public void filterItemsMatchesCaseInsensitiveTokensAndPreservesOrder() {
        java.util.List<GboardClipboardSearchButton.SearchItem> items = java.util.Arrays.asList(
                new GboardClipboardSearchButton.SearchItem(1L, "Привет мир 2026", 300L, true),
                new GboardClipboardSearchButton.SearchItem(2L, "Hello Android World", 200L, false),
                new GboardClipboardSearchButton.SearchItem(3L, "Простой текст", 100L, false));

        assertEquals(3, GboardClipboardSearchButton.filterItems(items, "").size());
        assertEquals(3, GboardClipboardSearchButton.filterItems(items, "   ").size());

        java.util.List<GboardClipboardSearchButton.SearchItem> cyrillic =
                GboardClipboardSearchButton.filterItems(items, "мир 2026");
        assertEquals(1, cyrillic.size());
        assertEquals(1L, cyrillic.get(0).id);
        assertTrue(cyrillic.get(0).pinned);

        java.util.List<GboardClipboardSearchButton.SearchItem> latin =
                GboardClipboardSearchButton.filterItems(items, "world hello");
        assertEquals(1, latin.size());
        assertEquals(2L, latin.get(0).id);

        assertEquals(0, GboardClipboardSearchButton.filterItems(items, "nonexistent").size());
    }
}
