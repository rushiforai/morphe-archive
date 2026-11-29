package io.github.sabopura.violatv.playback;

import android.app.DownloadManager;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Environment;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D14. Twitch lets only a clip's channel save it (the clip player's Download row shows to them alone).
 * While the switch is on, a clip's (⋮) menu in the clips feed gets a Download clip row above Cancel, drawn like
 * the menu's Share row. A tap asks Twitch, without the account, for the clip's files and their signed token,
 * and hands the best quality to Android's download manager, which saves it to Downloads/Twitch (no storage
 * permission on Android 10 and later) and shows its progress in the notifications.
 */
public final class ClipDownload {
    private static final int FEATURE = Features.PLAYBACK_CLIP_DOWNLOAD;
    /** Marks the row, so a menu view built again gets it once. */
    static final String MARK = "violatv.clip_download";
    static final String QUERY = "query($slug: ID!) { clip(slug: $slug) { videoQualities { quality sourceURL } "
            + "playbackAccessToken(params: {platform: \"android\", playerType: \"mobile_player\"}) { signature value } } }";
    static final String FOLDER = "Twitch";
    private static final int NAME_LENGTH = 120;
    private static final Pattern HEIGHT = Pattern.compile("^[0-9]{1,5}");

    private ClipDownload() {
    }

    /** Hook (ReplaceReturn of the clips feed menu's onCreateView): the menu's view, a clip's with the row added. */
    public static View menu(Object fragment, View root) {
        try {
            if (on() && root != null) add(fragment, root);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return root;
    }

    static void add(Object fragment, View root) {
        Object clip = clipIn(fragment);
        if (clip == null) return;
        View cancel = root.findViewById(Ids.of(root.getContext(), "cancel_button"));
        if (cancel == null || !(cancel.getParent() instanceof ViewGroup)) return;
        ViewGroup list = (ViewGroup) cancel.getParent();
        for (int i = 0; i < list.getChildCount(); i++) {
            if (MARK.equals(list.getChildAt(i).getTag())) return;
        }
        String slug = slugOf(clip);
        if (slug == null || slug.isEmpty()) return;
        String title = text(titleOf(clip));
        String channel = text(channelOf(clip));
        View row = row(root);
        row.setOnClickListener(tapped -> download(tapped, slug, title, channel));
        list.addView(row, list.indexOfChild(cancel));
    }

    /** The clip the menu is for, or null for a stream's menu. */
    static Object clipIn(Object fragment) {
        Object item = itemOf(argumentsOf(presenterOf(fragment)));
        if (item == null) return null;
        try {
            return clipOf(item);
        } catch (ClassCastException stream) {
            return null;
        }
    }

    /** A row drawn like the menu's Share row (its size, padding, press colour, icon tint and type), with Twitch's download icon. */
    static View row(View root) {
        Context context = root.getContext();
        View share = root.findViewById(Ids.of(context, "share_button"));
        View shareIcon = root.findViewById(Ids.of(context, "share_row_icon"));
        View shareText = root.findViewById(Ids.of(context, "share_row_text"));
        LinearLayout row = new LinearLayout(context);
        row.setTag(MARK);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ViewGroup.LayoutParams shareSize = share == null ? null : share.getLayoutParams();
        // The list turns plain margin params into its own when the row is added.
        ViewGroup.MarginLayoutParams size = new ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                shareSize != null ? shareSize.height : ViewGroup.LayoutParams.WRAP_CONTENT);
        if (shareSize instanceof ViewGroup.MarginLayoutParams) size.topMargin = ((ViewGroup.MarginLayoutParams) shareSize).topMargin;
        row.setLayoutParams(size);
        if (share != null) {
            row.setPadding(share.getPaddingLeft(), share.getPaddingTop(), share.getPaddingRight(), share.getPaddingBottom());
            Drawable back = share.getBackground();
            if (back != null && back.getConstantState() != null) row.setBackground(back.getConstantState().newDrawable().mutate());
        }

        ImageView icon = new ImageView(context);
        int drawable = context.getResources().getIdentifier("ic_download", "drawable", context.getPackageName());
        if (drawable != 0) icon.setImageResource(drawable);
        ViewGroup.LayoutParams iconSize = shareIcon == null ? null : shareIcon.getLayoutParams();
        int side = iconSize != null ? iconSize.width : ViewGroup.LayoutParams.WRAP_CONTENT;
        if (shareIcon instanceof ImageView) icon.setImageTintList(((ImageView) shareIcon).getImageTintList());
        row.addView(icon, new LinearLayout.LayoutParams(side, side));

        TextView text = new TextView(context);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (shareText instanceof TextView) {
            TextView model = (TextView) shareText;
            text.setTextSize(TypedValue.COMPLEX_UNIT_PX, model.getTextSize());
            text.setTextColor(model.getTextColors());
            text.setTypeface(model.getTypeface());
            if (model.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                place.setMarginStart(((ViewGroup.MarginLayoutParams) model.getLayoutParams()).getMarginStart());
            }
        }
        String label = Notice.text("Download clip", "クリップを保存");
        text.setText(label);
        row.setContentDescription(label);
        row.addView(text, place);
        return row;
    }

    /** The row's tap: the menu closes, and the clip's best file is looked up and saved. */
    static void download(View tapped, String slug, String title, String channel) {
        try {
            Context context = tapped.getContext().getApplicationContext();
            PlayerMenu.close(tapped);
            Notice.show(context, "Saving the clip", "クリップを保存しています");
            Gql.ask(FEATURE, QUERY, "slug", slug, ClipDownload::address, address -> save(context, address, fileName(channel, title, slug), title),
                    () -> Notice.show(context, "Couldn't find this clip's video", "このクリップの動画が見つかりませんでした"));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The best quality's address with the clip's signed token, which the file host asks for; null without one. */
    static String address(JSONObject data) throws Exception {
        JSONObject clip = data.optJSONObject("clip");
        JSONArray qualities = clip == null ? null : clip.optJSONArray("videoQualities");
        JSONObject token = clip == null ? null : clip.optJSONObject("playbackAccessToken");
        if (qualities == null || token == null) return null;
        String best = null;
        int bestHeight = -1;
        for (int i = 0; i < qualities.length(); i++) {
            JSONObject quality = qualities.optJSONObject(i);
            if (quality == null) continue;
            String source = quality.optString("sourceURL");
            int height = height(quality.optString("quality"));
            if (source.startsWith("https://") && height > bestHeight) {
                best = source;
                bestHeight = height;
            }
        }
        String signature = token.optString("signature");
        String value = token.optString("value");
        if (best == null || signature.isEmpty() || value.isEmpty()) return null;
        return best + (best.contains("?") ? "&" : "?") + "sig=" + URLEncoder.encode(signature, "UTF-8") + "&token=" + URLEncoder.encode(value, "UTF-8");
    }

    /** A quality's height ("1080", or 720 for "720p60"), or 0 for one that names none. */
    static int height(String quality) {
        Matcher digits = HEIGHT.matcher(quality);
        return digits.find() ? Integer.parseInt(digits.group()) : 0;
    }

    static void save(Context context, String address, String name, String title) {
        try {
            DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(address));
            request.setTitle(title.isEmpty() ? name : title);
            request.setMimeType("video/mp4");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, FOLDER + "/" + name);
            manager.enqueue(request);
        } catch (RuntimeException refused) {
            // The download manager may be turned off, or refuse the folder (Android 9 and older without the storage permission).
            Notice.show(context, "Couldn't start the download", "保存を始められませんでした");
        }
    }

    /** "Channel - Title - slug.mp4", without the characters file systems refuse. */
    static String fileName(String channel, String title, String slug) {
        StringBuilder name = new StringBuilder();
        for (String part : new String[] {channel, title, slug}) {
            String clean = part.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ").replaceAll("\\s+", " ").trim();
            if (clean.isEmpty()) continue;
            if (name.length() > 0) name.append(" - ");
            name.append(clean);
        }
        String base = name.length() > NAME_LENGTH ? name.substring(0, NAME_LENGTH).trim() : name.toString();
        return (base.isEmpty() ? "clip" : base) + ".mp4";
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of the menu fragment's presenter. */
    static Object presenterOf(Object fragment) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the presenter's menu arguments. */
    static Object argumentsOf(Object presenter) {
        return null;
    }

    /** A bridge: the patch fills this with the menu arguments' getFeedItem(). */
    static Object itemOf(Object arguments) {
        return null;
    }

    /** A bridge: the patch fills this with a clip item's getClipModel() (a cast that fails for a stream's item). */
    static Object clipOf(Object item) {
        return null;
    }

    /** A bridge: the patch fills this with ClipModel.getClipSlugId(). */
    static String slugOf(Object clip) {
        return null;
    }

    /** A bridge: the patch fills this with ClipModel.getTitle(). */
    static String titleOf(Object clip) {
        return null;
    }

    /** A bridge: the patch fills this with ClipModel.getBroadcasterDisplayName(). */
    static String channelOf(Object clip) {
        return null;
    }
}
