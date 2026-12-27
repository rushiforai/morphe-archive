package com.theshoqanebi.morphi.agent;

import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;

/** A request that is not carried out, with the reason for the user. */
final class Refused extends Exception {
    Refused(String message) {
        super(message);
    }

    /** What to tell the user about a failed file operation. */
    static String describe(Exception e) {
        if (e instanceof Refused) return e.getMessage();
        if (!(e instanceof ErrnoException)) return "Cannot access this item";
        int code = ((ErrnoException) e).errno;
        if (code == OsConstants.ENOENT) return "The item no longer exists";
        if (code == OsConstants.EEXIST) return "An item with this name exists";
        return "Failed: " + Os.strerror(code);
    }
}
