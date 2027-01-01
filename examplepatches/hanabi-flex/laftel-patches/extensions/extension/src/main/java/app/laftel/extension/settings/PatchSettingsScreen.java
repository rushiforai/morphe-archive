package app.laftel.extension.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;

import app.laftel.extension.BuildConfig;
import app.laftel.extension.bundle.RuntimeBundle;
import app.laftel.extension.clipboard.TitleClipboard;
import app.laftel.extension.player.Bookmarks;
import app.laftel.extension.player.AutoBrightness;
import app.laftel.extension.player.PlaybackSpeeds;
import app.laftel.extension.player.BottomButtons;
import app.laftel.extension.player.CommentTimestamps;
import app.laftel.extension.player.FullScreenChat;
import app.laftel.extension.player.MenuButtons;
import app.laftel.extension.player.SeekButtons;
import app.laftel.extension.player.SkipButton;
import app.laftel.extension.moment.MomentTrim;
import app.laftel.extension.player.SpeedBoost;
import app.laftel.extension.player.SubtitleButton;
import app.laftel.extension.player.SwipeControls;
import app.laftel.extension.shared.AppFeatures;
import app.laftel.extension.shared.AppRestart;
import app.laftel.extension.shared.Utils;
import app.laftel.extension.shared.WindowTheme;
import app.laftel.extension.text.TextCopy;

/**
 * Full-screen patch settings screen, drawn over MainActivity as a Dialog so no manifest change
 * is needed. Styled after Laftel's own settings screen (light and dark).
 */
final class PatchSettingsScreen {

    /**
     * Deep link that opens Laftel's own license screen (WebSoftwareLicenseScreen): the Patch settings
     * bundle edit points this existing path at it (TEMPORARY choice, findings §8.2). The license web
     * page works only inside the app's WebView, which sends it the license list; in a browser it
     * redirects to its 404 page (findings §8.1).
     */
    static final String LICENSE_DEEP_LINK = "laftel://inventory/shorts";

    private static final int PURPLE = 0xFF816BFF;

    private static WeakReference<Dialog> showing = new WeakReference<>(null);

    private PatchSettingsScreen() {
    }

    /** Must run on the main thread. */
    static void show(Activity activity) {
        try {
            Dialog current = showing.get();
            if (current != null && current.isShowing()) return;
            if (activity.isFinishing()) return;
            Dialog dialog = new PatchSettingsScreen.Screen(activity, isDarkTheme(activity)).dialog;
            showing = new WeakReference<>(dialog);
            dialog.show();
            Utils.logInfo("Patch settings opened");
        } catch (Throwable ex) {
            Utils.logException("Failed to show patch settings", ex);
        }
    }

    /**
     * Laftel's own theme. It keeps the choice in MMKV, which the extension does not read, but it gives
     * the navigation bar the theme's color, once per theme change and for every screen
     * (useNavigationBarColor in the bundle's Root). The status bar does not tell: its icons are light over
     * the home banner and on the player in the light theme too.
     */
    @SuppressWarnings("deprecation")
    static boolean isDarkTheme(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window != null) {
                // Up to Android 14 the app sets the icon style with the old flags, which this does not report.
                if (Build.VERSION.SDK_INT >= 35) {
                    WindowInsetsController controller = window.getInsetsController();
                    if (controller != null) {
                        return (controller.getSystemBarsAppearance()
                                & WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS) == 0;
                    }
                }
                // The color is gone after a resume (react-native-edge-to-edge makes the bar transparent), and
                // the flag may get lost when a video leaves full screen: whichever is there tells.
                int color = window.getNavigationBarColor();
                if (Color.alpha(color) > 0x80) return !WindowTheme.isBright(color);
                int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) light |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                return (window.getDecorView().getSystemUiVisibility() & light) == 0;
            }
        } catch (Throwable ex) {
            Utils.logException("Theme detection failed", ex);
        }
        int night = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Colors from Laftel's design tokens (3.124.0). */
    private static final class Palette {
        final int background;
        final int page;
        final int divider;
        final int text;
        final int textSecondary;
        final int textTertiary;
        final int ripple;

        Palette(boolean dark) {
            background = dark ? 0xFF121212 : 0xFFFFFFFF;
            page = dark ? 0xFF000000 : 0xFFF5F5F5;
            divider = dark ? 0xFF323232 : 0xFFEEEEEE;
            text = dark ? 0xFFF7F7F7 : 0xFF121212;
            textSecondary = dark ? 0xFFE2E2E2 : 0xFF505050;
            textTertiary = dark ? 0xFFABABAB : 0xFF8A8A8A;
            ripple = dark ? 0x33FFFFFF : 0x1A000000;
        }
    }

    private static final class Screen {
        final Activity activity;
        final boolean dark;
        final Palette palette;
        final Dialog dialog;
        final Typeface regular;
        final Typeface bold;
        final Map<String, Boolean> initialValues = new LinkedHashMap<>();
        /** Re-run after any change, so rows that depend on other settings stay current. */
        final List<Runnable> refreshers = new ArrayList<>();
        List<String> initialTabOrder;
        List<Integer> initialSpeeds;
        Integer initialBoost;
        LinearLayout tabOrderRows;
        View content;
        boolean closing;

        Screen(Activity activity, boolean dark) {
            this.activity = activity;
            this.dark = dark;
            this.palette = new Palette(dark);
            this.regular = font(activity, "pretendard_regular", Typeface.NORMAL);
            this.bold = font(activity, "pretendard_bold", Typeface.BOLD);

            dialog = new Dialog(activity, dark
                    ? android.R.style.Theme_Material_NoActionBar
                    : android.R.style.Theme_Material_Light_NoActionBar) {
                @Override
                public void onBackPressed() {
                    requestClose();
                }
            };
            dialog.setCancelable(true);
            dialog.setContentView(buildContent());
            setUpWindow(dialog.getWindow());
            dialog.setOnShowListener(d -> animateIn());
        }

        // ---- window ----

        @SuppressWarnings("deprecation")
        private void setUpWindow(Window window) {
            if (window == null) return;
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(palette.background));
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(dark ? 0 : mask, mask);
                }
            } else {
                int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
                if (!dark) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                window.getDecorView().setSystemUiVisibility(flags);
            }
        }

        private void animateIn() {
            if (content == null) return;
            content.setAlpha(0f);
            content.setTranslationX(dp(32));
            content.animate().alpha(1f).translationX(0f).setDuration(180).start();
        }

        private void dismissAnimated() {
            if (content == null) {
                dismissQuietly();
                return;
            }
            content.animate().alpha(0f).translationX(dp(32)).setDuration(150)
                    .withEndAction(this::dismissQuietly).start();
        }

        private void dismissQuietly() {
            boolean openLicenses = openLicensesOnClose;
            openLicensesOnClose = false;
            try {
                if (dialog.isShowing()) dialog.dismiss();
            } catch (Throwable ex) {
                Utils.logException("Failed to close patch settings", ex);
                return; // Still open: do not navigate behind it.
            }
            if (openLicenses && !activity.isFinishing() && !activity.isDestroyed()) {
                openUrl(LICENSE_DEEP_LINK);
            }
        }

        /** Set by the license row: open the app's license screen once this screen has closed. */
        private boolean openLicensesOnClose;

        /**
         * Closes this screen (asking about a restart first if settings changed) and then opens the
         * app's license screen through its deep link, inside the app (MainActivity is singleTask, so
         * RN receives it as a Linking "url" event).
         */
        private void openLicenses() {
            // Already closing (back pressed, animation running): keep that close as it is.
            if (closing) return;
            openLicensesOnClose = true;
            requestClose();
        }

        // ---- close / restart ----

        void requestClose() {
            if (closing) return;
            try {
                if (!hasChanges()) {
                    closing = true;
                    dismissAnimated();
                    return;
                }
                showRestartPrompt();
            } catch (Throwable ex) {
                Utils.logException("Close patch settings failure", ex);
                dismissQuietly();
            }
        }

        private boolean hasChanges() {
            for (Map.Entry<String, Boolean> entry : initialValues.entrySet()) {
                if (PatchSettings.isEnabled(entry.getKey()) != entry.getValue()) return true;
            }
            if (initialTabOrder != null && !initialTabOrder.equals(TabOrder.get())) return true;
            if (initialSpeeds != null && !initialSpeeds.equals(PlaybackSpeeds.getEffectiveList())) return true;
            if (initialBoost != null && initialBoost != SpeedBoost.get()) return true;
            return hasPendingSpeedSettings();
        }

        /**
         * Speed settings saved but not running yet (restart postponed earlier). Not while the patched
         * bundle failed, which would ask on every close.
         */
        private boolean hasPendingSpeedSettings() {
            if (RuntimeBundle.isGuardTripped() || RuntimeBundle.getLastError() != null) return false;
            if (initialSpeeds != null
                    && !PlaybackSpeeds.getEffectiveList().equals(PlaybackSpeeds.getActiveList())) {
                return true;
            }
            return initialBoost != null && SpeedBoost.get() != SpeedBoost.getActiveValue();
        }

        private void refreshAll() {
            for (Runnable refresher : refreshers) {
                try {
                    refresher.run();
                } catch (Throwable ex) {
                    Utils.logException("Patch settings refresh failure", ex);
                }
            }
        }

        private void showRestartPrompt() {
            AlertDialog prompt = new AlertDialog.Builder(activity, dark
                    ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                    : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                    .setTitle("앱을 다시 시작할까요?")
                    .setMessage("변경한 패치 설정은 앱을 다시 시작해야 적용됩니다.\n"
                            + "진행 중인 다운로드가 있으면 멈춥니다.")
                    .setPositiveButton("지금 재시작", (d, which) -> {
                        closing = true;
                        openLicensesOnClose = false; // The app restarts (or the screen just closes).
                        RuntimeBundle.resetCrashGuard();
                        if (!AppRestart.restart(activity)) {
                            // Could not restart: close the screen; settings apply on the next start.
                            dismissAnimated();
                        }
                    })
                    .setNegativeButton("나중에", (d, which) -> {
                        closing = true;
                        Utils.logInfo("Patch settings changed, restart postponed");
                        dismissAnimated();
                    })
                    .create();
            // Backing out of the prompt keeps this screen open: forget a pending license request.
            prompt.setOnCancelListener(d -> openLicensesOnClose = false);
            prompt.setOnShowListener(d -> {
                prompt.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(PURPLE);
                prompt.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(palette.textTertiary);
            });
            prompt.show();
        }

        // ---- content ----

        private View buildContent() {
            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(palette.background);
            root.setOnApplyWindowInsetsListener(this::applyInsets);

            root.addView(buildHeader(), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
            root.addView(divider(), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.5f))));

            ScrollView scroll = new ScrollView(activity);
            scroll.setFillViewport(true);
            scroll.setBackgroundColor(palette.page);
            scroll.setClipToPadding(false);
            scroll.setTag("scroll");

            LinearLayout list = new LinearLayout(activity);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(0, dp(8), 0, dp(24));
            buildSections(list);
            scroll.addView(list, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            root.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            content = root;
            return root;
        }

        @SuppressWarnings("deprecation")
        private WindowInsets applyInsets(View view, WindowInsets insets) {
            int left = insets.getSystemWindowInsetLeft();
            int top = insets.getSystemWindowInsetTop();
            int right = insets.getSystemWindowInsetRight();
            int bottom = insets.getSystemWindowInsetBottom();
            view.setPadding(left, top, right, 0);
            View scroll = view.findViewWithTag("scroll");
            if (scroll != null) scroll.setPadding(0, 0, 0, bottom);
            return insets;
        }

        private View buildHeader() {
            FrameLayout header = new FrameLayout(activity);
            header.setBackgroundColor(palette.background);

            TextView title = text("패치 설정", 17, palette.text, bold);
            title.setGravity(Gravity.CENTER);
            header.addView(title, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

            BackChevron back = new BackChevron(activity, palette.text);
            back.setContentDescription("뒤로");
            back.setBackground(ripple(true));
            back.setOnClickListener(v -> requestClose());
            FrameLayout.LayoutParams backParams = new FrameLayout.LayoutParams(dp(48), dp(48),
                    Gravity.START | Gravity.CENTER_VERTICAL);
            backParams.leftMargin = dp(4);
            header.addView(back, backParams);
            return header;
        }

        private void buildSections(LinearLayout list) {
            // Features that can be switched on and off.
            Set<String> groups = RuntimeBundle.getAvailableGroups();
            List<String> active = RuntimeBundle.getActiveGroups();
            LinearLayout features = section(list, "기능");
            int shown = 0;
            for (String key : groups) {
                PatchSettings.Toggle toggle = PatchSettings.findToggle(key);
                if (toggle == null) continue;
                features.addView(toggleRow(toggle, active.contains(key)));
                shown++;
            }
            if (shown == 0) {
                features.addView(note("이 앱에 적용된 패치에는 켜고 끌 수 있는 기능이 없습니다."));
            }
            if (RuntimeBundle.isGuardTripped()) {
                features.addView(note("패치된 화면으로 시작하는 데 여러 번 실패해서 이번에는 원래 화면으로 실행했습니다. "
                        + "앱을 다시 시작하면 다시 시도합니다."));
            } else if (RuntimeBundle.getLastError() != null) {
                features.addView(note("패치된 화면을 준비하지 못해 원래 화면으로 실행 중입니다."));
            }

            // Bottom tab order.
            if (groups.contains(TabOrder.GROUP)) {
                buildTabOrderSection(section(list, "하단 탭 순서"), groups);
            }

            // Playback speed.
            boolean hasSpeeds = groups.contains(PlaybackSpeeds.GROUP);
            boolean hasBoost = groups.contains(SpeedBoost.GROUP);
            if (hasSpeeds || hasBoost) {
                buildSpeedSection(section(list, "재생 속도"), hasSpeeds, hasBoost);
            }

            // Buttons on the video player. They apply right away, without a restart.
            if (SeekButtons.isAvailable() || SpeedBoost.isAvailable() || MenuButtons.isAvailable()
                    || SubtitleButton.isAvailable() || BottomButtons.isAvailable() || SkipButton.isAvailable()) {
                LinearLayout player = section(list, "플레이어 버튼");
                if (SeekButtons.isAvailable()) {
                    player.addView(instantSwitchRow("초·프레임 이동 버튼",
                            "가로 전체 화면에서 컨트롤이 보일 때 왼쪽 아래에 1초(s), 1프레임(f) 앞뒤로 이동하는 버튼을 둡니다. "
                                    + "1프레임은 24fps 기준(약 42ms)입니다. 길게 누르면 계속 이동합니다.",
                            SeekButtons.isOn(), SeekButtons::setOn));
                    player.addView(instantSwitchRow("세로 화면 초·프레임 이동 버튼",
                            "세로 플레이어 화면에서 에피소드 목록 아래 빈 공간에 같은 버튼을 둡니다. "
                                    + "화면을 스크롤하면 따라 움직이고, 댓글 창이나 메뉴가 열려 있거나 "
                                    + "목록 아래가 비어 있지 않으면 숨깁니다.",
                            SeekButtons.isPortraitOn(), SeekButtons::setPortraitOn));
                    player.addView(readoutRow());
                }
                if (SpeedBoost.isAvailable()) {
                    player.addView(instantSwitchRow("길게 눌러 배속 스위치",
                            "가로 전체 화면에서 컨트롤이 보일 때 오른쪽 아래에 '길게 눌러 배속' 켜기·끄기 스위치를 둡니다. "
                                    + "누르면 바로 다음 길게 누르기부터 적용됩니다. 자리가 모자라면 이 스위치부터 숨깁니다. "
                                    + "위의 '길게 눌러 빨리 재생'이 끄기이면 나타나지 않습니다. "
                                    + "패치한 번들을 쓰지 못한 실행에서는 버튼이 나타나지 않고, 길게 누르기는 라프텔 기본 동작(2배)을 따릅니다.",
                            SpeedBoost.isPlayerButtonOn(), SpeedBoost::setPlayerButtonOn));
                }
                if (MenuButtons.isAvailable()) {
                    player.addView(instantSwitchRow("화질 버튼",
                            "가로 전체 화면에서 컨트롤이 보일 때 오른쪽 아래에 현재 화질을 보여 주는 버튼을 둡니다. "
                                    + "누르면 라프텔의 화질 설정 목록이 열립니다. "
                                    + "실시간 방송에서도 나타나며, 이때는 현재 화질 없이 '화질'로만 표시합니다. "
                                    + "다운로드한 에피소드는 화질이 고정되어 있어 버튼을 숨깁니다.",
                            MenuButtons.isQualityOn(), MenuButtons::setQualityOn));
                    player.addView(instantSwitchRow("재생 속도 버튼",
                            "가로 전체 화면에서 컨트롤이 보일 때 오른쪽 아래에 현재 재생 속도를 보여 주는 버튼을 둡니다. "
                                    + "누르면 라프텔의 재생 속도 목록이 열리고, 길게 누르면 1배속(x 1.0)으로 돌아갑니다. "
                                    + "두 버튼 모두 라프텔의 메뉴를 대신 눌러 주는 방식이라 메뉴가 잠깐 보일 수 있습니다.",
                            MenuButtons.isSpeedOn(), MenuButtons::setSpeedOn));
                }
                if (SubtitleButton.isAvailable()) {
                    player.addView(instantSwitchRow("자막 버튼",
                            "가로 전체 화면에서 컨트롤이 보일 때 오른쪽 위 아이콘(잠금, 전송 버튼이 있으면 전송) 왼쪽에 자막 스위치를 둡니다. "
                                    + "자막이 있는 에피소드에서만 보입니다. 누르면 라프텔의 자막 목록에서 '끄기' 또는 "
                                    + "직전에 켜져 있던 자막을 골라 줍니다(라프텔 설정이라 다른 에피소드에도 적용됩니다). "
                                    + "라프텔의 메뉴를 대신 눌러 주는 방식이라 메뉴가 잠깐 보일 수 있습니다.",
                            SubtitleButton.isOn(), SubtitleButton::setOn));
                }
                if (BottomButtons.isAvailable()) {
                    player.addView(note("가로 전체 화면 컨트롤 아래쪽의 라프텔 버튼을 아이콘만 보이게 하거나 숨깁니다. "
                            + "버튼 자리는 그대로라 숨긴 버튼 자리는 비어 있고, 아이콘만 보이는 버튼은 아이콘 주변을 눌러도 동작합니다."));
                    player.addView(bottomButtonRow(BottomButtons.EPISODE));
                    player.addView(bottomButtonRow(BottomButtons.NEXT));
                    if (AppFeatures.hasMoments()) player.addView(bottomButtonRow(BottomButtons.MOMENT));
                }
                if (SkipButton.isAvailable()) {
                    player.addView(note("오프닝·엔딩 구간에서 플레이어 오른쪽 아래에 나타나는 '오프닝 스킵', '엔딩 스킵' 버튼을 "
                            + "작게 만들거나 숨깁니다. 세로 화면과 가로 전체 화면에 모두 적용됩니다. "
                            + "작게 하면 누를 수 있는 부분(글자)도 함께 작아집니다. "
                            + "라프텔 메뉴의 '오프닝/엔딩 자동스킵'은 그대로 동작합니다."));
                    player.addView(skipButtonRow());
                }
            }

            // Brightness and volume of the full screen player.
            if (SwipeControls.isAvailable() || AutoBrightness.isAvailable()) {
                buildLevelSection(section(list, "밝기·볼륨"));
            }

            // Premiere chat over the full screen player.
            if (FullScreenChat.isAvailable()) {
                LinearLayout chat = section(list, "전체 화면 채팅");
                chat.addView(note("아직 충분히 테스트되지 않은 실험적 기능입니다. 같이보기 상영 중에만 동작하며, "
                        + "표시가 어긋나거나 일부 기능이 동작하지 않을 수 있습니다."));
                chat.addView(instantSwitchRow("채팅 표시",
                        "같이보기를 가로 전체 화면으로 볼 때 영상 위에 채팅과 입력란을 보여 줍니다. "
                                + "끄거나 채팅의 ✕를 누르면 둥근 채팅 버튼만 남고, 그 버튼을 누르면 다시 나타납니다.",
                        FullScreenChat.isShown(), FullScreenChat::setShown));
                chat.addView(modeRow("글자 크기", FullScreenChat.FONT_SIZES, FullScreenChat::getFontSize,
                        FullScreenChat::describeFontSize, FullScreenChat::setFontSize, "Full screen chat font"));
                chat.addView(note("채팅 위쪽 막대(• • •)를 끌면 채팅을 옮기고, 막대 오른쪽 끝의 ◢를 끌면 "
                        + "폭과 높이를 바꿉니다. 화살표를 누르면 채팅 목록을 접어 입력란만 남깁니다. "
                        + "둥근 채팅 버튼도 끌어서 옮길 수 있습니다. 위치와 크기는 저장됩니다. "
                        + "화면 위·아래의 컨트롤 줄(닫기, 메뉴, 전체 화면 나가기 버튼)은 가리지 않도록 그 사이에서만 움직입니다. "
                        + "채팅을 입력하는 동안이나 화면이 아주 낮을 때(화면 분할)에는 자리를 만들기 위해 위쪽 줄을 가릴 수 있습니다."));
                chat.addView(linkRow("위치와 크기 초기화", () -> {
                    boolean saved = false;
                    try {
                        saved = FullScreenChat.resetLayout();
                        Utils.logInfo("Full screen chat layout reset" + (saved ? "" : " (not saved)"));
                    } catch (Throwable ex) {
                        Utils.logException("Failed to reset full screen chat layout", ex);
                    }
                    if (saved) {
                        Toast.makeText(activity, "채팅 위치와 크기를 처음대로 돌렸습니다.", Toast.LENGTH_SHORT).show();
                    } else {
                        showSaveFailed();
                    }
                }));
            }

            // Playback bookmarks.
            if (Bookmarks.isAvailable()) {
                buildBookmarkSection(section(list, "재생 위치 북마크"));
            }

            // Times in comments.
            if (CommentTimestamps.isAvailable()) {
                LinearLayout comment = section(list, "댓글에 시간 넣기");
                comment.addView(instantSwitchRow("댓글 시간 도구",
                        "플레이어 화면에서 댓글이나 답글을 입력하는 동안 작은 도구 창을 띄웁니다. "
                                + "'현재' 버튼을 누르면 지금 재생 시점이 댓글에 '12:34'처럼 들어갑니다. "
                                + (Bookmarks.isAvailable() ? "아래의 북마크를 누르면 그 시간이 들어갑니다. " : "")
                                + "1초(s)·1프레임(f) 이동 버튼으로 장면을 맞출 수 있습니다. "
                                + "위쪽 막대(• • •)를 끌면 원하는 곳으로 옮깁니다."
                                + (TitleClipboard.isAvailable()
                                ? " 작품명 클립보드가 켜져 있으면 따로 띄우지 않고 그 창 안에 함께 표시합니다." : ""),
                        CommentTimestamps.isOn(), CommentTimestamps::setOn));
                comment.addView(linkRow("위치 초기화", () -> {
                    boolean saved = false;
                    try {
                        saved = CommentTimestamps.resetPlace();
                        Utils.logInfo("Comment timestamps place reset" + (saved ? "" : " (not saved)"));
                    } catch (Throwable ex) {
                        Utils.logException("Failed to reset the comment timestamps place", ex);
                    }
                    if (saved) {
                        Toast.makeText(activity, "도구 창 위치를 처음대로 돌렸습니다.", Toast.LENGTH_SHORT).show();
                    } else {
                        showSaveFailed();
                    }
                }));
            }

            // Titles for comments.
            if (TitleClipboard.isAvailable()) {
                LinearLayout clipboard = section(list, "작품명 클립보드");
                clipboard.addView(instantSwitchRow("작품명 클립보드",
                        "작품 상세 화면의 공유 버튼 왼쪽 버튼으로 작품명을 추가하거나 삭제합니다. "
                                + "플레이어 화면의 댓글, 신작톡 글과 댓글을 입력하는 동안 추가한 작품명이 작은 창에 표시되고, "
                                + "누르면 입력란에 들어갑니다. 위쪽 막대(• • •)를 끌면 창을 옮기고, "
                                + "오른쪽 아래 모서리를 끌면 크기를 바꿉니다. "
                                + "✕를 누르면 둥근 버튼만 남고, 그 버튼을 누르면 다시 나타납니다. "
                                + (CommentTimestamps.isAvailable()
                                ? "댓글 시간 도구와 함께 표시될 때는 화살표를 눌러 작품명 목록만 접을 수 있습니다. " : "")
                                + "휴대전화의 클립보드(복사·붙여넣기)와는 별개입니다.",
                        TitleClipboard.isOn(), TitleClipboard::setOn));
                clipboard.addView(instantSwitchRow("시청 기록·보고싶다·다 본 작품 표시",
                        "보관함에서 열어 본 목록의 작품명을 이 기기에 저장해 두고 창에서 고를 수 있게 합니다. "
                                + "패치가 목록을 따로 불러오지는 않으므로 보관함에서 본 만큼만 표시됩니다. "
                                + "끄면 저장한 목록을 지웁니다.",
                        TitleClipboard.isListsOn(), TitleClipboard::setListsOn));
                clipboard.addView(countRow("추가한 작품", () -> {
                    int count = TitleClipboard.count();
                    return count == 0 ? "없음" : count + "개";
                }));
                clipboard.addView(linkRow("가져오기 / 내보내기", () -> showBackup(TitleClipboard.BACKUP)));
                clipboard.addView(note("직접 추가한 작품명만 JSON으로 복사하거나 파일로 내보냅니다. "
                        + "붙여넣거나 파일에서 가져온 뒤 저장하면 그 내용으로 바뀝니다. "
                        + "시청 기록·보고싶다·다 본 작품은 들어가지 않습니다."));
                clipboard.addView(linkRow("창 위치·크기 초기화", () -> {
                    boolean saved = false;
                    try {
                        saved = TitleClipboard.resetWindow();
                        Utils.logInfo("Title clipboard window reset" + (saved ? "" : " (not saved)"));
                    } catch (Throwable ex) {
                        Utils.logException("Failed to reset the title clipboard window", ex);
                    }
                    if (saved) {
                        Toast.makeText(activity, "창 위치와 크기를 처음대로 돌렸습니다.", Toast.LENGTH_SHORT).show();
                    } else {
                        showSaveFailed();
                    }
                }));
            }

            // Moment editor buttons.
            if (MomentTrim.isAvailable()) {
                LinearLayout moment = section(list, "모먼트 만들기");
                moment.addView(instantSwitchRow("구간 1초 이동 버튼 (실험적)",
                        "모먼트 만들기 화면의 구간 막대 아래에 시작·끝을 1초씩 옮기는 버튼과 "
                                + "'가장자리 자동 스크롤' 스위치, '끝 이동 후 재생' 스위치와 초 조절 버튼을 둡니다. "
                                + "끝 버튼을 누르면 미리보기가 새 끝 지점 몇 초 전(1~5초, 기본 5초)부터 재생되어 끝을 바로 확인할 수 있습니다. "
                                + "라프텔의 손잡이를 대신 끌어 주는 방식이라 "
                                + "가끔 빗나가거나 화면 구성이 바뀌면 동작하지 않을 수 있습니다. "
                                + "저장되는 구간은 라프텔이 초 단위로 반올림하므로 프레임 단위 이동은 없습니다. "
                                + "자동 스크롤 스위치는 앱을 다시 시작하면 켜짐으로 돌아가고, "
                                + "끝 이동 후 재생 스위치와 초는 저장됩니다.",
                        MomentTrim.isOn(), MomentTrim::setOn));
            }

            // Long press on texts.
            if (TextCopy.isAvailable()) {
                LinearLayout copy = section(list, "텍스트 보기·복사");
                copy.addView(instantSwitchRow("길게 눌러 전체 보기·복사",
                        "글자를 길게 누르면 잘린 부분까지 전체 내용을 창에 보여 줍니다. 창에서 일부를 골라 복사하거나 "
                                + "'전체 복사'로 한 번에 복사합니다. 플레이어 화면 위에서는 동작하지 않습니다.",
                        TextCopy.isOn(), TextCopy::setOn));
                copy.addView(copyScopeRow());
                copy.addView(copyItemsRow());
            }

            // Popups at the app's start.
            if (StartupNotices.isAvailable()) {
                LinearLayout notices = section(list, "알림");
                notices.addView(instantSwitchRow("신규 업데이트 알림",
                        "새 정식 버전의 패치가 나오면 앱을 시작할 때 바뀐 점을 창으로 알려 줍니다. "
                                + "사전 릴리스(dev)는 알리지 않습니다.",
                        StartupNotices.isUpdatesOn(), StartupNotices::setUpdatesOn));
                notices.addView(instantSwitchRow("공지",
                        "패치 제작자가 올린 공지가 있으면 앱을 시작할 때 창으로 보여 줍니다.",
                        StartupNotices.isAnnouncementsOn(), StartupNotices::setAnnouncementsOn));
                notices.addView(note("앱을 시작할 때 GitHub의 패치 저장소에서 파일을 읽어 확인합니다. "
                        + "계정이나 시청 정보는 보내지 않습니다. 둘 다 끄면 접속하지 않습니다."));
            }

            // Patch information.
            LinearLayout info = section(list, "패치 정보");
            info.addView(valueRow("패치 버전", BuildConfig.PATCHES_VERSION));
            info.addView(valueRow("라프텔 버전", appVersion()));
            List<String> applied = PatchSettings.getAppliedPatchList();
            info.addView(valueRow("적용된 패치", applied.isEmpty() ? "없음" : applied.size() + "개"));
            for (String name : applied) {
                info.addView(listItem(name));
            }

            // Links.
            LinearLayout about = section(list, "정보");
            about.addView(linkRow("오픈소스 라이센스", this::openLicenses));

            TextView footer = text("라프텔에서 제공하지 않는 비공식 패치입니다. 앱에 문제가 생기면 "
                    + "패치하지 않은 앱에서도 같은 문제가 있는지 확인해 주세요.", 12, palette.textTertiary, regular);
            footer.setPadding(dp(16), dp(16), dp(16), 0);
            footer.setLineSpacing(0, 1.3f);
            list.addView(footer);
        }

        private void buildLevelSection(LinearLayout body) {
            if (AutoBrightness.isAvailable()) {
                body.addView(instantSwitchRow("자동 밝기 스위치",
                        "가로 전체 화면에서 컨트롤이 보일 때 오른쪽 위에 자동 밝기를 켜고 끄는 스위치(A가 들어간 해 모양)를 둡니다. "
                                + "에피소드 제목이 길어 자리가 모자라면 오른쪽 위 스위치들을 제목 아래 줄에 둡니다. "
                                + "실시간 방송과 같이보기에서도 나타납니다.",
                        AutoBrightness.isButtonOn(), AutoBrightness::setButtonOn));
                body.addView(instantSwitchRow("전체 화면 자동 밝기",
                        "플레이어의 스위치와 같은 설정입니다. 켜면 기기의 화면 밝기를 그대로 따르고, 끄면 끌 때의 밝기로 유지합니다"
                                + (SwipeControls.isAvailable() ? "(밝기 제스처로 바꾼 값도 유지합니다). " : ". ")
                                + "가로 전체 화면에만 적용되고, 기기의 자동 밝기 설정은 바꾸지 않습니다.",
                        AutoBrightness.isAuto(), AutoBrightness::setAuto));
            }
            if (!SwipeControls.isAvailable()) return;
            body.addView(note("가로 전체 화면의 왼쪽이나 오른쪽을 위아래로 쓸어 밝기와 볼륨을 조절합니다. "
                    + "화면이 잠겨 있거나 메뉴·에피소드 목록이 열려 있을 때는 동작하지 않습니다. "
                    + "제스처 영역에서는 라프텔의 '아래로 쓸어 전체 화면 나가기'가 동작하지 않으니 화면 가운데에서 쓸어 주세요. "
                    + (AutoBrightness.isAvailable() ? "밝기를 조절하면 전체 화면 자동 밝기가 꺼집니다."
                    : "바꾼 밝기는 전체 화면을 나가면 원래대로 돌아갑니다.")));
            body.addView(modeRow("왼쪽 제스처", SwipeControls.LEFT_CONTROLS, SwipeControls::getLeft,
                    SwipeControls::describeControl, SwipeControls::setLeft, "Swipe left"));
            body.addView(modeRow("오른쪽 제스처", SwipeControls.RIGHT_CONTROLS, SwipeControls::getRight,
                    SwipeControls::describeControl, SwipeControls::setRight, "Swipe right"));
            body.addView(modeRow("제스처 영역 너비 (한쪽)", SwipeControls.WIDTHS, SwipeControls::getWidth,
                    SwipeControls::describePercent, SwipeControls::setWidth, "Swipe width"));
            body.addView(modeRow("위아래 제외 영역 (각각)", SwipeControls.MARGINS, SwipeControls::getMargin,
                    SwipeControls::describePercent, SwipeControls::setMargin, "Swipe margin"));
            body.addView(modeRow("최소 움직임", SwipeControls.DISTANCES, SwipeControls::getDistance,
                    SwipeControls::describeDistance, SwipeControls::setDistance, "Swipe distance"));
            body.addView(modeRow("감도", SwipeControls.SENSITIVITIES, SwipeControls::getSensitivity,
                    SwipeControls::describePercent, SwipeControls::setSensitivity, "Swipe sensitivity"));
            body.addView(note("영역은 플레이어 크기에 대한 비율입니다. 너비를 50%로 하면 가운데가 남지 않습니다. "
                    + "최소 움직임은 손가락이 이만큼 움직인 뒤부터 값이 바뀌는 거리입니다. "
                    + "감도 100%에서는 화면 높이의 4분의 3을 쓸면 0%에서 100%까지 바뀝니다. "
                    + "볼륨은 기기의 단계(보통 15단계)에 맞춰 바뀌므로 1%마다 소리가 달라지지는 않습니다."));
            body.addView(instantSwitchRow("진동 피드백",
                    "값이 바뀔 때 짧게 진동합니다. 빠르게 쓸면 일부 진동은 합쳐집니다.",
                    SwipeControls.isHapticOn(), SwipeControls::setHapticOn));
            body.addView(modeRow("진동 단위", SwipeControls.HAPTIC_STEPS, SwipeControls::getHapticStep,
                    SwipeControls::describePercent, SwipeControls::setHapticStep, "Swipe haptic step"));
            body.addView(instantSwitchRow("조절 중 값 표시",
                    "조절하는 동안 화면 위쪽에 현재 값을 슬라이더와 숫자로 보여 줍니다.",
                    SwipeControls.isOverlayOn(), SwipeControls::setOverlayOn));
            body.addView(modeRow("값 표시가 사라지는 시간", SwipeControls.HIDE_DELAYS, SwipeControls::getHideDelay,
                    SwipeControls::describeDelay, SwipeControls::setHideDelay, "Swipe hide delay"));
        }

        /** Keeps the import sink while the popup is open (JsonBackup holds it weakly). */
        JsonBackup.TextSink backupSink;

        private void buildBookmarkSection(LinearLayout body) {
            body.addView(instantSwitchRow("북마크 버튼",
                    "플레이어 위에 북마크 버튼을 띄웁니다. 짧게 누르면 지금 재생 위치(초 단위)를 북마크하고, "
                            + "길게 누르면 마지막으로 추가한 북마크를 지웁니다. 끌어서 플레이어 안 원하는 곳으로 옮길 수 있습니다. "
                            + "가로 전체 화면 위쪽(자막 버튼 왼쪽)과 세로 화면 북마크 목록의 '북마크' 스위치로도 켜고 끕니다.",
                    Bookmarks.isButtonOn(), Bookmarks::setButtonOn));
            body.addView(modeRow("버튼이 투명해지는 시간", Bookmarks.IDLE_DELAYS, Bookmarks::getIdleDelay,
                    Bookmarks::describeIdleDelay, Bookmarks::setIdleDelay, "Bookmark idle delay"));
            body.addView(modeRow("버튼 투명도", Bookmarks.IDLE_TRANSPARENCIES, Bookmarks::getIdleTransparency,
                    Bookmarks::describeIdleTransparency, Bookmarks::setIdleTransparency, "Bookmark idle transparency"));
            body.addView(note("OLED 화면의 번인을 줄이기 위해 이 시간 동안 입력이 없으면 북마크 버튼이 투명해집니다. "
                    + "화면 어디든 누르면 바로 다시 불투명해집니다. 투명도가 높을수록 흐리게 보입니다. "
                    + "100%로 하면 버튼이 보이지 않고, 그때 버튼 자리를 누르면 북마크를 추가하지 않고 그 아래의 라프텔 화면이 눌리며, 버튼은 다시 나타납니다. "
                    + "'사용 안 함'으로 하면 항상 불투명합니다."));
            body.addView(instantSwitchRow("세로 화면 북마크 목록",
                    "세로 플레이어 화면의 에피소드 목록 아래에 이 에피소드의 북마크를 보여 줍니다. "
                            + (AppFeatures.hasMoments()
                            ? "누르면 그 위치로 이동하고, 길게 누르면 이동한 뒤 모먼트 만들기를 엽니다"
                            + "(모먼트를 만들 수 없는 에피소드에서는 아무것도 하지 않습니다). "
                            : "누르면 그 위치로 이동합니다. ") + "✕를 누르면 지웁니다.",
                    Bookmarks.isPortraitListOn(), Bookmarks::setPortraitListOn));
            if (AppFeatures.hasMoments()) {
                body.addView(instantSwitchRow("모먼트 만들기 화면에 표시",
                        "모먼트 만들기 화면의 구간 막대 아래에 이 에피소드의 북마크 시간을 보여 줍니다(보기 전용).",
                        Bookmarks.isMomentOn(), Bookmarks::setMomentOn));
            }

            body.addView(countRow("저장된 북마크", () -> {
                int[] counts = Bookmarks.counts();
                return counts[1] == 0 ? "없음" : "에피소드 " + counts[0] + "개 · 북마크 " + counts[1] + "개";
            }));
            body.addView(linkRow("가져오기 / 내보내기", () -> showBackup(Bookmarks.BACKUP)));
            body.addView(note("북마크는 에피소드마다 따로 저장됩니다. '가져오기 / 내보내기'에서 JSON을 복사하거나 "
                    + "파일로 내보내고, 붙여넣거나 파일에서 가져온 뒤 저장하면 그 내용으로 바뀝니다. "
                    + "앱을 지우거나 데이터를 삭제하면 북마크도 지워지니 미리 백업해 두세요."));
        }

        /** A row with what is saved now, kept up to date. */
        private View countRow(String label, java.util.function.Supplier<String> count) {
            TextView countView = text("", 15, palette.textTertiary, regular);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setMinimumHeight(dp(52));
            row.addView(text(label, 16, palette.text, regular),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(countView);
            Runnable showCount = () -> countView.setText(count.get());
            showCount.run();
            refreshers.add(showCount);
            return row;
        }

        /**
         * The import/export popup: the backup JSON in an editable box, and 파일로 내보내기,
         * 파일에서 가져오기 (fills the box), 복사하기, 취소, 저장 (replaces what is saved with
         * the box's text).
         */
        private void showBackup(JsonBackup.Source source) {
            Dialog popup = new Dialog(activity, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
            int panelColor = dark ? 0xFF1E1E1E : 0xFFFFFFFF;
            int boxColor = dark ? 0xFF2A2A2A : 0xFFF2F2F2;
            int buttonColor = dark ? 0xFF2E2E2E : 0xFFEDEDED;

            LinearLayout panel = new LinearLayout(activity);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setPadding(dp(20), dp(24), dp(20), dp(20));
            panel.setBackground(rounded(panelColor, dp(24)));

            TextView title = text("가져오기 / 내보내기", 20, palette.text, bold);
            title.setGravity(Gravity.CENTER);
            panel.addView(title, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            String original = source.toJson();
            EditText box = new EditText(activity);
            box.setText(original);
            box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            box.setTextColor(palette.text);
            box.setTypeface(regular);
            box.setGravity(Gravity.TOP | Gravity.START);
            box.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            box.setHorizontallyScrolling(false);
            box.setVerticalScrollBarEnabled(true);
            box.setPadding(dp(16), dp(16), dp(16), dp(16));
            box.setBackground(rounded(boxColor, dp(16)));
            int boxHeight = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.5f);
            LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, boxHeight);
            boxParams.topMargin = dp(20);
            panel.addView(box, boxParams);

            LinearLayout files = new LinearLayout(activity);
            files.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);

            files.addView(popupButton("파일로 내보내기", buttonColor, palette.text, () -> {
                String json = box.getText().toString();
                try {
                    source.validate(json);
                } catch (org.json.JSONException ex) {
                    JsonBackup.notABackup(activity, source, ex);
                    return;
                }
                JsonBackup.exportFile(activity, source, json);
            }), popupWeight(1f, 0));
            backupSink = box::setText;
            files.addView(popupButton("파일에서 가져오기", buttonColor, palette.text,
                    () -> JsonBackup.importFile(activity, source, backupSink)), popupWeight(1f, dp(12)));

            actions.addView(popupButton("복사하기", buttonColor, palette.text,
                    () -> JsonBackup.copyToClipboard(activity, source, box.getText().toString())), popupWeight(1.3f, 0));
            actions.addView(popupButton("취소", buttonColor, palette.text, popup::dismiss), popupWeight(1f, dp(12)));
            actions.addView(popupButton("저장", dark ? 0xFFFFFFFF : 0xFF121212, dark ? 0xFF121212 : 0xFFFFFFFF, () -> {
                String json = box.getText().toString();
                if (json.equals(original)) {
                    popup.dismiss();
                    return;
                }
                try {
                    String message = source.replace(json);
                    if (message == null) {
                        showSaveFailed();
                        return;
                    }
                    Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
                    refreshAll();
                    popup.dismiss();
                } catch (org.json.JSONException ex) {
                    JsonBackup.notABackup(activity, source, ex);
                }
            }), popupWeight(1f, dp(12)));

            LinearLayout.LayoutParams filesParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            filesParams.topMargin = dp(20);
            panel.addView(files, filesParams);
            LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            actionsParams.topMargin = dp(12);
            panel.addView(actions, actionsParams);

            popup.setContentView(panel);
            JsonBackup.TextSink popupSink = backupSink;
            popup.setOnDismissListener(d -> {
                JsonBackup.clearSink(popupSink);
                if (backupSink == popupSink) backupSink = null;
            });
            Window window = popup.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels - dp(32), dp(480));
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
            popup.show();
            Utils.logDebug("Backup: popup shown for " + source.fileName());
        }

        private TextView popupButton(String label, int background, int color, Runnable action) {
            TextView button = text(label, 16, color, regular);
            button.setGravity(Gravity.CENTER);
            button.setSingleLine(true);
            button.setMinHeight(dp(52));
            button.setPadding(dp(8), 0, dp(8), 0);
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(palette.ripple),
                    rounded(background, dp(26)), null));
            button.setClickable(true);
            button.setOnClickListener(v -> {
                try {
                    action.run();
                } catch (Throwable ex) {
                    Utils.logException("Backup: popup action failure", ex);
                }
            });
            return button;
        }

        private LinearLayout.LayoutParams popupWeight(float weight, int leftMargin) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
            params.leftMargin = leftMargin;
            return params;
        }

        private static GradientDrawable rounded(int color, float radius) {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setColor(color);
            drawable.setCornerRadius(radius);
            return drawable;
        }

        private LinearLayout section(LinearLayout list, String title) {
            TextView header = text(title, 13, palette.textTertiary, bold);
            header.setPadding(dp(16), dp(16), dp(16), dp(8));
            list.addView(header);

            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setBackgroundColor(palette.background);
            list.addView(body, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return body;
        }

        private View toggleRow(PatchSettings.Toggle toggle, boolean activeNow) {
            boolean value = PatchSettings.isSwitchOn(toggle.key);
            initialValues.put(toggle.key, PatchSettings.isEnabled(toggle.key));

            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(12), dp(14));
            row.setMinimumHeight(dp(52));
            row.setBackground(ripple(false));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView title = text(toggle.title, 16, palette.text, regular);
            texts.addView(title);
            TextView summary = text(toggle.summary, 13, palette.textTertiary, regular);
            summary.setPadding(0, dp(4), 0, 0);
            summary.setLineSpacing(0, 1.2f);
            texts.addView(summary);
            TextView pending = text("앱을 다시 시작하면 적용됩니다.", 13, PURPLE, regular);
            pending.setPadding(0, dp(4), 0, 0);
            texts.addView(pending);
            PatchSettings.Toggle required = toggle.requires == null
                    ? null : PatchSettings.findToggle(toggle.requires);
            TextView blocked = required == null ? null
                    : text("'" + required.title + "'가 꺼져 있어 적용되지 않습니다.", 13, palette.textTertiary, regular);
            if (blocked != null) {
                blocked.setPadding(0, dp(4), 0, 0);
                texts.addView(blocked);
            }
            Runnable refresh = () -> {
                boolean effective = PatchSettings.isEnabled(toggle.key);
                pending.setVisibility(effective != activeNow ? View.VISIBLE : View.GONE);
                if (blocked != null) {
                    boolean requirementOff = !PatchSettings.isEnabled(toggle.requires);
                    blocked.setVisibility(requirementOff ? View.VISIBLE : View.GONE);
                    title.setAlpha(requirementOff ? 0.5f : 1f);
                }
            };
            refresh.run();
            refreshers.add(refresh);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            Switch toggleSwitch = new Switch(activity);
            toggleSwitch.setChecked(value);
            toggleSwitch.setContentDescription(toggle.title);
            styleSwitch(toggleSwitch);
            LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            switchParams.leftMargin = dp(12);
            row.addView(toggleSwitch, switchParams);

            toggleSwitch.setOnCheckedChangeListener((button, checked) -> {
                try {
                    PatchSettings.setEnabled(toggle.key, checked);
                    Utils.logInfo("Patch setting " + toggle.key + " = " + checked);
                } catch (Throwable ex) {
                    Utils.logException("Failed to save patch setting", ex);
                }
                refreshAll();
            });
            row.setOnClickListener(v -> toggleSwitch.toggle());
            return row;
        }

        // ---- tab order ----

        private void buildTabOrderSection(LinearLayout body, Set<String> groups) {
            initialTabOrder = TabOrder.get();
            tabOrderRows = new LinearLayout(activity);
            tabOrderRows.setOrientation(LinearLayout.VERTICAL);
            body.addView(tabOrderRows);

            TextView pending = text("앱을 다시 시작하면 적용됩니다.", 13, PURPLE, regular);
            pending.setPadding(dp(16), 0, dp(16), dp(12));
            body.addView(pending);

            body.addView(linkRow("이전 버전 순서로 (홈·태그검색·스토어·보관함·MY)", () -> saveTabOrder(TabOrder.DEFAULT)));
            body.addView(linkRow("라프텔 원래 순서로 되돌리기", () -> saveTabOrder(TabOrder.ORIGINAL)));

            List<String> active = TabOrder.getActiveOrder();
            Runnable refresh = () -> {
                renderTabOrderRows(groups);
                pending.setVisibility(TabOrder.get().equals(active) ? View.GONE : View.VISIBLE);
            };
            refresh.run();
            refreshers.add(refresh);
        }

        private void renderTabOrderRows(Set<String> groups) {
            tabOrderRows.removeAllViews();
            List<String> order = TabOrder.get();
            for (int i = 0; i < order.size(); i++) {
                final int index = i;
                String key = order.get(i);

                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(16), dp(6), dp(8), dp(6));
                row.setMinimumHeight(dp(52));

                TextView position = text(String.valueOf(i + 1), 15, palette.textTertiary, bold);
                row.addView(position, new LinearLayout.LayoutParams(dp(24), ViewGroup.LayoutParams.WRAP_CONTENT));
                TextView label = text(tabLabel(key, groups), 16, palette.text, regular);
                row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                row.addView(moveButton(true, index > 0, tabLabel(key, groups) + " 위로",
                        () -> moveTab(index, index - 1)));
                row.addView(moveButton(false, index < order.size() - 1, tabLabel(key, groups) + " 아래로",
                        () -> moveTab(index, index + 1)));
                tabOrderRows.addView(row);
            }
        }

        private View moveButton(boolean up, boolean enabled, String description, Runnable action) {
            Arrow arrow = new Arrow(activity, palette.text, up);
            arrow.setContentDescription(description);
            arrow.setEnabled(enabled);
            arrow.setAlpha(enabled ? 1f : 0.25f);
            if (enabled) {
                arrow.setBackground(ripple(true));
                arrow.setOnClickListener(v -> action.run());
            }
            arrow.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
            return arrow;
        }

        private void moveTab(int from, int to) {
            List<String> order = new ArrayList<>(TabOrder.get());
            String key = order.remove(from);
            order.add(to, key);
            saveTabOrder(order);
        }

        private void saveTabOrder(List<String> order) {
            try {
                TabOrder.set(order);
                Utils.logInfo("Tab order = " + TabOrder.format(order));
            } catch (Throwable ex) {
                Utils.logException("Failed to save tab order", ex);
            }
            refreshAll();
        }

        /** Tab name as the bottom bar will show it with the current switches. */
        private String tabLabel(String key, Set<String> groups) {
            switch (key) {
                case "home":
                    return "홈";
                case "store":
                    return "스토어";
                case "tagsearch":
                    return "태그검색";
                case "my":
                    return "MY";
                case "loop":
                    if (groups.contains(PatchSettings.LIBRARY_TAB)
                            && PatchSettings.isEnabled(PatchSettings.LIBRARY_TAB)) {
                        return "보관함";
                    }
                    if (groups.contains(PatchSettings.HIDE_LOOP)
                            && PatchSettings.isEnabled(PatchSettings.HIDE_LOOP)) {
                        return "루프 (숨김)";
                    }
                    return "루프";
                default:
                    return key;
            }
        }

        // ---- playback speed ----

        private void buildSpeedSection(LinearLayout body, boolean hasSpeeds, boolean hasBoost) {
            if (hasSpeeds) {
                initialSpeeds = PlaybackSpeeds.getEffectiveList();
                body.addView(speedListSwitchRow());
                body.addView(linkRow("목록 편집", this::showSpeedListDialog));
                body.addView(linkRow("라프텔 기본 목록으로 되돌리기", () -> saveSpeedList(PlaybackSpeeds.ORIGINAL)));
            }
            if (hasBoost) {
                initialBoost = SpeedBoost.get();
                body.addView(boostRow());
            }
            body.addView(note("재생 속도를 바꿀 수 없는 작품에서는 라프텔의 원래 동작을 따릅니다. "
                    + "라프텔 앱 구조상 목록에 넣을 수 있는 개수가 정해져 있습니다. 5개까지는 어떤 속도든 넣을 수 있고, "
                    + "6~7개는 고른 속도에 따라 넣지 못할 수 있습니다."));
        }

        private View speedListSwitchRow() {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(12), dp(14));
            row.setMinimumHeight(dp(52));
            row.setBackground(ripple(false));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(text("재생 속도 목록 바꾸기", 16, palette.text, regular));
            TextView summary = text("", 13, palette.textTertiary, regular);
            summary.setPadding(0, dp(4), 0, 0);
            summary.setLineSpacing(0, 1.2f);
            texts.addView(summary);
            TextView pending = text("앱을 다시 시작하면 적용됩니다.", 13, PURPLE, regular);
            pending.setPadding(0, dp(4), 0, 0);
            texts.addView(pending);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            Switch toggleSwitch = new Switch(activity);
            toggleSwitch.setChecked(PlaybackSpeeds.isSwitchOn());
            toggleSwitch.setContentDescription("재생 속도 목록 바꾸기");
            styleSwitch(toggleSwitch);
            LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            switchParams.leftMargin = dp(12);
            row.addView(toggleSwitch, switchParams);

            List<Integer> active = PlaybackSpeeds.getActiveList();
            Runnable refresh = () -> {
                summary.setText(speedListText(PlaybackSpeeds.getList())
                        + (PlaybackSpeeds.isSwitchOn() ? "" : "\n꺼져 있어 라프텔 기본 목록을 씁니다."));
                pending.setVisibility(PlaybackSpeeds.getEffectiveList().equals(active) ? View.GONE : View.VISIBLE);
            };
            refresh.run();
            refreshers.add(refresh);

            toggleSwitch.setOnCheckedChangeListener((button, checked) -> {
                boolean saved = false;
                try {
                    saved = PlaybackSpeeds.setSwitchOn(checked);
                    Utils.logInfo("Playback speeds switch = " + checked + (saved ? "" : " (not saved)"));
                } catch (Throwable ex) {
                    Utils.logException("Failed to save playback speeds switch", ex);
                }
                if (!saved) {
                    showSaveFailed();
                    button.setChecked(PlaybackSpeeds.isSwitchOn());
                }
                refreshAll();
            });
            row.setOnClickListener(v -> toggleSwitch.toggle());
            return row;
        }

        /** Saves a setting that applies right away and returns whether it was saved. */
        private interface InstantSetting {
            boolean save(boolean on);
        }

        /** A switch that applies immediately: no pending text and no restart prompt. */
        private View instantSwitchRow(String title, String summary, boolean value, InstantSetting setting) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(12), dp(14));
            row.setMinimumHeight(dp(52));
            row.setBackground(ripple(false));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(text(title, 16, palette.text, regular));
            TextView summaryView = text(summary, 13, palette.textTertiary, regular);
            summaryView.setPadding(0, dp(4), 0, 0);
            summaryView.setLineSpacing(0, 1.2f);
            summaryView.setEllipsize(null);
            texts.addView(summaryView);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            Switch toggleSwitch = new Switch(activity);
            toggleSwitch.setChecked(value);
            toggleSwitch.setContentDescription(title);
            styleSwitch(toggleSwitch);
            LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            switchParams.leftMargin = dp(12);
            row.addView(toggleSwitch, switchParams);

            boolean[] reverting = new boolean[1];
            toggleSwitch.setOnCheckedChangeListener((button, checked) -> {
                if (reverting[0]) return;
                boolean saved = false;
                try {
                    saved = setting.save(checked);
                    Utils.logInfo("Patch setting " + title + " = " + checked + (saved ? "" : " (not saved)"));
                } catch (Throwable ex) {
                    Utils.logException("Failed to save patch setting", ex);
                }
                if (!saved) {
                    showSaveFailed();
                    reverting[0] = true;
                    button.setChecked(!checked);
                    reverting[0] = false;
                }
            });
            row.setOnClickListener(v -> toggleSwitch.toggle());
            return row;
        }

        private String speedListText(List<Integer> quarters) {
            StringBuilder sb = new StringBuilder();
            for (int q : quarters) {
                if (sb.length() > 0) sb.append(" · ");
                sb.append(PlaybackSpeeds.label(q));
            }
            return sb.append("배속").toString();
        }

        private void showSpeedListDialog() {
            int count = PlaybackSpeeds.MAX_QUARTERS - PlaybackSpeeds.MIN_QUARTERS + 1;
            String[] labels = new String[count];
            boolean[] checked = new boolean[count];
            List<Integer> current = PlaybackSpeeds.getList();
            for (int i = 0; i < count; i++) {
                int q = PlaybackSpeeds.MIN_QUARTERS + i;
                labels[i] = PlaybackSpeeds.label(q) + "배속" + (q == PlaybackSpeeds.NORMAL_QUARTERS ? " (보통)" : "");
                checked[i] = current.contains(q);
            }
            AlertDialog dialog = dialogBuilder()
                    .setTitle("재생 속도 목록")
                    .setMultiChoiceItems(labels, checked, (d, which, isChecked) -> {
                        int q = PlaybackSpeeds.MIN_QUARTERS + which;
                        String problem = null;
                        if (q == PlaybackSpeeds.NORMAL_QUARTERS && !isChecked) {
                            problem = "1배속은 뺄 수 없습니다.";
                        } else {
                            checked[which] = isChecked;
                            List<Integer> list = selectedSpeeds(checked);
                            if (list.size() >= 2 && !PlaybackSpeeds.fits(list)) {
                                problem = isChecked ? "더 넣을 수 없습니다. 다른 속도를 빼 주세요."
                                        : "이 조합은 넣을 수 없습니다.";
                            }
                        }
                        if (problem != null) {
                            checked[which] = !isChecked;
                            ((AlertDialog) d).getListView().setItemChecked(which, !isChecked);
                            Toast.makeText(activity, problem, Toast.LENGTH_SHORT).show();
                        }
                    })
                    // Replaced in the show listener so an invalid list keeps the dialog open.
                    .setPositiveButton("저장", null)
                    .setNegativeButton("취소", null)
                    .create();
            dialog.setOnShowListener(d -> {
                styleButtons(dialog);
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    List<Integer> list = selectedSpeeds(checked);
                    if (list.size() < 2) {
                        Toast.makeText(activity, "1배속 말고 하나 이상 골라 주세요.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (saveSpeedList(list)) dialog.dismiss();
                });
            });
            dialog.show();
        }

        private List<Integer> selectedSpeeds(boolean[] checked) {
            List<Integer> list = new ArrayList<>();
            for (int i = 0; i < checked.length; i++) {
                if (checked[i]) list.add(PlaybackSpeeds.MIN_QUARTERS + i);
            }
            List<Integer> normalized = PlaybackSpeeds.normalize(list);
            return normalized != null ? normalized : list;
        }

        /** @return whether the list was saved. */
        private boolean saveSpeedList(List<Integer> list) {
            boolean saved = false;
            try {
                saved = PlaybackSpeeds.setList(list);
                Utils.logInfo("Playback speeds = " + PlaybackSpeeds.format(list) + (saved ? "" : " (not saved)"));
            } catch (Throwable ex) {
                Utils.logException("Failed to save playback speeds", ex);
            }
            if (!saved) showSaveFailed();
            refreshAll();
            return saved;
        }

        private void showSaveFailed() {
            Toast.makeText(activity, "설정을 저장하지 못했습니다.", Toast.LENGTH_SHORT).show();
        }

        private View readoutRow() {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(12), dp(14));
            row.setMinimumHeight(dp(52));
            row.setBackground(ripple(false));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(text("재생 위치 표시", 16, palette.text, regular));
            TextView summary = text("", 13, palette.textTertiary, regular);
            summary.setPadding(0, dp(4), 0, 0);
            summary.setLineSpacing(0, 1.2f);
            texts.addView(summary);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView value = text("", 15, palette.textTertiary, regular);
            row.addView(value);
            ForwardChevron chevron = new ForwardChevron(activity, palette.text);
            LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(dp(24), dp(24));
            chevronParams.leftMargin = dp(4);
            row.addView(chevron, chevronParams);

            Runnable refresh = () -> {
                int current = SeekButtons.getReadout();
                value.setText(SeekButtons.describeReadout(current));
                summary.setText(readoutSummary(current));
            };
            refresh.run();
            refreshers.add(refresh);
            row.setOnClickListener(v -> showReadoutDialog());
            return row;
        }

        private View copyScopeRow() {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(12), dp(14));
            row.setMinimumHeight(dp(52));
            row.setBackground(ripple(false));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(text("대상", 16, palette.text, regular));
            TextView summary = text("", 13, palette.textTertiary, regular);
            summary.setPadding(0, dp(4), 0, 0);
            summary.setLineSpacing(0, 1.2f);
            summary.setEllipsize(null);
            texts.addView(summary);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView value = text("", 15, palette.textTertiary, regular);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            valueParams.leftMargin = dp(16); // The summary wraps over several lines; keep them apart.
            row.addView(value, valueParams);
            ForwardChevron chevron = new ForwardChevron(activity, palette.text);
            LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(dp(24), dp(24));
            chevronParams.leftMargin = dp(4);
            row.addView(chevron, chevronParams);

            Runnable refresh = () -> {
                int current = TextCopy.getScope();
                value.setText(TextCopy.describeScope(current));
                summary.setText(TextCopy.scopeSummary(current));
            };
            refresh.run();
            refreshers.add(refresh);
            row.setOnClickListener(v -> showCopyScopeDialog());
            return row;
        }

        /** Checkboxes for the items of the "고른 항목" scope; inactive while every text is a target. */
        private View copyItemsRow() {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(12), dp(14));
            row.setMinimumHeight(dp(52));
            row.setBackground(ripple(false));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView title = text("항목 선택", 16, palette.text, regular);
            texts.addView(title);
            TextView summary = text("", 13, palette.textTertiary, regular);
            summary.setPadding(0, dp(4), 0, 0);
            summary.setLineSpacing(0, 1.2f);
            summary.setEllipsize(null);
            texts.addView(summary);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView value = text("", 15, palette.textTertiary, regular);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            valueParams.leftMargin = dp(16);
            row.addView(value, valueParams);
            ForwardChevron chevron = new ForwardChevron(activity, palette.text);
            LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(dp(24), dp(24));
            chevronParams.leftMargin = dp(4);
            row.addView(chevron, chevronParams);

            Runnable refresh = () -> {
                boolean active = TextCopy.getScope() != TextCopy.SCOPE_ALL;
                row.setEnabled(active);
                row.setClickable(active);
                title.setAlpha(active ? 1f : 0.4f);
                value.setAlpha(active ? 1f : 0.4f);
                chevron.setAlpha(active ? 1f : 0.25f);
                value.setText(TextCopy.countItemsOn() + "/" + TextCopy.ITEMS.length);
                summary.setText(active
                        ? "어느 화면의 어떤 글자에서 동작할지 고릅니다."
                        : "대상이 '모든 텍스트'라 쓰지 않습니다. 모든 글자에서 동작합니다.");
            };
            // setOnClickListener makes the row clickable: set it before refresh decides that.
            row.setOnClickListener(v -> {
                if (TextCopy.getScope() != TextCopy.SCOPE_ALL) showCopyItemsDialog();
            });
            refresh.run();
            refreshers.add(refresh);
            return row;
        }

        private void showCopyItemsDialog() {
            TextCopy.Item[] items = TextCopy.ITEMS;
            String[] labels = new String[items.length];
            boolean[] checked = new boolean[items.length];
            for (int i = 0; i < items.length; i++) {
                labels[i] = items[i].screen + " · " + items[i].label;
                checked[i] = TextCopy.isItemOn(items[i]);
            }
            AlertDialog dialog = dialogBuilder()
                    .setTitle("길게 눌러 보기·복사 항목")
                    .setMultiChoiceItems(labels, checked, (d, which, isChecked) -> checked[which] = isChecked)
                    .setPositiveButton("저장", (d, which) -> {
                        boolean saved = false;
                        try {
                            saved = TextCopy.setItemsOn(checked);
                            Utils.logInfo("Copy text items saved, " + TextCopy.countItemsOn() + " on"
                                    + (saved ? "" : " (not saved)"));
                        } catch (Throwable ex) {
                            Utils.logException("Failed to save copy text items", ex);
                        }
                        if (!saved) showSaveFailed();
                        refreshAll();
                    })
                    .setNegativeButton("취소", null)
                    .create();
            showStyled(dialog);
        }

        private void showCopyScopeDialog() {
            int[] values = {TextCopy.SCOPE_TARGETED, TextCopy.SCOPE_ALL};
            String[] labels = new String[values.length];
            int current = TextCopy.getScope();
            int checkedItem = 0;
            for (int i = 0; i < values.length; i++) {
                labels[i] = TextCopy.describeScope(values[i]) + (i == 0 ? " (기본)" : "");
                if (values[i] == current) checkedItem = i;
            }
            AlertDialog dialog = dialogBuilder()
                    .setTitle("길게 눌러 보기·복사 대상")
                    .setSingleChoiceItems(labels, checkedItem, (d, which) -> {
                        boolean saved = false;
                        try {
                            saved = TextCopy.setScope(values[which]);
                            Utils.logInfo("Copy text scope = " + values[which] + (saved ? "" : " (not saved)"));
                        } catch (Throwable ex) {
                            Utils.logException("Failed to save copy text scope", ex);
                        }
                        if (!saved) showSaveFailed();
                        refreshAll();
                        d.dismiss();
                    })
                    .setNegativeButton("취소", null)
                    .create();
            showStyled(dialog);
        }

        /** "에피소드 버튼" etc.: show, icon only or hide one bottom row button of the landscape player. */
        private View bottomButtonRow(int button) {
            String title = "'" + BottomButtons.LABELS[button] + "' 버튼";
            return modeRow(title, new int[]{BottomButtons.ICON, BottomButtons.SHOW, BottomButtons.HIDE},
                    () -> BottomButtons.getMode(button), BottomButtons::describeMode,
                    mode -> BottomButtons.setMode(button, mode), "Bottom button " + button);
        }

        /** Size of the player's opening and ending skip button, or hidden. */
        private View skipButtonRow() {
            return modeRow("오프닝·엔딩 스킵 버튼",
                    new int[]{SkipButton.SMALL, SkipButton.SMALLER, SkipButton.SHOW, SkipButton.HIDE},
                    SkipButton::getMode, SkipButton::describeMode, SkipButton::setMode, "Skip button");
        }

        /**
         * A row showing the current mode; tapping it opens a list of {@code modes} (the default
         * first). A choice applies right away.
         *
         * @param save returns false if the mode was not saved.
         */
        private View modeRow(String title, int[] modes, IntSupplier current, IntFunction<String> describe,
                             IntPredicate save, String logName) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(12), dp(14));
            row.setMinimumHeight(dp(52));
            row.setBackground(ripple(false));

            row.addView(text(title, 16, palette.text, regular),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView value = text("", 15, palette.textTertiary, regular);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            valueParams.leftMargin = dp(16);
            row.addView(value, valueParams);
            ForwardChevron chevron = new ForwardChevron(activity, palette.text);
            LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(dp(24), dp(24));
            chevronParams.leftMargin = dp(4);
            row.addView(chevron, chevronParams);

            Runnable refresh = () -> value.setText(describe.apply(current.getAsInt()));
            refresh.run();
            refreshers.add(refresh);
            row.setOnClickListener(v -> showModeDialog(title, modes, current.getAsInt(), describe, save, logName));
            return row;
        }

        private void showModeDialog(String title, int[] modes, int current, IntFunction<String> describe,
                                    IntPredicate save, String logName) {
            String[] labels = new String[modes.length];
            int checkedItem = 0;
            for (int i = 0; i < modes.length; i++) {
                labels[i] = describe.apply(modes[i]) + (i == 0 ? " (기본)" : "");
                if (modes[i] == current) checkedItem = i;
            }
            AlertDialog dialog = dialogBuilder()
                    .setTitle(title)
                    .setSingleChoiceItems(labels, checkedItem, (d, which) -> {
                        boolean saved = false;
                        try {
                            saved = save.test(modes[which]);
                            Utils.logInfo(logName + " = " + modes[which] + (saved ? "" : " (not saved)"));
                        } catch (Throwable ex) {
                            Utils.logException("Failed to save " + logName + " mode", ex);
                        }
                        if (!saved) showSaveFailed();
                        refreshAll();
                        d.dismiss();
                    })
                    .setNegativeButton("취소", null)
                    .create();
            showStyled(dialog);
        }

        private String readoutSummary(int value) {
            switch (value) {
                case SeekButtons.READOUT_OFF:
                    return "이동 버튼 옆에 재생 위치를 표시하지 않습니다.";
                case SeekButtons.READOUT_FRAME:
                    return "이동 버튼 옆에 재생 위치와 그 초 안의 프레임 번호를 표시합니다. 예: 05:27 · 17f (24fps 기준, 0f~23f)";
                default:
                    return "이동 버튼 옆에 재생 위치를 밀리초까지 표시합니다. 예: 05:27.720";
            }
        }

        private void showReadoutDialog() {
            int[] values = {SeekButtons.READOUT_MS, SeekButtons.READOUT_FRAME, SeekButtons.READOUT_OFF};
            String[] labels = new String[values.length];
            int current = SeekButtons.getReadout();
            int checkedItem = 0;
            for (int i = 0; i < values.length; i++) {
                labels[i] = SeekButtons.describeReadout(values[i]) + (i == 0 ? " (기본)" : "");
                if (values[i] == current) checkedItem = i;
            }
            AlertDialog dialog = dialogBuilder()
                    .setTitle("재생 위치 표시")
                    .setSingleChoiceItems(labels, checkedItem, (d, which) -> {
                        boolean saved = false;
                        try {
                            saved = SeekButtons.setReadout(values[which]);
                            Utils.logInfo("Seek readout = " + values[which] + (saved ? "" : " (not saved)"));
                        } catch (Throwable ex) {
                            Utils.logException("Failed to save seek readout", ex);
                        }
                        if (!saved) showSaveFailed();
                        refreshAll();
                        d.dismiss();
                    })
                    .setNegativeButton("취소", null)
                    .create();
            showStyled(dialog);
        }

        private View boostRow() {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(12), dp(14));
            row.setMinimumHeight(dp(52));
            row.setBackground(ripple(false));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(text("길게 눌러 빨리 재생", 16, palette.text, regular));
            TextView summary = text("", 13, palette.textTertiary, regular);
            summary.setPadding(0, dp(4), 0, 0);
            summary.setLineSpacing(0, 1.2f);
            texts.addView(summary);
            TextView pending = text("앱을 다시 시작하면 적용됩니다.", 13, PURPLE, regular);
            pending.setPadding(0, dp(4), 0, 0);
            texts.addView(pending);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView value = text("", 15, palette.textTertiary, regular);
            row.addView(value);
            ForwardChevron chevron = new ForwardChevron(activity, palette.text);
            LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(dp(24), dp(24));
            chevronParams.leftMargin = dp(4);
            row.addView(chevron, chevronParams);

            int active = SpeedBoost.getActiveValue();
            Runnable refresh = () -> {
                int current = SpeedBoost.get();
                value.setText(SpeedBoost.describe(current));
                summary.setText(boostSummary(current));
                pending.setVisibility(current == active ? View.GONE : View.VISIBLE);
            };
            refresh.run();
            refreshers.add(refresh);
            row.setOnClickListener(v -> showBoostDialog());
            return row;
        }

        private String boostSummary(int value) {
            if (value == SpeedBoost.OFF) {
                return "화면을 길게 눌러도 빨리 재생하지 않습니다.";
            }
            String text = "화면을 길게 누르는 동안 " + PlaybackSpeeds.label(value) + "배속으로 재생합니다.";
            if (value != SpeedBoost.ORIGINAL) {
                text += " 누르는 동안 화면에는 '2배' 대신 '배속'으로 표시되며, 루프 화면의 표시도 같이 바뀝니다.";
            }
            return text;
        }

        private void showBoostDialog() {
            int count = PlaybackSpeeds.MAX_QUARTERS - PlaybackSpeeds.MIN_QUARTERS + 2;
            String[] labels = new String[count];
            int[] values = new int[count];
            labels[0] = "끄기";
            values[0] = SpeedBoost.OFF;
            int current = SpeedBoost.get();
            int checkedItem = 0;
            for (int i = 1; i < count; i++) {
                int q = PlaybackSpeeds.MIN_QUARTERS + i - 1;
                values[i] = q;
                labels[i] = SpeedBoost.describe(q) + (q == SpeedBoost.ORIGINAL ? " (기본)" : "");
                if (q == current) checkedItem = i;
            }
            AlertDialog dialog = dialogBuilder()
                    .setTitle("길게 눌러 빨리 재생")
                    .setSingleChoiceItems(labels, checkedItem, (d, which) -> {
                        boolean saved = false;
                        try {
                            saved = SpeedBoost.set(values[which]);
                            Utils.logInfo("Speed boost = " + values[which] + (saved ? "" : " (not saved)"));
                        } catch (Throwable ex) {
                            Utils.logException("Failed to save speed boost", ex);
                        }
                        if (!saved) showSaveFailed();
                        refreshAll();
                        d.dismiss();
                    })
                    .setNegativeButton("취소", null)
                    .create();
            showStyled(dialog);
        }

        private AlertDialog.Builder dialogBuilder() {
            return new AlertDialog.Builder(activity, dark
                    ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                    : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
        }

        private void showStyled(AlertDialog dialog) {
            dialog.setOnShowListener(d -> styleButtons(dialog));
            dialog.show();
        }

        private void styleButtons(AlertDialog dialog) {
            View positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (positive instanceof TextView) ((TextView) positive).setTextColor(PURPLE);
            View negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (negative instanceof TextView) ((TextView) negative).setTextColor(palette.textTertiary);
        }

        private void styleSwitch(Switch toggleSwitch) {
            int[][] states = {{android.R.attr.state_checked}, {}};
            toggleSwitch.setThumbTintList(new ColorStateList(states, new int[]{
                    PURPLE, dark ? 0xFFBDBDBD : 0xFFFFFFFF}));
            toggleSwitch.setTrackTintList(new ColorStateList(states, new int[]{
                    (PURPLE & 0x00FFFFFF) | 0x80000000, dark ? 0xFF505050 : 0xFFBDBDBD}));
        }

        private View valueRow(String label, String value) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setMinimumHeight(dp(52));
            row.addView(text(label, 16, palette.text, regular),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView valueView = text(value, 15, palette.textTertiary, regular);
            valueView.setGravity(Gravity.END);
            valueView.setTextIsSelectable(true);
            row.addView(valueView);
            return row;
        }

        private View listItem(String name) {
            TextView item = text("· " + name, 14, palette.textSecondary, regular);
            item.setPadding(dp(24), 0, dp(16), dp(10));
            return item;
        }

        private View linkRow(String label, Runnable action) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(12), dp(14));
            row.setMinimumHeight(dp(52));
            row.setBackground(ripple(false));
            row.addView(text(label, 16, palette.text, regular),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            ForwardChevron chevron = new ForwardChevron(activity, palette.text);
            row.addView(chevron, new LinearLayout.LayoutParams(dp(24), dp(24)));
            row.setOnClickListener(v -> action.run());
            return row;
        }

        private View note(String message) {
            TextView note = text(message, 13, palette.textTertiary, regular);
            note.setPadding(dp(16), dp(12), dp(16), dp(12));
            note.setLineSpacing(0, 1.2f);
            return note;
        }

        private View divider() {
            View view = new View(activity);
            view.setBackgroundColor(palette.divider);
            return view;
        }

        private TextView text(String value, float sp, int color, Typeface typeface) {
            TextView view = new TextView(activity);
            view.setText(value);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            view.setTextColor(color);
            view.setTypeface(typeface);
            view.setIncludeFontPadding(false);
            view.setEllipsize(TextUtils.TruncateAt.END);
            return view;
        }

        private Drawable ripple(boolean borderless) {
            return new RippleDrawable(ColorStateList.valueOf(palette.ripple), null,
                    borderless ? null : new ColorDrawable(Color.WHITE));
        }

        private void openUrl(String url) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                intent.setPackage(activity.getPackageName());
                activity.startActivity(intent);
                Utils.logDebug("Patch settings: opened " + url);
            } catch (Throwable ex) {
                Utils.logException("Failed to open " + url, ex);
            }
        }

        @SuppressWarnings("deprecation")
        private String appVersion() {
            try {
                PackageInfo info = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
                long code = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
                return info.versionName + " (" + code + ")";
            } catch (Throwable ex) {
                return "알 수 없음";
            }
        }

        private int dp(float value) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                    activity.getResources().getDisplayMetrics()));
        }
    }

    static Typeface font(Context context, String name, int fallbackStyle) {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                int id = context.getResources().getIdentifier(name, "font", context.getPackageName());
                if (id != 0) {
                    Typeface typeface = context.getResources().getFont(id);
                    if (typeface != null) return typeface;
                }
            }
        } catch (Throwable ex) {
            Utils.logException("Font " + name + " not available", ex);
        }
        return Typeface.create(Typeface.SANS_SERIF, fallbackStyle);
    }

    /** "<" chevron in the style of Laftel's header back button. */
    private static class BackChevron extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final boolean forward;

        BackChevron(Context context, int color) {
            this(context, color, false);
        }

        BackChevron(Context context, int color, boolean forward) {
            super(context);
            this.forward = forward;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                    forward ? 1.8f : 2.2f, context.getResources().getDisplayMetrics()));
            setClickable(!forward);
            setFocusable(!forward);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float size = Math.min(w, h) * (forward ? 0.28f : 0.24f);
            float cx = w / 2f;
            float cy = h / 2f;
            float half = size / 2f;
            path.reset();
            if (forward) {
                path.moveTo(cx - half, cy - size);
                path.lineTo(cx + half, cy);
                path.lineTo(cx - half, cy + size);
            } else {
                path.moveTo(cx + half, cy - size);
                path.lineTo(cx - half, cy);
                path.lineTo(cx + half, cy + size);
            }
            canvas.drawPath(path, paint);
        }
    }

    /** "^" or "v" chevron for the tab order buttons. */
    private static final class Arrow extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final boolean up;

        Arrow(Context context, int color, boolean up) {
            super(context);
            this.up = up;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1.8f,
                    context.getResources().getDisplayMetrics()));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float size = Math.min(w, h) * 0.14f;
            float cx = w / 2f;
            float cy = h / 2f;
            float dy = up ? size / 2f : -size / 2f;
            path.reset();
            path.moveTo(cx - size * 1.6f, cy + dy);
            path.lineTo(cx, cy - dy);
            path.lineTo(cx + size * 1.6f, cy + dy);
            canvas.drawPath(path, paint);
        }
    }

    /** ">" chevron used at the end of link rows. */
    private static final class ForwardChevron extends BackChevron {
        ForwardChevron(Context context, int color) {
            super(context, color, true);
        }
    }
}
