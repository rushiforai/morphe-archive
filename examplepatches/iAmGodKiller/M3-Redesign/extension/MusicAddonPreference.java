package app.morphe.extension.music.patches.miniplayer;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toolbar;

import androidx.annotation.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.settings.preference.TitledPreferenceCategory;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;

/**
 * Native Morphe Settings entry point for YouTube Music add-on patches:
 * - Transparent status bar (placed inside Morphe -> General)
 * - Audio stream info (placed inside Morphe -> Player)
 * - Playlist song like button (placed inside Morphe -> General)
 *
 * Automatically relocates each entry into the exact matching official Morphe submenu
 * if patch-time XML injection fell back to another group, and exposes rich native
 * Morphe toggles, sliders, pickers, availability greying-out, and Reset actions.
 */
@SuppressWarnings({"unused", "deprecation"})
public class MusicAddonPreference extends Preference {

    public static final String KEY_TRANSPARENT_STATUS_BAR = "morphe_music_transparent_status_bar_entry";
    public static final String KEY_AUDIO_STREAM_INFO = "morphe_music_audio_stream_info_entry";
    public static final String KEY_PLAYLIST_LIKE = "morphe_music_playlist_like_entry";

    private boolean expanded = false;

    public MusicAddonPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public MusicAddonPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public MusicAddonPreference(Context context) {
        super(context);
    }

    @Override
    protected void onAttachedToActivity() {
        super.onAttachedToActivity();
        ensureOpaqueSettingsBackground(getContext());
        if (expanded) return;
        expanded = true;

        try {
            PreferenceManager pm = getPreferenceManager();
            if (pm == null) return;
            PreferenceGroup rootGroup = resolveRootPreferenceScreen(pm);
            PreferenceGroup currentParent = resolveParentGroup(rootGroup);
            if (currentParent == null) return;

            String entryKey = getKey();
            if (entryKey == null) return;

            PreferenceGroup targetParent = resolveTargetSubmenu(rootGroup, currentParent, entryKey);
            String screenKey = entryKey + "_screen";
            Preference existing = targetParent.findPreference(screenKey);
            PreferenceScreen nestedScreen;
            if (existing instanceof PreferenceScreen existingScreen) {
                nestedScreen = existingScreen;
            } else {
                nestedScreen = buildScreenForEntry(getContext(), pm, entryKey, screenKey);
                if (nestedScreen == null) return;
                if (targetParent == currentParent) {
                    nestedScreen.setOrder(getOrder());
                }
                targetParent.addPreference(nestedScreen);
            }

            new Handler(Looper.getMainLooper()).postAtFrontOfQueue(() -> {
                try {
                    ensureOpaqueSettingsBackground(getContext());
                    currentParent.removePreference(this);
                    if (nestedScreen.getOnPreferenceClickListener() == null) {
                        nestedScreen.setOnPreferenceClickListener(pref -> {
                            styleSubScreenDialogWithToolbar(nestedScreen);
                            return false;
                        });
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "MusicAddonPreference attach runnable failure", ex);
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "MusicAddonPreference.onAttachedToActivity failure", ex);
        }
    }

    private static PreferenceGroup resolveTargetSubmenu(
            @Nullable PreferenceGroup root,
            PreferenceGroup fallback,
            String entryKey
    ) {
        if (root == null) return fallback;
        String[] keyHints;
        String[] titleHints;
        if (KEY_AUDIO_STREAM_INFO.equals(entryKey)) {
            keyHints = new String[]{"morphe_player_screen", "player_screen", "morphe_music_player"};
            titleHints = new String[]{"player"};
        } else {
            keyHints = new String[]{"morphe_general_screen", "general_screen", "morphe_music_general"};
            titleHints = new String[]{"general"};
        }
        PreferenceGroup matched = findSubmenuByHints(root, keyHints, titleHints);
        return (matched != null) ? matched : fallback;
    }

    @Nullable
    private static PreferenceGroup findSubmenuByHints(
            PreferenceGroup group,
            String[] keyHints,
            String[] titleHints
    ) {
        for (int i = 0, n = group.getPreferenceCount(); i < n; i++) {
            Preference child = group.getPreference(i);
            if (!(child instanceof PreferenceScreen screen)) continue;
            String key = screen.getKey();
            if (key != null) {
                String kl = key.toLowerCase(Locale.US);
                for (String hint : keyHints) {
                    if (kl.equals(hint) || kl.startsWith(hint)) {
                        return screen;
                    }
                }
            }
            CharSequence title = screen.getTitle();
            if (title != null) {
                String tl = title.toString().trim().toLowerCase(Locale.US);
                for (String th : titleHints) {
                    if (tl.equals(th)) {
                        return screen;
                    }
                }
            }
            PreferenceGroup deeper = findSubmenuByHints(screen, keyHints, titleHints);
            if (deeper != null) return deeper;
        }
        return null;
    }

    @Nullable
    private static PreferenceScreen buildScreenForEntry(
            Context context,
            PreferenceManager pm,
            String entryKey,
            String screenKey
    ) {
        if (KEY_TRANSPARENT_STATUS_BAR.equals(entryKey)) {
            return buildTransparentStatusBarScreen(context, pm, screenKey);
        }
        if (KEY_AUDIO_STREAM_INFO.equals(entryKey)) {
            return buildAudioStreamInfoScreen(context, pm, screenKey);
        }
        if (KEY_PLAYLIST_LIKE.equals(entryKey)) {
            return buildPlaylistLikeScreen(context, pm, screenKey);
        }
        return null;
    }

    // =========================================================================
    // 1. Transparent Status Bar Screen (Morphe -> General)
    // =========================================================================

    private static PreferenceScreen buildTransparentStatusBarScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Transparent status bar");
        screen.setSummary("Edge-to-edge transparent status bar across Home, Library, Playlists, and Search");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();

        Runnable refreshAvailability = () -> {
            boolean enabled = TransparentStatusBarFilter.ENABLED.get();
            for (Preference p : dependents) {
                p.setEnabled(enabled);
            }
        };

        PreferenceCategory mainCat = createCategory(context, "Transparent status bar");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                TransparentStatusBarFilter.ENABLED,
                "Enable transparent status bar",
                "Draw feeds, artwork, and backdrops cleanly behind the system status bar",
                checked -> {
                    TransparentStatusBarFilter.refreshFromSettings();
                    refreshAvailability.run();
                },
                true);

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                TransparentStatusBarFilter.TRANSPARENT_TOP_BAR,
                "Transparent main browse top bar",
                "Clear the top toolbar background on Home, Explore, and Library so content scrolls smoothly underneath",
                checked -> TransparentStatusBarFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                TransparentStatusBarFilter.DETAIL_PAGE_BLEED,
                "Playlist & album backdrop bleed",
                "Extend blurred playlist, album, artist, and podcast headers all the way to the top edge",
                checked -> TransparentStatusBarFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                TransparentStatusBarFilter.SUPPRESS_SCRIMS,
                "Remove status bar scrims",
                "Suppress tinted status bar scrims, shadows, and overlay bands",
                checked -> TransparentStatusBarFilter.refreshFromSettings(),
                false));

        PreferenceCategory safetyCat = createCategory(context, "Insets & layout");
        screen.addPreference(safetyCat);

        dependents.add(addSwitch(context, safetyCat, syncCallbacks,
                TransparentStatusBarFilter.SEARCH_SAFE_PADDING,
                "Fix Search bar inset spacing",
                "Keep exactly one status bar inset on the Search bar to prevent overlap or double gaps",
                checked -> TransparentStatusBarFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, safetyCat, syncCallbacks,
                TransparentStatusBarFilter.PROTECT_NOW_PLAYING,
                "Preserve Now Playing insets",
                "Keep YouTube Music's native status bar spacing on expanded Now Playing, Lyrics, and Up Next",
                checked -> TransparentStatusBarFilter.refreshFromSettings(),
                false));

        dependents.add(addSliderPreference(context, safetyCat, syncCallbacks,
                TransparentStatusBarFilter.EXTRA_TOP_PADDING_DP,
                "Extra top bar padding",
                0, 24, "dp",
                TransparentStatusBarFilter::refreshFromSettings));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset transparent status bar settings",
                "Restore all transparent status bar options to defaults", () -> {
                    TransparentStatusBarFilter.resetSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refreshAvailability.run();
                });

        refreshAvailability.run();
        return screen;
    }

    // =========================================================================
    // 2. Audio Stream Info Screen (Morphe -> Player)
    // =========================================================================

    private static PreferenceScreen buildAudioStreamInfoScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Audio stream info");
        screen.setSummary("Show live audio codec, bitrate, sample rate, and channels in Now Playing");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Preference[] stereoHolder = {null};

        Runnable refreshAvailability = () -> {
            boolean enabled = AudioStreamInfoFilter.ENABLED.get();
            boolean channelsOn = AudioStreamInfoFilter.SHOW_CHANNELS.get();
            for (Preference p : dependents) {
                if (p == stereoHolder[0]) {
                    p.setEnabled(enabled && channelsOn);
                } else {
                    p.setEnabled(enabled);
                }
            }
        };

        PreferenceCategory mainCat = createCategory(context, "Audio stream info");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                AudioStreamInfoFilter.ENABLED,
                "Show audio stream info",
                "Display live codec, bitrate, and sample rate below the song artist in Now Playing",
                checked -> {
                    AudioStreamInfoFilter.refreshFromSettings();
                    refreshAvailability.run();
                },
                false);

        PreferenceCategory fieldsCat = createCategory(context, "Displayed details");
        screen.addPreference(fieldsCat);

        dependents.add(addSwitch(context, fieldsCat, syncCallbacks,
                AudioStreamInfoFilter.SHOW_CODEC,
                "Show codec",
                "Display active audio codec (Opus, AAC-LC, HE-AAC, FLAC, E-AC-3, etc.)",
                checked -> AudioStreamInfoFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, fieldsCat, syncCallbacks,
                AudioStreamInfoFilter.SHOW_BITRATE,
                "Show bitrate",
                "Display the live stream bitrate in kbps",
                checked -> AudioStreamInfoFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, fieldsCat, syncCallbacks,
                AudioStreamInfoFilter.SHOW_SAMPLE_RATE,
                "Show sample rate",
                "Display the active hardware audio sample rate in kHz",
                checked -> AudioStreamInfoFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, fieldsCat, syncCallbacks,
                AudioStreamInfoFilter.SHOW_CHANNELS,
                "Show channel layout",
                "Display Mono, 5.1, or 7.1 when playing non-stereo streams",
                checked -> {
                    AudioStreamInfoFilter.refreshFromSettings();
                    refreshAvailability.run();
                },
                false));

        Preference stereoPref = addSwitch(context, fieldsCat, syncCallbacks,
                AudioStreamInfoFilter.SHOW_STEREO_LABEL,
                "Also show Stereo label",
                "Show \"Stereo\" for standard 2-channel streams",
                checked -> AudioStreamInfoFilter.refreshFromSettings(),
                false);
        stereoHolder[0] = stereoPref;
        dependents.add(stereoPref);

        PreferenceCategory styleCat = createCategory(context, "Appearance");
        screen.addPreference(styleCat);

        dependents.add(addChoicePreference(context, styleCat, syncCallbacks,
                AudioStreamInfoFilter.SEPARATOR_STYLE,
                "Field separator",
                new String[]{"DOT", "PIPE", "BULLET", "SLASH", "SPACE"},
                new String[]{"Middle dot ( · )", "Vertical bar ( | )", "Bullet ( • )", "Slash ( / )", "Double space"},
                AudioStreamInfoFilter::refreshFromSettings));

        dependents.add(addSwitch(context, styleCat, syncCallbacks,
                AudioStreamInfoFilter.UPPERCASE_TEXT,
                "Uppercase text",
                "Render the stream info line in uppercase letters",
                checked -> AudioStreamInfoFilter.refreshFromSettings(),
                false));

        dependents.add(addSliderPreference(context, styleCat, syncCallbacks,
                AudioStreamInfoFilter.TEXT_SIZE_SP,
                "Text size",
                9, 18, "sp",
                AudioStreamInfoFilter::refreshFromSettings));

        dependents.add(addSliderPreference(context, styleCat, syncCallbacks,
                AudioStreamInfoFilter.TEXT_OPACITY_PCT,
                "Text opacity",
                35, 100, "%",
                AudioStreamInfoFilter::refreshFromSettings));

        dependents.add(addSliderPreference(context, styleCat, syncCallbacks,
                AudioStreamInfoFilter.TOP_MARGIN_DP,
                "Top spacing",
                0, 12, "dp",
                AudioStreamInfoFilter::refreshFromSettings));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset audio stream info settings",
                "Restore all audio stream info options to defaults", () -> {
                    AudioStreamInfoFilter.resetSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refreshAvailability.run();
                });

        refreshAvailability.run();
        return screen;
    }

    // =========================================================================
    // 3. Playlist Song Like Button Screen (Morphe -> General)
    // =========================================================================

    private static PreferenceScreen buildPlaylistLikeScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Playlist song like button");
        screen.setSummary("Add quick Like buttons to playlist, album, Recap, and Up Next song rows");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Preference[] sparklesHolder = {null};

        Runnable refreshAvailability = () -> {
            boolean enabled = PlaylistLikeButtonFilter.ENABLED.get();
            boolean animateOn = PlaylistLikeButtonFilter.ANIMATE_TAP.get();
            for (Preference p : dependents) {
                if (p == sparklesHolder[0]) {
                    p.setEnabled(enabled && animateOn);
                } else {
                    p.setEnabled(enabled);
                }
            }
        };

        PreferenceCategory mainCat = createCategory(context, "Playlist song like button");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                PlaylistLikeButtonFilter.ENABLED,
                "Enable song like buttons",
                "Show an inline Like button next to each song's 3-dot menu",
                checked -> {
                    PlaylistLikeButtonFilter.refreshFromSettings();
                    refreshAvailability.run();
                },
                false);

        PreferenceCategory whereCat = createCategory(context, "Where to show");
        screen.addPreference(whereCat);

        dependents.add(addSwitch(context, whereCat, syncCallbacks,
                PlaylistLikeButtonFilter.SHOW_IN_PLAYLISTS,
                "Show in playlists & albums",
                "Display like buttons on playlist and album track rows",
                checked -> PlaylistLikeButtonFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, whereCat, syncCallbacks,
                PlaylistLikeButtonFilter.SHOW_IN_QUEUE,
                "Show in Up Next queue",
                "Display like buttons on rows inside the Now Playing Up Next queue",
                checked -> PlaylistLikeButtonFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, whereCat, syncCallbacks,
                PlaylistLikeButtonFilter.SHOW_IN_LITHO,
                "Show in Recap & Litho lists",
                "Display like buttons on Recap and dynamically rendered playlist lists",
                checked -> PlaylistLikeButtonFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, whereCat, syncCallbacks,
                PlaylistLikeButtonFilter.HIDE_IN_LIKED_PLAYLIST,
                "Hide inside Liked Music playlist",
                "Hide redundant like buttons while browsing your Liked Music playlist",
                checked -> PlaylistLikeButtonFilter.refreshFromSettings(),
                false));

        PreferenceCategory styleCat = createCategory(context, "Icon & feedback");
        screen.addPreference(styleCat);

        dependents.add(addChoicePreference(context, styleCat, syncCallbacks,
                PlaylistLikeButtonFilter.ICON_STYLE,
                "Icon style",
                new String[]{"THUMB", "HEART"},
                new String[]{"YouTube thumbs-up", "Heart"},
                PlaylistLikeButtonFilter::refreshFromSettings));

        dependents.add(addChoicePreference(context, styleCat, syncCallbacks,
                PlaylistLikeButtonFilter.LIKED_COLOR,
                "Liked icon accent color",
                new String[]{"WHITE", "YOUTUBE_RED", "CORAL", "GOLD", "MINT"},
                new String[]{"White (YouTube default)", "YouTube Pink-Red", "Warm Coral", "Gold", "Mint Green"},
                PlaylistLikeButtonFilter::refreshFromSettings));

        dependents.add(addSliderPreference(context, styleCat, syncCallbacks,
                PlaylistLikeButtonFilter.ICON_SIZE_DP,
                "Icon size",
                16, 28, "dp",
                PlaylistLikeButtonFilter::refreshFromSettings));

        dependents.add(addSwitch(context, styleCat, syncCallbacks,
                PlaylistLikeButtonFilter.ANIMATE_TAP,
                "Animate like & unlike taps",
                "Play the spring pop animation when toggling a song's like state",
                checked -> {
                    PlaylistLikeButtonFilter.refreshFromSettings();
                    refreshAvailability.run();
                },
                false));

        Preference sparklesPref = addSwitch(context, styleCat, syncCallbacks,
                PlaylistLikeButtonFilter.SHOW_SPARKLES,
                "Celebratory sparkle burst",
                "Show radial sparkles and glow ring when liking a song",
                checked -> PlaylistLikeButtonFilter.refreshFromSettings(),
                false);
        sparklesHolder[0] = sparklesPref;
        dependents.add(sparklesPref);

        dependents.add(addSwitch(context, styleCat, syncCallbacks,
                PlaylistLikeButtonFilter.HAPTIC_FEEDBACK,
                "Haptic feedback on tap",
                "Trigger a light haptic click when liking or unliking a song",
                null,
                false));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset playlist like button settings",
                "Restore all playlist like button options to defaults", () -> {
                    PlaylistLikeButtonFilter.resetSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refreshAvailability.run();
                });

        refreshAvailability.run();
        return screen;
    }

    // =========================================================================
    // Shared Native Morphe Preference Builders
    // =========================================================================

    private static PreferenceCategory createCategory(Context context, String title) {
        PreferenceCategory cat = new TitledPreferenceCategory(context);
        cat.setTitle(title);
        return cat;
    }

    private interface BooleanCallback {
        void onChanged(boolean value);
    }

    private static SwitchPreference addSwitch(
            Context context,
            PreferenceGroup parent,
            List<Runnable> syncCallbacks,
            BooleanSetting setting,
            String title,
            String summary,
            @Nullable BooleanCallback onChanged,
            boolean promptRestart
    ) {
        SwitchPreference sp = new SwitchPreference(context);
        sp.setKey(setting.key);
        sp.setPersistent(false);
        sp.setTitle(title);
        sp.setSummary(summary);
        sp.setChecked(setting.get());
        sp.setOnPreferenceChangeListener((pref, newValue) -> {
            boolean checked = Boolean.TRUE.equals(newValue);
            setting.save(checked);
            if (onChanged != null) onChanged.onChanged(checked);
            if (promptRestart) {
                M3NavigationFilter.promptRestart(context);
            }
            return true;
        });
        parent.addPreference(sp);
        syncCallbacks.add(() -> sp.setChecked(setting.get()));
        return sp;
    }

    private static Preference addSliderPreference(
            Context context,
            PreferenceGroup parent,
            List<Runnable> syncCallbacks,
            IntegerSetting setting,
            String title,
            int minVal,
            int maxVal,
            String unit,
            @Nullable Runnable onApplied
    ) {
        Preference pref = new Preference(context);
        pref.setKey(setting.key);
        pref.setPersistent(false);
        pref.setTitle(title);

        Runnable syncSummary = () -> {
            int cur = Math.max(minVal, Math.min(maxVal, setting.get()));
            pref.setSummary(cur + unit + "  (default: " + setting.defaultValue + unit + ")");
        };
        syncSummary.run();
        syncCallbacks.add(syncSummary);

        pref.setOnPreferenceClickListener(p -> {
            int currentVal = Math.max(minVal, Math.min(maxVal, setting.get()));
            int[] pendingVal = {currentVal};

            LinearLayout container = new LinearLayout(context);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(Dim.dp8, Dim.dp8, Dim.dp8, Dim.dp4);

            TextView valueTv = new TextView(context);
            valueTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            valueTv.setTextColor(ThemeUtils.getAppForegroundColor());
            valueTv.setGravity(Gravity.CENTER_HORIZONTAL);
            valueTv.setText(currentVal + unit);
            container.addView(valueTv);

            SeekBar seekBar = new SeekBar(context);
            seekBar.setMax(maxVal - minVal);
            seekBar.setProgress(currentVal - minVal);
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            sbLp.topMargin = Dim.dp10;
            seekBar.setLayoutParams(sbLp);
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    pendingVal[0] = minVal + progress;
                    valueTv.setText(pendingVal[0] + unit);
                }

                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });
            container.addView(seekBar);

            new CustomDialog.Builder(context)
                    .setTitle(title)
                    .addContent(container)
                    .setOkButton(() -> {
                        setting.save(pendingVal[0]);
                        syncSummary.run();
                        if (onApplied != null) onApplied.run();
                    })
                    .setCancelButton()
                    .setNeutralButton("Reset", () -> {
                        int def = Math.max(minVal, Math.min(maxVal, setting.defaultValue));
                        pendingVal[0] = def;
                        seekBar.setProgress(def - minVal);
                        valueTv.setText(def + unit);
                    })
                    .keepOpenOnNeutralClick()
                    .show();
            return true;
        });
        parent.addPreference(pref);
        return pref;
    }

    private static Preference addChoicePreference(
            Context context,
            PreferenceGroup parent,
            List<Runnable> syncCallbacks,
            StringSetting setting,
            String title,
            String[] values,
            String[] labels,
            @Nullable Runnable onApplied
    ) {
        Preference pref = new Preference(context);
        pref.setKey(setting.key);
        pref.setPersistent(false);
        pref.setTitle(title);

        Runnable syncSummary = () -> {
            String cur = setting.get();
            String label = labels[0];
            for (int i = 0; i < values.length; i++) {
                if (values[i].equals(cur)) {
                    label = labels[i];
                    break;
                }
            }
            pref.setSummary(label);
        };
        syncSummary.run();
        syncCallbacks.add(syncSummary);

        pref.setOnPreferenceClickListener(p -> {
            String current = setting.get();
            int selectedIdx = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i].equals(current)) {
                    selectedIdx = i;
                    break;
                }
            }
            int[] pendingIdx = {selectedIdx};
            int fg = ThemeUtils.getAppForegroundColor();

            RadioGroup group = new RadioGroup(context);
            group.setOrientation(RadioGroup.VERTICAL);
            group.setPadding(Dim.dp4, Dim.dp4, Dim.dp4, Dim.dp4);
            RadioButton[] buttons = new RadioButton[values.length];
            for (int i = 0; i < values.length; i++) {
                RadioButton rb = new RadioButton(context);
                rb.setId(View.generateViewId());
                rb.setText(labels[i]);
                rb.setTextColor(fg);
                rb.setButtonTintList(ColorStateList.valueOf(fg));
                rb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                rb.setPadding(Dim.dp8, Dim.dp8, Dim.dp8, Dim.dp8);
                int idx = i;
                rb.setOnCheckedChangeListener((btn, isChecked) -> {
                    if (isChecked) pendingIdx[0] = idx;
                });
                group.addView(rb);
                buttons[i] = rb;
            }
            buttons[selectedIdx].setChecked(true);

            new CustomDialog.Builder(context)
                    .setTitle(title)
                    .addContent(group)
                    .setOkButton(() -> {
                        setting.save(values[pendingIdx[0]]);
                        syncSummary.run();
                        if (onApplied != null) onApplied.run();
                    })
                    .setCancelButton()
                    .show();
            return true;
        });
        parent.addPreference(pref);
        return pref;
    }

    private static void addResetPreference(
            Context context,
            PreferenceGroup parent,
            String title,
            String summary,
            Runnable onConfirm
    ) {
        Preference resetPref = new Preference(context);
        resetPref.setPersistent(false);
        resetPref.setTitle(title);
        resetPref.setSummary(summary);
        resetPref.setOnPreferenceClickListener(p -> {
            new CustomDialog.Builder(context)
                    .setTitle(title)
                    .setMessage("Restore these settings back to their default values?")
                    .setOkButton(onConfirm)
                    .setCancelButton()
                    .show();
            return true;
        });
        parent.addPreference(resetPref);
    }

    // =========================================================================
    // Dialog / Sub-Screen Toolbar & Background Helpers
    // =========================================================================

    private static void ensureOpaqueSettingsBackground(@Nullable Context context) {
        try {
            Activity activity = resolveActivity(context);
            if (activity == null) return;
            Window window = activity.getWindow();
            if (window == null) return;
            int bgColor = ThemeUtils.getAppBackgroundColor() | 0xFF000000;
            window.setBackgroundDrawable(new ColorDrawable(bgColor));
            View decor = window.getDecorView();
            if (decor != null) decor.setBackgroundColor(bgColor);
            View content = activity.findViewById(android.R.id.content);
            if (content != null) content.setBackgroundColor(bgColor);
            int fragContainerId = ResourceUtils.getIdentifier(ResourceType.ID, "morphe_settings_fragments");
            if (fragContainerId != 0) {
                View fragContainer = activity.findViewById(fragContainerId);
                if (fragContainer != null) fragContainer.setBackgroundColor(bgColor);
            }
            View listView = activity.findViewById(android.R.id.list);
            if (listView != null) listView.setBackgroundColor(bgColor);
        } catch (Exception ex) {
            Logger.printException(() -> "ensureOpaqueSettingsBackground failure", ex);
        }
    }

    @Nullable
    private static Activity resolveActivity(@Nullable Context context) {
        while (context instanceof ContextWrapper cw) {
            if (cw instanceof Activity act) return act;
            context = cw.getBaseContext();
        }
        return null;
    }

    @Nullable
    private static PreferenceGroup resolveRootPreferenceScreen(PreferenceManager pm) {
        try {
            Method m = PreferenceManager.class.getDeclaredMethod("getPreferenceScreen");
            m.setAccessible(true);
            Object rootObj = m.invoke(pm);
            if (rootObj instanceof PreferenceGroup rootGroup) {
                return rootGroup;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "resolveRootPreferenceScreen failure", ex);
        }
        return null;
    }

    @Nullable
    private PreferenceGroup resolveParentGroup(@Nullable PreferenceGroup rootGroup) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PreferenceGroup p = getParent();
            if (p != null) return p;
        }
        if (rootGroup != null) {
            return findParentRecursive(rootGroup, this);
        }
        return null;
    }

    @Nullable
    private static PreferenceGroup findParentRecursive(PreferenceGroup group, Preference target) {
        for (int i = 0, count = group.getPreferenceCount(); i < count; i++) {
            Preference child = group.getPreference(i);
            if (child == target) return group;
            if (child instanceof PreferenceGroup childGroup) {
                PreferenceGroup found = findParentRecursive(childGroup, target);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void styleSubScreenDialogWithToolbar(PreferenceScreen screen) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Dialog dialog = screen.getDialog();
                if (dialog == null || !dialog.isShowing()) return;
                Window window = dialog.getWindow();
                if (window == null) return;
                Context ctx = dialog.getContext();
                int bgColor = ThemeUtils.getAppBackgroundColor() | 0xFF000000;
                int fgColor = ThemeUtils.getAppForegroundColor();
                window.setBackgroundDrawable(new ColorDrawable(bgColor));
                View decor = window.getDecorView();
                if (decor != null) decor.setBackgroundColor(bgColor);

                View list = dialog.findViewById(android.R.id.list);
                if (!(list instanceof ListView) || !(list.getParent() instanceof ViewGroup parent)) return;
                if (parent.findViewWithTag("morphe_music_addon_toolbar") != null) return;

                int idx = parent.indexOfChild(list);
                ViewGroup.LayoutParams origLp = list.getLayoutParams();
                parent.removeView(list);

                LinearLayout wrapper = new LinearLayout(ctx);
                wrapper.setOrientation(LinearLayout.VERTICAL);
                wrapper.setBackgroundColor(bgColor);
                wrapper.setFitsSystemWindows(true);

                Toolbar toolbar = new Toolbar(ctx);
                toolbar.setTag("morphe_music_addon_toolbar");
                toolbar.setTitle(screen.getTitle());
                toolbar.setTitleTextColor(fgColor);
                toolbar.setBackgroundColor(bgColor);
                toolbar.setNavigationContentDescription("Back");
                toolbar.setNavigationOnClickListener(v -> dialog.dismiss());
                int backRes = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, "morphe_settings_toolbar_arrow_left");
                if (backRes != 0) {
                    toolbar.setNavigationIcon(backRes);
                }

                wrapper.addView(toolbar, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Dim.dp(56)
                ));
                wrapper.addView(list, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
                ));
                wrapper.setOnApplyWindowInsetsListener((v, insets) -> {
                    int top = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                            ? insets.getInsets(WindowInsets.Type.statusBars()).top
                            : insets.getSystemWindowInsetTop();
                    int bottom = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                            ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                            : insets.getSystemWindowInsetBottom();
                    v.setPadding(0, top, 0, bottom);
                    return insets;
                });
                parent.addView(wrapper, idx, origLp);
            } catch (Exception ex) {
                Logger.printException(() -> "styleSubScreenDialogWithToolbar failure", ex);
            }
        });
    }
}
