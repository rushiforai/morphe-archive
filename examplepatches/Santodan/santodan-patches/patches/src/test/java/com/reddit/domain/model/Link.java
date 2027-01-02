package com.reddit.domain.model;

/** The getters the Reddit filter runtime reads from a post. */
public final class Link {
    private final String id, title, community;
    public Link(String id, String title, String community) { this.id = id; this.title = title; this.community = community; }
    public String getId() { return id; }
    public String getKindWithId() { return "t3_" + id; }
    public String getTitle() { return title; }
    public String getBody() { return ""; }
    public String getSelftext() { return ""; }
    public String getSubreddit() { return community; }
    public String getLinkFlairText() { return ""; }
    public String getLinkFlairBackgroundColor() { return ""; }
    public String getLinkFlairTextColor() { return ""; }
}
