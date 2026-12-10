package app.morphe.extension.pinterest;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Extension do patch "Trash bubble on pin long press" (Pinterest 14.39 a 14.44).
 *
 * Independente de versão: PinService não é ofuscado e os tipos Action/Consumer do RxJava são
 * descobertos por reflexão (interface com run() / interface com accept(Object)).
 */
@SuppressWarnings("unused")
public final class TrashBubble {

    /** Pergunta antes de apagar (o Pinterest também pergunta no fluxo nativo). */
    private static final boolean REQUIRE_CONFIRMATION = true;

    private static final String PIN_SERVICE = "com.pinterest.repository.pin.PinService";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile Object pinService;

    /** Chamado no construtor do apresentador do long-press (Presenter, nome ofuscado muda por versão). */
    public static void setPinService(Object service) {
        if (service != null) pinService = service;
    }

    /**
     * Ordem em que o app reorganiza os itens do menu circular conforme a quantidade (índice = nº de itens).
     * final[i] = original[PERMS[n][i]]. Copiado do app (14.45); usado para recalcular a ordem com 1 item a mais.
     */
    private static final int[][] PERMS = {
            null, null,
            {1, 0},
            {1, 2, 0},
            {2, 1, 3, 0},
            {2, 3, 4, 1, 0},
            {3, 2, 4, 5, 1, 0},
    };

    /**
     * Chamado com a lista FINAL do menu (já ordenada pelo app) antes de ela ser mostrada.
     * Coloca o botão novo como o último dos itens originais, que é a posição logo depois da lupa.
     * Se a quantidade for inesperada, só adiciona no fim.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void place(List list, View item) {
        try {
            int n = list.size();
            if (n >= 2 && n <= 5) {
                int[] cur = PERMS[n];
                int[] next = PERMS[n + 1];
                Object[] original = new Object[n + 1];
                for (int i = 0; i < n; i++) original[cur[i]] = list.get(i);
                original[n] = item;
                for (int i = 0; i <= n; i++) {
                    Object v = original[next[i]];
                    if (i < n) list.set(i, v);
                    else list.add(v);
                }
                return;
            }
        } catch (Throwable ignored) {
            // cai para o plano B abaixo
        }
        try {
            list.add(item);
        } catch (Throwable ignored) {
            // lista imutável: o botão simplesmente não aparece
        }
    }

    /** Pin e apresentador do long-press atuais. O patch define antes de chamar bind(). */
    private static volatile Object ctxPin;
    private static volatile Object ctxPresenter;

    /**
     * Guarda o Pin e o apresentador do menu. Com isso a exclusão usa o repositório do próprio app,
     * que avisa as telas e faz o pin sumir da grade sem precisar atualizar.
     */
    public static void setDeleteContext(Object pin, Object presenter) {
        ctxPin = pin;
        ctxPresenter = presenter;
    }

    /**
     * Versões sem tabela de nomes (14.46+): acha o Pin atual nos campos do apresentador e devolve o id
     * dele se for um pin SEU; senão null. Lê pelos campos do modelo, identificados pela anotação do
     * Gson (@SerializedName("is_owned_by_viewer") e ("id")), que não muda com a ofuscação.
     */
    public static String prepare(Object presenter) {
        try {
            if (presenter == null) return null;
            for (Class<?> c = presenter.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> t = f.getType();
                    String tn = t.getName();
                    if (t.isPrimitive() || t.isArray() || tn.startsWith("java.") || tn.startsWith("android.")
                            || tn.startsWith("kotlin.")) {
                        continue;
                    }
                    f.setAccessible(true);
                    Object value = f.get(presenter);
                    if (value == null) continue;
                    Field owned = jsonField(value.getClass(), "is_owned_by_viewer");
                    Field id = jsonField(value.getClass(), "id");
                    if (owned == null || id == null) continue;
                    if (!Boolean.TRUE.equals(owned.get(value))) return null;
                    Object uid = id.get(value);
                    if (!(uid instanceof String)) return null;
                    setDeleteContext(value, presenter);
                    return (String) uid;
                }
            }
        } catch (Throwable ignored) {
            // Sem o pin não há botão; melhor isso do que quebrar o menu.
        }
        return null;
    }

    /** Campo cujo nome no JSON (anotação com value()) é igual a jsonName; procura também nas superclasses. */
    private static Field jsonField(Class<?> cls, String jsonName) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                for (Annotation a : f.getAnnotations()) {
                    try {
                        Method m = a.annotationType().getMethod("value");
                        m.setAccessible(true);
                        if (m.getReturnType() == String.class && jsonName.equals(m.invoke(a))) {
                            f.setAccessible(true);
                            return f;
                        }
                    } catch (Throwable ignored) {
                        // anotação sem value(): ignora
                    }
                }
            }
        }
        return null;
    }

    /** Id do texto "Excluir" do app (nomes de recurso são mantidos no APK). */
    public static int labelRes(Context ctx) {
        String pkg = ctx.getPackageName();
        int id = ctx.getResources().getIdentifier("delete_confirm", "string", pkg);
        if (id == 0) id = ctx.getResources().getIdentifier("delete", "string", pkg);
        if (id == 0) id = ctx.getResources().getIdentifier("delete", "string", "android");
        // Último recurso: qualquer texto válido evita travar o menu.
        return id != 0 ? id : android.R.string.cancel;
    }

    /** Chamado logo após o item da lixeira ser montado. */
    public static void bind(final View view, final String pinUid) {
        final boolean pt = "pt".equals(Locale.getDefault().getLanguage());
        // Pega e limpa o contexto: um long-press antigo nunca vaza para o próximo.
        final Object pin = ctxPin;
        final Object presenter = ctxPresenter;
        ctxPin = null;
        ctxPresenter = null;
        view.setContentDescription(pt ? "Excluir pin" : "Delete pin");
        view.setOnClickListener(v -> {
            final Context ctx = v.getContext();
            if (!REQUIRE_CONFIRMATION) {
                deletePin(ctx.getApplicationContext(), pinUid, pt, pin, presenter);
                return;
            }
            try {
                new AlertDialog.Builder(ctx)
                        .setMessage(pt ? "Excluir este pin salvo?" : "Delete this saved pin?")
                        .setPositiveButton(pt ? "Excluir" : "Delete",
                                (d, w) -> deletePin(ctx.getApplicationContext(), pinUid, pt, pin, presenter))
                        .setNegativeButton(pt ? "Cancelar" : "Cancel", null)
                        .show();
            } catch (Throwable t) {
                // Contexto sem janela: apaga direto.
                deletePin(ctx.getApplicationContext(), pinUid, pt, pin, presenter);
            }
        });
    }

    private static void deletePin(final Context appCtx, final String uid, final boolean pt,
                                  final Object pin, final Object presenter) {
        if (uid == null) {
            toast(appCtx, pt ? "Não foi possível excluir o pin" : "Could not delete pin");
            return;
        }
        // Mesma thread principal que o app usa: o repositório já cuida das threads e avisa a tela.
        MAIN.post(() -> {
            // 1) Caminho do app: repositório de pins (remove do servidor, do cache e da grade).
            if (deleteViaRepository(appCtx, uid, pt, pin, presenter)) return;
            // 2) Plano B: chamada direta ao servidor (o pin só some da tela ao atualizar).
            deleteViaService(appCtx, uid, pt);
        });
    }

    // ---------------------------------------------------------------- repositório do app

    /** Repositório achado por reflexão + método de exclusão dele. */
    private static final class Repo {
        final Object repo;
        final Method delete;

        Repo(Object repo, Method delete) {
            this.repo = repo;
            this.delete = delete;
        }
    }

    private static boolean deleteViaRepository(final Context appCtx, final String uid, final boolean pt,
                                               final Object pin, final Object presenter) {
        try {
            if (pin == null || presenter == null) return false;
            Repo found = findRepository(presenter, pin.getClass());
            if (found == null) return false;

            Object params = newDeleteParams(found.repo.getClass(), found.delete.getParameterTypes()[0], uid);
            if (params == null) return false;

            Object completable = found.delete.invoke(found.repo, params, pin);
            if (completable == null) return false;
            subscribe(completable,
                    () -> toast(appCtx, pt ? "Pin excluído" : "Pin deleted"),
                    () -> toast(appCtx, pt ? "Falha ao excluir o pin" : "Failed to delete pin"));
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Procura (a partir do apresentador, até 2 níveis de campos) o repositório de pins:
     * objeto com um método "excluir(parâmetros, modelo)" que devolve um Completable e que
     * tem o PinService na cadeia dele (isso o distingue do repositório de boards).
     */
    private static Repo findRepository(Object root, Class<?> pinClass) {
        ArrayDeque<Object[]> queue = new ArrayDeque<>();
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        queue.add(new Object[]{root, 0});
        int budget = 400;
        while (!queue.isEmpty() && budget-- > 0) {
            Object[] e = queue.poll();
            Object o = e[0];
            int depth = (Integer) e[1];
            if (o == null || !seen.add(o)) continue;

            Method m = findDeleteMethod(o.getClass(), pinClass);
            if (m != null && hasField(o, PIN_SERVICE, 3)) return new Repo(o, m);
            if (depth >= 2) continue;

            for (Object child : fieldValues(o)) queue.add(new Object[]{child, depth + 1});
        }
        return null;
    }

    /** Único método público não estático (A, B) -> Completable em que B aceita o Pin. */
    private static Method findDeleteMethod(Class<?> cls, Class<?> pinClass) {
        Method found = null;
        try {
            for (Method m : cls.getMethods()) {
                if (Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] p = m.getParameterTypes();
                if (p.length != 2 || p[0].isPrimitive() || p[1].isPrimitive()) continue;
                if (!p[1].isAssignableFrom(pinClass)) continue;
                if (findSubscribe(m.getReturnType()) == null) continue;
                if (found != null) return null; // ambíguo: não arrisca
                found = m;
            }
            if (found != null) found.setAccessible(true);
        } catch (Throwable t) {
            return null;
        }
        return found;
    }

    /** Cria o objeto de parâmetros (classe concreta com construtor (String)) que o repositório usa. */
    private static Object newDeleteParams(Class<?> repoClass, Class<?> paramBase, String uid) {
        try {
            Map<Class<?>, Integer> counts = new HashMap<>();
            for (Method m : repoClass.getMethods()) {
                for (Class<?> p : m.getParameterTypes()) {
                    if (p.isPrimitive() || p.isInterface() || Modifier.isAbstract(p.getModifiers())) continue;
                    if (!paramBase.isAssignableFrom(p)) continue;
                    Integer c = counts.get(p);
                    counts.put(p, c == null ? 1 : c + 1);
                }
            }
            Class<?> best = null;
            int bestCount = 0;
            for (Map.Entry<Class<?>, Integer> en : counts.entrySet()) {
                if (en.getValue() > bestCount && hasStringCtor(en.getKey())) {
                    best = en.getKey();
                    bestCount = en.getValue();
                }
            }
            if (best == null) return null;
            Constructor<?> ctor = best.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(uid);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean hasStringCtor(Class<?> c) {
        try {
            c.getDeclaredConstructor(String.class);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** true se o objeto (ou algo dentro dele, até "depth" níveis) tem um campo do tipo indicado. */
    private static boolean hasField(Object root, String typeName, int depth) {
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        ArrayDeque<Object[]> queue = new ArrayDeque<>();
        queue.add(new Object[]{root, 0});
        int budget = 200;
        while (!queue.isEmpty() && budget-- > 0) {
            Object[] e = queue.poll();
            Object o = e[0];
            int d = (Integer) e[1];
            if (o == null || !seen.add(o)) continue;
            for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (f.getType().getName().equals(typeName)) return true;
                }
            }
            if (d >= depth) continue;
            for (Object child : fieldValues(o)) queue.add(new Object[]{child, d + 1});
        }
        return false;
    }

    /** Valores dos campos de instância (só objetos do app; ignora java/android/kotlin). */
    private static List<Object> fieldValues(Object o) {
        List<Object> out = new ArrayList<>();
        for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                String tn = f.getType().getName();
                if (tn.startsWith("java.") || tn.startsWith("android.") || tn.startsWith("kotlin.")
                        || tn.startsWith("[")) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(o);
                    if (v != null) out.add(v);
                } catch (Throwable ignored) {
                    // campo inacessível: pula
                }
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- plano B: PinService direto

    private static void deleteViaService(final Context appCtx, final String uid, final boolean pt) {
        final Object service = pinService;
        if (service == null) {
            toast(appCtx, pt ? "Não foi possível excluir o pin" : "Could not delete pin");
            return;
        }
        // Retrofit/RxJava executa na thread que assina: usar thread própria evita
        // NetworkOnMainThreadException.
        new Thread(() -> {
            try {
                Class<?> iface = Class.forName(PIN_SERVICE);
                Object completable = iface.getMethod("deletePin", String.class, String.class)
                        .invoke(service, uid, "");
                subscribe(completable,
                        () -> toast(appCtx, pt ? "Pin excluído. Atualize a tela para ele sumir."
                                : "Pin deleted. Refresh to remove it from the screen."),
                        () -> toast(appCtx, pt ? "Falha ao excluir o pin" : "Failed to delete pin"));
            } catch (Throwable t) {
                toast(appCtx, pt ? "Falha ao excluir o pin" : "Failed to delete pin");
            }
        }, "morphe-delete-pin").start();
    }

    // ---------------------------------------------------------------- RxJava por reflexão

    /** Acha subscribe(Action, Consumer) sem depender de nomes ofuscados. */
    private static Method findSubscribe(Class<?> completableClass) {
        for (Method m : completableClass.getMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && m.getReturnType() != void.class
                    && hasSingleMethod(p[0], "run", 0)
                    && hasSingleMethod(p[1], "accept", 1)) {
                return m;
            }
        }
        return null;
    }

    private static void subscribe(Object completable, Runnable onComplete, Runnable onError)
            throws Exception {
        Method subscribe = findSubscribe(completable.getClass());
        if (subscribe == null) throw new NoSuchMethodException("subscribe(Action, Consumer)");
        Class<?> actionI = subscribe.getParameterTypes()[0];
        Class<?> consumerI = subscribe.getParameterTypes()[1];
        ClassLoader cl = actionI.getClassLoader();
        Object ok = Proxy.newProxyInstance(cl, new Class<?>[]{actionI}, handler(onComplete));
        Object fail = Proxy.newProxyInstance(cl, new Class<?>[]{consumerI}, handler(onError));
        subscribe.invoke(completable, ok, fail);
    }

    private static boolean hasSingleMethod(Class<?> c, String name, int paramCount) {
        if (!c.isInterface()) return false;
        Method[] ms = c.getDeclaredMethods();
        return ms.length == 1 && ms[0].getName().equals(name)
                && ms[0].getParameterTypes().length == paramCount;
    }

    private static InvocationHandler handler(final Runnable callback) {
        return (proxy, method, args) -> {
            String n = method.getName();
            if (n.equals("run") || n.equals("accept")) {
                callback.run();
                return null;
            }
            if (n.equals("hashCode")) return System.identityHashCode(proxy);
            if (n.equals("equals")) return proxy == args[0];
            if (n.equals("toString")) return "MorpheTrashProxy";
            return null;
        };
    }

    private static void toast(final Context ctx, final String msg) {
        MAIN.post(() -> Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show());
    }

    private TrashBubble() {}
}
