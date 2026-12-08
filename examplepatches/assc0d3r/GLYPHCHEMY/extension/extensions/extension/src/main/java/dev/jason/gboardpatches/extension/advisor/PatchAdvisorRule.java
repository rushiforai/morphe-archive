package dev.jason.gboardpatches.extension.advisor;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;

/** A declarative diagnostic rule. Title and detail resource ids are resolved by the settings UI. */
public final class PatchAdvisorRule {
    public enum Kind {
        CONFLICT,
        GESTURE_OVERLAP,
        MISSING_COMPANION,
        ENV_LIMITATION,
        SYNERGY
    }

    public enum Severity {
        HIGH,
        MEDIUM,
        LOW
    }

    public enum QuickFix {
        NONE,
        ENABLE_AT_MENTION,
        LOWER_FROSTED_GLASS_OPACITY
    }

    private final String id;
    private final Kind kind;
    private final Severity severity;
    private final int titleRes;
    private final int detailRes;
    private final String targetFeatureId;
    private final String targetMarker;
    private final QuickFix quickFix;
    private final Set<String> involvedMarkers;
    private final Predicate<GboardPatchAdvisorSnapshot> predicate;

    public PatchAdvisorRule(String id,
            Kind kind,
            Severity severity,
            int titleRes,
            int detailRes,
            String targetFeatureId,
            String targetMarker,
            QuickFix quickFix,
            Set<String> involvedMarkers,
            Predicate<GboardPatchAdvisorSnapshot> predicate) {
        this.id = id;
        this.kind = kind;
        this.severity = severity;
        this.titleRes = titleRes;
        this.detailRes = detailRes;
        this.targetFeatureId = targetFeatureId;
        this.targetMarker = targetMarker;
        this.quickFix = quickFix == null ? QuickFix.NONE : quickFix;
        this.involvedMarkers = Collections.unmodifiableSet(
                involvedMarkers == null
                        ? new LinkedHashSet<String>()
                        : new LinkedHashSet<String>(involvedMarkers));
        this.predicate = predicate;
    }

    public String getId() {
        return id;
    }

    public Kind getKind() {
        return kind;
    }

    public Severity getSeverity() {
        return severity;
    }

    public int getTitleRes() {
        return titleRes;
    }

    public int getDetailRes() {
        return detailRes;
    }

    public String getTargetFeatureId() {
        return targetFeatureId;
    }

    public String getTargetMarker() {
        return targetMarker;
    }

    public QuickFix getQuickFix() {
        return quickFix;
    }

    public Set<String> getInvolvedMarkers() {
        return involvedMarkers;
    }

    public boolean matches(GboardPatchAdvisorSnapshot snapshot) {
        return snapshot != null && predicate != null && predicate.test(snapshot);
    }
}
