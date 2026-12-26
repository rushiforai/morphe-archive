package tools.audit;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.function.Consumer;

/**
 * The intent actions of every activity and activity-alias intent-filter that declares
 * {@code android.intent.category.DEFAULT} (CONTRACT G4: resolver baseline for these actions). Returns the
 * sorted unique actions; reports each filter, its component and exported state.
 */
final class Actions {
    static final String DEFAULT = "android.intent.category.DEFAULT";

    private Actions() {
    }

    static List<String> of(BinaryXml manifest, Consumer<String> details) {
        TreeSet<String> actions = new TreeSet<>();
        String component = null;
        String exported = null;
        List<String> filterActions = null;
        boolean isDefault = false;
        int filters = 0;
        for (BinaryXml.Node node : manifest.nodes) {
            String path = node.path();
            if (node.kind() == BinaryXml.START_ELEMENT) {
                if (path.equals("manifest/application/activity") || path.equals("manifest/application/activity-alias")) {
                    component = ResourceAudit.owner(node);
                    exported = "unset";
                    for (BinaryXml.Attribute a : node.attrs()) {
                        if (a.resourceId() == 0x01010010L) exported = a.data() != 0 ? "true" : "false";
                    }
                } else if (component != null && path.endsWith("/intent-filter") && path.split("/").length == 4) {
                    filterActions = new ArrayList<>();
                    isDefault = false;
                } else if (filterActions != null && path.endsWith("/intent-filter/action")) {
                    filterActions.add(ResourceAudit.owner(node));
                } else if (filterActions != null && path.endsWith("/intent-filter/category")) {
                    if (ResourceAudit.owner(node).equals(DEFAULT)) isDefault = true;
                }
            } else if (node.kind() == BinaryXml.END_ELEMENT) {
                if (filterActions != null && path.endsWith("/intent-filter") && path.split("/").length == 4) {
                    if (isDefault) {
                        filters++;
                        actions.addAll(filterActions);
                        details.accept("filter " + filters + " " + component + " exported=" + exported + " actions=" + filterActions);
                    }
                    filterActions = null;
                } else if (path.equals("manifest/application/activity") || path.equals("manifest/application/activity-alias")) {
                    component = null;
                }
            }
        }
        AuditFailure.require(!actions.isEmpty(), "actions/none", "no DEFAULT activity filters");
        AuditFailure.require(!actions.contains(""), "actions/unnamed", "an action without a name");
        details.accept("DEFAULT activity/alias filters: " + filters + ", unique actions: " + actions.size());
        return List.copyOf(actions);
    }
}
