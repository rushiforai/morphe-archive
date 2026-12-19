package app.larptok.extension.hub;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The Larptok Hub. One activity serves every Hub page (start page, Logs, Info); which one is
 * picked by {@link #EXTRA_PAGE}, so new pages need no new manifest entry. Built in code because
 * an extension ships no resources.
 */
@SuppressWarnings("unused")
public final class LarptokHubActivity extends Activity {
    public static final String EXTRA_PAGE = "larptok_page";
    public static final String PAGE_LOGS = "logs";
    public static final String PAGE_INFO = "info";
    public static final String PAGE_VIDEO_LARP = "video_larp";
    public static final String PAGE_VERIFIED = "verified";
    public static final String PAGE_EFFECTS = "effects";
    public static final String PAGE_RAIL = "rail";
    public static final String PAGE_FONT = "font";
    public static final String PAGE_ICON = "icon";
    public static final String PAGE_PROFILE_FX = "profile_fx";
    public static final String PAGE_BACKGROUND = "background";
    public static final String PAGE_VIDEO_LARP_EDIT = "video_larp_edit";
    public static final String PAGE_AD_SKIPPER = "ad_skipper";
    public static final String PAGE_SEARCH_HISTORY = "search_history";
    public static final String PAGE_SHARE_PINS = "share_pins";
    private HubPage page;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(android.R.style.Theme_Material_NoActionBar);
        super.onCreate(savedInstanceState);

        Ui ui = new Ui(this);
        page = page(getIntent().getStringExtra(EXTRA_PAGE), ui);

        Window window = getWindow();
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        window.setStatusBarColor(ui.background);
        window.setNavigationBarColor(ui.background);
        if (!ui.dark) {
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ui.background);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
                return insets;
            }
        });

        root.addView(titleBar(ui, page.title()), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(48)));
        root.addView(ui.line());
        root.addView(page.content(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        View actions = page.actions();
        if (actions != null) {
            root.addView(actions, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        setContentView(root);
    }

    private HubPage page(String name, Ui ui) {
        if (PAGE_LOGS.equals(name)) return new LogsPage(this, ui);
        if (PAGE_INFO.equals(name)) return new InfoPage(this, ui);
        if (PAGE_VIDEO_LARP.equals(name)) return new VideoLarpPage(this, ui);
        if (PAGE_VERIFIED.equals(name)) return new VerifiedPage(this, ui);
        if (PAGE_EFFECTS.equals(name)) return new EffectsPage(this, ui);
        if (PAGE_RAIL.equals(name)) return new RailPage(this, ui);
        if (PAGE_FONT.equals(name)) return new FontPage(this, ui);
        if (PAGE_ICON.equals(name)) return new IconPage(this, ui);
        if (PAGE_PROFILE_FX.equals(name)) return new ProfileFxPage(this, ui);
        if (PAGE_BACKGROUND.equals(name)) return new BackgroundPage(this, ui);
        if (PAGE_VIDEO_LARP_EDIT.equals(name)) return new VideoLarpEditPage(this, ui);
        if (PAGE_AD_SKIPPER.equals(name)) return new AdSkipperPage(this, ui);
        if (PAGE_SEARCH_HISTORY.equals(name)) return new SearchHistoryPage(this, ui);
        if (PAGE_SHARE_PINS.equals(name)) return new SharePinsPage(this, ui);
        return new MainPage(this, ui);
    }

    private View titleBar(Ui ui, String titleText) {
        FrameLayout bar = new FrameLayout(this);

        TextView title = ui.text(titleText, 17, ui.primary);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        bar.addView(title, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        Ui.Chevron back = new Ui.Chevron(this, ui.primary, ui.dp(2), true);
        back.setContentDescription(app.larptok.extension.i18n.Tr.t("Zurück"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        bar.addView(back, new FrameLayout.LayoutParams(ui.dp(48), ui.dp(48), Gravity.START | Gravity.CENTER_VERTICAL));
        return bar;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (page != null) page.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (page != null) page.onResume();
    }

    @Override
    protected void onDestroy() {
        if (page != null) page.onDestroy();
        super.onDestroy();
    }
}
