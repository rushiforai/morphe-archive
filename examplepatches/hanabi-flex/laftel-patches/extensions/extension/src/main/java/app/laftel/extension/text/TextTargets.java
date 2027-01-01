package app.laftel.extension.text;

import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import app.laftel.extension.player.PlayerOverlay;

/**
 * Decides which React Native text a long press at a window point is about.
 *
 * <p>React Native gives the native views no ids or tags, so the work title, episode titles and
 * comments are recognized from the layout (device dumps of 3.124.0 under work/test: bm-4 detail
 * screen, bm-1 portrait player page, trim-1 comment sheet):
 * <ul>
 *   <li>Work detail screen: a horizontal tab row with "에피소드" and "사용자 평" or "비슷한 작품".
 *       The work title is the largest text above that row; the same string elsewhere on the screen
 *       (collapsed header, season button) counts too. Episode rows are pressable rows that contain
 *       a running time ("47분 · 2024.01.25"); their topmost text is the title.</li>
 *   <li>Portrait player page: the vertical scroll view right below the player. The two topmost
 *       texts above its "에피소드" header are the work title and the episode title. Episode list
 *       items are rows with a running time ("23분") as above. The comment preview row starts with
 *       "댓글 N".</li>
 *   <li>Tablet player page (landscape window, tab-4 09): the video is not full width; below it a
 *       vertical scroll view holds the titles, synopsis and comment preview (no "에피소드" header:
 *       the two topmost texts are the titles), and the episode list is a separate vertical scroll
 *       view to the right below its own "에피소드" title.</li>
 *   <li>Comment sheet: a vertical list with a "댓글 N" header above it. Bodies are the texts that
 *       are not inside a pressable (user name, like and reply buttons) and are not a time, "더 보기"
 *       or the spoiler notice (the hidden text of a spoiler is never rendered).</li>
 * </ul>
 * Nothing responds over the video player: a full screen landscape player, the player area of the
 * portrait page (long press speed and the player's own gestures) or texts inside a player view.
 * Collapsed texts ("...더 보기") are one text view per line; their visible lines are joined.
 */
final class TextTargets {

    static final class Result {
        final TextView text;
        /** What the text was recognized as, or why nothing was: for the log. */
        final String reason;
        /** The text to show: the view's text, or the joined lines of a collapsed text. */
        String value;
        /** The text is collapsed ("...더 보기"): value holds only the visible lines. */
        boolean truncated;

        Result(TextView text, String reason) {
            this.text = text;
            this.reason = reason;
        }
    }

    private static final String REACT_TEXT_INTERFACE = "com.facebook.react.uimanager.ReactCompoundView";
    private static final String EPISODES_TAB = "에피소드";
    private static final String[] DETAIL_TABS = {"사용자 평", "비슷한 작품"};
    /** A comment or reply count label ("댓글", "댓글 67"); also the "답글" reply button. */
    private static final Pattern COMMENT_HEADER = Pattern.compile("^(댓글|답글)( [0-9,]+)?$");
    /** The header of a comment list always shows the count ("댓글 67", "답글 3"). */
    private static final Pattern COMMENT_LIST_HEADER = Pattern.compile("^(댓글|답글) [0-9,]+$");
    private static final Pattern RUNNING_TIME = Pattern.compile("^(\\d+시간( \\d+분)?|\\d+분)( · .*)?$");
    private static final Pattern COMMENT_TIME = Pattern.compile(
            "^(방금 ?전|\\d+ ?(초|분|시간|일|주|개월|달|년) ?전|\\d{2,4}[.\\-/]\\d{1,2}[.\\-/]\\d{1,2}\\.?)( \\(수정됨\\))?$");
    private static final Pattern MORE = Pattern.compile("^(\\.\\.\\.|…)?\\s*더 ?보기$");
    private static final Pattern MORE_SUFFIX = Pattern.compile("\\s*(\\.\\.\\.|…)\\s*더 ?보기$");
    private static final String SPOILER_NOTICE = "스포일러가 있어요!";

    private static final Map<Class<?>, Boolean> reactTextClasses = new HashMap<>();

    private TextTargets() {
    }

    static Result find(View root, int x, int y, int scope) {
        if (root.getWidth() == 0 || root.getHeight() == 0) return new Result(null, "no window");
        View hit = hitTest(root, root, x, y, 0, 0);
        if (!(hit instanceof TextView) || !isReactText(hit)) return new Result(null, "not a text");
        TextView text = (TextView) hit;
        if (!hasText(text)) return new Result(null, "empty text");

        // Never over the video player. The work detail screen's trailer is a player too, but its
        // title is drawn over it, so only a player page (or a full screen player) blocks.
        View tabs = detailTabRow(root);
        String blocked = playerBlock(root, text, tabs, x, y);
        if (blocked != null) return new Result(null, blocked);

        if (scope == TextCopy.SCOPE_ALL) {
            Result result = new Result(text, "text (all texts)");
            fillValue(result);
            return result;
        }
        Match match = targetKind(root, text, tabs);
        if (match == null) return new Result(null, "not a target item");
        if (!TextCopy.isItemOn(match.item)) return new Result(null, match.item.key + " is off");
        Result result = new Result(text, match.item.key);
        if (match.value != null) {
            result.value = match.value;
        } else {
            fillValue(result);
        }
        return result;
    }

    /** A recognized item, with the text to show when it is not just the pressed text. */
    private static final class Match {
        final TextCopy.Item item;
        final String value;

        Match(TextCopy.Item item, String value) {
            this.item = item;
            this.value = value;
        }

        Match(TextCopy.Item item) {
            this(item, null);
        }
    }

    /** Why a long press at (x, y) is over the video, or null when it is not. */
    private static String playerBlock(View root, TextView text, View tabs, int x, int y) {
        int width = root.getWidth();
        int height = root.getHeight();
        boolean landscape = width > height;
        for (View player : PlayerOverlay.shownPlayers(root)) {
            // Landscape full screen (insets for a cutout or the navigation bar allowed).
            if (landscape && player.getWidth() >= width * 0.85f && player.getHeight() >= height * 0.85f) {
                return "full screen player";
            }
            if (isDescendant(text, player)) return "inside the player";
            if (tabs != null) continue; // The work detail screen: the trailer.
            if (!contains(player, x, y)) continue;
            // A comment sheet dragged over the video still counts as the sheet.
            View list = scrollAncestor(text, ScrollView.class);
            if (list != null && hasCommentHeaderAbove(list)) continue;
            return "over the player";
        }
        return null;
    }

    /**
     * Collapsed texts ("...더 보기": synopsis, long comments) are laid out by JS one line per text
     * view, and the hidden part is not in the view tree. Join the visible lines and say so.
     */
    private static void fillValue(Result result) {
        TextView text = result.text;
        View container = collapsedContainer(text);
        if (container == null) {
            // A one-line collapsed text holds the button in the same text: "본문 ...더 보기".
            String value = text.getText().toString().trim();
            java.util.regex.Matcher tail = MORE_SUFFIX.matcher(value);
            if (tail.find() && tail.start() > 0) {
                value = value.substring(0, tail.start()).trim();
                result.truncated = true;
            }
            result.value = value;
            return;
        }
        List<TextView> lines = new ArrayList<>();
        collectTexts(container, lines);
        TextView[] sorted = lines.toArray(new TextView[0]);
        Arrays.sort(sorted, (a, b) -> top(a) != top(b) ? Integer.compare(top(a), top(b))
                : Integer.compare(left(a), left(b)));
        StringBuilder joined = new StringBuilder();
        for (TextView line : sorted) {
            String value = line.getText().toString();
            if (MORE.matcher(value.trim()).matches()) continue;
            joined.append(value);
        }
        result.value = joined.toString().trim();
        result.truncated = true;
    }

    /**
     * The view (up to three levels up) that holds text's line views and a "...더 보기" text,
     * or null when text is not part of a collapsed text.
     */
    private static View collapsedContainer(TextView text) {
        View current = text;
        for (int level = 0; level < 3; level++) {
            ViewParent parent = current.getParent();
            if (!(parent instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) parent;
            // Only a block of a few lines (collapsed comments show up to 6), not a whole screen
            // section that happens to contain a synopsis.
            if (group.getHeight() > Math.max(1, text.getHeight()) * 8) return null;
            TextView more = findTextMatching(group, MORE, 2);
            if (more != null) {
                if (more == text || top(more) + more.getHeight() <= top(text)) return null;
                return isLineBlock(group, text, more) ? group : null;
            }
            current = group;
        }
        return null;
    }

    // ---- recognition ----

    private static Match targetKind(View root, TextView text, View tabs) {
        String value = text.getText().toString().trim();

        // Comment sheet (over the player page, or anywhere a comment list has its header).
        View list = scrollAncestor(text, ScrollView.class);
        if (list != null && hasCommentHeaderAbove(list)) {
            if (COMMENT_HEADER.matcher(value).matches()) return null;
            if (isCommentChrome(value)) return null;
            // User names and buttons are pressable; a collapsed comment may be pressable too
            // (tap to expand), which is fine.
            View pressable = clickableAncestor(text, list);
            if (pressable != null && collapsedContainer(text) == null) return null;
            return new Match(TextCopy.COMMENT);
        }

        // "에피소드 줄거리" sheet ("...더 보기" of the player page): episode title and whole synopsis.
        if (list != null && hasSheetTitle(list, SYNOPSIS_SHEET)) {
            if (clickableAncestor(text, list) != null) return null;
            View content = list instanceof ViewGroup && ((ViewGroup) list).getChildCount() > 0
                    ? ((ViewGroup) list).getChildAt(0) : list;
            List<TextView> texts = new ArrayList<>();
            collectTexts(content, texts);
            boolean first = true;
            for (TextView other : texts) if (top(other) < top(text)) first = false;
            return new Match(first && texts.size() > 1 ? TextCopy.PLAYER_TITLE : TextCopy.PLAYER_SYNOPSIS);
        }

        // 신작톡: posts (list and post screen) and the comments of a post.
        Match talk = talkTarget(text, value);
        if (talk != null) return talk.item == null ? null : talk;

        // 작품 정보 (opened from the synopsis of the work detail screen).
        Match info = infoTarget(root, text, value);
        if (info != null) return info.item == null ? null : info;

        // Portrait player page (the work detail screen, when visible, is never one).
        View page = tabs == null ? pageScroll(root, text) : null;
        if (page != null) return pageMatch(text, value, page, false);

        // Tablet player page: the info column below the video, and the episode pane to its right.
        View infoColumn = tabs == null ? sideInfoScroll(root, text) : null;
        if (infoColumn != null) return pageMatch(text, value, infoColumn, true);
        View pane = tabs == null ? sidePane(root, text) : null;
        if (pane != null) return isEpisodeTitle(text, pane) ? new Match(TextCopy.PLAYER_EPISODE) : null;

        // Work detail screen.
        if (tabs != null) {
            View screen = screenAncestor(tabs, root);
            if (screen != null) {
                // The same title elsewhere (collapsed top bar, season button) counts too, so the
                // title is compared by text, wherever that text is.
                TextView title = largestTextAbove(screen, top(tabs));
                if (title != null && (title == text || value.equals(title.getText().toString().trim()))) {
                    return new Match(TextCopy.DETAIL_TITLE);
                }
                if (isDescendant(text, screen)) {
                    if (isEpisodeTitle(text, screen)) return new Match(TextCopy.DETAIL_EPISODE);
                    if (isEpisodeSynopsis(text, screen)) return new Match(TextCopy.DETAIL_SYNOPSIS);
                }
            }
        }
        return null;
    }

    /**
     * A text of the player page. Phone: the page scroll view, where the titles and the synopsis are
     * above its "에피소드" header. Tablet (side): the info column, which has no header (the episode
     * list is a separate pane), so all of it is above.
     */
    private static Match pageMatch(TextView text, String value, View page, boolean side) {
        View row = clickableAncestor(text, page);
        if (row != null && isCommentPreview(row, text)) return new Match(TextCopy.PLAYER_COMMENT);
        if (isEpisodeTitle(text, page)) return new Match(TextCopy.PLAYER_EPISODE);
        int above = Integer.MAX_VALUE;
        if (side) {
            // No "에피소드" header in the info column: the comment preview ("댓글 N") ends the
            // synopsis part (review #4).
            TextView comments = firstCommentHeader(page);
            if (comments != null) {
                if (top(text) >= top(comments)) return null;
                above = top(comments);
            }
        } else {
            View header = findText(page, EPISODES_TAB);
            if (header == null || top(text) >= top(header)) return null;
            above = top(header);
        }
        if (isTopTwo(page, text, above)) return new Match(TextCopy.PLAYER_TITLE);
        // Below the titles and above "에피소드": the episode synopsis (often collapsed, one
        // text per line with "...더 보기"). Buttons there are pressable texts.
        if (MORE.matcher(value).matches()) return null;
        if (row != null && collapsedContainer(text) == null && lineBlock(text) == null
                && !MORE_SUFFIX.matcher(value).find()
                && !(isOnlyText(row, text) && text.getWidth() >= page.getWidth() * 0.6f)) {
            return null; // A button on the page.
        }
        if (collapsedContainer(text) == null) {
            // Exactly two lines that fit: line texts without "...더 보기" (GradientClippedText).
            View block = lineBlock(text);
            if (block != null) return new Match(TextCopy.PLAYER_SYNOPSIS, joinLines(block));
        }
        return new Match(TextCopy.PLAYER_SYNOPSIS);
    }

    // ---- 신작톡 ----

    private static final String POST_MENU = "게시글 메뉴";
    private static final Pattern LIKED_BY = Pattern.compile("^[0-9,]+명이 좋아합니다\\.?$");

    /**
     * 신작톡 posts carry a "게시글 메뉴" button (talk-dump 02, 05, 07). The body is below the author
     * line: a pressable text in the list (tap opens the post), a plain text on the post screen.
     * Moment cards, the comment preview and the like and comment buttons are pressables inside the
     * post. On the post screen the comments follow as flat siblings: name, body, time.
     *
     * @return a match, a match with a null item for "a 신작톡 text that is not a target", or null
     *         when the text is not on a 신작톡 screen.
     */
    private static Match talkTarget(TextView text, String value) {
        View post = null;
        View menu = null;
        View current = text;
        for (int level = 0; level < 3 && post == null; level++) {
            ViewParent parent = current.getParent();
            if (!(parent instanceof ViewGroup)) break;
            ViewGroup group = (ViewGroup) parent;
            // The menu is a direct child of the post (the post screen's comments are siblings of
            // the post block, so a deeper search would take them for the post).
            menu = findDescription(group, POST_MENU, 1);
            if (menu != null && menu != group) post = group;
            current = group;
        }
        if (post != null && top(text) >= top(menu) + menu.getHeight()) {
            if (clickableAncestor(text, post) != null) return new Match(null); // Moment card, preview, buttons.
            if (LIKED_BY.matcher(value).matches() || COMMENT_HEADER.matcher(value).matches()
                    || isCommentChrome(value) || "좋아요".equals(value)) {
                return new Match(null);
            }
            return new Match(TextCopy.TALK_POST);
        }
        // A comment of the post screen: in the same scroll content as a post, followed by its time.
        View scroll = scrollAncestor(text, ScrollView.class);
        if (scroll == null || findDescription(scroll, POST_MENU, 6) == null) return null;
        if (post != null) return new Match(null); // Author line of the post.
        if (isCommentChrome(value) || clickableAncestor(text, scroll) != null) return new Match(null);
        return isFollowedByTime(text) ? new Match(TextCopy.TALK_COMMENT) : new Match(null);
    }

    /** Whether the next text below text among its siblings ("더 보기" skipped) is a time ("2개월 전"). */
    private static boolean isFollowedByTime(TextView text) {
        ViewParent parent = text.getParent();
        if (!(parent instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) parent;
        TextView next = null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!(child instanceof TextView) || child == text || child.getVisibility() != View.VISIBLE) continue;
            TextView t = (TextView) child;
            String v = t.getText() == null ? "" : t.getText().toString().trim();
            if (v.isEmpty() || MORE.matcher(v).matches()) continue;
            if (top(t) <= top(text)) continue;
            if (next == null || top(t) < top(next)) next = t;
        }
        return next != null && COMMENT_TIME.matcher(next.getText().toString().trim()).matches();
    }

    // ---- 작품 정보 ----

    private static final String INFO_SCREEN = "작품 정보";
    private static final String[] INFO_SECTIONS = {
            "줄거리", "태그", "성우 정보", "제작 정보", "수상 이력", "등급 및 내용정보"};

    /**
     * The 작품 정보 page (copy-2 dump 12, talk-dump 10): a top bar titled "작품 정보", then a scroll
     * view of sections, each a heading text ("줄거리", "성우 정보", "제작 정보", …) followed by its
     * lines ("레인 갈란드 역  야마시타 다이키", "제작  P.A.Works"). A long press on a cast or staff
     * line (or on the heading) shows the whole section, one line each.
     */
    private static Match infoTarget(View root, TextView text, String value) {
        View scroll = scrollAncestor(text, ScrollView.class);
        if (scroll == null || !isInfoScreen(root, scroll)) return null;
        // Sections and rows may each be wrapped in a view, or flattened away: read the whole page.
        View content = scroll instanceof ViewGroup && ((ViewGroup) scroll).getChildCount() > 0
                ? ((ViewGroup) scroll).getChildAt(0) : scroll;
        List<TextView> texts = new ArrayList<>();
        collectTexts(content, texts);
        TextView[] sorted = texts.toArray(new TextView[0]);
        Arrays.sort(sorted, (a, b) -> top(a) != top(b) ? Integer.compare(top(a), top(b))
                : Integer.compare(left(a), left(b)));
        // The section of the pressed text: the last heading at or above it.
        int heading = -1;
        int index = -1;
        for (int i = 0; i < sorted.length; i++) {
            if (isInfoHeading(sorted[i])) heading = i;
            if (sorted[i] == text) {
                index = i;
                break;
            }
        }
        if (index < 0 || heading < 0) return new Match(null);
        String name = sorted[heading].getText().toString().trim();
        TextCopy.Item item;
        if ("줄거리".equals(name)) item = TextCopy.INFO_SYNOPSIS;
        else if ("성우 정보".equals(name)) item = TextCopy.INFO_CAST;
        else if ("제작 정보".equals(name)) item = TextCopy.INFO_STAFF;
        else return new Match(null);
        if (clickableAncestor(text, content) != null) return new Match(null); // Tags.
        // The section ends at the next heading, or at a gap wider than between lines (the
        // copyright line at the bottom has no heading).
        StringBuilder section = new StringBuilder();
        boolean included = index == heading; // A long press on the heading shows the section.
        int bottom = top(sorted[heading]) + sorted[heading].getHeight();
        for (int i = heading + 1; i < sorted.length && !isInfoHeading(sorted[i]); i++) {
            TextView line = sorted[i];
            if (clickableAncestor(line, content) != null) continue;
            String lineValue = line.getText().toString().trim();
            if (COPYRIGHT.matcher(lineValue).find()) break;
            if (section.length() > 0 && top(line) - bottom > dp(content, 16)) break;
            if (section.length() > 0) section.append('\n');
            section.append(line.getText().toString().trim());
            bottom = top(line) + line.getHeight();
            if (line == text) included = true;
        }
        if (!included) return new Match(null);
        if (section.length() == 0) return new Match(null);
        return new Match(item, section.toString());
    }

    private static final Pattern COPYRIGHT = Pattern.compile("^(©|ⓒ|\\(c\\)|copyright)", Pattern.CASE_INSENSITIVE);

    private static boolean isInfoHeading(TextView text) {
        String value = text.getText().toString().trim();
        for (String section : INFO_SECTIONS) if (section.equals(value)) return true;
        return false;
    }

    /** A visible top bar titled "작품 정보" above the scroll view. */
    private static boolean isInfoScreen(View root, View scroll) {
        ViewParent parent = scroll.getParent();
        for (int level = 0; level < 3 && parent instanceof ViewGroup; level++) {
            ViewGroup group = (ViewGroup) parent;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child == scroll) continue;
                TextView title = findTextMatching(child, Pattern.compile("^" + INFO_SCREEN + "$"), 3);
                if (title != null && top(title) + title.getHeight() <= top(scroll) + dp(scroll, 4)) {
                    int cx = left(title) + title.getWidth() / 2;
                    int cy = top(title) + title.getHeight() / 2;
                    View hit = hitTest(root, root, cx, cy, 0, 0);
                    return hit != null && isDescendant(hit, child);
                }
            }
            parent = group.getParent();
        }
        return false;
    }

    /** The view with this content description, searching depth levels down, or null. */
    private static View findDescription(View view, String description, int depth) {
        if (view.getVisibility() != View.VISIBLE) return null;
        CharSequence d = view.getContentDescription();
        if (d != null && description.contentEquals(d)) return view;
        if (depth > 0 && view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findDescription(group.getChildAt(i), description, depth - 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * The nearest ancestor (up to three levels, a few lines tall) whose texts are all lines of one
     * text with text among them, when there are at least two lines; else null.
     */
    private static View lineBlock(TextView text) {
        View current = text;
        View found = null;
        for (int level = 0; level < 3; level++) {
            ViewParent parent = current.getParent();
            if (!(parent instanceof ViewGroup)) break;
            ViewGroup group = (ViewGroup) parent;
            if (group.getHeight() > Math.max(1, text.getHeight()) * 8) break;
            List<TextView> texts = new ArrayList<>();
            collectTexts(group, texts);
            if (texts.size() >= 2 && isLineBlock(group, text, null)) found = group;
            current = group;
        }
        return found;
    }

    /** The texts of a line block, top to bottom, joined as one string ("더 보기" left out). */
    private static String joinLines(View block) {
        List<TextView> lines = new ArrayList<>();
        collectTexts(block, lines);
        TextView[] sorted = lines.toArray(new TextView[0]);
        Arrays.sort(sorted, (a, b) -> top(a) != top(b) ? Integer.compare(top(a), top(b))
                : Integer.compare(left(a), left(b)));
        StringBuilder joined = new StringBuilder();
        for (TextView line : sorted) {
            String value = line.getText().toString();
            if (MORE.matcher(value.trim()).matches()) continue;
            joined.append(value);
        }
        return joined.toString().trim();
    }

    /**
     * Whether every text of group except "더 보기" is a line of one text: same left edge as text,
     * about the same height, stacked without gaps, with "더 보기" on the last line. A header block
     * (rating, title, genres, buttons, synopsis) is not.
     */
    private static boolean isLineBlock(View group, TextView text, TextView more) {
        List<TextView> texts = new ArrayList<>();
        collectTexts(group, texts);
        int slack = dp(group, 4);
        List<TextView> lines = new ArrayList<>();
        for (TextView t : texts) {
            if (t == more) continue;
            if (Math.abs(left(t) - left(text)) > slack) return false;
            if (Math.abs(t.getHeight() - text.getHeight()) > slack) return false;
            lines.add(t);
        }
        if (lines.isEmpty() || !lines.contains(text)) return false;
        TextView[] sorted = lines.toArray(new TextView[0]);
        Arrays.sort(sorted, (a, b) -> Integer.compare(top(a), top(b)));
        for (int i = 1; i < sorted.length; i++) {
            int gap = top(sorted[i]) - (top(sorted[i - 1]) + sorted[i - 1].getHeight());
            if (Math.abs(gap) > slack) return false;
        }
        if (more == null) return true;
        TextView last = sorted[sorted.length - 1];
        int moreCenter = top(more) + more.getHeight() / 2;
        return moreCenter >= top(last) && moreCenter <= top(last) + last.getHeight();
    }

    /** A list whose header ("댓글 67") sits above it, within a few levels up. */
    private static boolean hasCommentHeaderAbove(View list) {
        int listTop = top(list);
        int slack = dp(list, 24);
        View current = list;
        for (int level = 0; level < 4; level++) {
            ViewParent parent = current.getParent();
            if (!(parent instanceof ViewGroup)) return false;
            ViewGroup group = (ViewGroup) parent;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child == current) continue;
                TextView header = findTextMatching(child, COMMENT_LIST_HEADER, 3);
                if (header != null && top(header) + header.getHeight() <= listTop + slack
                        && top(header) >= listTop - dp(list, 200)) {
                    return true;
                }
            }
            current = group;
        }
        return false;
    }

    private static boolean isCommentChrome(String value) {
        return COMMENT_TIME.matcher(value).matches() || MORE.matcher(value).matches()
                || value.startsWith(SPOILER_NOTICE) || value.matches("^[0-9,]+$") || "답글".equals(value);
    }

    /** The preview row of the player page: "댓글 67" and the latest comment in one pressable. */
    private static boolean isCommentPreview(View row, TextView text) {
        List<TextView> texts = new ArrayList<>();
        collectTexts(row, texts);
        boolean header = false;
        for (TextView t : texts) {
            if (COMMENT_HEADER.matcher(t.getText().toString().trim()).matches()) header = true;
        }
        String value = text.getText().toString().trim();
        return header && !COMMENT_HEADER.matcher(value).matches() && !isCommentChrome(value);
    }

    /** The topmost text of a pressable row that shows a running time ("23분", "47분 · 2024.01.25"). */
    private static boolean isEpisodeTitle(TextView text, View within) {
        View row = clickableAncestor(text, within);
        if (row == null) return false;
        List<TextView> texts = new ArrayList<>();
        collectTexts(row, texts);
        boolean hasTime = false;
        TextView topmost = null;
        for (TextView t : texts) {
            String value = t.getText().toString().trim();
            if (RUNNING_TIME.matcher(value).matches()) {
                hasTime = true;
                continue;
            }
            if (topmost == null || top(t) < top(topmost)
                    || (top(t) == top(topmost) && left(t) < left(topmost))) {
                topmost = t;
            }
        }
        return hasTime && topmost == text;
    }

    /** Whether text is the only text inside view (a one-line synopsis in its pressable wrapper). */
    private static boolean isOnlyText(View view, TextView text) {
        List<TextView> texts = new ArrayList<>();
        collectTexts(view, texts);
        return texts.size() == 1 && texts.get(0) == text;
    }

    /** The episode synopsis of a row with a running time: the text below the time line. */
    private static boolean isEpisodeSynopsis(TextView text, View within) {
        View row = clickableAncestor(text, within);
        if (row == null) return false;
        List<TextView> texts = new ArrayList<>();
        collectTexts(row, texts);
        TextView time = null;
        for (TextView t : texts) {
            if (RUNNING_TIME.matcher(t.getText().toString().trim()).matches()) time = t;
        }
        return time != null && time != text && top(text) >= top(time) + time.getHeight();
    }

    /** Whether text is one of the two topmost texts of the page above y (work title, episode title). */
    private static boolean isTopTwo(View page, TextView text, int above) {
        List<TextView> texts = new ArrayList<>();
        collectTexts(page, texts);
        List<TextView> candidates = new ArrayList<>();
        for (TextView t : texts) {
            if (top(t) < above) candidates.add(t);
        }
        TextView[] sorted = candidates.toArray(new TextView[0]);
        Arrays.sort(sorted, (a, b) -> top(a) != top(b) ? Integer.compare(top(a), top(b))
                : Integer.compare(left(a), left(b)));
        for (int i = 0; i < Math.min(2, sorted.length); i++) {
            if (sorted[i] == text) return true;
        }
        return false;
    }

    /** The portrait player page: a vertical scroll view starting right below a full-width player. */
    private static View pageScroll(View root, TextView text) {
        if (root.getWidth() >= root.getHeight()) return null;
        for (View player : PlayerOverlay.shownPlayers(root)) {
            if (player.getWidth() < root.getWidth() - 2) continue;
            int bottom = top(player) + player.getHeight();
            for (View scroll = scrollAncestor(text, ScrollView.class); scroll != null;
                    scroll = scrollAncestor(scroll, ScrollView.class)) {
                if (Math.abs(top(scroll) - bottom) <= dp(root, 8) && findText(scroll, EPISODES_TAB) != null) {
                    return scroll;
                }
            }
        }
        return null;
    }

    /**
     * A player of the tablet player page (landscape window): not full screen, at least half the
     * window wide, with the episode list in a pane to its right (tab-4 09: player [0,41][2043,1190]
     * in a 2560x1600 window). Null in a portrait window and for a full screen player.
     */
    private static List<View> sidePlayers(View root) {
        List<View> result = new ArrayList<>();
        if (root.getWidth() <= root.getHeight()) return result;
        // The same player the overlay uses for the page (review #7).
        View player = PlayerOverlay.pagePlayer(root);
        if (player != null) result.add(player);
        return result;
    }

    /** The topmost "댓글 N" text in view, or null. */
    private static TextView firstCommentHeader(View view) {
        List<TextView> texts = new ArrayList<>();
        collectTexts(view, texts);
        TextView best = null;
        for (TextView t : texts) {
            if (COMMENT_HEADER.matcher(t.getText().toString().trim()).matches() && (best == null || top(t) < top(best))) {
                best = t;
            }
        }
        return best;
    }

    /** Tablet player page: the vertical scroll view right below the player (titles, synopsis, comments). */
    private static View sideInfoScroll(View root, TextView text) {
        for (View player : sidePlayers(root)) {
            int bottom = top(player) + player.getHeight();
            for (View scroll = scrollAncestor(text, ScrollView.class); scroll != null;
                    scroll = scrollAncestor(scroll, ScrollView.class)) {
                if (Math.abs(top(scroll) - bottom) <= dp(root, 8) && Math.abs(left(scroll) - left(player)) <= dp(root, 8)
                        && scroll.getWidth() <= player.getWidth() + dp(root, 8)) {
                    return scroll;
                }
            }
        }
        return null;
    }

    /** Tablet player page: the episode pane, a vertical scroll view right of the player below an "에피소드" title. */
    private static View sidePane(View root, TextView text) {
        for (View player : sidePlayers(root)) {
            int right = left(player) + player.getWidth();
            for (View scroll = scrollAncestor(text, ScrollView.class); scroll != null;
                    scroll = scrollAncestor(scroll, ScrollView.class)) {
                if (left(scroll) < right - dp(root, 8)) continue;
                ViewParent parent = scroll.getParent();
                View title = parent instanceof View ? findText((View) parent, EPISODES_TAB) : null;
                if (title != null && !isDescendant(title, scroll) && top(title) < top(scroll)
                        && top(scroll) - (top(title) + title.getHeight()) <= dp(root, 40)) {
                    return scroll;
                }
            }
        }
        return null;
    }

    /**
     * The tab row of the work detail screen ("에피소드", "사용자 평", "비슷한 작품"), when it is the
     * visible screen (the topmost view at its first tab belongs to it).
     */
    private static View detailTabRow(View root) {
        List<View> rows = new ArrayList<>();
        collectHorizontalScrolls(root, rows);
        for (View row : rows) {
            View episodes = findText(row, EPISODES_TAB);
            if (episodes == null) continue;
            boolean other = false;
            for (String tab : DETAIL_TABS) {
                if (findText(row, tab) != null) other = true;
            }
            if (!other) continue;
            int cx = left(episodes) + episodes.getWidth() / 2;
            int cy = top(episodes) + episodes.getHeight() / 2;
            View hit = hitTest(root, root, cx, cy, 0, 0);
            if (hit != null && isDescendant(hit, row)) return row;
        }
        return null;
    }

    /**
     * The visible work detail screen: its title, and the two buttons at the right end of its top bar.
     * The app gives those no label; they are the last two small pressables without text up there
     * (v3126-1 03-c, v3126-tab 04). The bar does not scroll, the tab row may be scrolled out of the
     * window: whether the screen is on top is decided by the share button.
     */
    static WorkScreen workScreen(View root) {
        List<View> rows = new ArrayList<>();
        collectHorizontalScrolls(root, rows);
        for (View row : rows) {
            if (findText(row, EPISODES_TAB) == null) continue;
            boolean other = false;
            for (String tab : DETAIL_TABS) if (findText(row, tab) != null) other = true;
            if (!other) continue;
            View screen = screenAncestor(row, root);
            if (screen == null) continue;
            // Only in the header with the tab row: a list scrolled up behind it has large texts too (the
            // average rating, larger than a long title that was shrunk to fit).
            View header = row;
            while (header.getParent() != screen) header = (View) header.getParent();
            // At any height: while the header collapses, the title slides under the tab row and only the
            // small rating badge stays above it (clipboard-ph T4).
            TextView title = largestTextAbove(header, Integer.MAX_VALUE);
            View[] buttons = title == null ? null : topBarButtons(screen, root);
            if (buttons == null || PlayerOverlay.isCovered(root, buttons[0])) continue;
            return new WorkScreen(title.getText().toString().replaceAll("\\s+", " ").trim(), buttons[0], buttons[1]);
        }
        return null;
    }

    /** {share, more} of the top bar next to or inside screen, or null. */
    private static View[] topBarButtons(View screen, View root) {
        View scope = screen;
        while (scope != null && scope != root && scope.getId() != android.R.id.content) {
            List<View> found = new ArrayList<>();
            collectTopBarButtons(scope, root, found);
            if (found.size() >= 2) {
                View[] sorted = found.toArray(new View[0]);
                Arrays.sort(sorted, (a, b) -> Integer.compare(left(a), left(b)));
                View share = sorted[sorted.length - 2];
                View more = sorted[sorted.length - 1];
                int gap = left(more) - left(share) - share.getWidth();
                int shift = top(more) + more.getHeight() / 2 - top(share) - share.getHeight() / 2;
                if (gap >= -dp(root, 4) && gap <= dp(root, 24) && Math.abs(shift) <= dp(root, 4)) {
                    return new View[]{share, more};
                }
            }
            ViewParent parent = scope.getParent();
            scope = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    private static void collectTopBarButtons(View view, View root, List<View> out) {
        if (view.getVisibility() != View.VISIBLE) return;
        int small = dp(root, 72);
        if (view.isClickable() && view.getWidth() > 0 && view.getWidth() <= small && view.getHeight() <= small) {
            android.view.WindowInsets insets = root.getRootWindowInsets();
            int bar = (insets == null ? 0 : insets.getSystemWindowInsetTop()) + small;
            int cy = top(view) + view.getHeight() / 2;
            List<TextView> texts = new ArrayList<>();
            collectTexts(view, texts);
            if (cy >= 0 && cy <= bar && left(view) >= root.getWidth() / 2 && texts.isEmpty()) out.add(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectTopBarButtons(group.getChildAt(i), root, out);
        }
    }

    /** The first ancestor of view that is nearly as tall as the window: the screen. */
    private static View screenAncestor(View view, View root) {
        ViewParent parent = view.getParent();
        while (parent instanceof View) {
            View p = (View) parent;
            if (p.getHeight() >= root.getHeight() * 0.85f) return p;
            parent = p.getParent();
        }
        return null;
    }

    /** The largest text (by font size, then line height) of screen laid out above window y. */
    private static TextView largestTextAbove(View screen, int above) {
        List<TextView> texts = new ArrayList<>();
        collectTexts(screen, texts);
        TextView best = null;
        float bestSize = 0;
        float bestLine = 0;
        for (TextView t : texts) {
            if (top(t) + t.getHeight() > above) continue;
            // Buttons ("5화 재생하기") and the synopsis are pressable; the title is not. A long
            // title is shrunk to fit (adjustsFontSizeToFit), so it may not be the largest otherwise.
            if (clickableAncestor(t, screen) != null) continue;
            float size = fontSize(t);
            float line = t.getHeight() / (float) Math.max(1, t.getLineCount());
            if (best == null || size > bestSize + 0.5f || (Math.abs(size - bestSize) <= 0.5f && line > bestLine)) {
                best = t;
                bestSize = size;
                bestLine = line;
            }
        }
        return best;
    }

    /**
     * Font size in pixels. React Native sets the size with AbsoluteSizeSpan on the text, not with
     * setTextSize, so the largest span size wins over the view's own size.
     */
    private static float fontSize(TextView view) {
        float size = view.getTextSize();
        CharSequence text = view.getText();
        if (text instanceof Spanned) {
            AbsoluteSizeSpan[] spans = ((Spanned) text).getSpans(0, text.length(), AbsoluteSizeSpan.class);
            float density = view.getResources().getDisplayMetrics().scaledDensity;
            float largest = 0;
            for (AbsoluteSizeSpan span : spans) {
                float px = span.getDip() ? span.getSize() * density : span.getSize();
                if (px > largest) largest = px;
            }
            if (largest > 0) size = largest;
        }
        return size;
    }

    // ---- view tree helpers ----

    static boolean isReactText(View view) {
        Class<?> cls = view.getClass();
        Boolean cached = reactTextClasses.get(cls);
        if (cached == null) {
            cached = implementsInterface(cls, REACT_TEXT_INTERFACE);
            reactTextClasses.put(cls, cached);
        }
        return cached;
    }

    private static boolean implementsInterface(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            for (Class<?> i : c.getInterfaces()) {
                if (name.equals(i.getName()) || implementsInterface(i, name)) return true;
            }
        }
        return false;
    }

    private static boolean hasText(TextView view) {
        CharSequence text = view.getText();
        return text != null && text.toString().trim().length() > 0;
    }

    private static final String SYNOPSIS_SHEET = "에피소드 줄거리";

    /** Whether a direct sibling of scroll (its sheet's header) is the text title, above it. */
    private static boolean hasSheetTitle(View scroll, String title) {
        ViewParent parent = scroll.getParent();
        if (!(parent instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) parent;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof TextView && child.getVisibility() == View.VISIBLE
                    && title.equals(((TextView) child).getText().toString().trim())
                    && top(child) < top(scroll)) {
                return true;
            }
        }
        return false;
    }

    private static <T> View scrollAncestor(View view, Class<T> type) {
        ViewParent parent = view.getParent();
        while (parent instanceof View) {
            if (type.isInstance(parent)) return (View) parent;
            parent = parent.getParent();
        }
        return null;
    }

    /** The nearest clickable ancestor of view below stop (exclusive), or null. */
    private static View clickableAncestor(View view, View stop) {
        ViewParent parent = view.getParent();
        while (parent instanceof View && parent != stop) {
            View p = (View) parent;
            if (p.isClickable()) return p;
            parent = p.getParent();
        }
        return null;
    }

    private static void collectTexts(View view, List<TextView> out) {
        if (view.getVisibility() != View.VISIBLE || out.size() >= 400) return;
        if (view instanceof TextView) {
            if (isReactText(view) && hasText((TextView) view)) out.add((TextView) view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectTexts(group.getChildAt(i), out);
        }
    }

    private static void collectHorizontalScrolls(View view, List<View> out) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view instanceof HorizontalScrollView && view.isShown()) out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectHorizontalScrolls(group.getChildAt(i), out);
        }
    }

    private static TextView findText(View view, String expected) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            return text != null && expected.contentEquals(text.toString().trim()) ? (TextView) view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findText(group.getChildAt(i), expected);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static TextView findTextMatching(View view, Pattern pattern, int depth) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            return text != null && pattern.matcher(text.toString().trim()).matches() ? (TextView) view : null;
        }
        if (depth > 0 && view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findTextMatching(group.getChildAt(i), pattern, depth - 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean isDescendant(View view, View ancestor) {
        View current = view;
        while (current != null) {
            if (current == ancestor) return true;
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    private static boolean contains(View view, int x, int y) {
        int[] at = new int[2];
        view.getLocationInWindow(at);
        return x >= at[0] && y >= at[1] && x < at[0] + view.getWidth() && y < at[1] + view.getHeight();
    }

    private static int top(View view) {
        int[] at = new int[2];
        view.getLocationInWindow(at);
        return at[1];
    }

    private static int left(View view) {
        int[] at = new int[2];
        view.getLocationInWindow(at);
        return at[0];
    }

    private static int dp(View view, float value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    // ---- hit test (as in PlayerOverlay: topmost view that paints at the point) ----

    /** The topmost view that draws something at window (x, y); (parentX, parentY) is its parent's origin. */
    private static View hitTest(View root, View view, int x, int y, float parentX, float parentY) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.01f) return null;
        float left = view == root ? 0 : parentX + view.getLeft() + view.getTranslationX();
        float top = view == root ? 0 : parentY + view.getTop() + view.getTranslationY();
        if (x < left || y < top || x >= left + view.getWidth() || y >= top + view.getHeight()) return null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            float childX = left - view.getScrollX();
            float childY = top - view.getScrollY();
            int[] order = drawingOrder(group);
            for (int position = order.length - 1; position >= 0; position--) {
                View hit = hitTest(root, group.getChildAt(order[position]), x, y, childX, childY);
                if (hit != null) return hit;
            }
        }
        return paints(view) || (view instanceof TextView && hasText((TextView) view)) ? view : null;
    }

    private static boolean paints(View view) {
        Drawable background = view.getBackground();
        if (background != null && background.getOpacity() != PixelFormat.TRANSPARENT) return true;
        if (view instanceof ImageView) return ((ImageView) view).getDrawable() != null;
        return view instanceof android.view.SurfaceView || view instanceof android.view.TextureView;
    }

    private static boolean customOrder(ViewGroup group) throws Exception {
        Method method = ViewGroup.class.getDeclaredMethod("isChildrenDrawingOrderEnabled");
        method.setAccessible(true);
        return (Boolean) method.invoke(group);
    }

    /** Child indices in drawing order: Z first, then the group's custom order, else index order. */
    private static int[] drawingOrder(ViewGroup group) {
        int count = group.getChildCount();
        Integer[] order = new Integer[count];
        for (int i = 0; i < count; i++) order[i] = i;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                for (int position = 0; position < count; position++) {
                    int index = group.getChildDrawingOrder(position);
                    if (index < 0 || index >= count) throw new IllegalStateException("bad order");
                    order[position] = index;
                }
            } else if (customOrder(group)) {
                // Before API 29 only the protected getChildDrawingOrder(int, int) exists.
                Method method = ViewGroup.class.getDeclaredMethod("getChildDrawingOrder", int.class, int.class);
                method.setAccessible(true);
                for (int position = 0; position < count; position++) {
                    int index = (Integer) method.invoke(group, count, position);
                    if (index < 0 || index >= count) throw new IllegalStateException("bad order");
                    order[position] = index;
                }
            }
        } catch (Throwable ex) {
            for (int i = 0; i < count; i++) order[i] = i;
        }
        Arrays.sort(order, (a, b) -> Float.compare(group.getChildAt(a).getZ(), group.getChildAt(b).getZ()));
        int[] result = new int[count];
        for (int i = 0; i < count; i++) result[i] = order[i];
        return result;
    }
}
