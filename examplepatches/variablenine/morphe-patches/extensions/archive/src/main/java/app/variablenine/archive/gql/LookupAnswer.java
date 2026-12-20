package app.variablenine.archive.gql;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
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
     * <p>The first is how a kind arrives that the question has no words for. The
     * question about posts asks for the id of whatever Reddit counts as a post, of the
     * shell of a deleted post and of a post that is kept from the person who asks. Of
     * anything else what comes back is the name of its kind and nothing else. (A new kind
     * that Reddit counts as a post would come with its id.)</p>
     */
    public boolean unplaced;

    /**
     * Whether nothing can be concluded about the things that were asked about and that the
     * answer does not name. Such a thing counts as gone from Reddit, with two exceptions.
     * If the answer holds the first ten or more of the things asked about and none of the
     * later ones, and has fewer places than things were asked about, it may have been cut
     * short. And if it holds something that cannot be put next to one of the things asked
     * about ({@link #unplaced}, or a word about a thing that was not asked about), that
     * may stand for any of the missing ones.
     *
     * @param asked what was asked about, in the order it was asked in
     */
    public boolean open(List<String> asked) {
        int lastFound = -1;
        int firstMissing = -1;
        for (int i = 0; i < asked.size(); i++) {
            if (byId.containsKey(asked.get(i))) lastFound = i;
            else if (firstMissing < 0) firstMissing = i;
        }
        boolean cutShort = firstMissing >= 10 && lastFound < firstMissing && places < asked.size();
        return cutShort || unplaced || !asked.containsAll(byId.keySet());
    }
}
