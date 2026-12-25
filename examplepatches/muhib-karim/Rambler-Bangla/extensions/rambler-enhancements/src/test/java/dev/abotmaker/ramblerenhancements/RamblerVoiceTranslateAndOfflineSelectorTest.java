package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.*;
import android.content.res.Resources;
import android.graphics.drawable.Icon;
import android.view.View;
import android.widget.*;
import dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerVoiceTranslateAndOfflineSelectorTest {
    private Context ctx;

    public enum FakeActionType { PRESS, DOWN, UP }
    public static final class FakeWnv {
        public Object[] b; public int c; public boolean d; public Object e;
        FakeWnv(Object[] entries, int size, boolean used, Object dup) { b = entries; c = size; d = used; e = dup; }
        FakeWnv copy() { return new FakeWnv(Arrays.copyOf(b, b.length), c, d, e); }
        void put(FakeActionType type, int code) {
            for (int i = 0; i < c; i++) if (type.equals(b[2 * i])) { b[2 * i + 1] = code; return; }
            if (b.length < (c + 1) * 2) b = Arrays.copyOf(b, (c + 1) * 2);
            b[2 * c] = type; b[2 * c + 1] = code; c++;
        }
        Map<FakeActionType, Integer> toMap() {
            EnumMap<FakeActionType, Integer> out = new EnumMap<>(FakeActionType.class);
            for (int i = 0; i < c; i++) if (b[2 * i] instanceof FakeActionType && b[2 * i + 1] instanceof Integer) out.put((FakeActionType) b[2 * i], (Integer) b[2 * i + 1]);
            return out;
        }
    }
    public static final class FakeAccessPointBuilder {
        int iconRes, pressKeyCode; Icon iconField; Object pressKeyData; public final FakeWnv a;
        FakeAccessPointBuilder(int ir, Icon ic, int pk, Object pd, FakeWnv w) { iconRes = ir; iconField = ic; pressKeyCode = pk; pressKeyData = pd; a = w.copy(); }
        public void i(int icon) { iconRes = icon; }
        public void p(int code, Object data) { pressKeyCode = code; pressKeyData = data; a.put(FakeActionType.PRESS, code); }
        public FakeAccessPointDef a() { return new FakeAccessPointDef(iconRes, iconField, pressKeyCode, pressKeyData, a); }
    }
    public static final class FakeAccessPointDef {
        final int iconRes, pressKeyCode; final Icon iconField; final Object pressKeyData; final FakeWnv rawActions; final Map<FakeActionType, Integer> actions;
        FakeAccessPointDef(int ir, Icon ic, int pk, Object pd) { this(ir, ic, pk, pd, new FakeWnv(new Object[]{FakeActionType.PRESS, pk, FakeActionType.DOWN, RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_DOWN, FakeActionType.UP, RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_UP}, 3, true, new Object())); }
        FakeAccessPointDef(int ir, Icon ic, int pk, Object pd, FakeWnv w) { iconRes = ir; iconField = ic; pressKeyCode = pk; pressKeyData = pd; rawActions = w.copy(); actions = rawActions.toMap(); }
        boolean hasAction(FakeActionType t) { return actions.containsKey(t); }
        public FakeAccessPointBuilder d() { return new FakeAccessPointBuilder(iconRes, iconField, pressKeyCode, pressKeyData, rawActions); }
    }
    public static final class FakeMapAccessPointBuilder {
        int iconRes, pressKeyCode; Object pressKeyData; public final Map<String, Integer> a;
        FakeMapAccessPointBuilder(int ir, int pk, Object pd, Map<String, Integer> act) { iconRes = ir; pressKeyCode = pk; pressKeyData = pd; a = new LinkedHashMap<>(act); }
        public void i(int icon) { iconRes = icon; } public void p(int code, Object data) { pressKeyCode = code; pressKeyData = data; a.put("PRESS", code); }
        public FakeMapAccessPointDef a() { return new FakeMapAccessPointDef(iconRes, pressKeyCode, pressKeyData, a); }
    }
    public static final class FakeMapAccessPointDef {
        final int iconRes, pressKeyCode; final Object pressKeyData; final Map<String, Integer> actions;
        FakeMapAccessPointDef(int ir, int pk, Object pd, Map<String, Integer> act) { iconRes = ir; pressKeyCode = pk; pressKeyData = pd; actions = new LinkedHashMap<>(act); }
        public FakeMapAccessPointBuilder d() { return new FakeMapAccessPointBuilder(iconRes, pressKeyCode, pressKeyData, actions); }
    }
    public static final class FakeVoiceIconModule { public Context b; public int d; public final AtomicInteger refreshCalls = new AtomicInteger(); FakeVoiceIconModule(Context c, int m) { b = c; d = m; } public void a() { refreshCalls.incrementAndGet(); } }
    public static final class FakeVoiceKeyData {
        public final int c;
        public final Object e;
        FakeVoiceKeyData(int c) { this(c, null); }
        FakeVoiceKeyData(int c, Object e) { this.c = c; this.e = e; }
    }
    public static final class FakeVoiceEvent {
        public final FakeVoiceKeyData[] b;
        public Object l;
        FakeVoiceEvent(int c) { this(c, null); }
        FakeVoiceEvent(int c, Object data) { b = new FakeVoiceKeyData[]{new FakeVoiceKeyData(c, data)}; }
    }
    public static final class FakeAccessPointMarker { public static final Object a = new Object(); }
    public static final class FakePrivateVoiceKeyData { private final int c; FakePrivateVoiceKeyData(int c) { this.c = c; } }
    public static final class FakePrivateVoiceEvent { private final FakePrivateVoiceKeyData[] b; FakePrivateVoiceEvent(int c) { b = new FakePrivateVoiceKeyData[]{new FakePrivateVoiceKeyData(c)}; } }

    @SuppressWarnings("deprecation")
    private static Context wrapWithDrawableIds(Context base, Map<String, Integer> ids) {
        Resources br = base.getResources(), wr = new Resources(br.getAssets(), br.getDisplayMetrics(), br.getConfiguration()) {
            @Override public int getIdentifier(String n, String dt, String dp) {
                if ("drawable".equals(dt) && n != null && ids.containsKey(n)) { Integer id = ids.get(n); return id != null ? id : 0; }
                return super.getIdentifier(n, dt, dp);
            }
        };
        return new ContextWrapper(base) { @Override public Resources getResources() { return wr; } };
    }
    private static Map<String, Object> threePrefs(Object j, Object t, Object o) {
        Map<String, Object> m = new HashMap<>(); m.put(RamblerOfflineVoiceSelectorRuntime.KEY_JETSON, j);
        m.put(RamblerOfflineVoiceSelectorRuntime.KEY_TRADITIONAL, t); m.put(RamblerOfflineVoiceSelectorRuntime.KEY_OFFLINE, o); return m;
    }

    @Before public void setUp() { ctx = RuntimeEnvironment.getApplication(); RamblerTestFixtures.resetAllRuntimes(ctx); RamblerFlagRuntime.seedApplicationContext(ctx); }
    @After public void tearDown() { RamblerTestFixtures.resetAllRuntimes(ctx); }

    @Test public void offlineModeIsDisabledComingSoonByDefaultAndRescuesLegacyOfflineUsers() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(false); assertFalse(RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable());
        RamblerEnhancementsSettings.preferencesOrNull(ctx).edit().putString(RamblerEnhancementsSettings.PREF_KEY_VOICE_TYPING_MODE, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE).commit();
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx) || RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));
        RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));

        FakeObfSelectorPref jetson = new FakeObfSelectorPref(), trad = new FakeObfSelectorPref(), offline = new FakeObfSelectorPref();
        offline.checked = true; offline.enabled = true; offline.c = () -> {}; offline.i = v -> {};
        jetson.c = () -> { jetson.k(true); trad.k(false); }; trad.c = () -> { jetson.k(false); trad.k(true); };
        RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(new FakeVoiceFragment(ctx, threePrefs(jetson, trad, offline)), true);
        assertFalse(offline.checked || offline.enabled); assertNull(offline.c); assertNull(offline.i); assertTrue(offline.summary.toString().contains("Coming soon"));
        assertTrue(jetson.checked); assertFalse(trad.checked); assertEquals(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        trad.c.a(); assertTrue(trad.checked); assertFalse(jetson.checked || offline.checked); assertTrue(offline.summary.toString().contains("Coming soon"));
        jetson.c.a(); assertTrue(jetson.checked); assertFalse(offline.checked); RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
    }

    @Test public void offlineModeIsLockedByDefaultAndInterceptsVoiceKeyWhenUnlocked() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(false); RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(false);
        assertFalse(RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable());
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx) || RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));

        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        assertTrue(RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable());
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx) && RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));
    }

    @Test public void threeWayVoiceModeExclusivitySyncsAndIsolatesStandardAndOffline() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        FakeTwoStatePref j = new FakeTwoStatePref(), t = new FakeTwoStatePref(), o = new FakeTwoStatePref();
        RamblerOfflineVoiceSelectorRuntime.applyExclusiveCheckedState(j, t, o, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        assertFalse(j.checked || t.checked); assertTrue(o.checked);
        RamblerOfflineVoiceSelectorRuntime.applyExclusiveCheckedState(j, t, o, RamblerEnhancementsSettings.VOICE_MODE_STANDARD);
        assertFalse(j.checked || o.checked); assertTrue(t.checked);
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx) && !RamblerEnhancementsSettings.isStandardVoiceMode(ctx) && !RamblerVoiceTranslateSettings.isOnlineEngineBlocked(ctx));
        RamblerVoiceTranslateSettings.writeEngine(ctx, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX);
        assertTrue(RamblerVoiceTranslateSettings.isOnlineEngineBlocked(ctx));
        RamblerVoiceTranslateSettings.writeEngine(ctx, RamblerVoiceTranslateSettings.ENGINE_AUTO);
        assertFalse(RamblerVoiceTranslateSettings.isOnlineEngineBlocked(ctx));
        assertEquals(-10042, RamblerVoiceToolbarRuntime.resolveLaunchVoiceKeyCode(-10042));
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_STANDARD));
        assertTrue(RamblerEnhancementsSettings.isStandardVoiceMode(ctx)); assertFalse(RamblerVoiceTranslateSettings.isOnlineEngineBlocked(ctx));
        assertEquals(-10042, RamblerVoiceToolbarRuntime.resolveLaunchVoiceKeyCode(-10042));
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
        assertFalse(RamblerVoiceTranslateSettings.isOnlineEngineBlocked(ctx));
    }

    @Test public void offlineModeHardBlocksCloudTranslateNetworkCallsAndConsumesNextOnly() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true); RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        RamblerEnhancementsSettings.writeByokApiKey(ctx, "AIzaFakeKey123"); RamblerVoiceTranslateSettings.writeEnabled(ctx, true);
        RamblerVoiceTranslateSettings.writeSourceLang(ctx, "bn"); RamblerVoiceTranslateSettings.writeTargetLang(ctx, "en");
        RamblerVoiceTranslateSettings.writeEngine(ctx, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX); RamblerVoiceTranslateSettings.writeNextDictationOnly(ctx, true);
        AtomicInteger httpCalls = new AtomicInteger();
        RamblerVoiceTranslateEngine.setHttpTransportForTesting((u, h, j, ct, rt) -> { httpCalls.incrementAndGet(); return new RamblerByokCleanupEngine.HttpResponse(200, "{}"); });
        RamblerVoiceTranslateEngine.setOfflineBackend(new RamblerVoiceTranslateEngine.OfflineTranslatorBackend() { @Override public boolean isPairSupported(Context c, String s, String t) { return "bn".equals(s) && "en".equals(t); } @Override public String translate(Context c, String text, String s, String t) { return "I am fine today"; } });
        String tr = RamblerVoiceTranslateRuntime.translateForOfflineCommit(ctx, RamblerTestFixtures.textEditor(null), "আমি আজকে ভালো আছি", HexOfflineSettings.Snapshot.defaults());
        assertEquals(0, httpCalls.get()); assertEquals("I am fine today.", tr); assertFalse(RamblerVoiceTranslateSettings.snapshot(ctx).enabled);
        assertEquals("আমি আজকে ভালো আছি", RamblerVoiceTranslateRuntime.peekPendingUndo().originalText);
    }

    @Test public void laaruExtractionSkipsInterimAndReturnsFinalVoiceText() {
        FakeLaaru interim = new FakeLaaru(Arrays.asList(new FakeToken("hello ", false), new FakeToken("wo", true)));
        assertNull(RamblerVoiceTranslateRuntime.extractFinalVoiceTextFromLaaru(interim)); assertNull(RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(interim));
        FakeLaaru fin = new FakeLaaru(Arrays.asList(new FakeToken("hello ", false), new FakeToken("world", false)));
        assertEquals("hello world", RamblerVoiceTranslateRuntime.extractFinalVoiceTextFromLaaru(fin)); assertEquals("hello world", RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(fin));
        assertNull(RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(new FakeRealLaaru(Arrays.asList(new FakeRealLaaryToken("hello ", true, false), new FakeRealLaaryToken("wo", false, false)))));
        assertNull(RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(new FakeRealLaaru(Collections.singletonList(new FakeRealLaaryToken("hello", false, true)))));
        assertEquals("hello world", RamblerOfflineVoiceSelectorRuntime.extractFinalVoiceTextFromLaaru(new FakeRealLaaru(Arrays.asList(new FakeRealLaaryToken("hello ", true, false), new FakeRealLaaryToken("world", true, false)))));
    }

    @Test public void toolbarAccessPointIncludesVoiceTranslateAndPreservesLegacyFourArgContract() {
        List<String> clip = Collections.singletonList("clipboard");
        assertEquals(Arrays.asList("clipboard", RamblerToolbarAccessPoint.TOKEN, RamblerToolbarAccessPoint.VOICE_ORB_TOKEN), RamblerToolbarAccessPoint.updateCatalogTokens(clip, true, true, true));
        assertEquals(Arrays.asList("clipboard", RamblerToolbarAccessPoint.TOKEN, RamblerToolbarAccessPoint.VOICE_ORB_TOKEN, RamblerToolbarAccessPoint.VOICE_TRANSLATE_TOKEN), RamblerToolbarAccessPoint.updateCatalogTokens(clip, true, true, true, true));
    }

    @Test public void syncThreeWaySelectorsPreservesFreshInstallAndSwitchesModesWithoutClobberingGear() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        FakeObfSelectorPref jetson = new FakeObfSelectorPref(), trad = new FakeObfSelectorPref(), offline = new FakeObfSelectorPref();
        jetson.checked = false; jetson.t = "com.google.android.apps.inputmethod.latin.preference.JetsonVoiceSettingsFragment";
        trad.checked = true; trad.t = "com.google.android.apps.inputmethod.latin.preference.TraditionalVoiceSettingsFragment"; offline.checked = true;
        AtomicInteger jCalls = new AtomicInteger(), tCalls = new AtomicInteger(), jGear = new AtomicInteger(), tGear = new AtomicInteger();
        jetson.c = () -> { jCalls.incrementAndGet(); jetson.k(true); trad.k(false); }; trad.c = () -> { tCalls.incrementAndGet(); jetson.k(false); trad.k(true); };
        View.OnClickListener origJ = v -> { jGear.incrementAndGet(); jetson.k(true); trad.k(false); }, origT = v -> { tGear.incrementAndGet(); jetson.k(false); trad.k(true); };
        jetson.i = origJ; trad.i = origT; FakeVoiceFragment frag = new FakeVoiceFragment(ctx, threePrefs(jetson, trad, offline));

        assertFalse(RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx));
        RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(frag, true);
        assertFalse(RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx)); assertFalse(jetson.checked || offline.checked); assertTrue(trad.checked);
        assertNull(jetson.t); assertNull(trad.t); assertTrue(offline.summary.toString().contains("On-device Hex"));
        assertNotNull(offline.c); assertNotNull(offline.i); assertNotSame(origJ, jetson.i); assertNotSame(origT, trad.i);

        View.OnClickListener wiredOff = offline.i; RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(frag, true); assertSame(wiredOff, offline.i);
        offline.c.a(); assertTrue(offline.checked && !jetson.checked && !trad.checked && RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx));
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)); assertSame(wiredOff, offline.i);

        jetson.c.a(); assertEquals(1, jCalls.get()); assertTrue(jetson.checked && !trad.checked && !offline.checked);
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
        offline.c.a(); assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(ctx));
        jetson.i.onClick(new View(ctx)); assertEquals(1, jGear.get());
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, RamblerEnhancementsSettings.readVoiceTypingMode(ctx)); assertTrue(jetson.checked && !offline.checked);
        offline.c.a(); trad.i.onClick(new View(ctx)); assertEquals(1, tGear.get());
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_STANDARD, RamblerEnhancementsSettings.readVoiceTypingMode(ctx)); assertTrue(trad.checked && !offline.checked);
        offline.c.a(); trad.c.a(); assertEquals(1, tCalls.get()); assertFalse(jetson.checked || offline.checked); assertTrue(trad.checked);
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_STANDARD, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
    }

    @Test public void polishVoiceSettingsViewTreeFixesSwitchRadioAndGearAccessibility() {
        LinearLayout root = new LinearLayout(ctx), swRow = new LinearLayout(ctx), radRow = new LinearLayout(ctx);
        swRow.setClickable(true); TextView swT = new TextView(ctx); swT.setText("Voice typing");
        Switch sw = new Switch(ctx); sw.setId(android.R.id.switch_widget); sw.setClickable(true); swRow.addView(swT); swRow.addView(sw); root.addView(swRow);
        radRow.setClickable(true); TextView radT = new TextView(ctx); radT.setId(android.R.id.title); radT.setText("Offline");
        RadioButton rb = new RadioButton(ctx); rb.setId(android.R.id.checkbox); rb.setClickable(true); rb.setFocusable(true);
        View gear = new View(ctx); gear.setClickable(true); gear.setContentDescription("Settings"); gear.setMinimumWidth(0);
        radRow.addView(radT); radRow.addView(rb); radRow.addView(gear); root.addView(radRow);

        RamblerOfflineVoiceSelectorRuntime.polishVoiceSettingsViewTree(root, ctx);
        assertEquals("Voice typing", sw.getContentDescription()); assertFalse(sw.isClickable()); assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, sw.getImportantForAccessibility());
        assertEquals("Offline", radRow.getContentDescription()); assertFalse(rb.isClickable() || rb.isFocusable()); assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, rb.getImportantForAccessibility());
        assertEquals("Offline Settings", gear.getContentDescription()); assertTrue(gear.getMinimumWidth() >= Math.round(48 * ctx.getResources().getDisplayMetrics().density));
        RamblerOfflineVoiceSelectorRuntime.polishVoiceSettingsViewTree(root, ctx); assertEquals("Offline Settings", gear.getContentDescription());
    }

    @Test public void polishVoiceSettingsViewTreeUpdatesLabelsWhenViewsAreRecycled() {
        LinearLayout root = new LinearLayout(ctx), r1 = new LinearLayout(ctx), r2 = new LinearLayout(ctx), r3 = new LinearLayout(ctx);
        r1.setClickable(true); TextView t1 = new TextView(ctx); t1.setText("Option A"); Switch s1 = new Switch(ctx); s1.setId(android.R.id.switch_widget); s1.setClickable(true); r1.addView(t1); r1.addView(s1); root.addView(r1);
        r2.setClickable(true); TextView t2 = new TextView(ctx); t2.setText("Option A"); Switch s2 = new Switch(ctx); s2.setId(android.R.id.switch_widget); s2.setContentDescription("Custom switch"); r2.addView(t2); r2.addView(s2); root.addView(r2);
        r3.setClickable(true); TextView t3 = new TextView(ctx); t3.setId(android.R.id.title); t3.setText("Rambler"); RadioButton rb = new RadioButton(ctx); rb.setId(android.R.id.checkbox);
        View gear = new View(ctx); gear.setClickable(true); gear.setContentDescription("Settings"); gear.setMinimumWidth(0); r3.addView(t3); r3.addView(rb); r3.addView(gear); root.addView(r3);

        RamblerOfflineVoiceSelectorRuntime.polishVoiceSettingsViewTree(root, ctx);
        assertEquals("Option A", s1.getContentDescription()); assertEquals("Custom switch", s2.getContentDescription());
        assertEquals("Rambler", r3.getContentDescription()); assertEquals("Rambler Settings", gear.getContentDescription());
        t1.setText("Option B"); t2.setText("Option B"); t3.setText("Standard");
        RamblerOfflineVoiceSelectorRuntime.polishVoiceSettingsViewTree(root, ctx);
        assertEquals("Option B", s1.getContentDescription()); assertEquals("Custom switch", s2.getContentDescription());
        assertEquals("Standard", r3.getContentDescription()); assertEquals("Standard Settings", gear.getContentDescription());
    }

    @Test public void syncThreeWaySelectorsResolvesObfuscatedFragmentContextAndSwitchesToOffline() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        FakeObfSelectorPref j = new FakeObfSelectorPref(), t = new FakeObfSelectorPref(), o = new FakeObfSelectorPref(); t.checked = true;
        RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(new FakeR8VoiceFragment(ctx, threePrefs(j, t, o)), true);
        assertNotNull(o.c); assertNotNull(o.i); assertFalse(o.checked); o.c.a();
        assertTrue(o.checked && !j.checked && !t.checked); assertEquals(RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
    }

    @Test public void voiceIconAccessPointRewriteSwapsInOfflineCachesAndRevertsLosslessly() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        Map<String, Integer> drawables = new HashMap<>(); drawables.put("ic_voice_offline_hex_key", 0x7f088801); drawables.put("ic_voice_offline_hex", 0x7f088802);
        Context resCtx = wrapWithDrawableIds(ctx, drawables); FakeVoiceIconModule mod = new FakeVoiceIconModule(resCtx, 0x41);
        Icon stockIcon = Icon.createWithResource(resCtx, 0x7f0805ec); FakeAccessPointDef stockDef = new FakeAccessPointDef(0x7f0805ec, stockIcon, -10217, "extra");
        Object nonOffObj = RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertNotSame(stockDef, nonOffObj);
        FakeAccessPointDef nonOff = (FakeAccessPointDef) nonOffObj;
        assertEquals(0x7f0805ec, nonOff.iconRes); assertSame(stockIcon, nonOff.iconField); assertEquals(-10217, nonOff.pressKeyCode);
        assertTrue(nonOff.hasAction(FakeActionType.PRESS)); assertFalse(nonOff.hasAction(FakeActionType.DOWN) || nonOff.hasAction(FakeActionType.UP));
        assertEquals(1, RamblerOfflineVoiceSelectorRuntime.getRewrittenVoiceDefCacheSizeForTesting());
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(resCtx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        for (int mask : new int[]{0x00, 0x02, 0x04, 0x08, 0x10, 0x40, 0x42, 0x44, 0x48, 0x50}) { mod.d = mask; assertSame(stockDef, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef)); }
        mod.b = null; mod.d = 0x41; assertSame(stockDef, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef));
        assertNull(RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, null));

        mod.b = resCtx; mod.d = 0x41; Object rwObj = RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertNotSame(stockDef, rwObj); assertTrue(rwObj instanceof FakeAccessPointDef); FakeAccessPointDef rw = (FakeAccessPointDef) rwObj;
        assertEquals(0x7f088801, rw.iconRes); assertNull(rw.iconField); assertEquals(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START, rw.pressKeyCode);
        assertNull(rw.pressKeyData); assertTrue(rw.hasAction(FakeActionType.PRESS)); assertFalse(rw.hasAction(FakeActionType.DOWN) || rw.hasAction(FakeActionType.UP));
        assertFalse(rw.rawActions.d); assertNull(rw.rawActions.e);
        assertEquals(0x7f0805ec, stockDef.iconRes); assertSame(stockIcon, stockDef.iconField); assertEquals(-10217, stockDef.pressKeyCode);
        assertTrue(stockDef.hasAction(FakeActionType.DOWN) && stockDef.hasAction(FakeActionType.UP));

        Map<String, Integer> mapAct = new LinkedHashMap<>(); mapAct.put("PRESS", -10217); mapAct.put("DOWN", RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_DOWN); mapAct.put("UP", RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_UP);
        FakeMapAccessPointDef mapStock = new FakeMapAccessPointDef(0x7f0805ec, -10217, "extra", mapAct), mapRw = (FakeMapAccessPointDef) RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, mapStock);
        assertEquals(Integer.valueOf(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START), mapRw.actions.get("PRESS"));
        assertFalse(mapRw.actions.containsKey("DOWN") || mapRw.actions.containsKey("UP")); assertTrue(mapStock.actions.containsKey("DOWN") && mapStock.actions.containsKey("UP"));
        assertSame(rw, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef));
        assertEquals(2, RamblerOfflineVoiceSelectorRuntime.getRewrittenVoiceDefCacheSizeForTesting());
        mod.d = 0x01; assertSame(rw, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef));

        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(resCtx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
        FakeAccessPointDef rpBack = (FakeAccessPointDef) RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertEquals(0x7f0805ec, rpBack.iconRes); assertSame(stockIcon, rpBack.iconField); assertEquals(-10217, rpBack.pressKeyCode);
        assertFalse(rpBack.hasAction(FakeActionType.DOWN) || rpBack.hasAction(FakeActionType.UP));
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(resCtx, RamblerEnhancementsSettings.VOICE_MODE_STANDARD));
        FakeAccessPointDef stdBack = (FakeAccessPointDef) RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertEquals(0x7f0805ec, stdBack.iconRes); assertSame(stockIcon, stdBack.iconField); assertEquals(-10217, stdBack.pressKeyCode);
        assertFalse(stdBack.hasAction(FakeActionType.DOWN) || stdBack.hasAction(FakeActionType.UP));
        drawables.put("ic_voice_offline_hex_key", 0); assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(resCtx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        FakeAccessPointDef fb = (FakeAccessPointDef) RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertNotSame(rw, fb); assertEquals(0x7f088802, fb.iconRes);
    }

    @Test public void selectingVoiceModePostsRefreshVoiceMicIconOnMainLooper() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true); FakeVoiceIconModule mod = new FakeVoiceIconModule(ctx, 0x41);
        RamblerOfflineVoiceSelectorRuntime.captureVoiceIconModule(mod); FakeObfSelectorPref j = new FakeObfSelectorPref(), t = new FakeObfSelectorPref(), o = new FakeObfSelectorPref();
        j.c = () -> { j.k(true); t.k(false); }; t.c = () -> { j.k(false); t.k(true); };
        RamblerOfflineVoiceSelectorRuntime.syncThreeWaySelectors(new FakeVoiceFragment(ctx, threePrefs(j, t, o)), true);
        assertEquals(0, mod.refreshCalls.get());
        o.c.a(); RamblerTestFixtures.idle(); assertEquals(1, mod.refreshCalls.get());
        j.c.a(); RamblerTestFixtures.idle(); assertEquals(2, mod.refreshCalls.get());
        t.c.a(); RamblerTestFixtures.idle(); assertEquals(3, mod.refreshCalls.get());
    }

    @Test public void offlineVoiceKeyAndEventInterceptFailClosedWithoutActiveService() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true); RamblerOfflineVoiceController.onInputViewFinished();
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
        for (int kc : new int[]{-10042, -10217, -10224, -10225}) assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(kc));
        for (int kc : new int[]{-10042, -10224, -10225}) assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(kc)));
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        for (int kc : new int[]{-10042, -10217, -10224, -10225}) assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(kc) && RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(kc)));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(65) || RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakeVoiceEvent(65)));
    }

    @Test public void offlineVoiceKeyDownAndUpDoNotToggleAndStartAgenticDebounceWithin180Ms() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        FakeImeService ims = Robolectric.setupService(FakeImeService.class);
        ims.initBuffer(""); ims.editorInfo = RamblerTestFixtures.textEditor("com.example.chat");
        RamblerOfflineVoiceController.onInputViewStarted(ims);
        RamblerOfflineVoiceController.setRecordAudioPermissionForTesting(true);
        AtomicInteger toggleCalls = new AtomicInteger(0);
        RamblerOfflineVoiceController.setSpeechBackend(new RamblerOfflineVoiceController.OfflineSpeechBackend() {
            @Override public boolean isReady(Context c, String e, String l) { toggleCalls.incrementAndGet(); return false; }
            @Override public String getMissingModelMessage(Context c, String e, String l) { return "Model missing"; }
            @Override public String transcribePartial(Context c, short[] p, int n, String e, String l) { return ""; }
            @Override public String transcribeFinal(Context c, short[] p, int n, String e, String l) { return ""; }
        });
        AtomicLong nowMs = new AtomicLong(0L);
        RamblerOfflineVoiceSelectorRuntime.setUptimeClockForTesting(nowMs::get);

        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_DOWN));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_UP));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakePrivateVoiceEvent(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_DOWN)));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakePrivateVoiceEvent(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_UP)));
        assertEquals(0, toggleCalls.get());

        // Starts cleanly even when monotonic uptime begins at 0ms.
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakePrivateVoiceEvent(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START)));
        assertEquals(1, toggleCalls.get());

        // Duplicate START / AGENTIC dispatches within 180ms are intercepted without re-toggling.
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START));
        nowMs.set(RamblerOfflineVoiceSelectorRuntime.VOICE_KEY_DEBOUNCE_MS - 1L);
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_AGENTIC));
        assertEquals(1, toggleCalls.get());

        // At >=180ms, AGENTIC triggers cleanly again and restarts the debounce window.
        nowMs.set(RamblerOfflineVoiceSelectorRuntime.VOICE_KEY_DEBOUNCE_MS);
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_AGENTIC));
        assertEquals(2, toggleCalls.get());

        nowMs.set(RamblerOfflineVoiceSelectorRuntime.VOICE_KEY_DEBOUNCE_MS + 100L);
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(new FakePrivateVoiceEvent(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START)));
        assertEquals(2, toggleCalls.get());
    }

    @Test public void bidirectionalTranslationAutoFlipsDirectionOnlineAndOfflineAndRoundTripsBackup() throws Exception {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerVoiceTranslateSettings.writeEnabled(ctx, true);
        RamblerVoiceTranslateSettings.writeSourceLang(ctx, "bn");
        RamblerVoiceTranslateSettings.writeTargetLang(ctx, "en");
        RamblerVoiceTranslateSettings.writeEngine(ctx, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX);

        RamblerVoiceTranslateEngine.setOfflineBackend(new RamblerVoiceTranslateEngine.OfflineTranslatorBackend() {
            @Override public boolean isPairSupported(Context c, String s, String t) {
                return ("bn".equals(s) && "en".equals(t)) || ("en".equals(s) && "bn".equals(t));
            }
            @Override public String translate(Context c, String text, String s, String t) {
                return "[" + s + "->" + t + "]" + text;
            }
        });

        RamblerVoiceTranslateSettings.writeBidirectional(ctx, false);
        RamblerVoiceTranslateSettings.Snapshot uniAuto = new RamblerVoiceTranslateSettings.Snapshot(
                true, "auto", "bn", false, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, true, true, false, false, List.of("bn", "en"), false);
        RamblerVoiceTranslateEngine.TranslationResult sameRes = RamblerVoiceTranslateEngine.translateSync(
                ctx, RamblerTestFixtures.textEditor(null), "আমি ভালো আছি", uniAuto, true);
        assertEquals(RamblerVoiceTranslateEngine.REASON_SAME_LANGUAGE, sameRes.reason);

        RamblerVoiceTranslateSettings.writeBidirectional(ctx, true);
        RamblerVoiceTranslateSettings.Snapshot bi = RamblerVoiceTranslateSettings.snapshot(ctx);
        assertTrue(bi.bidirectional);
        assertEquals("BN\u21C4EN", RamblerVoiceTranslateSettings.formatCompactBadge(ctx));
        assertEquals("BN\u21C4EN", RamblerMicWheelRuntime.formatWheelTranslateBadge(bi));
        List<RamblerRadialWheelView.Sector> wheelSectors = RamblerRadialWheelView.buildMicVoiceSectors(
                RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, true, RamblerMicWheelRuntime.formatWheelTranslateBadge(bi));
        assertEquals("BN\u21C4EN", wheelSectors.get(3).shortLabel);

        RamblerVoiceTranslateEngine.TranslationResult bnToEn = RamblerVoiceTranslateEngine.translateSync(
                ctx, RamblerTestFixtures.textEditor(null), "আমি ভালো আছি", bi, true);
        assertTrue(bnToEn.ok);
        assertEquals("en", bnToEn.effectiveTargetLang);
        assertEquals("[bn->en]আমি ভালো আছি", bnToEn.translatedText);

        RamblerVoiceTranslateEngine.TranslationResult enToBn = RamblerVoiceTranslateEngine.translateSync(
                ctx, RamblerTestFixtures.textEditor(null), "How are you today", bi, true);
        assertTrue(enToBn.ok);
        assertEquals("bn", enToBn.effectiveTargetLang);
        assertEquals("[en->bn]How are you today", enToBn.translatedText);

        List<String> requestedUrls = new ArrayList<>();
        RamblerVoiceTranslateEngine.setGoogleTranslateTransportForTesting((url, headers, ct, rt) -> {
            requestedUrls.add(url);
            return new RamblerByokCleanupEngine.HttpResponse(200, "[[[\"translated\"]]]");
        });
        try {
            RamblerVoiceTranslateSettings.Snapshot biAutoGoogle = new RamblerVoiceTranslateSettings.Snapshot(
                    true, "auto", "en", false, RamblerVoiceTranslateSettings.ENGINE_GOOGLE_TRANSLATE, true, true, false, false, List.of("en", "bn"), true);
            RamblerVoiceTranslateEngine.TranslationResult gBn = RamblerVoiceTranslateEngine.translateSync(
                    ctx, RamblerTestFixtures.textEditor(null), "কেমন আছেন", biAutoGoogle, false);
            assertTrue(gBn.ok);
            assertEquals("en", gBn.effectiveTargetLang);
            assertTrue(requestedUrls.get(0).contains("sl=bn&tl=en"));

            RamblerVoiceTranslateEngine.TranslationResult gEn = RamblerVoiceTranslateEngine.translateSync(
                    ctx, RamblerTestFixtures.textEditor(null), "Good morning", biAutoGoogle, false);
            assertTrue(gEn.ok);
            assertEquals("bn", gEn.effectiveTargetLang);
            assertTrue(requestedUrls.get(1).contains("sl=en&tl=bn"));
        } finally {
            RamblerVoiceTranslateEngine.setGoogleTranslateTransportForTesting(null);
        }

        String exported = RamblerBackupManager.exportJson(ctx);
        assertTrue(exported.contains("\"bidirectional\":true") || exported.contains("\"bidirectional\": true"));
        RamblerVoiceTranslateSettings.writeBidirectional(ctx, false);
        assertFalse(RamblerVoiceTranslateSettings.snapshot(ctx).bidirectional);
        RamblerBackupManager.ImportResult imp = RamblerBackupManager.importJson(ctx, exported);
        assertTrue(imp.success);
        assertTrue(RamblerVoiceTranslateSettings.snapshot(ctx).bidirectional);
    }

    @Test public void voiceTranslateToolbarTileDefaultsVisibleWhileStripPillStaysDisabled() {
        assertTrue(RamblerVoiceTranslateSettings.Snapshot.defaults().showButtonUnderStrip);
        assertTrue(RamblerVoiceTranslateSettings.snapshot(ctx).showButtonUnderStrip);
        assertTrue(RamblerToolbarAccessPoint.shouldIncludeVoiceTranslate(ctx));
        RamblerVoiceTranslateSettings.writeEnabled(ctx, true);
        assertFalse(RamblerVoiceTranslateStripOverlay.shouldShowOverlayPill(ctx));
    }

    @Test public void ramblerPlusMicEventStampsAccessPointSourceWithoutSwallowing() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerDynamicConfig.VOICE_TOOLBAR_EVENT_SOURCE_FIELD = "l";
        RamblerDynamicConfig.VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS = FakeAccessPointMarker.class.getName();
        RamblerDynamicConfig.VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD = "a";
        RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = "e";
        RamblerVoiceToolbarRuntime.resetForTesting();
        RamblerEnhancementsSettings.writeBanglaKeyboardStandardVoice(ctx, false);

        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
        Map<String, Integer> drawables = new HashMap<>();
        drawables.put("ic_voice_offline_hex_key", 0x7f088801);
        Context resCtx = wrapWithDrawableIds(ctx, drawables);
        FakeVoiceIconModule mod = new FakeVoiceIconModule(resCtx, 0x41);
        Icon stockIcon = Icon.createWithResource(resCtx, 0x7f0805ec);
        FakeAccessPointDef stockDef = new FakeAccessPointDef(0x7f0805ec, stockIcon, -10217, "extra");
        FakeAccessPointDef rewrittenRp = (FakeAccessPointDef) RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertNotSame(stockDef, rewrittenRp);
        assertEquals(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_AGENTIC, rewrittenRp.pressKeyCode);
        assertEquals(RamblerOfflineVoiceSelectorRuntime.RAMBLER_MIC_PRESS_MARKER, rewrittenRp.pressKeyData);
        assertFalse(rewrittenRp.hasAction(FakeActionType.DOWN) || rewrittenRp.hasAction(FakeActionType.UP));

        // Idle Mic PRESS tagged with RAMBLER_MIC_PRESS_MARKER stamps mua.a and passes through.
        Object softKeySource = new Object();
        FakeVoiceEvent rpEv = new FakeVoiceEvent(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_AGENTIC,
                RamblerOfflineVoiceSelectorRuntime.RAMBLER_MIC_PRESS_MARKER);
        rpEv.l = softKeySource;
        assertFalse("Rambler+ idle mic -10217 must pass through to fhv.m(Lohe)", RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(rpEv));
        assertSame("Rambler+ idle mic -10217 must overwrite non-null SoftKeyView source with mua.a marker", FakeAccessPointMarker.a, rpEv.l);

        // Active checkmark ("push_to_ramble") PRESS -10217 has null payload and must NOT stamp mua.a (prevents double fhv.C abort).
        FakeVoiceEvent checkPressEv = new FakeVoiceEvent(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_AGENTIC, null);
        checkPressEv.l = softKeySource;
        assertFalse("Checkmark -10217 must pass through untouched", RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(checkPressEv));
        assertSame("Checkmark -10217 must NOT stamp mua.a marker", softKeySource, checkPressEv.l);

        // Native DOWN (-10224) and UP (-10225) on checkmark must pass through without stamping mua.a.
        for (int kc : new int[]{RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_DOWN, RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_UP}) {
            FakeVoiceEvent duEv = new FakeVoiceEvent(kc, null);
            duEv.l = softKeySource;
            assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(duEv));
            assertSame(softKeySource, duEv.l);
        }

        // Standard mode with no DOWN/UP actions returns stockDef completely untouched (same instance).
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(resCtx, RamblerEnhancementsSettings.VOICE_MODE_STANDARD));
        FakeWnv pressOnlyWnv = new FakeWnv(new Object[]{FakeActionType.PRESS, RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START}, 1, false, null);
        FakeAccessPointDef stdNoDownUp = new FakeAccessPointDef(0x7f0805ec, stockIcon, RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START, null, pressOnlyWnv);
        assertSame(stdNoDownUp, RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stdNoDownUp));

        // Cache discriminator avoids stale entries across Offline -> Rambler+ -> Standard -> Rambler+.
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(resCtx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        FakeAccessPointDef offDef = (FakeAccessPointDef) RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertEquals(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START, offDef.pressKeyCode);
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(resCtx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
        FakeAccessPointDef rpDef2 = (FakeAccessPointDef) RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertEquals(RamblerOfflineVoiceSelectorRuntime.RAMBLER_MIC_PRESS_MARKER, rpDef2.pressKeyData);
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(resCtx, RamblerEnhancementsSettings.VOICE_MODE_STANDARD));
        FakeAccessPointDef stdDef2 = (FakeAccessPointDef) RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertEquals("extra", stdDef2.pressKeyData);
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(resCtx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
        FakeAccessPointDef rpDef3 = (FakeAccessPointDef) RamblerOfflineVoiceSelectorRuntime.maybeRewriteVoiceAccessPoint(mod, stockDef);
        assertEquals(RamblerOfflineVoiceSelectorRuntime.RAMBLER_MIC_PRESS_MARKER, rpDef3.pressKeyData);

        FakeVoiceEvent stdEv = new FakeVoiceEvent(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_START);
        stdEv.l = softKeySource;
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_STANDARD));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(stdEv));
        assertSame("Standard -10042 must leave event source untouched", softKeySource, stdEv.l);

        FakeVoiceEvent offEv = new FakeVoiceEvent(RamblerOfflineVoiceSelectorRuntime.VOICE_KEYCODE_AGENTIC,
                RamblerOfflineVoiceSelectorRuntime.RAMBLER_MIC_PRESS_MARKER);
        offEv.l = softKeySource;
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertTrue("Offline -10217 must still be intercepted", RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceEvent(offEv));
        assertSame("Offline -10217 must not stamp mua.a marker", softKeySource, offEv.l);
    }
}
