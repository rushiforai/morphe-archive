package app.variablenine.archive.gql;

import org.json.JSONObject;

import java.util.List;

import app.variablenine.archive.merge.Merger;
import app.variablenine.archive.shift.Thing;

/** One of the lists on a profile: what is asked for, and how its pages are read and written. */
public interface Feed {

    /** Whether the list holds posts. Otherwise comments. */
    boolean posts();

    /** Whether the list is a community's, and not a person's. */
    boolean community();

    /**
     * Whether the list shows nothing of Reddit's own posts, so that without the archive
     * there is nothing to show at all.
     */
    boolean archiveOnly();

    /**
     * Whether a thing the archive has for the list is left out of it for what Reddit
     * says of it today. A profile leaves nothing out this way.
     *
     * <p>A community's list is for what is gone. A post that Reddit still has and does
     * not list is not listed for a reason of Reddit's or of the person who is looking:
     * a blocked author, a hidden post, a list that is a moment old. And of a post that
     * Reddit said nothing about, nobody knows which of the two it is.</p>
     */
    boolean unwanted(Thing thing, Notes notes);

    /**
     * @param variables the variables of the app's request
     * @return whose list is asked for, or null if this is not a list the archive can be
     * merged into (sorted by something else than time, say)
     */
    String user(JSONObject variables);

    /**
     * @param variables the variables of the app's request
     * @return whether the request says that the list is the signed-in person's own. Null if it does not say.
     */
    Boolean own(JSONObject variables);

    /**
     * @param text Reddit's answer
     * @return null to leave the answer alone: Reddit reported an error, or the answer is
     * not built the way this version of the patch knows
     * @throws RuntimeException if the text cannot be read at all
     */
    Page read(String text);

    /** The page for a request that Reddit is not asked, because Reddit's own list has ended. */
    Page none();

    /**
     * @param page   what {@link #read} or {@link #none} returned
     * @param result the merged rows and where the list continues
     * @param notes  what is known about the rows that come from the archive
     * @return the answer for the app
     */
    String write(Page page, Merger.Result<String, Thing> result, Notes notes) throws Exception;

    /** Name of the operation with which the app asks Reddit about things by their ids. */
    String lookupOperation();

    /** The id under which Reddit's server knows that operation's query text. */
    String lookupId();

    /**
     * Variables for that operation.
     *
     * @param ids the things asked about, without t1_ or t3_
     */
    JSONObject lookupVariables(List<String> ids) throws Exception;

    /**
     * @param text Reddit's answer to the lookup
     * @return what Reddit returned. Null if the answer is not an answer to the question.
     */
    LookupAnswer readLookup(String text) throws Exception;

    /**
     * Whether Reddit keeps a thing from this person in particular, by law or because of
     * their age. Such a thing is not shown from the archive either. For a comment it is
     * the post it is under that Reddit says this about.
     */
    boolean withheld(Thing thing, Notes notes);

    /**
     * Whether Reddit, asked today about the post, gave an answer that is understood:
     * the post itself, or that it is gone. For a comment, the post it is under. Only
     * such an answer says whether Reddit keeps the post from this person, and how the
     * post is marked today.
     */
    boolean answered(Thing thing, Notes notes);

    /**
     * Whether a thing is mature content: marked so when the archive saw it or on Reddit
     * today, and for a comment, under a post that is. One word for it is enough,
     * whoever says it and whatever the others say. That it is not takes a word too:
     * Reddit's, for a post that Reddit returns today, since a post is often marked some
     * time after it was made; the archive's, for a post that Reddit no longer returns.
     *
     * @return null if nobody said either way. Whoever asks for a person who is not to
     * see such content has to take that for a yes: a guess must not show it.
     */
    Boolean mature(Thing thing, Notes notes);
}
