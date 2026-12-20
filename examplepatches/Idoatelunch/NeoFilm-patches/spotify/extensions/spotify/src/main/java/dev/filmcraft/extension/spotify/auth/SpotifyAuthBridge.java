package dev.filmcraft.extension.spotify.auth;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import dev.filmcraft.extension.spotify.mornye.MornyeAppHooks;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Bridges FilmCraft's browser OAuth login into Spotify's own NativeCredentialsStorage.
 *
 * No passwords, OAuth tokens, authorization codes, or auth blobs are ever logged.
 */
public final class SpotifyAuthBridge {
    private static final String TAG = "FilmCraftAuth";
    private static final String BUTTON_TAG = "filmcraft_browser_oauth_btn";
    private static final String CREDS_CLASS = "com.spotify.authentication.credentials.SerializableCredentials";
    private static final String AUTH_BLOB_HOLDER = "p.po8";
    private static final String AUTH_USER_HOLDER = "p.hr8";
    private static final String ACCESS_TOKEN_HOLDER = "p.sc";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Object capturedStorage;
    private static volatile Object capturedAuthService;
    private static volatile String capturedDeviceId;

    private SpotifyAuthBridge() {}

    /**
     * Hooked from Spotify's AuthTriggerService (Lp/er8) constructor.
     */
    public static void captureAuthService(Object authService) {
        if (authService != null) {
            capturedAuthService = authService;
        }
        Log.i(TAG, "AuthTriggerService hook attached (service=" + (capturedAuthService != null) + ")");
    }

    /**
     * Hooked from AuthTriggerService.b(authEvent) to record non-sensitive auth transitions.
     */
    public static void logAuthEvent(Object event) {
        if (event == null) {
            Log.i(TAG, "AuthEvent: null");
            return;
        }
        String clsName = event.getClass().getName();
        if ("p.uu8".equals(clsName)) {
            Log.i(TAG, "AuthEvent: LoggedIn");
            Context ctx = MornyeAppHooks.getAppContext();
            dev.filmcraft.extension.spotify.mornye.SpotifyMetadataBridge.scheduleAutoEnableLocalFiles(ctx, 1_500L);
            return;
        }
        if ("p.wu8".equals(clsName)) {
            String reason = "unknown";
            try {
                Object enumVal = event.getClass().getField("a").get(event);
                if (enumVal instanceof Enum) {
                    reason = ((Enum<?>) enumVal).name();
                } else if (enumVal != null) {
                    reason = enumVal.toString();
                }
            } catch (Throwable ignored) {
            }
            Log.w(TAG, "AuthEvent: LoggedOut reason=" + reason);
            Context ctx = dev.filmcraft.extension.spotify.mornye.MornyeAppHooks.getAppContext();
            if ("USER_INITIATED".equals(reason)) {
                SpotifyBrowserAuth.clearSavedSession(ctx);
            } else if ("NOT_LOGGED_IN".equals(reason) || "FORCED_LOGOUT".equals(reason)) {
                SpotifyBrowserAuth.tryRestoreSessionIfNeeded(ctx);
            }
            return;
        }
        Log.i(TAG, "AuthEvent: " + clsName);
    }

    /**
     * Hooked from Spotify's startup immediately after PrefsCredentialsStorage.create(...).
     */
    public static void captureStorage(Object storage, String deviceId) {
        if (storage != null) {
            capturedStorage = storage;
        }
        if (deviceId != null && !deviceId.isEmpty()) {
            capturedDeviceId = deviceId;
        }
        String bootState = "";
        if (storage != null) {
            try {
                boolean stored = storage.getClass().getMethod("getStoredCredentials").invoke(storage) != null;
                Object savedObj = storage.getClass().getMethod("getSavedUsernames").invoke(storage);
                int count = savedObj instanceof java.util.List ? ((java.util.List<?>) savedObj).size() : -1;
                boolean rem = Boolean.TRUE.equals(storage.getClass().getMethod("getRememberMeMode").invoke(storage));
                bootState = ", bootStored=" + stored + ", bootSaved=" + count + ", bootRem=" + rem;
            } catch (Throwable ignored) {
            }
        }
        Log.i(TAG, "Credentials storage hook attached (storage=" + (capturedStorage != null)
                + ", deviceIdLen=" + (capturedDeviceId != null ? capturedDeviceId.length() : 0) + bootState + ")");
    }

    public static boolean hasStorage() {
        return capturedStorage != null;
    }

    public static String getDeviceId() {
        return capturedDeviceId;
    }

    /**
     * Hooked from LoginActivity.onCreate(...) right after setContentView(...).
     * Replaces Spotify's failing native "Sign up free" and "Log in" controls with
     * the working browser OAuth sign-in flow plus a clear explanation note.
     */
    public static void attachLoginButton(final Activity activity) {
        if (activity == null) return;
        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return;
        decor.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (activity.isFinishing() || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
                        return;
                    }
                    ViewGroup content = activity.findViewById(android.R.id.content);
                    if (content == null || content.findViewWithTag(BUTTON_TAG) != null) {
                        return;
                    }

                    // Cover Spotify's native LoginActivity controls so failing "Sign up free" and
                    // "Log in" buttons cannot be seen or tapped.
                    final FrameLayout overlay = new FrameLayout(activity);
                    overlay.setTag(BUTTON_TAG);
                    overlay.setBackgroundColor(Color.parseColor("#121212"));
                    overlay.setClickable(true);
                    overlay.setFocusable(true);
                    overlay.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));

                    final ScrollView scroll = new ScrollView(activity);
                    scroll.setFillViewport(true);
                    scroll.setLayoutParams(new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));

                    final LinearLayout column = new LinearLayout(activity);
                    column.setOrientation(LinearLayout.VERTICAL);
                    column.setGravity(Gravity.CENTER);
                    int padH = dp(activity, 24);
                    int padTop = resolveStatusBarHeight(activity) + dp(activity, 32);
                    int padBottom = dp(activity, 32);
                    column.setPadding(padH, padTop, padH, padBottom);

                    if (Build.VERSION.SDK_INT >= 20) {
                        overlay.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                            @Override
                            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                                int top = insets.getSystemWindowInsetTop();
                                int bottom = insets.getSystemWindowInsetBottom();
                                column.setPadding(
                                        padH,
                                        (top > 0 ? top : resolveStatusBarHeight(activity)) + dp(activity, 32),
                                        padH,
                                        bottom + dp(activity, 32)
                                );
                                return insets;
                            }
                        });
                    }

                    TextView title = new TextView(activity);
                    title.setText("SongCraft Mornye");
                    title.setTextColor(Color.WHITE);
                    title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
                    title.setTypeface(Typeface.DEFAULT_BOLD);
                    title.setGravity(Gravity.CENTER);
                    column.addView(title);

                    TextView subtitle = new TextView(activity);
                    subtitle.setText("Spotify with on-device Mornye downloads");
                    subtitle.setTextColor(Color.parseColor("#B3B3B3"));
                    subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                    subtitle.setGravity(Gravity.CENTER);
                    LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    subLp.topMargin = dp(activity, 6);
                    subLp.bottomMargin = dp(activity, 28);
                    subtitle.setLayoutParams(subLp);
                    column.addView(subtitle);

                    final Button btn = new Button(activity);
                    btn.setAllCaps(false);
                    btn.setText("Sign in with Browser");
                    btn.setTextColor(Color.BLACK);
                    btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
                    btn.setTypeface(Typeface.DEFAULT_BOLD);
                    btn.setMinHeight(dp(activity, 50));
                    btn.setMinimumHeight(dp(activity, 50));
                    btn.setPadding(dp(activity, 24), dp(activity, 12), dp(activity, 24), dp(activity, 12));

                    GradientDrawable btnBg = new GradientDrawable();
                    btnBg.setShape(GradientDrawable.RECTANGLE);
                    btnBg.setCornerRadius(dp(activity, 26));
                    btnBg.setColor(Color.parseColor("#1DB954"));
                    btn.setBackground(btnBg);
                    LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    btn.setLayoutParams(btnLp);
                    btn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            SpotifyBrowserAuth.start(activity);
                        }
                    });
                    column.addView(btn);

                    LinearLayout noteCard = new LinearLayout(activity);
                    noteCard.setOrientation(LinearLayout.VERTICAL);
                    GradientDrawable noteBg = new GradientDrawable();
                    noteBg.setShape(GradientDrawable.RECTANGLE);
                    noteBg.setCornerRadius(dp(activity, 14));
                    noteBg.setColor(Color.parseColor("#1E1E1E"));
                    noteBg.setStroke(dp(activity, 1), Color.parseColor("#2E2E2E"));
                    noteCard.setBackground(noteBg);
                    noteCard.setPadding(dp(activity, 16), dp(activity, 14), dp(activity, 16), dp(activity, 14));
                    LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    noteLp.topMargin = dp(activity, 18);
                    noteCard.setLayoutParams(noteLp);

                    TextView noteTitle = new TextView(activity);
                    noteTitle.setText("Why browser sign-in?");
                    noteTitle.setTextColor(Color.WHITE);
                    noteTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                    noteTitle.setTypeface(Typeface.DEFAULT_BOLD);
                    noteCard.addView(noteTitle);

                    TextView noteBody = new TextView(activity);
                    noteBody.setText(
                            "Spotify rejects the native \"Sign up free\" and \"Log in\" flows on re-signed apps, so those buttons have been replaced.\n\n"
                                    + "How it works: tapping \"Sign in with Browser\" opens Spotify's official sign-in page in your browser using OAuth 2.0 (PKCE) and redirects back automatically. Your password is never seen or stored by SongCraft, and your session stays saved securely with Android Keystore."
                    );
                    noteBody.setTextColor(Color.parseColor("#B3B3B3"));
                    noteBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    noteBody.setLineSpacing(dp(activity, 2), 1f);
                    LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    bodyLp.topMargin = dp(activity, 6);
                    noteBody.setLayoutParams(bodyLp);
                    noteCard.addView(noteBody);
                    column.addView(noteCard);

                    Button guideBtn = new Button(activity);
                    guideBtn.setAllCaps(false);
                    guideBtn.setText("Instructions (Recommended)");
                    guideBtn.setTextColor(Color.parseColor("#1ED760"));
                    guideBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                    guideBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    guideBtn.setMinHeight(dp(activity, 44));
                    guideBtn.setMinimumHeight(dp(activity, 44));
                    guideBtn.setPadding(dp(activity, 20), dp(activity, 10), dp(activity, 20), dp(activity, 10));
                    GradientDrawable guideBg = new GradientDrawable();
                    guideBg.setShape(GradientDrawable.RECTANGLE);
                    guideBg.setCornerRadius(dp(activity, 22));
                    guideBg.setColor(Color.parseColor("#1E1E1E"));
                    guideBg.setStroke(dp(activity, 1), Color.parseColor("#1DB954"));
                    guideBtn.setBackground(guideBg);
                    LinearLayout.LayoutParams guideLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    guideLp.topMargin = dp(activity, 16);
                    guideBtn.setLayoutParams(guideLp);
                    guideBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            MornyeAppHooks.openInstructions(activity);
                        }
                    });
                    column.addView(guideBtn);

                    scroll.addView(column);
                    overlay.addView(scroll);
                    content.addView(overlay);
                    if (Build.VERSION.SDK_INT >= 20) {
                        overlay.requestApplyInsets();
                    }
                    Log.i(TAG, "Replaced native login buttons with browser sign-in screen");
                } catch (Throwable t) {
                    Log.e(TAG, "Failed to attach browser sign-in screen: " + t.getClass().getSimpleName());
                }
            }
        });
    }

    /**
     * Persists AP-exchanged reusable credentials into Spotify's own encrypted
     * NativeCredentialsStorage, confirms readback, zeroes the caller's byte array,
     * and restarts the app process so Spotify boots using StoredCredential.
     *
     * Must be called off the main thread.
     */
    public static void persistAndRestart(
            final Activity activity,
            final String username,
            final byte[] authBlob,
            final String deviceId
    ) {
        persistAndRestart(activity, activity != null ? activity.getApplicationContext() : null, username, authBlob, deviceId);
    }

    public static void persistAndRestart(
            final Activity activity,
            final Context appCtx,
            final String username,
            final byte[] authBlob,
            final String deviceId
    ) {
        persistAndRestart(activity, appCtx, username, authBlob, deviceId, null, 0L);
    }

    public static void persistAndRestart(
            final Activity activity,
            final Context appCtx,
            final String username,
            final byte[] authBlob,
            final String deviceId,
            final String accessToken,
            final long expiresInSec
    ) {
        persistAndOpen(activity, appCtx, username, authBlob, deviceId, accessToken, expiresInSec, true);
    }

    public static void persistAndOpen(
            final Activity activity,
            final Context appCtx,
            final String username,
            final byte[] authBlob,
            final String deviceId,
            final String accessToken,
            final long expiresInSec,
            final boolean interactive
    ) {
        if (authBlob == null || authBlob.length == 0 || username == null || username.isEmpty()) {
            zeroize(authBlob);
            if (interactive) {
                showError(activity, "Missing credentials returned by Spotify.");
            }
            return;
        }
        try {
            Object authService = waitForAuthService(5000L);
            if (authService != null) {
                Log.i(TAG, "Persisting credentials via Spotify AuthTriggerService (blobLen=" + authBlob.length
                        + ", hasToken=" + (accessToken != null && !accessToken.isEmpty())
                        + ", interactive=" + interactive + ")");
                Class<?> blobClass = Class.forName(AUTH_BLOB_HOLDER);
                Class<?> userClass = Class.forName(AUTH_USER_HOLDER);
                Class<?> tokenClass = Class.forName(ACCESS_TOKEN_HOLDER);

                Object tokenObj = null;
                if (accessToken != null && !accessToken.isEmpty()) {
                    long ttlMs = (expiresInSec > 0 ? expiresInSec : 3600L) * 1000L;
                    java.util.Date expiry = new java.util.Date(System.currentTimeMillis() + ttlMs);
                    tokenObj = tokenClass.getConstructor(String.class, String.class, java.util.Date.class)
                            .newInstance("Bearer", accessToken, expiry);
                }
                Object authBlobObj = blobClass.getConstructor(String.class, byte[].class)
                        .newInstance(username, authBlob.clone());
                Object userObj = userClass.getConstructor(String.class, tokenClass, blobClass)
                        .newInstance(username, tokenObj, authBlobObj);

                Method store = authService.getClass().getMethod("a", userClass, boolean.class);
                store.invoke(authService, userObj, Boolean.TRUE);
                Log.i(TAG, "AuthTriggerService.storeUser invoked (ok)");

                logAuthSnapshot("post-store", capturedStorage);

                final Context launchCtx = appCtx != null ? appCtx : (activity != null ? activity.getApplicationContext() : null);
                final Runnable openMain = new Runnable() {
                    @Override
                    public void run() {
                        if (launchCtx != null) {
                            if (interactive) {
                                Toast.makeText(launchCtx, "Signed in — opening Spotify…", Toast.LENGTH_SHORT).show();
                            }
                            try {
                                Intent launch = launchCtx.getPackageManager().getLaunchIntentForPackage(launchCtx.getPackageName());
                                if (launch != null) {
                                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    launchCtx.startActivity(launch);
                                }
                            } catch (Throwable t) {
                                Log.e(TAG, "Failed launching MainActivity: " + t.getClass().getSimpleName());
                            }
                        }
                    }
                };
                if (interactive) {
                    MAIN.postDelayed(openMain, 1200L);
                } else {
                    MAIN.postDelayed(openMain, 300L);
                }
                return;
            }

            Object storage = waitForStorage(3000L);
            if (storage == null) {
                showError(activity, "Spotify credentials storage is not initialized yet. Please wait a moment and try again.");
                return;
            }
            String resolvedDeviceId = (deviceId != null && !deviceId.isEmpty())
                    ? deviceId
                    : capturedDeviceId;
            if (resolvedDeviceId == null || resolvedDeviceId.isEmpty()) {
                showError(activity, "Spotify device identifier is unavailable.");
                return;
            }

            Log.i(TAG, "Persisting credentials via NativeCredentialsStorage (deviceIdLen="
                    + resolvedDeviceId.length() + ", blobLen=" + authBlob.length + ")");

            Class<?> credsClass = Class.forName(CREDS_CLASS);
            Constructor<?> ctor = credsClass.getConstructor(String.class, byte[].class, String.class);
            Object creds = ctor.newInstance(username, authBlob, resolvedDeviceId);

            Method save = storage.getClass().getMethod("saveLoginDetails", credsClass, String.class, boolean.class);
            save.invoke(storage, creds, username, Boolean.TRUE);

            Method getStored = storage.getClass().getMethod("getStoredCredentials");
            Object readBack = getStored.invoke(storage);
            if (readBack == null) {
                try {
                    Method getSaved = storage.getClass().getMethod("getSavedUsernames");
                    Object savedObj = getSaved.invoke(storage);
                    int savedCount = savedObj instanceof java.util.List ? ((java.util.List<?>) savedObj).size() : -1;
                    Method getRem = storage.getClass().getMethod("getRememberMeMode");
                    boolean rem = Boolean.TRUE.equals(getRem.invoke(storage));
                    Method getForUser = storage.getClass().getMethod("getStoredCredentialsForUser", String.class);
                    Object forUser = getForUser.invoke(storage, username);
                    Log.w(TAG, "Immediate readback null (savedCount=" + savedCount
                            + ", rememberMe=" + rem + ", forUserPresent=" + (forUser != null) + ")");

                    // Explicitly enable remember-me and retry readback once after brief settle.
                    Method setRem = storage.getClass().getMethod("setRememberMeMode", String.class, boolean.class);
                    setRem.invoke(storage, username, Boolean.TRUE);
                    Thread.sleep(250L);
                    readBack = getStored.invoke(storage);
                    Object savedObj2 = getSaved.invoke(storage);
                    int savedCount2 = savedObj2 instanceof java.util.List ? ((java.util.List<?>) savedObj2).size() : -1;
                    boolean rem2 = Boolean.TRUE.equals(getRem.invoke(storage));
                    Object forUser2 = getForUser.invoke(storage, username);
                    Log.w(TAG, "Retry readback (storedPresent=" + (readBack != null)
                            + ", savedCount=" + savedCount2 + ", rememberMe=" + rem2
                            + ", forUserPresent=" + (forUser2 != null) + ")");
                } catch (Throwable diagErr) {
                    Log.w(TAG, "Readback diagnostics failed: " + diagErr.getClass().getSimpleName()
                            + ": " + safeMsg(diagErr));
                }
            }
            if (readBack == null) {
                showError(activity, "Spotify did not retain the saved credentials.");
                return;
            }

            Log.i(TAG, "Saved reusable credentials via NativeCredentialsStorage (readback=ok, blobLen="
                    + authBlob.length + "); restarting app.");

            final Context restartCtx = appCtx != null ? appCtx : (activity != null ? activity.getApplicationContext() : null);
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    if (restartCtx != null) {
                        Toast.makeText(restartCtx, "Signed in — restarting Spotify…", Toast.LENGTH_SHORT).show();
                    }
                    MAIN.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            restartProcess(activity, restartCtx);
                        }
                    }, 350L);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Failed saving credentials: " + t.getClass().getName() + ": " + safeMsg(t));
            showError(activity, "Could not save Spotify session (" + t.getClass().getSimpleName() + ").");
        } finally {
            zeroize(authBlob);
        }
    }

    private static void logAuthSnapshot(String label, Object storage) {
        boolean storedPresent = false;
        int savedCount = -1;
        boolean rem = false;
        if (storage != null) {
            try {
                storedPresent = storage.getClass().getMethod("getStoredCredentials").invoke(storage) != null;
                Object savedObj = storage.getClass().getMethod("getSavedUsernames").invoke(storage);
                if (savedObj instanceof java.util.List) {
                    savedCount = ((java.util.List<?>) savedObj).size();
                }
                rem = Boolean.TRUE.equals(storage.getClass().getMethod("getRememberMeMode").invoke(storage));
            } catch (Throwable ignored) {
            }
        }
        Log.i(TAG, "Snapshot[" + label + "] storedPresent=" + storedPresent
                + ", savedCount=" + savedCount + ", rememberMe=" + rem);
    }

    private static Object waitForAuthService(long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (capturedAuthService == null && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return capturedAuthService;
    }

    private static Object waitForStorage(long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (capturedStorage == null && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return capturedStorage;
    }

    private static void restartProcess(Activity activity, Context appCtx) {
        try {
            Context ctx = activity != null ? activity : appCtx;
            if (ctx != null) {
                Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    ctx.startActivity(launch);
                }
            }
            if (activity != null) {
                activity.finishAffinity();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed launching restart intent: " + t.getClass().getSimpleName());
        }
        Runtime.getRuntime().exit(0);
    }

    static void showError(final Activity activity, final String message) {
        Log.w(TAG, "Auth error: " + message);
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (activity == null || activity.isFinishing()
                        || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
                    return;
                }
                new AlertDialog.Builder(activity)
                        .setTitle("Browser Sign-In Failed")
                        .setMessage(message)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    private static void zeroize(byte[] data) {
        if (data != null) {
            Arrays.fill(data, (byte) 0);
        }
    }

    private static String safeMsg(Throwable t) {
        String m = t.getMessage();
        return m != null ? m : "";
    }

    private static int dp(Context ctx, int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                ctx.getResources().getDisplayMetrics()
        );
    }

    private static int resolveStatusBarHeight(Context ctx) {
        int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resId > 0) {
            return ctx.getResources().getDimensionPixelSize(resId);
        }
        return dp(ctx, 24);
    }
}
