import android.os.Looper;
import dalvik.system.DexClassLoader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

// Run the injected receivers on synthetic messages. Never access saved chats.
public final class ConversationProbe {
    private static ClassLoader loader;
    private static boolean baseline;

    private static Object blank(String name) throws Exception {
        Constructor<?> constructor = loader.loadClass(name).getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static void test(String owner, String response, String field, int bit, String title,
                             String body, int behavior, boolean update) throws Exception {
        Object input = blank(response);
        Object warning = blank("hbtr");
        Class<?> type = input.getClass();
        warning.getClass().getField("c").set(warning, title);
        warning.getClass().getField("d").set(warning, body);
        warning.getClass().getField("h").setInt(warning, behavior);
        type.getField("b").setInt(input, bit);
        type.getField(field).set(input, warning);
        Method helper = loader.loadClass(owner).getDeclaredMethod("morpheFilterConversationUpdate", Object.class);
        helper.setAccessible(true);
        Object result = helper.invoke(null, input);
        boolean removed = type.getField("b").getInt(result) == 0 && type.getField(field).get(result) == null;
        if (removed != update || (!update && input != result)
                || type.getField("b").getInt(input) != bit || type.getField(field).get(input) != warning) {
            throw new AssertionError(response + "." + field + " expected removal=" + update + " got=" + removed);
        }
    }

    public static void main(String[] args) throws Exception {
        Looper.prepareMainLooper();
        loader = new DexClassLoader(args[0], args[1], null, ConversationProbe.class.getClassLoader());
        baseline = args[2].equals("baseline");
        String title = "Update required for this chat";
        String body = "This chat was created in a newer version of Gemini. To continue chatting, update the app.";
        for (String field : new String[]{"d", "p", "q"}) {
            String owner = field.equals("d") ? "atsk" : "anag";
            String response = field.equals("d") ? "gyzk" : "gyxx";
            int bit = field.equals("d") ? 1 : field.equals("p") ? 512 : 1024;
            test(owner, response, field, bit, title, body, 1, !baseline);
            test(owner, response, field, bit, "Conversation requires an update",
                    "This conversation was created with a newer version of Gemini.", 1, true);
            test(owner, response, field, bit, "会話するには更新が必要です",
                    "この会話は新しいバージョンの Gemini を使用して作成されました。", 1, true);
            test(owner, response, field, bit, title, body, 2, false);
            test(owner, response, field, bit, title, "This action is unavailable.", 1, false);
            test(owner, response, field, bit, "Can't open on mobile", body, 1, false);
        }
        System.out.println("PASS " + args[3] + " " + args[2]);
    }
}
