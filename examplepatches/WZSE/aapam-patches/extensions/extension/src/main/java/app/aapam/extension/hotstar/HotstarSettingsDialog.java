package app.aapam.extension.hotstar;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Programmatic dark-theme Android TV settings dialog for JioHotstar patches.
 * Avoids XML/resource dependencies so it works inside a standalone extension bundle.
 */
public final class HotstarSettingsDialog {

    private static final int COLOR_SCRIM = 0xCC06070A;
    private static final int COLOR_CARD_BG = 0xFF0F1014;
    private static final int COLOR_CARD_BORDER = 0xFF282C36;
    private static final int COLOR_ROW_BG = 0xFF181A20;
    private static final int COLOR_ROW_BORDER = 0xFF262A34;
    private static final int COLOR_ROW_FOCUSED_BG = 0xFF232836;
    private static final int COLOR_ROW_FOCUSED_BORDER = 0xFFFFFFFF;
    private static final int COLOR_TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int COLOR_TEXT_SECONDARY = 0xFFA0A5B1;
    private static final int COLOR_TEXT_NOTE = 0xFFD9B25F;
    private static final int COLOR_SWITCH_ON = 0xFF2478FF;
    private static final int COLOR_SWITCH_OFF = 0xFF3A3F4B;
    private static final int COLOR_SWITCH_THUMB = 0xFFFFFFFF;
    private static final int COLOR_BUTTON_BG = 0xFF222630;
    private static final int COLOR_BUTTON_BORDER = 0xFF343A47;
    private static final int COLOR_BUTTON_FOCUSED_BG = 0xFFFFFFFF;
    private static final int COLOR_BUTTON_FOCUSED_TEXT = 0xFF0F1014;

    private HotstarSettingsDialog() {
    }

    private static final String EXTENDED_BTN_TAG = "aapam_extended_settings_btn";

    public static boolean isExtendedSettingsButton(Object view) {
        return view instanceof View && EXTENDED_BTN_TAG.equals(((View) view).getTag());
    }

    /**
     * Used by the Help &amp; Settings focus observer guard so focus is only snapped back to the
     * last native button when the newly focused view is not our Aapam Settings button.
     */
    public static void requestFocusUnlessExtended(View target, Object newlyFocused) {
        if (target == null) {
            return;
        }
        View root = target.getRootView();
        View focused = root != null ? root.findFocus() : null;
        if (isExtendedSettingsButton(focused) || isExtendedSettingsButton(newlyFocused)) {
            AapamSettings.logDebug("[SettingsUI] Allowing focus on Aapam Settings");
            return;
        }
        target.requestFocus();
    }

    /**
     * Keeps Hotstar's native {@code btn_debug_playback} visible and places a dedicated
     * TV-focusable "Aapam Settings" button directly below it without relying on R8-obfuscated
     * ConstraintLayout field names.
     */
    public static void attachHelpSettingsButton(View rootView) {
        if (!(rootView instanceof ViewGroup) || rootView.getContext() == null) {
            return;
        }
        final Context context = rootView.getContext();
        AapamSettings.init(context);
        HotstarAccounts.autoSaveCurrentIfIdentified(context);

        try {
            if (rootView.findViewWithTag(EXTENDED_BTN_TAG) != null) {
                return;
            }
            String pkg = context.getPackageName();
            int logoutBtnId = context.getResources().getIdentifier("btn_logout", "id", pkg);
            int debugBtnId = context.getResources().getIdentifier("btn_debug_playback", "id", pkg);
            int cancelBtnId = context.getResources().getIdentifier("btn_cancel_cta", "id", pkg);
            final View logoutBtn = logoutBtnId != 0 ? rootView.findViewById(logoutBtnId) : null;
            final View debugBtn = debugBtnId != 0 ? rootView.findViewById(debugBtnId) : null;
            final View cancelBtn = cancelBtnId != 0 ? rootView.findViewById(cancelBtnId) : null;

            if (debugBtn != null) {
                debugBtn.setVisibility(View.VISIBLE);
                debugBtn.setFocusable(true);
                debugBtn.setFocusableInTouchMode(true);
            }

            final TextView extBtn = new TextView(context);
            extBtn.setTag(EXTENDED_BTN_TAG);
            extBtn.setId(View.generateViewId());
            extBtn.setText("Aapam Settings");
            extBtn.setTextColor(COLOR_TEXT_PRIMARY);
            extBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            extBtn.setTypeface(Typeface.DEFAULT_BOLD);
            extBtn.setGravity(Gravity.CENTER);
            extBtn.setSingleLine(true);
            extBtn.setMinWidth(dp(context, 156));
            extBtn.setMinHeight(dp(context, 36));
            extBtn.setPadding(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, 8));
            extBtn.setFocusable(true);
            extBtn.setFocusableInTouchMode(true);
            extBtn.setClickable(true);
            extBtn.setBackground(roundedRect(COLOR_BUTTON_BG, COLOR_BUTTON_BORDER, dp(context, 1), dp(context, 6)));

            extBtn.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        extBtn.setBackground(roundedRect(
                            COLOR_BUTTON_FOCUSED_BG, COLOR_BUTTON_FOCUSED_BG, dp(context, 2), dp(context, 6)));
                        extBtn.setTextColor(COLOR_BUTTON_FOCUSED_TEXT);
                        extBtn.animate().scaleX(1.06f).scaleY(1.06f).setDuration(120).start();
                    } else {
                        extBtn.setBackground(roundedRect(
                            COLOR_BUTTON_BG, COLOR_BUTTON_BORDER, dp(context, 1), dp(context, 6)));
                        extBtn.setTextColor(COLOR_TEXT_PRIMARY);
                        extBtn.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
                    }
                }
            });

            extBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AapamSettings.logDebug("[SettingsUI] Opening Aapam Settings dialog");
                    show(v.getContext());
                }
            });

            extBtn.setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (event.getAction() == KeyEvent.ACTION_DOWN) {
                        if (keyCode == KeyEvent.KEYCODE_DPAD_UP && debugBtn != null) {
                            debugBtn.requestFocus();
                            return true;
                        }
                        if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && cancelBtn != null && cancelBtn.getVisibility() == View.VISIBLE) {
                            cancelBtn.requestFocus();
                            return true;
                        }
                        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
                            return true;
                        }
                    }
                    if (event.getAction() == KeyEvent.ACTION_UP
                        && (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)) {
                        show(v.getContext());
                        return true;
                    }
                    return false;
                }
            });

            if (debugBtn != null) {
                debugBtn.setOnKeyListener(new View.OnKeyListener() {
                    @Override
                    public boolean onKey(View v, int keyCode, KeyEvent event) {
                        if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                            extBtn.requestFocus();
                            return true;
                        }
                        if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_UP && logoutBtn != null) {
                            logoutBtn.requestFocus();
                            return true;
                        }
                        return false;
                    }
                });
            }

            final ViewGroup parent = (ViewGroup) rootView;
            parent.addView(
                extBtn,
                new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            );
            extBtn.bringToFront();

            final View anchor = debugBtn != null ? debugBtn : logoutBtn;
            final Runnable syncPositionAndFocus = new Runnable() {
                @Override
                public void run() {
                    if (anchor != null && anchor.getWidth() > 0 && anchor.getHeight() > 0) {
                        int targetWidth = Math.max(anchor.getWidth(), dp(context, 156));
                        ViewGroup.LayoutParams lp = extBtn.getLayoutParams();
                        if (lp != null && lp.width != targetWidth) {
                            lp.width = targetWidth;
                            extBtn.setLayoutParams(lp);
                        }
                        int btnWidth = extBtn.getWidth() > 0 ? extBtn.getWidth() : targetWidth;
                        extBtn.setTranslationX(anchor.getRight() - btnWidth);
                        extBtn.setTranslationY(anchor.getBottom() + dp(context, 12));
                    } else {
                        int parentW = parent.getWidth();
                        int btnW = extBtn.getWidth() > 0 ? extBtn.getWidth() : dp(context, 156);
                        if (parentW > 0) {
                            extBtn.setTranslationX(parentW - btnW - dp(context, 48));
                        }
                        extBtn.setTranslationY(dp(context, 140));
                    }

                    if (logoutBtn != null && debugBtn != null) {
                        logoutBtn.setNextFocusDownId(debugBtn.getId());
                        debugBtn.setNextFocusUpId(logoutBtn.getId());
                        debugBtn.setNextFocusDownId(extBtn.getId());
                        extBtn.setNextFocusUpId(debugBtn.getId());
                    } else if (anchor != null) {
                        anchor.setNextFocusDownId(extBtn.getId());
                        extBtn.setNextFocusUpId(anchor.getId());
                    }
                    if (cancelBtn != null) {
                        extBtn.setNextFocusDownId(cancelBtn.getId());
                        cancelBtn.setNextFocusUpId(extBtn.getId());
                    }
                }
            };

            View.OnLayoutChangeListener layoutListener = new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(
                    View v, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom
                ) {
                    syncPositionAndFocus.run();
                }
            };
            if (anchor != null) {
                anchor.addOnLayoutChangeListener(layoutListener);
            }
            extBtn.addOnLayoutChangeListener(layoutListener);
            extBtn.post(syncPositionAndFocus);
            AapamSettings.logDebug("[SettingsUI] Attached button (logout="
                + (logoutBtn != null) + ", debug=" + (debugBtn != null) + ", cancel=" + (cancelBtn != null) + ")");
        } catch (Throwable t) {
            AapamSettings.logDebug("[SettingsUI] attach failed: " + t.getMessage());
        }
    }

    /**
     * Initializes settings and displays the patch settings dialog if the context can host a window.
     */
    public static void show(Context context) {
        if (context == null) {
            return;
        }
        AapamSettings.init(context);
        HotstarAccounts.autoSaveCurrentIfIdentified(context);

        Activity activity = findActivity(context);
        if (activity != null && (activity.isFinishing() || activity.isDestroyed())) {
            return;
        }

        Context dialogContext = activity != null ? activity : context;
        try {
            final Dialog dialog = new Dialog(dialogContext);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(true);

            final List<View> focusableItems = new ArrayList<>();
            View content = buildContentView(dialogContext, dialog, focusableItems);
            dialog.setContentView(content);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(COLOR_SCRIM));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            }

            if (!focusableItems.isEmpty()) {
                final View first = focusableItems.get(0);
                dialog.setOnShowListener(new DialogInterface.OnShowListener() {
                    @Override
                    public void onShow(DialogInterface d) {
                        first.post(new Runnable() {
                            @Override
                            public void run() {
                                first.requestFocus();
                            }
                        });
                    }
                });
            }

            dialog.show();
        } catch (Throwable t) {
            AapamSettings.logDebug("[SettingsUI] Dialog show failed: " + t.getMessage());
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            Context next = ((ContextWrapper) current).getBaseContext();
            if (next == current) {
                break;
            }
            current = next;
        }
        return null;
    }

    private static View buildContentView(Context context, final Dialog dialog, List<View> focusableItems) {
        FrameLayout root = new FrameLayout(context);
        root.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        int screenWidthPx = context.getResources().getDisplayMetrics().widthPixels;
        int maxCardWidthPx = dp(context, 576);
        int cardWidthPx = Math.min(maxCardWidthPx, Math.max(dp(context, 300), (int) (screenWidthPx * 0.65f)));

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(roundedRect(COLOR_CARD_BG, COLOR_CARD_BORDER, dp(context, 1), dp(context, 14)));
        int padH = dp(context, 22);
        int padV = dp(context, 18);
        card.setPadding(padH, padV, padH, padV);

        FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(
            cardWidthPx,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        );
        card.setLayoutParams(cardParams);

        // Header
        TextView titleView = new TextView(context);
        titleView.setText("Aapam Settings");
        titleView.setTextColor(COLOR_TEXT_PRIMARY);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        titleView.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        card.addView(titleView);

        TextView subtitleView = new TextView(context);
        subtitleView.setText("Toggle features with OK / Enter. Press Back to close.");
        subtitleView.setTextColor(COLOR_TEXT_SECONDARY);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subtitleParams.topMargin = dp(context, 2);
        subtitleParams.bottomMargin = dp(context, 12);
        subtitleView.setLayoutParams(subtitleParams);
        card.addView(subtitleView);

        // Scrollable toggle list
        ScrollView scrollView = new ScrollView(context);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setFocusable(false);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        );
        scrollView.setLayoutParams(scrollParams);

        LinearLayout listContainer = new LinearLayout(context);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        AapamSettings.Toggle[] toggles = AapamSettings.Toggle.ALL;
        for (int i = 0; i < toggles.length; i++) {
            if (toggles[i] == AapamSettings.Toggle.HIDE_4K_BADGE && !AapamSettings.isHide4kBadgePatchEnabled()) {
                continue;
            }
            if (toggles[i] == AapamSettings.Toggle.HIDE_LIVE_VIEW_COUNTER && !AapamSettings.isHideLiveViewCounterPatchEnabled()) {
                continue;
            }
            if (toggles[i] == AapamSettings.Toggle.HIDE_LIVE_BRAND_BADGE && !AapamSettings.isHideLiveBrandBadgePatchEnabled()) {
                continue;
            }
            View row = buildToggleRow(context, toggles[i]);
            row.setId(View.generateViewId());
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            if (!focusableItems.isEmpty()) {
                rowParams.topMargin = dp(context, 8);
            }
            row.setLayoutParams(rowParams);
            listContainer.addView(row);
            focusableItems.add(row);
        }

        // Multi-account dropdown row (only shown when the "Multi account support" patch is enabled)
        if (HotstarAccounts.isFeatureEnabled()) {
            final List<HotstarAccounts.AccountSlot> accountSlots = HotstarAccounts.listSlots(context);
            final boolean canSwitchAccount = accountSlots.size() >= 2;
            final String activeAccountLabel = HotstarAccounts.getActiveAccountLabel(context);
            String switchSubtitle;
            if (canSwitchAccount) {
                switchSubtitle = (activeAccountLabel != null ? activeAccountLabel : "Select account")
                    + "  \u25BE  (" + accountSlots.size() + " accounts)";
            } else if (activeAccountLabel != null) {
                switchSubtitle = "Active: " + activeAccountLabel + " (add another account to switch)";
            } else {
                switchSubtitle = "Sign in to auto-save your account";
            }
            View switchRow = buildActionRow(
                context,
                "Switch Account",
                switchSubtitle,
                canSwitchAccount ? new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                        showAccountsDialog(context);
                    }
                } : null
            );
            if (!canSwitchAccount) {
                switchRow.setAlpha(0.55f);
                switchRow.setFocusable(false);
                switchRow.setFocusableInTouchMode(false);
                switchRow.setClickable(false);
            }
            switchRow.setId(View.generateViewId());
            LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            switchParams.topMargin = dp(context, 8);
            switchRow.setLayoutParams(switchParams);
            listContainer.addView(switchRow);
            if (canSwitchAccount) {
                focusableItems.add(switchRow);
            }

            View addAccountRow = buildActionRow(
                context,
                "Add Account",
                "Opens a fresh login screen. Current account stays saved.",
                new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                        HotstarAccounts.startFreshLoginAndRestart(context);
                    }
                }
            );
            addAccountRow.setId(View.generateViewId());
            LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            addParams.topMargin = dp(context, 8);
            addAccountRow.setLayoutParams(addParams);
            listContainer.addView(addAccountRow);
            focusableItems.add(addAccountRow);
        }

        scrollView.addView(listContainer);
        card.addView(scrollView);

        // Footer Done button
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        footerParams.topMargin = dp(context, 14);
        footer.setLayoutParams(footerParams);

        final TextView doneButton = buildDoneButton(context, dialog);
        doneButton.setId(View.generateViewId());
        footer.addView(doneButton);
        focusableItems.add(doneButton);

        card.addView(footer);

        // Wire explicit Up/Down focus chain for predictable D-pad navigation
        int count = focusableItems.size();
        for (int i = 0; i < count; i++) {
            View current = focusableItems.get(i);
            int upId = i > 0 ? focusableItems.get(i - 1).getId() : current.getId();
            int downId = i < count - 1 ? focusableItems.get(i + 1).getId() : current.getId();
            current.setNextFocusUpId(upId);
            current.setNextFocusDownId(downId);
            current.setNextFocusLeftId(current.getId());
            current.setNextFocusRightId(current.getId());
        }

        root.addView(card);
        return root;
    }

    private static View buildActionRow(
        final Context context,
        String title,
        String subtitle,
        final Runnable onAction
    ) {
        final LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setFocusable(true);
        row.setFocusableInTouchMode(true);
        row.setClickable(true);
        int padH = dp(context, 15);
        int padV = dp(context, 10);
        row.setPadding(padH, padV, padH, padV);
        row.setBackground(roundedRect(COLOR_ROW_BG, COLOR_ROW_BORDER, dp(context, 1), dp(context, 10)));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        );
        textParams.rightMargin = dp(context, 12);
        textCol.setLayoutParams(textParams);

        TextView label = new TextView(context);
        label.setText(title);
        label.setTextColor(COLOR_TEXT_PRIMARY);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        label.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        label.setMaxLines(1);
        label.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(label);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView desc = new TextView(context);
            desc.setText(subtitle);
            desc.setTextColor(COLOR_TEXT_SECONDARY);
            desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            descParams.topMargin = dp(context, 2);
            desc.setLayoutParams(descParams);
            textCol.addView(desc);
        }

        TextView chevron = new TextView(context);
        chevron.setText(">");
        chevron.setTextColor(COLOR_TEXT_SECONDARY);
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        chevron.setTypeface(Typeface.DEFAULT_BOLD);

        row.addView(textCol);
        row.addView(chevron);

        row.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    row.setBackground(roundedRect(COLOR_ROW_FOCUSED_BG, COLOR_ROW_FOCUSED_BORDER, dp(context, 2), dp(context, 10)));
                } else {
                    row.setBackground(roundedRect(COLOR_ROW_BG, COLOR_ROW_BORDER, dp(context, 1), dp(context, 10)));
                }
            }
        });
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onAction != null) {
                    onAction.run();
                }
            }
        });
        row.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() == KeyEvent.ACTION_UP
                    && (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)) {
                    if (onAction != null) {
                        onAction.run();
                    }
                    return true;
                }
                return false;
            }
        });
        return row;
    }

    private static final String LOGIN_SWITCH_BTN_TAG = "aapam_login_switch_btn";

    /**
     * Adds a "Switch Account" pill at the bottom-center of the login screen when
     * Multi account support is enabled and at least one saved account exists.
     */
    public static void attachLoginAccountButton(View rootView) {
        if (!HotstarAccounts.isFeatureEnabled() || !(rootView instanceof ViewGroup) || rootView.getContext() == null) {
            return;
        }
        final Context context = rootView.getContext();
        AapamSettings.init(context);
        try {
            if (HotstarAccounts.listSlots(context).isEmpty()) {
                return;
            }
            if (rootView.findViewWithTag(LOGIN_SWITCH_BTN_TAG) != null) {
                return;
            }

            final TextView switchBtn = new TextView(context);
            switchBtn.setTag(LOGIN_SWITCH_BTN_TAG);
            switchBtn.setId(View.generateViewId());
            switchBtn.setText("Switch Account  \u25BE");
            switchBtn.setTextColor(COLOR_TEXT_PRIMARY);
            switchBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            switchBtn.setTypeface(Typeface.DEFAULT_BOLD);
            switchBtn.setGravity(Gravity.CENTER);
            switchBtn.setSingleLine(true);
            switchBtn.setMinWidth(dp(context, 190));
            switchBtn.setMinHeight(dp(context, 40));
            switchBtn.setPadding(dp(context, 20), dp(context, 10), dp(context, 20), dp(context, 10));
            switchBtn.setFocusable(true);
            switchBtn.setFocusableInTouchMode(true);
            switchBtn.setClickable(true);
            switchBtn.setBackground(roundedRect(COLOR_BUTTON_BG, COLOR_BUTTON_BORDER, dp(context, 1), dp(context, 8)));

            switchBtn.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        switchBtn.setBackground(roundedRect(
                            COLOR_BUTTON_FOCUSED_BG, COLOR_BUTTON_FOCUSED_BG, dp(context, 2), dp(context, 8)));
                        switchBtn.setTextColor(COLOR_BUTTON_FOCUSED_TEXT);
                        switchBtn.animate().scaleX(1.06f).scaleY(1.06f).setDuration(120).start();
                    } else {
                        switchBtn.setBackground(roundedRect(
                            COLOR_BUTTON_BG, COLOR_BUTTON_BORDER, dp(context, 1), dp(context, 8)));
                        switchBtn.setTextColor(COLOR_TEXT_PRIMARY);
                        switchBtn.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
                    }
                }
            });

            switchBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AapamSettings.logDebug("[SettingsUI] Opening Switch Account from login screen");
                    showAccountsDialog(v.getContext(), false);
                }
            });

            switchBtn.setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (event.getAction() == KeyEvent.ACTION_DOWN
                        && (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)) {
                        return true;
                    }
                    if (event.getAction() == KeyEvent.ACTION_UP
                        && (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)) {
                        showAccountsDialog(v.getContext(), false);
                        return true;
                    }
                    return false;
                }
            });

            final ViewGroup parent = (ViewGroup) rootView;
            parent.addView(
                switchBtn,
                new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            );
            switchBtn.bringToFront();

            final Runnable positionBottomCenter = new Runnable() {
                @Override
                public void run() {
                    int pw = parent.getWidth();
                    int ph = parent.getHeight();
                    int bw = switchBtn.getWidth() > 0 ? switchBtn.getWidth() : dp(context, 190);
                    int bh = switchBtn.getHeight() > 0 ? switchBtn.getHeight() : dp(context, 40);
                    if (pw > 0 && ph > 0) {
                        switchBtn.setTranslationX((pw - bw) / 2f);
                        switchBtn.setTranslationY(ph - bh - dp(context, 44));
                    }
                    wireLoginKeypadFocus(context, parent.getRootView(), switchBtn);
                }
            };
            View.OnLayoutChangeListener layoutListener = new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(
                    View v, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom
                ) {
                    positionBottomCenter.run();
                }
            };
            parent.addOnLayoutChangeListener(layoutListener);
            switchBtn.addOnLayoutChangeListener(layoutListener);
            switchBtn.post(positionBottomCenter);
            AapamSettings.logDebug("[SettingsUI] Attached login Switch Account button");
        } catch (Throwable t) {
            AapamSettings.logDebug("[SettingsUI] attachLoginAccountButton failed: " + t.getMessage());
        }
    }

    private static void wireLoginKeypadFocus(Context context, View root, final View switchBtn) {
        if (root == null || switchBtn == null) {
            return;
        }
        String pkg = context.getPackageName();
        String[] bottomKeys = new String[] { "key_delete", "key0", "key_remove" };
        View key0View = null;
        for (String name : bottomKeys) {
            int id = context.getResources().getIdentifier(name, "id", pkg);
            if (id == 0) {
                continue;
            }
            View key = root.findViewById(id);
            if (key == null) {
                continue;
            }
            if ("key0".equals(name)) {
                key0View = key;
            }
            key.setNextFocusDownId(switchBtn.getId());
            if ("key_delete".equals(name)) {
                key.setNextFocusLeftId(switchBtn.getId());
            }
            key.setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (event.getAction() == KeyEvent.ACTION_DOWN
                        && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                        switchBtn.requestFocus();
                        return true;
                    }
                    return false;
                }
            });
        }
        if (key0View != null) {
            final View upTarget = key0View;
            switchBtn.setNextFocusUpId(upTarget.getId());
            switchBtn.setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (event.getAction() == KeyEvent.ACTION_DOWN) {
                        if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                            upTarget.requestFocus();
                            return true;
                        }
                        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
                            return true;
                        }
                    }
                    if (event.getAction() == KeyEvent.ACTION_UP
                        && (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)) {
                        showAccountsDialog(v.getContext(), false);
                        return true;
                    }
                    return false;
                }
            });
        }
    }

    /**
     * Opens the TV-friendly multi-account manager dialog backed by {@link HotstarAccounts}.
     */
    public static void showAccountsDialog(Context context) {
        showAccountsDialog(context, true);
    }

    public static void showAccountsDialog(Context context, final boolean returnToSettings) {
        if (context == null) {
            return;
        }
        Activity activity = findActivity(context);
        if (activity != null && (activity.isFinishing() || activity.isDestroyed())) {
            return;
        }
        final Context dialogContext = activity != null ? activity : context;
        try {
            final Dialog dialog = new Dialog(dialogContext);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(true);

            final List<View> focusableItems = new ArrayList<>();
            FrameLayout root = new FrameLayout(dialogContext);
            root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ));
            root.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });

            int screenWidthPx = dialogContext.getResources().getDisplayMetrics().widthPixels;
            int cardWidthPx = Math.min(dp(dialogContext, 560), Math.max(dp(dialogContext, 300), (int) (screenWidthPx * 0.62f)));

            LinearLayout card = new LinearLayout(dialogContext);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setClickable(true);
            card.setBackground(roundedRect(COLOR_CARD_BG, COLOR_CARD_BORDER, dp(dialogContext, 1), dp(dialogContext, 14)));
            int padH = dp(dialogContext, 22);
            int padV = dp(dialogContext, 18);
            card.setPadding(padH, padV, padH, padV);
            card.setLayoutParams(new FrameLayout.LayoutParams(
                cardWidthPx,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ));

            TextView titleView = new TextView(dialogContext);
            titleView.setText("Select Account");
            titleView.setTextColor(COLOR_TEXT_PRIMARY);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            titleView.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            card.addView(titleView);

            TextView subtitleView = new TextView(dialogContext);
            subtitleView.setText("Press OK to switch and restart the app.");
            subtitleView.setTextColor(COLOR_TEXT_SECONDARY);
            subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subParams.topMargin = dp(dialogContext, 2);
            subParams.bottomMargin = dp(dialogContext, 12);
            subtitleView.setLayoutParams(subParams);
            card.addView(subtitleView);

            ScrollView scrollView = new ScrollView(dialogContext);
            scrollView.setVerticalScrollBarEnabled(false);
            scrollView.setFocusable(false);
            scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            ));

            LinearLayout listContainer = new LinearLayout(dialogContext);
            listContainer.setOrientation(LinearLayout.VERTICAL);
            listContainer.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            String activeId = HotstarAccounts.getActiveAccountId(dialogContext);
            List<HotstarAccounts.AccountSlot> slots = HotstarAccounts.listSlots(dialogContext);
            for (final HotstarAccounts.AccountSlot slot : slots) {
                boolean isActive = slot.id.equals(activeId);
                String rowTitle = (isActive ? "\u2713  " : "") + slot.label;
                String sub = isActive ? "Currently active" : "Switch to this account";
                View row = buildActionRow(dialogContext, rowTitle, sub, isActive ? new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                    }
                } : new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                        HotstarAccounts.switchToSlotAndRestart(dialogContext, slot.id);
                    }
                });
                row.setId(View.generateViewId());
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                );
                if (!focusableItems.isEmpty()) {
                    rp.topMargin = dp(dialogContext, 8);
                }
                row.setLayoutParams(rp);
                listContainer.addView(row);
                focusableItems.add(row);
            }

            scrollView.addView(listContainer);
            card.addView(scrollView);

            LinearLayout footer = new LinearLayout(dialogContext);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            footerParams.topMargin = dp(dialogContext, 14);
            footer.setLayoutParams(footerParams);

            final TextView backButton = buildDoneButton(dialogContext, dialog);
            backButton.setText("Back");
            backButton.setId(View.generateViewId());
            backButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    if (returnToSettings) {
                        show(dialogContext);
                    }
                }
            });
            footer.addView(backButton);
            focusableItems.add(backButton);
            card.addView(footer);

            int count = focusableItems.size();
            for (int i = 0; i < count; i++) {
                View current = focusableItems.get(i);
                int upId = i > 0 ? focusableItems.get(i - 1).getId() : current.getId();
                int downId = i < count - 1 ? focusableItems.get(i + 1).getId() : current.getId();
                current.setNextFocusUpId(upId);
                current.setNextFocusDownId(downId);
                current.setNextFocusLeftId(current.getId());
                current.setNextFocusRightId(current.getId());
            }

            root.addView(card);
            dialog.setContentView(root);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(COLOR_SCRIM));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            }

            if (!focusableItems.isEmpty()) {
                final View first = focusableItems.get(0);
                dialog.setOnShowListener(new DialogInterface.OnShowListener() {
                    @Override
                    public void onShow(DialogInterface d) {
                        first.post(new Runnable() {
                            @Override
                            public void run() {
                                first.requestFocus();
                            }
                        });
                    }
                });
            }
            dialog.show();
        } catch (Throwable t) {
            AapamSettings.logDebug("[Accounts] Dialog show failed: " + t.getMessage());
        }
    }

    private static View buildToggleRow(final Context context, final AapamSettings.Toggle toggle) {
        final LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setFocusable(true);
        row.setFocusableInTouchMode(true);
        row.setClickable(true);
        int padH = dp(context, 15);
        int padV = dp(context, 10);
        row.setPadding(padH, padV, padH, padV);
        row.setBackground(roundedRect(COLOR_ROW_BG, COLOR_ROW_BORDER, dp(context, 1), dp(context, 10)));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        );
        textParams.rightMargin = dp(context, 16);
        textCol.setLayoutParams(textParams);

        TextView label = new TextView(context);
        label.setText(toggle.getTitle());
        label.setTextColor(COLOR_TEXT_PRIMARY);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        label.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        label.setMaxLines(1);
        label.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(label);

        TextView desc = new TextView(context);
        desc.setText(toggle.getDescription());
        desc.setTextColor(COLOR_TEXT_SECONDARY);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        descParams.topMargin = dp(context, 3);
        desc.setLayoutParams(descParams);
        textCol.addView(desc);

        String restartNote = toggle.getRestartNote();
        if (restartNote != null && !restartNote.isEmpty()) {
            TextView note = new TextView(context);
            note.setText(restartNote);
            note.setTextColor(COLOR_TEXT_NOTE);
            note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            noteParams.topMargin = dp(context, 4);
            note.setLayoutParams(noteParams);
            textCol.addView(note);
        }

        row.addView(textCol);

        final ToggleSwitch toggleSwitch = new ToggleSwitch(context);
        boolean initial = AapamSettings.getBoolean(toggle);
        toggleSwitch.setChecked(initial);
        row.setContentDescription(buildRowDescription(toggle, initial));
        row.addView(toggleSwitch);

        final Runnable performToggle = new Runnable() {
            @Override
            public void run() {
                boolean next = !AapamSettings.getBoolean(toggle);
                AapamSettings.setBoolean(toggle, next);
                toggleSwitch.setChecked(next);
                row.setContentDescription(buildRowDescription(toggle, next));
            }
        };

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performToggle.run();
            }
        });

        row.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
                    if (event.getAction() == KeyEvent.ACTION_UP) {
                        performToggle.run();
                    }
                    return true;
                }
                return false;
            }
        });

        row.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    v.setBackground(roundedRect(
                        COLOR_ROW_FOCUSED_BG,
                        COLOR_ROW_FOCUSED_BORDER,
                        dp(context, 2),
                        dp(context, 12)
                    ));
                } else {
                    v.setBackground(roundedRect(
                        COLOR_ROW_BG,
                        COLOR_ROW_BORDER,
                        dp(context, 1),
                        dp(context, 12)
                    ));
                }
            }
        });

        return row;
    }

    private static TextView buildDoneButton(final Context context, final Dialog dialog) {
        final TextView button = new TextView(context);
        button.setText("Done");
        button.setTextColor(COLOR_TEXT_PRIMARY);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        button.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        button.setGravity(Gravity.CENTER);
        button.setFocusable(true);
        button.setFocusableInTouchMode(true);
        button.setClickable(true);
        button.setPadding(dp(context, 28), dp(context, 10), dp(context, 28), dp(context, 10));
        button.setBackground(roundedRect(COLOR_BUTTON_BG, COLOR_BUTTON_BORDER, dp(context, 1), dp(context, 10)));

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        button.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
                    if (event.getAction() == KeyEvent.ACTION_UP) {
                        dialog.dismiss();
                    }
                    return true;
                }
                return false;
            }
        });

        button.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    button.setTextColor(COLOR_BUTTON_FOCUSED_TEXT);
                    button.setBackground(roundedRect(
                        COLOR_BUTTON_FOCUSED_BG,
                        COLOR_BUTTON_FOCUSED_BG,
                        dp(context, 1),
                        dp(context, 10)
                    ));
                } else {
                    button.setTextColor(COLOR_TEXT_PRIMARY);
                    button.setBackground(roundedRect(
                        COLOR_BUTTON_BG,
                        COLOR_BUTTON_BORDER,
                        dp(context, 1),
                        dp(context, 10)
                    ));
                }
            }
        });

        return button;
    }

    private static String buildRowDescription(AapamSettings.Toggle toggle, boolean enabled) {
        return toggle.getTitle() + ", " + (enabled ? "On" : "Off");
    }

    private static GradientDrawable roundedRect(int fillColor, int strokeColor, int strokeWidthPx, int radiusPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fillColor);
        drawable.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) {
            drawable.setStroke(strokeWidthPx, strokeColor);
        }
        return drawable;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            context.getResources().getDisplayMetrics()
        ));
    }

    /**
     * Minimal theme-independent pill toggle switch for consistent rendering on Android TV.
     */
    private static final class ToggleSwitch extends FrameLayout {

        private final View thumb;
        private final int trackWidthPx;
        private final int trackHeightPx;
        private final int thumbSizePx;
        private final int thumbMarginPx;
        private boolean checked;

        ToggleSwitch(Context context) {
            super(context);
            trackWidthPx = dp(context, 52);
            trackHeightPx = dp(context, 28);
            thumbSizePx = dp(context, 22);
            thumbMarginPx = (trackHeightPx - thumbSizePx) / 2;

            setLayoutParams(new LinearLayout.LayoutParams(trackWidthPx, trackHeightPx));
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

            thumb = new View(context);
            GradientDrawable thumbDrawable = new GradientDrawable();
            thumbDrawable.setShape(GradientDrawable.OVAL);
            thumbDrawable.setColor(COLOR_SWITCH_THUMB);
            thumb.setBackground(thumbDrawable);

            LayoutParams thumbParams = new LayoutParams(thumbSizePx, thumbSizePx, Gravity.START | Gravity.CENTER_VERTICAL);
            thumbParams.leftMargin = thumbMarginPx;
            thumb.setLayoutParams(thumbParams);
            addView(thumb);

            applyState();
        }

        void setChecked(boolean checked) {
            this.checked = checked;
            applyState();
        }

        private void applyState() {
            GradientDrawable track = new GradientDrawable();
            track.setShape(GradientDrawable.RECTANGLE);
            track.setCornerRadius(trackHeightPx / 2f);
            track.setColor(checked ? COLOR_SWITCH_ON : COLOR_SWITCH_OFF);
            setBackground(track);

            LayoutParams lp = (LayoutParams) thumb.getLayoutParams();
            lp.leftMargin = checked ? (trackWidthPx - thumbSizePx - thumbMarginPx) : thumbMarginPx;
            thumb.setLayoutParams(lp);
            thumb.invalidate();
        }
    }
}
