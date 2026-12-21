package app.morphe.extension.chmate;

import android.text.method.MovementMethod;
import android.text.Selection;
import android.text.Spannable;
import android.view.MotionEvent;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.text.BreakIterator;
import java.util.WeakHashMap;

/** Opt-in framework selection on response bodies, never headers or editing fields. */
public final class DirectBodySelection {
    private static final WeakHashMap<TextView, State> STATES = new WeakHashMap<>();
    private static final java.util.regex.Pattern ANCHOR = java.util.regex.Pattern.compile(
            "(?:>>|＞＞|≫)[0-9０-９]+(?:[-－,，][0-9０-９]+)*");
    private DirectBodySelection() {}

    /** Preserve native listeners, but let TextView's own selection handle an opt-in long press. */
    public static View.OnLongClickListener longClickListener(Object object, View.OnLongClickListener nativeListener) {
        if (nativeListener == null || !isBody(object)) return nativeListener;
        // Rebinding can hand our current listener back through the native setter.
        // Do not grow a chain of wrappers on every response bind.
        return nativeListener instanceof SelectionLongClick ? nativeListener : new SelectionLongClick(nativeListener);
    }

    private static final class SelectionLongClick implements View.OnLongClickListener {
        private final View.OnLongClickListener nativeListener;
        private boolean running;
        SelectionLongClick(View.OnLongClickListener listener){nativeListener=listener;}
        public boolean onLongClick(View view){
            if(running)return true;
            running=true;
            try{return selectionContext(view)?false:nativeListener.onLongClick(view);}
            finally{running=false;}
        }
    }

    /** Anchor gestures retain ChMate's own long-press context dispatch. */
    public static boolean selectionContext(Object object) {
        if(ResponseMultiSelection.nativeToolsRequested())return false;
        if (!prepare(object)) return false;
        State state = STATES.get((TextView)object);
        if (state == null || state.nativeAnchor) return false;
        CardTextSelection.beginDirect((TextView) object);
        return true;
    }

    private static final class State {
        final boolean selectable, focusable, touchFocusable, clickable, longClickable;
        final MovementMethod movement;
        final ActionMode.Callback selectionCallback;
        final Method nativeDispatch;
        MotionEvent down;
        boolean moved, selectedAtDown, nativeAnchor, preparing, dispatching, nativeFallback;
        WeakReference<ActionMode> fallbackMode;
        WeakReference<Spannable> fallbackText;
        int rangeAnchor = -1;
        State(TextView view) throws ReflectiveOperationException {
            selectable = view.isTextSelectable();
            focusable = view.isFocusable();
            touchFocusable = view.isFocusableInTouchMode();
            clickable = view.isClickable();
            longClickable = view.isLongClickable();
            movement = view.getMovementMethod();
            selectionCallback = view.getCustomSelectionActionModeCallback();
            nativeDispatch = view.getClass().getMethod("haiagaruDirectSelectionNativeDispatch", MotionEvent.class);
        }
        void cancel() { if (down != null) { down.recycle(); down = null; } }
    }

    static boolean isBody(Object view) {
        if (!(view instanceof TextView)) return false;
        String name = view.getClass().getName();
        return name.equals("o.r8lambdaDC40CispcBM3LVwPP01tT_FjLc")
                || name.equals("o.setCornerTopRightRadius") || name.equals("o.zzbhp");
    }

    /** Called at binding, refresh and before touch, so recycled rows restore correctly. */
    public static boolean prepare(Object object) {
        if (!isBody(object)) return false;
        TextView view = (TextView) object;
        if (!Haiagaru.directBodySelectionEnabled()) {
            State active = STATES.get(view);
            if (active != null && active.nativeFallback) return true;
            State previous = STATES.remove(view);
            if (previous != null) {
                previous.cancel();
                ActionMode mode = previous.fallbackMode == null ? null : previous.fallbackMode.get();
                if (mode != null) mode.finish();
                CardTextSelection.end(view);
                view.clearFocus();
                view.setTextIsSelectable(previous.selectable);
                view.setMovementMethod(previous.movement);
                view.setFocusable(previous.focusable);
                view.setFocusableInTouchMode(previous.touchFocusable);
                view.setClickable(previous.clickable);
                view.setLongClickable(previous.longClickable);
                view.setCustomSelectionActionModeCallback(previous.selectionCallback);
            }
            return false;
        }
        if (!STATES.containsKey(view)) {
            try { STATES.put(view, new State(view)); }
            catch (ReflectiveOperationException error) { return false; }
        }
        State current=STATES.get(view);
        if(current.preparing)return true;
        current.preparing=true;
        try{
        if (!view.isTextSelectable()) view.setTextIsSelectable(true);
        // Rebinding/native link dispatch can replace these even while selectable stays true.
        view.setFocusableInTouchMode(true);
        view.setLongClickable(true);
        if (!(view.getMovementMethod() instanceof android.text.method.ArrowKeyMovementMethod))
            view.setMovementMethod(android.text.method.ArrowKeyMovementMethod.getInstance());
        // ChMate 191's callback returns false from onCreateActionMode and posts
        // its native delayed deselection. Both prevent normal selection/Copy.
        // Use the platform callback while opted in, and restore ChMate's on opt-out.
        if (view.getCustomSelectionActionModeCallback() != null)
            view.setCustomSelectionActionModeCallback(null);
        return true;
        }finally{current.preparing=false;}
    }

    /** Bypass native delayed selection/menu dispatch only for the opt-in body. */
    public static boolean dispatch(TextView view, MotionEvent event) {
        State state = STATES.get(view);
        if (state == null) return false;
        if(state.dispatching)return true;
        state.dispatching=true;
        try{
        int action = event.getActionMasked();
        ActionMode fallback = state.fallbackMode == null ? null : state.fallbackMode.get();
        if (fallback != null && (state.fallbackText == null || state.fallbackText.get() != view.getText())) {
            fallback.finish();
            fallback = null;
        }
        if (state.nativeFallback && fallback == null) {
            STATES.remove(view);
            try { return Boolean.TRUE.equals(state.nativeDispatch.invoke(view, event)); }
            catch (ReflectiveOperationException error) { return false; }
        }
        if (fallback != null && view.getText() instanceof Spannable) {
            Spannable text = (Spannable) view.getText();
            if (action == MotionEvent.ACTION_DOWN) {
                state.rangeAnchor = offsetAt(view, event);
                if (view.getParent() != null) view.getParent().requestDisallowInterceptTouchEvent(true);
            } else if (action == MotionEvent.ACTION_MOVE && state.rangeAnchor >= 0) {
                int end = offsetAt(view, event);
                if (end >= 0 && end != state.rangeAnchor) {
                    Selection.setSelection(text, Math.min(end, state.rangeAnchor), Math.max(end, state.rangeAnchor));
                    fallback.invalidateContentRect();
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                state.rangeAnchor = -1;
                if (view.getParent() != null) view.getParent().requestDisallowInterceptTouchEvent(false);
            }
            return true;
        }
        if (action == MotionEvent.ACTION_DOWN)
            state.nativeAnchor = Haiagaru.directCopyAnchorsEnabled() && !view.hasSelection() && anchorAt(view,event);
        if (state.nativeAnchor) {
            try {
                return Boolean.TRUE.equals(state.nativeDispatch.invoke(view,event));
            } catch (ReflectiveOperationException error) {
                android.util.Log.w("Haiagaru", "Cannot dispatch anchor gesture", error);
                return false;
            } finally {
                if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)state.nativeAnchor=false;
            }
        }
        if (action == MotionEvent.ACTION_DOWN) {
            state.cancel();
            state.down = MotionEvent.obtain(event);
            state.moved = false;
            state.selectedAtDown = view.hasSelection();
            // TextView selection must receive UP. Native row/list interception can
            // otherwise cancel the gesture after the long press, leaving only a magnifier.
            if (view.getParent() != null) view.getParent().requestDisallowInterceptTouchEvent(true);
        }
        if (state.down != null) {
            int slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
            if (Math.abs(event.getX() - state.down.getX()) > slop
                    || Math.abs(event.getY() - state.down.getY()) > slop
                    || event.getPointerCount() != 1) state.moved = true;
            // Ordinary vertical dragging still scrolls the thread. Keep interception
            // blocked only while starting/adjusting an actual text selection.
            if (state.moved && !state.selectedAtDown && !view.hasSelection()
                    && view.getParent() != null)
                view.getParent().requestDisallowInterceptTouchEvent(false);
            if (action == MotionEvent.ACTION_UP && !state.moved && !state.selectedAtDown
                    && !view.hasSelection()
                    && event.getEventTime() - state.down.getEventTime() < ViewConfiguration.getLongPressTimeout()) {
                // A short tap still uses ChMate's own URL/anchor/image dispatch.
                // Cancel framework handling before replay, avoiding duplicate URL launches.
                MotionEvent cancel = MotionEvent.obtain(event);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                view.onTouchEvent(cancel);
                cancel.recycle();
                try {
                    state.nativeDispatch.invoke(view, state.down);
                    state.nativeDispatch.invoke(view, event);
                } catch (ReflectiveOperationException error) {
                    android.util.Log.w("Haiagaru", "Cannot dispatch body tap", error);
                } finally { state.cancel(); }
                if (view.getParent() != null) view.getParent().requestDisallowInterceptTouchEvent(false);
                return true;
            }
        }
        // TextView handles word selection, draggable handles and the platform Copy menu.
        boolean retrySelection = action == MotionEvent.ACTION_UP && state.down != null
                && !state.moved && !state.selectedAtDown && !view.hasSelection()
                && event.getEventTime()-state.down.getEventTime() >= ViewConfiguration.getLongPressTimeout();
        view.onTouchEvent(event);
        // A recycled/rebound row can lose its scheduled framework long press. Retry only
        // when this stationary long press produced no selection, never during handle drags.
        if (retrySelection && !view.hasSelection()) {
            view.performLongClick(event.getX(), event.getY());
            if (!view.hasSelection()) startFallbackSelection(view, state, event);
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            state.cancel();
            if (view.getParent() != null) view.getParent().requestDisallowInterceptTouchEvent(false);
        }
        return true;
        }finally{state.dispatching=false;}
    }

    private static void startFallbackSelection(TextView view, State state, MotionEvent event) {
        if (!(view.getText() instanceof Spannable) || !view.isAttachedToWindow()
                || ResponseMultiSelection.nativeToolsRequested()) return;
        Spannable text = (Spannable) view.getText();
        int offset = offsetAt(view, event);
        if (offset < 0 || text.length() == 0) return;
        offset = Math.min(offset, text.length() - 1);
        BreakIterator words = BreakIterator.getWordInstance(view.getTextLocale());
        words.setText(text.toString());
        int start = words.isBoundary(offset) ? offset : words.preceding(offset);
        int end = words.following(offset);
        if (start < 0 || end <= start) return;
        startFallbackRange(view, state, text, start, end);
    }

    /** ChMate 242 starts its experimental selection with ACTION_SET_SELECTION. */
    public static boolean nativeSuperLongSelection(TextView view, int action, android.os.Bundle arguments) {
        boolean handled = view.performAccessibilityAction(action, arguments);
        if (android.os.Build.VERSION.SDK_INT < 37 || view.hasSelection()
                || Haiagaru.directBodySelectionEnabled() || !view.isAttachedToWindow()
                || !(view.getText() instanceof Spannable) || arguments == null) return handled;
        final int start = arguments.getInt("ACTION_ARGUMENT_SELECTION_START_INT", -1);
        final int end = arguments.getInt("ACTION_ARGUMENT_SELECTION_END_INT", -1);
        if (start < 0 || end <= start || end > view.length()) return handled;
        try {
            State state = new State(view);
            // End ChMate's pending ultra-long touch without its UP branch disabling selection.
            long now = android.os.SystemClock.uptimeMillis();
            MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0, 0, 0);
            try { state.nativeDispatch.invoke(view, cancel); }
            finally { cancel.recycle(); }
            if (!(view.getText() instanceof Spannable) || end > view.length()) return handled;
            state.nativeFallback = true;
            STATES.put(view, state);
            startFallbackRange(view, state, (Spannable) view.getText(), start, end);
            if (state.fallbackMode != null) return true;
            STATES.remove(view);
            view.setTextIsSelectable(false);
        } catch (ReflectiveOperationException error) {
            android.util.Log.w("Haiagaru", "Cannot start native ultra-long selection fallback", error);
        }
        return handled;
    }

    private static void startFallbackRange(TextView view, State state, Spannable text, int start, int end) {
        CardTextSelection.beginDirect(view);
        Selection.setSelection(text, start, end);
        WeakReference<TextView> target = new WeakReference<>(view);
        WeakReference<Spannable> selectedText = new WeakReference<>(text);
        ActionMode mode = view.startActionMode(new ActionMode.Callback2() {
            @Override public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                menu.add(0, android.R.id.copy, 0, android.R.string.copy);
                menu.add(0, android.R.id.selectAll, 1, android.R.string.selectAll);
                return true;
            }
            @Override public boolean onPrepareActionMode(ActionMode mode, Menu menu) { return false; }
            @Override public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
                TextView body = target.get();
                if (body == null || selectedText.get() != body.getText()
                        || !(body.getText() instanceof Spannable)) return false;
                if (item.getItemId() == android.R.id.selectAll) {
                    Selection.selectAll((Spannable) body.getText());
                    return true;
                }
                if (item.getItemId() != android.R.id.copy || !body.hasSelection()) return false;
                android.content.ClipboardManager clipboard = body.getContext().getSystemService(android.content.ClipboardManager.class);
                if (clipboard == null) return false;
                int from = Math.min(body.getSelectionStart(), body.getSelectionEnd());
                int to = Math.max(body.getSelectionStart(), body.getSelectionEnd());
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("ChMate", body.getText().subSequence(from, to)));
                mode.finish();
                return true;
            }
            @Override public void onDestroyActionMode(ActionMode mode) {
                state.fallbackMode = null;
                state.fallbackText = null;
                state.rangeAnchor = -1;
                Spannable original = selectedText.get();
                if (original != null) Selection.removeSelection(original);
                TextView body = target.get();
                if (state.nativeFallback && body != null && STATES.get(body) == state) {
                    STATES.remove(body);
                    if (original == body.getText()) body.setTextIsSelectable(false);
                    CardTextSelection.end(body);
                }
            }
        }, ActionMode.TYPE_FLOATING);
        if (mode != null) {
            state.fallbackMode = new WeakReference<>(mode);
            state.fallbackText = selectedText;
        }
        else Selection.removeSelection(text);
    }

    private static int offsetAt(TextView view, MotionEvent event) {
        if (view.getLayout() == null) return -1;
        return view.getOffsetForPosition(event.getX(), event.getY());
    }

    private static boolean anchorAt(TextView view,MotionEvent event) {
        android.text.Layout layout=view.getLayout();CharSequence text=view.getText();
        if(layout==null||text==null)return false;
        float x=event.getX()-view.getTotalPaddingLeft()+view.getScrollX();
        float y=event.getY()-view.getTotalPaddingTop()+view.getScrollY();
        if(y<0||y>=layout.getHeight())return false;
        int line=layout.getLineForVertical((int)y);
        if(x<layout.getLineLeft(line)||x>layout.getLineRight(line))return false;
        int offset=layout.getOffsetForHorizontal(line,x);
        java.util.regex.Matcher match=ANCHOR.matcher(text);
        while(match.find())if(offset>=match.start()&&offset<match.end())return true;
        return false;
    }
}
