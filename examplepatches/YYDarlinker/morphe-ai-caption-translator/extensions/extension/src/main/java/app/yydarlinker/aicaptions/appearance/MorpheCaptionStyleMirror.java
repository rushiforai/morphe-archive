package app.yydarlinker.aicaptions.appearance;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.CaptioningManager;

import app.yydarlinker.aicaptions.host.CaptionAddonSupport;
import app.yydarlinker.aicaptions.settings.AiCaptionConfig;

import java.util.Objects;
import java.util.Map;
import java.util.function.Consumer;

/** Read-only process mirror. Observers receive a whole snapshot on the main thread. */
public final class MorpheCaptionStyleMirror {
    public static final String ENABLED = "morphe_captions_enabled";
    public static final String ANDROID_STYLE = "morphe_use_android_caption_style";
    private static final String MINIPLAYER_SWITCH = "morphe_captions_in_miniplayer";
    private static final String MINIPLAYER_TYPE = "morphe_miniplayer_type";
    private static MorpheCaptionStyleMirror instance;
    private static Boolean capabilityOverride;

    private final SharedPreferences preferences;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean active;
    private CaptioningManager system;
    private final CaptioningManager.CaptioningChangeListener systemChanges =
            new CaptioningManager.CaptioningChangeListener() {
                @Override public void onUserStyleChanged(CaptioningManager.CaptionStyle style) {
                    if (active) refresh();
                }

                @Override public void onFontScaleChanged(float scale) {
                    if (active) refresh();
                }
            };

    private void observeSystem(boolean enabled) {
        if (enabled == (system != null)) return;
        if (enabled) {
            system = context.getSystemService(CaptioningManager.class);
            if (system != null) system.addCaptioningChangeListener(systemChanges);
        } else {
            system.removeCaptioningChangeListener(systemChanges);
            system = null;
        }
    }

    private final Runnable publish = () -> {
        if (active) refresh();
    };
    private final SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
        if (!active || key != null && !key.startsWith("morphe_")) return;
        if (Looper.myLooper() == Looper.getMainLooper()
                && (MINIPLAYER_SWITCH.equals(key) || MINIPLAYER_TYPE.equals(key))) {
            refreshMiniplayer(prefs.getAll());
            return;
        }
        main.removeCallbacks(publish);
        main.post(publish);
    };
    private final boolean available;
    private final Context context;
    private int singlePosition = -1, bilingualPosition = -1;
    private boolean readPositions;
    private Runnable positionObserver;
    private ResolvedCaptionAppearance snapshot;
    private Consumer<ResolvedCaptionAppearance> observer;
    private Runnable languageObserver;
    private Runnable miniplayerObserver;
    private boolean miniplayerRead, miniplayerAllowed;
    private SecondaryLanguage secondary = new SecondaryLanguage(false, "off");

    public record SecondaryLanguage(boolean enabled, String language) {
        static SecondaryLanguage read(Map<String, ?> values) {
            Object enabled = values.get("morphe_dual_captions_enabled");
            Object language = values.get("morphe_secondary_caption_language");
            return new SecondaryLanguage(!Boolean.FALSE.equals(enabled),
                    language instanceof String code ? code.trim() : "off");
        }
    }

    public static synchronized MorpheCaptionStyleMirror get(Context context) {
        Context app = context.getApplicationContext();
        if (instance == null) {
            instance = new MorpheCaptionStyleMirror(app, capabilityOverride != null
                    ? capabilityOverride : CaptionAddonSupport.hasCaptionViewport());
        }
        return instance;
    }

    public static synchronized void deactivate() {
        if (instance != null) instance.setActive(false);
    }

    static synchronized void overrideCapabilityForTests(Boolean value) {
        if (instance != null) instance.setActive(false);
        instance = null;
        capabilityOverride = value;
    }

    private MorpheCaptionStyleMirror(Context context, boolean available) {
        this.context = context;
        this.available = available;
        preferences = context.getSharedPreferences("morphe_prefs", Context.MODE_PRIVATE);
    }

    /** Main-thread lifecycle. Settings previews read on demand without subscribing. */
    public void setActive(boolean enabled) {
        if (active == enabled) return;
        active = enabled;
        if (enabled) {
            if (available) preferences.registerOnSharedPreferenceChangeListener(listener);
            refresh();
        } else {
            observeSystem(false);
            if (available) preferences.unregisterOnSharedPreferenceChangeListener(listener);
            main.removeCallbacks(publish);
            observer = null;
            positionObserver = languageObserver = miniplayerObserver = null;
        }
    }

    public ResolvedCaptionAppearance snapshot() {
        if (!active) refresh();
        return snapshot;
    }

    public void observe(Consumer<ResolvedCaptionAppearance> observer) { this.observer = observer; }

    public SecondaryLanguage secondaryLanguage() {
        if (!active) refresh();
        return secondary;
    }

    public void observePosition(Runnable observer) { positionObserver = observer; }

    public void observeLanguage(Runnable observer) { languageObserver = observer; }

    public boolean miniplayerAllowed() {
        if (available && !miniplayerRead) {
            // The official patch's initializer needs the host activity. Read it on the first
            // miniplayer eligibility check, after the host has reported a minimized player.
            miniplayerAllowed = readMiniplayer(preferences.getAll());
            miniplayerRead = true;
        }
        return miniplayerAllowed;
    }

    public void observeMiniplayer(Runnable observer) { miniplayerObserver = observer; }

    private static String activeMiniplayerType() {
        try {
            Class<?> patch = Class.forName("app.morphe.extension.youtube.patches.MiniplayerPatch");
            Object value = patch.getMethod("getCurrentMiniplayerType").invoke(null);
            return value instanceof Enum<?> type ? type.name() : "";
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return "";
        }
    }

    static boolean permitsMiniplayer(boolean available,
            Map<String, ?> values, String activeType) {
        if (!available || Boolean.FALSE.equals(values.get(MINIPLAYER_SWITCH)))
            return false;
        Object type = activeType.isEmpty() ? values.get(MINIPLAYER_TYPE) : activeType;
        return !(type instanceof String name) || switch (name) {
            case "DISABLED", "MINIMAL", "MINIMAL_BAR", "MINIMAL_BAR_2" -> false;
            default -> true;
        };
    }

    private boolean readMiniplayer(Map<String, ?> values) {
        return permitsMiniplayer(true, values, activeMiniplayerType());
    }

    private void refreshMiniplayer(Map<String, ?> values) {
        if (!miniplayerRead) return;
        boolean allowed = readMiniplayer(values);
        if (allowed == miniplayerAllowed) return;
        miniplayerAllowed = allowed;
        if (miniplayerObserver != null) miniplayerObserver.run();
    }

    public void refresh() {
        if (!available) return;
        Map<String, ?> values = preferences.getAll();
        refreshMiniplayer(values);
        int single = ResolvedCaptionAppearance.savedPosition(values, false);
        int bilingual = ResolvedCaptionAppearance.savedPosition(values, true);
        boolean positionChanged = readPositions && (single != singlePosition || bilingual != bilingualPosition);
        singlePosition = single;
        bilingualPosition = bilingual;
        readPositions = true;
        if (positionChanged) AiCaptionConfig.resetCaptionPositions(context);
        // CaptionsActive caches startup values. Use both live keys (including reset defaults)
        // from the same preference snapshot for the overlay and the settings screen.
        boolean captions = !Boolean.FALSE.equals(values.get(ENABLED));
        boolean androidStyle = captions && Boolean.TRUE.equals(values.get(ANDROID_STYLE));
        ResolvedCaptionAppearance next = captions
                ? ResolvedCaptionAppearance.read(values, Build.VERSION.SDK_INT >= 29) : null;
        try {
            observeSystem(active && androidStyle);
            if (androidStyle) {
                CaptioningManager manager = active ? system : context.getSystemService(CaptioningManager.class);
                next = next.withSystemStyle(manager == null ? null : manager.getUserStyle(),
                        manager == null ? 1f : manager.getFontScale());
            }
        } catch (RuntimeException | LinkageError failure) {
            if (androidStyle) next = next.withSystemStyle(null, 1f);
            app.yydarlinker.aicaptions.host.AiCaptionHook.failure("android_caption_style", failure);
        }
        SecondaryLanguage language = SecondaryLanguage.read(values);
        boolean availabilityChanged = (snapshot == null) != (next == null);
        if (!Objects.equals(snapshot, next)) {
            snapshot = next;
            if (observer != null) observer.accept(next);
        }
        if (positionChanged && positionObserver != null) positionObserver.run();
        if (availabilityChanged || !secondary.equals(language)) {
            secondary = language;
            if (languageObserver != null) languageObserver.run();
        }
    }
}
