/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-03.
 * Modified by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.List;

import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.Filter.FilterContentType;
import app.morphe.extension.shared.patches.components.LazyBufferFilter.Buffer;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class CommentsGifAndGiftFilterTest {
    private static final Buffer NO_BUFFER = () -> new byte[0];

    private CommentsFilter filter;

    @Before
    public void setUp() throws Exception {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, application);

        Settings.HIDE_COMMENTS_GIF_BUTTON.save(false);
        Settings.HIDE_COMMENTS_GIFS_AND_IMAGES.save(false);
        Settings.HIDE_LIVE_CHAT_GIFT_ANIMATION_AND_CARDS.save(false);
        Settings.HIDE_LIVE_CHAT_GIFT_BUTTON.save(false);
        BaseSettings.DEBUG.save(false);

        filter = new CommentsFilter();
    }

    @Test
    public void hidesGifButtonOfBothTemplateNamesOnlyWhenEnabled() {
        String eml = "comment_composer.eml|1a2b|CellType|composer_gif_button.eml|3c4d|";
        String e = "comment_composer.e|1a2b|CellType|composer_gif_button.e|3c4d|";
        assertFalse(isFiltered(eml, "composer_gif_button.e"));
        assertFalse(isFiltered(e, "composer_gif_button.e"));

        Settings.HIDE_COMMENTS_GIF_BUTTON.save(true);
        assertTrue(isFiltered(eml, "composer_gif_button.e"));
        assertTrue(isFiltered(e, "composer_gif_button.e"));
    }

    @Test
    public void hidesAttachmentsOfCommentsButKeepsTheComposerPreview() {
        Settings.HIDE_COMMENTS_GIFS_AND_IMAGES.save(true);

        String comment = "comment_thread.e|1a2b|CellType|comment.e|3c4d|comment_image_attachment.e|5e6f|";
        String reply = "comment_replies_page.e|1a2b|CellType|comment.eml|3c4d|comment_image_attachment.eml|5e6f|";
        String composerPreview = "comment_composer.e|1a2b|CellType|comment_image_attachment.e|5e6f|";
        assertTrue(isFiltered(comment, "comment_image_attachment.e"));
        assertTrue(isFiltered(reply, "comment_image_attachment.e"));
        assertFalse(isFiltered(composerPreview, "comment_image_attachment.e"));
    }

    @Test
    public void keepsAttachmentsOfCommentsWhileTheSettingIsOff() {
        String comment = "comment_thread.e|1a2b|CellType|comment.e|3c4d|comment_image_attachment.e|5e6f|";
        assertFalse(isFiltered(comment, "comment_image_attachment.e"));
    }

    @Test
    public void hidesGiftAnimationsAndCardsOfBothTemplateNames() {
        Settings.HIDE_LIVE_CHAT_GIFT_ANIMATION_AND_CARDS.save(true);

        assertTrue(isFiltered("gift_overlay.e|1a2b|", "gift_overlay.e"));
        assertTrue(isFiltered("gift_overlay.eml|1a2b|", "gift_overlay.e"));
        assertTrue(isFiltered("live_chat_item.e|1a2b|gift_attribution_card_classic_live.e|3c4d|",
                "gift_attribution_card_classic_live.e"));
    }

    @Test
    public void hidesTheGiftButtonContainerOnlyWhenEnabled() {
        View disabled = giftButtonContainer();
        CommentsFilter.hideLiveChatGiftButton(disabled);
        assertEquals(View.VISIBLE, disabled.getVisibility());
        assertEquals(48, disabled.getLayoutParams().width);

        Settings.HIDE_LIVE_CHAT_GIFT_BUTTON.save(true);
        View enabled = giftButtonContainer();
        CommentsFilter.hideLiveChatGiftButton(enabled);
        assertEquals(View.GONE, enabled.getVisibility());
        assertEquals(0, enabled.getLayoutParams().width);
        assertEquals(0, enabled.getLayoutParams().height);
        assertEquals(0, ((ViewGroup.MarginLayoutParams) enabled.getLayoutParams()).leftMargin);

        // The app gets the container again each time it binds the chat input bar.
        CommentsFilter.hideLiveChatGiftButton(enabled);
        assertEquals(View.GONE, enabled.getVisibility());
        CommentsFilter.hideLiveChatGiftButton(null);
    }

    @Test
    public void hidesTheInlineButtonsContainerEvenWhenTheAppShowsItAgain() {
        Settings.HIDE_LIVE_CHAT_GIFT_BUTTON.save(true);
        BaseSettings.DEBUG.save(true);
        RelativeLayout inlineButtons = new RelativeLayout(RuntimeEnvironment.getApplication());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        params.setMarginEnd(14);
        inlineButtons.setLayoutParams(params);

        // The app shows the container right after it gets it to add a button, and gets it again for the next one.
        CommentsFilter.hideLiveChatGiftButton(inlineButtons);
        inlineButtons.setVisibility(View.VISIBLE);
        CommentsFilter.hideLiveChatGiftButton(inlineButtons);

        assertEquals(View.GONE, inlineButtons.getVisibility());
        assertEquals(0, inlineButtons.getLayoutParams().width);
        assertEquals(0, inlineButtons.getLayoutParams().height);
        assertEquals(0, ((ViewGroup.MarginLayoutParams) inlineButtons.getLayoutParams()).getMarginEnd());
    }

    @Test
    public void givesUpTheGiftButtonOverlayOnlyWhenTheButtonIsHidden() {
        assertTrue(CommentsFilter.useLiveChatGiftButtonOverlay(true));
        assertFalse(CommentsFilter.useLiveChatGiftButtonOverlay(false));

        Settings.HIDE_LIVE_CHAT_GIFT_BUTTON.save(true);
        assertFalse(CommentsFilter.useLiveChatGiftButtonOverlay(true));
        assertFalse(CommentsFilter.useLiveChatGiftButtonOverlay(false));
    }

    private static View giftButtonContainer() {
        FrameLayout container = new FrameLayout(RuntimeEnvironment.getApplication());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(48, 48);
        params.setMargins(8, 8, 8, 8);
        container.setLayoutParams(params);
        container.setPadding(4, 4, 4, 4);
        return container;
    }

    /**
     * Runs a path through the filter like the Litho hook does: the group that matches the pattern is
     * found first, and the filter then decides with the whole path.
     */
    private boolean isFiltered(String path, String groupPattern) {
        StringFilterGroup group = groupOf(groupPattern);
        var match = group.check(path);
        return match.isFiltered() && filter.isFilteredLazy(null, "", "", path, NO_BUFFER,
                group, FilterContentType.PATH, match.getMatchedIndex());
    }

    private StringFilterGroup groupOf(String pattern) {
        try {
            Field paths = Filter.class.getDeclaredField("pathCallbacks");
            paths.setAccessible(true);
            return ((List<?>) paths.get(filter)).stream()
                    .map(StringFilterGroup.class::cast)
                    .filter(group -> List.of(group.filters).contains(pattern))
                    .findFirst().orElseThrow();
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError(ex);
        }
    }
}
