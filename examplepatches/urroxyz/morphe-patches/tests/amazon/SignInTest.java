import android.app.Application;
import android.content.Context;
import android.content.Intent;
import org.json.JSONObject;
import xyz.urro.amazon.SignIn;

public final class SignInTest {
    private static void same(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) throw new AssertionError("expected " + expected + ", got " + actual);
    }

    public static void main(String[] args) throws Exception {
        String original = "shop.original", copy = "shop.copy";
        for (String process : new String[] {copy, copy + ":background"}) {
            Application.process = process;
            JSONObject json = new JSONObject();
            SignIn.put(json, "app_name", copy);
            SignIn.putOpt(json, "package", copy);
            SignIn.put(json, "token_app_id", "other.app");
            SignIn.put(json, "device_serial", copy);
            SignIn.put(json, "count", 3);
            SignIn.putOpt(json, "appType", null);
            same(original, json.get("app_name"));
            same(original, json.get("package"));
            same("other.app", json.get("token_app_id"));
            same(copy, json.get("device_serial"));
            same(3, json.get("count"));
            same(false, json.has("appType"));
            same(original, SignIn.field("app_name", copy));
            same(copy, SignIn.field("url", copy));
            same(null, SignIn.field("app_name", (String) null));
            same(original, SignIn.reportedName(copy));
        }
        // Not renamed: nothing changes.
        Application.process = original;
        same(original, SignIn.field("app_name", original));
        same(copy, SignIn.field("app_name", copy));

        Context context = new Context();
        String permission = "com.amazon.account.changed", renamed = copy + "_" + permission;
        context.packages.info.requestedPermissions = new String[] {"x" + permission, renamed};
        SignIn.sendBroadcast(context, new Intent(), permission);
        same(permission, context.sentTo); // nothing suitable is held, so the original restriction stays
        context.granted.add("x" + permission);
        SignIn.sendBroadcast(context, new Intent(), permission);
        same(permission, context.sentTo);
        context.granted.add(renamed);
        SignIn.sendOrderedBroadcast(context, new Intent(), permission, null, null, 0, null, null);
        same(renamed, context.sentTo);
        context.granted.add(permission);
        SignIn.sendBroadcastAsUser(context, new Intent(), null, permission);
        same(permission, context.sentTo);
        SignIn.sendBroadcast(context, new Intent(), null);
        same(null, context.sentTo);
        System.out.println("PASS: Amazon sign-in identity");
    }
}
