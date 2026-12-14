package net.holcroft.reader;

/** Snapshot for a single bind. No list or account state is owned by the view. */
final class Row {
    interface Action { void run() throws Exception; }
    String id, title = "", domain = "", community = "", time = "", score = "", count = "",
            author = "", body = "", role = "", thumbnail = "", vote = "";
    boolean comment, header, collapsed, read, edited, canVote;
    int depth;
    Action open, openPost, media, up, down, overflow, share, reply, communityClick, search;
    kotlin.jvm.functions.Function1<Object,Object> sortEvents;
    Object feedState;
    Object transition;
    int feedKind;

    // The mapper cache must not keep a view model or an action callback alive.
    Row copyHeader() {
        Row row = new Row();
        row.header = true;
        row.id = id;
        row.title = title;
        row.author = author;
        row.community = community;
        row.time = time;
        row.score = score;
        row.vote = vote;
        row.count = count;
        row.canVote = canVote;
        return row;
    }
}
