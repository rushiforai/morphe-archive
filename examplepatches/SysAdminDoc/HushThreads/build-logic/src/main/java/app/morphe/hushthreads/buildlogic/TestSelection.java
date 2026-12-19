/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.hushthreads.buildlogic;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.gradle.StartParameter;
import org.gradle.TaskExecutionRequest;

/**
 * The --tests patterns the command line gave one test task, read from Gradle's public start
 * parameter rather than the test filter's internal class, which is the only other place they live.
 *
 * <p>A task option belongs to the task named just before it, the way Gradle reads it. The task is
 * recognized by its full path (:patches:test), its path from the root (patches:test) or its bare
 * name (test, which Gradle runs in every project that has it). An abbreviation such as :patches:tes
 * isn't recognized, so its patterns go unseen here: name the task in full when filtering it.
 */
public final class TestSelection {
    private TestSelection() {
    }

    private static final String OPTION = "--tests";

    public static Set<String> commandLinePatterns(StartParameter start, String projectPath, String taskName) {
        String relative = projectPath.startsWith(":") ? projectPath.substring(1) : projectPath;
        Set<String> names = Set.of(projectPath + ":" + taskName, relative + ":" + taskName, taskName);
        Set<String> patterns = new TreeSet<>();
        for (TaskExecutionRequest request : start.getTaskRequests()) {
            List<String> args = request.getArgs();
            boolean ours = false;
            for (int i = 0; i < args.size(); i++) {
                String arg = args.get(i);
                if (arg.startsWith(OPTION + "=")) {
                    if (ours) {
                        patterns.add(arg.substring(OPTION.length() + 1));
                    }
                } else if (arg.equals(OPTION)) {
                    if (ours && i + 1 < args.size()) {
                        patterns.add(args.get(i + 1));
                    }
                    i++;
                } else if (!arg.startsWith("-")) {
                    ours = names.contains(arg);
                }
            }
        }
        return patterns;
    }
}
