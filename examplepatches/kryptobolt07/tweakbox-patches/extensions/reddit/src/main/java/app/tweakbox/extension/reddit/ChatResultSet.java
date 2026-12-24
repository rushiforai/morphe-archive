package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.resource;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;

import android.app.Activity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import app.tweakbox.extension.reddit.ChatSearchMode.Tab;

/** In-memory snapshot of rendered global results so Back return paints frame 0 with zero flash. */
final class ChatResultSet {
    final ChatCache cache;
    final List<ChatSearchIndex.Match> messageMatches;
    final List<ChatSearchIndex.Match> mediaMatches;
    final List<ChatSearchIndex.Match> pinMatches;
    final List<ChatSearchIndex.Match> linkMatches;
    final List<String> unresolvedPins;
    final List<ChatPeople.Member> peopleOrChats;
    final Map<String, Integer> roomMatchCounts;
    final List<ChatSearchIndex.SenderOption> allSenders;
    final List<String> highlightTerms;
    final String warningKey;
    final String warningArg;

    ChatResultSet(ChatCache cache, List<ChatSearchIndex.Match> messageMatches,
                     List<ChatSearchIndex.Match> mediaMatches, List<ChatSearchIndex.Match> pinMatches,
                     List<ChatSearchIndex.Match> linkMatches, List<String> unresolvedPins,
                     List<ChatPeople.Member> peopleOrChats, Map<String, Integer> roomMatchCounts,
                     List<ChatSearchIndex.SenderOption> allSenders, List<String> highlightTerms,
                     String warningKey, String warningArg) {
        this.cache = cache;
        this.messageMatches = messageMatches;
        this.mediaMatches = mediaMatches;
        this.pinMatches = pinMatches;
        this.linkMatches = linkMatches;
        this.unresolvedPins = unresolvedPins;
        this.peopleOrChats = peopleOrChats;
        this.roomMatchCounts = roomMatchCounts;
        this.allSenders = allSenders;
        this.highlightTerms = highlightTerms;
        this.warningKey = warningKey;
        this.warningArg = warningArg;
    }

    private static void appendSkeletons(List<ChatSearchRows.Item> out, ChatSearchRows.Item sample, int count) {
        for (int i = 0; i < count; i++) out.add(sample);
    }

    List<ChatSearchRows.Item> buildRows(Activity activity, Tab activeTab, int renderedLimit, List<String> recents,
            ChatDirectory.Progress progress, boolean global, boolean searching, boolean loading,
            boolean showRoomRecents, boolean showSkeletons) {
        List<ChatSearchRows.Item> out = new ArrayList<>();
        if (loading) {
            if (activeTab == Tab.CHATS || activeTab == Tab.MEMBERS) {
                appendSkeletons(out, ChatSearchRows.Item.skeletonChat(), 6);
            } else if (activeTab == Tab.MEDIA) {
                appendSkeletons(out, ChatSearchRows.Item.skeletonMedia(), 3);
            } else {
                appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), 6);
            }
            return out;
        }

        if (showRoomRecents) {
            out.add(ChatSearchRows.Item.section(
                    activity.getString(string(activity, "recent")),
                    activity.getString(string(activity, "clear_recent")),
                    "clear_recents"));
            out.add(ChatSearchRows.Item.recentStrip(new ArrayList<>(recents)));
            return out;
        }

        switch (activeTab) {
            case ALL: {
                if (!searching && !recents.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "recent")),
                            activity.getString(string(activity, "clear_recent")),
                            "clear_recents"));
                    out.add(ChatSearchRows.Item.recentStrip(new ArrayList<>(recents)));
                }
                if (!peopleOrChats.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "tab_chats")), null, null));
                    int shown = Math.min(3, peopleOrChats.size());
                    for (int i = 0; i < shown; i++) {
                        out.add(chatRowItem(activity, peopleOrChats.get(i)));
                    }
                    if (peopleOrChats.size() > 3) {
                        out.add(ChatSearchRows.Item.action(
                                activity.getString(string(activity, "see_all"), peopleOrChats.size()),
                                "see_all_chats"));
                    }
                } else if (showSkeletons && progress == ChatDirectory.Progress.LISTING) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "tab_chats")), null, null));
                    appendSkeletons(out, ChatSearchRows.Item.skeletonChat(), 3);
                }
                if (!messageMatches.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "tab_messages")), null, null));
                    appendMessageRows(activity, renderedLimit, out, messageMatches, true, true);
                    if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                        appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), 2);
                    }
                } else if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "tab_messages")), null, null));
                    appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), 5);
                }
                break;
            }
            case CHATS: {
                int pinned = 0;
                while (pinned < peopleOrChats.size() && peopleOrChats.get(pinned).pinned) pinned++;
                if (pinned > 0) out.add(ChatSearchRows.Item.section(
                        activity.getString(string(activity, "pinned_header"), pinned), null, null));
                for (int i = 0; i < peopleOrChats.size(); i++) {
                    if (pinned > 0 && i == pinned) out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "other_chats")), null, null));
                    out.add(chatRowItem(activity, peopleOrChats.get(i)));
                }
                if (showSkeletons && progress == ChatDirectory.Progress.LISTING) {
                    appendSkeletons(out, ChatSearchRows.Item.skeletonChat(), peopleOrChats.isEmpty() ? 6 : 3);
                }
                break;
            }
            case MEMBERS: {
                List<ChatPeople.Member> hosts = new ArrayList<>();
                List<ChatPeople.Member> regular = new ArrayList<>();
                for (ChatPeople.Member m : peopleOrChats) {
                    if (m.host) hosts.add(m);
                    else regular.add(m);
                }
                if (!hosts.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "hosts_header"), hosts.size()), null, null));
                    for (ChatPeople.Member m : hosts) out.add(ChatSearchRows.Item.person(m));
                }
                if (!regular.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "members_header"), regular.size()), null, null));
                    for (ChatPeople.Member m : regular) out.add(ChatSearchRows.Item.person(m));
                }
                break;
            }
            case MESSAGES: {
                appendMessageRows(activity, renderedLimit, out, messageMatches, true, global);
                if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                    appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), messageMatches.isEmpty() ? 6 : 2);
                }
                break;
            }
            case MEDIA: {
                int cap = Math.min(mediaMatches.size(), renderedLimit);
                out.addAll(ChatSearchRows.Item.media(mediaMatches.subList(0, cap),
                        ChatPreferences.media(activity, ChatPreferences.MEDIA_LABELS), cache.index::mediaText));
                if (cap < mediaMatches.size()) {
                    out.add(ChatSearchRows.Item.action(
                            activity.getString(string(activity, "load_more")), "load_more"));
                }
                if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                    appendSkeletons(out, ChatSearchRows.Item.skeletonMedia(), mediaMatches.isEmpty() ? 3 : 1);
                }
                break;
            }
            case PINS: {
                int cap = Math.min(pinMatches.size(), renderedLimit);
                for (int i = 0; i < cap; i++) {
                    out.add(ChatSearchRows.Item.pin(pinMatches.get(i)));
                }
                for (String eventId : unresolvedPins) {
                    out.add(ChatSearchRows.Item.unresolvedPin(eventId));
                }
                break;
            }
            case LINKS: {
                int cap = Math.min(linkMatches.size(), renderedLimit);
                for (int i = 0; i < cap; i++) {
                    ChatSearchIndex.Match match = linkMatches.get(i);
                    for (ChatQuery.LinkHit link : match.message.links) {
                        out.add(ChatSearchRows.Item.link(match, link, global));
                    }
                }
                if (cap < linkMatches.size()) {
                    out.add(ChatSearchRows.Item.action(
                            activity.getString(string(activity, "load_more")), "load_more"));
                }
                if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                    appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), linkMatches.isEmpty() ? 6 : 2);
                }
                break;
            }
        }
        return out;
    }

    private ChatSearchRows.Item chatRowItem(Activity activity, ChatPeople.Member chat) {
        Integer hitCount = roomMatchCounts.get(chat.id);
        if (hitCount != null && hitCount > 0) {
            return ChatSearchRows.Item.person(chat, activity.getResources().getQuantityString(
                    resource(activity, "plurals", ChatSearchUi.PREFIX + "count"), hitCount, hitCount), false);
        }
        return ChatSearchRows.Item.person(chat);
    }

    private void appendMessageRows(Activity activity, int renderedLimit, List<ChatSearchRows.Item> out, List<ChatSearchIndex.Match> matches,
                                   boolean dayHeadings, boolean roomLabels) {
        int cap = Math.min(matches.size(), renderedLimit);
        Calendar cal = Calendar.getInstance();
        int prevYear = -1;
        int prevDay = -1;
        for (int i = 0; i < cap; i++) {
            ChatSearchIndex.Match m = matches.get(i);
            boolean showDay = false;
            if (dayHeadings) {
                cal.setTimeInMillis(m.message.timestamp);
                int y = cal.get(Calendar.YEAR);
                int d = cal.get(Calendar.DAY_OF_YEAR);
                showDay = (i == 0 || y != prevYear || d != prevDay);
                prevYear = y;
                prevDay = d;
            }
            out.add(ChatSearchRows.Item.message(m, showDay, roomLabels, dayHeadings));
        }
        if (cap < matches.size()) {
            out.add(ChatSearchRows.Item.action(
                    activity.getString(string(activity, "load_more")), "load_more"));
        }
    }}
