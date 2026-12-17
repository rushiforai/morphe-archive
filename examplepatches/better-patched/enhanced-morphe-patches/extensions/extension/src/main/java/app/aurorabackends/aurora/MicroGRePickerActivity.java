package app.aurorabackends.aurora;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AccountManagerFuture;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

/**
 * Material 3 bottom-sheet account picker styled after Morphe MicroG-RE's Assisted/Sign-In UI,
 * sourcing branding, icon drawables, and localized labels directly from MicroG-RE's resources.
 */
public final class MicroGRePickerActivity extends Activity {
    public static final String EXTRA_FALLBACK_INTENT = "aurora_fallback_intent";
    private static final int REQUEST_CODE_FALLBACK = 0x5101;
    private static final int[] AVATAR_PALETTE = new int[]{
        0xFF1A73E8, 0xFF0B8043, 0xFF8E24AA, 0xFFD93025,
        0xFFF29900, 0xFF00897B, 0xFF3949AB, 0xFFC2185B
    };

    private Intent fallbackIntent;
    private FrameLayout scrimView;
    private LinearLayout sheetView;
    private boolean resultDelivered;
    private String preferredAddType;

    // Theme tokens
    private boolean dark;
    private boolean amoled;
    private int sheetBg;
    private int cardBg;
    private int cardBorder;
    private int dividerColor;
    private int textPrimary;
    private int textSecondary;
    private int accentColor;
    private int chipBg;
    private int chipText;

    // MicroG-RE resources + localized strings
    private String gmsPkg;
    private Resources gmsRes;
    private CharSequence gmsLabel;
    private Drawable googleBadgeDrawable;
    private Drawable addAccountDrawable;
    private Drawable appIconDrawable;
    private String appName;
    private String titleText;
    private String subtitleText;
    private String addAccountText;
    private String microGChipText;
    private String footerDescText;
    private String cancelText;
    private String hiddenPickerText;
    private boolean russian;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        configureWindow();

        fallbackIntent = readFallbackIntent(getIntent());
        russian = AuroraBridge.isRussian(this);
        resolveColors();
        loadMicroGReResources();

        setContentView(buildRootView());
        if (sheetView != null) {
            sheetView.post(() -> {
                if (scrimView != null) {
                    scrimView.setAlpha(0f);
                    scrimView.animate().alpha(1f).setDuration(180).start();
                }
                sheetView.setTranslationY(dp(220));
                sheetView.animate()
                    .translationY(0f)
                    .setDuration(240)
                    .setInterpolator(new DecelerateInterpolator(1.6f))
                    .start();
            });
        }
    }

    private void configureWindow() {
        Window w = getWindow();
        if (w == null) return;
        w.setBackgroundDrawableResource(android.R.color.transparent);
        if (Build.VERSION.SDK_INT >= 21) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            w.setStatusBarColor(Color.TRANSPARENT);
            w.setNavigationBarColor(Color.TRANSPARENT);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
        }
    }

    @SuppressWarnings("deprecation")
    private static Intent readFallbackIntent(Intent source) {
        if (source == null) return null;
        if (Build.VERSION.SDK_INT >= 33) {
            return source.getParcelableExtra(EXTRA_FALLBACK_INTENT, Intent.class);
        }
        return source.getParcelableExtra(EXTRA_FALLBACK_INTENT);
    }

    private void resolveColors() {
        dark = AuroraBridge.isDarkUi(this);
        amoled = dark && AuroraBridge.isCurrentThemeAmoled();
        boolean dynamic = AuroraBridge.isDynamicColorsEnabled(this) && Build.VERSION.SDK_INT >= 31;

        accentColor = dark ? 0xFFA8C7FA : 0xFF0B57D0;
        if (dynamic) {
            try {
                accentColor = getColor(dark
                    ? android.R.color.system_accent1_200
                    : android.R.color.system_accent1_600);
            } catch (Throwable ignored) {
            }
        }

        if (amoled) {
            sheetBg = 0xFF0B0B0D;
            cardBg = 0xFF17171B;
            cardBorder = 0xFF2B2B33;
            dividerColor = 0x22FFFFFF;
            textPrimary = 0xFFF3F4F6;
            textSecondary = 0xFF9CA3AF;
            chipBg = 0xFF1F222A;
            chipText = accentColor;
        } else if (dark) {
            sheetBg = 0xFF1B1C20;
            cardBg = 0xFF26272D;
            cardBorder = 0xFF353740;
            dividerColor = 0x1FFFFFFF;
            textPrimary = 0xFFE3E3E8;
            textSecondary = 0xFFA0A4AD;
            chipBg = 0xFF2D313B;
            chipText = accentColor;
        } else {
            sheetBg = 0xFFFFFFFF;
            cardBg = 0xFFF1F3F7;
            cardBorder = 0xFFE0E3EA;
            dividerColor = 0x16000000;
            textPrimary = 0xFF1F1F1F;
            textSecondary = 0xFF5F6368;
            chipBg = 0xFFE8F0FE;
            chipText = accentColor;
        }
    }

    private void loadMicroGReResources() {
        PackageManager pm = getPackageManager();
        try {
            appIconDrawable = pm.getApplicationIcon(getPackageName());
            CharSequence lbl = pm.getApplicationLabel(getApplicationInfo());
            appName = lbl != null ? lbl.toString() : "Aurora Store";
        } catch (Throwable ignored) {
            appName = "Aurora Store";
        }

        gmsPkg = AuroraBridge.getPreferredMicroGRePackage(this);
        preferredAddType = AuroraBridge.getPreferredAddAccountType(this);

        if (gmsPkg != null) {
            try {
                gmsLabel = pm.getApplicationLabel(pm.getApplicationInfo(gmsPkg, 0));
                gmsRes = pm.getResourcesForApplication(gmsPkg);
            } catch (Throwable ignored) {
                gmsRes = null;
            }
        }

        googleBadgeDrawable = loadGmsDrawable("ic_google_logo");
        if (googleBadgeDrawable == null) {
            googleBadgeDrawable = loadGmsDrawable("ic_microg_login_large");
        }
        if (googleBadgeDrawable == null && gmsPkg != null) {
            try {
                googleBadgeDrawable = pm.getApplicationIcon(gmsPkg);
            } catch (Throwable ignored) {
            }
        }
        addAccountDrawable = loadGmsDrawable("ic_add_account_alt");

        String fallbackTitle = russian ? "Выберите аккаунт" : "Choose an account";
        String fallbackSubtitle = russian
            ? ("чтобы продолжить в " + appName)
            : ("to continue to " + appName);
        String fallbackAdd = russian ? "Добавить другой аккаунт" : "Add another account";
        String fallbackChip = gmsLabel != null
            ? gmsLabel.toString()
            : (russian ? "Вход с Google через MicroG RE" : "Sign in with Google via MicroG RE");
        String fallbackDesc = russian
            ? "Вы можете управлять авторизацией в своих учетных записях Google."
            : "You can manage Sign in with Google in your Google Accounts.";

        titleText = firstNonEmpty(
            loadGmsString("signin_picker_title"),
            loadGmsString("credentials_assisted_choose_account_label"),
            fallbackTitle
        );
        subtitleText = firstNonEmpty(
            loadGmsFormattedString("signin_picker_subtitle", appName),
            loadGmsFormattedString("credentials_assisted_choose_account_subtitle", appName),
            fallbackSubtitle
        );
        addAccountText = firstNonEmpty(
            loadGmsString("signin_picker_add_account_label"),
            loadGmsString("credentials_assisted_signin_add_account"),
            fallbackAdd
        );
        microGChipText = firstNonEmpty(
            loadGmsString("morphe_sign_in_with_google_microg_label"),
            fallbackChip
        );
        footerDescText = firstNonEmpty(
            loadGmsString("credentials_assisted_signin_description"),
            fallbackDesc
        );
        cancelText = firstNonEmpty(
            loadGmsString("credentials_assisted_cancel"),
            russian ? "Отмена" : "Cancel"
        );
        hiddenPickerText = russian ? "Выбрать скрытый аккаунт" : "Choose hidden account";
    }

    private String loadGmsString(String name) {
        if (gmsRes == null || gmsPkg == null) return null;
        try {
            int id = gmsRes.getIdentifier(name, "string", gmsPkg);
            if (id != 0) {
                return gmsRes.getString(id);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private String loadGmsFormattedString(String name, String arg) {
        if (gmsRes == null || gmsPkg == null) return null;
        try {
            int id = gmsRes.getIdentifier(name, "string", gmsPkg);
            if (id != 0) {
                return gmsRes.getString(id, arg);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private Drawable loadGmsDrawable(String name) {
        if (gmsRes == null || gmsPkg == null) return null;
        try {
            int id = gmsRes.getIdentifier(name, "drawable", gmsPkg);
            if (id != 0) {
                return gmsRes.getDrawable(id, null);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String firstNonEmpty(String a, String b) {
        if (a != null && !a.trim().isEmpty()) return a;
        return b;
    }

    private static String firstNonEmpty(String a, String b, String c) {
        if (a != null && !a.trim().isEmpty()) return a;
        if (b != null && !b.trim().isEmpty()) return b;
        return c;
    }

    private View buildRootView() {
        scrimView = new FrameLayout(this);
        scrimView.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        scrimView.setBackgroundColor(0x88000000);
        scrimView.setOnClickListener(v -> cancelAndFinish());

        sheetView = new LinearLayout(this);
        sheetView.setOrientation(LinearLayout.VERTICAL);
        sheetView.setClickable(true);
        GradientDrawable sheetShape = new GradientDrawable();
        sheetShape.setColor(sheetBg);
        float r = dp(28);
        sheetShape.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        sheetView.setBackground(sheetShape);

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int maxSheetWidth = dp(480);
        int sheetWidth = Math.min(screenWidth, maxSheetWidth);
        FrameLayout.LayoutParams sheetParams = new FrameLayout.LayoutParams(
            sheetWidth,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        sheetView.setLayoutParams(sheetParams);
        sheetView.setPadding(0, dp(10), 0, dp(18));

        if (Build.VERSION.SDK_INT >= 21) {
            sheetView.setElevation(dp(12));
            sheetView.setOnApplyWindowInsetsListener((v, insets) -> {
                int bottom = 0;
                if (Build.VERSION.SDK_INT >= 30) {
                    bottom = insets.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.displayCutout()).bottom;
                } else {
                    bottom = insets.getSystemWindowInsetBottom();
                }
                v.setPadding(0, dp(10), 0, dp(18) + bottom);
                return insets;
            });
        }

        // Top drag handle pill
        View handle = new View(this);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(dark ? 0x3DFFFFFF : 0x30000000);
        handleBg.setCornerRadius(dp(2));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(36), dp(4));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = dp(14);
        sheetView.addView(handle, handleLp);

        // MicroG RE + App Icon Header (mirrors signin_picker + assisted_signin_choose_layout)
        LinearLayout headerPill = new LinearLayout(this);
        headerPill.setOrientation(LinearLayout.HORIZONTAL);
        headerPill.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable chipShape = new GradientDrawable();
        chipShape.setColor(chipBg);
        chipShape.setCornerRadius(dp(20));
        headerPill.setBackground(chipShape);
        headerPill.setPadding(dp(10), dp(5), dp(12), dp(5));

        if (googleBadgeDrawable != null) {
            ImageView gIcon = new ImageView(this);
            gIcon.setImageDrawable(googleBadgeDrawable);
            LinearLayout.LayoutParams gLp = new LinearLayout.LayoutParams(dp(16), dp(16));
            gLp.setMarginEnd(dp(6));
            headerPill.addView(gIcon, gLp);
        }
        TextView chipTv = new TextView(this);
        chipTv.setText(microGChipText);
        chipTv.setTextColor(chipText);
        chipTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        chipTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        headerPill.addView(chipTv);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        pillLp.gravity = Gravity.CENTER_HORIZONTAL;
        pillLp.bottomMargin = dp(14);
        sheetView.addView(headerPill, pillLp);

        if (appIconDrawable != null) {
            ImageView appIconView = new ImageView(this);
            appIconView.setImageDrawable(appIconDrawable);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(44), dp(44));
            iconLp.gravity = Gravity.CENTER_HORIZONTAL;
            iconLp.bottomMargin = dp(12);
            sheetView.addView(appIconView, iconLp);
        }

        TextView titleTv = new TextView(this);
        titleTv.setText(titleText);
        titleTv.setTextColor(textPrimary);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleTv.setGravity(Gravity.CENTER);
        titleTv.setPadding(dp(24), 0, dp(24), dp(4));
        sheetView.addView(titleTv);

        TextView subtitleTv = new TextView(this);
        subtitleTv.setText(subtitleText);
        subtitleTv.setTextColor(textSecondary);
        subtitleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        subtitleTv.setGravity(Gravity.CENTER);
        subtitleTv.setPadding(dp(24), 0, dp(24), dp(18));
        sheetView.addView(subtitleTv);

        // Scrollable rounded account list container (ic_choose_rounded_background)
        ScrollView scrollView = new ScrollView(this);
        scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        scrollLp.setMargins(dp(20), 0, dp(20), 0);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardShape = new GradientDrawable();
        cardShape.setColor(cardBg);
        cardShape.setCornerRadius(dp(24));
        cardShape.setStroke(dp(1), cardBorder);
        card.setBackground(cardShape);
        card.setClipToOutline(true);

        Account[] accounts = AuroraBridge.getVisibleMicroGAccounts(this);
        if (accounts.length == 0) {
            TextView emptyTv = new TextView(this);
            emptyTv.setText(russian
                ? "Нет видимых аккаунтов в MicroG RE"
                : "No visible accounts in MicroG RE");
            emptyTv.setTextColor(textSecondary);
            emptyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            emptyTv.setGravity(Gravity.CENTER);
            emptyTv.setPadding(dp(20), dp(18), dp(20), dp(14));
            card.addView(emptyTv);
            card.addView(buildDivider());
        } else {
            for (Account account : accounts) {
                card.addView(buildAccountRow(account));
                card.addView(buildDivider());
            }
        }

        card.addView(buildAddAccountRow());
        scrollView.addView(card);
        sheetView.addView(scrollView, scrollLp);

        if (accounts.length == 0 && fallbackIntent != null) {
            TextView fallbackBtn = new TextView(this);
            fallbackBtn.setText(hiddenPickerText);
            fallbackBtn.setTextColor(accentColor);
            fallbackBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            fallbackBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            fallbackBtn.setGravity(Gravity.CENTER);
            fallbackBtn.setPadding(dp(16), dp(12), dp(16), dp(4));
            applyRipple(fallbackBtn);
            fallbackBtn.setOnClickListener(v -> launchFallbackPicker());
            LinearLayout.LayoutParams fbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            fbLp.gravity = Gravity.CENTER_HORIZONTAL;
            fbLp.topMargin = dp(4);
            sheetView.addView(fallbackBtn, fbLp);
        }

        TextView descTv = new TextView(this);
        descTv.setText(footerDescText);
        descTv.setTextColor(textSecondary);
        descTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        descTv.setGravity(Gravity.CENTER);
        descTv.setPadding(dp(28), dp(14), dp(28), dp(8));
        sheetView.addView(descTv);

        TextView cancelBtn = new TextView(this);
        cancelBtn.setText(cancelText);
        cancelBtn.setTextColor(accentColor);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        cancelBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(dp(22), dp(8), dp(22), dp(8));
        applyRipple(cancelBtn);
        cancelBtn.setOnClickListener(v -> cancelAndFinish());
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cancelLp.gravity = Gravity.CENTER_HORIZONTAL;
        sheetView.addView(cancelBtn, cancelLp);

        scrimView.addView(sheetView);
        return scrimView;
    }

    private View buildDivider() {
        View div = new View(this);
        div.setBackgroundColor(dividerColor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            Math.max(1, dp(1) / 2)
        );
        lp.setMargins(dp(18), 0, dp(18), 0);
        div.setLayoutParams(lp);
        return div;
    }

    private View buildAccountRow(Account account) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(13), dp(16), dp(13));
        applyRipple(row);

        // 38dp circular monogram + small MicroG/Google corner badge
        FrameLayout avatarWrap = new FrameLayout(this);
        LinearLayout.LayoutParams avatarWrapLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        avatarWrapLp.setMarginEnd(dp(14));

        ImageView avatarImg = new ImageView(this);
        avatarImg.setImageBitmap(createMonogramBitmap(account.name, dp(38)));
        FrameLayout.LayoutParams avLp = new FrameLayout.LayoutParams(dp(38), dp(38), Gravity.TOP | Gravity.START);
        avatarWrap.addView(avatarImg, avLp);

        if (googleBadgeDrawable != null) {
            FrameLayout badgeHolder = new FrameLayout(this);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setShape(GradientDrawable.OVAL);
            badgeBg.setColor(cardBg);
            badgeBg.setStroke(dp(1), cardBg);
            badgeHolder.setBackground(badgeBg);
            badgeHolder.setPadding(dp(2), dp(2), dp(2), dp(2));

            ImageView badgeIcon = new ImageView(this);
            badgeIcon.setImageDrawable(googleBadgeDrawable);
            badgeHolder.addView(badgeIcon, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ));

            FrameLayout.LayoutParams bhLp = new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.BOTTOM | Gravity.END);
            avatarWrap.addView(badgeHolder, bhLp);
        }
        row.addView(avatarWrap, avatarWrapLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);

        TextView emailTv = new TextView(this);
        emailTv.setText(account.name);
        emailTv.setTextColor(textPrimary);
        emailTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        emailTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        emailTv.setSingleLine(true);
        emailTv.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(emailTv);

        TextView subTv = new TextView(this);
        subTv.setText(formatAccountSubtitle(account.type));
        subTv.setTextColor(textSecondary);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        subTv.setSingleLine(true);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(subTv);
        row.addView(textCol, colLp);

        TextView chevron = new TextView(this);
        chevron.setText("\u203A");
        chevron.setTextColor(textSecondary);
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        chevron.setPadding(dp(8), 0, dp(2), 0);
        row.addView(chevron);

        row.setOnClickListener(v -> finishWithAccount(account.name, account.type));
        return row;
    }

    private View buildAddAccountRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(13), dp(16), dp(13));
        applyRipple(row);

        FrameLayout iconCircle = new FrameLayout(this);
        GradientDrawable circleBg = new GradientDrawable();
        circleBg.setShape(GradientDrawable.OVAL);
        circleBg.setColor(dark ? 0x1AFFFFFF : 0x12000000);
        iconCircle.setBackground(circleBg);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        icLp.setMarginEnd(dp(14));

        ImageView plusImg = new ImageView(this);
        if (addAccountDrawable != null) {
            Drawable copy = addAccountDrawable.mutate();
            if (copy != null) {
                copy.setTint(accentColor);
            }
            plusImg.setImageDrawable(copy);
        } else {
            plusImg.setImageBitmap(createPlusBitmap(dp(20), accentColor));
        }
        FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER);
        iconCircle.addView(plusImg, pLp);
        row.addView(iconCircle, icLp);

        TextView labelTv = new TextView(this);
        labelTv.setText(addAccountText);
        labelTv.setTextColor(textPrimary);
        labelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        labelTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        row.addView(labelTv);

        row.setOnClickListener(v -> launchAddAccount());
        return row;
    }

    private String formatAccountSubtitle(String type) {
        if ("app.morphe".equals(type)) {
            return "MicroG RE • Morphe";
        }
        if ("app.revanced".equals(type)) {
            return gmsLabel != null ? ("MicroG RE • " + gmsLabel) : "MicroG RE";
        }
        if ("com.google".equals(type)) {
            return "microG";
        }
        return gmsLabel != null ? gmsLabel.toString() : type;
    }

    private void launchAddAccount() {
        String targetType = preferredAddType;
        if (targetType == null || targetType.isEmpty()) {
            launchFallbackPicker();
            return;
        }
        try {
            AccountManager.get(this).addAccount(
                targetType,
                null,
                null,
                null,
                this,
                this::handleAddAccountFuture,
                new Handler(Looper.getMainLooper())
            );
        } catch (Throwable err) {
            Toast.makeText(
                this,
                russian ? "Не удалось открыть вход MicroG RE" : "Unable to launch MicroG RE sign-in",
                Toast.LENGTH_SHORT
            ).show();
            launchFallbackPicker();
        }
    }

    private void handleAddAccountFuture(AccountManagerFuture<Bundle> future) {
        if (resultDelivered) return;
        try {
            Bundle bundle = future.getResult();
            if (bundle != null) {
                String name = bundle.getString(AccountManager.KEY_ACCOUNT_NAME);
                String type = bundle.getString(AccountManager.KEY_ACCOUNT_TYPE);
                if (name != null && !name.isEmpty()) {
                    finishWithAccount(name, (type != null && !type.isEmpty()) ? type : preferredAddType);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
        // Refresh picker if user backed out or added an account without returning bundle keys
        if (!isFinishing()) {
            recreate();
        }
    }

    private void launchFallbackPicker() {
        if (fallbackIntent == null) {
            cancelAndFinish();
            return;
        }
        try {
            startActivityForResult(fallbackIntent, REQUEST_CODE_FALLBACK);
        } catch (Throwable err) {
            cancelAndFinish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_FALLBACK) {
            if (resultCode == RESULT_OK && data != null) {
                String name = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
                String type = data.getStringExtra(AccountManager.KEY_ACCOUNT_TYPE);
                if (name != null && !name.isEmpty()) {
                    finishWithAccount(name, type);
                    return;
                }
            }
            cancelAndFinish();
        }
    }

    @Override
    public void onBackPressed() {
        cancelAndFinish();
    }

    private void finishWithAccount(String email, String accountType) {
        if (resultDelivered) return;
        resultDelivered = true;
        Intent out = new Intent();
        out.putExtra(AccountManager.KEY_ACCOUNT_NAME, email);
        if (accountType != null && !accountType.isEmpty()) {
            out.putExtra(AccountManager.KEY_ACCOUNT_TYPE, accountType);
        }
        AuroraBridge.recordChosenAccount(out);
        setResult(RESULT_OK, out);
        finish();
        overridePendingTransition(0, android.R.anim.fade_out);
    }

    private void cancelAndFinish() {
        if (resultDelivered) return;
        resultDelivered = true;
        setResult(RESULT_CANCELED);
        finish();
        overridePendingTransition(0, android.R.anim.fade_out);
    }

    private void applyRipple(View target) {
        if (Build.VERSION.SDK_INT >= 21) {
            int rippleColor = dark ? 0x28FFFFFF : 0x1A000000;
            target.setBackground(new RippleDrawable(
                ColorStateList.valueOf(rippleColor),
                null,
                new GradientDrawable() {{
                    setColor(Color.WHITE);
                }}
            ));
        } else {
            TypedValue outValue = new TypedValue();
            if (getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)) {
                target.setBackgroundResource(outValue.resourceId);
            }
        }
    }

    private Bitmap createMonogramBitmap(String email, int sizePx) {
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int hash = email != null ? Math.abs(email.toLowerCase(Locale.ROOT).hashCode()) : 0;
        circlePaint.setColor(AVATAR_PALETTE[hash % AVATAR_PALETTE.length]);
        float radius = sizePx / 2f;
        canvas.drawCircle(radius, radius, radius, circlePaint);

        String letter = "?";
        if (email != null && !email.isEmpty()) {
            char c = Character.toUpperCase(email.charAt(0));
            if (Character.isLetterOrDigit(c)) {
                letter = String.valueOf(c);
            }
        }
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(sizePx * 0.44f);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textPaint.setTextAlign(Paint.Align.CENTER);
        Rect bounds = new Rect();
        textPaint.getTextBounds(letter, 0, letter.length(), bounds);
        float y = radius - (bounds.top + bounds.bottom) / 2f;
        canvas.drawText(letter, radius, y, textPaint);
        return bmp;
    }

    private Bitmap createPlusBitmap(int sizePx, int color) {
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStrokeWidth(Math.max(2f, sizePx * 0.1f));
        p.setStrokeCap(Paint.Cap.ROUND);
        float mid = sizePx / 2f;
        float pad = sizePx * 0.22f;
        canvas.drawLine(mid, pad, mid, sizePx - pad, p);
        canvas.drawLine(pad, mid, sizePx - pad, mid, p);
        return bmp;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            getResources().getDisplayMetrics()
        ));
    }
}
