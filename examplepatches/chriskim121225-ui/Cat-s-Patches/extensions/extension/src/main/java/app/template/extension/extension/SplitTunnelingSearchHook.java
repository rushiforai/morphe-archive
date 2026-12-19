package app.template.extension.extension;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class SplitTunnelingSearchHook {
    private static final String TAG = "CatSplitSearch";
    private static volatile String currentQuery = "";
    private static volatile WeakReference<Object> latestTh9Ref = new WeakReference<>(null);
    private static volatile WeakReference<Object> systemAppsToggleRef = new WeakReference<>(null);
    private static volatile boolean isToggling = false;

    private static final ConcurrentHashMap<Class<?>, List<Field>> FIELD_CACHE = new ConcurrentHashMap<>();
    private static final WeakHashMap<Object, List<?>[]> ORIGINAL_TH9_LISTS = new WeakHashMap<>();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private SplitTunnelingSearchHook() {}

    public static void clear() {
        currentQuery = "";
        latestTh9Ref = new WeakReference<>(null);
        systemAppsToggleRef = new WeakReference<>(null);
        isToggling = false;
        ORIGINAL_TH9_LISTS.clear();
    }

    public static void onRenderSplitTunnelState(Object th9Obj, Object toggleCallback) {
        if (toggleCallback != null) {
            systemAppsToggleRef = new WeakReference<>(toggleCallback);
        }
        if (th9Obj != null) {
            latestTh9Ref = new WeakReference<>(th9Obj);
            applyFilterToTh9(th9Obj);
        }
    }

    private static void applyFilterToTh9(Object th9Obj) {
        try {
            Class<?> clazz = th9Obj.getClass();
            Field fieldA = clazz.getDeclaredField("a");
            Field fieldB = clazz.getDeclaredField("b");
            fieldA.setAccessible(true);
            fieldB.setAccessible(true);

            List<?>[] originals = ORIGINAL_TH9_LISTS.get(th9Obj);
            if (originals == null) {
                Object rawA = fieldA.get(th9Obj);
                Object rawB = fieldB.get(th9Obj);
                originals = new List<?>[] {
                    (rawA instanceof List<?> la) ? new ArrayList<>(la) : null,
                    (rawB instanceof List<?> lb) ? new ArrayList<>(lb) : null
                };
                ORIGINAL_TH9_LISTS.put(th9Obj, originals);
            }

            String q = currentQuery;
            if (q == null || q.isEmpty()) {
                if (originals[0] != null) {
                    fieldA.set(th9Obj, originals[0]);
                }
                if (originals[1] != null) {
                    fieldB.set(th9Obj, originals[1]);
                }
                return;
            }

            if (originals[0] != null) {
                fieldA.set(th9Obj, filterList(originals[0], q));
            }
            if (originals[1] != null) {
                fieldB.set(th9Obj, filterList(originals[1], q));
            }
        } catch (Throwable t) {
            Log.e(TAG, "applyFilterToTh9 failed", t);
        }
    }

    private static void invokeToggleCallback(Object callback) {
        if (callback == null) return;
        try {
            Method target = null;
            try {
                target = callback.getClass().getMethod("invoke");
            } catch (NoSuchMethodException ignored) {
                for (Class<?> iface : callback.getClass().getInterfaces()) {
                    for (Method m : iface.getMethods()) {
                        if (m.getParameterCount() == 0 && !Modifier.isStatic(m.getModifiers())) {
                            target = m;
                            break;
                        }
                    }
                    if (target != null) break;
                }
            }
            if (target != null) {
                target.setAccessible(true);
                target.invoke(callback);
            }
        } catch (Throwable t) {
            Log.e(TAG, "invokeToggleCallback failed", t);
        }
    }

    private static void triggerSearchRefresh(String query) {
        currentQuery = (query != null) ? query.trim().toLowerCase() : "";

        Object latest = latestTh9Ref.get();
        if (latest != null) {
            applyFilterToTh9(latest);
        }
        for (Object th9Obj : new ArrayList<>(ORIGINAL_TH9_LISTS.keySet())) {
            if (th9Obj != null && th9Obj != latest) {
                applyFilterToTh9(th9Obj);
            }
        }

        Object toggle = systemAppsToggleRef.get();
        if (toggle == null || isToggling) return;

        isToggling = true;
        // 시스템 앱 표시 토글을 60ms 간격으로 2회 왕복 호출하여 강제 리컴포지션 유도
        invokeToggleCallback(toggle);
        MAIN_HANDLER.postDelayed(() -> {
            try {
                Object latestToggle = systemAppsToggleRef.get();
                invokeToggleCallback(latestToggle != null ? latestToggle : toggle);
            } finally {
                isToggling = false;
            }
        }, 60L);
    }

    public static void attachSearchOverlay(Activity activity) {
        if (activity == null) return;
        clear();

        View decorView = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decorView == null) return;

        decorView.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            try {
                ViewGroup root = activity.findViewById(android.R.id.content);
                if (root == null) {
                    if (decorView instanceof ViewGroup) {
                        root = (ViewGroup) decorView;
                    } else {
                        return;
                    }
                }
                if (root.findViewWithTag("cat_split_search_container") != null) return;

                float density = activity.getResources().getDisplayMetrics().density;

                LinearLayout container = new LinearLayout(activity);
                container.setTag("cat_split_search_container");
                container.setOrientation(LinearLayout.HORIZONTAL);
                container.setGravity(Gravity.CENTER_VERTICAL);
                container.setElevation(24f * density);

                EditText searchBox = new EditText(activity);
                searchBox.setHint("앱 이름 또는 패키지명 검색...");
                searchBox.setTextColor(Color.WHITE);
                searchBox.setHintTextColor(Color.parseColor("#B0B8C4"));
                searchBox.setTextSize(14f);
                searchBox.setSingleLine(true);
                searchBox.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
                searchBox.setFocusable(true);
                searchBox.setFocusableInTouchMode(true);
                searchBox.setClickable(true);

                GradientDrawable inputBg = new GradientDrawable();
                inputBg.setColor(Color.parseColor("#F21E1E2E"));
                inputBg.setCornerRadius(12f * density);
                inputBg.setStroke((int) (1.5f * density), Color.parseColor("#6D4AFF"));
                searchBox.setBackground(inputBg);

                int padH = (int) (14 * density);
                int padV = (int) (10 * density);
                searchBox.setPadding(padH, padV, padH, padV);

                LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                );

                Button searchBtn = new Button(activity);
                searchBtn.setText("검색");
                searchBtn.setTextColor(Color.WHITE);
                searchBtn.setTextSize(13f);
                searchBtn.setAllCaps(false);
                searchBtn.setMinWidth(0);
                searchBtn.setMinimumWidth(0);
                searchBtn.setPadding((int) (14 * density), padV, (int) (14 * density), padV);

                GradientDrawable btnBg = new GradientDrawable();
                btnBg.setColor(Color.parseColor("#6D4AFF"));
                btnBg.setCornerRadius(12f * density);
                searchBtn.setBackground(btnBg);

                LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                );
                btnParams.leftMargin = (int) (8 * density);

                Runnable doSearch = () -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        triggerSearchRefresh(searchBox.getText() != null ? searchBox.getText().toString() : "");
                    }
                };

                searchBtn.setOnClickListener(v -> doSearch.run());
                searchBox.setOnEditorActionListener((v, actionId, event) -> {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                        doSearch.run();
                        return true;
                    }
                    return false;
                });

                container.addView(searchBox, inputParams);
                container.addView(searchBtn, btnParams);

                FrameLayout.LayoutParams containerParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                );
                containerParams.gravity = Gravity.TOP;
                containerParams.topMargin = (int) (108 * density);
                containerParams.leftMargin = (int) (16 * density);
                containerParams.rightMargin = (int) (16 * density);

                root.addView(container, containerParams);
                container.bringToFront();
            } catch (Throwable ignored) {}
        });
    }

    private static List<Field> getStringFields(Class<?> clazz) {
        return FIELD_CACHE.computeIfAbsent(clazz, c -> {
            List<Field> list = new ArrayList<>();
            for (Class<?> cur = c; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
                for (Field f : cur.getDeclaredFields()) {
                    if (f.getType() == String.class) {
                        f.setAccessible(true);
                        list.add(f);
                    }
                }
            }
            return list.isEmpty() ? Collections.emptyList() : list;
        });
    }

    private static boolean matchesQuery(Object item, String q) {
        if (item == null) return false;
        if (item instanceof CharSequence) {
            return item.toString().toLowerCase().contains(q);
        }
        List<Field> fields = getStringFields(item.getClass());
        for (Field f : fields) {
            try {
                String val = (String) f.get(item);
                if (val != null && val.toLowerCase().contains(q)) {
                    return true;
                }
            } catch (IllegalAccessException ignored) {}
        }
        for (Field f : item.getClass().getDeclaredFields()) {
            if (f.getType() == String.class || f.getType().isPrimitive() || Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            try {
                Object nested = f.get(item);
                if (nested != null && nested != item) {
                    for (Field nf : getStringFields(nested.getClass())) {
                        String val = (String) nf.get(nested);
                        if (val != null && val.toLowerCase().contains(q)) {
                            return true;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private static List<?> filterList(List<?> rows, String q) {
        if (rows == null || rows.isEmpty() || q == null || q.isEmpty()) return rows;
        List<Object> filtered = new ArrayList<>(rows.size());
        for (Object item : rows) {
            if (matchesQuery(item, q)) {
                filtered.add(item);
            }
        }
        return filtered;
    }
}