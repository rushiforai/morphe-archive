package app.morphe.extension.tinder.patches;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Proxy "typing -> read": enquanto o indicador de digitação do outro lado é
 * desenhado, as mensagens de saída daquela conversa passam a ser tratadas como
 * lidas. O estado é guardado por conversa e em disco, então fechar o app não
 * apaga o marcador; só o UnMatch (quando o app apaga a conversa) remove a
 * entrada.
 *
 * <p>O app atual não tem UI de read receipt; o footer do chat (`n13.a`) usa este
 * estado para mostrar "✓✓" nas mensagens de saída, e a lista de conversas usa o
 * mesmo estado para desenhar o selo na posição do "Your Turn".
 */
public final class TinderReadProxy {
    /** Margem aceita entre o horário da mensagem (servidor) e o horário local. */
    private static final long SKEW_MS = 120_000L;
    private static final int MAX_CONVERSATIONS = 256;

    private static final String PREFS_NAME = "morphe_tinder_read_proxy";

    /** id da conversa -> instante (epoch ms local) da última digitação observada. */
    private static final Map<String, Long> readAt = new LinkedHashMap<>();

    /** Evita gravar em disco a cada frame do "..." (o onDraw roda continuamente). */
    private static final long PERSIST_INTERVAL_MS = 5_000L;

    private static volatile SharedPreferences prefs;

    private static volatile long lastPersistAt;

    private static volatile String currentConversation;

    private static volatile boolean pendingRead;

    private TinderReadProxy() {
    }

    /**
     * Chamado no `onCreate` do Application: carrega o estado salvo e guarda um
     * contexto para as próximas gravações.
     */
    public static void attach(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        SharedPreferences stored = (app != null ? app : context)
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        synchronized (readAt) {
            if (prefs != null) {
                return;
            }
            readAt.clear();
            for (Map.Entry<String, ?> entry : stored.getAll().entrySet()) {
                Object value = entry.getValue();
                if (value instanceof Long) {
                    readAt.put(entry.getKey(), (Long) value);
                }
            }
        }
        prefs = stored;
    }

    public static void setCurrentConversation(String conversationId) {
        if (conversationId != null && !conversationId.isEmpty()) {
            currentConversation = conversationId;
        }
    }

    public static void markTypingDraw() {
        String conversation = currentConversation;
        if (conversation == null) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean first;
        synchronized (readAt) {
            first = !readAt.containsKey(conversation);
            readAt.put(conversation, now);
            if (readAt.size() > MAX_CONVERSATIONS) {
                readAt.remove(readAt.keySet().iterator().next());
            }
        }
        if (first || now - lastPersistAt >= PERSIST_INTERVAL_MS) {
            lastPersistAt = now;
            SharedPreferences stored = prefs;
            if (stored != null) {
                stored.edit().putLong(conversation, now).apply();
            }
        }
    }

    /**
     * Chamado no início do footer de cada mensagem. Decide se aquela mensagem
     * conta como lida. Uma mensagem de saída mais nova que a digitação observada
     * invalida o marcador: a confirmação valia para a mensagem anterior.
     */
    public static void noteMessage(long messageTimeMillis, boolean outbound) {
        String conversation = currentConversation;
        long readTime = 0L;
        if (conversation != null) {
            synchronized (readAt) {
                Long value = readAt.get(conversation);
                if (value != null) {
                    readTime = value;
                }
            }
        }
        if (readTime == 0L) {
            pendingRead = false;
            return;
        }
        if (outbound) {
            if (messageTimeMillis > readTime + SKEW_MS) {
                clear(conversation);
                pendingRead = false;
            } else {
                pendingRead = true;
            }
        } else {
            // Mensagem recebida não apaga o marcador: ele diz que a MINHA última
            // mensagem foi lida. A lista esconde o selo pelo "Your Turn".
            pendingRead = false;
        }
    }

    public static boolean read() {
        return pendingRead;
    }

    /**
     * Entrada do footer da mensagem (chamada com o objeto da mensagem).
     * Lê por reflexão os campos `m` (Instant) e `o` (SenderDirection) — mesmos
     * nomes nas builds 17.44.0 (`Ly6l;`) e 17.46.1 (`Ljxs;`) — porque o lexer de
     * smali inline do patcher 2.9 rejeita referências a classes curtas ofuscadas.
     *
     * @return a decisão de {@link #noteMessage}: true se a mensagem conta como lida.
     */
    public static boolean noteMessageFromFooter(Object message) {
        if (message == null) {
            pendingRead = false;
            return false;
        }
        try {
            Field timeField = message.getClass().getField("m");
            Object time = timeField.get(message);
            if (!(time instanceof Instant)) {
                pendingRead = false;
                return false;
            }
            Field dirField = message.getClass().getField("o");
            Object dir = dirField.get(message);
            boolean outbound = dir != null && "OUTBOUND".equals(String.valueOf(dir));
            noteMessage(((Instant) time).toEpochMilli(), outbound);
            return pendingRead;
        } catch (Throwable ignored) {
            pendingRead = false;
            return false;
        }
    }

    /** Estado persistido de uma conversa, consultado pela lista de conversas. */
    public static boolean isRead(String conversationId) {
        if (conversationId == null) {
            return false;
        }
        synchronized (readAt) {
            return readAt.containsKey(conversationId);
        }
    }

    /**
     * Linha da lista de conversas (`Lfyj;` -> `Lhyj;` -> id). Lido por reflexão
     * porque a extensão não compila contra as classes do app.
     */
    public static boolean isListRowRead(Object row) {
        if (row == null) {
            return false;
        }
        try {
            Object match = row.getClass().getField("a").get(row);
            if (match == null) {
                return false;
            }
            Object id = match.getClass().getField("a").get(match);
            return id instanceof String && isRead((String) id);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** O app confirmou o UnMatch e apagou a conversa. */
    public static void forget(String conversationId) {
        if (conversationId == null) {
            return;
        }
        clear(conversationId);
    }

    private static void clear(String conversationId) {
        boolean removed;
        synchronized (readAt) {
            removed = readAt.remove(conversationId) != null;
        }
        SharedPreferences stored = prefs;
        if (removed && stored != null) {
            stored.edit().remove(conversationId).apply();
        }
    }
}
