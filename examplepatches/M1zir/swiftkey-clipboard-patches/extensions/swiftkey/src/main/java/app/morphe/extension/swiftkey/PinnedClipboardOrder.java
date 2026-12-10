package app.morphe.extension.swiftkey;

import java.util.List;

public final class PinnedClipboardOrder {
    private PinnedClipboardOrder() {}

    // Rewritten by the Morphe patch to read SwiftKey's pin flag.
    public static boolean isPinned(Object clip) {
        return false;
    }

    public static int firstUnpinned(List<?> clips) {
        int position = 0;
        while (position < clips.size() && isPinned(clips.get(position))) position++;
        return position;
    }

    public static int pinCount(List<?> clips) {
        int count = 0;
        for (Object clip : clips) {
            if (isPinned(clip)) count++;
        }
        return count;
    }

    public static void group(List<?> clips) {
        if (clips != null) {
            clips.sort((first, second) -> Boolean.compare(isPinned(second), isPinned(first)));
        }
    }

    public static boolean canMove(List<?> clips, int from, int to) {
        return from >= 0 && to >= 0 && from < clips.size() && to < clips.size()
            && isPinned(clips.get(from)) == isPinned(clips.get(to));
    }
}
