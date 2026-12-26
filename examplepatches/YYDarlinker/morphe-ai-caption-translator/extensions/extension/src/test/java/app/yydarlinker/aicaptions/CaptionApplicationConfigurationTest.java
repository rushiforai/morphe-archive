package app.yydarlinker.aicaptions;

import app.yydarlinker.aicaptions.settings.AiCaptionConfig;
import app.yydarlinker.aicaptions.settings.ApiProfiles;
import app.yydarlinker.aicaptions.settings.CaptionSettingsPreference;
import app.yydarlinker.aicaptions.settings.CaptionSettingsSwitch;
import app.yydarlinker.aicaptions.settings.ConfigCredentialFailureTest;
import app.yydarlinker.aicaptions.settings.SecureApiKey;
import app.yydarlinker.aicaptions.settings.DialogTestViews;

import app.yydarlinker.aicaptions.host.CaptionActions;
import app.yydarlinker.aicaptions.host.CaptionRuntimePorts;
import app.yydarlinker.aicaptions.overlay.CaptionOverlay;

import static org.junit.Assert.*;
import android.content.Context;
import android.os.Looper;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

/** Real UI -> application -> controller. Only device display/model discovery are replaced.
 * An already running scope is seeded explicitly, with real Session/Job/publication/render guards;
 * settings, endpoint binding, KeyStore provider, Cipher and refresh/activate are production code.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28, manifest=Config.NONE, shadows={ ConfigCredentialFailureTest.Connections.class,
        CaptionApplicationConfigurationTest.Surface.class})
@LooperMode(LooperMode.Mode.PAUSED)
public class CaptionApplicationConfigurationTest {
    @Implements(CaptionOverlay.class) public static class Surface {
        @Implementation protected static void refreshStyle(Context c) {
            styles++;
            if(failStyle)throw new IllegalStateException("fixture display callback failed");
        }
    }
    static int styles;
    static boolean failStyle;
    final ConfigCredentialFailureTest fixture=new ConfigCredentialFailureTest();
    final Map<Field,Object> originals=new LinkedHashMap<>();
    final List<RebuildController.Session> scopes=new ArrayList<>();
    CaptionRuntimePorts application;
    RebuildController.Session old;
    RebuildController.Job job;
    TranslationOutput.RenderGuard guard;
    final String source="https://www.youtube.com/api/timedtext?v=abcdefghijk&lang=en&tlang=zh-Hans";

    Field field(Class<?> type,String name) throws Exception {
        Field f=type.getDeclaredField(name);f.setAccessible(true);return f;
    }
    void replace(Class<?> type,String name,Object value) throws Exception {
        Field f=field(type,name);originals.put(f,f.get(null));f.set(null,value);
    }
    RebuildController.Session current() throws Exception {
        return (RebuildController.Session)field(RebuildController.class,"active").get(null);
    }
    @Before public void start() throws Exception {
        fixture.before();styles=0;failStyle=false;
        application=(CaptionRuntimePorts)field(CaptionRuntimePorts.class,"INSTANCE").get(null);
        replace(CaptionRuntimePorts.class,"context",fixture.c);
        replace(CaptionActions.class,"port",application);
        replace(CaptionActions.class,"services",application);
        replace(TranslationRuntime.class,"host",application);
        replace(TranslationOutput.class,"sink",new TranslationOutput.Sink() {
            @Override public void present(TranslationOutput.Frame frame) {
                if (guard == null) guard = frame.owner();
            }
        });
        replace(RebuildController.class,"video","abcdefghijk");
        replace(RebuildController.class,"active",null);
        replace(RebuildController.class,"publicationEpoch",0L);
        replace(RebuildController.class,"tickPosted",false);
        seedReadyScope();
    }
    void seedReadyScope() throws Exception {
        old=new RebuildController.Session(fixture.c,source,"abcdefghijk","fixture-running-scope",
                "zh-Hans",application.settings(fixture.c),false,true,
                CaptionLanguageContext.explicit("en","zh-Hans"));
        scopes.add(old);field(RebuildController.class,"active").set(null,old);
        job=new RebuildController.Job(old,0,true);
        guard = null;
        Method m = RebuildController.class.getDeclaredMethod("render", RebuildController.Session.class);
        m.setAccessible(true);
        m.invoke(null, old);
        assertNotNull(guard);
        assertTrue(old.config.ready());assertEquals(ConfigCredentialFailureTest.A,old.config.apiKey);
        assertTrue(RebuildController.current(old));assertTrue(job.tryBeginAttempt());assertTrue(guard.isValid());
    }
    @After public void finish() throws Exception {
        ExecutorService barrier=Executors.newSingleThreadExecutor();
        try {
            RebuildController.Session active=current();if(active!=null)scopes.add(active);
            RebuildController.stop();
            for(RebuildController.Session s:scopes) {
                s.cancel();barrier.submit(s::awaitRetirement).get(5,TimeUnit.SECONDS);
            }
            // Drain scheduled core/UI work while the test application and device substitutes live.
            ((android.os.Handler)field(RebuildController.class,"MAIN").get(null)).removeCallbacksAndMessages(null);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        } finally {
            barrier.shutdownNow();assertTrue(barrier.awaitTermination(3,TimeUnit.SECONDS));
            for(Map.Entry<Field,Object> e:originals.entrySet())e.getKey().set(null,e.getValue());
            fixture.after();
            failStyle=false;
        }
    }
    void finishRefresh() throws Exception {
        // Revocation is synchronous even when credential resolution is deliberately paused.
        assertFalse(RebuildController.current(old));
        assertFalse(guard.isValid());
        ((ExecutorService)field(RebuildController.class,"CACHE_IO").get(null))
                .submit(() -> {}).get(5,TimeUnit.SECONDS);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
    void assertNewUnreadyScope(String endpoint) throws Exception {
        finishRefresh();
        RebuildController.Session replacement=current();assertNotNull(replacement);scopes.add(replacement);
        assertNotSame(old,replacement);assertTrue(RebuildController.current(replacement));
        assertEquals(endpoint,replacement.config.baseUrl);assertFalse(replacement.config.ready());
        assertEquals("",replacement.config.apiKey);assertTrue(replacement.terminal);
        assertTrue(old.cancelled);assertFalse(old.publication.isOpen());assertNull(old.publication.reserve());
        assertFalse(RebuildController.current(old));assertFalse(job.tryBeginAttempt());
        assertTrue(job.isCancelled());assertFalse(guard.isValid());
        assertEquals("actual application CONFIGURATION dispatch also refreshes style once",1,styles);
        assertEquals(0,ConfigCredentialFailureTest.connections);
        System.out.println("M5G_R1_APPLICATION endpoint="+replacement.config.baseUrl+
                ";new_ready="+replacement.config.ready()+";terminal="+replacement.terminal+
                ";old_current="+RebuildController.current(old)+";old_attempt="+job.tryBeginAttempt()+
                ";old_render="+guard.isValid()+";style_commands="+styles);
    }
    @Test public void endpointDialogSaveRevokesPreviousApplicationScope() throws Exception {
        CaptionSettingsPreference endpoint = new CaptionSettingsPreference(fixture.c, null);
        endpoint.setKey("ai_caption_base_url");
        endpoint.setTitle("API address");
        Method click = CaptionSettingsPreference.class.getDeclaredMethod("onClick");
        click.setAccessible(true);
        click.invoke(endpoint);
        android.app.Dialog dialog = org.robolectric.shadows.ShadowDialog.getLatestDialog();
        DialogTestViews.find(dialog, android.widget.EditText.class).setText("https://app-direct.invalid/v1");
        dialog.findViewById(android.R.id.button1).performClick();
        assertNewUnreadyScope("https://app-direct.invalid/v1");
    }
    @Test public void corruptConfigurationRevokesActualOldScopeAndNeverAuthorizesNewRequests() throws Exception {
        android.content.SharedPreferences p=ApiProfiles.values(fixture.c);
        p.edit().putInt("model",7).apply();
        Map<String,Map<String,?>> before=fixture.c.snapshot();
        CaptionActions.refreshConfiguration(fixture.c);
        finishRefresh();
        RebuildController.Session replacement=current();
        assertNotSame(old,replacement);
        assertTrue(old.cancelled);assertFalse(old.publication.isOpen());
        assertFalse(job.tryBeginAttempt());assertFalse(guard.isValid());
        if(replacement!=null) {
            scopes.add(replacement);assertFalse(replacement.config.ready());
            assertEquals("",replacement.config.apiKey);
        }
        assertFalse(application.settings(fixture.c).ready());
        ExecutorService background=Executors.newSingleThreadExecutor();
        try {
            TranslationSettings snapshot=background.submit(()->application.settings(fixture.c)).get(5,TimeUnit.SECONDS);
            assertFalse(snapshot.ready());assertEquals("",snapshot.apiKey);
        } finally {
            background.shutdownNow();assertTrue(background.awaitTermination(3,TimeUnit.SECONDS));
        }
        assertEquals(before,fixture.c.snapshot());
        assertEquals(0,ConfigCredentialFailureTest.connections);
        p.edit().putString("model","fixture-model-a").apply();
        assertTrue(application.settings(fixture.c).ready());
        assertEquals(ConfigCredentialFailureTest.A,application.settings(fixture.c).apiKey);
    }
    @Test public void typedEnabledCanBeCorrectedByActualUserSwitchWithoutTouchingProfiles() throws Exception {
        RebuildController.stop();
        fixture.c.getSharedPreferences(ConfigCredentialFailureTest.GLOBAL,0).edit().putInt("enabled",7).apply();
        Map<String,Map<String,?>> before=fixture.c.snapshot();assertFalse(AiCaptionConfig.load(fixture.c).ready());
        CaptionSettingsSwitch toggle=new CaptionSettingsSwitch(fixture.c,null);
        toggle.setKey(CaptionSettingsSwitch.ENGINE);
        toggle.getOnPreferenceChangeListener().onPreferenceChange(toggle,true);
        assertTrue("an explicit user toggle repairs only enabled, after validating the other settings",AiCaptionConfig.enabled(fixture.c));
        assertTrue(AiCaptionConfig.load(fixture.c).ready());assertTrue(toggle.isChecked());
        assertEquals(before.get(ConfigCredentialFailureTest.SECRET),fixture.c.snapshot().get(ConfigCredentialFailureTest.SECRET));
        assertEquals(before.get(ConfigCredentialFailureTest.INDEX),fixture.c.snapshot().get(ConfigCredentialFailureTest.INDEX));
        assertEquals(ConfigCredentialFailureTest.A,SecureApiKey.load(fixture.c));
        assertEquals(0,ConfigCredentialFailureTest.connections);
    }
    @Test public void realActiveApplyCallbackFailureRevokesApplicationScopeAfterExplicitSelection() throws Exception {
        ApiProfiles.values(fixture.c,fixture.b).edit().putString("model","").apply();
        android.content.SharedPreferences index=fixture.c.getSharedPreferences(ConfigCredentialFailureTest.INDEX,0);
        IllegalStateException problem=new IllegalStateException("fixture active listener");
        android.content.SharedPreferences.OnSharedPreferenceChangeListener listener=(prefs,key)->{if("active".equals(key))throw problem;};
        index.registerOnSharedPreferenceChangeListener(listener);
        try {
            try{ApiProfiles.select(fixture.c,fixture.b);fail();}catch(IllegalStateException expected){assertSame(problem,expected);}
            assertEquals(fixture.b,ApiProfiles.active(fixture.c));
            finishRefresh();
            RebuildController.Session replacement=current();scopes.add(replacement);assertNotSame(old,replacement);
            assertEquals("https://beta.invalid/v1",replacement.config.baseUrl);
            assertEquals(ConfigCredentialFailureTest.B,replacement.config.apiKey);assertFalse(replacement.config.ready());
            assertTrue(old.cancelled);assertFalse(old.publication.isOpen());
            assertFalse(job.tryBeginAttempt());assertFalse(guard.isValid());assertEquals(1,styles);
        } finally {index.unregisterOnSharedPreferenceChangeListener(listener);}
    }
    @Test public void realClearKeyCallbackFailureRevokesApplicationScopeAndPreservesPrimaryFailure() throws Exception {
        android.content.SharedPreferences secret=fixture.secret();
        IllegalStateException problem=new IllegalStateException("fixture clear listener");
        android.content.SharedPreferences.OnSharedPreferenceChangeListener listener=(prefs,key)->{if(ConfigCredentialFailureTest.VALUE.equals(key))throw problem;};
        secret.registerOnSharedPreferenceChangeListener(listener);
        try {
            try{ApiProfiles.clearKey(fixture.c,"default");fail();}catch(IllegalStateException expected){assertSame(problem,expected);}
            assertNewUnreadyScope("https://alpha.invalid/v1");fixture.otherStillReadable();
        } finally {secret.unregisterOnSharedPreferenceChangeListener(listener);}
    }

}
