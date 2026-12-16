package app.template.extension.applanguage;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.IBinder;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.util.Map;

import app.template.extension.micunblock.MicUnblockRuntime;

/**
 * Called from the hook the "Per-app keyboard language" patch adds to Gboard's onStartInputView.
 * When the keyboard opens in an app that has a language chosen, Gboard switches to it. When it then
 * opens in an app with no choice ("Default"), the language it had before is put back, but only if
 * it is still the one this class switched to (a language you picked by hand is never overridden).
 * Never throws into Gboard.
 */
public final class AppLanguageRuntime {
    /** The language this class switched to, and the language the keyboard had before that. */
    private static String forcedTag;
    private static String previousTag;

    private AppLanguageRuntime() {
    }

    public static void onInputViewStarted(Object receiver, EditorInfo info, boolean restarting) {
        try {
            // Only when the keyboard is newly shown, so a language picked by hand while the same
            // field stays focused is not switched back.
            if (restarting || info == null || info.packageName == null
                    || !(receiver instanceof InputMethodService)) {
                return;
            }
            InputMethodService ime = (InputMethodService) receiver;
            InputMethodManager imm =
                    (InputMethodManager) ime.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm == null) {
                return;
            }
            Map<String, String> chosen = AppLanguageStore.read(ime);
            String wanted = chosen.get(info.packageName);
            String current = KeyboardLanguages.tagOf(imm.getCurrentInputMethodSubtype());

            if (wanted == null) {
                if (forcedTag != null) {
                    boolean switchingBack = previousTag != null
                            && KeyboardLanguages.sameLanguage(current, forcedTag);
                    // Logged into the mic patch log (when it runs): a subtype switch reloads
                    // the input view, so it is a suspect when the keyboard drops mid-dictation.
                    MicUnblockRuntime.note("app-language: pkg=" + info.packageName
                            + " is Default, forced=" + forcedTag + ", current=" + current
                            + ", switchingBack=" + switchingBack);
                    if (switchingBack) {
                        switchTo(ime, imm, previousTag);
                    }
                    forcedTag = null;
                    previousTag = null;
                }
                return;
            }

            if (KeyboardLanguages.sameLanguage(current, wanted)) {
                return;
            }
            String before = forcedTag != null && previousTag != null ? previousTag : current;
            MicUnblockRuntime.note("app-language: pkg=" + info.packageName
                    + ", switching " + current + " -> " + wanted);
            if (switchTo(ime, imm, wanted)) {
                previousTag = before;
                forcedTag = wanted;
            }
        } catch (Throwable ignored) {
            // Never break typing.
        }
    }

    private static boolean switchTo(InputMethodService ime, InputMethodManager imm, String tag) {
        InputMethodSubtype target = KeyboardLanguages.find(ime, tag);
        InputMethodInfo self = KeyboardLanguages.findSelf(ime);
        if (target == null || self == null) {
            return false;
        }
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                ime.switchInputMethod(self.getId(), target);
                return true;
            }
        } catch (Throwable ignored) {
            // Try the older call below.
        }
        try {
            IBinder token = ime.getWindow().getWindow().getAttributes().token;
            imm.setInputMethodAndSubtype(token, self.getId(), target);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
