package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

/** Test stand-in: records which copies the engine asked Photos to give their original's state. */
final class LibraryCarry {
    static final List<String> applied = new ArrayList<>();

    private LibraryCarry() {}

    static void apply(Context context, int accountId, String copyKey, LibraryState missing) {
        applied.add(copyKey);
    }
}
