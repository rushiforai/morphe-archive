package app.morphe.extension.morphemanager;

import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Apoio dos patches do Morphe Manager (tela inicial).
 *
 * Tudo aqui é Java puro: o Compose e o Kotlin do app são acessados por reflexão, para que a
 * extensão não precise de nenhuma dependência extra para compilar.
 */
@SuppressWarnings("unused")
public final class ManagerAlerts {

    private static final String TAG = "MorpheManagerAlerts";

    /** Quantos pixels de rolagem contam como "saiu do topo" antes de esconder os alertas. */
    private static final int SCROLL_THRESHOLD_PX = 24;

    private static final Object LOCK = new Object();

    // ------------------------------------------------------------------
    // Avisos "metadados de patches não encontrados" (botão de alerta)
    // ------------------------------------------------------------------

    /** Uma mensagem guardada para ser mostrada só quando o usuário tocar no botão de alerta. */
    private static final class Pending {
        final Object messages;
        final int resId;
        final Object[] args;
        final String key;

        Pending(Object messages, int resId, Object[] args, String key) {
            this.messages = messages;
            this.resId = resId;
            this.args = args;
            this.key = key;
        }
    }

    private static final List<Pending> PENDING = new ArrayList<>();

    /** MutableIntState do Compose; é ele que faz o cabeçalho atualizar o contador sozinho. */
    private static Object countState;
    private static Method readCount;
    private static Method writeCount;
    private static boolean countStateFailed;

    /**
     * Substitui a chamada que mostrava a mensagem na hora: em vez de aparecer, ela fica guardada.
     * Mensagens idênticas não são contadas duas vezes (o app repete o aviso a cada atualização).
     */
    public static void capture(Object messages, int resId, Object[] args) {
        String key = resId + Arrays.deepToString(args);
        synchronized (LOCK) {
            for (Pending pending : PENDING) {
                if (pending.key.equals(key)) return;
            }
            PENDING.add(new Pending(messages, resId, args, key));
            publishCount();
        }
    }

    /** Número de avisos guardados. Lido dentro do Compose, então o cabeçalho acompanha mudanças. */
    public static int getCount() {
        Object state = ensureCountState();
        if (state != null) {
            try {
                return (Integer) readCount.invoke(state);
            } catch (Throwable t) {
                Log.w(TAG, "Falha ao ler o contador", t);
            }
        }
        synchronized (LOCK) {
            return PENDING.size();
        }
    }

    /** Texto de acessibilidade do botão de alerta. */
    public static String describe(int count) {
        return count == 1 ? "1 source warning" : count + " source warnings";
    }

    /** Toque no botão de alerta: mostra as mensagens guardadas do jeito original e zera o contador. */
    public static void onWarningClick() {
        List<Pending> toShow;
        synchronized (LOCK) {
            toShow = new ArrayList<>(PENDING);
            PENDING.clear();
            publishCount();
        }
        for (Pending pending : toShow) {
            try {
                Method show = pending.messages.getClass()
                        .getMethod("showIfInForeground", int.class, Object[].class);
                show.invoke(pending.messages, pending.resId, pending.args);
            } catch (Throwable t) {
                Log.w(TAG, "Falha ao mostrar a mensagem guardada", t);
            }
        }
    }

    private static Object ensureCountState() {
        synchronized (LOCK) {
            if (countState != null || countStateFailed) return countState;
            try {
                Class<?> stateKt = Class.forName("androidx.compose.runtime.SnapshotIntStateKt");
                Object state = stateKt.getMethod("mutableIntStateOf", int.class).invoke(null, PENDING.size());
                readCount = Class.forName("androidx.compose.runtime.IntState").getMethod("getIntValue");
                writeCount = Class.forName("androidx.compose.runtime.MutableIntState")
                        .getMethod("setIntValue", int.class);
                countState = state;
            } catch (Throwable t) {
                countStateFailed = true;
                Log.w(TAG, "Não foi possível criar o contador observável", t);
            }
            return countState;
        }
    }

    /** Deve ser chamado com LOCK já segurado. */
    private static void publishCount() {
        Object state = ensureCountState();
        if (state == null) return;
        try {
            writeCount.invoke(state, PENDING.size());
        } catch (Throwable t) {
            Log.w(TAG, "Falha ao atualizar o contador", t);
        }
    }

    // ------------------------------------------------------------------
    // Alertas escondidos ao rolar a lista de apps
    // ------------------------------------------------------------------

    private static Object listState;
    private static Object scrolledAwayState;
    private static Method readStateValue;

    /** Chamado quando o Manager cria o estado da lista de apps. */
    public static void setListState(Object state) {
        synchronized (LOCK) {
            if (state == listState) return;
            listState = state;
            scrolledAwayState = null;
        }
    }

    /**
     * true quando a lista de apps saiu do topo. Usa um derivedStateOf do Compose para que quem lê
     * só seja recomposto na hora em que o valor muda, e não a cada pixel rolado.
     */
    public static boolean isScrolledAway() {
        Object derived = ensureScrolledAwayState();
        if (derived == null) return false;
        try {
            return Boolean.TRUE.equals(readStateValue.invoke(derived));
        } catch (Throwable t) {
            Log.w(TAG, "Falha ao ler a posição da lista", t);
            return false;
        }
    }

    private static Object lastHeightCallback;
    private static Object lastHeightCallbackWrapper;

    /**
     * Embrulha o callback `onHeightChange` da pilha de alertas. Enquanto a lista está rolada, ele
     * deixa de repassar a nova altura: assim o espaço reservado no topo não encolhe no meio da
     * rolagem e o conteúdo não dá um salto. Guarda o último embrulho para o Compose ver sempre o
     * mesmo objeto (um objeto novo a cada recomposição impediria o app de pular recomposições).
     */
    public static Object wrapHeightCallback(final Object original) {
        if (original == null) return null;
        synchronized (LOCK) {
            if (original == lastHeightCallback) return lastHeightCallbackWrapper;
        }
        try {
            Class<?> function1 = Class.forName("kotlin.jvm.functions.Function1");
            final Object unit = Class.forName("kotlin.Unit").getField("INSTANCE").get(null);
            Object wrapper = Proxy.newProxyInstance(
                    function1.getClassLoader(), new Class<?>[]{function1}, new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                            switch (method.getName()) {
                                case "invoke":
                                    if (isScrolledAway()) return unit;
                                    try {
                                        return method.invoke(original, args);
                                    } catch (InvocationTargetException e) {
                                        throw e.getCause();
                                    }
                                case "hashCode":
                                    return System.identityHashCode(proxy);
                                case "equals":
                                    return proxy == args[0];
                                default:
                                    return "HeightCallback";
                            }
                        }
                    });
            synchronized (LOCK) {
                lastHeightCallback = original;
                lastHeightCallbackWrapper = wrapper;
            }
            return wrapper;
        } catch (Throwable t) {
            Log.w(TAG, "Não foi possível embrulhar o callback de altura", t);
            return original;
        }
    }

    private static Object ensureScrolledAwayState() {
        final Object list;
        synchronized (LOCK) {
            if (listState == null) return null;
            if (scrolledAwayState != null) return scrolledAwayState;
            list = listState;
        }
        try {
            final Method firstIndex = list.getClass().getMethod("getFirstVisibleItemIndex");
            final Method firstOffset = list.getClass().getMethod("getFirstVisibleItemScrollOffset");

            Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0");
            InvocationHandler calculation = new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                    switch (method.getName()) {
                        case "invoke":
                            int index = (Integer) firstIndex.invoke(list);
                            int offset = (Integer) firstOffset.invoke(list);
                            return index > 0 || offset > SCROLL_THRESHOLD_PX;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return "ScrolledAway";
                    }
                }
            };
            Object function = Proxy.newProxyInstance(
                    function0.getClassLoader(), new Class<?>[]{function0}, calculation);

            Object derived = Class.forName("androidx.compose.runtime.SnapshotStateKt")
                    .getMethod("derivedStateOf", function0)
                    .invoke(null, function);
            readStateValue = Class.forName("androidx.compose.runtime.State").getMethod("getValue");

            synchronized (LOCK) {
                if (listState == list) scrolledAwayState = derived;
            }
            return derived;
        } catch (Throwable t) {
            Log.w(TAG, "Não foi possível observar a rolagem", t);
            return null;
        }
    }
}
