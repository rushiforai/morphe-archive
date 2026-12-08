package dev.jason.gboardpatches.extension.advisor;

/** An evaluated rule match. */
public final class PatchAdvisorFinding {
    private final PatchAdvisorRule rule;
    private final boolean dismissed;
    private final boolean targetInstalled;

    public PatchAdvisorFinding(PatchAdvisorRule rule, boolean dismissed, boolean targetInstalled) {
        this.rule = rule;
        this.dismissed = dismissed;
        this.targetInstalled = targetInstalled;
    }

    public PatchAdvisorRule getRule() {
        return rule;
    }

    public boolean isDismissed() {
        return dismissed;
    }

    public boolean isTargetInstalled() {
        return targetInstalled;
    }

    public boolean isQuickFixAvailable() {
        return rule.getQuickFix() != PatchAdvisorRule.QuickFix.NONE && targetInstalled;
    }

    /** True when the companion patch is not in this APK, so the user must patch again. */
    public boolean isRepatchRequired() {
        return rule.getTargetMarker() != null && !targetInstalled;
    }
}
