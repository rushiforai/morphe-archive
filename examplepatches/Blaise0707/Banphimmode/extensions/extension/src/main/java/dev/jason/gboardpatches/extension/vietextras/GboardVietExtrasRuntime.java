package dev.jason.gboardpatches.extension.vietextras;

import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

/** Entry points called from the patched Gboard code. None of them may throw. */
@SuppressWarnings("unused")
public final class GboardVietExtrasRuntime {
    private GboardVietExtrasRuntime() {
    }

    /** End of SoftKeyboardView.onFinishInflate(). */
    public static void onKeyboardViewInflated(Object view) {
        try {
            if (view instanceof View) {
                StickerAccessPoint.remember(((View) view).getContext());
                KeyboardHost.watch((View) view);
            }
        } catch (Throwable t) {
            Log.e(KeyboardHost.TAG, "onKeyboardViewInflated failed", t);
        }
    }

    /** Start of the keyboard service's onStartInputView(). */
    public static void onInputViewStarted(Object service, Object info, boolean restarting) {
        try {
            if (service instanceof InputMethodService) {
                StickerAccessPoint.remember((InputMethodService) service);
                KeyboardHost.inputStarted((InputMethodService) service, restarting);
            }
        } catch (Throwable t) {
            Log.e(KeyboardHost.TAG, "onInputViewStarted failed", t);
        }
    }

    /** Start of the keyboard service's onWindowHidden(). */
    public static void onWindowHidden(Object service) {
        try {
            KeyboardHost.windowHidden();
        } catch (Throwable t) {
            Log.e(KeyboardHost.TAG, "onWindowHidden failed", t);
        }
    }

    /** Result of the height calculation in SoftKeyboardView. */
    public static int limitKeyboardHeight(Object view, int height) {
        try {
            return view instanceof View ? PanelHeight.limit((View) view, height) : height;
        } catch (Throwable t) {
            Diagnostics.error("limitKeyboardHeight", t);
            return height;
        }
    }

    /** Start of SoftKeyboardView.dispatchTouchEvent(). Null means the event is consumed. */
    public static MotionEvent filterTouch(Object view, MotionEvent event) {
        try {
            if (view instanceof View && event != null) {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    KeyboardHost.watch((View) view);
                }
                if (!KeyboardHost.isUnlocked()) return event;
                if (EmojiBar.onTouch((View) view, event)) return null;
                MotionEvent left = SpaceBar.filter((View) view, event);
                return left == null || !KeyboardHost.has(((View) view).getContext(),
                        ExtrasSettings.FEATURE_SWIPE)
                        ? left : TelexSwipe.filter((View) view, left);
            }
        } catch (Throwable t) {
            Diagnostics.error("filterTouch", t);
            TelexSwipe.reset();
            SpaceBar.stop();
        }
        return event;
    }

    /**
     * Start of the method of the keyboard service that handles a key event. True if the event is
     * dealt with, so that Gboard ignores it.
     */
    public static boolean filterKey(Object service, Object event) {
        if (event == null || KeyEvents.isSending() || !(service instanceof InputMethodService)) {
            return false;
        }
        try {
            InputMethodService keyboard = (InputMethodService) service;
            return LanguageKey.onKey(keyboard, event) || SpaceBar.onKey(keyboard, event)
                    || KeyboardHost.has(keyboard, ExtrasSettings.FEATURE_SWIPE)
                    && TypingAssist.onKey(keyboard, event);
        } catch (Throwable t) {
            Diagnostics.error("filterKey", t);
            return false;
        }
    }

    /** Before a key gets its definition: the one to give it. */
    public static Object patchSoftKey(Object view, Object definition) {
        try {
            return LanguageKey.patch(view, definition);
        } catch (Throwable t) {
            Diagnostics.error("patchSoftKey", t);
            return definition;
        }
    }

    /** After a key got its definition. */
    public static void softKeyBound(Object view) {
        try {
            LanguageKey.bound(view);
        } catch (Throwable t) {
            Diagnostics.error("softKeyBound", t);
        }
    }

    /** Start of the toolbar's register method: the button to register in place of the given one. */
    public static Object replaceAccessPoint(Object controller, Object descriptor) {
        try {
            return StickerAccessPoint.replace(controller, descriptor);
        } catch (Throwable t) {
            Diagnostics.error("replaceAccessPoint", t);
            return descriptor;
        }
    }

    /** Where Gboard has decided if a swipe begins now. */
    public static boolean startSwipe(boolean stock) {
        try {
            return TelexSwipe.start(stock);
        } catch (Throwable t) {
            Log.e(KeyboardHost.TAG, "startSwipe failed", t);
            return stock;
        }
    }

    /** Before a swipe goes to Gboard's decoder. True skips Gboard's decoder. */
    public static boolean blockSwipeDispatch() {
        try {
            return TelexSwipe.blockDispatch();
        } catch (Throwable t) {
            Log.e(KeyboardHost.TAG, "blockSwipeDispatch failed", t);
            return false;
        }
    }

    /** Start of the keyboard service's onUpdateSelection(). */
    public static void onSelectionUpdated(
            Object service, int oldStart, int oldEnd, int newStart, int newEnd) {
        try {
            if (service instanceof InputMethodService) {
                TextShortcuts.onSelectionUpdated(
                        (InputMethodService) service, oldEnd, newStart, newEnd);
                TypingHints.onSelectionUpdated((InputMethodService) service, newStart, newEnd);
            }
        } catch (Throwable t) {
            Log.e(KeyboardHost.TAG, "onSelectionUpdated failed", t);
        }
    }
}
