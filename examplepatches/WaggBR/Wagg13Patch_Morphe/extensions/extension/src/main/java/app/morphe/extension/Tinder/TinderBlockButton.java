package app.morphe.extension.tinder.patches;

import android.content.Context;
import android.content.Intent;
import android.os.Parcelable;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Botão de bloquear no deck de swipe: reaproveita o botão "First Impression"
 * (ícone de bloquear + clique abre o fluxo nativo de bloqueio do perfil no topo).
 *
 * <p>Toda a resolução de classes é por reflexão/nomeFQ público preservado
 * (`UserBlockingActivity`, `UserBlockingPayload$SingleUser`, enums de
 * `userblockingmodel`) + travessia de campos a partir do fragment, sem nomes
 * ofuscados. Qualquer erro é engolido (o clique é consumido para não abrir o
 * paywall de First Impression).
 */
public final class TinderBlockButton {
    private static final String TAG = "TinderBlockButton";
    private static final String FIRST_IMPRESSION_CLASS = "com.tinder.gamepad.view.FirstImpressionButton";
    private static final String USER_BLOCKING_ACTIVITY = "com.tinder.userblocking.internal.UserBlockingActivity";
    private static final String SINGLE_USER_PAYLOAD = "com.tinder.userblocking.internal.UserBlockingPayload$SingleUser";
    private static final String BLOCKING_SOURCE_ENUM = "com.tinder.userblockingmodel.analytics.UserBlockingSource";
    private static final String BLOCKING_ENTERED_ENUM = "com.tinder.userblockingmodel.usecase.UserBlockingSourceEnteredFrom";
    private static final int MAX_REC_SCAN_NODES = 6000;
    private static final int MAX_REC_SCAN_DEPTH = 10;
    private static volatile int lastScanVisited = -1;

    private static volatile int cachedBlockIconId = -1;
    private static volatile int cachedBlockDescId = -1;

    private TinderBlockButton() {
    }

    private static boolean isFirstImpressionButton(View view) {
        return view != null && FIRST_IMPRESSION_CLASS.equals(view.getClass().getName());
    }

    public static Integer overrideIconRes(View view, Integer originalRes) {
        if (!isFirstImpressionButton(view)) return originalRes;
        int id = resolveBlockIconId(view.getContext());
        return id != 0 ? id : originalRes;
    }

    public static Integer overrideIconTint(View view, Integer originalTint) {
        if (!isFirstImpressionButton(view)) return originalTint;
        return -1;
    }

    public static boolean overrideContentDescription(View view) {
        if (!isFirstImpressionButton(view)) return false;
        try {
            Context ctx = view.getContext();
            int resId = resolveBlockDescId(ctx);
            String desc = resId != 0 ? ctx.getString(resId) : "Block user";
            view.setContentDescription(desc);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int resolveBlockIconId(Context ctx) {
        int cached = cachedBlockIconId;
        if (cached > 0) return cached;
        if (ctx == null) return 0;
        try {
            int id = ctx.getResources().getIdentifier("ds_icon_block", "drawable", ctx.getPackageName());
            if (id != 0) cachedBlockIconId = id;
            return id;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int resolveBlockDescId(Context ctx) {
        int cached = cachedBlockDescId;
        if (cached > 0) return cached;
        if (ctx == null) return 0;
        try {
            int id = ctx.getResources().getIdentifier("sparks_action_block_user", "string", ctx.getPackageName());
            if (id != 0) cachedBlockDescId = id;
            return id;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Intercepta eventos do GamepadView: apenas `OnFirstImpressionClick` é
     * consumido (abre o fluxo nativo de bloqueio). Os demais passam direto.
     *
     * @return true se o evento foi consumido.
     */
    public static boolean handleGamepadEvent(Object listener, Object fragment, Object event) {
        if (event == null) return false;
        String eventStr;
        try {
            eventStr = String.valueOf(event);
        } catch (Throwable ignored) {
            return false;
        }
        if (eventStr.startsWith("OnFirstImpressionClick")) {
            launchBlockFlowForTopRec(fragment);
            // Consome sempre: sem card bloqueável, não abre o paywall de First Impression.
            return true;
        }
        return false;
    }

    private static boolean launchBlockFlowForTopRec(Object fragment) {
        Context ctx = resolveContext(fragment);
        if (ctx == null) return false;
        try {
            String[] recInfo = findTopUserRecIdAndName(fragment);
            if (recInfo == null || recInfo[0] == null || recInfo[1] == null) {
                Log.w(TAG, "Block button: no active single-user rec on top of stack (visited="
                        + lastScanVisited + ")");
                return false;
            }
            String userId = recInfo[0];
            String userName = recInfo[1];

            ClassLoader cl = ctx.getClassLoader();
            Class<?> actCls = Class.forName(USER_BLOCKING_ACTIVITY, false, cl);
            Class<?> payloadCls = Class.forName(SINGLE_USER_PAYLOAD, false, cl);
            Class<?> sourceEnum = Class.forName(BLOCKING_SOURCE_ENUM, false, cl);
            Class<?> enteredEnum = Class.forName(BLOCKING_ENTERED_ENUM, false, cl);

            @SuppressWarnings({"unchecked", "rawtypes"})
            Object srcProfile = Enum.valueOf((Class<Enum>) sourceEnum, "PROFILE");
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object enteredRec = Enum.valueOf((Class<Enum>) enteredEnum, "REC");

            Constructor<?> ctor = payloadCls.getConstructor(String.class, String.class, sourceEnum, enteredEnum);
            Parcelable payload = (Parcelable) ctor.newInstance(userName, userId, srcProfile, enteredRec);

            Intent intent = new Intent(ctx, actCls);
            intent.putExtra("key_payload", payload);
            if (!(ctx instanceof android.app.Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
            return true;
        } catch (Throwable e) {
            Log.w(TAG, "Block user flow reflection failed", e);
            return false;
        }
    }

    private static Context resolveContext(Object fragment) {
        if (fragment == null) return null;
        try {
            Method getActivity = fragment.getClass().getMethod("getActivity");
            Object act = getActivity.invoke(fragment);
            if (act instanceof Context) return (Context) act;
        } catch (Throwable ignored) {
        }
        try {
            Method getContext = fragment.getClass().getMethod("getContext");
            Object ctx = getContext.invoke(fragment);
            if (ctx instanceof Context) return (Context) ctx;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static final class ScanNode {
        final Object obj;
        final int depth;

        ScanNode(Object obj, int depth) {
            this.obj = obj;
            this.depth = depth;
        }
    }

    private static String[] findTopUserRecIdAndName(Object fragment) {
        // BFS a partir do fragmento. Na 17.46.1 o caminho até o rec do topo é
        // fragmento -> Lazy (viewmodel) -> holders de estado (Provider/StateFlow
        // ofuscados) -> estado -> lista de recs: fundo e largo demais para o DFS
        // antigo (depth 5 / 192 nós, whitelist por nome FQ que o R8 renomeou).
        // BFS + unwrap genérico de getValue()/get() de Provider encontra o rec
        // sem depender de nomes ofuscados.
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        java.util.ArrayDeque<ScanNode> queue = new java.util.ArrayDeque<>();
        if (fragment != null) queue.add(new ScanNode(fragment, 0));
        int visited = 0;
        while (!queue.isEmpty()) {
            if (visited >= MAX_REC_SCAN_NODES) break;
            ScanNode node = queue.poll();
            Object obj = node.obj;
            if (obj == null || seen.put(obj, Boolean.TRUE) != null) continue;
            visited++;

            String[] direct = tryExtractRec(obj);
            if (direct != null) {
                lastScanVisited = visited;
                return direct;
            }

            // Só o card do topo (índice 0) de coleções — nunca um card de fundo/obsoleto.
            if (obj instanceof List) {
                List<?> list = (List<?>) obj;
                if (!list.isEmpty()) enqueue(queue, list.get(0), node.depth + 1);
                continue;
            }
            if (obj instanceof Collection) {
                Iterator<?> it = ((Collection<?>) obj).iterator();
                if (it.hasNext()) enqueue(queue, it.next(), node.depth + 1);
                continue;
            }

            if (obj instanceof Context || obj instanceof View || obj instanceof ClassLoader
                    || obj instanceof Class || obj instanceof String || obj instanceof Number
                    || obj instanceof Boolean || obj instanceof Character || obj instanceof Enum) {
                continue;
            }
            if (node.depth >= MAX_REC_SCAN_DEPTH) continue;

            Class<?> cls = obj.getClass();
            Object unwrapped = tryUnwrapHolder(obj, cls);
            if (unwrapped != null && unwrapped != obj) {
                enqueue(queue, unwrapped, node.depth + 1);
            }

            String clsName = cls.getName();
            if (clsName.startsWith("java.") || clsName.startsWith("javax.")
                    || clsName.startsWith("android.")
                    || clsName.startsWith("dagger.")
                    || clsName.startsWith("com.google.")
                    || (clsName.startsWith("androidx.") && !clsName.startsWith("androidx.lifecycle."))) {
                continue;
            }

            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> ft = f.getType();
                    if (ft.isPrimitive() || ft == String.class || ft.isEnum()) continue;
                    try {
                        f.setAccessible(true);
                        enqueue(queue, f.get(obj), node.depth + 1);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        lastScanVisited = visited;
        return null;
    }

    private static void enqueue(java.util.ArrayDeque<ScanNode> queue, Object val, int depth) {
        if (val == null) return;
        if (val instanceof String || val instanceof Number || val instanceof Boolean
                || val instanceof Character || val instanceof Enum || val instanceof Class) {
            return;
        }
        queue.add(new ScanNode(val, depth));
    }

    /**
     * Desempacota holders sem depender de nome FQ (o R8 renomeia as interfaces):
     * qualquer `getValue()` público sem args (LiveData/StateFlow/Lazy ofuscados)
     * e `get()` de interfaces de um único método abstrato (Provider do Dagger).
     */
    private static Object tryUnwrapHolder(Object obj, Class<?> cls) {
        try {
            Method getValue = cls.getMethod("getValue");
            if (getValue.getReturnType() != Void.TYPE) {
                return getValue.invoke(obj);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (isSingleMethodProvider(cls)) {
                return cls.getMethod("get").invoke(obj);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isSingleMethodProvider(Class<?> cls) {
        for (Class<?> iface : allInterfaces(cls)) {
            Method[] methods = iface.getDeclaredMethods();
            int abstractCount = 0;
            boolean hasGet = false;
            for (Method m : methods) {
                if (Modifier.isAbstract(m.getModifiers())) {
                    abstractCount++;
                    if ("get".equals(m.getName()) && m.getParameterTypes().length == 0) {
                        hasGet = true;
                    }
                }
            }
            if (hasGet && abstractCount == 1) return true;
        }
        return false;
    }

    private static java.util.List<Class<?>> allInterfaces(Class<?> cls) {
        java.util.List<Class<?>> result = new java.util.ArrayList<>();
        java.util.IdentityHashMap<Class<?>, Boolean> seen = new IdentityHashMap<>();
        java.util.ArrayDeque<Class<?>> stack = new java.util.ArrayDeque<>();
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            for (Class<?> iface : c.getInterfaces()) stack.add(iface);
        }
        while (!stack.isEmpty()) {
            Class<?> iface = stack.poll();
            if (seen.put(iface, Boolean.TRUE) != null) continue;
            result.add(iface);
            for (Class<?> parent : iface.getInterfaces()) stack.add(parent);
        }
        return result;
    }

    private static String[] tryExtractRec(Object candidate) {
        try {
            Class<?> c = candidate.getClass();
            Method getType = c.getMethod("getType");
            if (!"com.tinder.library.recs.model.RecType".equals(getType.getReturnType().getName())) {
                return null;
            }
            Object recTypeVal = getType.invoke(candidate);
            if (recTypeVal == null) return null;
            String typeName = String.valueOf(recTypeVal).toUpperCase(Locale.ROOT);
            if (!typeName.contains("USER") && !typeName.contains("TOP_PICK")) {
                return null;
            }
            Method getId = c.getMethod("getId");
            Method getName = c.getMethod("getName");
            Object id = getId.invoke(candidate);
            Object name = getName.invoke(candidate);
            if (id instanceof String && !((String) id).isEmpty()
                    && name instanceof String && !((String) name).isEmpty()) {
                return new String[]{(String) id, (String) name};
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
