package app.nicoid.castmigration;

import java.util.ArrayList;
import java.util.HashMap;

public final class VerifyPickerRows {
    public static void main(String[] args) {
        var rows = new ArrayList<HashMap<String, Object>>();
        for (String id : new String[]{"TV-A", "TV-B"}) {
            var entry = new HashMap<String, Object>();
            entry.put("id", id);
            entry.put("title", "Living Room");
            rows.add(entry);
        }
        rows.add(new HashMap<>());
        if (!"TV-A".equals(NicoidCastPickerConnection.selectedRow(rows, 0).get("id"))) {
            throw new AssertionError("First matching title points at the wrong route");
        }
        if (!"TV-B".equals(NicoidCastPickerConnection.selectedRow(rows, 1).get("id"))) {
            throw new AssertionError("Duplicate display name collapsed distinct routes");
        }
        for (int position : new int[]{-1, 2, 3}) {
            if (NicoidCastPickerConnection.selectedRow(rows, position) != null) {
                throw new AssertionError("Invalid row can start a Cast session");
            }
        }
        System.out.println("PASS picker rows: same display names, distinct route IDs, invalid positions/placeholder rejected");
    }
}
