package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Toast;

/** Adds an unassigned-by-default action to ChMate's own gesture registry. */
public final class NgEditGesture {
    public static final String KEY = "haiagaruGestureNgEdit";
    /** ChMate本体のジェスチャー設定から割り当てるレスフィルター表示。 */
    public static final String FILTER_KEY = "haiagaruGestureQuickFilters";
    private static final int ACTION = 0x48690042;
    private static Class<?> previewOwner;
    private static Object previewAction;
    private static int previewSequence;
    private static String previewLabel;
    private static final java.util.Map<View, android.graphics.PointF> starts = new java.util.WeakHashMap<>();
    public static void rememberStart(View view, android.graphics.PointF start) {
        if(start != null) starts.put(view, new android.graphics.PointF(start.x, start.y));
        else starts.remove(view);
    }
    private NgEditGesture() {}

    public static boolean onGesture(View view, int gesture) {
        return onGesture(view, gesture, starts.get(view));
    }

    public static boolean onGesture(View view, int gesture, android.graphics.PointF start) {
        if (gesture == 0 || !view.isShown() || GestureGuide.selectingNativeAction()) return false;
        android.content.SharedPreferences preferences =
                PreferenceManager.getDefaultSharedPreferences(view.getContext());
        if (ChMateMultiGesture.assignedToNative(preferences, gesture)) return false;
        for (String key : ACTION_KEYS) {
            if (ChMateMultiGesture.matches(preferences, key, gesture)) return runAction(view, key, start);
        }
        return false;
    }

    private static final String TABLET_KEY = "haiagaruGestureTabletMode";
    private static final String[] ACTION_KEYS = {
            TABLET_KEY, DirectCopyGesture.GESTURE, ResponseNotes.GESTURE, OpenTabsRefresh.GESTURE,
            DeleteReadThreads.KEY, FILTER_KEY, KEY
    };

    static boolean runAction(View view, String key, android.graphics.PointF start) {
        if (!view.isShown()) return false;
        switch (key) {
            case TABLET_KEY: return FoldLayout.manualToggle(view);
            case DirectCopyGesture.GESTURE: return DirectCopyGesture.gesture(view);
            case ResponseNotes.GESTURE: return ResponseNotes.gesture(view);
            case OpenTabsRefresh.GESTURE: return OpenTabsRefresh.gesture(view);
            case DeleteReadThreads.KEY: return DeleteReadThreads.gesture(view, start);
            case FILTER_KEY: return ExtraQuickFilters.openFromGesture(view);
            case KEY: return handle(view, ACTION);
            default: return false;
        }
    }

    static String actionLabel(String key) {
        if ("haiagaruGestureTabletMode".equals(key)) return "タブレットモード ON／OFF";
        if (DirectCopyGesture.GESTURE.equals(key)) return "長押しコピー ON／OFF";
        if (ResponseNotes.GESTURE.equals(key)) return "メモ";
        if (OpenTabsRefresh.GESTURE.equals(key)) return "開いているスレ・板を一括更新";
        if (DeleteReadThreads.KEY.equals(key)) return "既読スレをすべて削除";
        if (FILTER_KEY.equals(key)) return "フィルター";
        if (KEY.equals(key)) return "NG編集";
        return "";
    }

    /** Supply only the missing preview row; never insert an action into the native registry. */
    public static Object preview(View view, int gesture, Object original) {
        if (original != null || gesture == 0) return original;
        String label = "";
        android.content.SharedPreferences preferences =
                PreferenceManager.getDefaultSharedPreferences(view.getContext());
        if (ChMateMultiGesture.assignedToNative(preferences, gesture)) return original;
        for (String key : ACTION_KEYS) {
            if (ChMateMultiGesture.matches(preferences, key, gesture)) {
                label = actionLabel(key);
                break;
            }
        }
        if (label.isEmpty()) return original;
        synchronized (NgEditGesture.class) {
            Class<?> owner = view.getClass();
            // Preference assignment can change without changing the gesture sequence.
            if (previewOwner == owner && previewSequence == gesture && label.equals(previewLabel)
                    && previewAction != null) return previewAction;
            try {
                Object candidate = null;
                for (Class<?> nested : owner.getDeclaredClasses()) {
                    for (java.lang.reflect.Constructor<?> constructor : nested.getDeclaredConstructors()) {
                        Class<?>[] parameters = constructor.getParameterTypes();
                        if (java.util.Arrays.equals(parameters, new Class<?>[]{int.class, String.class})) {
                            if (candidate != null) return original;
                            constructor.setAccessible(true);
                            candidate = constructor.newInstance(ACTION, label);
                        } else if (java.util.Arrays.equals(parameters,
                                new Class<?>[]{int.class, int.class, String.class})) {
                            if (candidate != null) return original;
                            constructor.setAccessible(true);
                            candidate = constructor.newInstance(ACTION, gesture, label);
                        }
                    }
                }
                previewOwner = owner;
                previewSequence = gesture;
                previewLabel = label;
                previewAction = candidate;
                return candidate;
            } catch (ReflectiveOperationException | RuntimeException error) {
                return original;
            }
        }
    }

    public static boolean handle(View view, int action) {
        if (action != ACTION) return false;
        Context context = view.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            Context next = ((ContextWrapper) context).getBaseContext();
            if (next == context) break;
            context = next;
        }
        try {
            Class<?> editor = Class.forName("jp.syoboi.a2chMate.activity.NGEditorActivity", false,
                    context.getClassLoader());
            Intent intent = new Intent(context, editor);
            if (context instanceof Activity) ((Activity) context).startActivityForResult(intent, 0);
            else context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ReflectiveOperationException | RuntimeException error) {
            Toast.makeText(view.getContext(), "NG編集を開けませんでした", Toast.LENGTH_SHORT).show();
        }
        return true;
    }
}
