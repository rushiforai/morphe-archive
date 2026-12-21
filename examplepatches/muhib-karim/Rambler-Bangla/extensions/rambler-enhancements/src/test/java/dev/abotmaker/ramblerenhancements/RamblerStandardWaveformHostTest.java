package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;
import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;

import android.app.Application;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewStub;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class RamblerStandardWaveformHostTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        RamblerTestFixtures.resetAllRuntimes(app);
        RamblerStandardWaveformHost.resetForTesting();
        RamblerWaveformRuntime.clearForTesting();
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
    }

    @After public void tearDown() {
        RamblerStandardWaveformHost.resetForTesting();
        RamblerWaveformRuntime.clearForTesting();
        RamblerTestFixtures.resetAllRuntimes(app);
    }

    private FakeImeService createHeaderIme(Drawable initialHeaderBg) {
        final int headerId = 0x7f0b7401;
        final String pkg = app.getPackageName();
        Resources baseRes = app.getResources();
        Resources fakeRes = new Resources(baseRes.getAssets(), baseRes.getDisplayMetrics(), baseRes.getConfiguration()) {
            @Override public int getIdentifier(String name, String defType, String defPackage) {
                if ("id".equals(defType) && pkg.equals(defPackage) && "keyboard_header_view_holder".equals(name)) {
                    return headerId;
                }
                return super.getIdentifier(name, defType, defPackage);
            }
        };
        FrameLayout decor = new FrameLayout(app) { @Override public Resources getResources() { return fakeRes; } };
        FrameLayout header = new FrameLayout(app);
        header.setId(headerId);
        header.setVisibility(View.VISIBLE);
        if (initialHeaderBg != null) header.setBackground(initialHeaderBg);
        decor.addView(header, new FrameLayout.LayoutParams(1080, 120, Gravity.TOP));
        layoutView(decor, 1080, 1920);
        FakeImeService svc = Robolectric.buildService(FakeImeService.class).create().get();
        svc.dialog = new android.app.Dialog(app) {
            @Override public Window getWindow() { return new ForwardingWindow(app, super.getWindow(), decor); }
        };
        svc.editorInfo = textEditor(null);
        return svc;
    }

    @Test public void standardVoiceStartFeedsLevelDrawsWaveformAndRestoresOriginalBackground() {
        ColorDrawable origBg = new ColorDrawable(Color.BLACK);
        FakeImeService svc = createHeaderIme(origBg);
        RamblerStandardWaveformHost.onInputViewStarted(svc);
        RamblerStandardWaveformHost.onStandardVoiceStart(app);
        idle();

        assertTrue("Standard voice waveform should attach to header", RamblerStandardWaveformHost.isAttachedForTesting());
        Drawable d = RamblerStandardWaveformHost.installedDrawableForTesting();
        assertTrue(d instanceof RamblerLegacyWaveformDrawable);

        View header = svc.getWindow().getWindow().getDecorView().findViewById(0x7f0b7401);
        assertTrue(header.getBackground() instanceof LayerDrawable);

        RamblerStandardWaveformHost.onStandardSpeechLevel(42);
        RamblerStandardWaveformHost.onStandardSpeechLevel(-1); // normalized to 100
        idle();

        d.setBounds(0, 0, 1080, 120);
        RamblerTestFixtures.RecordingCanvas rec = new RamblerTestFixtures.RecordingCanvas();
        d.draw(rec);
        assertTrue("Standard waveform drawable should emit draw ops", rec.drawOps > 0);

        RamblerStandardWaveformHost.onStandardVoiceStop();
        idle();
        assertFalse(RamblerStandardWaveformHost.isAttachedForTesting());
        assertSame("Original header background must be restored", origBg, header.getBackground());
    }

    @Test public void standardVoiceInputViewFinishedDetachesAndRestoresHeader() {
        ColorDrawable origBg = new ColorDrawable(Color.DKGRAY);
        FakeImeService svc = createHeaderIme(origBg);
        RamblerStandardWaveformHost.onInputViewStarted(svc);
        RamblerStandardWaveformHost.onStandardVoiceStart(app);
        idle();
        assertTrue(RamblerStandardWaveformHost.isAttachedForTesting());

        RamblerStandardWaveformHost.onInputViewFinished();
        idle();
        assertFalse(RamblerStandardWaveformHost.isAttachedForTesting());
        View header = svc.getWindow().getWindow().getDecorView().findViewById(0x7f0b7401);
        assertSame(origBg, header.getBackground());
    }

    @Test public void standardVoiceSkipsHeaderAttachInFloatingModeAndAnimatesOrb() {
        FakeImeService svc = createHeaderIme(new ColorDrawable(Color.BLACK));
        RamblerVoiceOrbRuntime.onInputViewStarted(svc, svc.editorInfo);
        RamblerVoiceOrbRuntime.enterFloatingMode(app);
        idle();

        RamblerStandardWaveformHost.onInputViewStarted(svc);
        RamblerStandardWaveformHost.onStandardVoiceStart(app);
        idle();
        assertFalse("Header waveform must not attach while Floating Orb is active",
                RamblerStandardWaveformHost.isAttachedForTesting());
        RamblerStandardWaveformHost.onStandardSpeechLevel(65);
        RamblerStandardWaveformHost.onStandardVoiceStop();
        idle();
    }

    private static class FakeScaledKeyboardViewInner extends FrameLayout {
        FakeScaledKeyboardViewInner(android.content.Context ctx) { super(ctx); }
    }

    @Test public void standardVoiceSuppressesSpeakNowNoticeAndMiddleIconsWhilePreservingEdgeButtonsAndRestoringOnStop() {
        final int headerId = 0x7f0b7401, leftId = 0x7f0b7402, rightId = 0x7f0b7403;
        final String pkg = app.getPackageName();
        Resources baseRes = app.getResources();
        Resources fakeRes = new Resources(baseRes.getAssets(), baseRes.getDisplayMetrics(), baseRes.getConfiguration()) {
            @Override public int getIdentifier(String name, String defType, String defPackage) {
                if ("id".equals(defType) && pkg.equals(defPackage)) {
                    if ("keyboard_header_view_holder".equals(name)) return headerId;
                    if ("key_pos_header_access_points_menu".equals(name)) return leftId;
                    if ("key_pos_header_power_key".equals(name)) return rightId;
                }
                return super.getIdentifier(name, defType, defPackage);
            }
        };
        FrameLayout decor = new FrameLayout(app) { @Override public Resources getResources() { return fakeRes; } };
        FrameLayout header = new FrameLayout(app);
        header.setId(headerId);
        header.setVisibility(View.VISIBLE);
        FakeScaledKeyboardViewInner inner = new FakeScaledKeyboardViewInner(app);
        ColorDrawable origInnerBg = new ColorDrawable(Color.BLACK);
        inner.setBackground(origInnerBg);
        ImageView leftBtn = new ImageView(app); leftBtn.setId(leftId); leftBtn.setVisibility(View.VISIBLE); leftBtn.setAlpha(1f);
        ImageView rightMic = new ImageView(app); rightMic.setId(rightId); rightMic.setVisibility(View.VISIBLE); rightMic.setAlpha(1f);
        ImageView middleIcon = new ImageView(app); middleIcon.setVisibility(View.VISIBLE); middleIcon.setAlpha(1f);
        View goneChild = new View(app); goneChild.setVisibility(View.GONE); goneChild.setAlpha(1f);
        ViewStub stubChild = new ViewStub(app); stubChild.setVisibility(View.GONE);
        TextView speakNow = new TextView(app); speakNow.setText("Speak now"); speakNow.setVisibility(View.VISIBLE); speakNow.setAlpha(1f);
        inner.addView(leftBtn, new FrameLayout.LayoutParams(96, 120, Gravity.START));
        inner.addView(middleIcon, new FrameLayout.LayoutParams(96, 120, Gravity.CENTER_HORIZONTAL));
        inner.addView(goneChild, new FrameLayout.LayoutParams(48, 48, Gravity.CENTER_HORIZONTAL));
        inner.addView(stubChild, new FrameLayout.LayoutParams(48, 48, Gravity.CENTER_HORIZONTAL));
        inner.addView(rightMic, new FrameLayout.LayoutParams(96, 120, Gravity.END));
        header.addView(inner, new FrameLayout.LayoutParams(1080, 120, Gravity.TOP));
        header.addView(speakNow, new FrameLayout.LayoutParams(400, 80, Gravity.CENTER));
        decor.addView(header, new FrameLayout.LayoutParams(1080, 120, Gravity.TOP));
        layoutView(decor, 1080, 1920);

        FakeImeService svc = Robolectric.buildService(FakeImeService.class).create().get();
        svc.dialog = new android.app.Dialog(app) {
            @Override public Window getWindow() { return new ForwardingWindow(app, super.getWindow(), decor); }
        };
        svc.editorInfo = textEditor(null);

        RamblerStandardWaveformHost.onInputViewStarted(svc);
        RamblerStandardWaveformHost.onStandardVoiceStart(app);
        idle();

        assertEquals(View.VISIBLE, leftBtn.getVisibility());
        assertEquals(1f, leftBtn.getAlpha(), 0.001f);
        assertEquals(View.VISIBLE, rightMic.getVisibility());
        assertEquals(1f, rightMic.getAlpha(), 0.001f);
        assertEquals(View.INVISIBLE, middleIcon.getVisibility());
        assertEquals(0f, middleIcon.getAlpha(), 0.001f);
        assertEquals("GONE sibling must stay GONE", View.GONE, goneChild.getVisibility());
        assertEquals("Uninflated ViewStub must stay GONE", View.GONE, stubChild.getVisibility());
        assertSame("Uninflated ViewStub must not be prematurely inflated", inner, stubChild.getParent());
        assertEquals(View.INVISIBLE, speakNow.getVisibility());
        assertEquals(0f, speakNow.getAlpha(), 0.001f);
        assertTrue(inner.getBackground() instanceof LayerDrawable);

        // Simulate Gboard re-showing "Speak now" and adding "Listening..." mid-session.
        speakNow.setVisibility(View.VISIBLE);
        speakNow.setAlpha(1f);
        TextView listening = new TextView(app);
        listening.setText("Listening...");
        listening.setVisibility(View.VISIBLE);
        listening.setAlpha(1f);
        header.addView(listening, new FrameLayout.LayoutParams(400, 80, Gravity.CENTER));

        RamblerStandardWaveformHost.onStandardSpeechLevel(55);
        idle();
        assertEquals(View.INVISIBLE, speakNow.getVisibility());
        assertEquals(0f, speakNow.getAlpha(), 0.001f);
        assertEquals(View.INVISIBLE, listening.getVisibility());
        assertEquals(0f, listening.getAlpha(), 0.001f);
        assertEquals(View.VISIBLE, leftBtn.getVisibility());
        assertEquals(View.VISIBLE, rightMic.getVisibility());

        // Simulate pre-draw suppression as well when Gboard flips visibility right before drawing.
        speakNow.setVisibility(View.VISIBLE);
        speakNow.setAlpha(1f);
        inner.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.INVISIBLE, speakNow.getVisibility());
        assertEquals(0f, speakNow.getAlpha(), 0.001f);

        // Simulate Gboard marking "Speak now" GONE on teardown before our stop hook fires.
        speakNow.setVisibility(View.GONE);
        RamblerStandardWaveformHost.onStandardVoiceStop();
        idle();

        assertEquals(View.VISIBLE, middleIcon.getVisibility());
        assertEquals(1f, middleIcon.getAlpha(), 0.001f);
        assertEquals("Teardown GONE must not flash back to VISIBLE", View.GONE, speakNow.getVisibility());
        assertEquals(1f, speakNow.getAlpha(), 0.001f);
        assertEquals(View.VISIBLE, listening.getVisibility());
        assertEquals(1f, listening.getAlpha(), 0.001f);
        assertEquals(View.GONE, goneChild.getVisibility());
        assertEquals(View.GONE, stubChild.getVisibility());
        assertSame(inner, stubChild.getParent());
        assertSame(origInnerBg, inner.getBackground());
    }
}
