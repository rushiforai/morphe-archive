package me.toidicakhia.extension.tdtu.m3e.screens;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.Html;
import android.text.InputType;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.LoginResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * Material 3 Expressive welcome and sign-in screen featuring decorative organic shapes,
 * 20dp rounded credential fields, a morphing sign-in button, guest access, and quick
 * theme/language toggles. Never logs credentials or tokens.
 */
@SuppressWarnings("deprecation")
public final class M3eLoginScreen {

    public interface OnLoginListener {
        void onLoginSuccess();

        void onContinueAsGuest();

        void onThemeOrLangChanged();
    }

    public interface ThemeModeProvider {
        void setThemeMode(String themeMode);
    }

    private final Context context;
    private final OnLoginListener listener;
    private final ThemeModeProvider themeModeProvider;

    private M3eColorScheme scheme;
    private int topInsetPx = 0;
    private int bottomInsetPx = 0;
    private int imeBottomInsetPx = 0;

    private FrameLayout root;
    private ScrollView scrollView;
    private LinearLayout content;
    private M3eShapes.ExpressiveShapeView bgShapeTop;
    private M3eShapes.ExpressiveShapeView bgShapeBottom;
    private M3eShapes.ExpressiveShapeView brandMark;
    private TextView titleView;
    private TextView subtitleView;
    private TextView mssvLabel;
    private LinearLayout mssvBox;
    private EditText mssvInput;
    private TextView passwordLabel;
    private LinearLayout passwordBox;
    private EditText passwordInput;
    private ImageView eyeButton;
    private LinearLayout errorBanner;
    private ImageView errorIcon;
    private TextView errorText;
    private FrameLayout signInButton;
    private GradientDrawable signInBg;
    private TextView signInLabel;
    private M3eComponents.MorphingLoadingView signInLoader;
    private TextView guestButton;
    private LinearLayout themeChip;
    private ImageView themeChipIcon;
    private TextView themeChipLabel;
    private LinearLayout langChip;
    private TextView langChipLabel;

    private boolean passwordVisible = false;
    private boolean submitting = false;
    private int loginGeneration = 0;

    public M3eLoginScreen(
            Context context,
            M3eColorScheme scheme,
            OnLoginListener listener,
            ThemeModeProvider themeModeProvider
    ) {
        this.context = context;
        this.scheme = scheme;
        this.listener = listener;
        this.themeModeProvider = themeModeProvider;
    }

    public View buildView() {
        if (root != null) {
            applyTheme(scheme);
            return root;
        }

        root = new FrameLayout(context);
        root.setClickable(true);
        root.setFocusable(true);

        // Decorative low-alpha poster shapes behind content
        bgShapeTop = new M3eShapes.ExpressiveShapeView(
                context, M3eShapes.ShapeType.VERY_SUNNY, M3eColorScheme.withAlpha(scheme.primaryContainer, 110));
        bgShapeTop.setRotationDeg(18f);
        bgShapeTop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int topShapeSize = M3eComponents.dp(context, 280);
        FrameLayout.LayoutParams topShapeLp = new FrameLayout.LayoutParams(topShapeSize, topShapeSize);
        topShapeLp.gravity = Gravity.TOP | Gravity.END;
        topShapeLp.topMargin = -M3eComponents.dp(context, 86);
        topShapeLp.rightMargin = -M3eComponents.dp(context, 88);
        root.addView(bgShapeTop, topShapeLp);

        bgShapeBottom = new M3eShapes.ExpressiveShapeView(
                context, M3eShapes.ShapeType.COOKIE_4, M3eColorScheme.withAlpha(scheme.tertiaryContainer, 96));
        bgShapeBottom.setRotationDeg(-14f);
        bgShapeBottom.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int botShapeSize = M3eComponents.dp(context, 250);
        FrameLayout.LayoutParams botShapeLp = new FrameLayout.LayoutParams(botShapeSize, botShapeSize);
        botShapeLp.gravity = Gravity.BOTTOM | Gravity.START;
        botShapeLp.bottomMargin = -M3eComponents.dp(context, 78);
        botShapeLp.leftMargin = -M3eComponents.dp(context, 72);
        root.addView(bgShapeBottom, botShapeLp);

        scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);

        content = M3eComponents.col(context);
        content.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = M3eComponents.dp(context, 24);
        content.setPadding(hPad, topInsetPx + M3eComponents.dp(context, 36), hPad,
                bottomInsetPx + M3eComponents.dp(context, 24));

        // Brand mark in expressive shape
        brandMark = new M3eShapes.ExpressiveShapeView(
                context, M3eShapes.ShapeType.COOKIE_9, scheme.primaryContainer);
        brandMark.setLabel("TD", scheme.onPrimaryContainer, 24f);
        brandMark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams markLp = new LinearLayout.LayoutParams(
                M3eComponents.dp(context, 72), M3eComponents.dp(context, 72));
        markLp.bottomMargin = M3eComponents.dp(context, 22);
        content.addView(brandMark, markLp);

        titleView = M3eTypography.text(context, "TDTU Student", M3eTypography.Role.DISPLAY_MEDIUM, scheme.onBackground);
        content.addView(titleView, M3eComponents.matchWrap());

        subtitleView = M3eTypography.text(
                context,
                TdtuM3eStrings.get("login_subtitle"),
                M3eTypography.Role.BODY_LARGE,
                scheme.onSurfaceVariant
        );
        content.addView(subtitleView, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(context, 6), 0, M3eComponents.dp(context, 28)));

        // Error banner (hidden initially)
        errorBanner = M3eComponents.hRow(context);
        errorBanner.setPadding(M3eComponents.dp(context, 14), M3eComponents.dp(context, 12),
                M3eComponents.dp(context, 14), M3eComponents.dp(context, 12));
        errorBanner.setVisibility(View.GONE);
        errorBanner.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        errorIcon = new ImageView(context);
        errorIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        errorBanner.addView(errorIcon, M3eComponents.marginLp(
                M3eComponents.dp(context, 20), M3eComponents.dp(context, 20),
                0, 0, M3eComponents.dp(context, 10), 0));
        errorText = M3eTypography.text(context, "", M3eTypography.Role.BODY_MEDIUM, scheme.onErrorContainer);
        errorBanner.addView(errorText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(errorBanner, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(context, 18)));

        // MSSV input
        mssvLabel = M3eTypography.text(
                context, TdtuM3eStrings.get("login_mssv_label"), M3eTypography.Role.LABEL_LARGE, scheme.onSurface);
        content.addView(mssvLabel, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(context, 4), 0, 0, M3eComponents.dp(context, 8)));

        mssvBox = M3eComponents.hRow(context);
        mssvBox.setMinimumHeight(M3eComponents.dp(context, 56));
        mssvBox.setPadding(M3eComponents.dp(context, 18), M3eComponents.dp(context, 4),
                M3eComponents.dp(context, 14), M3eComponents.dp(context, 4));
        mssvInput = new EditText(context);
        mssvInput.setId(View.generateViewId());
        mssvLabel.setLabelFor(mssvInput.getId());
        mssvInput.setBackgroundColor(Color.TRANSPARENT);
        mssvInput.setSingleLine(true);
        mssvInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        mssvInput.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        mssvInput.setHint(TdtuM3eStrings.get("login_mssv_hint"));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mssvInput.setAutofillHints(View.AUTOFILL_HINT_USERNAME);
        }
        M3eTypography.apply(mssvInput, M3eTypography.Role.BODY_LARGE, scheme.onSurface);
        M3eTypography.applyTabular(mssvInput);
        String existingUser = TdtuM3eSession.getUsername();
        if (existingUser != null && !existingUser.isEmpty()) {
            mssvInput.setText(existingUser);
        }
        mssvBox.addView(mssvInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(mssvBox, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(context, 16)));

        // Password input
        passwordLabel = M3eTypography.text(
                context, TdtuM3eStrings.get("login_password_label"), M3eTypography.Role.LABEL_LARGE, scheme.onSurface);
        content.addView(passwordLabel, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(context, 4), 0, 0, M3eComponents.dp(context, 8)));

        passwordBox = M3eComponents.hRow(context);
        passwordBox.setMinimumHeight(M3eComponents.dp(context, 56));
        passwordBox.setPadding(M3eComponents.dp(context, 18), M3eComponents.dp(context, 4),
                M3eComponents.dp(context, 6), M3eComponents.dp(context, 4));
        passwordInput = new EditText(context);
        passwordInput.setId(View.generateViewId());
        passwordLabel.setLabelFor(passwordInput.getId());
        passwordInput.setBackgroundColor(Color.TRANSPARENT);
        passwordInput.setSingleLine(true);
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordInput.setTransformationMethod(PasswordTransformationMethod.getInstance());
        passwordInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        passwordInput.setHint(TdtuM3eStrings.get("login_password_hint"));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            passwordInput.setAutofillHints(View.AUTOFILL_HINT_PASSWORD);
        }
        M3eTypography.apply(passwordInput, M3eTypography.Role.BODY_LARGE, scheme.onSurface);
        passwordInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    attemptLogin();
                    return true;
                }
                return false;
            }
        });
        passwordBox.addView(passwordInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        eyeButton = new ImageView(context);
        int eyeSize = M3eComponents.dp(context, 48);
        int eyePad = M3eComponents.dp(context, 13);
        eyeButton.setPadding(eyePad, eyePad, eyePad, eyePad);
        eyeButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        eyeButton.setClickable(true);
        eyeButton.setFocusable(true);
        eyeButton.setContentDescription(TdtuM3eStrings.get("login_show_password"));
        eyeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePasswordVisibility();
            }
        });
        M3eMotion.attachSpringPress(eyeButton, 0.90f);
        passwordBox.addView(eyeButton, new LinearLayout.LayoutParams(eyeSize, eyeSize));
        content.addView(passwordBox, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(context, 24)));

        // Morphing 56dp pill Sign In button
        signInButton = new FrameLayout(context);
        signInButton.setMinimumHeight(M3eComponents.dp(context, 56));
        signInButton.setClickable(true);
        signInButton.setFocusable(true);
        signInBg = M3eShapes.roundedRectPx(scheme.primary, M3eComponents.dpF(context, 28f));
        signInButton.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onPrimary, 44)),
                signInBg,
                null
        ));
        M3eMotion.attachSpringCornerMorph(
                signInButton,
                signInBg,
                M3eComponents.dpF(context, 28f),
                M3eComponents.dpF(context, 16f),
                0.97f
        );
        signInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        LinearLayout signInContent = M3eComponents.hRow(context);
        signInContent.setGravity(Gravity.CENTER);
        signInLoader = new M3eComponents.MorphingLoadingView(context);
        signInLoader.setVisibility(View.GONE);
        signInContent.addView(signInLoader, M3eComponents.marginLp(
                M3eComponents.dp(context, 28), M3eComponents.dp(context, 28),
                0, 0, M3eComponents.dp(context, 10), 0));
        signInLabel = M3eTypography.text(
                context, TdtuM3eStrings.get("login_submit"), M3eTypography.Role.TITLE_MEDIUM, scheme.onPrimary);
        signInContent.addView(signInLabel, M3eComponents.wrapWrap());
        FrameLayout.LayoutParams sicLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sicLp.gravity = Gravity.CENTER;
        signInButton.addView(signInContent, sicLp);
        content.addView(signInButton, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(context, 56),
                0, 0, 0, M3eComponents.dp(context, 12)));

        // Tonal Guest pill button
        guestButton = M3eTypography.text(
                context,
                TdtuM3eStrings.get("login_continue_guest"),
                M3eTypography.Role.LABEL_LARGE,
                scheme.onSecondaryContainer
        );
        guestButton.setGravity(Gravity.CENTER);
        guestButton.setMinimumHeight(M3eComponents.dp(context, 48));
        guestButton.setPadding(M3eComponents.dp(context, 20), M3eComponents.dp(context, 12),
                M3eComponents.dp(context, 20), M3eComponents.dp(context, 12));
        guestButton.setClickable(true);
        guestButton.setFocusable(true);
        M3eMotion.attachSpringPress(guestButton, 0.96f);
        guestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (submitting) {
                    return;
                }
                hideKeyboard();
                TdtuM3eSession.setGuestMode(context, true);
                if (listener != null) {
                    listener.onContinueAsGuest();
                }
            }
        });
        content.addView(guestButton, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(context, 28)));

        // Quiet bottom quick toggles: Light/Dark & VI/EN
        LinearLayout bottomRow = M3eComponents.hRow(context);
        bottomRow.setGravity(Gravity.CENTER);

        themeChip = M3eComponents.hRow(context);
        themeChip.setGravity(Gravity.CENTER);
        themeChip.setMinimumHeight(M3eComponents.dp(context, 48));
        themeChip.setPadding(M3eComponents.dp(context, 16), M3eComponents.dp(context, 8),
                M3eComponents.dp(context, 16), M3eComponents.dp(context, 8));
        themeChip.setClickable(true);
        themeChip.setFocusable(true);
        themeChipIcon = new ImageView(context);
        themeChip.addView(themeChipIcon, M3eComponents.marginLp(
                M3eComponents.dp(context, 18), M3eComponents.dp(context, 18),
                0, 0, M3eComponents.dp(context, 6), 0));
        themeChipLabel = M3eTypography.text(context, "", M3eTypography.Role.LABEL_MEDIUM, scheme.onSurfaceVariant);
        themeChip.addView(themeChipLabel, M3eComponents.wrapWrap());
        M3eMotion.attachSpringPress(themeChip, 0.95f);
        themeChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nextMode = scheme.isDark ? M3eColorScheme.MODE_LIGHT : M3eColorScheme.MODE_DARK;
                if (themeModeProvider != null) {
                    themeModeProvider.setThemeMode(nextMode);
                }
                if (listener != null) {
                    listener.onThemeOrLangChanged();
                }
            }
        });
        bottomRow.addView(themeChip, M3eComponents.marginLp(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, M3eComponents.dp(context, 10), 0));

        langChip = M3eComponents.hRow(context);
        langChip.setGravity(Gravity.CENTER);
        langChip.setMinimumHeight(M3eComponents.dp(context, 48));
        langChip.setPadding(M3eComponents.dp(context, 16), M3eComponents.dp(context, 8),
                M3eComponents.dp(context, 16), M3eComponents.dp(context, 8));
        langChip.setClickable(true);
        langChip.setFocusable(true);
        langChipLabel = M3eTypography.text(context, "", M3eTypography.Role.LABEL_MEDIUM, scheme.onSurfaceVariant);
        langChip.addView(langChipLabel, M3eComponents.wrapWrap());
        M3eMotion.attachSpringPress(langChip, 0.95f);
        langChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nextLang = TdtuM3eStrings.isVietnamese()
                        ? TdtuM3eStrings.LANG_EN : TdtuM3eStrings.LANG_VI;
                TdtuM3eSession.setLanguage(context, nextLang);
                TdtuM3eStrings.setLanguage(nextLang);
                refreshCopy();
                if (listener != null) {
                    listener.onThemeOrLangChanged();
                }
            }
        });
        bottomRow.addView(langChip, M3eComponents.wrapWrap());

        content.addView(bottomRow, M3eComponents.matchWrap());

        scrollView.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scrollView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        applyTheme(scheme);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    if (insets != null) {
                        int ime = 0;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            ime = Api30ImeInsets.bottom(insets);
                        } else {
                            ime = insets.getSystemWindowInsetBottom();
                        }
                        if (ime != imeBottomInsetPx) {
                            imeBottomInsetPx = Math.max(0, ime);
                            applyContentPadding();
                            scrollFocusedFieldIntoView();
                        }
                    }
                    return insets;
                }
            });
        }
        View.OnFocusChangeListener focusScroller = new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    scrollFocusedFieldIntoView();
                }
            }
        };
        mssvInput.setOnFocusChangeListener(focusScroller);
        passwordInput.setOnFocusChangeListener(focusScroller);
        brandMark.startSlowSpin(38000L);
        return root;
    }

    public void setInsets(int topPx, int bottomPx) {
        this.topInsetPx = Math.max(0, topPx);
        this.bottomInsetPx = Math.max(0, bottomPx);
        applyContentPadding();
        if (imeBottomInsetPx > 0) {
            scrollFocusedFieldIntoView();
        }
    }

    private void applyContentPadding() {
        if (content != null) {
            int hPad = M3eComponents.dp(context, 24);
            int effectiveBottom = Math.max(bottomInsetPx, imeBottomInsetPx);
            content.setPadding(hPad, topInsetPx + M3eComponents.dp(context, 36), hPad,
                    effectiveBottom + M3eComponents.dp(context, 24));
        }
    }

    private void scrollFocusedFieldIntoView() {
        if (scrollView == null) {
            return;
        }
        scrollView.post(new Runnable() {
            @Override
            public void run() {
                if (scrollView == null || signInButton == null) {
                    return;
                }
                View target = (passwordInput != null && passwordInput.hasFocus())
                        ? signInButton
                        : ((mssvInput != null && mssvInput.hasFocus()) ? mssvBox : null);
                if (target != null) {
                    int y = Math.max(0, target.getBottom() - scrollView.getHeight()
                            + Math.max(bottomInsetPx, imeBottomInsetPx)
                            + M3eComponents.dp(context, 36));
                    scrollView.smoothScrollTo(0, y);
                }
            }
        });
    }

    public void applyTheme(M3eColorScheme newScheme) {
        if (newScheme == null) {
            return;
        }
        this.scheme = newScheme;
        if (root == null) {
            return;
        }
        root.setBackgroundColor(scheme.background);
        bgShapeTop.setFillColor(M3eColorScheme.withAlpha(scheme.primaryContainer, scheme.isDark ? 92 : 140));
        bgShapeBottom.setFillColor(M3eColorScheme.withAlpha(scheme.tertiaryContainer, scheme.isDark ? 82 : 120));

        brandMark.setFillColor(scheme.primaryContainer);
        brandMark.setLabel("TD", scheme.onPrimaryContainer, 24f);

        titleView.setTextColor(scheme.onBackground);
        subtitleView.setTextColor(scheme.onSurfaceVariant);

        mssvLabel.setTextColor(scheme.onSurface);
        passwordLabel.setTextColor(scheme.onSurface);

        mssvBox.setBackground(M3eShapes.roundedRectWithStroke(
                context, scheme.surfaceContainerHigh, 20f, scheme.outlineVariant, 1f));
        mssvInput.setTextColor(scheme.onSurface);
        mssvInput.setHintTextColor(scheme.onSurfaceVariant);

        passwordBox.setBackground(M3eShapes.roundedRectWithStroke(
                context, scheme.surfaceContainerHigh, 20f, scheme.outlineVariant, 1f));
        passwordInput.setTextColor(scheme.onSurface);
        passwordInput.setHintTextColor(scheme.onSurfaceVariant);

        eyeButton.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 28)),
                null,
                M3eShapes.pill(Color.WHITE)
        ));
        updateEyeIcon();

        errorBanner.setBackground(M3eShapes.roundedRect(context, scheme.errorContainer, 18f));
        errorIcon.setImageDrawable(M3eIcons.get(context, M3eIcons.Icon.ERROR, 20f, scheme.onErrorContainer));
        errorText.setTextColor(scheme.onErrorContainer);

        signInBg.setColor(scheme.primary);
        signInLabel.setTextColor(scheme.onPrimary);
        signInLoader.setColors(M3eColorScheme.withAlpha(scheme.onPrimary, 54), scheme.onPrimary);

        guestButton.setTextColor(scheme.onSecondaryContainer);
        guestButton.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 34)),
                M3eShapes.pill(scheme.secondaryContainer),
                M3eShapes.pill(Color.WHITE)
        ));

        int chipRip = M3eColorScheme.withAlpha(scheme.onSurface, 28);
        themeChip.setBackground(new RippleDrawable(
                ColorStateList.valueOf(chipRip),
                M3eShapes.pillWithStroke(context, scheme.surfaceContainer, scheme.outlineVariant, 1f),
                M3eShapes.pill(Color.WHITE)
        ));
        themeChipIcon.setImageDrawable(M3eIcons.get(
                context,
                scheme.isDark ? M3eIcons.Icon.SUN : M3eIcons.Icon.MOON,
                16f,
                scheme.onSurfaceVariant
        ));
        themeChipLabel.setTextColor(scheme.onSurfaceVariant);

        langChip.setBackground(new RippleDrawable(
                ColorStateList.valueOf(chipRip),
                M3eShapes.pillWithStroke(context, scheme.surfaceContainer, scheme.outlineVariant, 1f),
                M3eShapes.pill(Color.WHITE)
        ));
        langChipLabel.setTextColor(scheme.onSurfaceVariant);

        refreshCopy();
    }

    public void showErrorMessage(String message) {
        String err = sanitizeErrorMessage(message);
        if (errorBanner == null) {
            return;
        }
        if (err.isEmpty()) {
            errorBanner.setVisibility(View.GONE);
        } else {
            errorText.setText(err);
            errorBanner.setVisibility(View.VISIBLE);
        }
    }

    private static String sanitizeErrorMessage(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if (s.isEmpty()) {
            return "";
        }
        if (s.indexOf('<') >= 0 && s.indexOf('>') > s.indexOf('<')) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    s = Html.fromHtml(s, Html.FROM_HTML_MODE_COMPACT).toString();
                } else {
                    s = Html.fromHtml(s).toString();
                }
            } catch (Throwable ignored) {
                s = s.replaceAll("<[^>]*>", " ");
            }
        }
        s = s.replaceAll("\\s+", " ").trim();
        if (s.length() > 220) {
            s = s.substring(0, 217) + "...";
        }
        return s;
    }

    public void resetForDisplay() {
        loginGeneration++;
        passwordVisible = false;
        if (mssvInput != null) {
            mssvInput.setText("");
        }
        if (passwordInput != null) {
            passwordInput.setText("");
            applyPasswordVisibilityState(false);
        }
        if (signInButton != null) {
            setSubmitting(false);
        } else {
            submitting = false;
        }
        showErrorMessage("");
        refreshCopy();
    }

    public void stopAnimations() {
        loginGeneration++;
        if (brandMark != null) {
            brandMark.stopSpin();
        }
        if (signInLoader != null) {
            signInLoader.setVisibility(View.GONE);
        }
        if (signInButton != null && submitting) {
            setSubmitting(false);
        } else {
            submitting = false;
        }
    }

    private void refreshCopy() {
        if (subtitleView == null) {
            return;
        }
        subtitleView.setText(TdtuM3eStrings.get("login_subtitle"));
        mssvLabel.setText(TdtuM3eStrings.get("login_mssv_label"));
        mssvInput.setHint(TdtuM3eStrings.get("login_mssv_hint"));
        passwordLabel.setText(TdtuM3eStrings.get("login_password_label"));
        passwordInput.setHint(TdtuM3eStrings.get("login_password_hint"));
        eyeButton.setContentDescription(TdtuM3eStrings.get(
                passwordVisible ? "login_hide_password" : "login_show_password"));
        signInLabel.setText(TdtuM3eStrings.get(submitting ? "login_submitting" : "login_submit"));
        guestButton.setText(TdtuM3eStrings.get("login_continue_guest"));
        themeChipLabel.setText(scheme.isDark
                ? TdtuM3eStrings.get("me_theme_light")
                : TdtuM3eStrings.get("me_theme_dark"));
        langChipLabel.setText(TdtuM3eStrings.isVietnamese() ? "VI · Tiếng Việt" : "EN · English");
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        applyPasswordVisibilityState(true);
    }

    private void applyPasswordVisibilityState(boolean preserveSelection) {
        if (passwordInput == null) {
            return;
        }
        int sel = preserveSelection ? passwordInput.getSelectionEnd() : -1;
        if (passwordVisible) {
            passwordInput.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            passwordInput.setTransformationMethod(null);
        } else {
            passwordInput.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            passwordInput.setTransformationMethod(PasswordTransformationMethod.getInstance());
        }
        passwordInput.setTypeface(M3eTypography.typeface(400));
        if (preserveSelection && sel >= 0 && sel <= passwordInput.length()) {
            passwordInput.setSelection(sel);
        }
        updateEyeIcon();
        if (eyeButton != null) {
            eyeButton.setContentDescription(TdtuM3eStrings.get(
                    passwordVisible ? "login_hide_password" : "login_show_password"));
        }
    }

    private void updateEyeIcon() {
        if (eyeButton != null) {
            eyeButton.setImageDrawable(M3eIcons.get(
                    context,
                    passwordVisible ? M3eIcons.Icon.EYE_OFF : M3eIcons.Icon.EYE,
                    20f,
                    scheme.onSurfaceVariant
            ));
        }
    }

    private void setSubmitting(boolean busy) {
        this.submitting = busy;
        signInButton.setEnabled(!busy);
        guestButton.setEnabled(!busy);
        mssvInput.setEnabled(!busy);
        passwordInput.setEnabled(!busy);
        signInLoader.setVisibility(busy ? View.VISIBLE : View.GONE);
        signInLabel.setText(TdtuM3eStrings.get(busy ? "login_submitting" : "login_submit"));
        signInButton.setAlpha(busy ? 0.90f : 1.0f);
    }

    private void attemptLogin() {
        if (submitting) {
            return;
        }
        String mssv = mssvInput.getText() != null ? mssvInput.getText().toString().trim() : "";
        String pass = passwordInput.getText() != null ? passwordInput.getText().toString() : "";
        if (TextUtils.isEmpty(mssv) || TextUtils.isEmpty(pass)) {
            showErrorMessage(TdtuM3eStrings.get("login_error_empty"));
            return;
        }
        showErrorMessage("");
        hideKeyboard();
        setSubmitting(true);

        final int gen = ++loginGeneration;
        TdtuM3eApiClient.getInstance(context).login(mssv, pass, new TdtuM3eApiClient.Callback<ApiResult<LoginResult>>() {
            @Override
            public void onResult(ApiResult<LoginResult> result) {
                if (gen != loginGeneration) {
                    return;
                }
                setSubmitting(false);
                if (result != null && result.ok && result.data != null && result.data.success) {
                    passwordVisible = false;
                    passwordInput.setText("");
                    applyPasswordVisibilityState(false);
                    TdtuM3eSession.setGuestMode(context, false);
                    if (listener != null) {
                        listener.onLoginSuccess();
                    }
                    return;
                }
                String msg = (result != null && result.data != null && !result.data.message.isEmpty())
                        ? result.data.message
                        : (result != null && !result.errorMessage.isEmpty()
                        ? result.errorMessage
                        : TdtuM3eStrings.get("login_error_failed"));
                showErrorMessage(msg);
            }
        });
    }

    private void hideKeyboard() {
        try {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && root != null) {
                imm.hideSoftInputFromWindow(root.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30ImeInsets {
        private Api30ImeInsets() {
        }

        static int bottom(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.ime()).bottom;
        }
    }
}
