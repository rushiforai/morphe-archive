/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.hushthreads.buildlogic;

import java.io.Serializable;
import java.util.Set;
import java.util.TreeSet;

import org.gradle.api.Action;
import org.gradle.api.GradleException;
import org.gradle.api.artifacts.ConfigurationContainer;
import org.gradle.api.artifacts.DependencyResolveDetails;
import org.gradle.api.artifacts.ModuleVersionSelector;

/**
 * Rewrites every Bouncy Castle request in a project's graphs to the one reviewed release, and stops
 * the resolution on a request nobody has reviewed.
 *
 * <p>Checking the resolved version afterwards would prove nothing: the rewrite guarantees that
 * answer. What the rewrite hides, and what is worth failing on, is the request underneath it. So
 * the request is read where it's made, in the rule, and an unreviewed one fails the graph that asked
 * for it, the moment it's resolved. A request with no version of its own (one a BOM or platform
 * carries the version for) is named by its module instead, and passes only when that module is
 * listed as reviewed.
 */
public final class BouncyCastleGuard {
    private BouncyCastleGuard() {
    }

    public static final String GROUP = "org.bouncycastle";

    /**
     * Installs the rewrite on every configuration of [configurations], present and future.
     *
     * @param safeVersion the release every request becomes
     * @param reviewedVersions requested versions someone has read the advisories for
     * @param reviewedVersionlessModules modules allowed to arrive with no version of their own
     * @param reason what the rewrite says in the dependency report
     */
    public static void rewrite(ConfigurationContainer configurations, String safeVersion, Set<String> reviewedVersions,
                               Set<String> reviewedVersionlessModules, String reason) {
        Rule rule = new Rule(safeVersion, new TreeSet<>(reviewedVersions), new TreeSet<>(reviewedVersionlessModules), reason);
        configurations.configureEach(configuration -> configuration.getResolutionStrategy().eachDependency(rule));
    }

    /** A class rather than a lambda, so the configuration cache can store it with the graphs. */
    private static final class Rule implements Action<DependencyResolveDetails>, Serializable {
        private static final long serialVersionUID = 1L;

        private final String safeVersion;
        private final TreeSet<String> reviewedVersions;
        private final TreeSet<String> reviewedVersionlessModules;
        private final String reason;

        Rule(String safeVersion, TreeSet<String> reviewedVersions, TreeSet<String> reviewedVersionlessModules, String reason) {
            this.safeVersion = safeVersion;
            this.reviewedVersions = reviewedVersions;
            this.reviewedVersionlessModules = reviewedVersionlessModules;
            this.reason = reason;
        }

        @Override
        public void execute(DependencyResolveDetails details) {
            ModuleVersionSelector requested = details.getRequested();
            if (!GROUP.equals(requested.getGroup())) {
                return;
            }
            // Blank as well as null: a declaration with no version at all reports "".
            String asked = requested.getVersion();
            boolean versionless = asked == null || asked.isBlank();
            if (versionless ? !reviewedVersionlessModules.contains(requested.getName()) : !reviewedVersions.contains(asked)) {
                String what = versionless ? requested.getName() + " with no version of its own" : requested.getName() + " " + asked;
                throw new GradleException("The graph asks for Bouncy Castle " + what + ", which nobody has reviewed. "
                        + "It would be rewritten to " + safeVersion + ". Check the advisories for the requested release, "
                        + "then add it to the reviewed requests in the build script that installs this rule, or move the pin.");
            }
            details.useVersion(safeVersion);
            details.because(reason);
        }
    }
}
