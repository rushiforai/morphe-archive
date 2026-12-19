/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.hushthreads.buildlogic;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.artifacts.ModuleVersionIdentifier;
import org.gradle.api.artifacts.result.DependencyResult;
import org.gradle.api.artifacts.result.ResolvedComponentResult;
import org.gradle.api.artifacts.result.ResolvedDependencyResult;
import org.gradle.api.artifacts.result.UnresolvedDependencyResult;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.provider.SetProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

/**
 * Resolves the graphs it's given and holds their Bouncy Castle modules to the reviewed release.
 *
 * <p>The graphs come in as the resolution results of their configurations, set while the build is
 * configured, so this task never reaches for the project while it runs. Resolving them is what runs
 * {@link BouncyCastleGuard}'s rule, so a request nobody reviewed fails here at the latest, with the
 * rule's message. A dependency that didn't resolve fails it too: a module absent from a graph says
 * nothing about what it would have been.
 */
@DisableCachingByDefault(because = "It checks resolved graphs and writes nothing.")
public abstract class VerifyBouncyCastleGraph extends DefaultTask {
    /** Each graph by its configuration's name. */
    @Internal
    public abstract MapProperty<String, ResolvedComponentResult> getGraphs();

    /** The release every Bouncy Castle module has to resolve at. */
    @Input
    public abstract Property<String> getSafeVersion();

    /**
     * Modules the graphs have to hold between them, so a force at a version that doesn't publish
     * one can't pass by leaving it out. Empty means each graph has to hold at least one module.
     */
    @Input
    public abstract SetProperty<String> getExpectedModules();

    @TaskAction
    public void verify() {
        Map<String, ResolvedComponentResult> graphs = getGraphs().get();
        if (graphs.isEmpty()) {
            throw new GradleException("There are no graphs to inspect, so this check would see nothing.");
        }
        String safe = getSafeVersion().get();
        Map<String, String> seen = new TreeMap<>();
        for (Map.Entry<String, ResolvedComponentResult> graph : new TreeMap<>(graphs).entrySet()) {
            Map<String, String> modules = bouncyCastleIn(graph.getKey(), graph.getValue());
            if (modules.isEmpty() && getExpectedModules().get().isEmpty()) {
                throw new GradleException(graph.getKey() + " contains no Bouncy Castle module.");
            }
            getLogger().lifecycle("Bouncy Castle in " + graph.getKey() + ": " + listed(modules));
            seen.putAll(modules);
        }
        Set<String> absent = new TreeSet<>(getExpectedModules().get());
        absent.removeAll(seen.keySet());
        if (!absent.isEmpty()) {
            throw new GradleException("Bouncy Castle " + String.join(", ", absent) + " is not on the graph. Either the "
                    + "force names a version that does not publish it, or nothing brings it any more and this check is blind.");
        }
        Map<String, String> wrong = new TreeMap<>(seen);
        wrong.values().removeIf(safe::equals);
        if (!wrong.isEmpty()) {
            throw new GradleException("Bouncy Castle resolved at " + listed(wrong) + " rather than the reviewed " + safe + ".");
        }
    }

    /** The Bouncy Castle modules a graph reaches, by name, with the version each resolved at. */
    private static Map<String, String> bouncyCastleIn(String name, ResolvedComponentResult root) {
        Map<String, String> found = new TreeMap<>();
        Set<Object> visited = new HashSet<>();
        ArrayDeque<ResolvedComponentResult> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            ResolvedComponentResult component = queue.removeFirst();
            if (!visited.add(component.getId())) {
                continue;
            }
            ModuleVersionIdentifier module = component.getModuleVersion();
            if (module != null && BouncyCastleGuard.GROUP.equals(module.getGroup())) {
                found.put(module.getName(), module.getVersion());
            }
            for (DependencyResult dependency : component.getDependencies()) {
                if (dependency instanceof UnresolvedDependencyResult) {
                    Throwable failure = ((UnresolvedDependencyResult) dependency).getFailure();
                    throw new GradleException(dependency.getRequested().getDisplayName() + " did not resolve in " + name
                            + ": " + failure.getMessage(), failure);
                }
                if (dependency instanceof ResolvedDependencyResult) {
                    queue.addLast(((ResolvedDependencyResult) dependency).getSelected());
                }
            }
        }
        return found;
    }

    private static String listed(Map<String, String> modules) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, String> module : modules.entrySet()) {
            if (out.length() > 0) {
                out.append(", ");
            }
            out.append(module.getKey()).append(':').append(module.getValue());
        }
        return out.length() == 0 ? "none" : out.toString();
    }
}
