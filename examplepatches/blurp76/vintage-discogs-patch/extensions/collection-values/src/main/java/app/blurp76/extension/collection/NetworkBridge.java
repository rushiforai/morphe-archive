package app.blurp76.extension.collection;

import android.content.Context;
import java.io.IOException;

public final class NetworkBridge {
    private NetworkBridge() {}

    public static String post(Context context, int userId, String request) throws IOException {
        throw new AssertionError("Network bridge was not patched");
    }

    public static boolean isCancelled(Context context) {
        throw new AssertionError("Network bridge was not patched");
    }
}
