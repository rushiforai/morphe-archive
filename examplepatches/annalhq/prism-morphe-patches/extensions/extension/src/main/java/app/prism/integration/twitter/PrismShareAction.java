package app.prism.integration.twitter;

import android.content.Context;
import java.util.List;
import java.util.regex.Pattern;
import kotlin.jvm.functions.Function0;

/** Carries a post's Prism action with NewX's normal share-sheet dismiss callback. */
public final class PrismShareAction implements Function0<Object> {
    private static final Pattern POST_URL = Pattern.compile(
            "https://x\\.com/([A-Za-z0-9_]{1,15})/status/([1-9][0-9]{0,18})");
    private final Function0<?> dismiss;
    private final Function0<?> save;

    private PrismShareAction(Function0<?> dismiss, Function0<?> save) {
        this.dismiss = dismiss;
        this.save = save;
    }

    public static Function0<?> wrap(Function0<?> dismiss, Context context, String permalink, String displayName,
            Object unit) {
        if (dismiss == null || context == null || permalink == null) return dismiss;
        var post = POST_URL.matcher(permalink);
        if (!post.matches() || post.group(1).equalsIgnoreCase("unavailable")) return dismiss;

        String author = post.group(1);
        if (author.equals("i")) author = null;
        var action = PrismInlineAction.create(context, post.group(2), author, displayName, unit);
        return new PrismShareAction(dismiss, action);
    }

    @Override
    public Object invoke() {
        return dismiss.invoke();
    }

    public static void addToSheet(List<Object> entries, String shareUrl, Function0<?> dismiss, Object composer) {
        if (shareUrl == null || shareUrl.isEmpty() || !(dismiss instanceof PrismShareAction prism)) return;
        entries.add(createEntry(prism.save, prism.dismiss, composer));
    }

    // Bound to the native NewX share action factory by the share-menu patch.
    private static Object createEntry(Function0<?> save, Function0<?> dismiss, Object composer) {
        throw new IllegalStateException("NewX share action bridge is unavailable.");
    }

    public static Function0<?> bindDismiss(Function0<?> dismiss, Context context, Object post) {
        throw new IllegalStateException("NewX share permalink bridge is unavailable.");
    }
}
