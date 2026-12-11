package app.xfilter.extension;

import android.os.Bundle;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Replaces the topic_ids of For You requests (what X's built-in topic picker sends) with the topic
 * settings. Server side (xai-org/x-algorithm, home-mixer TopicIdsFilter), each id is expanded to its
 * subtopics; with more than 6 ids a post is dropped only if all its topics are outside the expanded
 * ids, with 6 or fewer the feed holds only posts of those topics.
 */
@SuppressWarnings("unused")
public final class TopicFilter {
    static final String HIDDEN_TOPICS = "hidden_topics", ONLY_TOPIC = "only_topic";
    // home_timeline_arg_timeline_type of For You; Following is 34 or 76.
    private static final int FOR_YOU = 17;
    private static final int MAX_TOPIC_FEED_IDS = 6;
    // The picker's video toggle, sent as this topic id while on. X treats it like a topic: with it
    // off, videos still show.
    static final String VIDEOS = "42";

    /** Id to name, sorted by name. */
    static final Map<String, String> NAMES = new LinkedHashMap<>();
    private static final Map<String, String> IDS = new HashMap<>();
    private static final Map<String, List<String>> CHILDREN = new HashMap<>();
    private static final List<String> PRODUCTION = new ArrayList<>();

    /** 12.19.1: called where the home timeline's request params read the picker's topic ids (null when unused). */
    public static ArrayList<String> topicIds(Bundle args, ArrayList<String> picked) {
        try {
            if (args.getInt("home_timeline_arg_timeline_type", FOR_YOU) != FOR_YOU) return picked;
            ArrayList<String> ids = configuredIds();
            return ids == null ? picked : withVideoToggle(ids, picked);
        } catch (Throwable t) {
            Log.e(PostFilter.TAG, "topic filter failed", t);
            return picked;
        }
    }

    /**
     * NewX: called at the end of the HomeTimeline query's constructor with its topic_ids. That
     * query is only For You (Following is HomeTimelineLatest), including its prefetch.
     */
    public static List<String> forYouTopicIds(List<String> picked) {
        try {
            ArrayList<String> ids = configuredIds();
            // An unused picker sends no ids, like 12.19.1's missing bundle key.
            return ids == null ? picked : withVideoToggle(ids, picked == null || picked.isEmpty() ? null : picked);
        } catch (Throwable t) {
            Log.e(PostFilter.TAG, "topic filter failed", t);
            return picked;
        }
    }

    @SuppressWarnings("unchecked")
    private static ArrayList<String> configuredIds() throws Exception {
        Map<String, ?> prefs = PostFilter.loadPrefs();
        return idsFor((String) prefs.get(ONLY_TOPIC), (Set<String>) prefs.get(HIDDEN_TOPICS));
    }

    /** Adds the picker's video toggle to ids: on unless the picker is in use without it. */
    static ArrayList<String> withVideoToggle(ArrayList<String> ids, List<String> picked) {
        if (picked == null || picked.contains(VIDEOS)) ids.add(VIDEOS);
        return ids;
    }

    /** The ids to send, or null to keep the picker's. */
    static ArrayList<String> idsFor(String only, Set<String> hidden) {
        if (only != null && !only.isEmpty()) return new ArrayList<>(Collections.singletonList(only));
        if (hidden == null || hidden.isEmpty()) return null;

        Set<String> hiddenAll = new HashSet<>();
        for (String id : hidden) hiddenAll.addAll(expand(id));
        // Every production topic and subtopic that doesn't expand to a hidden one. A parent of a hidden
        // subtopic can't be sent, so posts tagged only with that parent are hidden too.
        Set<String> candidates = new LinkedHashSet<>(PRODUCTION);
        for (String id : PRODUCTION) candidates.addAll(expand(id));
        List<String> allowed = new ArrayList<>();
        for (String id : candidates) if (Collections.disjoint(expand(id), hiddenAll)) allowed.add(id);

        // Drop ids the wider ones already cover, for a shorter request.
        allowed.sort((a, b) -> expand(b).size() - expand(a).size());
        ArrayList<String> ids = new ArrayList<>();
        List<String> spare = new ArrayList<>();
        Set<String> covered = new HashSet<>();
        for (String id : allowed) (covered.addAll(expand(id)) ? ids : spare).add(id);
        // With 6 ids or fewer the server would serve only these topics.
        while (ids.size() <= MAX_TOPIC_FEED_IDS && !spare.isEmpty()) ids.add(spare.remove(0));
        return ids;
    }

    static List<String> expand(String id) {
        List<String> children = CHILDREN.get(id);
        return children != null ? children : Collections.singletonList(id);
    }

    static String id(String name) {
        return IDS.get(name);
    }

    private static void topic(String id, String name) {
        NAMES.put(id, name);
        IDS.put(name, id);
    }

    private static void children(String parent, String... names) {
        List<String> ids = new ArrayList<>();
        for (String name : names) ids.add(IDS.get(name));
        CHILDREN.put(IDS.get(parent), ids);
    }

    private static void production(String... names) {
        for (String name : names) PRODUCTION.add(IDS.get(name));
    }

    // From xai-org/x-algorithm: ids and expansions from home-mixer/filters/topic_ids_filter.rs
    // (TopicIdExpansion), names from phoenix-rankall/src/processor/topic_names.rs. The four
    // 10000000000000000xx ids are the categories X's topic picker sends.
    static {
        topic("1925953013547450368", "AI");
        topic("1925950554133446656", "American Football");
        topic("1925949503837798401", "Anime");
        topic("1925949898106540032", "Art");
        topic("1925950838414942210", "Athletics");
        topic("1925950031476957184", "Aviation");
        topic("1925953282146451456", "Baking");
        topic("1925950576740675584", "Baseball");
        topic("1925950530842464256", "Basketball");
        topic("1925950199861538818", "Beauty");
        topic("1925953107038519296", "Biotech");
        topic("1925950713982537888", "Boxing");
        topic("1925953574929842176", "Buddhism");
        topic("1925951257107206144", "Bundesliga");
        topic("1000000000000000003", "Business & Finance");
        topic("1925949659857530880", "Business & Finance (general)");
        topic("1925950361245786112", "Career");
        topic("1925950007624028160", "Cars");
        topic("1925953794732433408", "Cats");
        topic("1925949555071176704", "Celebrity");
        topic("1925953452644978688", "Christianity");
        topic("1925952145615974400", "Concerts");
        topic("1925953199694819328", "Cooking");
        topic("1925952353485602816", "Country Music");
        topic("1925950653035151360", "Cricket");
        topic("1925952744239620096", "Crime");
        topic("1925949693290295298", "Cryptocurrency");
        topic("1925950926910582786", "Cycling");
        topic("1925950383899267072", "Dance");
        topic("1925953884108824576", "Dating");
        topic("1925954681496322048", "Design");
        topic("1925954197326831616", "Digital Art");
        topic("1925953826281902080", "Dogs");
        topic("1925953310894252033", "Drinks");
        topic("1925950405709631490", "Education");
        topic("1925952820714332161", "Elections");
        topic("1925952257893257217", "Electronic");
        topic("1925953073983139840", "Electronics");
        topic("1000000000000000002", "Entertainment");
        topic("1925952916411564032", "Entrepreneurship");
        topic("1925950783448576000", "Esports");
        topic("1925954059338493952", "Family");
        topic("1925949932181082112", "Fashion");
        topic("1925949835649126400", "Food");
        topic("1925950746756800513", "Formula 1");
        topic("1925949766673797120", "Gaming");
        topic("1925950690574180352", "Golf");
        topic("1925949856834588672", "Health & Fitness");
        topic("1925953483758338048", "Hinduism");
        topic("1925952203962896384", "Hip Hop");
        topic("1925950341452845057", "Home & Garden");
        topic("1925950813043662848", "Ice Hockey");
        topic("1925951866464006145", "IPL");
        topic("1925953516834590721", "Islam");
        topic("1925952123960709120", "J-pop");
        topic("1925952300213768192", "Jazz");
        topic("1925953757117865984", "Judaism");
        topic("1925952056088530944", "K-pop");
        topic("1925951079100928001", "La Liga");
        topic("1925951305895272448", "Ligue 1");
        topic("1925953930002907137", "Marriage");
        topic("1925949876694556672", "Memes");
        topic("1925953421338726400", "Mental Health");
        topic("1925951672561319936", "MLB");
        topic("1925950600140718080", "MMA");
        topic("1925951732204335105", "MotoGP");
        topic("1925950100397793280", "Motorcycles");
        topic("1925949788068909057", "Movies & TV");
        topic("1925949604224196608", "Music");
        topic("1925951703007858688", "NASCAR");
        topic("1925952795854745601", "Natural Disasters");
        topic("1925950228047216640", "Nature & Outdoors");
        topic("1925951454121967616", "NBA");
        topic("1925951645872975873", "NCAA Football");
        topic("1925949634972626944", "News");
        topic("1925951614067650560", "NFL");
        topic("1925951775544061952", "NHL");
        topic("1925953366091350017", "Nutrition");
        topic("1943811470724153345", "Olympics");
        topic("1925954095342338048", "Parenting");
        topic("1925952988486447104", "Personal Finance");
        topic("1925950249245282304", "Pets");
        topic("1925954143472017408", "Photography");
        topic("1925950433807175680", "Podcasts");
        topic("1925952771733262336", "Politics");
        topic("1925952179791151105", "Pop");
        topic("1925951020036751361", "Premier League");
        topic("1943810034309246976", "Racing");
        topic("1925952947197784064", "Real Estate");
        topic("1925950276835454977", "Relationships");
        topic("1925949956008878080", "Religion");
        topic("1925953243223339009", "Restaurants");
        topic("1925953169307189248", "Robotics");
        topic("1925952228818354177", "Rock");
        topic("1925950895595876352", "Rugby");
        topic("1925949744683114496", "Science");
        topic("1000000000000000001", "Science & Technology");
        topic("1925951109660577792", "Serie A");
        topic("1925949979966701568", "Shopping");
        topic("1925950954962096130", "Skiing");
        topic("1925950982346682368", "Snowboarding");
        topic("1925950498420469760", "Soccer");
        topic("1925953040130953216", "Software Development");
        topic("1925953141452718081", "Space");
        topic("1000000000000000004", "Sports");
        topic("1925949452197478400", "Sports (general)");
        topic("1925952876284727296", "Stocks");
        topic("2000000000000000002", "Stocks & Economy");
        topic("1925950455806369792", "Streaming");
        topic("1925949722688126976", "Technology");
        topic("1925950625835008001", "Tennis");
        topic("1925949812844769280", "Travel");
        topic("1925951334777233408", "UEFA Champions League");
        topic("1925951417010753536", "UEFA Conference League");
        topic("1925951366175813632", "UEFA Europa League");
        topic("2000000000000000001", "US-Iran War");
        topic("1925951561211023361", "WNBA");
        topic("1925953337020555264", "Workouts");
        topic("1925950864117702656", "WWE");

        children("Science & Technology", "Science", "Technology", "AI", "Software Development", "Robotics", "Space", "Biotech", "Electronics");
        children("Entertainment", "Movies & TV", "Streaming", "Music", "Dance", "Celebrity", "Gaming", "Anime");
        children("Business & Finance", "Business & Finance (general)", "Cryptocurrency", "Stocks", "Entrepreneurship", "Real Estate", "Personal Finance");
        children("Sports", "Sports (general)", "Athletics", "Soccer", "Bundesliga", "La Liga", "Ligue 1", "UEFA Champions League", "UEFA Europa League", "UEFA Conference League", "Basketball", "NBA", "WNBA", "American Football", "NCAA Football", "NFL", "Baseball", "MLB", "Tennis", "Cricket", "IPL", "MMA", "WWE", "Boxing", "Golf", "Racing", "Formula 1", "NASCAR", "Ice Hockey", "NHL", "Olympics", "Rugby", "Cycling", "Skiing", "Snowboarding", "Esports", "MotoGP", "Premier League", "Serie A");
        children("News", "News", "Natural Disasters");
        children("Movies & TV", "Movies & TV", "Streaming");
        children("Soccer", "Soccer", "Bundesliga", "La Liga", "Ligue 1", "UEFA Champions League", "UEFA Europa League", "UEFA Conference League");
        children("Basketball", "Basketball", "NBA", "WNBA");
        children("American Football", "American Football", "NCAA Football", "NFL");
        children("Baseball", "Baseball", "MLB");
        children("Cricket", "Cricket", "IPL");
        children("MMA", "MMA", "WWE");
        children("Racing", "Racing", "Formula 1", "NASCAR");
        children("Ice Hockey", "Ice Hockey", "NHL");
        children("Skiing", "Skiing", "Snowboarding");
        children("Health & Fitness", "Health & Fitness", "Nutrition", "Workouts");
        children("Travel", "Travel", "Aviation");
        children("Food", "Food", "Cooking", "Baking", "Restaurants", "Drinks");
        children("Pets", "Pets", "Cats", "Dogs");
        children("Family", "Family", "Marriage", "Parenting");

        production("Science & Technology", "Entertainment", "Business & Finance", "Sports", "Politics", "AI",
                "Gaming", "Cryptocurrency", "US-Iran War", "News", "Movies & TV", "Music", "Dance",
                "Celebrity", "Anime", "Soccer", "Basketball", "American Football", "Baseball", "Tennis",
                "Cricket", "MMA", "Boxing", "Golf", "Racing", "Ice Hockey", "Olympics", "Rugby", "Cycling",
                "Skiing", "Health & Fitness", "Travel", "Food", "Memes", "Beauty", "Fashion",
                "Nature & Outdoors", "Pets", "Home & Garden", "Art", "Religion", "Shopping", "Education",
                "Career", "Cars", "Motorcycles", "Relationships", "Family", "Podcasts", "Pop", "K-pop",
                "Country Music", "Electronic", "J-pop", "Rock", "Photography", "Design",
                "Software Development", "Robotics", "Space", "Biotech", "Electronics", "Stocks",
                "Entrepreneurship", "Real Estate", "Personal Finance", "Crime", "Dating", "Elections",
                "Esports", "Hip Hop", "Jazz", "Concerts", "Mental Health", "MotoGP", "Premier League",
                "Serie A", "Christianity", "Buddhism", "Hinduism", "Islam", "Judaism", "Digital Art",
                "Stocks & Economy");
    }
}
