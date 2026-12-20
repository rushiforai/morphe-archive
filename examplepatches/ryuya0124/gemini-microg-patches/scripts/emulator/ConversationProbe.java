import android.os.Looper;
import dalvik.system.DexClassLoader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.json.JSONArray;
import org.json.JSONObject;

// Run the injected receivers on synthetic messages. Never access saved chats.
public final class ConversationProbe {
    private static ClassLoader loader;
    private static JSONObject fields;
    private static int cases;

    private static String binaryName(String descriptor) {
        return descriptor.substring(1, descriptor.indexOf(';')).replace('/', '.');
    }

    private static Object blank(String descriptor) throws Exception {
        Constructor<?> constructor = loader.loadClass(binaryName(descriptor)).getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    // Serialize only the nested button fields. The target APK's own protobuf parser
    // populates the obfuscated types, presence bits and Web oneof for each version.
    private static byte[] message(int field, byte[] bytes) {
        if (bytes.length >= 16384) throw new AssertionError("Oversized fixture");
        byte[] out = new byte[bytes.length + (bytes.length < 128 ? 2 : 3)];
        out[0] = (byte) (field * 8 + 2);
        out[1] = (byte) (bytes.length < 128 ? bytes.length : (bytes.length & 127) | 128);
        if (bytes.length >= 128) out[2] = (byte) (bytes.length >> 7);
        System.arraycopy(bytes, 0, out, out.length - bytes.length, bytes.length);
        return out;
    }

    private static byte[] button(int field, String url) {
        byte[] web = message(1, url.getBytes(StandardCharsets.UTF_8));
        return message(field, message(2, message(2, web)));
    }

    private static Object addActions(Object warning, byte[][] actions) throws Exception {
        Object builder = warning.getClass().getMethod("toBuilder").invoke(warning);
        Method merge = builder.getClass().getMethod("mergeFrom", byte[].class, int.class, int.class);
        for (byte[] action : actions) merge.invoke(builder, action, 0, action.length);
        return builder.getClass().getMethod("build").invoke(builder);
    }

    private static void test(String owner, String response, String field, int bit, String title,
                             String body, int behavior, boolean update, byte[]... actions) throws Exception {
        Object input = blank(response);
        Object warning = blank(fields.getString("warningType"));
        if (actions.length != 0) warning = addActions(warning, actions);
        Class<?> type = input.getClass();
        warning.getClass().getField(fields.getString("warningTitle")).set(warning, title);
        warning.getClass().getField(fields.getString("warningBody")).set(warning, body);
        warning.getClass().getField(fields.getString("warningBehavior")).setInt(warning, behavior);
        String presence = fields.getString("presenceField");
        type.getField(presence).setInt(input, bit);
        type.getField(field).set(input, warning);
        Method helper = loader.loadClass(binaryName(owner)).getDeclaredMethod("morpheFilterConversationUpdate", Object.class);
        helper.setAccessible(true);
        Object result = helper.invoke(null, input);
        boolean removed = type.getField(presence).getInt(result) == 0 && type.getField(field).get(result) == null;
        if (removed != update || (!update && input != result)
                || type.getField(presence).getInt(input) != bit || type.getField(field).get(input) != warning) {
            throw new AssertionError(response + "." + field + " case=" + cases
                    + " expected removal=" + update + " got=" + removed);
        }
        cases++;
    }

    private static void exercise(String owner, String response, String field, int bit, String stage) throws Exception {
        String title = "Update required for this chat";
        String body = "This chat was created in a newer version of Gemini. To continue chatting, update the app.";
        test(owner, response, field, bit, title, body, 1, !stage.equals("baseline"));
        test(owner, response, field, bit, "Conversation requires an update",
                "This conversation was created with a newer version of Gemini.", 1, true);
        test(owner, response, field, bit, "会話するには更新が必要です",
                "この会話は新しいバージョンの Gemini を使用して作成されました。", 1, true);
        test(owner, response, field, bit, title, body, 2, false);
        test(owner, response, field, bit, title, "This action is unavailable.", 1, false);
        test(owner, response, field, bit, "Can't open on mobile", body, 1, false);
        test(owner, response, field, bit, "Can't open on mobile",
                "To view or edit this conversation, go to the Gemini web app or update your app.", 1, false);

        // Issue #16. The surrounding app UI may be English while the notice is in Hebrew.
        String heTitle = "צריך עדכון בשביל השיחה הזאת";
        String heBody = "השיחה הזו נוצרה בגרסה חדשה יותר של Gemini. כדי להמשיך בשיחה, צריך לעדכן את האפליקציה.";
        boolean hebrew = stage.equals("fixed") || stage.equals("hebrew");
        test(owner, response, field, bit, heTitle, heBody, 1, hebrew);
        test(owner, response, field, bit, "\u200f" + heTitle + "\u200f",
                heBody.replace("של Gemini", "של\u00a0\u2066Gemini\u2069").replace("יותר ", "יותר\n"), 1, hebrew);
        test(owner, response, field, bit, heTitle, heBody, 2, false);
        test(owner, response, field, bit, heTitle, "כדי להמשיך בשיחה, צריך לעדכן את האפליקציה.", 1, false);
        test(owner, response, field, bit, "Can't open on mobile", heBody, 1, false);
        test(owner, response, field, bit, heTitle, body, 1, false);

        boolean current = stage.equals("fixed");
        String[][] samples = {
            {"이 채팅을 계속하려면 업데이트가 필요합니다", "이 채팅은 최신 버전의 Gemini에서 생성되었습니다."},
            {"Für diesen Chat ist ein Update erforderlich", "Dieser Chat wurde mit einer neueren Version von Gemini erstellt."},
            {"Se requiere una actualización para este chat", "Este chat se creó en una versión más reciente de Gemini."},
            {"Mise à jour requise pour cette discussion", "Cette discussion a été créée dans une version plus récente de Gemini."},
            {"此对话需要更新", "此对话是在较新版本的 Gemini 中创建的。"},
            {"يجب تحديث التطبيق لمواصلة هذه المحادثة", "تم إنشاء هذه المحادثة في إصدار أحدث من Gemini."}
        };
        for (String[] sample : samples) {
            test(owner, response, field, bit, sample[0], sample[1], 1, current);
            test(owner, response, field, bit, sample[0], "Unrelated notice.", 1, false);
        }
        test(owner, response, field, bit, samples[5][0], samples[5][1].replace("Gemini", "\u2066Gemini\u2069"), 1, current);
        test(owner, response, field, bit, samples[4][0], samples[4][1].replace(" ", ""), 1, current);

        String store = "https://play.google.com/store/apps/details?id=";
        String pkg = "com.google.android.apps.bard";
        String market = "market://details?id=com.google.android.googlequicksearchbox";
        byte[] single = button(3, store + pkg);
        // Same visible thread / hidden composer, without a matchable title or body.
        test(owner, response, field, bit, "?", "!", 1, current, single);
        test(owner, response, field, bit, "?", "!", 1, current, button(3, market));
        test(owner, response, field, bit, "?", "!", 1, current, button(3, store + "com.google.android.googlequicksearchbox"));
        test(owner, response, field, bit, "?", "!", 1, current, button(3, "market://details?id=" + pkg));
        test(owner, response, field, bit, "?", "!", 1, current, button(3, store + pkg + "&hl=el"));
        test(owner, response, field, bit, "?", "!", 1, false);
        for (int other : new int[]{0, 2, 3, 4}) test(owner, response, field, bit, "?", "!", other, false, single);
        test(owner, response, field, bit, "Can't open on mobile",
                "To view or edit this conversation, go to the Gemini web app or update your app.", 1, false, single);
        for (String other : new String[]{store + "com.android.vending", store + pkg + ".other",
                market + ".morphe", store + pkg + ".morphe",
                store + pkg + "&id=com.example", "https://play.google.com.example/store/apps/details?id=" + pkg,
                "https://play.google.com@example.com/store/apps/details?id=" + pkg,
                "https://example.com/?redirect=" + store + pkg, "market://search?id=" + pkg,
                "https://gemini.google.com/app", "bad uri"}) {
            test(owner, response, field, bit, "?", "!", 1, false, button(3, other));
        }
        test(owner, response, field, bit, "?", "!", 1, false, single, message(5, new byte[0]));
        if (fields.getString("warningTitle").equals("c")) {
            byte[] repeated = button(6, market);
            test(owner, response, field, bit, "?", "!", 1, current, repeated);
            test(owner, response, field, bit, "?", "!", 1, false, single, repeated);
            test(owner, response, field, bit, "?", "!", 1, false, repeated, repeated);
        }
    }

    public static void main(String[] args) throws Exception {
        Looper.prepareMainLooper();
        loader = new DexClassLoader(args[0], args[1], null, ConversationProbe.class.getClassLoader());
        JSONObject profile = new JSONObject(new String(Files.readAllBytes(Paths.get(args[1], "profile.json")),
                StandardCharsets.UTF_8));
        JSONObject hook = profile.getJSONObject("hooks").getJSONObject("CONVERSATION_UPDATE_WARNING");
        fields = hook.getJSONObject("values");
        JSONObject bits = hook.getJSONObject("integers");
        exercise(hook.getString("className"), fields.getString("historyResponse"),
                fields.getString("historyWarningFields"), bits.getInt("historyPresence"), args[2]);
        JSONArray owners = hook.getJSONArray("methodSignatures");
        if (owners.length() == 0) throw new AssertionError("Missing reply wrapper");
        String[] replies = fields.getString("replyWarningFields").split(",");
        for (int i = 0; i < owners.length(); i++) {
            String owner = owners.getString(i);
            exercise(owner, fields.getString("replyResponse"), replies[0], bits.getInt("replyPresence"), args[2]);
            exercise(owner, fields.getString("replyResponse"), replies[1], bits.getInt("replyThreadPresence"), args[2]);
        }
        System.out.println("Verified " + cases + " cases, " + owners.length() + " reply wrapper(s)");
        System.out.println("PASS " + args[3] + " " + args[2]);
    }
}
