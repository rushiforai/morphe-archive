package dev.jason.gboardpatches.extension.advisor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Runs the catalog against a snapshot. No Android APIs are touched here. */
public final class PatchAdvisorEvaluator {
    private static final Comparator<PatchAdvisorFinding> ORDER =
            Comparator.comparingInt((PatchAdvisorFinding finding) ->
                            finding.getRule().getSeverity().ordinal())
                    .thenComparingInt(finding -> finding.getRule().getKind().ordinal())
                    .thenComparing(finding -> finding.getRule().getId());

    private PatchAdvisorEvaluator() {
    }

    public static List<PatchAdvisorFinding> evaluate(GboardPatchAdvisorSnapshot snapshot,
            Set<String> dismissedRuleIds,
            boolean includeDismissed) {
        if (snapshot == null) {
            return Collections.emptyList();
        }
        Set<String> dismissed = dismissedRuleIds == null
                ? Collections.<String>emptySet()
                : new LinkedHashSet<String>(dismissedRuleIds);
        List<PatchAdvisorFinding> findings = new ArrayList<PatchAdvisorFinding>();
        for (PatchAdvisorRule rule : PatchAdvisorCatalog.rules()) {
            if (!rule.matches(snapshot)) {
                continue;
            }
            boolean isDismissed = dismissed.contains(rule.getId());
            if (isDismissed && !includeDismissed) {
                continue;
            }
            boolean targetInstalled = rule.getTargetMarker() == null
                    || snapshot.hasMarker(rule.getTargetMarker());
            findings.add(new PatchAdvisorFinding(rule, isDismissed, targetInstalled));
        }
        Collections.sort(findings, ORDER);
        return Collections.unmodifiableList(findings);
    }

    public static int countSeverity(List<PatchAdvisorFinding> findings,
            PatchAdvisorRule.Severity severity) {
        int count = 0;
        if (findings != null) {
            for (PatchAdvisorFinding finding : findings) {
                if (finding.getRule().getSeverity() == severity) {
                    count++;
                }
            }
        }
        return count;
    }

    public static int countKind(List<PatchAdvisorFinding> findings,
            PatchAdvisorRule.Kind kind) {
        int count = 0;
        if (findings != null) {
            for (PatchAdvisorFinding finding : findings) {
                if (finding.getRule().getKind() == kind) {
                    count++;
                }
            }
        }
        return count;
    }
}
