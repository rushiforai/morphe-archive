package app.schweizerle.extension.beeper;

import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;

/** Follows Beeper's active LazyListState. No polling, text extraction or screen captures. */
public final class InboxFlow implements ViewTreeObserver.OnPreDrawListener {
    private static final InboxFlow INSTANCE = new InboxFlow();
    private static final LinkedHashMap<String,RowTint.Palette> COLORS = new LinkedHashMap<>();
    private static WeakReference<Object> state = new WeakReference<>(null);
    private static WeakReference<View> decor = new WeakReference<>(null);
    private static Method layout;
    private static Field prefetch, provider;
    private static boolean mounted;
    private static WeakReference<ParticleLayer> particles = new WeakReference<>(null);

    static boolean mounted() { return mounted; }

    /** AndroidComposeView keeps full control of event dispatch. */
    public static void touch(MotionEvent event) {
        AvatarBackdrop.touch(event);
        ParticleLayer layer=particles.get();
        if (mounted && layer!=null && layer.hasWindowFocus()) layer.motion(event);
    }
    private static Field visible, start, end, key, offset, size, id;
    private static boolean unsupported, reported;
    private static long changed;
    private static int fromLeft, fromRight, targetLeft, targetRight;
    static int left, right;
    private static final int TRANSITION_MS = 320;

    private InboxFlow() {}

    static boolean active() {
        return !unsupported && Surfaces.BARS_CONTACT.equals(Surfaces.barStyle());
    }

    /** Hooked immediately after the active space selects its list state, before composition. */
    public static void observe(Object list) {
        if (list != null && state.get() != list) state = new WeakReference<>(list);
    }

    static void attach(View view) {
        if (decor.get() == view || !(view instanceof ViewGroup)) return;
        detach();
        decor = new WeakReference<>(view);
        ParticleLayer layer = ParticleLayer.create(view);
        if (layer != null) {
            // Decor is a FrameLayout. A non-clickable child gets focus/visibility callbacks,
            // while Android forwards every gesture to the existing content beneath it.
            ((ViewGroup)view).addView(layer,-1,-1);
            particles = new WeakReference<>(layer);
        }
        view.getViewTreeObserver().addOnPreDrawListener(INSTANCE);
    }

    static void themeChanged() {
        ParticleLayer layer = particles.get();
        if (layer != null) layer.tone(SchemeColors.baseColor());
    }

    private static void detach() {
        View view = decor.get();
        if (view != null && view.getViewTreeObserver().isAlive()) {
            view.getViewTreeObserver().removeOnPreDrawListener(INSTANCE);
        }
        ParticleLayer layer=particles.get();
        if (layer!=null && view instanceof ViewGroup) ((ViewGroup)view).removeView(layer);
        if (view!=null) rest(view,false);
        particles.clear();
        mounted=false;
        decor.clear();
    }

    /**
     * While something floats above the inbox, the inbox itself is kept as a texture. Otherwise every
     * frame of the particles would compute the scene and all rows again.
     */
    private static void rest(View root, boolean on) {
        View content=root.findViewById(android.R.id.content);
        int type=on ? View.LAYER_TYPE_HARDWARE : View.LAYER_TYPE_NONE;
        if (content!=null && content.getLayerType()!=type) content.setLayerType(type,null);
    }

    static void reset() {
        detach();
        state.clear();
        COLORS.clear();
        changed = 0;
        left = right = targetLeft = targetRight = 0;
        reported = false;
    }

    static void remember(Object chat, RowTint.Palette palette) throws ReflectiveOperationException {
        if (id == null) id = field(chat,"a");
        // mi6's inbox key uses the local numeric row id. Never persist these keys.
        String row = "inbox_" + id.getInt(chat);
        COLORS.put(row,palette);
        if (COLORS.size() > 512) COLORS.remove(COLORS.keySet().iterator().next());
    }

    private static Field field(Object obj, String name) throws ReflectiveOperationException {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    // Keep the first two visible contact colours. Pinned groups, section labels, unloaded
    // placeholders and prefetched off-screen items aren't inbox contacts.
    private static void sample(Object list) throws ReflectiveOperationException {
        if (layout == null) {
            layout = list.getClass().getDeclaredMethod("h");
            layout.setAccessible(true);
        }
        Object info = layout.invoke(list);
        if (info == null) return;
        if (visible == null) {
            visible = field(info,"l");
            start = field(info,"m");
            end = field(info,"n");
        }
        List<?> items = (List<?>) visible.get(info);
        int min = start.getInt(info), max = end.getInt(info);
        int a = 0, b = 0, c = 0, second = 0;
        float gone = 0;
        for (int i=0; i<items.size(); i++) {
            Object item = items.get(i);
            if (key == null) {
                key = field(item,"l");
                offset = field(item,"p");
                size = field(item,"q");
            }
            int y = offset.getInt(item), h = size.getInt(item);
            if (h <= 0 || y+h <= min || y >= max) continue;
            Object itemKey = key.get(item);
            if (!(itemKey instanceof String)) continue;
            RowTint.Palette palette = COLORS.get(itemKey);
            if (palette == null || palette.primary == 0) continue;
            if (a == 0) {
                a = palette.primary;
                second = palette.secondary;
                gone = Math.max(0,(min-y)/(float)h);
            } else if (b == 0) b = palette.primary;
            else { c = palette.primary; break; }
        }
        if (a == 0) {
            int theme = SchemeColors.primaryColor();
            if (theme != 0) follow(theme,theme);
            return;
        }
        if (!reported) {
            reported = true;
            Log.i("SchweizerlePatches","Glass pass contact header ready");
        }
        if (b == 0) b = second;
        if (c == 0) c = b;
        follow(RowGlass.blend(a,b,gone),RowGlass.blend(b,c,gone));
    }

    static void follow(int a, int b) {
        long now = SystemClock.uptimeMillis();
        if (left == 0 || !Landscape.motion(true)) {
            left = targetLeft = a;
            right = targetRight = b;
            changed = 0;
            return;
        }
        if (targetLeft != a || targetRight != b) {
            fromLeft = left;
            fromRight = right;
            targetLeft = a;
            targetRight = b;
            changed = now - 16;
        }
        if (changed == 0) return;
        float t = Math.min(1f,(now-changed)/(float)TRANSITION_MS);
        float eased = 1-(1-t)*(1-t)*(1-t);
        left = RowGlass.blend(fromLeft,targetLeft,eased);
        right = RowGlass.blend(fromRight,targetRight,eased);
        if (t == 1) changed = 0;
    }

    // LazyLayout installs this provider on entry and clears it in DisposableEffect.onDispose.
    // The state itself can outlive the inbox, for example behind Settings or a conversation.
    private static boolean attached(Object list) throws ReflectiveOperationException {
        if (prefetch == null) prefetch=field(list,"q");
        Object owner=prefetch.get(list);
        if (owner == null) return false;
        if (provider == null) provider=field(owner,"c");
        return provider.get(owner)!=null;
    }

    @Override public boolean onPreDraw() {
        Object list = state.get();
        try {
            View root=decor.get();
            boolean present=list!=null && root!=null && attached(list) && !AvatarBackdrop.inConversation();
            if (present!=mounted) {
                mounted=present;
                AvatarBackdrop.redrawBackground();
            }
            ParticleLayer layer=particles.get();
            if (layer!=null && root!=null) {
                layer.show(present);
                rest(root,layer.getVisibility()==View.VISIBLE);
            }
            if (!mounted || !active()) return true;
            int oldLeft = left, oldRight = right;
            sample(list);
            if (oldLeft != left || oldRight != right || changed != 0) {
                AvatarBackdrop.redrawBackground();
                View view = decor.get();
                if (changed != 0 && view != null) view.postInvalidateOnAnimation();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            unsupported = true;
            detach();
            Log.w("SchweizerlePatches", "Inbox layout unavailable");
        }
        return true;
    }
}
