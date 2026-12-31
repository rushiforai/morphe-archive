package app.bensonheimer.backup;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Bridges supplied by the patch on School Planner's Application and Realm. */
public final class PlannerData {
    public interface Host {
        Database openDatabase(File snapshot);
        String selectedPlanner();
        void selectPlanner(String id);
    }

    public interface Database extends PlannerBackup.Snapshot {
        String getPath();
        long revision();
        Class<?>[] models();
        String plannerId(Object planner);
        List<?> rows(Class<?> model);
        void beginTransaction();
        void clearRows(Class<?> model);
        void copyRows(Iterable<?> rows);
        void commitSync();
        void cancelSync();
    }

    // Only the app's mutation callbacks have this marker. It also runs queries
    // inside transactions, so a commit alone is not evidence of an edit.
    public interface Edit {
        void rejectEdit();
    }

    private PlannerData() {}

    static void replace(Host host, File file) throws IOException {
        BackupFiles.check(file);
        String selected = host.selectedPlanner();
        String next = null;
        try (Database source = host.openDatabase(file); Database live = host.openDatabase(null)) {
            Class<?>[] models = source.models();
            List<Object> all = new ArrayList<>();
            for (Class<?> model : models) {
                List<?> rows = source.rows(model);
                if (model == models[0]) {
                    for (Object planner : rows) {
                        String id = source.plannerId(planner);
                        if (id == null || id.isEmpty()) throw new IOException("Invalid planner ID.");
                        if (next == null || id.equals(selected)) next = id;
                    }
                    if (next == null) throw new IOException("The server file has no planners.");
                }
                all.addAll(rows);
            }

            // Never replace an open Realm file. Use one transaction and one
            // copy graph for all tables so references and embedded rows survive.
            live.beginTransaction();
            try {
                for (Class<?> model : models) live.clearRows(model);
                live.copyRows(all);
                for (Class<?> model : models) {
                    if (source.rows(model).size() != live.rows(model).size()) {
                        throw new IOException("Incomplete planner copy.");
                    }
                }
                if (Thread.currentThread().isInterrupted()) throw new IOException("Sync interrupted.");
                live.commitSync();
            } catch (RuntimeException | IOException | Error failure) {
                live.cancelSync();
                throw failure;
            }
        }
        if (!next.equals(selected)) host.selectPlanner(next);
    }
}
