/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.morphe.extension.pinedrama.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;

import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.pinedrama.settings.preference.InputTextPreference;
import app.morphe.extension.pinedrama.settings.preference.SectionHeadingPreference;
import app.morphe.extension.pinedrama.settings.preference.TogglePreference;

/**
 * Reading comments, hiding some of them, and blocking who wrote them. The page was one card
 * of thirteen rows in the order the patches arrived.
 */
@SuppressWarnings("deprecation")
public class CommentsPreferenceCategory extends ConditionalPreferenceCategory {
    public CommentsPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Comments");
    }

    /** Whether this page has anything on it. The row into it asks the same question. */
    public static boolean isAvailable() {
        return SettingsStatus.commentTranslationEnabled
                || SettingsStatus.commentLanguagesEnabled
                || SettingsStatus.doNotAutoTranslateEnabled
                || SettingsStatus.videoAutoTranslateEnabled
                || SettingsStatus.translateIntoEnabled
                || SettingsStatus.commentTranslateButtonEnabled
                || SettingsStatus.languagePageTranslationsEnabled
                || SettingsStatus.feedTranslationsEnabled
                || SettingsStatus.hideCommentQuickReactionsEnabled
                || SettingsStatus.copyCommentsWithoutUsernameEnabled
                || SettingsStatus.hideCommentEggsEnabled
                || SettingsStatus.hideTikTokStickerSetsEnabled
                || SettingsStatus.commentSortControlsEnabled
                || SettingsStatus.commentsFullHeightEnabled
                || SettingsStatus.voiceCommentsEnabled
                || SettingsStatus.commentPhotosEnabled
                || SettingsStatus.lengthLimitsEnabled
                || SettingsStatus.commenterDetailsEnabled
                || SettingsStatus.commentToolsEnabled;
    }

    @Override
    public boolean getSettingsStatus() {
        return isAvailable();
    }

    @Override
    public void addPreferences(Context context) {
        boolean reading = SettingsStatus.commentTranslationEnabled
                || SettingsStatus.commentLanguagesEnabled
                || SettingsStatus.doNotAutoTranslateEnabled
                || SettingsStatus.videoAutoTranslateEnabled
                || SettingsStatus.translateIntoEnabled
                || SettingsStatus.commentTranslateButtonEnabled
                || SettingsStatus.languagePageTranslationsEnabled
                || SettingsStatus.feedTranslationsEnabled
                || SettingsStatus.commentSortControlsEnabled
                || SettingsStatus.commentsFullHeightEnabled
                || SettingsStatus.copyCommentsWithoutUsernameEnabled
                || SettingsStatus.commenterDetailsEnabled
                || SettingsStatus.commentToolsEnabled;
        if (reading) {
            addPreference(new SectionHeadingPreference(context, "Reading"));
        }
        if (SettingsStatus.commentTranslationEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Auto translate comments",
                    "Translate comments as they load, using PineDrama's own translator.",
                    Settings.COMMENT_BATCH_TRANSLATION
            ));
        }
        if (SettingsStatus.commentLanguagesEnabled) {
            addPreference(new InputTextPreference(
                    context,
                    "Comment translation languages",
                    "Enter codes like es, en. Tap Translate under a comment or reply to see each language. "
                            + "Leave blank to turn it off.",
                    Settings.COMMENT_TRANSLATION_LANGUAGES)
                    .withCheck(app.morphe.extension.pinedrama.translation.CommentLanguages::problem)
                    .withNameKeyboard());
        }
        if (SettingsStatus.doNotAutoTranslateEnabled) {
            addPreference(new InputTextPreference(
                    context,
                    "Don't auto translate these languages",
                    "Separate language codes with commas, like es, de. When PineDrama translates for you, "
                            + "captions and comments in these languages stay as they were written. "
                            + "See translation still works when you tap it. PineDrama's own Don't translate "
                            + "list stays the way it is.",
                    Settings.DONT_AUTO_TRANSLATE_LANGUAGES)
                    .withCheck(app.morphe.extension.pinedrama.translation.DoNotAutoTranslate::languageProblem)
                    .withNameKeyboard());
        }
        if (SettingsStatus.videoAutoTranslateEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Don't auto translate videos",
                    "Descriptions, captions and text on videos stay in the language they were made in, "
                            + "even with PineDrama's Always translate on. See translation still works when "
                            + "you tap it. Comments have their own switch above.",
                    Settings.NO_VIDEO_AUTO_TRANSLATE
            ));
        }
        if (SettingsStatus.translateIntoEnabled) {
            addPreference(new InputTextPreference(
                    context,
                    "Translate into",
                    "One language code, like en or es. Comments and captions PineDrama translates come out in "
                            + "this language instead of the app's. Leave it empty to keep PineDrama's choice.",
                    Settings.TRANSLATE_INTO)
                    .withCheck(app.morphe.extension.pinedrama.translation.TranslateInto::languageProblem)
                    .withNameKeyboard());
        }
        if (SettingsStatus.commentTranslateButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Translate button in comments",
                    "Adds PineDrama's translate button next to the comment count. One tap translates "
                            + "every comment, and another shows the originals again.",
                    Settings.COMMENT_TRANSLATE_BUTTON
            ));
        }
        if (SettingsStatus.languagePageTranslationsEnabled || SettingsStatus.feedTranslationsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Bring back PineDrama's translation",
                    translationSummary(),
                    Settings.SHOW_TRANSLATION_SETTINGS
            ));
        }
        if (SettingsStatus.commentSortControlsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Full comment sort options",
                    "Shows PineDrama's full sort menu on every post, with hot, newest, media and "
                            + "creator options, instead of the shorter one your account got. "
                            + "Restart PineDrama to see the change.",
                    Settings.COMMENT_SORT_CONTROLS
            ));
        }
        if (SettingsStatus.commentsFullHeightEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Open the comments at full height",
                    "Opens the comment sheet at the full height of the screen instead of part "
                            + "way up. Drag it down to close it, as before.",
                    Settings.COMMENTS_FULL_HEIGHT
            ));
        }
        if (SettingsStatus.copyCommentsWithoutUsernameEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Copy comments without username",
                    "Copy only the comment text when using PineDrama's copy comment action.",
                    Settings.COPY_COMMENTS_WITHOUT_USERNAME
            ));
        }
        if (SettingsStatus.commenterDetailsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show commenters' handles",
                    "Show each commenter's @username instead of the display name they chose. A reply "
                            + "to a reply names the person it answers the same way once their own "
                            + "comment has loaded.",
                    Settings.SHOW_COMMENTER_HANDLE
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show where commenters are from",
                    "Show the country a commenter's account is set to after the comment's time. "
                            + "Comments from accounts PineDrama sends no country for stay as they are.",
                    Settings.SHOW_COMMENTER_REGION
            ));
            addPreference(new TogglePreference(
                    context,
                    "Color commenter names",
                    "Give each commenter's name a color of its own, the same one every time you see "
                            + "that account, so a long thread is easier to follow.",
                    Settings.COLOR_COMMENTER_NAMES
            ));
        }
        if (SettingsStatus.commentToolsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Search within comments",
                    "Adds a search box that finds comments already loaded on this video, by "
                            + "words or username. It doesn't search all of PineDrama.",
                    Settings.COMMENT_SEARCH
            ));
            addPreference(new TogglePreference(
                    context,
                    "Fold the search into a button",
                    "Shows a search button at the top left of the comments instead of the box, "
                            + "so the comments get that room back. Tap it to search, and tap it "
                            + "again to put the box away. Search within comments must be on.",
                    Settings.COMMENT_SEARCH_FOLDED
            ));
            addPreference(new TogglePreference(
                    context,
                    "Export comments",
                    "Adds Export CSV and Export JSON buttons under the search box, so Search "
                            + "within comments must be on. They save the comments loaded so far "
                            + "to a file you pick, and load every reply under them first.",
                    Settings.COMMENT_EXPORT
            ));
            addPreference(new TogglePreference(
                    context,
                    "Links in comments open",
                    "A web address someone left in a comment can be tapped instead of copied "
                            + "out by hand. Tapping anywhere else in the comment still does what "
                            + "it did.",
                    Settings.COMMENT_LINKS
            ));
        }

        boolean hiding = SettingsStatus.hideCommentQuickReactionsEnabled
                || SettingsStatus.hideCommentEggsEnabled
                || SettingsStatus.hideTikTokStickerSetsEnabled
                || SettingsStatus.commentToolsEnabled;
        if (hiding) {
            addPreference(new SectionHeadingPreference(context, "Hiding"));
        }
        if (SettingsStatus.commentToolsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Filter comments by keyword",
                    "Hide comments that contain any of the words below, or that come from the accounts below.",
                    Settings.COMMENT_KEYWORD_FILTER
            ));
            addPreference(new InputTextPreference(
                    context,
                    "Blocked comment words",
                    "Separate words with commas. A comment is hidden if it contains any of "
                            + "them. Capital letters don't matter. Write \"a\" & \"b\" to need "
                            + "both phrases, or \"a\" !& \"b\" to need the first without the "
                            + "second.",
                    Settings.COMMENT_BLOCKED_KEYWORDS
            ).withCheck(app.morphe.extension.pinedrama.feedfilter.KeywordRules::problem));
            addPreference(new InputTextPreference(
                    context,
                    "Hidden commenters",
                    "Separate usernames or display names with commas. Their comments are hidden.",
                    Settings.COMMENT_BLOCKED_USERS
            ).withNameKeyboard());
            addPreference(new TogglePreference(
                    context,
                    "Hide picture comments",
                    "Hide comments made of an image or a sticker instead of words.",
                    Settings.HIDE_COMMENT_MEDIA
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide spam comments",
                    "Hide comments that send you to a profile, a bio link, a website or a "
                            + "messenger, or offer free followers. Your own comments stay, and so "
                            + "do the creator's and the ones they pinned or liked.",
                    Settings.HIDE_SPAM_COMMENTS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide comment polls",
                    "Hide voting cards and poll results above the comments, including polls that have ended.",
                    Settings.HIDE_COMMENT_POLLS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide reply previews",
                    "Don't open a reply under each comment. View replies still shows all of them.",
                    Settings.HIDE_COMMENT_REPLY_PREVIEWS
            ));
        }
        if (SettingsStatus.hideCommentQuickReactionsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide comment typing suggestions",
                    "Hide the quick emoji row and automatic sticker suggestions that appear while you type. The emoji and sticker buttons still work.",
                    Settings.HIDE_COMMENT_QUICK_REACTIONS
            ));
        }
        if (SettingsStatus.hideCommentEggsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide comment popup ads",
                    "Stop the brand animation that plays over the comments when what someone typed matches an advertiser's trigger.",
                    Settings.HIDE_COMMENT_EGGS
            ));
        }
        if (SettingsStatus.hideTikTokStickerSetsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide TikTok's sticker sets",
                    "TikTok's own sticker sets stop showing in the sticker panel in comments and chats, the ones it adds for you and any from its sticker store. Sets you made stay.",
                    Settings.HIDE_TIKTOK_STICKER_SETS
            ));
        }
        if (SettingsStatus.voiceCommentsEnabled
                || SettingsStatus.commentPhotosEnabled
                || SettingsStatus.lengthLimitsEnabled) {
            addPreference(new SectionHeadingPreference(context, "Writing"));
        }
        if (SettingsStatus.lengthLimitsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Lift text length limits",
                    "Let comments, repost notes and your bio run past the length PineDrama's app stops at. "
                            + "PineDrama's servers can still turn down a long text.",
                    Settings.LIFT_LENGTH_LIMITS
            ));
        }
        if (SettingsStatus.voiceCommentsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Allow voice comments",
                    "Show PineDrama's button for recording a spoken comment, on accounts that don't "
                            + "have it yet. It hasn't been tried on a real account, so it may not work.",
                    Settings.ENABLE_VOICE_COMMENTS
            ));
        }
        if (SettingsStatus.commentPhotosEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Allow photo comments",
                    "Show the gallery tab in the comment box, so you can add a photo to a comment. "
                            + "PineDrama turns it off for everyone, and its server still decides whether "
                            + "your account can post one.",
                    Settings.PINEDRAMA_COMMENT_PHOTOS
            ));
        }
        if (SettingsStatus.commentToolsEnabled) {
            addPreference(new SectionHeadingPreference(context, "Blocking"));
            addPreference(new TogglePreference(
                    context,
                    "Thumbs down blocks the commenter",
                    "The thumbs down on each comment blocks the commenter instead of "
                            + "disliking. Their comments leave the list right away and an undo "
                            + "banner follows.",
                    Settings.BLOCK_FROM_COMMENT
            ));
        }
    }

    /** What the translation switch brings back, by which of its two hooks this build has. */
    static String translationSummary() {
        // Each one whole, so the translation tables' check finds it in the source as written.
        if (!SettingsStatus.feedTranslationsEnabled) {
            return "Brings back the translation rows on PineDrama's Language page, under Settings and privacy, "
                    + "for accounts that only see App language there.";
        }
        if (!SettingsStatus.languagePageTranslationsEnabled) {
            return "For accounts PineDrama took translation away from. Brings back See translation under video "
                    + "descriptions and in captions. Restart PineDrama to see the change.";
        }
        return "For accounts PineDrama took translation away from. Brings back See translation under video "
                + "descriptions and in captions, and the translation rows on the Language page in Settings "
                + "and privacy. Restart PineDrama to see it on videos.";
    }
}
