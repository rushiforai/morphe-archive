package app.variablenine.archive.gql;

import java.util.List;

import app.variablenine.archive.merge.Merger;

/** One page of a list as Reddit returned it, read far enough to merge the archive into it. */
public abstract class Page {

    /** Reddit's entries in Reddit's order. The payload is the entry's own text. */
    public final List<Merger.Live<String>> entries;
    /** Reddit has a page after this one. */
    public final boolean hasNext;
    /** Reddit's cursor for that page. */
    public final String next;

    protected Page(List<Merger.Live<String>> entries, boolean hasNext, String next) {
        this.entries = entries;
        this.hasNext = hasNext;
        this.next = next;
    }
}
