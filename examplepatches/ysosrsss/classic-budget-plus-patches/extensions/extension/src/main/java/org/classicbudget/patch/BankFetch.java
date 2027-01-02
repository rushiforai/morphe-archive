package org.classicbudget.patch;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Rules of a download from several banks, without Android or a network (BankFetchContracts): one bank that refuses
 * does not take the others' transactions with it, and a refusal is not answered with a new question at every start.
 */
final class BankFetch {
    private BankFetch() { }

    /** After a failed download the background waits this long (or the chosen interval when that is shorter). */
    static final int RETRY_MINUTES = 60;

    interface Reader {
        /** Accounts read from this bank; 0 when none is assigned to the budget. */
        int read(String bank) throws Exception;
    }

    /** Failures by bank. When no bank could be read, the first failure is thrown as it was before. */
    static Map<String, Exception> each(Iterable<String> banks, Reader reader) throws Exception {
        Map<String, Exception> failed = new LinkedHashMap<>();
        int read = 0;
        for (String bank : banks) {
            try {
                read += reader.read(bank);
            } catch (InterruptedException stop) {
                throw stop;
            } catch (Exception failure) {
                failed.put(bank, failure);
            }
        }
        if (read == 0 && !failed.isEmpty()) throw failed.values().iterator().next();
        return failed;
    }

    /**
     * Whether a background download is due. [done]: the last finished download, [tried]: the last one started (0 = never).
     * [limited]: a bank refused with HTTP 429, then at most every [limitedMinutes].
     */
    static boolean due(long now, long done, long tried, int minutes, boolean limited, int limitedMinutes) {
        if (minutes <= 0) return false;
        int wait = limited ? Math.max(minutes, limitedMinutes) : minutes;
        if (within(now, done, wait)) return false;
        // The last one failed (it started after the last finished one).
        int retry = limited ? limitedMinutes : Math.min(minutes, RETRY_MINUTES);
        return tried <= done || !within(now, tried, retry);
    }

    enum Consent { VALID, ENDS_SOON, ENDED }

    /** [end]: the last day of the consent (yyyy-MM-dd, "" when the bank did not say); [soon]: today plus the days of warning. */
    static Consent consent(String end, String today, String soon) {
        if (end.isEmpty()) return Consent.VALID;
        if (end.compareTo(today) < 0) return Consent.ENDED;
        return end.compareTo(soon) <= 0 ? Consent.ENDS_SOON : Consent.VALID;
    }

    private static boolean within(long now, long then, int minutes) {
        long since = now - then;
        return since >= 0 && since < minutes * 60_000L;
    }
}
