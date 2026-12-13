package app.template.extension.zalo.labels;

import java.util.Collections;
import java.util.List;

/** A custom folder of the retired Conversation folders patch: its name and its members as stored. */
public final class LegacyFolder {
    public final String name;
    /** Thread ids as Folders stored them: a user id, or {@code group_<id>} for a group. */
    public final List<String> uids;

    public LegacyFolder(String name, List<String> uids) {
        this.name = name;
        this.uids = Collections.unmodifiableList(uids);
    }
}
