package app.voidhack.extension.applemusic.canvas;

import android.content.Context;
import java.util.HashMap;
import java.util.Map;

/** Tra id tài nguyên theo tên có nhớ lại: getIdentifier rất chậm nếu gọi mỗi khung hình. */
final class Ids {
    private static final Map<String, Integer> CACHE = new HashMap<>();

    private Ids() {}

    static int of(Context context, String name) {
        Integer id = CACHE.get(name);
        if (id == null) {
            id = context.getResources().getIdentifier(name, "id", context.getPackageName());
            // Chưa tìm thấy thì không nhớ, vì layout khác có thể có id này sau.
            if (id != 0) CACHE.put(name, id);
        }
        return id;
    }
}
