import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.widget.TextView;
import app.vibegram.extension.settings.VibeGramDiagnostics;
import app.vibegram.extension.settings.VibeGramGhostBadgeDrawable;
import app.vibegram.extension.settings.VibeGramLog;
import app.vibegram.extension.settings.VibeGramSettingItem;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramSettingsStore;
import app.vibegram.extension.settings.VibeGramStrings;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import org.telegram.ui.ActionBar.a;
import org.telegram.ui.ActionBar.e;

/**
 * Independent UI indicator controller for Ghost Mode (👻) on Telegram Android 13.4.6 (build 74211).
 *
 * Decoupled from core Ghost Mode privacy filtering so a UI header hook change can never affect
 * MTProto request blocking or deferred sending. Shows a live 👻 indicator in Chats, Contacts,
 * Settings, and self Profile whenever both Ghost Mode and this toggle are enabled.
 */
public final class VibeGramGhostBadge implements
        VibeGramSettingsRegistry.ResetListener,
        VibeGramSettingsRegistry.ReloadListener,
        VibeGramSettingsRegistry.DiagnosticProvider,
        Runnable {
    public static final String KEY_SHOW_GHOST_BADGE = "ghost_show_badge";

    private static final boolean DEFAULT_ENABLED = true;
    private static final int MAX_ACCOUNTS = 4;
    private static final String GHOST_TITLE_SUFFIX = " \uD83D\uDC7B";
    private static final String GHOST_NAME_SUFFIX = "\u00A0 \uD83D\uDC7B";

    private static final VibeGramGhostBadge INSTANCE = new VibeGramGhostBadge();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile boolean initialized;
    private static volatile Context appContext;
    private static volatile boolean showGhostBadge = DEFAULT_ENABLED;
    private static volatile int contactsStringResId = -1;

    private static volatile WeakReference<e> lastDialogsRef;
    private static volatile WeakReference<Object> lastDialogsHeaderRef;
    private static volatile WeakReference<e> lastContactsRef;
    private static volatile WeakReference<h7a> lastSettingsRef;
    private static volatile WeakReference<e> lastSelfProfileRef;

    private static volatile Field actionBarField;
    private static volatile Field currentAccountField;
    private static volatile Field simpleActionBarField;
    private static volatile Field dialogsHeaderField;
    private static volatile Field cc3TitleField;
    private static volatile Field cc3TitleViewField;
    private static volatile Field cc3OverlayActiveField;
    private static volatile Field profileUserIdField;
    private static volatile Field profileNameViewField;

    private VibeGramGhostBadge() {
    }

    public static void init(Context context) {
        if (initialized) {
            return;
        }
        initialized = true;
        VibeGramLocale.install();
        if (context != null) {
            Context app = context.getApplicationContext();
            appContext = app != null ? app : context;
        }
        showGhostBadge = VibeGramSettingsStore.getBoolean(
                context,
                KEY_SHOW_GHOST_BADGE,
                DEFAULT_ENABLED
        );

        VibeGramSettingsRegistry.registerPatchModule("ghost_mode_indicator");
        VibeGramSettingsRegistry.registerResetListener(INSTANCE);
        VibeGramSettingsRegistry.registerReloadListener(INSTANCE);
        VibeGramSettingsRegistry.registerDiagnosticProvider(INSTANCE);
        VibeGramGhostMode.registerStateListener(INSTANCE);
        VibeGramSettingsRegistry.ensureAppearanceCategory();

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_APPEARANCE,
                "vibegram_appearance_indicator",
                20,
                VibeGramStrings.text("Индикатор", "Indicator"),
                VibeGramStrings.text(
                        "Работает при включённом «Режиме призрака». Добавляет значок 👻 в заголовки «Чатов» и «Контактов» и рядом с именем без замены эмодзи-статуса.",
                        "Active when Ghost Mode is enabled. Adds a 👻 indicator to Chats and Contacts headers and beside your name without replacing your custom emoji status."
                ),
                VibeGramSettingItem.toggle(
                        KEY_SHOW_GHOST_BADGE,
                        VibeGramStrings.text(
                                "Показывать значок 👻 в заголовках и профиле",
                                "Show 👻 badge in headers and profile"
                        ),
                        DEFAULT_ENABLED,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                showGhostBadge = newValue;
                                refreshGhostBadgesNow();
                            }
                        }
                )
        );
    }

    private static boolean shouldShowGhostBadge() {
        return VibeGramGhostMode.isMasterEnabled() && showGhostBadge;
    }

    public static void scheduleDialogsGhostBadge(final e fragment) {
        if (fragment == null) {
            return;
        }
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                applyDialogsGhostBadge(fragment);
            }
        });
    }

    public static void scheduleDialogsHeaderGhostBadge(final Object header) {
        if (header == null) {
            return;
        }
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                applyDialogsHeaderGhostBadge(header);
            }
        });
    }

    public static void scheduleContactsGhostBadge(final e fragment) {
        if (fragment == null) {
            return;
        }
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                applyContactsGhostBadge(fragment);
            }
        });
    }

    public static void scheduleSettingsGhostBadge(final h7a settings) {
        if (settings == null) {
            return;
        }
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                applySettingsGhostBadge(settings);
            }
        });
    }

    public static void scheduleProfileGhostBadge(final e fragment) {
        if (fragment == null) {
            return;
        }
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                applyProfileGhostBadge(fragment);
            }
        });
    }

    public static void applyDialogsGhostBadge(e fragment) {
        if (fragment == null) {
            return;
        }
        try {
            lastDialogsRef = new WeakReference<e>(fragment);
            boolean show = shouldShowGhostBadge();
            a ab = getActionBar(fragment);
            if (ab != null) {
                String cur = ab.getTitle();
                String base = stripGhostTitleSuffix(cur);
                if (isMainTelegramTitle(base)) {
                    String target = show ? (base + GHOST_TITLE_SUFFIX) : base;
                    if (!target.equals(cur)) {
                        ab.setTitle(target);
                    }
                }
            }
            sga sab = getSimpleActionBar(fragment);
            if (sab != null) {
                String cur = sab.getTitle();
                String base = stripGhostTitleSuffix(cur);
                if (isMainTelegramTitle(base)) {
                    String target = show ? (base + GHOST_TITLE_SUFFIX) : base;
                    if (!target.equals(cur)) {
                        sab.setTitle(target);
                    }
                }
            }
            Object header = getDialogsHeader(fragment);
            if (header != null) {
                applyDialogsHeaderGhostBadge(header);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.applyDialogs", t);
        }
    }

    public static void applyDialogsHeaderGhostBadge(Object header) {
        if (header == null) {
            return;
        }
        try {
            lastDialogsHeaderRef = new WeakReference<Object>(header);
            Class<?> cc3 = findFieldOwner(header.getClass(), "g0");
            if (cc3 == null) {
                return;
            }
            Field fTitle = cc3TitleField;
            if (fTitle == null) {
                fTitle = cc3.getDeclaredField("g0");
                fTitle.setAccessible(true);
                cc3TitleField = fTitle;
            }
            Field fView = cc3TitleViewField;
            if (fView == null) {
                fView = cc3.getDeclaredField("U");
                fView.setAccessible(true);
                cc3TitleViewField = fView;
            }
            Field fOverlay = cc3OverlayActiveField;
            if (fOverlay == null) {
                fOverlay = cc3.getDeclaredField("h0");
                fOverlay.setAccessible(true);
                cc3OverlayActiveField = fOverlay;
            }

            Object viewObj = fView.get(header);
            sn titleView = viewObj instanceof sn ? (sn) viewObj : null;

            Object rawTitleObj = fTitle.get(header);
            String curTitle = rawTitleObj != null ? rawTitleObj.toString() : null;
            if ((curTitle == null || curTitle.length() == 0) && titleView != null) {
                CharSequence tvText = titleView.getText();
                if (tvText != null) {
                    curTitle = tvText.toString();
                }
            }
            String base = stripGhostTitleSuffix(curTitle);
            if (!isMainTelegramTitle(base)) {
                return;
            }

            boolean show = shouldShowGhostBadge();
            String target = show ? (base + GHOST_TITLE_SUFFIX) : base;
            if (!target.equals(curTitle)) {
                fTitle.set(header, target);
            }
            boolean overlayActive = fOverlay.getBoolean(header);
            if (!overlayActive && titleView != null) {
                CharSequence rendered = titleView.getText();
                String renderedStr = rendered != null ? rendered.toString() : null;
                if (!target.equals(renderedStr)) {
                    titleView.c(target, false, false);
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.applyDialogsHeader", t);
        }
    }

    public static void applyContactsGhostBadge(e fragment) {
        if (fragment == null) {
            return;
        }
        try {
            lastContactsRef = new WeakReference<e>(fragment);
            boolean show = shouldShowGhostBadge();
            sga sab = getSimpleActionBar(fragment);
            if (sab != null) {
                String cur = sab.getTitle();
                String base = stripGhostTitleSuffix(cur);
                if (isContactsTabTitle(base)) {
                    String target = show ? (base + GHOST_TITLE_SUFFIX) : base;
                    if (!target.equals(cur)) {
                        sab.setTitle(target);
                    }
                }
            }
            a ab = getActionBar(fragment);
            if (ab != null) {
                String cur = ab.getTitle();
                String base = stripGhostTitleSuffix(cur);
                if (isContactsTabTitle(base)) {
                    String target = show ? (base + GHOST_TITLE_SUFFIX) : base;
                    if (!target.equals(cur)) {
                        ab.setTitle(target);
                    }
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.applyContacts", t);
        }
    }

    public static void applySettingsGhostBadge(h7a settings) {
        if (settings == null) {
            return;
        }
        try {
            lastSettingsRef = new WeakReference<h7a>(settings);
            TextView nameView = settings.L;
            if (nameView == null) {
                return;
            }
            CharSequence current = nameView.getText();
            if (current == null || current.length() == 0) {
                return;
            }
            String curStr = current.toString();
            boolean hasSuffix = curStr.endsWith(GHOST_NAME_SUFFIX);
            boolean show = shouldShowGhostBadge();
            if (show && !hasSuffix) {
                SpannableStringBuilder ssb = new SpannableStringBuilder(current);
                ssb.append(GHOST_NAME_SUFFIX);
                nameView.setText(ssb);
            } else if (!show && hasSuffix) {
                SpannableStringBuilder ssb = new SpannableStringBuilder(
                        current,
                        0,
                        current.length() - GHOST_NAME_SUFFIX.length()
                );
                nameView.setText(ssb);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.applySettings", t);
        }
    }

    public static void applyProfileGhostBadge(e fragment) {
        if (fragment == null) {
            return;
        }
        try {
            long selfId = 0L;
            int account = getFragmentAccount(fragment);
            a6c userConfig = a6c.h(account);
            if (userConfig != null) {
                selfId = userConfig.e();
            }
            if (selfId <= 0L) {
                return;
            }
            long profileUserId = getProfileUserId(fragment);
            if (profileUserId != selfId) {
                return;
            }
            lastSelfProfileRef = new WeakReference<e>(fragment);
            nha nameView = getProfileNameView(fragment);
            if (nameView == null) {
                return;
            }
            Drawable current2 = nameView.getRightDrawable2();
            boolean isWrapped = current2 instanceof VibeGramGhostBadgeDrawable;
            Drawable base2 = isWrapped
                    ? ((VibeGramGhostBadgeDrawable) current2).getWrapped()
                    : current2;

            if (shouldShowGhostBadge()) {
                if (!isWrapped) {
                    float density = 3.0f;
                    try {
                        if (nameView.getResources() != null
                                && nameView.getResources().getDisplayMetrics() != null) {
                            density = nameView.getResources().getDisplayMetrics().density;
                        }
                    } catch (Throwable t) {
                        VibeGramLog.warn("ghostBadge.density", t);
                    }
                    int sizePx = Math.round(20f * density);
                    int gapPx = Math.round(6f * density);
                    nameView.j(new VibeGramGhostBadgeDrawable(base2, sizePx, gapPx));
                }
            } else if (isWrapped) {
                nameView.j(base2);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.applyProfile", t);
        }
    }

    public static void refreshGhostBadgesNow() {
        try {
            Runnable task = new Runnable() {
                @Override
                public void run() {
                    WeakReference<e> dialogs = lastDialogsRef;
                    if (dialogs != null) {
                        e f = dialogs.get();
                        if (f != null) {
                            applyDialogsGhostBadge(f);
                        }
                    }
                    WeakReference<Object> dialogsHeader = lastDialogsHeaderRef;
                    if (dialogsHeader != null) {
                        Object h = dialogsHeader.get();
                        if (h != null) {
                            applyDialogsHeaderGhostBadge(h);
                        }
                    }
                    WeakReference<e> contacts = lastContactsRef;
                    if (contacts != null) {
                        e f = contacts.get();
                        if (f != null) {
                            applyContactsGhostBadge(f);
                        }
                    }
                    WeakReference<h7a> settings = lastSettingsRef;
                    if (settings != null) {
                        h7a f = settings.get();
                        if (f != null) {
                            applySettingsGhostBadge(f);
                        }
                    }
                    WeakReference<e> profile = lastSelfProfileRef;
                    if (profile != null) {
                        e f = profile.get();
                        if (f != null) {
                            applyProfileGhostBadge(f);
                        }
                    }
                }
            };
            if (Looper.myLooper() == Looper.getMainLooper()) {
                task.run();
            } else {
                MAIN_HANDLER.post(task);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.refreshNow", t);
        }
    }

    @Override
    public void run() {
        refreshGhostBadgesNow();
    }

    @Override
    public void onReset(Context context) {
        showGhostBadge = DEFAULT_ENABLED;
        refreshGhostBadgesNow();
    }

    @Override
    public void onSettingsImported(Context context) {
        showGhostBadge = VibeGramSettingsStore.getBoolean(
                context,
                KEY_SHOW_GHOST_BADGE,
                DEFAULT_ENABLED
        );
        refreshGhostBadgesNow();
    }

    @Override
    public void appendDiagnostics(Context context, StringBuilder sb) {
        boolean badge = VibeGramSettingsStore.getBoolean(
                context,
                KEY_SHOW_GHOST_BADGE,
                DEFAULT_ENABLED
        );
        sb.append('\n').append("ghost_badge: ").append(VibeGramDiagnostics.onOff(badge));
    }

    private static String stripGhostTitleSuffix(String title) {
        if (title == null) {
            return null;
        }
        if (title.endsWith(GHOST_TITLE_SUFFIX)) {
            return title.substring(0, title.length() - GHOST_TITLE_SUFFIX.length());
        }
        return title;
    }

    private static boolean isMainTelegramTitle(String base) {
        if (base == null || base.length() == 0) {
            return false;
        }
        return "Telegram".equals(base) || "Telegram Beta".equals(base);
    }

    private static boolean isContactsTabTitle(String base) {
        if (base == null || base.length() == 0) {
            return false;
        }
        int resId = resolveContactsStringResId();
        if (resId != 0) {
            try {
                String localized = n76.L0(resId);
                if (localized != null && localized.equals(base)) {
                    return true;
                }
            } catch (Throwable t) {
                VibeGramLog.warn("ghostBadge.contactsLocale", t);
            }
        }
        return "Контакты".equals(base) || "Contacts".equals(base);
    }

    private static int resolveContactsStringResId() {
        int cached = contactsStringResId;
        if (cached >= 0) {
            return cached;
        }
        int resolved = 0;
        try {
            Context ctx = appContext;
            if (ctx != null) {
                Resources res = ctx.getResources();
                if (res != null) {
                    resolved = res.getIdentifier("Contacts", "string", ctx.getPackageName());
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.contactsResId", t);
        }
        contactsStringResId = resolved;
        return resolved;
    }

    private static Object getDialogsHeader(e fragment) {
        try {
            Field f = dialogsHeaderField;
            if (f == null) {
                Class<?> owner = findFieldOwner(fragment.getClass(), "F0");
                if (owner == null) {
                    return null;
                }
                f = owner.getDeclaredField("F0");
                f.setAccessible(true);
                dialogsHeaderField = f;
            }
            return f.get(fragment);
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.dialogsHeader", t);
            return null;
        }
    }

    private static Class<?> findFieldOwner(Class<?> start, String fieldName) {
        Class<?> cls = start;
        while (cls != null && cls != Object.class) {
            try {
                cls.getDeclaredField(fieldName);
                return cls;
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    private static a getActionBar(e fragment) {
        try {
            Field f = actionBarField;
            if (f == null) {
                f = e.class.getDeclaredField("actionBar");
                f.setAccessible(true);
                actionBarField = f;
            }
            Object val = f.get(fragment);
            return val instanceof a ? (a) val : null;
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.actionBar", t);
            return null;
        }
    }

    private static int getFragmentAccount(e fragment) {
        try {
            Field f = currentAccountField;
            if (f == null) {
                f = e.class.getDeclaredField("currentAccount");
                f.setAccessible(true);
                currentAccountField = f;
            }
            int acc = f.getInt(fragment);
            if (acc >= 0 && acc < MAX_ACCOUNTS) {
                return acc;
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.fragmentAccount", t);
        }
        try {
            int selected = a6c.t0;
            if (selected >= 0 && selected < MAX_ACCOUNTS) {
                return selected;
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.selectedAccount", t);
        }
        return 0;
    }

    private static sga getSimpleActionBar(e fragment) {
        try {
            Field f = simpleActionBarField;
            if (f == null) {
                f = e.class.getDeclaredField("simpleActionBar");
                f.setAccessible(true);
                simpleActionBarField = f;
            }
            Object val = f.get(fragment);
            return val instanceof sga ? (sga) val : null;
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.simpleActionBar", t);
            return null;
        }
    }

    private static long getProfileUserId(e fragment) {
        try {
            Field f = profileUserIdField;
            if (f == null) {
                f = fragment.getClass().getDeclaredField("e1");
                f.setAccessible(true);
                profileUserIdField = f;
            }
            return f.getLong(fragment);
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.profileUserId", t);
            return 0L;
        }
    }

    private static nha getProfileNameView(e fragment) {
        try {
            Field f = profileNameViewField;
            if (f == null) {
                f = fragment.getClass().getDeclaredField("f");
                f.setAccessible(true);
                profileNameViewField = f;
            }
            Object val = f.get(fragment);
            return val instanceof nha ? (nha) val : null;
        } catch (Throwable t) {
            VibeGramLog.warn("ghostBadge.profileNameView", t);
            return null;
        }
    }
}
