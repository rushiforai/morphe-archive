package app.template.extension.zalo.labels;

import java.util.List;
import java.util.Set;

/** What {@link MigrationRunner} needs from Zalo; android-free so the runner is unit-testable with a fake. */
interface MigrationBackend {
    /** The account's real labels in Zalo's order. */
    List<LabelTag> tags();

    /** How many labels an account may have. */
    int tagLimit();

    /** Colours offered for new labels (hex strings), never empty. */
    List<String> palette();

    /** Creates a label (retrying and re-reading on failure); its id, or -1 when it could not be created. */
    int createTag(String name, String color);

    /** The label ids a conversation carries now. */
    Set<Integer> tagsOf(String convId);

    /** Adds labels to a conversation in one request; false when it did not succeed. */
    boolean addTags(String convId, List<Integer> tagIds);

    /** Waits until Zalo has finished any label sync it runs. */
    void settle();
}
