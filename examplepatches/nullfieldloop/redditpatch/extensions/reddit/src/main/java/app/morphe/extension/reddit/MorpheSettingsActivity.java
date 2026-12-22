/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Self-contained Morphe Settings and Crash/Exception Log Viewer activity.
 */
public class MorpheSettingsActivity extends Activity {
    private interface Setter {
        void set(boolean value);
    }

    private Switch addSwitch(LinearLayout root, int pad, String label, boolean checked, Setter setter) {
        Switch sw = new Switch(this);
        sw.setText(label);
        sw.setChecked(checked);
        sw.setPadding(0, pad / 2, 0, pad / 2);
        sw.setOnCheckedChangeListener((b, isChecked) -> setter.set(isChecked));
        root.addView(sw);
        return sw;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RedditPatchSettings.init(this);
        RAllFeedHelper.init(this);
        setTitle("redditpatch Settings");

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        TextView header = new TextView(this);
        header.setText("redditpatch — Morphe Settings");
        header.setTextSize(20f);
        header.setTypeface(null, Typeface.BOLD);
        root.addView(header);

        if (MorpheDefaults.isMorpheInstalled()) {
            Switch homeTabs = addSwitch(root, pad, "Home feed tabs (Morphe, restart to apply)",
                MorpheDefaults.isHomeFeedTabsEnabled(this), enabled -> MorpheDefaults.setHomeFeedTabsEnabled(this, enabled));
            Button applyBtn = new Button(this);
            applyBtn.setAllCaps(false);
            applyBtn.setText("Apply recommended Morphe settings");
            applyBtn.setOnClickListener(v -> {
                MorpheDefaults.applyRecommended(this);
                homeTabs.setChecked(MorpheDefaults.isHomeFeedTabsEnabled(this));
                new AlertDialog.Builder(this)
                    .setTitle("Recommended settings applied")
                    .setMessage("Restart Reddit now so they take effect?")
                    .setPositiveButton("Restart", (d, w) -> MorpheDefaults.restartApp(this))
                    .setNegativeButton("Later", (d, w) -> recreate())
                    .show();
            });
            root.addView(applyBtn);
        }

        Switch incognitoSwitch = new Switch(this);
        incognitoSwitch.setText("Persistent Anonymous (Incognito) browsing");
        incognitoSwitch.setChecked(RedditPatchSettings.isPersistentIncognitoEnabled());
        incognitoSwitch.setPadding(0, pad, 0, pad / 2);
        incognitoSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
            RedditPatchSettings.setPersistentIncognitoEnabled(isChecked)
        );
        root.addView(incognitoSwitch);

        Switch sanitizeSwitch = new Switch(this);
        sanitizeSwitch.setText("Sanitize share links");
        sanitizeSwitch.setChecked(RedditPatchSettings.isSanitizeShareLinksEnabled());
        sanitizeSwitch.setPadding(0, pad / 2, 0, pad / 2);
        sanitizeSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
            RedditPatchSettings.setSanitizeShareLinksEnabled(isChecked)
        );
        root.addView(sanitizeSwitch);

        Switch drawerClutterSwitch = new Switch(this);
        drawerClutterSwitch.setText("Hide drawer clutter (Games / Recently Visited)");
        drawerClutterSwitch.setChecked(RedditPatchSettings.isHideDrawerClutterEnabled());
        drawerClutterSwitch.setPadding(0, pad / 2, 0, pad / 2);
        drawerClutterSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
            RedditPatchSettings.setHideDrawerClutterEnabled(isChecked)
        );
        root.addView(drawerClutterSwitch);

        Switch bottomToolbarSwitch = new Switch(this);
        bottomToolbarSwitch.setText("RIF bottom toolbar (Refresh & Incognito tabs)");
        bottomToolbarSwitch.setChecked(RedditPatchSettings.isRifBottomToolbarEnabled());
        bottomToolbarSwitch.setPadding(0, pad / 2, 0, pad / 2);
        bottomToolbarSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
            RedditPatchSettings.setRifBottomToolbarEnabled(isChecked)
        );
        root.addView(bottomToolbarSwitch);

        Switch autoplaySwitch = new Switch(this);
        autoplaySwitch.setText("Disable video & GIF autoplay");
        autoplaySwitch.setChecked(RedditPatchSettings.isDisableAutoplayEnabled());
        autoplaySwitch.setPadding(0, pad / 2, 0, pad / 2);
        autoplaySwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
            RedditPatchSettings.setDisableAutoplayEnabled(isChecked)
        );
        root.addView(autoplaySwitch);

        Switch compactFeedSwitch = new Switch(this);
        compactFeedSwitch.setText("Classic/Compact feed density");
        compactFeedSwitch.setChecked(RedditPatchSettings.isCompactFeedEnabled());
        compactFeedSwitch.setPadding(0, pad / 2, 0, pad);
        compactFeedSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
            RedditPatchSettings.setCompactFeedEnabled(isChecked)
        );
        root.addView(compactFeedSwitch);

        TextView rallHeader = new TextView(this);
        rallHeader.setText("r/all");
        rallHeader.setTextSize(16f);
        rallHeader.setTypeface(null, Typeface.BOLD);
        rallHeader.setPadding(0, pad, 0, pad / 2);
        root.addView(rallHeader);

        Switch separateTabSwitch = new Switch(this);
        separateTabSwitch.setText("Keep Popular and add a separate r/all tab (experimental, restart Reddit to apply)");
        separateTabSwitch.setChecked(RAllFeedHelper.isSeparateTabEnabled());
        separateTabSwitch.setPadding(0, pad / 2, 0, pad / 2);
        separateTabSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            RAllFeedHelper.setSeparateTabEnabled(isChecked);
            Toast.makeText(this, "Restart Reddit to apply", Toast.LENGTH_SHORT).show();
        });
        root.addView(separateTabSwitch);

        Switch openInsideSwitch = new Switch(this);
        openInsideSwitch.setText("Open posts inside r/all (comments, videos, voting)");
        openInsideSwitch.setChecked(RAllFeedHelper.isOpenPostsInsideEnabled());
        openInsideSwitch.setPadding(0, pad / 2, 0, pad / 2);
        openInsideSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
            RAllFeedHelper.setOpenPostsInsideEnabled(isChecked)
        );
        root.addView(openInsideSwitch);

        Switch returnSwitch = new Switch(this);
        returnSwitch.setText("Return to r/all after viewing a post in Reddit");
        returnSwitch.setChecked(RAllFeedHelper.isReturnToRAllEnabled());
        returnSwitch.setPadding(0, pad / 2, 0, pad);
        returnSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
            RAllFeedHelper.setReturnToRAllEnabled(isChecked)
        );
        root.addView(returnSwitch);
        addSwitch(root, pad, "r/all in the sidebar", RAllFeedHelper.isSidebarRowEnabled(),
            RAllFeedHelper::setSidebarRowEnabled);
        addSwitch(root, pad, "r/random in the sidebar", RAllFeedHelper.isSidebarRandomEnabled(),
            RAllFeedHelper::setSidebarRandomEnabled);
        addSwitch(root, pad, "Add r/all visits to Recently visited", RAllFeedHelper.isShareRecentEnabled(),
            RAllFeedHelper::setShareRecentEnabled);
        Button randomSourceBtn = new Button(this);
        randomSourceBtn.setAllCaps(false);
        randomSourceBtn.setText("Random subreddit source: "
            + MorpheSettingsBridge.randomSourceLabel(RAllFeedHelper.getRandomSource()));
        randomSourceBtn.setOnClickListener(v -> {
            String next = RAllRandom.SOURCE_REDDIT_SEARCH.equals(RAllFeedHelper.getRandomSource())
                ? RAllRandom.SOURCE_REDDIT_RAND : RAllRandom.SOURCE_REDDIT_SEARCH;
            RAllFeedHelper.setRandomSource(next);
            randomSourceBtn.setText("Random subreddit source: " + MorpheSettingsBridge.randomSourceLabel(next));
        });
        root.addView(randomSourceBtn);
        addSwitch(root, pad, "Allow Random NSFW", RAllFeedHelper.isRandomNsfwEnabled(),
            RAllFeedHelper::setRandomNsfwEnabled);
        addSwitch(root, pad, "Open user profiles inside r/all", RAllFeedHelper.isProfilesInsideEnabled(),
            RAllFeedHelper::setProfilesInsideEnabled);
        addSwitch(root, pad, "Video sound in r/all", RAllFeedHelper.isVideoSoundEnabled(),
            RAllFeedHelper::setVideoSoundEnabled);
        addSwitch(root, pad, "Speaker button applies to all videos", RAllFeedHelper.isVideoSoundStickyEnabled(),
            RAllFeedHelper::setVideoSoundStickyEnabled);
        addSwitch(root, pad, "Mark posts read when opening their media", RAllFeedHelper.isMarkReadOnMediaEnabled(),
            RAllFeedHelper::setMarkReadOnMediaEnabled);
        Button mediaBtn = new Button(this);
        mediaBtn.setAllCaps(false);
        mediaBtn.setText(MediaSourcesEditor.TITLE + ": " + MediaSourcesEditor.summary());
        mediaBtn.setOnClickListener(v -> MediaSourcesEditor.show(this,
            () -> mediaBtn.setText(MediaSourcesEditor.TITLE + ": " + MediaSourcesEditor.summary())));
        root.addView(mediaBtn);
        addSwitch(root, pad, "Autoplay GIFs in r/all", RAllFeedHelper.isGifAutoplayEnabled(),
            RAllFeedHelper::setGifAutoplayEnabled);
        addSwitch(root, pad, "\"Forward to r/all\" bar on the home screen", RAllFeedHelper.isForwardBarEnabled(),
            RAllFeedHelper::setForwardBarEnabled);
        addSwitch(root, pad, "Hide forward buttons when scrolling", RAllFeedHelper.isHideForwardOnScrollEnabled(),
            RAllFeedHelper::setHideForwardOnScrollEnabled);
        addSwitch(root, pad, "Filter subreddits in r/all", RAllFeedHelper.isSubredditFilterEnabled(),
            RAllFeedHelper::setSubredditFilterEnabled);
        addSwitch(root, pad, "Filter subreddits in Home and Popular", RAllFeedHelper.isMainFeedSubredditFilterEnabled(),
            RAllFeedHelper::setMainFeedSubredditFilterEnabled);
        Button filterBtn = new Button(this);
        filterBtn.setAllCaps(false);
        filterBtn.setText("Filtered subreddits: " + SubredditFilterEditor.summary());
        filterBtn.setOnClickListener(v -> SubredditFilterEditor.show(this,
            () -> filterBtn.setText("Filtered subreddits: " + SubredditFilterEditor.summary())));
        root.addView(filterBtn);
        addSwitch(root, pad, "Filter keywords in r/all", RAllFeedHelper.isKeywordFilterEnabled(),
            RAllFeedHelper::setKeywordFilterEnabled);
        Button keywordBtn = new Button(this);
        keywordBtn.setAllCaps(false);
        keywordBtn.setText("Filtered keywords: " + KeywordFilterEditor.summary());
        keywordBtn.setOnClickListener(v -> KeywordFilterEditor.show(this,
            () -> keywordBtn.setText("Filtered keywords: " + KeywordFilterEditor.summary())));
        root.addView(keywordBtn);
        if (MorpheDefaults.isMorpheInstalled()) {
            addSwitch(root, pad, "Use Morphe's filters in r/all", RAllFeedHelper.isUseMorpheFiltersEnabled(),
                RAllFeedHelper::setUseMorpheFiltersEnabled);
        }
        addSwitch(root, pad, "Show NSFW media uncovered in r/all", RAllFeedHelper.isShowNsfwMediaEnabled(),
            RAllFeedHelper::setShowNsfwMediaEnabled);
        addSwitch(root, pad, "Dim read posts in r/all", RAllFeedHelper.isDimReadEnabled(),
            RAllFeedHelper::setDimReadEnabled);
        addSwitch(root, pad, "Hide read posts in r/all", RAllFeedHelper.isHideReadEnabled(),
            RAllFeedHelper::setHideReadEnabled);
        addSwitch(root, pad, "Next-comment button in r/all comments", RAllFeedHelper.isCommentNavEnabled(),
            RAllFeedHelper::setCommentNavEnabled);
        Button clearReadBtn = new Button(this);
        clearReadBtn.setAllCaps(false);
        clearReadBtn.setText("Clear r/all read history");
        clearReadBtn.setOnClickListener(v -> {
            RAllFeedHelper.clearReadPosts();
            Toast.makeText(this, "Read history cleared", Toast.LENGTH_SHORT).show();
        });
        root.addView(clearReadBtn);
        Button distanceBtn = new Button(this);
        distanceBtn.setAllCaps(false);
        distanceBtn.setText("Scroll distance before they hide: "
            + RAllFeedHelper.forwardHideScrollLabel(RAllFeedHelper.getForwardHideScrollDp()));
        distanceBtn.setOnClickListener(v -> {
            int[] choices = RAllFeedHelper.FORWARD_HIDE_SCROLL_CHOICES_DP;
            int current = RAllFeedHelper.getForwardHideScrollDp();
            int next = choices[0];
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == current) next = choices[(i + 1) % choices.length];
            }
            RAllFeedHelper.setForwardHideScrollDp(next);
            distanceBtn.setText("Scroll distance before they hide: " + RAllFeedHelper.forwardHideScrollLabel(next));
        });
        root.addView(distanceBtn);
        Button themeBtn = new Button(this);
        themeBtn.setAllCaps(false);
        themeBtn.setText("r/all theme: " + RAllFeedHelper.getRAllThemeMode().label);
        themeBtn.setOnClickListener(v -> {
            RAllTheme.Mode[] modes = RAllTheme.Mode.values();
            RAllTheme.Mode next = modes[(RAllFeedHelper.getRAllThemeMode().ordinal() + 1) % modes.length];
            RAllFeedHelper.setRAllThemeMode(next);
            themeBtn.setText("r/all theme: " + next.label);
        });
        root.addView(themeBtn);
        if (RAllTheme.MorpheTheme.isAvailable()) {
            addSwitch(root, pad, "Use Morphe's theme colors in r/all", RAllFeedHelper.isUseMorpheThemeEnabled(),
                RAllFeedHelper::setUseMorpheThemeEnabled);
        }

        TextView logsHeader = new TextView(this);
        logsHeader.setText("Crash & Exception Logs");
        logsHeader.setTextSize(16f);
        logsHeader.setTypeface(null, Typeface.BOLD);
        logsHeader.setPadding(0, pad, 0, pad / 2);
        root.addView(logsHeader);

        final TextView logsView = new TextView(this);
        logsView.setTypeface(Typeface.MONOSPACE);
        logsView.setTextSize(11f);
        String logs = CrashLogHelper.readLogs(this);
        logsView.setText(logs.isEmpty() ? "(No crashes or exceptions recorded)" : logs);
        root.addView(logsView);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(0, pad, 0, 0);

        Button copyBtn = new Button(this);
        copyBtn.setText("Copy logs");
        copyBtn.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("redditpatch logs", CrashLogHelper.readLogs(this)));
                Toast.makeText(this, "Copied logs to clipboard", Toast.LENGTH_SHORT).show();
            }
        });
        buttons.addView(copyBtn);

        Button clearBtn = new Button(this);
        clearBtn.setText("Clear logs");
        clearBtn.setOnClickListener(v -> {
            CrashLogHelper.clearLogs(this);
            logsView.setText("(No crashes or exceptions recorded)");
            Toast.makeText(this, "Cleared logs", Toast.LENGTH_SHORT).show();
        });
        buttons.addView(clearBtn);

        root.addView(buttons);
        scroll.addView(root);
        setContentView(scroll);
    }
}
