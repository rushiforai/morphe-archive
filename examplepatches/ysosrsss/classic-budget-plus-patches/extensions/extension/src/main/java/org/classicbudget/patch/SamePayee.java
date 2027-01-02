package org.classicbudget.patch;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

/**
 * Classic finds a payee by its exact name, so "CORNER MARKET" from a bank became a second payee next to "Corner Market". YNAB 4 on
 * Windows takes both for one payee and merges them on loading. A name that differs only in letter case is the same payee.
 */
public final class SamePayee {
    private SamePayee() {}

    /** The name as this budget already has it, else the given one. Every save asks here before the original looks the payee up. */
    public static String name(SQLiteDatabase db, String name) {
        // "Transfer : <account>" points to an account: accounts may differ in case.
        if (name == null || name.trim().isEmpty() || PayeeRules.transferAccount(name) != null) return name;
        // Almost always the exact name is there: no need to read all of them.
        try (Cursor c = db.rawQuery("SELECT 1 FROM payeeTable WHERE deleted = 0 AND name = ? LIMIT 1", new String[] {name})) {
            if (c.moveToFirst()) return name;
        }
        String other = null;
        // The exact name first, then the oldest one that differs in case. SQLite's NOCASE knows only A-Z, not "Ż".
        try (Cursor c = db.rawQuery("SELECT name FROM payeeTable WHERE deleted = 0 AND name IS NOT NULL ORDER BY _id", null)) {
            while (c.moveToNext()) {
                String known = c.getString(0);
                if (known.equals(name)) return name;
                if (other == null && known.equalsIgnoreCase(name)) other = known;
            }
        }
        return other == null ? name : other;
    }
}
