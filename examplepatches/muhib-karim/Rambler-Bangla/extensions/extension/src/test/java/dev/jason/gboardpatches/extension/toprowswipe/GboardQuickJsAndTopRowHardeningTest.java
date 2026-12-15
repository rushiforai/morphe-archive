package dev.jason.gboardpatches.extension.toprowswipe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.inputmethodservice.InputMethodService;
import android.os.PersistableBundle;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime;
import dev.jason.gboardpatches.extension.quickjs.QuickJsNgBridge;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public final class GboardQuickJsAndTopRowHardeningTest {

    @After
    public void tearDown() {
        GboardScriptUndoStack.resetForTests();
        GboardScriptChoiceDialog.setPresenterForTests(null);
        GboardScriptChoiceDialog.dismissActiveAndCancel();
        GboardQuickJsFeature.resetRuntimeStateForTests();
        GboardManualIncognitoRuntime.onInputStarting(null, null);
    }

    @Test
    public void sensitiveAndIncognitoEditorsAreDetectedAcrossAllKinds() {
        EditorInfo normal = new EditorInfo();
        normal.inputType = InputType.TYPE_CLASS_TEXT;
        normal.hintText = "Write a message";
        assertFalse(GboardQuickJsFeature.isSensitiveOrIncognitoEditor(normal));

        EditorInfo textPassword = new EditorInfo();
        textPassword.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        assertTrue(GboardQuickJsFeature.isSensitiveOrIncognitoEditor(textPassword));

        EditorInfo visiblePassword = new EditorInfo();
        visiblePassword.inputType = InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
        assertTrue(GboardQuickJsFeature.isSensitiveOrIncognitoEditor(visiblePassword));

        EditorInfo webPassword = new EditorInfo();
        webPassword.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        assertTrue(GboardQuickJsFeature.isSensitiveOrIncognitoEditor(webPassword));

        EditorInfo numberPin = new EditorInfo();
        numberPin.inputType = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        assertTrue(GboardQuickJsFeature.isSensitiveOrIncognitoEditor(numberPin));

        EditorInfo noLearning = new EditorInfo();
        noLearning.inputType = InputType.TYPE_CLASS_TEXT;
        noLearning.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        assertTrue(GboardQuickJsFeature.isSensitiveOrIncognitoEditor(noLearning));

        EditorInfo otpHint = new EditorInfo();
        otpHint.inputType = InputType.TYPE_CLASS_NUMBER;
        otpHint.hintText = "Enter SMS OTP";
        assertTrue(GboardQuickJsFeature.isSensitiveOrIncognitoEditor(otpHint));
    }

    @Test
    public void sensitiveEditorBlocksHostTextReadsStoragePersistenceAndUndoSnapshots() {
        Context app = RuntimeEnvironment.getApplication();
        EditText editText = new EditText(app);
        editText.setText("super-secret-password");
        editText.setSelection(editText.length());
        InputConnection ic = new BaseInputConnection(editText, true);

        EditorInfo passwordEditor = new EditorInfo();
        passwordEditor.packageName = "com.example.bank";
        passwordEditor.fieldId = 42;
        passwordEditor.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;

        InputMethodService fakeIme = new InputMethodService() {
            @Override
            public InputConnection getCurrentInputConnection() {
                return ic;
            }

            @Override
            public EditorInfo getCurrentInputEditorInfo() {
                return passwordEditor;
            }
        };

        GboardQuickJsFeature.ImeHostEnvironment env = new GboardQuickJsFeature.ImeHostEnvironment(
                fakeIme, ic, 1_000L, 1_000L, GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES,
                new Object(), true);

        assertEquals("", env.getTextBeforeCursor(100));
        assertEquals("", env.getTextAfterCursor(100));
        assertEquals("", env.getAllText());
        assertFalse(env.replaceAllText("x"));

        env.storageSet("leaked", "super-secret-password");
        assertNull(env.storageGet("leaked"));

        GboardScriptUndoStack.recordFullReplace(passwordEditor, "super-secret-password", "x");
        assertFalse(GboardScriptUndoStack.canUndo(ic, passwordEditor));
    }

    @Test
    public void sensitiveClipIsHiddenFromHostClipboardApis() {
        Context app = RuntimeEnvironment.getApplication();
        ClipboardManager cm = app.getSystemService(ClipboardManager.class);
        assertNotNull(cm);

        ClipData sensitive = ClipData.newPlainText("pw", "my-secret");
        PersistableBundle extras = new PersistableBundle();
        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
        sensitive.getDescription().setExtras(extras);
        cm.setPrimaryClip(sensitive);

        assertTrue(GboardQuickJsFeature.isSensitiveClip(sensitive));

        InputMethodService fakeIme = new InputMethodService() {
            {
                attachBaseContext(app);
            }

            @Override
            public Context getApplicationContext() {
                return app;
            }

            @Override
            public Object getSystemService(String name) {
                return app.getSystemService(name);
            }
        };
        GboardQuickJsFeature.ImeHostEnvironment env = new GboardQuickJsFeature.ImeHostEnvironment(
                fakeIme, null, 1_000L, 1_000L, GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES,
                new Object(), false);
        assertEquals("", env.getClipboard());
    }

    @Test
    public void choiceDialogDismissIfOwnerOnlyCancelsMatchingToken() throws Exception {
        Object tokenA = new Object();
        Object tokenB = new Object();

        Field activeSessionField = GboardScriptChoiceDialog.class.getDeclaredField("activeSession");
        activeSessionField.setAccessible(true);
        Class<?> sessionClass = activeSessionField.getType();
        java.lang.reflect.Constructor<?> ctor = sessionClass.getDeclaredConstructor(Object.class);
        ctor.setAccessible(true);
        Object sessionA = ctor.newInstance(tokenA);
        activeSessionField.set(null, sessionA);

        assertFalse(GboardScriptChoiceDialog.dismissIfOwner(tokenB));
        assertNotNull(activeSessionField.get(null));

        assertTrue(GboardScriptChoiceDialog.dismissIfOwner(tokenA));
        assertNull(activeSessionField.get(null));
    }

    @Test
    public void writeSlotPreservesToolbarPinIconAndLabel() {
        Context app = RuntimeEnvironment.getApplication();
        android.content.SharedPreferences prefs =
                app.getSharedPreferences("test_write_slot_toolbar", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
        GboardTopRowSwipeSettings.ensureDefaults(prefs);

        GboardTopRowSwipeSettings.SlotText updated = new GboardTopRowSwipeSettings.SlotText(
                "slot_01",
                GboardTopRowSwipeSettings.DEFAULT_GROUP_ID,
                "Translate",
                "Translate",
                true,
                "return input;",
                2_000,
                true,
                true,
                GboardSnippetToolbarIcons.ICON_CODE,
                "TR");
        GboardTopRowSwipeSettings.writeSlot(prefs, 0, updated);

        List<GboardTopRowSwipeSettings.SlotText> actions =
                GboardTopRowSwipeSettings.readActions(prefs);
        GboardTopRowSwipeSettings.SlotText persisted = actions.get(0);
        assertTrue(persisted.showInToolbar);
        assertEquals(GboardSnippetToolbarIcons.ICON_CODE, persisted.toolbarIcon);
        assertEquals("TR", persisted.toolbarLabel);
    }

    @Test
    public void cleanupTopRowTransitionDetachesDrawablesAndDefersBitmapRecycle() throws Exception {
        Context app = RuntimeEnvironment.getApplication();
        List<Runnable> posted = new ArrayList<>();
        FrameLayout host = new FrameLayout(app) {
            @Override
            public boolean post(Runnable action) {
                posted.add(action);
                return true;
            }
        };
        FrameLayout overlay = new FrameLayout(app);
        Bitmap before = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);
        Bitmap after = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);
        ImageView oldImage = new ImageView(app);
        ImageView newImage = new ImageView(app);
        oldImage.setImageBitmap(before);
        newImage.setImageBitmap(after);
        overlay.addView(oldImage);
        overlay.addView(newImage);
        host.addView(overlay);

        View topKey = new View(app);
        topKey.setAlpha(0f);

        AtomicBoolean cleaned = new AtomicBoolean(false);
        GboardTopRowSwipeRuntime.cleanupTopRowTransition(
                Collections.singletonList(new WeakReference<>(topKey)),
                new WeakReference<>(host),
                new WeakReference<>(overlay),
                new WeakReference<>(oldImage),
                new WeakReference<>(newImage),
                before,
                after,
                cleaned);

        assertEquals(1f, topKey.getAlpha(), 0.001f);
        assertNull(oldImage.getDrawable());
        assertNull(newImage.getDrawable());
        assertEquals(0, host.getChildCount());
        // Bitmaps should NOT be recycled synchronously while host.post(...) is pending.
        assertFalse(before.isRecycled());
        assertFalse(after.isRecycled());
        assertEquals(1, posted.size());

        posted.get(0).run();
        ShadowLooper.runUiThreadTasks();
        assertTrue(before.isRecycled());
        assertTrue(after.isRecycled());

        // TouchSwipeSession must hold anchorSoftKeyView via WeakReference to avoid WeakHashMap key leaks.
        Field anchorField = GboardTopRowSwipeRuntime.TouchSwipeSession.class
                .getDeclaredField("anchorSoftKeyView");
        assertEquals(WeakReference.class, anchorField.getType());
    }

    @Test
    public void evaluateScriptTimeoutCancelsActiveIoAndBlocksLateHttpHop() throws Exception {
        CountDownLatch workerStarted = new CountDownLatch(1);
        CountDownLatch workerFinished = new CountDownLatch(1);
        AtomicReference<Throwable> lateHttpError = new AtomicReference<>();
        AtomicInteger lateAccepts = new AtomicInteger(0);

        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread serverThread = new Thread(() -> {
                while (!server.isClosed()) {
                    try (Socket client = server.accept()) {
                        lateAccepts.incrementAndGet();
                    } catch (IOException ignored) {
                    }
                }
            });
            serverThread.setDaemon(true);
            serverThread.start();

            GboardQuickJsFeature.ScriptRuntime runtime = script -> {
                workerStarted.countDown();
                try {
                    Thread.sleep(10_000L);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
                try {
                    return QuickJsNgBridge.httpGetForScript(
                            "http://127.0.0.1:" + port + "/late", 5_000L);
                } catch (Throwable failure) {
                    lateHttpError.set(failure);
                    return null;
                } finally {
                    workerFinished.countDown();
                }
            };

            GboardQuickJsFeature.EvaluationResult timedOut =
                    GboardQuickJsFeature.evaluateScript(runtime, "return 1;", "", 50L, "");
            assertTrue(workerStarted.await(3, TimeUnit.SECONDS));
            assertTrue("Evaluation must report timeout", timedOut.timedOut);
            assertTrue("Worker should exit quickly after timeout cancels scope",
                    workerFinished.await(3, TimeUnit.SECONDS));
            assertTrue("Late HTTP hop after timeout must throw IOException",
                    lateHttpError.get() instanceof IOException);
            assertTrue(lateHttpError.get().getMessage().contains("cancelled"));
            assertEquals("Late HTTP hop must not connect to server", 0, lateAccepts.get());

            // Subsequent evaluation on the reused executor must still succeed cleanly.
            GboardQuickJsFeature.EvaluationResult next =
                    GboardQuickJsFeature.evaluateScript(script -> "ok", "return 'ok';", "", 500L, "");
            assertTrue(next.success);
            assertEquals("ok", next.committedText);
        }
    }
}
