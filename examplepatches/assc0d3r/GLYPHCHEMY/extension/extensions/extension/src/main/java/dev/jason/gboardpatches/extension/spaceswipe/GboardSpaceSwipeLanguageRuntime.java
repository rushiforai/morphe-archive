package dev.jason.gboardpatches.extension.spaceswipe;

import android.content.ComponentName;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.util.Log;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.lang.reflect.Array;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.shiftdelete.GboardShiftDeleteEventBinding;

/**
 * Input-event entry. Gboard's space bar swipe arrives as SCRUB_MOVE_START, SCRUB_MOVE events
 * carrying the signed step count, then SCRUB_MOVE_FINISH (or _CANCEL). With the switch on and
 * two or more languages, the whole swipe is consumed and its end switches to the next language
 * (swipe right) or the previous one (swipe left) through Android's input method subtypes, the
 * same way Per-App Language does. Never throws; a reflection failure turns it off.
 */
public final class GboardSpaceSwipeLanguageRuntime {
    private static final String TAG = "GboardSpaceSwipe";
    public static final String PREF_ENABLED = "pref_space_swipe_language_enabled";
    static final int SCRUB_MOVE_START = -10053;
    static final int SCRUB_MOVE = -10054;
    static final int SCRUB_MOVE_FINISH = -10055;
    static final int SCRUB_MOVE_CANCEL = -10061;
    /** Steps a swipe must travel, so a slightly moving tap does not change the language. */
    static final int MIN_STEPS = 2;

    private static volatile GboardShiftDeleteEventBinding binding;
    private static volatile Throwable failure;
    /** True from a swipe start this runtime took over until that swipe ends. */
    private static boolean swiping;
    // Read when a swipe is taken over, used when it ends.
    private static InputMethodInfo self;
    private static List<InputMethodSubtype> languages = List.of();

    private GboardSpaceSwipeLanguageRuntime() { }

    public static boolean enabled(SharedPreferences preferences) {
        return preferences != null && preferences.getBoolean(PREF_ENABLED, false);
    }

    /** Returns true when the event was handled here and Gboard must not process it. */
    public static boolean onInput(Object service, Object event) {
        if (event == null || failure != null || !(service instanceof InputMethodService ime)) {
            return false;
        }
        try {
            Object entry = singleEntry(event);
            return entry != null && handle(binding.code.getInt(entry), binding.payload.get(entry),
                    () -> takeOver(ime), direction -> switchLanguage(ime, direction));
        } catch (Throwable error) {
            failure = error;
            swiping = false;
            Log.w(TAG, "Space swipe language switch unavailable", error);
            return false;
        }
    }

    /**
     * The swipe state machine: true for every event of a swipe that {@code takeOver} accepted
     * at its start. A long enough finished swipe calls {@code switchTo} with +1 or -1.
     */
    static boolean handle(int code, Object payload, BooleanSupplier takeOver,
            IntConsumer switchTo) {
        if (code == SCRUB_MOVE_START) {
            swiping = takeOver.getAsBoolean();
            return swiping;
        }
        if (!swiping || code != SCRUB_MOVE && code != SCRUB_MOVE_FINISH
                && code != SCRUB_MOVE_CANCEL) {
            return false;
        }
        if (code != SCRUB_MOVE) {
            swiping = false;
            int direction = direction(payload);
            if (code == SCRUB_MOVE_FINISH && direction != 0) switchTo.accept(direction);
        }
        return true;
    }

    /** +1 for a swipe right, -1 for left, 0 when it is too short or carries no steps. */
    static int direction(Object steps) {
        if (!(steps instanceof Integer value) || Math.abs(value) < MIN_STEPS) return 0;
        return value > 0 ? 1 : -1;
    }

    /** The index of the language after (or before) {@code current}, wrapping around. */
    static int next(int current, int size, int direction) {
        return Math.floorMod(current + direction, size);
    }

    private static Object singleEntry(Object event) throws ReflectiveOperationException {
        GboardShiftDeleteEventBinding events = binding;
        if (events == null || events.eventType() != event.getClass()) {
            events = GboardShiftDeleteEventBinding.resolve(event.getClass());
            binding = events;
        }
        Object entries = events.entries.get(event);
        return entries == null || Array.getLength(entries) != 1 ? null : Array.get(entries, 0);
    }

    /** Takes a swipe over when the switch is on and there is another language to go to. */
    private static boolean takeOver(InputMethodService ime) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P
                || !enabled(GboardPatchesSettings.preferencesOrNull(ime))) {
            return false;
        }
        InputMethodManager manager = ime.getSystemService(InputMethodManager.class);
        self = manager == null ? null : self(ime, manager);
        languages = self == null ? List.of() : manager.getEnabledInputMethodSubtypeList(self, true);
        return languages.size() > 1;
    }

    /** The InputMethodInfo of the IME that is already running, or null when it cannot be matched. */
    private static InputMethodInfo self(InputMethodService ime, InputMethodManager manager) {
        ComponentName running = new ComponentName(ime.getPackageName(), ime.getClass().getName());
        for (InputMethodInfo info : manager.getInputMethodList()) {
            if (running.equals(new ComponentName(info.getPackageName(), info.getServiceName()))) {
                return info;
            }
        }
        return null;
    }

    private static void switchLanguage(InputMethodService ime, int direction) {
        // Switching to a subtype needs Android 9 (also checked in takeOver; lint needs it here).
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return;
        InputMethodManager manager = ime.getSystemService(InputMethodManager.class);
        if (manager == null || self == null || languages.size() < 2) return;
        int current = languages.indexOf(manager.getCurrentInputMethodSubtype());
        // An unknown current language counts as the first one.
        int target = next(Math.max(current, 0), languages.size(), current < 0 ? 0 : direction);
        ime.switchInputMethod(self.getId(), languages.get(target));
    }
}
