package app.tweakbox.extension.reddit;

import app.tweakbox.extension.reddit.DetailedComments.MediaKind;

/** Immutable presentation data shared by the native action row and the detailed comment view. */
final class CommentCardModel {
    final String postId;
    final String commentId;
    final String postTitle;
    final String subreddit;
    final String subredditIcon;
    final String author;
    final boolean isOP;
    final String parentAuthor;
    final boolean topLevel;
    final String timePosted;
    final String bodyMarkdown;
    final String mediaUrl;
    final MediaKind mediaKind;
    final int mediaWidth;
    final int mediaHeight;
    final int mediaCount;
    final String permalink;
    final int score;
    final boolean hasScore;
    final String scoreText;
    final String voteState;
    final boolean archived;
    final boolean canVote;
    final boolean saved;

    CommentCardModel(String postId, String commentId, String postTitle, String subreddit, String subredditIcon,
              String author, boolean isOP, String parentAuthor, boolean topLevel, String timePosted, String bodyMarkdown,
              String mediaUrl, MediaKind mediaKind, int mediaWidth, int mediaHeight, int mediaCount,
              String permalink, int score, boolean hasScore, String scoreText, String voteState,
              boolean archived, boolean canVote, boolean saved) {
        this.postId = postId;
        this.commentId = commentId;
        this.postTitle = postTitle;
        this.subreddit = subreddit;
        this.subredditIcon = subredditIcon;
        this.author = author;
        this.isOP = isOP;
        this.parentAuthor = parentAuthor;
        this.topLevel = topLevel;
        this.timePosted = timePosted;
        this.bodyMarkdown = bodyMarkdown;
        this.mediaUrl = mediaUrl;
        this.mediaKind = mediaKind == null ? MediaKind.NONE : mediaKind;
        this.mediaWidth = Math.max(0, mediaWidth);
        this.mediaHeight = Math.max(0, mediaHeight);
        this.mediaCount = Math.max(0, mediaCount);
        this.permalink = permalink;
        this.score = score;
        this.hasScore = hasScore;
        this.scoreText = scoreText;
        this.voteState = CommentMarkdown.normalizeVoteState(voteState);
        this.archived = archived;
        this.canVote = canVote;
        this.saved = saved;
    }
}
