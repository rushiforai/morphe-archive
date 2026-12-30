package com.ss.android.ugc.aweme.comment.model;

/** Test-only model matching the native manager field's declared type. */
public final class Comment {
    public String cid = "6789012345";
    public long aid = 800L;
    public String root, reply, direct, text;
    public Object created = 1_800_000_005L;
    public String getCid() { return cid; }
    public long getAwemeId() { return aid; }
    public String getRootCommentId() { return root; }
    public String getReplyId() { return reply; }
    public String getDirectReplyCid() { return direct; }
    public String getText() { return text; }
    public Object getCreateTime() { return created; }
}
