package app.variablenine.archive.gql;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/** Reddit's answer to a question about things by their ids. */
public final class LookupAnswer {

    /**
     * What it returned, by id without t1_ or t3_. A thing it did not return is not in
     * here, and neither is one it says two different things about.
     */
    public final Map<String, JSONObject> byId = new HashMap<>();

    /**
     * How many places the answer has, whatever is in them: a thing, the shell of one
     * that is gone, or nothing. An answer with a place for every thing that was asked
     * about is all there.
     */
    public int places;

    /**
     * Whether the answer holds something that cannot be put next to one thing: something
     * that does not say which thing it is about and that is of no kind known here, or a
     * second word about a thing the answer has a word about already. It may stand for
     * any of the things the answer does not name, and it may be a new way of saying no.
     * So nothing is known about those.
     *
     * <p>The first is how a kind of post arrives that the question has no words for. The
     * question about posts asks for the id kind by kind, and what comes back of a kind
     * it does not name is the name of the kind and nothing else.</p>
     */
    public boolean unplaced;
}
