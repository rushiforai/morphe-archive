// Exercise the native 242 response and both automatic reveal paths after selection startup.
rpc.exports.test = function (mode) {
    return new Promise((resolve, reject) => Java.perform(() => Java.scheduleOnMainThread(() => {
        const classes = Java.use('android.app.ActivityThread');
        const haiagaru = Java.use('app.morphe.extension.chmate.Haiagaru');
        const direct = Java.use('app.morphe.extension.chmate.DirectBodySelection');
        let prefs, savedEnabled;
        const guard = Java.use('app.morphe.extension.chmate.CardTextSelection');
        const viewType = Java.use('android.view.View');
        const groupType = Java.use('android.view.ViewGroup');
        const bodyType = Java.use('o.zzbhr');
        const recyclerType = Java.use('androidx.recyclerview.widget.RecyclerView');
        const selection = Java.use('android.text.Selection');
        const spans = Java.use('android.text.Spannable');
        const rect = Java.use('android.graphics.Rect');
        const clock = Java.use('android.os.SystemClock');
        const motion = Java.use('android.view.MotionEvent');
        const checks = [];
        let body, row, recycler, originalHeight, originalSelectable, originalCallback;

        function check(value, detail) {
            if (!value) throw new Error(detail);
            checks.push(detail);
        }
        function find(view) {
            if (!view || !view.isShown()) return null;
            if (String(view.getClass().getName()) === 'o.zzbhp') {
                const text = Java.cast(view, bodyType);
                if (text.getText().length() > 40) return text;
            }
            if (groupType.class.isInstance(view)) {
                const group = Java.cast(view, groupType);
                for (let i = 0; i < group.getChildCount(); i++) {
                    const match = find(group.getChildAt(i));
                    if (match !== null) return match;
                }
            }
            return null;
        }
        function cleanup() {
            if (prefs) {
                const editor = prefs.edit();
                if (savedEnabled === null) editor.remove('directBodySelection');
                else editor.putBoolean('directBodySelection', savedEnabled);
                editor.commit();
            }
            if (originalHeight === undefined) return;
            direct.prepare(body);
            const params = body.getLayoutParams();
            params.height.value = originalHeight;
            body.setLayoutParams(params);
            body.setTextIsSelectable(originalSelectable);
            body.setCustomSelectionActionModeCallback(originalCallback);
        }
        function after(ms, next) {
            setTimeout(() => Java.perform(() => Java.scheduleOnMainThread(() => {
                try { next(); } catch (error) { cleanup(); reject(error); }
            })), ms);
        }

        try {
            const app = classes.currentApplication();
            const activity = haiagaru.toolbarActivity(null);
            check(String(app.getPackageName()).endsWith('.reporter242'), 'isolated 242');
            check(String(activity.getClass().getName()).endsWith('.ResListActivity'), 'native reader');
            body = Java.retain(find(activity.getWindow().getDecorView()));
            row = Java.retain(Java.cast(body, viewType));
            while (!recyclerType.class.isInstance(row.getParent())) {
                row = Java.retain(Java.cast(row.getParent(), viewType));
            }
            recycler = Java.retain(Java.cast(row.getParent(), recyclerType));
            const params = body.getLayoutParams();
            originalHeight = params.height.value;
            originalSelectable = body.isTextSelectable();
            originalCallback = body.getCustomSelectionActionModeCallback();
            prefs = Java.use('app.morphe.extension.chmate.SettingsProfiles').prefs(app);
            savedEnabled = prefs.contains('directBodySelection') ? prefs.getBoolean('directBodySelection', false) : null;
            prefs.edit().putBoolean('directBodySelection', true).commit();
            check(direct.prepare(body), 'direct text selection is enabled for the test');
            params.height.value = recycler.getHeight() + 300;
            body.setLayoutParams(params);
            after(220, () => {
                check(body.getHeight() > recycler.getHeight(), 'tall response simulates cards or video thumbnails');
                const touch = bodyType.class.getDeclaredField('c');
                touch.setAccessible(true);
                const now = clock.uptimeMillis();
                const event = motion.obtain(now, now, 0, 40, 12, 0);
                touch.set(body, event);
                try { bodyType.d.overload().call(body); } finally { touch.set(body, null); event.recycle(); }
                const text = Java.retain(Java.cast(body.getText(), spans));
                if (!body.hasSelection()) selection.setSelection(text, 1, 3);
                after(550, () => {
                    selection.setSelection(text, 1, 18); // Drag a selection handle after startup.
                    check(body.getSelectionEnd() === 18, 'selection range can expand');
                    const guarded = guard.suppressScroll(body);
                    if (mode === 'baseline') {
                        check(!guarded, 'old guard expires with selection still active');
                        cleanup();
                        resolve(checks);
                        return;
                    }
                    check(guarded, 'extended selection stays protected');
                    body.requestFocus();
                    check(body.isFocused(), 'body is focused for the initially selected range');
                    const top = row.getTop();
                    const reveal = rect.$new(0, row.getHeight() - 40, 40, row.getHeight() - 10);
                    check(!recycler.requestChildRectangleOnScreen(row, reveal, true), 'parent rectangle reveal blocked');
                    recycler.requestChildOnScreen.overload('android.view.View', 'android.view.View').call(recycler, row, body);
                    after(150, () => {
                        check(row.getTop() === top, 'selected response stayed in place');
                        const finishWithCopy = mode.includes('copy');
                        let clipboard, previousClip;
                        try {
                            if (finishWithCopy) {
                                clipboard = Java.cast(app.getSystemService('clipboard'), Java.use('android.content.ClipboardManager'));
                                previousClip = clipboard.getPrimaryClip();
                                check(body.onTextContextMenuItem(16908321), 'Android handles Copy');
                            } else {
                                const layout = body.getLayout();
                                const offset = Math.min(25, body.length() - 1);
                                const line = layout.getLineForOffset(offset);
                                const x = body.getTotalPaddingLeft() + layout.getPrimaryHorizontal(offset);
                                const y = body.getTotalPaddingTop() + layout.getLineBaseline(line) - 3;
                                const downTime = clock.uptimeMillis();
                                for (const action of [0, 1]) {
                                    const event = motion.obtain(downTime, clock.uptimeMillis(), action, x, y, 0);
                                    try { body.dispatchTouchEvent(event); } finally { event.recycle(); }
                                }
                            }
                        } finally {
                            if (clipboard) {
                                if (previousClip) clipboard.setPrimaryClip(previousClip);
                                else clipboard.clearPrimaryClip();
                            }
                        }
                        // In the Frida fixture, Android may not have opened a floating menu.
                        // Model its final range collapse after exercising the actual action.
                        if (body.hasSelection()) selection.removeSelection(text);
                        check(!body.hasSelection(), 'the selection is cleared');
                        const protectedOnDismiss = guard.suppressScroll(body);
                        body.clearFocus();
                        const returned = recycler.requestChildRectangleOnScreen(row, reveal, true);
                        if (mode.startsWith('old-')) {
                            check(!protectedOnDismiss && returned, 'old version allows a bottom reveal after dismissal');
                            cleanup();
                            resolve(checks);
                            return;
                        }
                        check(protectedOnDismiss && !returned, 'dismissal blocks automatic reveal');
                        after(450, () => {
                            check(row.getTop() === top, 'row position preserved after dismissal');
                            check(!guard.suppressScroll(body), 'normal automatic reveals restored after the transition');
                            cleanup();
                            resolve(checks);
                        });
                    });
                });
            });
        } catch (error) { cleanup(); reject(error); }
    })));
};
