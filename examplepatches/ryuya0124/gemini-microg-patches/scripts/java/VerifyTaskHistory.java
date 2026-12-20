package app.geminipatch.extension;

import java.util.Collections;
import java.util.List;

// Keep the two native service shapes distinct. No account or network is used.
public final class VerifyTaskHistory {
    public interface Callback { void resumeWith(Object value); }
    public static final Object SUSPENDED = new Object();
    public static final class Page {
        public List<Object> rows = Collections.emptyList();
    }
    public static final class Goals {
        public List<Object> items = Collections.emptyList();
        public String next = "more";
    }
    public static final class Service {
        int compact, paged;
        boolean async;
        Callback pending;
        public Object list(int size, Callback callback) {
            if (size <= 0) throw new AssertionError();
            compact++;
            pending = callback;
            return async ? SUSPENDED : new Goals();
        }
        public Object list(int size, String token, int flags, String a, String b, Callback callback) {
            if (paged == 0 ? token != null : !"more".equals(token)) throw new AssertionError();
            paged++;
            return new Goals(); // Repeated tokens must stop pagination.
        }
    }
    public final Service service = new Service();
    final Page history = new Page();
    public Page fetch(String cursor, Object filter, Callback callback) { return history; }

    private void test(boolean compact, boolean async) throws Throwable {
        String config = "historyMethod=fetch,historyParameters=java.lang.String|java.lang.Object|" + Callback.class.getName()
                + ",continuationClass=" + Callback.class.getName() + ",suspendedClass=" + getClass().getName()
                + ",suspendedField=SUSPENDED,serviceField=service,serviceClass=" + Service.class.getName()
                + ",goalsMethod=list,historyPageClass=" + Page.class.getName() + ",failureClass=java.lang.Throwable"
                + ",goalsPageClass=" + Goals.class.getName() + ",goalsField=items,goalsTokenField=next,rowsField=rows"
                + (compact ? ",singleGoalsPage=true" : "");
        service.async = async;
        int[] deliveries = {0};
        Callback callback = value -> {
            if (value != history) throw new AssertionError();
            deliveries[0]++;
        };
        Object result = GeminiTaskHistory.load(this, new Object[]{null, null, callback}, config);
        if (result != (async ? SUSPENDED : history)) throw new AssertionError("Unexpected initial response");
        if (async) service.pending.resumeWith(new Goals());
        if (GeminiTaskHistory.load(this, new Object[]{"next", null, callback}, config) != history)
            throw new AssertionError("Existing history lost");
        if (service.compact != (compact ? 1 : 0) || service.paged != (compact ? 0 : 2)
                || deliveries[0] != (async ? 1 : 0)) throw new AssertionError("Duplicate or missing request");
    }
    public static void main(String[] args) throws Throwable {
        new VerifyTaskHistory().test(false, false);
        new VerifyTaskHistory().test(true, false);
        new VerifyTaskHistory().test(true, true);
        System.out.println("Task history checked for paged, single-page and suspended requests");
    }
}
