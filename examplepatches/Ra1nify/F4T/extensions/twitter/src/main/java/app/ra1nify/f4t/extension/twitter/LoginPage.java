package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.HarpyLoginTransport;

/**
 * Harpy-native login page. Collects credentials in the Harpy shell and drives the
 * host OCF task protocol through StockLoginClient / HarpyLoginTransport; no stock
 * login Activity or WebView OAuth API key is used.
 */
final class LoginPage {

    interface Host {
        void onLoginSuccess(StockLoginClient.LoginAccount account);

        default void onCancel() {
        }

        default void onOpenStockLogin() {
        }
    }

    private interface JsCaptureListener {
        void onSuccess(String result);

        void onFailure(String message);
    }

    private final Activity activity;
    private final Host host;
    private final HarpyTheme theme;
    private final int statusBarHeightPx;
    private final int navBarHeightPx;
    private final boolean addMode;
    private final boolean canCancel;

    private final FrameLayout rootView;
    private final ScrollView scrollView;
    private final LinearLayout flowContainer;
    private StockLoginClient client;
    private StockLoginClient.LoginStep currentStep;
    private WebView jsWebView;
    private String pendingJsResult = "";
    private SignupMediaPicker mediaPicker;
    private final Map<String, File> signupMediaFiles = new HashMap<>();
    private File pickedAvatarFile;
    private File pickedBannerFile;
    private String pickedAvatarStepId = "";
    private String pickedBannerStepId = "";
    private boolean destroyed;

    private static final class MediaUploadTask {
        final File file;
        final boolean banner;

        MediaUploadTask(File file, boolean banner) {
            this.file = file;
            this.banner = banner;
        }
    }

    LoginPage(Activity activity, Host host, HarpyTheme theme,
              int statusBarHeightPx, int navBarHeightPx,
              boolean addMode, boolean canCancel) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.statusBarHeightPx = statusBarHeightPx;
        this.navBarHeightPx = navBarHeightPx;
        this.addMode = addMode;
        this.canCancel = canCancel;

        rootView = new FrameLayout(activity);
        rootView.setBackground(buildBackground());

        scrollView = new ScrollView(activity);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        rootView.addView(scrollView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24), statusBarHeightPx + dp(24), dp(24), navBarHeightPx + dp(24));
        scrollView.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (canCancel) {
            TextView cancel = new TextView(activity);
            cancel.setText(HarpyI18n.t("common.cancel", "cancel"));
            cancel.setTextSize(15);
            cancel.setTypeface(Fonts.openSans(activity, false));
            cancel.setTextColor(theme.accent);
            cancel.setPadding(dp(8), dp(4), dp(8), dp(4));
            cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (client != null) client.cancel();
                    if (host != null) host.onCancel();
                }
            });
            LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cancelParams.gravity = Gravity.END;
            cancelParams.bottomMargin = dp(6);
            content.addView(cancel, cancelParams);
        }

        content.addView(buildLogoView(72), centeredParams(0));

        TextView title = new TextView(activity);
        title.setText("Harpy");
        title.setTextSize(30);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        content.addView(title, topParams(dp(18)));

        TextView subtitle = new TextView(activity);
        subtitle.setText(addMode
                ? HarpyI18n.t("login.subtitle_add", "sign in to another X account")
                : HarpyI18n.t("login.subtitle", "sign in with your X account"));
        subtitle.setTextSize(15);
        subtitle.setTypeface(Fonts.openSans(activity, false));
        subtitle.setTextColor(theme.subtext);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle, topParams(dp(6)));

        flowContainer = new LinearLayout(activity);
        flowContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(flowContainer, topParams(dp(28)));

        TextView footer = new TextView(activity);
        footer.setText(HarpyI18n.t("login.footer",
                "your session stays in X on this device"));
        footer.setTextSize(12);
        footer.setTypeface(Fonts.openSans(activity, false));
        footer.setTextColor(theme.subtext);
        footer.setGravity(Gravity.CENTER);
        footer.setAlpha(0.8f);
        content.addView(footer, topParams(dp(24)));
    }

    View getView() {
        return rootView;
    }

    void startFlow() {
        if (destroyed || activity.isFinishing() || activity.isDestroyed()) return;
        clearJsWebView();
        pendingJsResult = "";
        signupMediaFiles.clear();
        pickedAvatarFile = null;
        pickedBannerFile = null;
        pickedAvatarStepId = "";
        pickedBannerStepId = "";
        if (client != null) client.cancel();
        client = new StockLoginClient(activity);
        currentStep = null;
        showLoading(HarpyI18n.t("login.connecting", "connecting to X..."));
        BackendInstaller.ensureInstalled();
        Object callFactory = HarpyLoginTransport.resolveCallFactory();
        if (callFactory == null) {
            showError("login transport unavailable (host X network not ready)", false);
            return;
        }
        client.start(callFactory, new StockLoginClient.Callback() {
            @Override
            public void onStep(final StockLoginClient.LoginStep step) {
                if (destroyed || activity.isFinishing()) return;
                showStep(step);
            }

            @Override
            public void onSuccess(StockLoginClient.LoginAccount account) {
                if (destroyed || activity.isFinishing()) return;
                showLoading(HarpyI18n.t("login.signing_in", "signing in..."));
                host.onLoginSuccess(account);
            }

            @Override
            public void onError(String message, boolean retryable) {
                if (destroyed || activity.isFinishing()) return;
                showError(message, retryable);
            }
        });
    }

    void destroy() {
        destroyed = true;
        clearJsWebView();
        if (mediaPicker != null) {
            mediaPicker.destroy();
            mediaPicker = null;
        }
        if (client != null) {
            client.cancel();
            client = null;
        }
    }

    void showActivationFailure(String message, final Runnable retryAction) {
        if (destroyed) return;
        clearJsWebView();
        flowContainer.removeAllViews();
        TextView error = new TextView(activity);
        error.setText(isEmpty(message)
                ? HarpyI18n.t("login.account_not_ready", "account session is not ready yet")
                : message);
        error.setTextSize(14);
        error.setTypeface(Fonts.openSans(activity, false));
        error.setTextColor(theme.error);
        error.setGravity(Gravity.CENTER);
        error.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        error.setBackground(bg);
        flowContainer.addView(error, new LinearLayout.LayoutParams(-1, -2));

        TextView retry = buildPrimaryButton(HarpyI18n.t("login.retry", "try again"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (destroyed) return;
                        showLoading(HarpyI18n.t("login.preparing_account",
                                "preparing account..."));
                        if (retryAction != null) retryAction.run();
                    }
                });
        flowContainer.addView(retry, topParams(dp(16)));
        if (canCancel) {
            TextView cancel = buildSecondaryButton(
                    HarpyI18n.t("common.cancel", "cancel"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (host != null) host.onCancel();
                        }
                    });
            flowContainer.addView(cancel, topParams(dp(10)));
        } else {
            TextView restart = buildSecondaryButton(
                    HarpyI18n.t("login.start_over", "start over"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            startFlow();
                        }
                    });
            flowContainer.addView(restart, topParams(dp(10)));
        }
    }

    boolean onActivityResult(int requestCode, int resultCode, Intent data) {
        return mediaPicker != null
                && mediaPicker.onActivityResult(requestCode, resultCode, data);
    }

    // ---- rendering ----

    private void showLoading(String message) {
        if (destroyed) return;
        clearJsWebView();
        flowContainer.removeAllViews();
        ProgressBar bar = new ProgressBar(activity);
        bar.setIndeterminate(true);
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            bar.setIndeterminateTintList(ColorStateList.valueOf(theme.accent));
        }
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(36), dp(36));
        bp.gravity = Gravity.CENTER_HORIZONTAL;
        bp.topMargin = dp(12);
        flowContainer.addView(bar, bp);

        TextView label = new TextView(activity);
        label.setText(message != null ? message : "");
        label.setTextSize(14);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.subtext);
        label.setGravity(Gravity.CENTER);
        flowContainer.addView(label, topParams(dp(14)));
    }

    private void showError(String message, final boolean retryable) {
        if (destroyed) return;
        clearJsWebView();
        flowContainer.removeAllViews();
        TextView error = new TextView(activity);
        error.setText(message != null && !message.isEmpty()
                ? message : HarpyI18n.t("login.error_generic", "login failed"));
        error.setTextSize(14);
        error.setTypeface(Fonts.openSans(activity, false));
        error.setTextColor(theme.error);
        error.setGravity(Gravity.CENTER);
        error.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        error.setBackground(bg);
        flowContainer.addView(error, new LinearLayout.LayoutParams(-1, -2));

        TextView retry = buildPrimaryButton(HarpyI18n.t("login.retry", "try again"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (retryable && client != null) {
                            showLoading(HarpyI18n.t("login.connecting", "connecting to X..."));
                            client.retry();
                        } else {
                            startFlow();
                        }
                    }
                });
        flowContainer.addView(retry, topParams(dp(16)));

        TextView restart = buildSecondaryButton(HarpyI18n.t("login.start_over", "start over"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startFlow();
                    }
                });
        flowContainer.addView(restart, topParams(dp(8)));

        TextView stockLogin = buildSecondaryButton(
                HarpyI18n.t("login.stock_login_fallback", "sign in with original X"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onOpenStockLogin();
                    }
                });
        flowContainer.addView(stockLogin, topParams(dp(8)));
    }

    private void showStep(StockLoginClient.LoginStep step) {
        if (destroyed) return;
        currentStep = step;
        clearJsWebView();
        pendingJsResult = "";
        flowContainer.removeAllViews();
        String kind = step.kind != null ? step.kind : "";
        String titleText = step.title;
        if (titleText == null || titleText.isEmpty()) titleText = defaultTitle(kind);
        if (titleText != null && !titleText.isEmpty()) {
            TextView title = new TextView(activity);
            title.setText(titleText);
            title.setTextSize(22);
            title.setTypeface(Fonts.comfortaaLight(activity));
            title.setTextColor(theme.text);
            title.setGravity(Gravity.CENTER);
            flowContainer.addView(title, new LinearLayout.LayoutParams(-1, -2));
        }
        if (step.subtitle != null && !step.subtitle.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(step.subtitle);
            sub.setTextSize(14);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            sub.setGravity(Gravity.CENTER);
            sub.setLineSpacing(0f, 1.2f);
            sub.setPadding(dp(6), 0, dp(6), 0);
            flowContainer.addView(sub, topParams(dp(8)));
        }

        if (isInputKind(kind)) {
            showInputStep(step, kind);
        } else if ("cta".equals(kind)) {
            showCtaStep(step);
        } else if ("alert_dialog".equals(kind)) {
            showAlertStep(step);
        } else if ("choice_selection".equals(kind)) {
            showChoiceStep(step);
        } else if ("action_list".equals(kind)) {
            showActionListStep(step);
        } else if ("one_tap".equals(kind)) {
            showOneTapStep(step);
        } else if ("sign_up".equals(kind)) {
            showSignupStep(step);
        } else if ("sign_up_review".equals(kind)) {
            showSignupReviewStep(step);
        } else if ("enter_date".equals(kind)) {
            showDateStep(step);
        } else if ("select_avatar".equals(kind) || "select_banner".equals(kind)
                || "upload_media".equals(kind)) {
            showMediaStep(step, kind);
        } else if ("user_recommendations_list".equals(kind)
                || "user_recommendations_urt".equals(kind)) {
            showRecommendationsStep(step, kind);
        } else if ("contacts_live_sync_permission_prompt".equals(kind)
                || "in_app_notification".equals(kind)) {
            showPromptStep(step, kind);
        } else if ("single_sign_on".equals(kind)) {
            showSingleSignOnStep(step);
        } else if ("js_instrumentation".equals(kind)) {
            showJsInstrumentationStep(step);
        } else {
            showError("unsupported login step: " + kind, false);
        }
    }

    private boolean isInputKind(String kind) {
        return "enter_username".equals(kind)
                || "enter_password".equals(kind)
                || "enter_email".equals(kind)
                || "enter_phone".equals(kind)
                || "enter_text".equals(kind)
                || "email_verification".equals(kind)
                || "phone_verification".equals(kind);
    }

    private String defaultTitle(String kind) {
        if ("enter_username".equals(kind)) {
            return HarpyI18n.t("login.title_identifier", "sign in with X");
        }
        if ("enter_password".equals(kind)) {
            return HarpyI18n.t("login.title_password", "enter your password");
        }
        if ("enter_email".equals(kind)) {
            return HarpyI18n.t("login.title_email", "add your email");
        }
        if ("enter_phone".equals(kind)) {
            return HarpyI18n.t("login.title_phone", "add your phone number");
        }
        if ("enter_text".equals(kind) || "email_verification".equals(kind)
                || "phone_verification".equals(kind)) {
            return HarpyI18n.t("login.title_code", "verification");
        }
        if ("sign_up".equals(kind)) {
            return HarpyI18n.t("login.signup_title", "create your account");
        }
        if ("sign_up_review".equals(kind)) {
            return HarpyI18n.t("login.signup_review", "review your account");
        }
        if ("enter_date".equals(kind)) {
            return HarpyI18n.t("login.title_date", "date of birth");
        }
        if ("select_avatar".equals(kind)) {
            return HarpyI18n.t("login.title_avatar", "profile photo");
        }
        if ("select_banner".equals(kind)) {
            return HarpyI18n.t("login.title_banner", "header image");
        }
        if ("upload_media".equals(kind)) {
            return HarpyI18n.t("login.title_upload_media", "profile photo");
        }
        if ("user_recommendations_list".equals(kind)
                || "user_recommendations_urt".equals(kind)) {
            return HarpyI18n.t("login.recommendations_title", "follow recommendations");
        }
        if ("contacts_live_sync_permission_prompt".equals(kind)) {
            return HarpyI18n.t("login.contacts_title", "sync contacts");
        }
        if ("single_sign_on".equals(kind)) {
            return HarpyI18n.t("login.sso_title", "social sign in");
        }
        return "";
    }

    private void showInputStep(final StockLoginClient.LoginStep step, final String kind) {
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setTextSize(16);
        input.setTypeface(Fonts.openSans(activity, false));
        input.setTextColor(theme.text);
        input.setHintTextColor(theme.subtext);
        input.setBackground(inputBackground());
        input.setPadding(dp(16), dp(14), dp(16), dp(14));
        input.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);

        String hint;
        if ("enter_username".equals(kind)) {
            hint = HarpyI18n.t("login.username_hint", "username, email or phone");
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        } else if ("enter_password".equals(kind)) {
            hint = HarpyI18n.t("login.password_hint", "password");
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            input.setTransformationMethod(PasswordTransformationMethod.getInstance());
        } else if ("enter_email".equals(kind)) {
            hint = HarpyI18n.t("login.email_hint", "email");
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        } else if ("enter_phone".equals(kind)) {
            hint = HarpyI18n.t("login.phone_hint", "phone number");
            input.setInputType(InputType.TYPE_CLASS_PHONE);
        } else if ("enter_text".equals(kind) || "email_verification".equals(kind)) {
            hint = !isEmpty(step.hint) ? step.hint
                    : HarpyI18n.t("login.code_hint", "enter code");
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        } else {
            hint = !isEmpty(step.hint) ? step.hint
                    : HarpyI18n.t("login.code_hint", "verification code");
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
        }
        if (!isEmpty(step.hint) && !"enter_text".equals(kind)
                && !"email_verification".equals(kind)
                && !"phone_verification".equals(kind)) {
            hint = step.hint;
        }
        input.setHint(hint);
        if (!isEmpty(step.prefill)) input.setText(step.prefill);
        if (step.maxLength > 0) {
            android.text.InputFilter[] filters = new android.text.InputFilter[]{
                    new android.text.InputFilter.LengthFilter(step.maxLength)
            };
            input.setFilters(filters);
        }
        flowContainer.addView(input, topParams(dp(18)));

        final EditText field = input;
        final TextView error = new TextView(activity);
        error.setTextSize(13);
        error.setTypeface(Fonts.openSans(activity, false));
        error.setTextColor(theme.error);
        error.setVisibility(View.GONE);
        flowContainer.addView(error, topParams(dp(8)));

        String nextLabel = step.nextLink != null && !isEmpty(step.nextLink.label)
                ? step.nextLink.label : HarpyI18n.t("login.next", "next");
        TextView submit = buildPrimaryButton(nextLabel, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String value = field.getText() != null ? field.getText().toString().trim() : "";
                if (value.isEmpty()) {
                    error.setText(HarpyI18n.t("login.enter_value", "enter a value to continue"));
                    error.setVisibility(View.VISIBLE);
                    return;
                }
                submitInput(step, kind, value, step.nextLink);
            }
        });
        flowContainer.addView(submit, topParams(dp(18)));

        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || actionId == EditorInfo.IME_ACTION_NEXT) {
                    submit.performClick();
                    return true;
                }
                return false;
            }
        });

        if (step.skipLink != null && !isEmpty(step.skipLink.id)) {
            String skipLabel = !isEmpty(step.skipLink.label)
                    ? step.skipLink.label : HarpyI18n.t("login.skip", "skip");
            TextView skip = buildSecondaryButton(skipLabel, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    submitInput(step, kind, null, step.skipLink);
                }
            });
            flowContainer.addView(skip, topParams(dp(10)));
        }
    }

    private void submitInput(StockLoginClient.LoginStep step, String kind,
                             String value, StockLoginClient.LoginLink link) {
        try {
            JSONObject fields = new JSONObject();
            String linkId = link != null && link.id != null ? link.id : "";
            if (isEmpty(linkId)) {
                showError("login step is missing a link; start over", false);
                return;
            }
            boolean objectLink = "enter_email".equals(kind) || "enter_phone".equals(kind)
                    || "phone_verification".equals(kind);
            if (objectLink) {
                JSONObject linkObj = new JSONObject();
                linkObj.put("link", linkId);
                fields.put("link", linkObj);
            } else {
                fields.put("link", linkId);
            }
            if ("enter_username".equals(kind)) {
                if (value != null) fields.put("username", value);
            } else if ("enter_password".equals(kind)) {
                if (value != null) fields.put("password", value);
            } else if ("enter_email".equals(kind)) {
                if (value != null) fields.put("email", value);
                fields.put("discoverability_value", false);
            } else if ("enter_phone".equals(kind)) {
                if (value != null) fields.put("phone_number", value);
                if (!isEmpty(step.countryCode)) fields.put("country_code", step.countryCode);
            } else if ("enter_text".equals(kind)) {
                if (value != null) fields.put("text", value);
            } else if ("email_verification".equals(kind)) {
                if (isEmpty(step.email)) {
                    showError("could not resolve the email address; start over", false);
                    return;
                }
                fields.put("code", value != null ? value : "");
                fields.put("email", step.email);
            } else if ("phone_verification".equals(kind)) {
                fields.put("code", value != null ? value : "");
                if (!isEmpty(step.phone)) fields.put("normalized_phone", step.phone);
            }
            if (client == null) return;
            showLoading(HarpyI18n.t("login.signing_in", "signing in..."));
            client.submit(kind, step.subtaskId, fields, link);
        } catch (Throwable t) {
            showError("login input failed: " + t.getMessage(), false);
        }
    }

    private void showCtaStep(final StockLoginClient.LoginStep step) {
        if (step.actions.isEmpty()) {
            showError("login step had no available actions", false);
            return;
        }
        int shown = 0;
        for (int i = 0; i < step.actions.size(); i++) {
            final StockLoginClient.LoginAction action = step.actions.get(i);
            if (action == null || action.link == null
                    || isEmpty(action.link.id)) continue;
            String label = !isEmpty(action.label) ? action.label
                    : (!isEmpty(action.link.label) ? action.link.label
                    : HarpyI18n.t("login.continue", "continue"));
            TextView button = shown == 0
                    ? buildPrimaryButton(label, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            submitLinkStep(step, "cta", action.link);
                        }
                    })
                    : buildSecondaryButton(label, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            submitLinkStep(step, "cta", action.link);
                        }
                    });
            flowContainer.addView(button, topParams(shown == 0 ? dp(18) : dp(10)));
            shown++;
        }
        if (shown == 0) showError("login step had no available actions", false);
    }

    private void showAlertStep(final StockLoginClient.LoginStep step) {
        String label = step.nextLink != null && !isEmpty(step.nextLink.label)
                ? step.nextLink.label : HarpyI18n.t("common.ok", "ok");
        TextView button = buildPrimaryButton(label, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (step.nextLink == null) {
                    startFlow();
                } else {
                    submitLinkStep(step, "alert_dialog", step.nextLink);
                }
            }
        });
        flowContainer.addView(button, topParams(dp(18)));
    }

    private void submitLinkStep(final StockLoginClient.LoginStep step, String kind,
                                final StockLoginClient.LoginLink link) {
        try {
            JSONObject fields = new JSONObject();
            String linkId = link != null && link.id != null ? link.id : "";
            if (isEmpty(linkId)) {
                showError("login step is missing a link; start over", false);
                return;
            }
            if ("action_list".equals(kind)) {
                JSONObject linkObj = new JSONObject();
                linkObj.put("link", linkId);
                fields.put("link", linkObj);
            } else {
                fields.put("link", linkId);
            }
            if (client == null) return;
            showLoading(HarpyI18n.t("login.continuing", "continuing..."));
            client.submit(kind, step.subtaskId, fields, link);
        } catch (Throwable t) {
            showError("login step failed: " + t.getMessage(), false);
        }
    }

    private void showChoiceStep(final StockLoginClient.LoginStep step) {
        if (step.options.isEmpty()) {
            showError("login step had no choices", false);
            return;
        }
        int shown = 0;
        for (int i = 0; i < step.options.size(); i++) {
            final StockLoginClient.LoginOption option = step.options.get(i);
            if (option == null || isEmpty(option.id)) continue;
            String label = !isEmpty(option.label) ? option.label : option.id;
            TextView button = buildSecondaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        String linkId = step.nextLink != null && step.nextLink.id != null
                                ? step.nextLink.id : "";
                        if (isEmpty(linkId)) {
                            showError("login step is missing a link; start over", false);
                            return;
                        }
                        JSONObject fields = new JSONObject();
                        fields.put("link", linkId);
                        JSONArray selected = new JSONArray();
                        selected.put(option.id);
                        fields.put("selected_choices", selected);
                        fields.put("primary_choice", option.id);
                        if (client == null) return;
                        showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                        client.submit("choice_selection", step.subtaskId, fields,
                                step.nextLink);
                    } catch (Throwable t) {
                        showError("choice selection failed: " + t.getMessage(), false);
                    }
                }
            });
            flowContainer.addView(button, topParams(shown == 0 ? dp(18) : dp(10)));
            shown++;
        }
        if (step.skipLink != null && !isEmpty(step.skipLink.id)) {
            String skipLabel = !isEmpty(step.skipLink.label)
                    ? step.skipLink.label : HarpyI18n.t("login.skip", "skip");
            TextView skip = buildSecondaryButton(skipLabel, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        JSONObject fields = new JSONObject();
                        fields.put("link", step.skipLink.id);
                        if (client == null) return;
                        showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                        client.submit("choice_selection", step.subtaskId, fields,
                                step.skipLink);
                    } catch (Throwable t) {
                        showError("choice skip failed: " + t.getMessage(), false);
                    }
                }
            });
            flowContainer.addView(skip, topParams(dp(10)));
        }
    }

    private void showOneTapStep(final StockLoginClient.LoginStep step) {
        String label = HarpyI18n.t("login.skip_google", "continue without Google");
        if (!step.actions.isEmpty() && step.actions.get(0) != null
                && !isEmpty(step.actions.get(0).label)) {
            label = step.actions.get(0).label;
        }
        TextView button = buildPrimaryButton(label, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String linkId = step.nextLink != null && step.nextLink.id != null
                            ? step.nextLink.id : "";
                    if (isEmpty(linkId)) {
                        showError("login step is missing a link; start over", false);
                        return;
                    }
                    JSONObject fields = new JSONObject();
                    fields.put("link", linkId);
                    fields.put("provider", "GOOGLE");
                    if (client == null) return;
                    showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                    client.submit("one_tap", step.subtaskId, fields, step.nextLink);
                } catch (Throwable t) {
                    showError("one tap skip failed: " + t.getMessage(), false);
                }
            }
        });
        flowContainer.addView(button, topParams(dp(18)));
    }

    private void showActionListStep(final StockLoginClient.LoginStep step) {
        int shown = 0;
        for (int i = 0; i < step.actions.size(); i++) {
            final StockLoginClient.LoginAction action = step.actions.get(i);
            if (action == null || action.link == null) continue;
            String label = !isEmpty(action.label) ? action.label : action.link.id;
            if (isEmpty(label)) continue;
            TextView button = buildSecondaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    submitLinkStep(step, "action_list", action.link);
                }
            });
            flowContainer.addView(button, topParams(shown == 0 ? dp(18) : dp(10)));
            shown++;
        }
        if (shown == 0) showError("login action list was empty", false);
    }

    private void showSignupReviewStep(final StockLoginClient.LoginStep step) {
        if (step.nextLink == null || isEmpty(step.nextLink.id)) {
            showError("login step is missing a link; start over", false);
            return;
        }
        addSummaryRow(HarpyI18n.t("login.review_name", "name"), step.reviewName);
        addSummaryRow(HarpyI18n.t("login.review_email", "email"), step.reviewEmail);
        addSummaryRow(HarpyI18n.t("login.review_phone", "phone"), step.reviewPhone);
        addSummaryRow(HarpyI18n.t("login.review_birthday", "birthday"), step.reviewBirthday);

        final StockLoginClient.LoginLink primary = step.nextLink;
        String label = !isEmpty(primary.label) ? primary.label
                : HarpyI18n.t("login.continue", "continue");
        TextView submit = buildPrimaryButton(label, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitPlainLink("sign_up_review", step, primary);
            }
        });
        flowContainer.addView(submit, topParams(dp(18)));
        addEditButton(step, step.editNameLink,
                HarpyI18n.t("login.edit_name", "edit name"));
        addEditButton(step, step.editEmailLink,
                HarpyI18n.t("login.edit_email", "edit email"));
        addEditButton(step, step.editPhoneLink,
                HarpyI18n.t("login.edit_phone", "edit phone"));
        addEditButton(step, step.editBirthdayLink,
                HarpyI18n.t("login.edit_birthday", "edit birthday"));
    }

    private void addSummaryRow(String label, String value) {
        if (isEmpty(value)) return;
        TextView row = new TextView(activity);
        row.setText(label + ": " + value);
        row.setTextSize(15);
        row.setTypeface(Fonts.openSans(activity, false));
        row.setTextColor(theme.text);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(10));
        row.setBackground(bg);
        flowContainer.addView(row, topParams(dp(8)));
    }

    private void addEditButton(final StockLoginClient.LoginStep step,
                               final StockLoginClient.LoginLink link,
                               String label) {
        if (link == null || isEmpty(link.id)) return;
        TextView button = buildSecondaryButton(label, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitPlainLink("sign_up_review", step, link);
            }
        });
        flowContainer.addView(button, topParams(dp(10)));
    }

    private void showSignupStep(final StockLoginClient.LoginStep step) {
        final boolean askName = !isEmpty(step.nameHint);
        final String mode = step.identifierMode != null
                ? step.identifierMode.toUpperCase(Locale.US) : "";
        final boolean askEmail = !"PHONE_ONLY".equals(mode);
        final boolean askPhone = !"EMAIL_ONLY".equals(mode);
        final boolean askBirthday = !isEmpty(step.birthdayHint) && !step.ignoreBirthday;

        final EditText nameInput = askName
                ? makeField(step.nameHint, InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
                : null;
        if (nameInput != null) flowContainer.addView(nameInput, topParams(dp(18)));

        String emailHint = !isEmpty(step.emailHint) ? step.emailHint
                : HarpyI18n.t("login.email_hint", "email");
        final EditText emailInput = askEmail
                ? makeField(emailHint, InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)
                : null;
        if (emailInput != null) flowContainer.addView(emailInput, topParams(dp(12)));

        String phoneHint = !isEmpty(step.phoneHint) ? step.phoneHint
                : HarpyI18n.t("login.phone_hint", "phone number");
        final EditText phoneInput = askPhone
                ? makeField(phoneHint, InputType.TYPE_CLASS_PHONE)
                : null;
        if (phoneInput != null) flowContainer.addView(phoneInput, topParams(dp(12)));

        final EditText monthInput;
        final EditText dayInput;
        final EditText yearInput;
        if (askBirthday) {
            TextView bdayLabel = new TextView(activity);
            bdayLabel.setText(step.birthdayHint);
            bdayLabel.setTextSize(14);
            bdayLabel.setTypeface(Fonts.openSans(activity, false));
            bdayLabel.setTextColor(theme.text);
            flowContainer.addView(bdayLabel, topParams(dp(16)));
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            monthInput = makeField(HarpyI18n.t("login.birthday_month", "MM"),
                    InputType.TYPE_CLASS_NUMBER);
            dayInput = makeField(HarpyI18n.t("login.birthday_day", "DD"),
                    InputType.TYPE_CLASS_NUMBER);
            yearInput = makeField(HarpyI18n.t("login.birthday_year", "YYYY"),
                    InputType.TYPE_CLASS_NUMBER);
            LinearLayout.LayoutParams monthParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            LinearLayout.LayoutParams dayParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            dayParams.leftMargin = dp(8);
            LinearLayout.LayoutParams yearParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f);
            yearParams.leftMargin = dp(8);
            row.addView(monthInput, monthParams);
            row.addView(dayInput, dayParams);
            row.addView(yearInput, yearParams);
            flowContainer.addView(row, topParams(dp(8)));
            if (!isEmpty(step.birthdayExplanation)) {
                TextView expl = new TextView(activity);
                expl.setText(step.birthdayExplanation);
                expl.setTextSize(12);
                expl.setTypeface(Fonts.openSans(activity, false));
                expl.setTextColor(theme.subtext);
                flowContainer.addView(expl, topParams(dp(4)));
            }
        } else {
            monthInput = null;
            dayInput = null;
            yearInput = null;
        }

        final boolean jsPresent = !isEmpty(step.jsInstrumentationUrl);
        final boolean[] jsReady = new boolean[]{!jsPresent};
        final TextView jsStatus = new TextView(activity);
        jsStatus.setTextSize(12);
        jsStatus.setTypeface(Fonts.openSans(activity, false));
        jsStatus.setTextColor(theme.subtext);
        jsStatus.setGravity(Gravity.CENTER);
        jsStatus.setVisibility(View.GONE);
        if (jsPresent) flowContainer.addView(jsStatus, topParams(dp(8)));

        final TextView[] submitRef = new TextView[1];
        final Runnable[] startJsCheckRef = new Runnable[1];
        final TextView retryJs = buildSecondaryButton(
                HarpyI18n.t("login.retry", "try again"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (startJsCheckRef[0] != null) startJsCheckRef[0].run();
                    }
                });
        retryJs.setVisibility(View.GONE);
        final Runnable startJsCheck = new Runnable() {
            @Override
            public void run() {
                if (destroyed) return;
                jsReady[0] = false;
                pendingJsResult = "";
                retryJs.setVisibility(View.GONE);
                jsStatus.setVisibility(View.VISIBLE);
                jsStatus.setText(HarpyI18n.t("login.checking_device",
                        "checking device..."));
                if (submitRef[0] != null) {
                    submitRef[0].setEnabled(false);
                    submitRef[0].setAlpha(0.5f);
                }
                startJsInstrumentation(step.jsInstrumentationUrl, 0L,
                        new JsCaptureListener() {
                            @Override
                            public void onSuccess(String result) {
                                if (destroyed) return;
                                pendingJsResult = result != null ? result : "";
                                jsReady[0] = true;
                                jsStatus.setVisibility(View.GONE);
                                retryJs.setVisibility(View.GONE);
                                if (submitRef[0] != null) {
                                    submitRef[0].setEnabled(true);
                                    submitRef[0].setAlpha(1f);
                                }
                            }

                            @Override
                            public void onFailure(String message) {
                                if (destroyed) return;
                                pendingJsResult = "";
                                jsReady[0] = false;
                                jsStatus.setVisibility(View.VISIBLE);
                                jsStatus.setText(HarpyI18n.t("login.device_check_failed",
                                        "device check failed; try again"));
                                retryJs.setVisibility(View.VISIBLE);
                                if (submitRef[0] != null) {
                                    submitRef[0].setEnabled(false);
                                    submitRef[0].setAlpha(0.5f);
                                }
                            }
                        });
            }
        };
        startJsCheckRef[0] = startJsCheck;

        final TextView error = buildInlineError();
        flowContainer.addView(error, topParams(dp(8)));

        String submitLabel = step.nextLink != null && !isEmpty(step.nextLink.label)
                ? step.nextLink.label
                : HarpyI18n.t("login.sign_up_action", "create account");
        TextView submit = buildPrimaryButton(submitLabel, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (jsPresent && !jsReady[0]) {
                    error.setText(HarpyI18n.t("login.device_check_failed",
                            "device check failed; try again"));
                    error.setVisibility(View.VISIBLE);
                    return;
                }
                String name = nameInput != null || askName
                        ? textOf(nameInput) : "";
                String email = textOf(emailInput);
                String phone = textOf(phoneInput);
                if (askName && isEmpty(name)) {
                    error.setText(HarpyI18n.t("login.name_required", "enter your name"));
                    error.setVisibility(View.VISIBLE);
                    return;
                }
                boolean useEmail = false;
                String chosenLinkId = "";
                if (askEmail && !isEmpty(email)) {
                    if (!isValidEmail(email)) {
                        error.setText(HarpyI18n.t("login.email_invalid", "enter a valid email"));
                        error.setVisibility(View.VISIBLE);
                        return;
                    }
                    useEmail = true;
                    if (step.emailNextLink != null && !isEmpty(step.emailNextLink.id)) {
                        chosenLinkId = step.emailNextLink.id;
                    } else if (step.nextLink != null && !isEmpty(step.nextLink.id)) {
                        chosenLinkId = step.nextLink.id;
                    }
                } else if (askPhone && !isEmpty(phone)) {
                    useEmail = false;
                    if (step.nextLink != null) chosenLinkId = step.nextLink.id;
                }
                if (isEmpty(chosenLinkId)) {
                    error.setText(HarpyI18n.t(
                            "login.signup_identifier_required",
                            "enter an email or phone number"));
                    error.setVisibility(View.VISIBLE);
                    return;
                }
                int[] date = null;
                if (askBirthday) {
                    date = parseDateFields(textOf(monthInput),
                            textOf(dayInput), textOf(yearInput));
                    if (date == null) {
                        error.setText(HarpyI18n.t(
                                "login.birthday_invalid",
                                "enter a valid birthday (MM/DD/YYYY)"));
                        error.setVisibility(View.VISIBLE);
                        return;
                    }
                }
                try {
                    JSONObject fields = new JSONObject();
                    fields.put("link", chosenLinkId);
                    if (!isEmpty(name)) fields.put("name", name);
                    if (useEmail) fields.put("email", email);
                    else fields.put("phone_number", phone);
                    if (date != null) {
                        JSONObject d = new JSONObject();
                        d.put("day", date[0]);
                        d.put("month", date[1]);
                        d.put("year", date[2]);
                        fields.put("birthday", d);
                    }
                    if (!isEmpty(pendingJsResult)) {
                        JSONObject js = new JSONObject();
                        js.put("response", pendingJsResult);
                        fields.put("js_instrumentation", js);
                    }
                    StockLoginClient.LoginLink target = step.nextLink;
                    if (useEmail && step.emailNextLink != null
                            && chosenLinkId.equals(step.emailNextLink.id)) {
                        target = step.emailNextLink;
                    }
                    if (target == null || isEmpty(target.id)) {
                        error.setText(HarpyI18n.t("login.step_missing_link",
                                "login step is missing a link; start over"));
                        error.setVisibility(View.VISIBLE);
                        return;
                    }
                    if (client == null) return;
                    showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                    client.submit("sign_up", step.subtaskId, fields, target);
                } catch (Throwable t) {
                    showError("sign up failed: " + t.getMessage(), false);
                }
            }
        });
        flowContainer.addView(submit, topParams(dp(18)));
        submitRef[0] = submit;
        if (jsPresent) {
            flowContainer.addView(retryJs, topParams(dp(10)));
            submit.setEnabled(false);
            submit.setAlpha(0.5f);
            startJsCheckRef[0].run();
        }
    }

    private void showDateStep(final StockLoginClient.LoginStep step) {
        final EditText monthInput = makeField(
                HarpyI18n.t("login.birthday_month", "MM"), InputType.TYPE_CLASS_NUMBER);
        final EditText dayInput = makeField(
                HarpyI18n.t("login.birthday_day", "DD"), InputType.TYPE_CLASS_NUMBER);
        final EditText yearInput = makeField(
                HarpyI18n.t("login.birthday_year", "YYYY"), InputType.TYPE_CLASS_NUMBER);
        String pref = step.prefill;
        if (!isEmpty(pref)) {
            String[] parts = pref.split("-");
            if (parts.length == 3) {
                yearInput.setText(parts[0]);
                monthInput.setText(parts[1]);
                dayInput.setText(parts[2]);
            }
        }
        if (!isEmpty(step.hint)) {
            TextView hint = new TextView(activity);
            hint.setText(step.hint);
            hint.setTextSize(13);
            hint.setTypeface(Fonts.openSans(activity, false));
            hint.setTextColor(theme.subtext);
            flowContainer.addView(hint, topParams(dp(12)));
        }
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams monthParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams dayParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dayParams.leftMargin = dp(8);
        LinearLayout.LayoutParams yearParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f);
        yearParams.leftMargin = dp(8);
        row.addView(monthInput, monthParams);
        row.addView(dayInput, dayParams);
        row.addView(yearInput, yearParams);
        flowContainer.addView(row, topParams(dp(14)));

        final TextView error = buildInlineError();
        flowContainer.addView(error, topParams(dp(8)));

        if (step.nextLink != null && !isEmpty(step.nextLink.id)) {
            final StockLoginClient.LoginLink next = step.nextLink;
            String label = !isEmpty(next.label) ? next.label
                    : HarpyI18n.t("login.continue", "continue");
            TextView submit = buildPrimaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int[] date = parseDateFields(textOf(monthInput),
                            textOf(dayInput), textOf(yearInput));
                    if (date == null) {
                        error.setText(HarpyI18n.t("login.birthday_invalid",
                                "enter a valid date (MM/DD/YYYY)"));
                        error.setVisibility(View.VISIBLE);
                        return;
                    }
                    try {
                        JSONObject fields = new JSONObject();
                        JSONObject linkObj = new JSONObject();
                        linkObj.put("link", next.id);
                        fields.put("link", linkObj);
                        JSONObject d = new JSONObject();
                        d.put("day", date[0]);
                        d.put("month", date[1]);
                        d.put("year", date[2]);
                        fields.put("date", d);
                        if (client == null) return;
                        showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                        client.submit("enter_date", step.subtaskId, fields, next);
                    } catch (Throwable t) {
                        showError("date step failed: " + t.getMessage(), false);
                    }
                }
            });
            flowContainer.addView(submit, topParams(dp(18)));
        }
        if (step.skipLink != null && !isEmpty(step.skipLink.id)) {
            final StockLoginClient.LoginLink skip = step.skipLink;
            String label = !isEmpty(skip.label) ? skip.label
                    : HarpyI18n.t("login.skip", "skip");
            TextView skipButton = buildSecondaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        JSONObject fields = new JSONObject();
                        JSONObject linkObj = new JSONObject();
                        linkObj.put("link", skip.id);
                        fields.put("link", linkObj);
                        if (client == null) return;
                        showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                        client.submit("enter_date", step.subtaskId, fields, skip);
                    } catch (Throwable t) {
                        showError("date skip failed: " + t.getMessage(), false);
                    }
                }
            });
            flowContainer.addView(skipButton, topParams(dp(10)));
        }
    }

    private void showMediaStep(final StockLoginClient.LoginStep step, final String kind) {
        if ("upload_media".equals(kind)) {
            showUploadMediaStep(step);
            return;
        }
        final boolean avatar = "select_avatar".equals(kind);
        if (avatar) {
            if (!step.subtaskId.equals(pickedAvatarStepId)) {
                pickedAvatarFile = null;
                pickedAvatarStepId = step.subtaskId;
            }
        } else {
            if (!step.subtaskId.equals(pickedBannerStepId)) {
                pickedBannerFile = null;
                pickedBannerStepId = step.subtaskId;
            }
        }
        final File picked = avatar ? pickedAvatarFile : pickedBannerFile;
        TextView note = new TextView(activity);
        note.setText(HarpyI18n.t("login.media_upload_note",
                "choose a photo to upload, or skip for now"));
        note.setTextSize(13);
        note.setTypeface(Fonts.openSans(activity, false));
        note.setTextColor(theme.subtext);
        note.setGravity(Gravity.CENTER);
        flowContainer.addView(note, topParams(dp(12)));

        if (picked != null) {
            TextView status = new TextView(activity);
            status.setText(HarpyI18n.t("login.photo_selected", "photo selected"));
            status.setTextSize(13);
            status.setTypeface(Fonts.openSans(activity, false));
            status.setTextColor(theme.accent);
            status.setGravity(Gravity.CENTER);
            flowContainer.addView(status, topParams(dp(8)));
            if (step.nextLink != null && !isEmpty(step.nextLink.id)) {
                final StockLoginClient.LoginLink next = step.nextLink;
                String label = !isEmpty(next.label) ? next.label
                        : HarpyI18n.t("login.continue", "continue");
                TextView submit = buildPrimaryButton(label, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String key = (avatar ? "avatar:" : "banner:") + step.subtaskId;
                        signupMediaFiles.put(key, picked);
                        submitPlainLink(kind, step, next);
                    }
                });
                flowContainer.addView(submit, topParams(dp(18)));
            }
            TextView change = buildSecondaryButton(
                    HarpyI18n.t("login.change_photo", "change photo"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            pickSignupMedia(avatar);
                        }
                    });
            flowContainer.addView(change, topParams(dp(10)));
            if (step.skipLink != null && !isEmpty(step.skipLink.id)) {
                final StockLoginClient.LoginLink skip = step.skipLink;
                String label = !isEmpty(skip.label) ? skip.label
                        : HarpyI18n.t("login.skip", "skip");
                TextView skipButton = buildSecondaryButton(label, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        signupMediaFiles.remove((avatar ? "avatar:" : "banner:") + step.subtaskId);
                        if (avatar) pickedAvatarFile = null;
                        else pickedBannerFile = null;
                        submitPlainLink(kind, step, skip);
                    }
                });
                flowContainer.addView(skipButton, topParams(dp(10)));
            }
        } else {
            TextView choose = buildPrimaryButton(
                    HarpyI18n.t("login.choose_photo", "choose photo"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            pickSignupMedia(avatar);
                        }
                    });
            flowContainer.addView(choose, topParams(dp(18)));
            if (step.skipLink != null && !isEmpty(step.skipLink.id)) {
                final StockLoginClient.LoginLink skip = step.skipLink;
                String label = !isEmpty(skip.label) ? skip.label
                        : HarpyI18n.t("login.skip", "skip");
                TextView skipButton = buildSecondaryButton(label, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        submitPlainLink(kind, step, skip);
                    }
                });
                flowContainer.addView(skipButton, topParams(dp(10)));
            }
        }
    }

    private void pickSignupMedia(final boolean avatar) {
        if (mediaPicker == null) mediaPicker = new SignupMediaPicker(activity);
        SignupMediaPicker.Listener listener = new SignupMediaPicker.Listener() {
            @Override
            public void onPicked(File file) {
                if (destroyed) return;
                String stepId = currentStep != null ? currentStep.subtaskId : "";
                if (avatar) {
                    pickedAvatarFile = file;
                    pickedAvatarStepId = stepId;
                } else {
                    pickedBannerFile = file;
                    pickedBannerStepId = stepId;
                }
                if (currentStep != null) showStep(currentStep);
            }

            @Override
            public void onError(boolean tooLarge) {
                if (destroyed) return;
                HarpyToast.show(activity, theme,
                        tooLarge
                                ? HarpyI18n.t("login.image_too_large",
                                "image is too large (max 5 MB)")
                                : HarpyI18n.t("login.image_read_failed",
                                "failed to read image"),
                        false);
            }
        };
        if (avatar) mediaPicker.pickAvatar(listener);
        else mediaPicker.pickBanner(listener);
    }

    private void showUploadMediaStep(final StockLoginClient.LoginStep step) {
        if (step.nextLink == null || isEmpty(step.nextLink.id)) {
            showError("login step is missing a link; start over", false);
            return;
        }
        flowContainer.removeAllViews();
        final List<MediaUploadTask> tasks = new ArrayList<>();
        for (int i = 0; i < step.mediaSources.size(); i++) {
            StockLoginClient.LoginMediaSource source = step.mediaSources.get(i);
            if (source == null) continue;
            String style = source.style != null ? source.style.trim() : "";
            boolean banner = "banner".equalsIgnoreCase(style)
                    || style.toLowerCase(Locale.US).contains("banner");
            if (!banner && !"avatar".equalsIgnoreCase(style)
                    && !"profile_image".equalsIgnoreCase(style)
                    && !style.isEmpty()) {
                continue;
            }
            File file = findSignupMediaFile(banner, source.subtaskId);
            if (isUsableFile(file)) {
                tasks.add(new MediaUploadTask(file, banner));
            }
        }
        if (tasks.isEmpty()) {
            submitPlainLink("upload_media", step, step.nextLink);
            return;
        }
        final long uid = step.flowAccountUserId > 0L
                ? step.flowAccountUserId
                : HarpyAccount.getActiveUserIdValue();
        if (uid <= 0L) {
            showUploadMediaError(step,
                    HarpyI18n.t("login.account_not_ready",
                            "account session is not ready yet"));
            return;
        }
        if (!HarpyBackend.isInstalled() || HarpyBackend.get() == null) {
            showUploadMediaError(step, "backend unavailable");
            return;
        }
        if (HarpyAccount.readActiveUserId(activity) != uid) {
            showLoading(HarpyI18n.t("login.preparing_account",
                    "preparing account..."));
            HarpyAccount.switchAccount(uid, new Runnable() {
                @Override
                public void run() {
                    if (destroyed) return;
                    if (HarpyAccount.readActiveUserId(activity) != uid) {
                        showUploadMediaError(step,
                                HarpyI18n.t("login.account_not_ready",
                                        "account session is not ready yet"));
                        return;
                    }
                    runUploadTasks(step, tasks, 0);
                }
            });
            return;
        }
        runUploadTasks(step, tasks, 0);
    }

    private void runUploadTasks(final StockLoginClient.LoginStep step,
                                final List<MediaUploadTask> tasks, final int index) {
        if (destroyed) return;
        if (index >= tasks.size()) {
            submitPlainLink("upload_media", step, step.nextLink);
            return;
        }
        showLoading(HarpyI18n.t("login.uploading_media", "uploading..."));
        final MediaUploadTask task = tasks.get(index);
        BackendTypes.Callback<Boolean> callback = new BackendTypes.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                if (destroyed) return;
                if (result == null || !result.booleanValue()) {
                    showUploadMediaError(step,
                            HarpyI18n.t("login.upload_media_failed", "upload failed"));
                    return;
                }
                runUploadTasks(step, tasks, index + 1);
            }

            @Override
            public void onError(BackendTypes.Error error) {
                if (destroyed) return;
                String message = error != null && !isEmpty(error.message)
                        ? error.message
                        : HarpyI18n.t("login.upload_media_failed", "upload failed");
                showUploadMediaError(step, message);
            }
        };
        try {
            if (task.banner) {
                HarpyBackend.get().users().updateProfileBanner(task.file, callback);
            } else {
                HarpyBackend.get().users().updateProfileImage(task.file, callback);
            }
        } catch (Throwable t) {
            showUploadMediaError(step, t.getMessage() != null
                    ? t.getMessage()
                    : HarpyI18n.t("login.upload_media_failed", "upload failed"));
        }
    }

    private void showUploadMediaError(final StockLoginClient.LoginStep step,
                                      String message) {
        if (destroyed) return;
        flowContainer.removeAllViews();
        TextView error = new TextView(activity);
        error.setText(isEmpty(message)
                ? HarpyI18n.t("login.upload_media_failed", "upload failed")
                : HarpyI18n.t("login.upload_media_failed", "upload failed")
                + ": " + message);
        error.setTextSize(14);
        error.setTypeface(Fonts.openSans(activity, false));
        error.setTextColor(theme.error);
        error.setGravity(Gravity.CENTER);
        error.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        error.setBackground(bg);
        flowContainer.addView(error, new LinearLayout.LayoutParams(-1, -2));

        TextView retry = buildPrimaryButton(HarpyI18n.t("login.retry", "try again"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!destroyed) showUploadMediaStep(step);
                    }
                });
        flowContainer.addView(retry, topParams(dp(16)));
        TextView skip = buildSecondaryButton(HarpyI18n.t("login.skip", "skip"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        submitPlainLink("upload_media", step, step.nextLink);
                    }
                });
        flowContainer.addView(skip, topParams(dp(10)));
    }

    private File findSignupMediaFile(boolean banner, String subtaskId) {
        String prefix = banner ? "banner:" : "avatar:";
        if (!isEmpty(subtaskId)) {
            File exact = signupMediaFiles.get(prefix + subtaskId);
            if (isUsableFile(exact)) return exact;
        }
        for (Map.Entry<String, File> entry : signupMediaFiles.entrySet()) {
            if (entry.getKey() != null && entry.getKey().startsWith(prefix)
                    && isUsableFile(entry.getValue())) {
                return entry.getValue();
            }
        }
        File fallback = banner ? pickedBannerFile : pickedAvatarFile;
        return isUsableFile(fallback) ? fallback : null;
    }

    private static boolean isUsableFile(File file) {
        return file != null && file.isFile() && file.length() > 0L;
    }

    private void showRecommendationsStep(final StockLoginClient.LoginStep step,
                                         final String kind) {
        if ("user_recommendations_urt".equals(kind)) {
            if (step.nextLink == null || isEmpty(step.nextLink.id)) {
                showError("login step is missing a link; start over", false);
                return;
            }
            final StockLoginClient.LoginLink next = step.nextLink;
            String label = !isEmpty(next.label) ? next.label
                    : HarpyI18n.t("login.continue", "continue");
            TextView submit = buildPrimaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        JSONObject fields = new JSONObject();
                        JSONObject linkObj = new JSONObject();
                        linkObj.put("link", next.id);
                        fields.put("link", linkObj);
                        fields.put("selected_user_recommendations", new JSONArray());
                        if (client == null) return;
                        showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                        client.submit("user_recommendations_urt", step.subtaskId,
                                fields, next);
                    } catch (Throwable t) {
                        showError("recommendations failed: " + t.getMessage(), false);
                    }
                }
            });
            flowContainer.addView(submit, topParams(dp(18)));
            return;
        }
        final List<CheckBox> boxes = new ArrayList<>();
        for (int i = 0; i < step.recommendations.size(); i++) {
            StockLoginClient.LoginRecommendation rec = step.recommendations.get(i);
            if (rec == null) continue;
            String display = !isEmpty(rec.name) ? rec.name : ("@" + rec.screenName);
            if (!isEmpty(rec.screenName) && !isEmpty(rec.name)) {
                display = rec.name + " @" + rec.screenName;
            }
            if (!isEmpty(rec.socialText)) {
                display = display + "\n" + rec.socialText;
            }
            CheckBox box = new CheckBox(activity);
            box.setText(display);
            box.setTextSize(15);
            box.setTypeface(Fonts.openSans(activity, false));
            box.setTextColor(theme.text);
            box.setChecked(rec.checkedByDefault);
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                box.setButtonTintList(ColorStateList.valueOf(theme.accent));
            }
            flowContainer.addView(box, topParams(dp(6)));
            boxes.add(box);
        }
        final TextView error = buildInlineError();
        flowContainer.addView(error, topParams(dp(8)));
        if (step.nextLink != null && !isEmpty(step.nextLink.id)) {
            final StockLoginClient.LoginLink next = step.nextLink;
            String label = !isEmpty(next.label) ? next.label
                    : HarpyI18n.t("login.follow_selected", "follow selected");
            TextView submit = buildPrimaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        JSONArray selected = new JSONArray();
                        int index = 0;
                        for (int i = 0; i < step.recommendations.size(); i++) {
                            StockLoginClient.LoginRecommendation rec = step.recommendations.get(i);
                            if (rec == null) continue;
                            if (index < boxes.size() && boxes.get(index).isChecked()) {
                                selected.put(rec.userId);
                            }
                            index++;
                        }
                        JSONObject fields = new JSONObject();
                        fields.put("link", next.id);
                        fields.put("selected_user_recommendations", selected);
                        fields.put("searched_users", new JSONArray());
                        fields.put("impressioned_users", new JSONArray());
                        if (client == null) return;
                        showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                        client.submit("user_recommendations_list", step.subtaskId,
                                fields, next);
                    } catch (Throwable t) {
                        error.setText("recommendations failed: " + t.getMessage());
                        error.setVisibility(View.VISIBLE);
                    }
                }
            });
            flowContainer.addView(submit, topParams(dp(18)));
        }
        if (step.skipLink != null && !isEmpty(step.skipLink.id)) {
            final StockLoginClient.LoginLink skip = step.skipLink;
            String label = !isEmpty(skip.label) ? skip.label
                    : HarpyI18n.t("login.skip", "skip");
            TextView skipButton = buildSecondaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        JSONObject fields = new JSONObject();
                        fields.put("link", skip.id);
                        fields.put("selected_user_recommendations", new JSONArray());
                        fields.put("searched_users", new JSONArray());
                        fields.put("impressioned_users", new JSONArray());
                        if (client == null) return;
                        showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                        client.submit("user_recommendations_list", step.subtaskId,
                                fields, skip);
                    } catch (Throwable t) {
                        showError("recommendations skip failed: " + t.getMessage(), false);
                    }
                }
            });
            flowContainer.addView(skipButton, topParams(dp(10)));
        } else if (step.nextLink == null || isEmpty(step.nextLink.id)) {
            showError("login step is missing a link; start over", false);
        }
    }

    private void showPromptStep(final StockLoginClient.LoginStep step, final String kind) {
        if ("in_app_notification".equals(kind)) {
            if (step.nextLink == null || isEmpty(step.nextLink.id)) {
                showError("login step is missing a link; start over", false);
                return;
            }
            final StockLoginClient.LoginLink next = step.nextLink;
            String label = !isEmpty(next.label) ? next.label
                    : HarpyI18n.t("common.ok", "ok");
            TextView submit = buildPrimaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    submitObjectLink(kind, step, next);
                }
            });
            flowContainer.addView(submit, topParams(dp(18)));
            return;
        }
        if (step.nextLink != null && !isEmpty(step.nextLink.id)) {
            final StockLoginClient.LoginLink next = step.nextLink;
            String label = !isEmpty(next.label) ? next.label
                    : HarpyI18n.t("login.continue", "continue");
            TextView submit = buildPrimaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    submitObjectLink(kind, step, next);
                }
            });
            flowContainer.addView(submit, topParams(dp(18)));
        }
        if (step.skipLink != null && !isEmpty(step.skipLink.id)) {
            final StockLoginClient.LoginLink skip = step.skipLink;
            String label = !isEmpty(skip.label) ? skip.label
                    : HarpyI18n.t("login.skip", "skip");
            TextView skipButton = buildSecondaryButton(label, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    submitObjectLink(kind, step, skip);
                }
            });
            flowContainer.addView(skipButton, topParams(dp(10)));
        } else if (step.nextLink == null || isEmpty(step.nextLink.id)) {
            showError("login step is missing a link; start over", false);
        }
    }

    private void showSingleSignOnStep(final StockLoginClient.LoginStep step) {
        final StockLoginClient.LoginLink target = step.skipLink;
        if (target == null || isEmpty(target.id)) {
            showError("login step is missing a fallback link; start over", false);
            return;
        }
        String provider = step.provider != null ? step.provider : "";
        String providerLabel = "APPLE".equalsIgnoreCase(provider) ? "Apple"
                : ("GOOGLE".equalsIgnoreCase(provider) ? "Google" : provider);
        String label = HarpyI18n.t("login.skip_sso", "continue without %s")
                .replace("%s", providerLabel);
        TextView button = buildPrimaryButton(label, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    JSONObject fields = new JSONObject();
                    fields.put("link", target.id);
                    if (!isEmpty(step.state)) fields.put("state", step.state);
                    if (!isEmpty(step.provider)) fields.put("provider", step.provider);
                    if (client == null) return;
                    showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                    client.submit("single_sign_on", step.subtaskId, fields, target);
                } catch (Throwable t) {
                    showError("single sign-on skip failed: " + t.getMessage(), false);
                }
            }
        });
        flowContainer.addView(button, topParams(dp(18)));
    }

    private void showJsInstrumentationStep(final StockLoginClient.LoginStep step) {
        if (step.nextLink == null || isEmpty(step.nextLink.id)) {
            showError("login step is missing a link; start over", false);
            return;
        }
        final StockLoginClient.LoginLink next = step.nextLink;
        showLoading(HarpyI18n.t("login.checking_device", "checking device..."));
        startJsInstrumentation(step.jsInstrumentationUrl,
                step.jsInstrumentationTimeoutMs, new JsCaptureListener() {
                    @Override
                    public void onSuccess(final String result) {
                        if (destroyed) return;
                        try {
                            JSONObject fields = new JSONObject();
                            JSONObject linkObj = new JSONObject();
                            linkObj.put("link", next.id);
                            fields.put("link", linkObj);
                            fields.put("response", result != null ? result : "");
                            if (client == null) return;
                            showLoading(HarpyI18n.t("login.continuing", "continuing..."));
                            client.submit("js_instrumentation", step.subtaskId,
                                    fields, next);
                        } catch (Throwable t) {
                            showError("device check failed: " + t.getMessage(), false);
                        }
                    }

                    @Override
                    public void onFailure(final String message) {
                        if (destroyed) return;
                        showErrorRetry(HarpyI18n.t("login.device_check_failed",
                                "device check failed; try again")
                                + (isEmpty(message) ? "" : ": " + message),
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!destroyed) showStep(step);
                                    }
                                });
                    }
                });
    }

    private void showErrorRetry(String message, final Runnable retryAction) {
        if (destroyed) return;
        flowContainer.removeAllViews();
        TextView error = new TextView(activity);
        error.setText(message != null && !message.isEmpty()
                ? message : HarpyI18n.t("login.error_generic", "login failed"));
        error.setTextSize(14);
        error.setTypeface(Fonts.openSans(activity, false));
        error.setTextColor(theme.error);
        error.setGravity(Gravity.CENTER);
        error.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        error.setBackground(bg);
        flowContainer.addView(error, new LinearLayout.LayoutParams(-1, -2));
        TextView retry = buildPrimaryButton(HarpyI18n.t("login.retry", "try again"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (retryAction != null) retryAction.run();
                    }
                });
        flowContainer.addView(retry, topParams(dp(16)));
        TextView restart = buildSecondaryButton(HarpyI18n.t("login.start_over", "start over"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startFlow();
                    }
                });
        flowContainer.addView(restart, topParams(dp(8)));

        TextView stockLogin = buildSecondaryButton(
                HarpyI18n.t("login.stock_login_fallback", "sign in with original X"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onOpenStockLogin();
                    }
                });
        flowContainer.addView(stockLogin, topParams(dp(8)));
    }

    private void submitPlainLink(final String kind, final StockLoginClient.LoginStep step,
                                 final StockLoginClient.LoginLink link) {
        if (link == null || isEmpty(link.id)) {
            showError("login step is missing a link; start over", false);
            return;
        }
        try {
            JSONObject fields = new JSONObject();
            fields.put("link", link.id);
            if (client == null) return;
            showLoading(HarpyI18n.t("login.continuing", "continuing..."));
            client.submit(kind, step.subtaskId, fields, link);
        } catch (Throwable t) {
            showError("login step failed: " + t.getMessage(), false);
        }
    }

    private void submitObjectLink(final String kind, final StockLoginClient.LoginStep step,
                                  final StockLoginClient.LoginLink link) {
        if (link == null || isEmpty(link.id)) {
            showError("login step is missing a link; start over", false);
            return;
        }
        try {
            JSONObject linkObj = new JSONObject();
            linkObj.put("link", link.id);
            JSONObject fields = new JSONObject();
            fields.put("link", linkObj);
            if (client == null) return;
            showLoading(HarpyI18n.t("login.continuing", "continuing..."));
            client.submit(kind, step.subtaskId, fields, link);
        } catch (Throwable t) {
            showError("login step failed: " + t.getMessage(), false);
        }
    }

    private EditText makeField(String hint, int inputType) {
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setTextSize(16);
        input.setTypeface(Fonts.openSans(activity, false));
        input.setTextColor(theme.text);
        input.setHintTextColor(theme.subtext);
        input.setBackground(inputBackground());
        input.setPadding(dp(16), dp(14), dp(16), dp(14));
        input.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        input.setInputType(inputType);
        input.setHint(hint);
        return input;
    }

    private TextView buildInlineError() {
        TextView error = new TextView(activity);
        error.setTextSize(13);
        error.setTypeface(Fonts.openSans(activity, false));
        error.setTextColor(theme.error);
        error.setVisibility(View.GONE);
        return error;
    }

    private static String textOf(EditText field) {
        if (field == null || field.getText() == null) return "";
        return field.getText().toString().trim();
    }

    private static boolean isValidEmail(String value) {
        if (value == null) return false;
        String v = value.trim();
        int at = v.indexOf('@');
        int dot = v.lastIndexOf('.');
        return at > 0 && dot > at + 1 && dot < v.length() - 1;
    }

    private static int[] parseDateFields(String monthText, String dayText, String yearText) {
        if (isEmpty(monthText) || isEmpty(dayText) || isEmpty(yearText)) return null;
        try {
            int month = Integer.parseInt(monthText.trim());
            int day = Integer.parseInt(dayText.trim());
            int year = Integer.parseInt(yearText.trim());
            if (year < 1900 || year > 2100 || month < 1 || month > 12 || day < 1) {
                return null;
            }
            int[] days = new int[]{31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            boolean leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
            int maxDay = days[month - 1];
            if (month == 2 && leap) maxDay = 29;
            if (day > maxDay) return null;
            return new int[]{day, month, year};
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void startJsInstrumentation(final String url, long timeoutMs,
                                        final JsCaptureListener listener) {
        clearJsWebView();
        if (isEmpty(url) || destroyed || listener == null) {
            if (listener != null) listener.onFailure("missing instrumentation url");
            return;
        }
        final WebView web = new WebView(activity);
        jsWebView = web;
        web.setAlpha(0.01f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                dp(1), dp(1), Gravity.TOP | Gravity.START);
        rootView.addView(web, lp);
        try {
            web.getSettings().setJavaScriptEnabled(true);
            web.getSettings().setAllowFileAccess(false);
        } catch (Throwable ignored) {
        }
        final boolean[] handled = new boolean[]{false};
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (request != null && request.getUrl() != null) {
                    return handleJsUrl(view, request.getUrl().toString(), handled, listener);
                }
                return false;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String targetUrl) {
                return handleJsUrl(view, targetUrl, handled, listener);
            }

            @Override
            public void onPageFinished(WebView view, String loadedUrl) {
                if (!handled[0] && !isEmpty(loadedUrl)) {
                    handleJsUrl(view, loadedUrl, handled, listener);
                }
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description,
                                        String failingUrl) {
                if (handled[0]) return;
                handled[0] = true;
                dispatchJsResult(view, description != null ? description : "load error",
                        false, listener);
            }
        });
        web.loadUrl(url);
        long waitMs = timeoutMs > 0L ? timeoutMs : 15000L;
        if (waitMs < 2000L) waitMs = 2000L;
        if (waitMs > 30000L) waitMs = 30000L;
        web.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (handled[0]) return;
                handled[0] = true;
                dispatchJsResult(web, "timeout", false, listener);
            }
        }, waitMs);
    }

    private boolean handleJsUrl(WebView view, String url, boolean[] handled,
                                final JsCaptureListener listener) {
        if (handled[0] || isEmpty(url)) return false;
        Uri uri;
        try {
            uri = Uri.parse(url);
        } catch (Throwable ignored) {
            return false;
        }
        String host = uri.getAuthority();
        String result = uri.getQueryParameter("result");
        if (("x.com".equals(host) || "twitter.com".equals(host)) && result != null) {
            handled[0] = true;
            dispatchJsResult(view, result, true, listener);
            return true;
        }
        return false;
    }

    private void dispatchJsResult(final WebView view, final String result,
                                  final boolean success, final JsCaptureListener listener) {
        try {
            if (view != null) view.stopLoading();
        } catch (Throwable ignored) {
        }
        rootView.post(new Runnable() {
            @Override
            public void run() {
                clearJsWebView();
                if (destroyed || listener == null) return;
                if (success) listener.onSuccess(result);
                else listener.onFailure(result);
            }
        });
    }

    private void clearJsWebView() {
        WebView web = jsWebView;
        jsWebView = null;
        if (web == null) return;
        try {
            web.stopLoading();
        } catch (Throwable ignored) {
        }
        try {
            if (web.getParent() instanceof ViewGroup) {
                ((ViewGroup) web.getParent()).removeView(web);
            }
            web.removeAllViews();
            web.destroy();
        } catch (Throwable ignored) {
        }
    }

    // ---- view helpers ----

    private GradientDrawable buildBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        int[] colors = theme.backgroundColors != null && theme.backgroundColors.length > 0
                ? theme.backgroundColors : new int[]{0xFF00030F};
        if (colors.length > 1) {
            bg.setColors(colors.clone());
        } else {
            bg.setColor(colors[0]);
        }
        return bg;
    }

    private GradientDrawable inputBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), theme.divider);
        return bg;
    }

    private View buildLogoView(int sizeDp) {
        Bitmap logo = HarpyLogo.bitmap(activity);
        if (logo != null) {
            ImageView image = new ImageView(activity);
            image.setImageBitmap(logo);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
            return image;
        }
        TextView fallback = new TextView(activity);
        fallback.setText("H");
        fallback.setTextSize(sizeDp * 0.42f);
        fallback.setTypeface(Fonts.comfortaaLight(activity));
        fallback.setTextColor(theme.onPrimary);
        fallback.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(theme.accent);
        fallback.setBackground(bg);
        fallback.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return fallback;
    }

    private TextView buildPrimaryButton(String label, View.OnClickListener onClick) {
        TextView button = new TextView(activity);
        button.setText(label);
        button.setTextSize(16);
        button.setTypeface(Fonts.comfortaa(activity, false));
        button.setTextColor(theme.onPrimary);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(20), dp(13), dp(20), dp(13));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.accent);
        bg.setCornerRadius(dp(24));
        button.setBackground(bg);
        button.setOnClickListener(onClick);
        return button;
    }

    private TextView buildSecondaryButton(String label, View.OnClickListener onClick) {
        TextView button = new TextView(activity);
        button.setText(label);
        button.setTextSize(15);
        button.setTypeface(Fonts.comfortaa(activity, false));
        button.setTextColor(theme.accent);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(20), dp(12), dp(20), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x00000000);
        bg.setCornerRadius(dp(24));
        bg.setStroke(dp(1), theme.divider);
        button.setBackground(bg);
        button.setOnClickListener(onClick);
        return button;
    }

    private LinearLayout.LayoutParams centeredParams(int topMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.topMargin = topMargin;
        return lp;
    }

    private LinearLayout.LayoutParams topParams(int topMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMargin;
        return lp;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
