// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudQueueSwipe.java
// Java / Android API 26+ / Swipe-left gesture on Up Next queue rows to queue track as Play Next
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudQueueSwipe {

    private static final int TAG_KEY = 0x5A585153; // "ZXQS"
    private static final float SWIPE_THRESHOLD_DP = 72f;

    private SoundCloudQueueSwipe() {
    }

    /** Hooked at end of {@code TrackPlayQueueItemRenderer$TrackPlayQueueItemViewHolder.bindItem(Object)}. */
    public static void onBind(Object viewHolder, Object uiItem) {
        if (viewHolder == null || uiItem == null || !SoundCloudSettings.isActive("queue_swipe_actions")) {
            return;
        }
        try {
            View itemView = extractItemView(viewHolder);
            if (itemView == null) return;
            Object trackItem = extractTrackItem(uiItem);
            if (trackItem == null) return;
            Object urn = invokeNoArg(trackItem, "getUrn");
            if (urn == null) return;
            String title = invokeString(trackItem, "getTitle");

            SwipeHolder holder = (SwipeHolder) itemView.getTag(TAG_KEY);
            if (holder == null) {
                holder = new SwipeHolder(itemView.getContext());
                itemView.setTag(TAG_KEY, holder);
                itemView.setOnTouchListener(holder);
            }
            holder.urn = urn;
            holder.title = title;
        } catch (Throwable ignored) {
        }
    }

    private static final class SwipeHolder implements View.OnTouchListener {
        private final float thresholdPx;
        Object urn;
        String title;
        private float downX;
        private float downY;
        private boolean triggered;

        SwipeHolder(Context ctx) {
            float density = ctx != null ? ctx.getResources().getDisplayMetrics().density : 2.5f;
            this.thresholdPx = SWIPE_THRESHOLD_DP * density;
        }

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (!SoundCloudSettings.isActive("queue_swipe_actions") || urn == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getX();
                    downY = event.getY();
                    triggered = false;
                    return false;
                case MotionEvent.ACTION_MOVE: {
                    if (triggered) return true;
                    float dx = event.getX() - downX;
                    float dy = event.getY() - downY;
                    if (dx < -thresholdPx && Math.abs(dx) > Math.abs(dy) * 2.0f) {
                        triggered = true;
                        v.animate().translationX(-thresholdPx * 0.45f).setDuration(90).withEndAction(() ->
                                v.animate().translationX(0f).setDuration(140).start()).start();
                        if (SoundCloudPlayMode.playNextTrackUrn(urn)) {
                            String label = (title != null && !title.isEmpty()) ? title : "";
                            String msg = SoundCloudI18n.t("Queued next: ", "Phát kế tiếp: ") + label;
                            Toast.makeText(v.getContext(), msg.trim(), Toast.LENGTH_SHORT).show();
                        }
                        return true;
                    }
                    return false;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    return triggered;
                default:
                    return false;
            }
        }
    }

    private static View extractItemView(Object viewHolder) {
        Class<?> cls = viewHolder.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField("itemView");
                f.setAccessible(true);
                Object v = f.get(viewHolder);
                if (v instanceof View) return (View) v;
            } catch (Throwable ignored) {
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static Object extractTrackItem(Object uiItem) {
        try {
            Field f = uiItem.getClass().getDeclaredField("e");
            f.setAccessible(true);
            Object v = f.get(uiItem);
            if (v != null && v.getClass().getName().endsWith("TrackItem")) return v;
        } catch (Throwable ignored) {
        }
        for (Field f : uiItem.getClass().getDeclaredFields()) {
            if (f.getType().getName().endsWith("TrackItem")) {
                try {
                    f.setAccessible(true);
                    return f.get(uiItem);
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String name) {
        try {
            Method m = target.getClass().getMethod(name);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String invokeString(Object target, String name) {
        Object v = invokeNoArg(target, name);
        return v instanceof String ? (String) v : null;
    }
}
