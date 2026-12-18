package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.drawable.Icon;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Switch;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowLooper;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests 3-way Voice Typing Mode ({@code Rambler+}, {@code Standard}, {@code Offline}),
 * strict zero-network isolation in Offline translation mode, {@code Next dictation only}
 * auto-reset, {@code Laaru} interim vs final extraction, and {@link RamblerToolbarAccessPoint}
 * legacy compatibility.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerVoiceTranslateAndOfflineSelectorTest {
    private Context ctx;

    public static final class FakeTwoStatePref {
        public boolean checked;
        public void k(boolean v) { checked = v; }
    }

    public static final class FakeToken {
        public String c;
        public boolean e;
        FakeToken(String text, boolean interim) {
            this.c = text;
            this.e = interim;
        }
    }

    public static final class FakeLaaru {
        public List<FakeToken> b;
        FakeLaaru(List<FakeToken> items) { this.b = items; }
    }

    public static final class FakeRealLaaryToken {
        public String c;
        public boolean d;
        public boolean e;

        FakeRealLaaryToken(String text, boolean finalized, boolean voiceEdit) {
            this.c = text;
            this.d = finalized;
            this.e = voiceEdit;
        }
    }

    public static final class FakeRealLaaru {
        public List<FakeRealLaaryToken> b;

        FakeRealLaaru(List<FakeRealLaaryToken> items) {
            this.b = items;
        }
    }

    public interface FakeSelectorCallback {
        void a();
    }

    public static class FakeObfuscatedPreference {
        public String t;
        public CharSequence summary;
        public boolean enabled = true;

        public void n(CharSequence s) {
            this.summary = s;
        }

        public void L(boolean v) {
            this.enabled = v;
        }
    }

    public static class FakeObfuscatedTwoStatePref extends FakeObfuscatedPreference {
        public boolean checked;

        public void k(boolean v) {
            this.checked = v;
        }
    }

    public static final class FakeObfuscatedSelectorPref extends FakeObfuscatedTwoStatePref {
        public View.OnClickListener i;
        public FakeSelectorCallback c;

        public void an(View.OnClickListener listener) {
            this.i = listener;
        }
    }

    public static final class FakeObfuscatedVoiceFragment {
        private final Context context;
        private final Map<String, Object> prefs;

        FakeObfuscatedVoiceFragment(Context context, Map<String, Object> prefs) {
            this.context = context;
            this.prefs = prefs;
        }

        public Context getContext() {
            return context;
        }

        public Object d(CharSequence key) {
            return key == null ? null : prefs.get(key.toString());
        }
    }

    public static final class FakeR8ContextVoiceFragment {
        private final Context context;
        private final Map<String, Object> prefs;

        FakeR8ContextVoiceFragment(Context context, Map<String, Object> prefs) {
            this.context = context;
            this.prefs = prefs;
        }

        public Context w() {
            return context;
        }

        public Object d(CharSequence key) {
            return key == null ? null : prefs.get(key.toString());
        }
    }

    public enum FakeActionType {
        PRESS, DOWN, UP
    }

    public static final class FakeWnv {
        public Object[] b;
        public int c;
        public boolean d;
        public Object e;

        FakeWnv(Object[] entries, int size, boolean entriesUsed, Object duplicate) {
            this.b = entries;
            this.c = size;
            this.d = entriesUsed;
            this.e = duplicate;
        }

        FakeWnv copy() {
            return new FakeWnv(Arrays.copyOf(b, b.length), c, d, e);
        }

        void put(FakeActionType type, int keyCode) {
            for (int i = 0; i < c; i++) {
                if (type.equals(b[2 * i])) {
                    b[2 * i + 1] = keyCode;
                    return;
                }
            }
            if (b.length < (c + 1) * 2) {
                b = Arrays.copyOf(b, (c + 1) * 2);
            }
            b[2 * c] = type;
            b[2 * c + 1] = keyCode;
            c++;
        }

        Map<FakeActionType, Integer> toMap() {
            EnumMap<FakeActionType, Integer> out = new EnumMap<>(FakeActionType.class);
            for (int i = 0; i < c; i++) {
                Object k = b[2 * i];
                Object v = b[2 * i + 1];
                if (k instanceof FakeActionType && v instanceof Integer) {
                    out.put((FakeActionType) k, (Integer) v);
                }
            }
            return out;
        }
    }

    public static final class FakeAccessPointBuilder {
        int iconRes;
        Icon iconField;
        int pressKeyCode;
        Object pressKeyData;
        public final FakeWnv a;

        FakeAccessPointBuilder(int iconRes, Icon iconField, int pressKeyCode, Object pressKeyData, FakeWnv actions) {
            this.iconRes = iconRes;
            this.iconField = iconField;
            this.pressKeyCode = pressKeyCode;
            this.pressKeyData = pressKeyData;
            this.a = actions.copy();
        }

        public void i(int icon) {
            this.iconRes = icon;
        }

        public void p(int keyCode, Object data) {
            this.pressKeyCode = keyCode;
            this.pressKeyData = data;
            this.a.put(FakeActionType.PRESS, keyCode);
        }

        public FakeAccessPointDef a() {
            return new FakeAccessPointDef(iconRes, iconField, pressKeyCode, pressKeyData, a);
        }
    }

    public static final class FakeAccessPointDef {
        final int iconRes;
        final Icon iconField;
        final int pressKeyCode;
        final Object pressKeyData;
        final FakeWnv rawActions;
        final Map<FakeActionType, Integer> actions;

        FakeAccessPointDef(int iconRes, Icon iconField, int pressKeyCode, Object pressKeyData) {
            this(iconRes, iconField, pressKeyCode, pressKeyData, new FakeWnv(
                    new Object[]{
                            FakeActionType.PRESS, pressKeyCode,
                            FakeActionType.DOWN, RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_DOWN,
                            FakeActionType.UP, RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_UP,
                    },
                    3, true, new Object()));
        }

        FakeAccessPointDef(
                int iconRes, Icon iconField, int pressKeyCode, Object pressKeyData, FakeWnv actions) {
            this.iconRes = iconRes;
            this.iconField = iconField;
            this.pressKeyCode = pressKeyCode;
            this.pressKeyData = pressKeyData;
            this.rawActions = actions.copy();
            this.actions = this.rawActions.toMap();
        }

        boolean hasAction(FakeActionType type) {
            return actions.containsKey(type);
        }

        public FakeAccessPointBuilder d() {
            return new FakeAccessPointBuilder(iconRes, iconField, pressKeyCode, pressKeyData, rawActions);
        }
    }

    public static final class FakeMapAccessPointBuilder {
        int iconRes;
        int pressKeyCode;
        Object pressKeyData;
        public final Map<String, Integer> a;

        FakeMapAccessPointBuilder(int iconRes, int pressKeyCode, Object pressKeyData, Map<String, Integer> actions) {
            this.iconRes = iconRes;
            this.pressKeyCode = pressKeyCode;
            this.pressKeyData = pressKeyData;
            this.a = new LinkedHashMap<>(actions);
        }

        public void i(int icon) {
            this.iconRes = icon;
        }

        public void p(int keyCode, Object data) {
            this.pressKeyCode = keyCode;
            this.pressKeyData = data;
            this.a.put("PRESS", keyCode);
        }

        public FakeMapAccessPointDef a() {
            return new FakeMapAccessPointDef(iconRes, pressKeyCode, pressKeyData, a);
        }
    }

    public static final class FakeMapAccessPointDef {
        final int iconRes;
        final int pressKeyCode;
        final Object pressKeyData;
        final Map<String, Integer> actions;

        FakeMapAccessPointDef(int iconRes, int pressKeyCode, Object pressKeyData, Map<String, Integer> actions) {
            this.iconRes = iconRes;
            this.pressKeyCode = pressKeyCode;
            this.pressKeyData = pressKeyData;
            this.actions = new LinkedHashMap<>(actions);
        }

        public FakeMapAccessPointBuilder d() {
            return new FakeMapAccessPointBuilder(iconRes, pressKeyCode, pressKeyData, actions);
        }
    }

    public static final class FakeVoiceIconModule {
        public Context b;
        public int d;
        public final AtomicInteger refreshCalls = new AtomicInteger(0);

        FakeVoiceIconModule(Context ctx, int stateMask) {
            this.b = ctx;
            this.d = stateMask;
        }

        public void a() {
            refreshCalls.incrementAndGet();
        }
    }

    public static final class FakeVoiceKeyData {
        public final int c;

        FakeVoiceKeyData(int keyCode) {
            this.c = keyCode;
        }
    }

    public static final class FakeVoiceEvent {
        public final FakeVoiceKeyData[] b;

        FakeVoiceEvent(int keyCode) {
            this.b = new FakeVoiceKeyData[]{new FakeVoiceKeyData(keyCode)};
        }
    }

    private static Context wrapWithDrawableIds(Context base, Map<String, Integer> drawableIds) {
        Resources baseRes = base.getResources();
        @SuppressWarnings("deprecation")
        Resources wrappedRes = new Resources(
                baseRes.getAssets(), baseRes.getDisplayMetrics(), baseRes.getConfiguration()) {
            @Override
            public int getIdentifier(String name, String defType, String defPackage) {
                if ("drawable".equals(defType) && name != null && drawableIds.containsKey(name)) {
                    Integer id = drawableIds.get(name);
                    return id != null ? id : 0;
                }
                return super.getIdentifier(name, defType, defPackage);
            }
        };
        return new ContextWrapper(base) {
            @Override
            public Resources getResources() {
                return wrappedRes;
            }
        };
    }

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(ctx);
        RamblerOfflineVoiceSelectorRuntime.resetVoiceIconStateForTesting();
        RamblerOfflineVoiceController.onInputViewFinished();
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        RamblerEnhancementsSettings.preferencesOrNull(ctx).edit().clear().commit();
        RamblerVoiceTranslateEngine.setOfflineBackend(null);
        RamblerVoiceTranslateEngine.setHttpTransportForTesting(null);
    }

    @After
    public void tearDown() {
        RamblerOfflineVoiceSelectorRuntime.resetVoiceIconStateForTesting();
        RamblerOfflineVoiceController.onInputViewFinished();
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        RamblerVoiceTranslateEngine.setOfflineBackend(null);
        RamblerVoiceTranslateEngine.setHttpTransportForTesting(null);
        RamblerFlagRuntime.clearForTesting();
    }

    @Test
    public void offlineModeIsDisabledComingSoonByDefaultAndRescuesLegacyOfflineUsers() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(false);
        assertFalse(RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable());

        // Simulate a user upgrading from v41.0.0/v41.1.0 with Offline mode persisted.
        RamblerEnhancementsSettings.preferencesOrNull(ctx).edit()
                .putString(
                        RamblerEnhancementsSettings.PREF_KEY_VOICE_TYPING_MODE,
                        RamblerEnhancementsSettings.VOICE_MODE_OFFLINE)
                .commit();
        assertEquals(
                RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));

        RamblerEnhancementsSettings.writeVoiceTypingMode(
                ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        assertEquals(
                RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));

        FakeObfuscatedSelectorPref jetson = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref traditional = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref offline = new FakeObfuscatedSelectorPref();
        offline.checked = true;
        offline.enabled = true;
        offline.c = () -> {};
        offline.i = v -> {};
        jetson.c = () -> {
            jetson.k(true);
            traditional.k(false);
        };
        traditional.c = () -> {
            jetson.k(false);
            traditional.k(true);
        };

        Map<String, Object> prefs = new HashMap<>();
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_JETSON, jetson);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_TRADITIONAL, traditional);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_OFFLINE, offline);
        FakeObfuscatedVoiceFragment fragment = new FakeObfuscatedVoiceFragment(ctx, prefs);

        RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(fragment, true);

        assertFalse(offline.checked);
        assertFalse(offline.enabled);
        assertNull(offline.c);
        assertNull(offline.i);
        assertNotNull(offline.summary);
        assertTrue(offline.summary.toString().contains("Coming soon"));
        assertTrue(jetson.checked);
        assertFalse(traditional.checked);
        assertEquals(
                RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));

        // Switching between Standard and Rambler+ keeps Offline disabled and Coming soon.
        traditional.c.a();
        assertTrue(traditional.checked);
        assertFalse(jetson.checked);
        assertFalse(offline.checked);
        assertTrue(offline.summary.toString().contains("Coming soon"));
        jetson.c.a();
        assertTrue(jetson.checked);
        assertFalse(offline.checked);
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
    }

    @Test
    public void offlineModeIsLockedByDefaultAndInterceptsVoiceKeyWhenUnlocked() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(false);
        assertFalse(RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable());

        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertEquals(
                RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));

        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertEquals(
                RamblerEnhancementsSettings.VOICE_MODE_OFFLINE,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));
    }

    @Test
    public void threeWayVoiceModeExclusivitySyncsAndIsolatesStandardAndOffline() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        FakeTwoStatePref jetson = new FakeTwoStatePref();
        FakeTwoStatePref traditional = new FakeTwoStatePref();
        FakeTwoStatePref offline = new FakeTwoStatePref();

        RamblerOfflineVoiceSelectorRuntime.applyExclusiveCheckedState(
                jetson, traditional, offline, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        assertFalse(jetson.checked);
        assertFalse(traditional.checked);
        assertTrue(offline.checked);

        RamblerOfflineVoiceSelectorRuntime.applyExclusiveCheckedState(
                jetson, traditional, offline, RamblerEnhancementsSettings.VOICE_MODE_STANDARD);
        assertFalse(jetson.checked);
        assertTrue(traditional.checked);
        assertFalse(offline.checked);

        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx));
        assertFalse(RamblerEnhancementsSettings.isStandardVoiceMode(ctx));
        assertTrue(RamblerVoiceTranslateSettings.isOnlineEngineBlocked(ctx));

        assertEquals(-10042, RamblerVoiceToolbarRuntime.resolveLaunchVoiceKeyCode(-10042));

        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                ctx, RamblerEnhancementsSettings.VOICE_MODE_STANDARD));
        assertTrue(RamblerEnhancementsSettings.isStandardVoiceMode(ctx));
        assertEquals(-10042, RamblerVoiceToolbarRuntime.resolveLaunchVoiceKeyCode(-10042));
    }

    @Test
    public void offlineModeHardBlocksCloudTranslateNetworkCallsAndConsumesNextOnly() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        RamblerEnhancementsSettings.writeByokApiKey(ctx, "AIzaFakeKey123");
        RamblerVoiceTranslateSettings.writeEnabled(ctx, true);
        RamblerVoiceTranslateSettings.writeSourceLang(ctx, "bn");
        RamblerVoiceTranslateSettings.writeTargetLang(ctx, "en");
        RamblerVoiceTranslateSettings.writeEngine(ctx, RamblerVoiceTranslateSettings.ENGINE_GEMINI_BYOK);
        RamblerVoiceTranslateSettings.writeNextDictationOnly(ctx, true);

        AtomicInteger httpCalls = new AtomicInteger(0);
        RamblerVoiceTranslateEngine.setHttpTransportForTesting((url, headers, json, ct, rt) -> {
            httpCalls.incrementAndGet();
            return new RamblerByokCleanupEngine.HttpResponse(200, "{}");
        });

        RamblerVoiceTranslateEngine.setOfflineBackend(new RamblerVoiceTranslateEngine.OfflineTranslatorBackend() {
            @Override
            public boolean isPairSupported(Context c, String s, String t) {
                return "bn".equals(s) && "en".equals(t);
            }

            @Override
            public String translate(Context c, String text, String s, String t) {
                return "I am fine today";
            }
        });

        EditorInfo editor = new EditorInfo();
        editor.inputType = EditorInfo.TYPE_CLASS_TEXT;
        String translated = RamblerVoiceTranslateRuntime.translateForOfflineCommit(
                ctx, editor, "আমি আজকে ভালো আছি", HexOfflineSettings.Snapshot.defaults());

        assertEquals(0, httpCalls.get());
        assertEquals("I am fine today.", translated);
        assertFalse(RamblerVoiceTranslateSettings.snapshot(ctx).enabled);
        assertEquals("আমি আজকে ভালো আছি", RamblerVoiceTranslateRuntime.peekPendingUndo().originalText);
    }

    @Test
    public void laaruExtractionSkipsInterimAndReturnsFinalVoiceText() {
        FakeLaaru interim = new FakeLaaru(Arrays.asList(
                new FakeToken("hello ", false),
                new FakeToken("wo", true)));
        assertNull(RamblerVoiceTranslateRuntime.extractFinalVoiceTextFromLaaru(interim));
        assertNull(RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(interim));

        FakeLaaru fin = new FakeLaaru(Arrays.asList(
                new FakeToken("hello ", false),
                new FakeToken("world", false)));
        assertEquals("hello world", RamblerVoiceTranslateRuntime.extractFinalVoiceTextFromLaaru(fin));
        assertEquals("hello world", RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(fin));

        // Real Gboard 18.5.4 Laary carries d:Z (finalized) and e:Z (voiceEdit, always false for dictation).
        FakeRealLaaru gboardInterim = new FakeRealLaaru(Arrays.asList(
                new FakeRealLaaryToken("hello ", true, false),
                new FakeRealLaaryToken("wo", false, false)));
        assertNull(RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(gboardInterim));

        FakeRealLaaru gboardVoiceEditNotFinal = new FakeRealLaaru(Arrays.asList(
                new FakeRealLaaryToken("hello", false, true)));
        assertNull(RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(gboardVoiceEditNotFinal));

        FakeRealLaaru gboardFinal = new FakeRealLaaru(Arrays.asList(
                new FakeRealLaaryToken("hello ", true, false),
                new FakeRealLaaryToken("world", true, false)));
        assertEquals("hello world", RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(gboardFinal));
    }

    @Test
    public void toolbarAccessPointIncludesVoiceTranslateAndPreservesLegacyFourArgContract() {
        List<String> legacy = RamblerToolbarAccessPoint.updateCatalogTokens(
                List.of("clipboard"), true, true, true);
        assertEquals(List.of("clipboard", RamblerToolbarAccessPoint.TOKEN,
                RamblerToolbarAccessPoint.VOICE_ORB_TOKEN), legacy);

        List<String> expanded = RamblerToolbarAccessPoint.updateCatalogTokens(
                List.of("clipboard"), true, true, true, true);
        assertEquals(List.of("clipboard", RamblerToolbarAccessPoint.TOKEN,
                RamblerToolbarAccessPoint.VOICE_ORB_TOKEN,
                RamblerToolbarAccessPoint.VOICE_TRANSLATE_TOKEN), expanded);
    }

    @Test
    public void syncThreeWaySelectorsPreservesFreshInstallAndSwitchesModesWithoutClobberingGear() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        FakeObfuscatedSelectorPref jetson = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref traditional = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref offline = new FakeObfuscatedSelectorPref();

        jetson.checked = false;
        jetson.t = "com.google.android.apps.inputmethod.latin.preference.JetsonVoiceSettingsFragment";
        traditional.checked = true;
        traditional.t = "com.google.android.apps.inputmethod.latin.preference.TraditionalVoiceSettingsFragment";
        offline.checked = true;

        AtomicInteger stockJetsonCalls = new AtomicInteger(0);
        AtomicInteger stockTraditionalCalls = new AtomicInteger(0);
        AtomicInteger stockJetsonGearCalls = new AtomicInteger(0);
        AtomicInteger stockTraditionalGearCalls = new AtomicInteger(0);

        jetson.c = () -> {
            stockJetsonCalls.incrementAndGet();
            jetson.k(true);
            traditional.k(false);
        };
        traditional.c = () -> {
            stockTraditionalCalls.incrementAndGet();
            jetson.k(false);
            traditional.k(true);
        };
        View.OnClickListener origJetsonGear = v -> {
            stockJetsonGearCalls.incrementAndGet();
            jetson.k(true);
            traditional.k(false);
        };
        View.OnClickListener origTraditionalGear = v -> {
            stockTraditionalGearCalls.incrementAndGet();
            jetson.k(false);
            traditional.k(true);
        };
        jetson.i = origJetsonGear;
        traditional.i = origTraditionalGear;

        Map<String, Object> prefs = new HashMap<>();
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_JETSON, jetson);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_TRADITIONAL, traditional);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_OFFLINE, offline);
        FakeObfuscatedVoiceFragment fragment = new FakeObfuscatedVoiceFragment(ctx, prefs);

        // Fresh install: no explicit mode persisted -> preserve stock Standard=true and set Offline=false.
        assertFalse(RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx));
        RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(fragment, true);

        assertFalse(RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx));
        assertFalse(jetson.checked);
        assertTrue(traditional.checked);
        assertFalse(offline.checked);
        assertNull(jetson.t);
        assertNull(traditional.t);
        assertNotNull(offline.summary);
        assertTrue(offline.summary.toString().contains("On-device Hex"));
        assertNotNull(offline.c);
        assertNotNull(offline.i);
        assertNotSame(origJetsonGear, jetson.i);
        assertNotSame(origTraditionalGear, traditional.i);

        View.OnClickListener wiredOfflineGear = offline.i;

        // Re-syncing must be idempotent and keep the wired Offline gear listener intact.
        RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(fragment, true);
        assertSame(wiredOfflineGear, offline.i);

        // Trigger Offline selector callback: checks Offline, unchecks others, updates summary, keeps gear.
        offline.c.a();
        assertTrue(offline.checked);
        assertFalse(jetson.checked);
        assertFalse(traditional.checked);
        assertTrue(RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx));
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_OFFLINE,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx));
        assertNotNull(offline.summary);
        assertSame(wiredOfflineGear, offline.i);

        // Trigger Rambler+ selector callback: switches back to VOICE_MODE_RAMBLER_PLUS and unchecks Offline.
        jetson.c.a();
        assertEquals(1, stockJetsonCalls.get());
        assertTrue(jetson.checked);
        assertFalse(traditional.checked);
        assertFalse(offline.checked);
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));

        // Switch back to Offline, then verify Rambler+ gear syncs mode out of Offline and calls stock gear.
        offline.c.a();
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx));
        jetson.i.onClick(new View(ctx));
        assertEquals(1, stockJetsonGearCalls.get());
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertTrue(jetson.checked);
        assertFalse(offline.checked);

        // Switch back to Offline, then verify Standard gear syncs mode out of Offline and calls stock gear.
        offline.c.a();
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx));
        traditional.i.onClick(new View(ctx));
        assertEquals(1, stockTraditionalGearCalls.get());
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_STANDARD,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertTrue(traditional.checked);
        assertFalse(offline.checked);

        // Trigger Standard selector callback directly.
        offline.c.a();
        traditional.c.a();
        assertEquals(1, stockTraditionalCalls.get());
        assertFalse(jetson.checked);
        assertTrue(traditional.checked);
        assertFalse(offline.checked);
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_STANDARD,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
    }

    @Test
    public void polishVoiceSettingsViewTreeFixesSwitchRadioAndGearAccessibility() {
        LinearLayout root = new LinearLayout(ctx);

        // Clickable MainSwitchBar-like parent containing a TextView + unlabeled Switch
        LinearLayout switchRow = new LinearLayout(ctx);
        switchRow.setClickable(true);
        TextView switchTitle = new TextView(ctx);
        switchTitle.setText("Voice typing");
        Switch switchWidget = new Switch(ctx);
        switchWidget.setId(android.R.id.switch_widget);
        switchWidget.setClickable(true);
        switchRow.addView(switchTitle);
        switchRow.addView(switchWidget);
        root.addView(switchRow);

        // SelectorWithWidgetPreference row with clickable root, RadioButton, and Settings gear
        LinearLayout radioRow = new LinearLayout(ctx);
        radioRow.setClickable(true);
        TextView radioTitle = new TextView(ctx);
        radioTitle.setId(android.R.id.title);
        radioTitle.setText("Offline");
        RadioButton radioButton = new RadioButton(ctx);
        radioButton.setId(android.R.id.checkbox);
        radioButton.setClickable(true);
        radioButton.setFocusable(true);
        View gearButton = new View(ctx);
        gearButton.setClickable(true);
        gearButton.setContentDescription("Settings");
        gearButton.setMinimumWidth(0);
        radioRow.addView(radioTitle);
        radioRow.addView(radioButton);
        radioRow.addView(gearButton);
        root.addView(radioRow);

        RamblerOfflineVoiceSelectorRuntime.polishVoiceSettingsViewTree(root, ctx);

        assertEquals("Voice typing", switchWidget.getContentDescription());
        assertFalse(switchWidget.isClickable());
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, switchWidget.getImportantForAccessibility());

        assertEquals("Offline", radioRow.getContentDescription());
        assertFalse(radioButton.isClickable());
        assertFalse(radioButton.isFocusable());
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, radioButton.getImportantForAccessibility());

        assertEquals("Offline Settings", gearButton.getContentDescription());
        int expectedMinW = Math.round(48 * ctx.getResources().getDisplayMetrics().density);
        assertTrue(gearButton.getMinimumWidth() >= expectedMinW);

        // Second pass must remain idempotent (no duplicate prefixing)
        RamblerOfflineVoiceSelectorRuntime.polishVoiceSettingsViewTree(root, ctx);
        assertEquals("Offline Settings", gearButton.getContentDescription());
    }

    @Test
    public void polishVoiceSettingsViewTreeUpdatesLabelsWhenViewsAreRecycled() {
        LinearLayout root = new LinearLayout(ctx);

        // Unlabeled Switch paired with a sibling TextView inside a clickable row
        LinearLayout switchRow = new LinearLayout(ctx);
        switchRow.setClickable(true);
        TextView switchTitle = new TextView(ctx);
        switchTitle.setText("Option A");
        Switch switchWidget = new Switch(ctx);
        switchWidget.setId(android.R.id.switch_widget);
        switchWidget.setClickable(true);
        switchRow.addView(switchTitle);
        switchRow.addView(switchWidget);
        root.addView(switchRow);

        // App-authored Switch label must not be overwritten across passes
        LinearLayout customSwitchRow = new LinearLayout(ctx);
        customSwitchRow.setClickable(true);
        TextView customSwitchTitle = new TextView(ctx);
        customSwitchTitle.setText("Option A");
        Switch customSwitch = new Switch(ctx);
        customSwitch.setId(android.R.id.switch_widget);
        customSwitch.setContentDescription("Custom switch");
        customSwitchRow.addView(customSwitchTitle);
        customSwitchRow.addView(customSwitch);
        root.addView(customSwitchRow);

        // Preference row with title + RadioButton + Settings gear button
        LinearLayout radioRow = new LinearLayout(ctx);
        radioRow.setClickable(true);
        TextView radioTitle = new TextView(ctx);
        radioTitle.setId(android.R.id.title);
        radioTitle.setText("Rambler");
        RadioButton radioButton = new RadioButton(ctx);
        radioButton.setId(android.R.id.checkbox);
        View gearButton = new View(ctx);
        gearButton.setClickable(true);
        gearButton.setContentDescription("Settings");
        gearButton.setMinimumWidth(0);
        radioRow.addView(radioTitle);
        radioRow.addView(radioButton);
        radioRow.addView(gearButton);
        root.addView(radioRow);

        // Initial pass
        RamblerOfflineVoiceSelectorRuntime.polishVoiceSettingsViewTree(root, ctx);
        assertEquals("Option A", switchWidget.getContentDescription());
        assertEquals("Custom switch", customSwitch.getContentDescription());
        assertEquals("Rambler", radioRow.getContentDescription());
        assertEquals("Rambler Settings", gearButton.getContentDescription());

        // Recycled pass: update sibling and row title texts on the same View instances
        switchTitle.setText("Option B");
        customSwitchTitle.setText("Option B");
        radioTitle.setText("Standard");
        RamblerOfflineVoiceSelectorRuntime.polishVoiceSettingsViewTree(root, ctx);

        assertEquals("Option B", switchWidget.getContentDescription());
        assertEquals("Custom switch", customSwitch.getContentDescription());
        assertEquals("Standard", radioRow.getContentDescription());
        assertEquals("Standard Settings", gearButton.getContentDescription());
    }

    @Test
    public void syncThreeWaySelectorsResolvesObfuscatedFragmentContextAndSwitchesToOffline() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        FakeObfuscatedSelectorPref jetson = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref traditional = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref offline = new FakeObfuscatedSelectorPref();

        jetson.checked = false;
        traditional.checked = true;
        offline.checked = false;

        Map<String, Object> prefs = new HashMap<>();
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_JETSON, jetson);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_TRADITIONAL, traditional);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_OFFLINE, offline);
        FakeR8ContextVoiceFragment fragment = new FakeR8ContextVoiceFragment(ctx, prefs);

        RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(fragment, true);
        assertNotNull(offline.c);
        assertNotNull(offline.i);
        assertFalse(offline.checked);

        offline.c.a();
        assertTrue(offline.checked);
        assertFalse(jetson.checked);
        assertFalse(traditional.checked);
        assertEquals(
                RamblerEnhancementsSettings.VOICE_MODE_OFFLINE,
                RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
    }

    @Test
    public void voiceIconAccessPointRewriteSwapsInOfflineCachesAndRevertsLosslessly() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        Map<String, Integer> drawables = new HashMap<>();
        drawables.put("ic_voice_offline_hex_key", 0x7f088801);
        drawables.put("ic_voice_offline_hex", 0x7f088802);
        Context resCtx = wrapWithDrawableIds(ctx, drawables);

        FakeVoiceIconModule module = new FakeVoiceIconModule(resCtx, 0x41);
        Icon stockIcon = Icon.createWithResource(resCtx, 0x7f0805ec);
        FakeAccessPointDef stockDef = new FakeAccessPointDef(0x7f0805ec, stockIcon, -10217, "extra");

        // Rambler+ mode leaves stock AccessPointDef untouched.
        assertSame(stockDef, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, stockDef));
        assertEquals(0, RamblerOfflineVoiceSelectorRuntime.getRewrittenVoiceDefCacheSizeForTesting());

        // Switch to Offline mode.
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                resCtx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));

        // Non-active state masks (hidden 0x08, mic-off 0x04, password 0x02, enterprise 0x10, no bit 0x01)
        // and null context/def must leave stockDef untouched.
        for (int inactiveMask : new int[]{0x00, 0x02, 0x04, 0x08, 0x10, 0x40, 0x42, 0x44, 0x48, 0x50}) {
            module.d = inactiveMask;
            assertSame("Expected untouched stockDef for mask 0x" + Integer.toHexString(inactiveMask),
                    stockDef, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, stockDef));
        }
        module.b = null;
        module.d = 0x41;
        assertSame(stockDef, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, stockDef));
        assertNull(RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, null));

        // Active state (0x41 / 0x21 / 0x01) rewrites to Hex key drawable + -10042, clears Icon field
        // and DOWN (-10224) / UP (-10225) actions, and caches by stockDef.
        module.b = resCtx;
        module.d = 0x41;
        Object rewrittenObj = RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, stockDef);
        assertNotSame(stockDef, rewrittenObj);
        assertTrue(rewrittenObj instanceof FakeAccessPointDef);
        FakeAccessPointDef rewritten = (FakeAccessPointDef) rewrittenObj;
        assertEquals(0x7f088801, rewritten.iconRes);
        assertNull(rewritten.iconField);
        assertEquals(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START, rewritten.pressKeyCode);
        assertNull(rewritten.pressKeyData);
        assertTrue(rewritten.hasAction(FakeActionType.PRESS));
        assertFalse(rewritten.hasAction(FakeActionType.DOWN));
        assertFalse(rewritten.hasAction(FakeActionType.UP));
        assertFalse(rewritten.rawActions.d);
        assertNull(rewritten.rawActions.e);
        // Stock object remains unmodified for lossless revert.
        assertEquals(0x7f0805ec, stockDef.iconRes);
        assertSame(stockIcon, stockDef.iconField);
        assertEquals(-10217, stockDef.pressKeyCode);
        assertTrue(stockDef.hasAction(FakeActionType.DOWN));
        assertTrue(stockDef.hasAction(FakeActionType.UP));

        // Map-backed builder action clearing works identically.
        Map<String, Integer> mapActions = new LinkedHashMap<>();
        mapActions.put("PRESS", -10217);
        mapActions.put("DOWN", RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_DOWN);
        mapActions.put("UP", RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_UP);
        FakeMapAccessPointDef mapStockDef = new FakeMapAccessPointDef(0x7f0805ec, -10217, "extra", mapActions);
        FakeMapAccessPointDef mapRewritten = (FakeMapAccessPointDef)
                RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, mapStockDef);
        assertEquals(Integer.valueOf(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START), mapRewritten.actions.get("PRESS"));
        assertFalse(mapRewritten.actions.containsKey("DOWN"));
        assertFalse(mapRewritten.actions.containsKey("UP"));
        assertTrue(mapStockDef.actions.containsKey("DOWN"));
        assertTrue(mapStockDef.actions.containsKey("UP"));

        // Cache hit returns exact same instance.
        assertSame(rewritten, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, stockDef));
        assertEquals(2, RamblerOfflineVoiceSelectorRuntime.getRewrittenVoiceDefCacheSizeForTesting());

        // Standard (0x01) active state mask also rewrites in Offline mode.
        module.d = 0x01;
        assertSame(rewritten, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, stockDef));

        // Switching back to Rambler+ or Standard reverts immediately and losslessly.
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                resCtx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
        assertSame(stockDef, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, stockDef));

        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                resCtx, RamblerEnhancementsSettings.VOICE_MODE_STANDARD));
        assertSame(stockDef, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, stockDef));

        // Fallback to ic_voice_offline_hex when ic_voice_offline_hex_key is absent (0).
        drawables.put("ic_voice_offline_hex_key", 0);
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                resCtx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        FakeAccessPointDef fallbackRewritten = (FakeAccessPointDef)
                RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(module, stockDef);
        assertNotSame(rewritten, fallbackRewritten);
        assertEquals(0x7f088802, fallbackRewritten.iconRes);
    }

    @Test
    public void selectingVoiceModePostsRefreshVoiceMicIconOnMainLooper() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        FakeVoiceIconModule module = new FakeVoiceIconModule(ctx, 0x41);
        RamblerOfflineVoiceSelectorRuntime.captureVoiceIconModule(module);

        FakeObfuscatedSelectorPref jetson = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref traditional = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref offline = new FakeObfuscatedSelectorPref();
        jetson.c = () -> {
            jetson.k(true);
            traditional.k(false);
        };
        traditional.c = () -> {
            jetson.k(false);
            traditional.k(true);
        };
        Map<String, Object> prefs = new HashMap<>();
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_JETSON, jetson);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_TRADITIONAL, traditional);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_OFFLINE, offline);
        FakeObfuscatedVoiceFragment fragment = new FakeObfuscatedVoiceFragment(ctx, prefs);

        RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(fragment, true);
        assertEquals(0, module.refreshCalls.get());

        offline.c.a();
        ShadowLooper.idleMainLooper();
        assertEquals(1, module.refreshCalls.get());

        jetson.c.a();
        ShadowLooper.idleMainLooper();
        assertEquals(2, module.refreshCalls.get());

        traditional.c.a();
        ShadowLooper.idleMainLooper();
        assertEquals(3, module.refreshCalls.get());
    }

    @Test
    public void offlineVoiceKeyAndEventInterceptFailClosedWithoutActiveService() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerOfflineVoiceController.onInputViewFinished();

        // Rambler+ mode must not intercept voice keycodes or events.
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                ctx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10217));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10224));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10225));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(-10042)));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(-10224)));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(-10225)));

        // Offline mode must fail-closed (return true) for -10042, -10217, -10224 (DOWN), and -10225 (UP)
        // even when toggleOrStartFromMic returns false (e.g., no IMS / password / incognito / error),
        // while letting non-voice key events pass through.
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10217));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10224));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10225));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(65));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(-10042)));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(-10217)));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(-10224)));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(-10225)));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(65)));
    }
}
