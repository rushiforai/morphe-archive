package app.showshin.extension.chesscom.account;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.text.TextUtils;
import android.util.LruCache;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.UiKit;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.misc.Network;
import app.showshin.extension.chesscom.settings.Strings;
import app.showshin.extension.chesscom.theme.Accent;
import kotlin.jvm.functions.Function0;

/**
 * Home avatar long-press hook + minimalist Chess Studio Account Switcher sheet & settings panel.
 */
public final class AccountSwitcher {
    private static final int AMBER = 0xFFE6A23C;
    private static final int MAX_ACCOUNTS_WARN = 3;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> AVATARS = new LruCache<>(16);
    private static final AtomicBoolean EXPIRED_NOTIFIED = new AtomicBoolean(false);
    private static final AtomicBoolean SNAPSHOTTING = new AtomicBoolean(false);

    private static volatile boolean resolvedCombined;
    private static Method combinedClickableMethod;
    private static Object stagedAvatarClick;

    private AccountSwitcher() {}

    /** Replaced by AccountSwitcherPatch with "binary.class.Name#methodName" for Compose combinedClickable. */
    private static String combinedClickableTarget() {
        return "";
    }

    public static boolean isActive() {
        return Features.accountSwitcherPatched() && Features.isEnabled(Features.ACCOUNT_SWITCHER);
    }

    /**
     * Stages the avatar's original onClick and suppresses the inner clickable when active,
     * paired immediately with {@link #wrapStagedAvatarModifier(Object)} on the UI thread.
     */
    public static Object avatarOnClick(Object originalOnClick) {
        stagedAvatarClick = null;
        if (originalOnClick == null || !isActive() || resolveCombinedClickable() == null) {
            return originalOnClick;
        }
        stagedAvatarClick = originalOnClick;
        return null;
    }

    /**
     * Wraps the Home toolbar avatar Modifier with Compose combinedClickable using the click
     * staged by {@link #avatarOnClick(Object)}: tap opens Profile, long-press opens Account Switcher.
     */
    public static Object wrapStagedAvatarModifier(Object modifier) {
        Object originalOnClick = stagedAvatarClick;
        stagedAvatarClick = null;
        if (modifier == null || originalOnClick == null || !isActive()) return modifier;
        Method method = resolveCombinedClickable();
        if (method == null) return modifier;
        try {
            // R8 renames kotlin.Unit.INSTANCE in Chess.com; return null like ArrowsBar/LichessPuzzles.
            Function0<Object> onLongClick = () -> {
                MAIN.post(AccountSwitcher::openFromHomeAvatar);
                return null;
            };
            // Signature verified on ClickableKt.e: (Modifier, onClickLabel, onLongClickLabel, onLongClick, onClick).
            Object wrapped = method.invoke(null, modifier, null, null, onLongClick, originalOnClick);
            return wrapped != null ? wrapped : modifier;
        } catch (Throwable t) {
            Utils.logError("Failed to attach avatar long-click", t);
            return modifier;
        }
    }

    /** Auto-snapshots the signed-in account and runs the 24-hour background session check on Home. */
    public static void onActivityResumed(Activity activity) {
        if (activity == null || !isActive()) return;
        String name = activity.getClass().getName();
        if (!name.endsWith(".HomeActivity")) return;
        if (!SNAPSHOTTING.compareAndSet(false, true)) return;

        Context app = activity.getApplicationContext();
        Thread t = new Thread(() -> {
            try {
                AccountVault.snapshotCurrent(app);
                AccountVault.pollIfDue(app, false, (expired, changed) -> {
                    if (expired != null && !expired.isEmpty() && EXPIRED_NOTIFIED.compareAndSet(false, true)) {
                        String msg = expired.size() == 1
                            ? Strings.t("%s session expired — hold your avatar to sign in again", expired.get(0))
                            : Strings.t("%d saved accounts expired — hold your avatar to sign in again", expired.size());
                        Utils.toast(msg);
                    }
                });
            } finally {
                SNAPSHOTTING.set(false);
            }
        }, "AccountSnapshot");
        t.setDaemon(true);
        t.start();
    }

    private static void openFromHomeAvatar() {
        Activity activity = Utils.resumedActivity();
        if (activity == null || activity.isFinishing()) return;
        try {
            View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
            if (decor != null) decor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        } catch (Throwable ignored) {}
        showSheet(activity);
    }

    /** Shows the minimalist Chess Studio Account Switcher modal sheet from the Home avatar. */
    public static void showSheet(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        AccountVault.snapshotIfMissing(activity);

        int accent = Accent.current();
        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(UiKit.rounded(activity, UiKit.surface(), 20, UiKit.line()));
        sheet.setClipToOutline(true);
        sheet.setPadding(UiKit.dp(activity, 18), UiKit.dp(activity, 18), UiKit.dp(activity, 18), UiKit.dp(activity, 16));

        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
            .setView(sheet)
            .create();

        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            sheet.removeAllViews();
            List<AccountVault.Account> accounts = AccountVault.list(activity);

            // Header row: title + count pill + compact check button.
            LinearLayout top = new LinearLayout(activity);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);

            TextView title = UiKit.text(activity, Strings.t("Accounts"), 18, UiKit.TEXT);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            top.addView(title);

            if (!accounts.isEmpty()) {
                TextView pill = UiKit.text(activity, String.valueOf(accounts.size()), 11.5f, UiKit.MUTED);
                pill.setTypeface(Typeface.DEFAULT_BOLD);
                pill.setPadding(UiKit.dp(activity, 8), UiKit.dp(activity, 2), UiKit.dp(activity, 8), UiKit.dp(activity, 2));
                pill.setBackground(UiKit.rounded(activity, UiKit.elevated(), 99, UiKit.line()));
                LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pp.setMarginStart(UiKit.dp(activity, 8));
                top.addView(pill, pp);
            }

            View spacer = new View(activity);
            top.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

            if (accounts.size() > 1) {
                TextView checkBtn = UiKit.text(activity, Strings.t("Check"), 12, UiKit.MUTED);
                checkBtn.setTypeface(Typeface.DEFAULT_BOLD);
                checkBtn.setPadding(UiKit.dp(activity, 10), UiKit.dp(activity, 5), UiKit.dp(activity, 10), UiKit.dp(activity, 5));
                checkBtn.setBackground(UiKit.ripple(activity, UiKit.elevated(), 10, UiKit.line()));
                checkBtn.setOnClickListener(v -> {
                    checkBtn.setEnabled(false);
                    checkBtn.setText(Strings.t("Checking…"));
                    AccountVault.pollIfDue(activity, true, (expired, changed) -> MAIN.post(() -> {
                        if (!dialog.isShowing() || activity.isFinishing()) return;
                        rebuild[0].run();
                        Utils.toast(expired.isEmpty()
                            ? Strings.t("All saved sessions are active")
                            : Strings.t("%d saved session(s) expired", expired.size()));
                    }));
                });
                top.addView(checkBtn);
            }
            sheet.addView(top);

            ScrollView scroll = new ScrollView(activity);
            scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            LinearLayout listBox = new LinearLayout(activity);
            listBox.setOrientation(LinearLayout.VERTICAL);
            populateAccountRows(activity, listBox, accounts, accent, dialog::dismiss, rebuild[0]);
            scroll.addView(listBox);

            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sp.topMargin = UiKit.dp(activity, 12);
            sheet.addView(scroll, sp);

            TextView addBtn = UiKit.cta(activity, Strings.t("Add account"), accent);
            addBtn.setOnClickListener(v -> {
                dialog.dismiss();
                openAddAccount(activity, null);
            });
            LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ap.topMargin = UiKit.dp(activity, 14);
            sheet.addView(addBtn, ap);

            TextView tos = UiKit.text(activity,
                Strings.t("Chess.com's Terms of Service allow one account per person unless approved."),
                11, UiKit.MUTED);
            tos.setGravity(Gravity.CENTER);
            tos.setPadding(UiKit.dp(activity, 4), UiKit.dp(activity, 10), UiKit.dp(activity, 4), 0);
            sheet.addView(tos);
        };

        rebuild[0].run();
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int maxW = Math.min(UiKit.dp(activity, 360),
                Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.90f));
            w.setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    /** Renders the shared saved-accounts panel inside SettingsScreen's Account switcher subpage. */
    public static void populateAccountRows(Activity activity, LinearLayout container,
                                           List<AccountVault.Account> accounts, int accent,
                                           Runnable dismissBeforeAction, Runnable onChanged) {
        String activeId = AccountVault.currentAccountId(activity);
        if (accounts.isEmpty()) {
            TextView empty = UiKit.text(activity,
                Strings.t("No accounts saved yet. Sign in to save this account automatically."),
                13, UiKit.MUTED);
            empty.setPadding(UiKit.dp(activity, 4), UiKit.dp(activity, 8), UiKit.dp(activity, 4), UiKit.dp(activity, 8));
            container.addView(empty);
            return;
        }

        for (int i = 0; i < accounts.size(); i++) {
            AccountVault.Account acc = accounts.get(i);
            boolean isCurrent = acc.id.equals(activeId);

            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int padH = UiKit.dp(activity, 12);
            int padV = UiKit.dp(activity, 10);
            row.setPadding(padH, padV, padH, padV);
            int stroke = isCurrent ? accent : UiKit.line();
            row.setBackground(UiKit.ripple(activity, isCurrent ? UiKit.alpha(accent, 0x1E) : UiKit.elevated(), 13, stroke));

            row.addView(buildAvatarView(activity, acc, isCurrent ? accent : UiKit.line()));

            LinearLayout meta = new LinearLayout(activity);
            meta.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            mp.setMarginStart(UiKit.dp(activity, 11));
            mp.setMarginEnd(UiKit.dp(activity, 8));

            TextView nameView = UiKit.text(activity, acc.username, 14.5f, UiKit.TEXT);
            nameView.setTypeface(Typeface.DEFAULT_BOLD);
            nameView.setSingleLine(true);
            nameView.setEllipsize(TextUtils.TruncateAt.END);
            meta.addView(nameView);

            String statusText;
            int statusColor;
            if (isCurrent) {
                statusText = Strings.t("Active now");
                statusColor = accent;
            } else if (acc.expired) {
                statusText = Strings.t("Session expired · Tap to sign in");
                statusColor = AMBER;
            } else {
                statusText = formatStatus(acc);
                statusColor = UiKit.MUTED;
            }
            TextView sub = UiKit.text(activity, statusText, 12, statusColor);
            sub.setSingleLine(true);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            sub.setPadding(0, UiKit.dp(activity, 1), 0, 0);
            meta.addView(sub);
            row.addView(meta, mp);

            if (isCurrent) {
                TextView dot = UiKit.text(activity, "●", 11, accent);
                dot.setPadding(UiKit.dp(activity, 4), 0, UiKit.dp(activity, 4), 0);
                row.addView(dot);
            } else {
                TextView remove = UiKit.text(activity, "×", 18, UiKit.MUTED);
                remove.setGravity(Gravity.CENTER);
                remove.setContentDescription(Strings.t("Remove"));
                remove.setBackground(UiKit.ripple(activity, Color.TRANSPARENT, 99, 0));
                remove.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(activity, 32), UiKit.dp(activity, 32)));
                remove.setOnClickListener(v -> confirmRemove(activity, acc, onChanged));
                row.addView(remove);

                row.setOnClickListener(v -> {
                    if (dismissBeforeAction != null) dismissBeforeAction.run();
                    if (acc.expired) {
                        openAddAccount(activity, acc.email != null && !acc.email.isEmpty() ? acc.email : acc.username);
                    } else {
                        Utils.toast(Strings.t("Switching to %s…", acc.username));
                        Context app = activity.getApplicationContext();
                        Thread switcher = new Thread(() -> {
                            if (!AccountVault.switchTo(app, acc.id)) {
                                Utils.toast(Strings.t("Could not switch account"));
                            }
                        }, "AccountSwitch");
                        switcher.setDaemon(true);
                        switcher.start();
                    }
                });
            }

            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) rp.topMargin = UiKit.dp(activity, 8);
            container.addView(row, rp);
        }

        if (accounts.size() >= MAX_ACCOUNTS_WARN) {
            TextView warn = UiKit.text(activity,
                Strings.t("Tip: keeping many accounts is discouraged under Chess.com's single-account policy."),
                11.5f, AMBER);
            warn.setPadding(UiKit.dp(activity, 4), UiKit.dp(activity, 10), UiKit.dp(activity, 4), 0);
            container.addView(warn);
        }
    }

    private static String formatStatus(AccountVault.Account acc) {
        if (acc.lastCheckedAt <= 0L) return Strings.t("Tap to switch");
        long ageH = Math.max(0L, (System.currentTimeMillis() - acc.lastCheckedAt) / (60L * 60L * 1000L));
        if (ageH < 1L) return Strings.t("Verified just now");
        if (ageH < 24L) return Strings.t("Verified %dh ago", ageH);
        return Strings.t("Tap to switch");
    }

    private static void confirmRemove(Activity activity, AccountVault.Account acc, Runnable onChanged) {
        UiKit.showDialog(
            activity,
            Strings.t("Remove %s?", acc.username),
            Strings.t("Removes the saved local session from this device. Your Chess.com account is not affected."),
            null,
            Strings.t("Remove"),
            () -> {
                AccountVault.remove(activity, acc.id);
                if (onChanged != null) onChanged.run();
            },
            Strings.t("Cancel"),
            null,
            UiKit.DANGER
        );
    }

    /**
     * Snapshots the current account and opens Chess.com's native login screen so pressing Back
     * keeps the user signed in safely while completing login automatically adds the new account.
     * Shows a clear Chess.com ToS notice before adding a new account (skipped when re-signing an
     * already-saved expired account).
     */
    public static void openAddAccount(Activity activity, String prefillIdentity) {
        if (activity == null || activity.isFinishing()) return;
        boolean isNewAccount = prefillIdentity == null || prefillIdentity.isEmpty();
        if (isNewAccount) {
            UiKit.showDialog(
                activity,
                Strings.t("Before adding an account"),
                Strings.t("Chess.com's Terms of Service allow one account per person unless approved — using multiple accounts is discouraged. Your current session stays saved locally with no password stored."),
                null,
                Strings.t("Continue"),
                () -> launchLoginScreen(activity, null),
                Strings.t("Cancel"),
                null,
                Accent.current()
            );
        } else {
            launchLoginScreen(activity, prefillIdentity);
        }
    }

    private static void launchLoginScreen(Activity activity, String prefillIdentity) {
        if (activity == null || activity.isFinishing()) return;
        AccountVault.snapshotCurrent(activity);
        Intent intent = buildLoginIntent(activity, prefillIdentity);
        if (intent == null || !Utils.startScreen(activity, intent)) {
            Utils.toast(Strings.t("Could not open login screen"));
        }
    }

    private static Intent buildLoginIntent(Context context, String prefillIdentity) {
        try {
            Class<?> actCls = Class.forName("com.chess.welcome.impl.authentication.login.AnyFactorLoginActivity");
            Intent intent = new Intent(context, actCls);
            try {
                Class<?> extrasCls = Class.forName("com.chess.welcome.impl.authentication.login.AnyFactorLoginExtras");
                Object extras = extrasCls
                    .getConstructor(boolean.class, Integer.class, boolean.class, Uri.class, String.class)
                    .newInstance(false, null, false, null,
                        (prefillIdentity == null || prefillIdentity.isEmpty()) ? null : prefillIdentity);
                if (extras instanceof Parcelable) {
                    intent.putExtra("viewModelExtrasBundle", (Parcelable) extras);
                }
            } catch (Throwable ignored) {
                // Launch without prefilled extras if constructor signature changed.
            }
            return intent;
        } catch (Throwable t) {
            Utils.logError("AnyFactorLoginActivity not found", t);
            return null;
        }
    }

    // ==================== CIRCULAR AVATAR LOADER ====================

    private static View buildAvatarView(Context context, AccountVault.Account acc, int ringColor) {
        int size = UiKit.dp(context, 38);
        ImageView iv = new ImageView(context);
        iv.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setBackground(UiKit.rounded(context, UiKit.surface(), 99, ringColor));
        iv.setImageBitmap(monogramBitmap(acc.username, size));

        String url = acc.avatarUrl;
        if (url != null && url.startsWith("http")) {
            Bitmap cached = AVATARS.get(url);
            if (cached != null) {
                iv.setImageBitmap(cached);
            } else {
                iv.setTag(url);
                Thread loader = new Thread(() -> {
                    Bitmap bmp = fetchCircleBitmap(url, size);
                    if (bmp == null) return;
                    AVATARS.put(url, bmp);
                    MAIN.post(() -> {
                        if (url.equals(iv.getTag())) iv.setImageBitmap(bmp);
                    });
                }, "AccountAvatar");
                loader.setDaemon(true);
                loader.start();
            }
        }
        return iv;
    }

    private static Bitmap monogramBitmap(String username, int size) {
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(UiKit.surface());
        c.drawCircle(size / 2f, size / 2f, size / 2f, bg);

        String letter = (username != null && !username.isEmpty())
            ? username.substring(0, 1).toUpperCase(Locale.US) : "?";
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(UiKit.TEXT);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(size * 0.44f);
        Paint.FontMetrics fm = text.getFontMetrics();
        float y = size / 2f - (fm.ascent + fm.descent) / 2f;
        c.drawText(letter, size / 2f, y, text);
        return out;
    }

    private static Bitmap fetchCircleBitmap(String url, int size) {
        HttpURLConnection conn = null;
        try {
            conn = Network.openConnection(url);
            conn.setConnectTimeout(5_000);
            conn.setReadTimeout(5_000);
            if (conn.getResponseCode() != 200) return null;
            try (InputStream in = conn.getInputStream()) {
                Bitmap raw = BitmapFactory.decodeStream(in);
                if (raw == null || raw.getWidth() <= 0 || raw.getHeight() <= 0) return null;
                Bitmap scaled = Bitmap.createScaledBitmap(raw, size, size, true);
                if (scaled != raw) raw.recycle();
                Bitmap circle = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(circle);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setShader(new BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
                canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
                scaled.recycle();
                return circle;
            }
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static Method resolveCombinedClickable() {
        if (resolvedCombined) return combinedClickableMethod;
        synchronized (AccountSwitcher.class) {
            if (resolvedCombined) return combinedClickableMethod;
            try {
                String spec = combinedClickableTarget();
                int sep = spec.indexOf('#');
                if (sep > 0) {
                    Class<?> cls = Class.forName(spec.substring(0, sep));
                    String mName = spec.substring(sep + 1);
                    for (Method m : cls.getDeclaredMethods()) {
                        Class<?>[] p = m.getParameterTypes();
                        if (m.getName().equals(mName) && p.length == 5
                            && p[1] == String.class && p[2] == String.class
                            && p[3] == Function0.class && p[4] == Function0.class) {
                            m.setAccessible(true);
                            combinedClickableMethod = m;
                            break;
                        }
                    }
                }
            } catch (Throwable t) {
                Utils.logError("Could not resolve combinedClickable", t);
            }
            resolvedCombined = true;
            return combinedClickableMethod;
        }
    }
}
