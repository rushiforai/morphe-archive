/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoHiddenLab.java

package app.zaxor.extension.duolingo;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

public final class DuolingoHiddenLab {

    // Verified hidden Activities in Duolingo 6.108.3+
    public static final String ACT_DUOWORLD_UNITY = "com.duolingo.feature.unity.DuoWorldUnityActivity";
    public static final String ACT_MUSIC_UNITY = "com.duolingo.feature.unity.MusicUnityActivity";

    public static final String ACT_FEATURE_FLAG_OVERRIDE = "com.duolingo.debug.FeatureFlagOverrideDebugActivity";
    public static final String ACT_SERVER_EXPERIMENTS = "com.duolingo.feature.experiments.debug.ServerExperimentsDebugActivity";
    public static final String ACT_CLIENT_EXPERIMENTS = "com.duolingo.feature.experiments.debug.ClientExperimentDebugScreenActivity";
    public static final String ACT_COUNTRY_OVERRIDE = "com.duolingo.debug.CountryOverrideActivity";
    public static final String ACT_UI_LANG_OVERRIDE = "com.duolingo.debug.UiLanguageOverrideDebugActivity";
    public static final String ACT_LIVE_STRINGS = "com.duolingo.feature.localization.livestrings.LiveStringsDebugActivity";
    public static final String ACT_PROTOTYPE_SETTINGS = "com.duolingo.feature.debug.settings.prototype.PrototypeDebugSettingsActivity";
    public static final String ACT_PROTOTYPE_VIEWER = "com.duolingo.feature.debug.settings.prototype.viewer.PrototypeViewerActivity";
    public static final String ACT_SERVICE_MAPPING = "com.duolingo.feature.debug.settings.service.mapping.ServiceMappingDebugSettingActivity";

    public static final String ACT_FOCUS_ONBOARDING = "com.duolingo.feature.focus.mode.onboarding.FocusModeOnboardingActivity";
    public static final String ACT_FOCUS_BLOCKING = "com.duolingo.feature.focus.mode.settings.FocusModeBlockingSettingsActivity";
    public static final String ACT_FOCUS_DEBUG = "com.duolingo.feature.debug.settings.focusmode.FocusModeDebugActivity";
    public static final String ACT_STREAK_ALARM_DEBUG = "com.duolingo.debug.StreakAlarmDebugActivity";
    public static final String ACT_STREAK_ALARM_RING = "com.duolingo.feature.streak.alarm.StreakAlarmRingActivity";

    public static final String ACT_CHESS_DAILY_HOME = "com.duolingo.feature.chess.dailypuzzle.home.ChessDailyPuzzleHomeActivity";
    public static final String ACT_CHESS_DAILY_SESSION = "com.duolingo.feature.chess.dailypuzzle.session.ChessDailyPuzzleActivity";
    public static final String ACT_CHESS_SANDBOX = "com.duolingo.feature.chess.sandbox.ChessSandboxActivity";
    public static final String ACT_CHESS_ELO = "com.duolingo.feature.chess.elo.ChessEloDetailActivity";
    public static final String ACT_CHESS_PVP = "com.duolingo.chess.pvp.ChessPvpActivity";
    public static final String ACT_CHESS_DEBUG = "com.duolingo.feature.debug.settings.chess.ChessDebugSettingsActivity";
    public static final String ACT_CHESS_FEN_DEBUG = "com.duolingo.feature.debug.settings.chess.ChessMatchStartingFenDebugSettingsActivity";

    public static final String ACT_MATH_CALCULATOR = "com.duolingo.feature.math.calculator.ScientificCalculatorActivity";
    public static final String ACT_MATH_SANDBOX = "com.duolingo.feature.math.sandbox.MathSandboxActivity";
    public static final String ACT_MATH_TUTOR = "com.duolingo.math.tutor.MathTutorActivity";
    public static final String ACT_MATH_PATH_DEBUG = "com.duolingo.debug.math.MathPathDebuggerActivity";
    public static final String ACT_MATH_SESSION_DEBUG = "com.duolingo.debug.math.MathSessionDebugSettingsActivity";

    public static final String ACT_MUSIC_NOTE_SANDBOX = "com.duolingo.feature.music.ui.sandbox.note.MusicNoteSandboxActivity";
    public static final String ACT_MUSIC_CIRCLE_SANDBOX = "com.duolingo.feature.music.ui.sandbox.circletoken.MusicCircleTokenSandboxActivity";
    public static final String ACT_MUSIC_DND_SANDBOX = "com.duolingo.feature.music.ui.sandbox.draganddrop.MusicDragAndDropSandboxActivity";
    public static final String ACT_MUSIC_SCORE_SANDBOX = "com.duolingo.feature.music.ui.sandbox.scoreparser.MusicScoreParserSandboxActivity";
    public static final String ACT_MUSIC_STAFF_SANDBOX = "com.duolingo.feature.music.ui.sandbox.staffplay.MusicStaffPlaySandboxActivity";
    public static final String ACT_MUSIC_AUDIO_SANDBOX = "com.duolingo.feature.music.ui.sandbox.audiotokenET.MusicAudioTokenETSandboxActivity";
    public static final String ACT_MUSIC_BETA_PATH = "com.duolingo.feature.debug.settings.music.betapath.MusicBetaPathDebugActivity";

    public static final String ACT_SHARD_COLLECTIONS = "com.duolingo.feature.shardcollections.ShardCollectionsActivity";
    public static final String ACT_REWARD_ROAD = "com.duolingo.feature.liveevents.rewardroad.RewardRoadActivity";
    public static final String ACT_AVATAR_SUITS_DEBUG = "com.duolingo.debug.AvatarSuitsDebugActivity";
    public static final String ACT_COMBO_RUN_DEBUG = "com.duolingo.debug.ComboRunDebugActivity";
    public static final String ACT_GIFTING_HUB_DEBUG = "com.duolingo.debug.GiftingHubDebugActivity";
    public static final String ACT_HOOTCAMP_DEBUG = "com.duolingo.feature.hootcamp.HootcampDebugActivity";
    public static final String ACT_LINKEDIN_SYNC = "com.duolingo.feature.score.linkedin.ScoreLinkedInManuallySyncActivity";

    public static final String ACT_COMPOSE_GALLERY = "com.duolingo.feature.design.system.ComposeComponentGalleryActivity";
    public static final String ACT_ANIMATION_TESTER = "com.duolingo.feature.animation.tester.impl.AnimationTesterActivity";
    public static final String ACT_RIVE_TESTING = "com.duolingo.debug.animation.RiveTestingActivity";
    public static final String ACT_HAPTICS_PLAYER = "com.duolingo.feature.haptics.debug.HapticsPlayerDebugActivity";
    public static final String ACT_DISK_ANALYSIS = "com.duolingo.debug.DiskAnalysisActivity";
    public static final String ACT_APP_ICON_DEBUG = "com.duolingo.feature.appicon.AppIconDebugActivity";

    public static final String[] LAUNCHER_ALIAS_CLASSES = new String[]{
            "com.duolingo.app.LoginActivity",
            "com.duolingo.app.StreakSocietyLauncher",
            "com.duolingo.app.SeasonalLauncher1",
            "com.duolingo.app.SeasonalLauncher2",
            "com.duolingo.app.SeasonalLauncher3",
            "com.duolingo.app.UnhingedSickLauncher",
            "com.duolingo.app.UnhingedCryLauncher",
            "com.duolingo.app.UnhingedStuffLauncher",
            "com.duolingo.app.InactiveDarkLauncher",
            "com.duolingo.app.InactiveHorrorLauncher",
            "com.duolingo.app.InactiveBlobFishLauncher",
            "com.duolingo.app.InactiveChickenLauncher",
            "com.duolingo.app.InactiveBoneLauncher",
            "com.duolingo.app.StreakFrozenLauncher1",
            "com.duolingo.app.StreakSaverLauncher"
    };

    public static final String[] LAUNCHER_ALIAS_LABELS = new String[]{
            "Default Green Duo (LoginActivity)",
            "Streak Society Flame (StreakSocietyLauncher)",
            "Seasonal Theme #1 (SeasonalLauncher1)",
            "Seasonal Theme #2 (SeasonalLauncher2)",
            "Seasonal Theme #3 (SeasonalLauncher3)",
            "Unhinged Sick Duo (UnhingedSickLauncher)",
            "Unhinged Crying Duo (UnhingedCryLauncher)",
            "Unhinged Melting Duo (UnhingedStuffLauncher)",
            "Inactive Dark Duo (InactiveDarkLauncher)",
            "Inactive Horror Duo (InactiveHorrorLauncher)",
            "Inactive BlobFish Duo (InactiveBlobFishLauncher)",
            "Inactive Chicken Duo (InactiveChickenLauncher)",
            "Inactive Skeleton Duo (InactiveBoneLauncher)",
            "Streak Frozen Ice Duo (StreakFrozenLauncher1)",
            "Streak Saver Alert Duo (StreakSaverLauncher)"
    };

    public static final String[] HIDDEN_DEEP_LINKS = new String[]{
            "duolingo://duo_cup_suits_intro",
            "duolingo://avatar_suits_update",
            "duolingo://daily-chess-puzzle",
            "duolingo://chess-launch",
            "duolingo://licensed_music/",
            "duolingo:///focus_mode_intro",
            "duolingo://score-linkedin-landing",
            "duolingo://mm",
            "duolingo://shared_streak"
    };

    private DuolingoHiddenLab() {}

    public static boolean isAnyHiddenLabFeatureApplied() {
        return DuolingoSettings.isApplied(DuolingoPatchFeature.HIDDEN_LAB_HUB)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.DUOWORLD_3D_FAB)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.FOCUS_MODE_APP_BLOCKER)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.STREAK_ALARM_CLOCK)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.CHESS_HIDDEN_MODES)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.MATH_CALCULATOR_SANDBOX)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.MUSIC_SANDBOXES_SUITE)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.EXPERIMENT_FLAGS_LAB)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.SHARD_EVENTS_AVATAR_LAB)
                || DuolingoSettings.isApplied(DuolingoPatchFeature.CUSTOM_LAUNCHER_ICON_PICKER);
    }

    public static boolean launchInternalActivity(Activity activity, String className, String langMode) {
        if (activity == null || className == null || className.isEmpty()) return false;
        try {
            Intent intent = new Intent();
            intent.setClassName(activity.getPackageName(), className);
            activity.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            Toast.makeText(activity,
                    AuroraI18n.localize(langMode,
                            "Hidden screen unavailable on this build: " + simpleName(className),
                            "Màn hình ẩn không khả dụng trên bản build này: " + simpleName(className)),
                    Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    public static boolean launchDeepLink(Activity activity, String uriString, String langMode) {
        if (activity == null || uriString == null || uriString.isEmpty()) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriString));
            intent.setPackage(activity.getPackageName());
            activity.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            Toast.makeText(activity,
                    AuroraI18n.localize(langMode,
                            "Deep link unavailable: " + uriString,
                            "Liên kết ẩn không khả dụng: " + uriString),
                    Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    public static boolean applyCustomLauncherIcon(Activity activity, String targetAliasClass, String langMode) {
        if (activity == null || targetAliasClass == null || targetAliasClass.isEmpty()) return false;
        PackageManager pm = activity.getPackageManager();
        if (pm == null) return false;
        String pkg = activity.getPackageName();
        DuolingoHooks.setManualIconSwapInProgress(true);
        try {
            for (String alias : LAUNCHER_ALIAS_CLASSES) {
                int state = alias.equals(targetAliasClass)
                        ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                try {
                    pm.setComponentEnabledSetting(
                            new ComponentName(pkg, alias),
                            state,
                            PackageManager.DONT_KILL_APP);
                } catch (Throwable ignored) {}
            }
            Toast.makeText(activity,
                    AuroraI18n.localize(langMode,
                            "Applied hidden launcher icon: " + simpleName(targetAliasClass),
                            "Đã đổi sang icon ẩn: " + simpleName(targetAliasClass)),
                    Toast.LENGTH_SHORT).show();
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            DuolingoHooks.setManualIconSwapInProgress(false);
        }
    }

    public static String simpleName(String fqcn) {
        if (fqcn == null) return "";
        int dot = fqcn.lastIndexOf('.');
        return dot >= 0 && dot + 1 < fqcn.length() ? fqcn.substring(dot + 1) : fqcn;
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        DuolingoSettings.init(activity);

        final AuroraTokens.BrandSpec brand = DuolingoSettingsDialog.brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = DuolingoSettings.isVietnamese();
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, langMode);
        dialog.setContentView(host);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        content.setPadding(pad, pad, pad, pad * 2);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 1. DuoWorld 3D Unity & Music Unity
        if (DuolingoSettings.isActive(DuolingoPatchFeature.DUOWORLD_3D_FAB)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "DuoWorld 3D Unity & Interactive Worlds", "Thế Giới 3D DuoWorld Unity")));
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🌍 Launch DuoWorld 3D Unity Activity", "🌍 Mở Thế Giới 3D DuoWorld (Unity)"),
                    1, v -> launchInternalActivity(activity, ACT_DUOWORLD_UNITY, langMode)));
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🎹 Launch Music Unity Engine", "🎹 Mở Engine Âm Nhạc Unity"),
                    1, v -> launchInternalActivity(activity, ACT_MUSIC_UNITY, langMode)));
        }

        // 2. Experiments, Feature Flags & Locale Lab
        if (DuolingoSettings.isActive(DuolingoPatchFeature.EXPERIMENT_FLAGS_LAB)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "Feature Flags, Experiments & Locale Overrides", "Cờ Tính Năng, Thử Nghiệm & Đổi Quốc Gia")));
            addPickerButton(activity, content, p, langMode,
                    "🧪 Open Experiments & Flags Picker (9 Tools)",
                    "🧪 Chọn Công Cụ Cờ Tính Năng & Thử Nghiệm (9 Mục)",
                    new String[]{
                            "Feature Flag Override Debug",
                            "Server Experiments Debug",
                            "Client Experiments Debug",
                            "Country Override Lab",
                            "UI Language Override Lab",
                            "LiveStrings OTA Localization Debug",
                            "Prototype Debug Settings",
                            "Prototype Viewer",
                            "Service Mapping Debug"
                    },
                    new String[]{
                            ACT_FEATURE_FLAG_OVERRIDE,
                            ACT_SERVER_EXPERIMENTS,
                            ACT_CLIENT_EXPERIMENTS,
                            ACT_COUNTRY_OVERRIDE,
                            ACT_UI_LANG_OVERRIDE,
                            ACT_LIVE_STRINGS,
                            ACT_PROTOTYPE_SETTINGS,
                            ACT_PROTOTYPE_VIEWER,
                            ACT_SERVICE_MAPPING
                    });
        }

        // 3. Focus Mode App Blocker & Streak Alarm Clock
        if (DuolingoSettings.isActive(DuolingoPatchFeature.FOCUS_MODE_APP_BLOCKER)
                || DuolingoSettings.isActive(DuolingoPatchFeature.STREAK_ALARM_CLOCK)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "Focus Mode App Blocker & Streak Alarm", "Chặn App Tập Trung & Báo Thức Streak")));
            if (DuolingoSettings.isActive(DuolingoPatchFeature.FOCUS_MODE_APP_BLOCKER)
                    || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
                addPickerButton(activity, content, p, langMode,
                        "🧘 Open Focus Mode App Blocker Tools",
                        "🧘 Mở Bộ Công Cụ Chặn App Focus Mode",
                        new String[]{
                                "Focus Mode Onboarding",
                                "Focus Mode Settings",
                                "Focus Mode App Blocking List",
                                "Focus Mode Debug Controls"
                        },
                        new String[]{
                                ACT_FOCUS_ONBOARDING,
                                DuolingoStudyStudio.ACT_FOCUS_MODE_SETTINGS,
                                ACT_FOCUS_BLOCKING,
                                ACT_FOCUS_DEBUG
                        });
            }
            if (DuolingoSettings.isActive(DuolingoPatchFeature.STREAK_ALARM_CLOCK)
                    || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
                content.addView(AuroraComponents.makeButton(activity, p,
                        AuroraI18n.localize(langMode, "⏰ Open Streak Alarm Debug & Config", "⏰ Mở Cài Đặt Báo Thức Streak Ẩn"),
                        1, v -> launchInternalActivity(activity, ACT_STREAK_ALARM_DEBUG, langMode)));
                content.addView(AuroraComponents.makeButton(activity, p,
                        AuroraI18n.localize(langMode, "🔔 Preview Streak Alarm Ring Screen", "🔔 Xem Trước Màn Hình Chuông Báo Thức Streak"),
                        1, v -> launchInternalActivity(activity, ACT_STREAK_ALARM_RING, langMode)));
            }
        }

        // 4. Chess Hidden Modes
        if (DuolingoSettings.isActive(DuolingoPatchFeature.CHESS_HIDDEN_MODES)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "Chess PvP, Daily Puzzle & Sandbox", "Cờ Vua PvP, Câu Đố Ngày & Sandbox")));
            addPickerButton(activity, content, p, langMode,
                    "♟ Open Hidden Chess Modes (7 Screens)",
                    "♟ Mở Các Chế Độ Cờ Vua Ẩn (7 Màn Hình)",
                    new String[]{
                            "Chess Daily Puzzle Home",
                            "Chess Daily Puzzle Session",
                            "Chess Sandbox Board",
                            "Chess Elo Rating Detail",
                            "Chess Online PvP Match",
                            "Chess Debug Settings",
                            "Chess Custom FEN Setup"
                    },
                    new String[]{
                            ACT_CHESS_DAILY_HOME,
                            ACT_CHESS_DAILY_SESSION,
                            ACT_CHESS_SANDBOX,
                            ACT_CHESS_ELO,
                            ACT_CHESS_PVP,
                            ACT_CHESS_DEBUG,
                            ACT_CHESS_FEN_DEBUG
                    });
        }

        // 5. Math Calculator, AI Tutor & Sandbox
        if (DuolingoSettings.isActive(DuolingoPatchFeature.MATH_CALCULATOR_SANDBOX)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "Math Scientific Calculator, Tutor & Sandbox", "Máy Tính Khoa Học, Gia Sư Toán & Sandbox")));
            addPickerButton(activity, content, p, langMode,
                    "🧮 Open Hidden Math Lab (5 Screens)",
                    "🧮 Mở Phòng Thí Nghiệm Toán Ẩn (5 Màn Hình)",
                    new String[]{
                            "Scientific Calculator",
                            "Math Interactive Sandbox",
                            "Math AI Tutor",
                            "Math Path Debugger",
                            "Math Session Debug Settings"
                    },
                    new String[]{
                            ACT_MATH_CALCULATOR,
                            ACT_MATH_SANDBOX,
                            ACT_MATH_TUTOR,
                            ACT_MATH_PATH_DEBUG,
                            ACT_MATH_SESSION_DEBUG
                    });
        }

        // 6. Music 6-Sandbox Suite
        if (DuolingoSettings.isActive(DuolingoPatchFeature.MUSIC_SANDBOXES_SUITE)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "Music 6-Sandbox Suite & Beta Path", "Bộ 6 Sandbox Âm Nhạc & Lộ Trình Beta")));
            addPickerButton(activity, content, p, langMode,
                    "🎵 Open Hidden Music Sandboxes (7 Screens)",
                    "🎵 Mở Bộ Sandbox Âm Nhạc Ẩn (7 Màn Hình)",
                    new String[]{
                            "Music Note Sandbox",
                            "Music Circle Token Sandbox",
                            "Music Drag & Drop Sandbox",
                            "Music Score Parser Sandbox",
                            "Music Staff Play Sandbox",
                            "Music Audio Token ET Sandbox",
                            "Music Beta Path Debug"
                    },
                    new String[]{
                            ACT_MUSIC_NOTE_SANDBOX,
                            ACT_MUSIC_CIRCLE_SANDBOX,
                            ACT_MUSIC_DND_SANDBOX,
                            ACT_MUSIC_SCORE_SANDBOX,
                            ACT_MUSIC_STAFF_SANDBOX,
                            ACT_MUSIC_AUDIO_SANDBOX,
                            ACT_MUSIC_BETA_PATH
                    });
        }

        // 7. Avatar Suits, Shards, Reward Road & Partner Events
        if (DuolingoSettings.isActive(DuolingoPatchFeature.SHARD_EVENTS_AVATAR_LAB)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "Avatar Suits, Shards & Live Events", "Trang Phục Avatar, Mảnh Ghép & Sự Kiện")));
            addPickerButton(activity, content, p, langMode,
                    "🎁 Open Shards, Suits & Events Lab (7 Screens)",
                    "🎁 Mở Mảnh Ghép, Trang Phục & Sự Kiện Ẩn (7 Mục)",
                    new String[]{
                            "Shard Collections Gallery",
                            "Reward Road Live Event",
                            "Avatar Suits Debug (Partner / World Cup)",
                            "Combo Run Debug",
                            "Gifting Hub Debug",
                            "Hootcamp Debug",
                            "LinkedIn Score Manual Sync"
                    },
                    new String[]{
                            ACT_SHARD_COLLECTIONS,
                            ACT_REWARD_ROAD,
                            ACT_AVATAR_SUITS_DEBUG,
                            ACT_COMBO_RUN_DEBUG,
                            ACT_GIFTING_HUB_DEBUG,
                            ACT_HOOTCAMP_DEBUG,
                            ACT_LINKEDIN_SYNC
                    });
        }

        // 8. Hidden Dynamic Launcher Icon Picker
        if (DuolingoSettings.isActive(DuolingoPatchFeature.CUSTOM_LAUNCHER_ICON_PICKER)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "Hidden Dynamic Launcher Icons (Unhinged / Inactive / Seasonal)", "Chọn Icon Ẩn (Unhinged / Inactive / Seasonal)")));
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🦉 Pick Hidden App Icon (15 Curated Aliases)", "🦉 Chọn Biểu Tượng App Ẩn (15 Mẫu Độc Lạ)"),
                    1, v -> new AlertDialog.Builder(activity)
                            .setTitle(AuroraI18n.localize(langMode, "Select Hidden Duolingo Icon", "Chọn Biểu Tượng Duolingo Ẩn"))
                            .setItems(LAUNCHER_ALIAS_LABELS, (d, idx) -> applyCustomLauncherIcon(activity, LAUNCHER_ALIAS_CLASSES[idx], langMode))
                            .show()));
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🎨 Open Native App Icon Debug Gallery", "🎨 Mở Kho Debug Biểu Tượng Gốc"),
                    1, v -> launchInternalActivity(activity, ACT_APP_ICON_DEBUG, langMode)));
        }

        // 9. Hidden Deep Links & UI/Haptics Diagnostics
        if (DuolingoSettings.isActive(DuolingoPatchFeature.HIDDEN_LAB_HUB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    AuroraI18n.localize(langMode, "Hidden Deep Links & UI Diagnostics", "Liên Kết Ẩn & Chẩn Đoán Giao Diện")));
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🔗 Launch Hidden Duolingo Deep Link", "🔗 Mở Liên Kết Ẩn (Deep Link)"),
                    1, v -> new AlertDialog.Builder(activity)
                            .setTitle(AuroraI18n.localize(langMode, "Select Hidden Deep Link", "Chọn Liên Kết Ẩn"))
                            .setItems(HIDDEN_DEEP_LINKS, (d, idx) -> launchDeepLink(activity, HIDDEN_DEEP_LINKS[idx], langMode))
                            .show()));
            addPickerButton(activity, content, p, langMode,
                    "🛠 Open UI, Rive, Haptics & Disk Diagnostics",
                    "🛠 Mở Công Cụ Test UI, Rive, Rung & Bộ Nhớ",
                    new String[]{
                            "Compose Component Gallery",
                            "Animation Tester",
                            "Rive Animation Testing",
                            "Haptics Player Debug",
                            "Disk Storage Analysis"
                    },
                    new String[]{
                            ACT_COMPOSE_GALLERY,
                            ACT_ANIMATION_TESTER,
                            ACT_RIVE_TESTING,
                            ACT_HAPTICS_PLAYER,
                            ACT_DISK_ANALYSIS
                    });
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "Close Hidden Features Lab", "Đóng Phòng Thí Nghiệm Tính Năng Ẩn"),
                1, v -> dialog.dismiss()));

        dialog.show();
    }

    private static void addPickerButton(
            final Activity activity,
            LinearLayout content,
            AuroraTokens.AuroraPalette p,
            final String langMode,
            String titleEn,
            String titleVi,
            final String[] labels,
            final String[] classNames) {
        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, titleEn, titleVi),
                1, v -> new AlertDialog.Builder(activity)
                        .setTitle(AuroraI18n.localize(langMode, titleEn, titleVi))
                        .setItems(labels, (d, idx) -> launchInternalActivity(activity, classNames[idx], langMode))
                        .show()));
    }
}
