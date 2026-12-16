package app.template.extension.mxplayer;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import com.mxtech.videoplayer.ActivityScreen;
import com.mxtech.videoplayer.ad.local.netstream.NetworkStreamHistoryActivity;
import com.mxtech.videoplayer.ad.online.model.bean.next.TileResource;

import java.util.List;
import java.util.Locale;

/**
 * Offline "Network Stream" surfaces for the Bring back network stream card.
 *
 * <p>Entry points (all reachable from patched MX Player 3.7.1 code):
 * <ul>
 *   <li>{@link #show(Context)} — Play Link sheet (header + URL field + Cancel /
 *       Play, History in the header), styled after mpvRx's PlayLinkSheet and
 *       floating above the bottom edge as a rounded card. Opened from the Me-tab
 *       grid tile (k7 dispatch) and from the FAB menu's Open Link.</li>
 *   <li>{@link #showFab(Context, View, Uri)} — mpvRx-style FAB speed dial (pill
 *       buttons with icons anchored above the FAB), opened from the FAB click paths;
 *       falls back to a plain list dialog when no anchor view is available.</li>
 *   <li>{@link #playExplicit(Context, Uri)} — result of the FAB menu's Open File picker
 *       (wired from ActivityList.onActivityResult with request code {@link #OPEN_FILE_REQUEST}).</li>
 *   <li>{@link #renameTiles(List)} — always-on chip rename applied in local/tiles/a.g.</li>
 * </ul>
 *
 * <p>The FAB artwork itself stays stock — this class never restyles it.
 *
 * <p>All playback/history calls delegate to the stock MX Player 3.7.1 APIs
 * (ActivityScreen.A6, NetworkStreamHistoryActivity) — nothing here touches the
 * network itself.
 */
public final class NetworkStreamMenu {

    /** Must match BringBackNetworkStreamPatch's onActivityResult request code (0x7A7A). */
    public static final int OPEN_FILE_REQUEST = 31354;

    // Stock MX Player drawable ids (verified against resources.arsc of 3.7.1):
    private static final int ICON_NETWORK_STREAM = 0x7f0814fe; // ic_network_stream
    private static final int ICON_FILE = 0x7f08133b;           // ic_file
    private static final int ICON_RECENTLY = 0x7f08158d;       // ic_recently_played
    private static final int ICON_LINK = 0x7f081724;           // link

    // Refined, theme-aware palette (selected per detected theme in show()/showFab()).
    private static final int ACCENT_DARK = 0xFF4C7DF0;
    private static final int ACCENT_LIGHT = 0xFF3E6FE0;
    private static final int CARD_DARK = 0xFF20242B;
    private static final int CARD_LIGHT = 0xFFFFFFFF;
    private static final int STROKE_DARK = 0xFF363C46;
    private static final int STROKE_LIGHT = 0xFFE2E6EB;
    private static final int TEXT_DARK = 0xFFEDF0F4;
    private static final int TEXT_LIGHT = 0xFF1B1E23;
    private static final int SUB_DARK = 0xFF9BA3AE;
    private static final int SUB_LIGHT = 0xFF6B727B;
    private static final int ERROR_DARK = 0xFFE5544F;
    private static final int ERROR_LIGHT = 0xFFD33A34;
    private static final int ON_ACCENT = 0xFFFFFFFF;

    private NetworkStreamMenu() {}

    /**
     * Detects the app theme from a throwaway view's default text color — that color
     * comes straight from MX Player's own theme, so it works regardless of the system
     * night-mode flag (MX has its own in-app dark/light setting).
     */
    private static boolean isDarkTheme(Context ctx) {
        try {
            TextView probe = new TextView(ctx);
            int c = probe.getCurrentTextColor();
            int lum = Math.round(0.299f * ((c >> 16) & 0xFF)
                    + 0.587f * ((c >> 8) & 0xFF)
                    + 0.114f * (c & 0xFF));
            return lum >= 128; // light text on dark theme
        } catch (Throwable t) {
            return true;
        }
    }

    private static int dp(Context ctx, float dps) {
        float density = 1f;
        try {
            density = ctx.getResources().getDisplayMetrics().density;
        } catch (Throwable ignored) {
        }
        return Math.round(dps * density);
    }

    // ------------------------------------------------------------------
    // Play Link sheet: rounded floating card above the bottom edge.
    // ------------------------------------------------------------------
    public static void show(final Context ctx) {
        if (ctx == null) return;
        final boolean dark = isDarkTheme(ctx);
        final int accent = dark ? ACCENT_DARK : ACCENT_LIGHT;
        final int cardBg = dark ? CARD_DARK : CARD_LIGHT;
        final int stroke = dark ? STROKE_DARK : STROKE_LIGHT;
        final int text = dark ? TEXT_DARK : TEXT_LIGHT;
        final int sub = dark ? SUB_DARK : SUB_LIGHT;
        final int errColor = dark ? ERROR_DARK : ERROR_LIGHT;

        // URL field first — its default text color drives theme detection.
        final EditText input = new EditText(ctx);
        input.setHint("https://example.com/video.mp4");
        input.setSingleLine();
        input.setTextColor(text);
        input.setHintTextColor(sub);

        // Outer transparent container: side margins + bottom gap float the card.
        final LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(ctx, 16), dp(ctx, 8), dp(ctx, 16), dp(ctx, 44));

        // The card itself: rounded (pill-like) corners, subtle border, soft surface.
        final LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(ctx, 20), dp(ctx, 16), dp(ctx, 20), dp(ctx, 14));
        GradientDrawable cardBgDrawable = new GradientDrawable();
        cardBgDrawable.setCornerRadius(dp(ctx, 26));
        cardBgDrawable.setColor(cardBg);
        cardBgDrawable.setStroke(dp(ctx, 1), stroke);
        card.setBackground(cardBgDrawable);
        root.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Header: accent icon + title ......... HISTORY
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView icon = new ImageView(ctx);
        icon.setImageResource(ICON_NETWORK_STREAM);
        icon.setColorFilter(accent, PorterDuff.Mode.SRC_IN);
        card.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        header.addView(icon, new LinearLayout.LayoutParams(dp(ctx, 20), dp(ctx, 20)));

        TextView title = new TextView(ctx);
        title.setText("Network Stream");
        title.setTextSize(16f);
        title.setTextColor(text);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.setMargins(dp(ctx, 10), 0, 0, 0);
        header.addView(title, titleLp);

        View spacer = new View(ctx);
        header.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        final TextView history = new TextView(ctx);
        history.setText("HISTORY");
        history.setTextSize(12f);
        history.setTextColor(accent);
        history.setAllCaps(true);
        history.setPadding(dp(ctx, 8), dp(ctx, 6), dp(ctx, 4), dp(ctx, 6));
        header.addView(history, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Divider
        View divider = new View(ctx);
        divider.setBackgroundColor(stroke);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
        divLp.setMargins(0, dp(ctx, 12), 0, 0);
        card.addView(divider, divLp);

        // URL field
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.setMargins(0, dp(ctx, 12), 0, 0);
        card.addView(input, inputLp);

        // Validation error
        final TextView error = new TextView(ctx);
        error.setText("Enter a valid http(s) URL");
        error.setTextSize(12f);
        error.setTextColor(errColor);
        error.setVisibility(View.GONE);
        LinearLayout.LayoutParams errorLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        errorLp.setMargins(0, dp(ctx, 6), 0, 0);
        card.addView(error, errorLp);

        // Buttons: ............ Cancel  Play
        LinearLayout buttons = new LinearLayout(ctx);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams buttonsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonsLp.setMargins(0, dp(ctx, 14), 0, 0);
        card.addView(buttons, buttonsLp);

        final TextView cancel = new TextView(ctx);
        cancel.setText("Cancel");
        cancel.setTextSize(14f);
        cancel.setTextColor(accent);
        cancel.setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 10), dp(ctx, 10));

        final TextView play = new TextView(ctx);
        play.setText("Play");
        play.setTextSize(14f);
        play.setGravity(Gravity.CENTER);
        play.setPadding(dp(ctx, 24), dp(ctx, 10), dp(ctx, 24), dp(ctx, 10));
        GradientDrawable playBg = new GradientDrawable();
        playBg.setCornerRadius(dp(ctx, 20));
        playBg.setColor(accent);
        play.setBackground(playBg);
        play.setTextColor(ON_ACCENT);
        setEnabledState(play, false);

        buttons.addView(cancel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        playLp.setMargins(dp(ctx, 10), 0, 0, 0);
        buttons.addView(play, playLp);

        final AlertDialog[] holderRef = new AlertDialog[1];

        history.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (holderRef[0] != null) holderRef[0].dismiss();
                openHistory(ctx);
            }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (holderRef[0] != null) holderRef[0].dismiss();
            }
        });
        play.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = input.getText().toString().trim();
                if (!isValidUrl(url)) return;
                if (holderRef[0] != null) holderRef[0].dismiss();
                play(ctx, url);
            }
        });

        // Live validation: Play enables only for a valid http(s) URL.
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String url = s == null ? "" : s.toString().trim();
                boolean empty = url.isEmpty();
                boolean ok = isValidUrl(url);
                setEnabledState(play, ok);
                error.setVisibility(!empty && !ok ? View.VISIBLE : View.GONE);
            }

            @Override
            public int length() { return 0; }

            @Override
            public char charAt(int index) { return 0; }

            @Override
            public CharSequence subSequence(int start, int end) { return ""; }

            @Override
            public String toString() { return ""; }
        });

        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        builder.setView(root);
        builder.setCancelable(true);
        final AlertDialog dlg = builder.create();
        dlg.show();
        holderRef[0] = dlg;

        Window window = dlg.getWindow();
        if (window != null) {
            // Transparent window so only the rounded card is visible, floating
            // `44dp` above the bottom edge (root's bottom padding).
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static void setEnabledState(TextView tv, boolean enabled) {
        tv.setEnabled(enabled);
        tv.setAlpha(enabled ? 1f : 0.45f);
    }

    // ------------------------------------------------------------------
    // FAB speed dial: pill items anchored above the FAB (mpvRx style)
    // ------------------------------------------------------------------
    public static void showFab(final Context ctx, final View anchor, final Uri lastPlayed) {
        if (ctx == null) return;
        if (anchor == null) {
            showFabFallback(ctx, lastPlayed);
            return;
        }

        final boolean dark = isDarkTheme(ctx);
        try {
            final PopupWindow popup = new PopupWindow();
            LinearLayout menu = new LinearLayout(ctx);
            menu.setOrientation(LinearLayout.VERTICAL);
            menu.setPadding(dp(ctx, 6), dp(ctx, 6), dp(ctx, 6), dp(ctx, 6));

            menu.addView(speedDialItem(ctx, dark, ICON_FILE, "Open File",
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            popup.dismiss();
                            openFile(ctx);
                        }
                    }));
            menu.addView(speedDialItem(ctx, dark, ICON_RECENTLY, "Recently Played",
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            popup.dismiss();
                            recentlyPlayed(ctx, lastPlayed);
                        }
                    }));
            menu.addView(speedDialItem(ctx, dark, ICON_LINK, "Open Link",
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            popup.dismiss();
                            show(ctx);
                        }
                    }));

            popup.setContentView(menu);
            popup.setWidth(ViewGroup.LayoutParams.WRAP_CONTENT);
            popup.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
            popup.setBackgroundDrawable(new ColorDrawable(0x00000000));
            popup.setFocusable(true);
            popup.setTouchable(true);
            popup.setOutsideTouchable(true);

            menu.measure(0, 0);
            int popupHeight = menu.getMeasuredHeight();
            int popupWidth = menu.getMeasuredWidth();
            // Above the FAB, right edges aligned (mpvRx speed-dial placement).
            int yOff = -(popupHeight + anchor.getHeight() + dp(ctx, 10));
            int xOff = anchor.getWidth() - popupWidth;
            popup.showAsDropDown(anchor, xOff, yOff);
        } catch (Throwable t) {
            showFabFallback(ctx, lastPlayed);
        }
    }

    private static View speedDialItem(Context ctx, boolean dark, int iconRes, String label,
                                      View.OnClickListener listener) {
        final int cardBg = dark ? CARD_DARK : CARD_LIGHT;
        final int stroke = dark ? STROKE_DARK : STROKE_LIGHT;
        final int text = dark ? TEXT_DARK : TEXT_LIGHT;

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 16), dp(ctx, 11), dp(ctx, 20), dp(ctx, 11));

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(ctx, 24));
        bg.setColor(cardBg);
        bg.setStroke(dp(ctx, 1), stroke);
        row.setBackground(bg);

        ImageView icon = new ImageView(ctx);
        icon.setImageResource(iconRes);
        icon.setColorFilter(text, PorterDuff.Mode.SRC_IN);
        row.addView(icon, new LinearLayout.LayoutParams(dp(ctx, 20), dp(ctx, 20)));

        TextView text2 = new TextView(ctx);
        text2.setText(label);
        text2.setTextSize(15f);
        text2.setTextColor(text);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textLp.setMargins(dp(ctx, 12), 0, 0, 0);
        row.addView(text2, textLp);

        row.setOnClickListener(listener);

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(0, dp(ctx, 4), 0, dp(ctx, 4));
        row.setLayoutParams(rowLp);
        return row;
    }

    /** Plain list dialog used when no anchor view is available (graceful fallback). */
    private static void showFabFallback(final Context ctx, final Uri lastPlayed) {
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        builder.setTitle("Open with");
        builder.setCancelable(true);
        builder.setItems(
                new CharSequence[]{"Open File", "Recently Played", "Open Link"},
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            openFile(ctx);
                        } else if (which == 1) {
                            recentlyPlayed(ctx, lastPlayed);
                        } else {
                            show(ctx);
                        }
                    }
                });
        builder.show();
    }

    private static void openFile(Context ctx) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("video/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (ctx instanceof android.app.Activity) {
            ((android.app.Activity) ctx).startActivityForResult(intent, OPEN_FILE_REQUEST);
        } else {
            ctx.startActivity(intent);
        }
    }

    private static void recentlyPlayed(Context ctx, Uri lastPlayed) {
        if (lastPlayed == null) {
            Toast.makeText(ctx, "No recently played video", Toast.LENGTH_SHORT).show();
            return;
        }
        // Stock FAB behavior: B6(ctx, uri, null, false, 0) == A6 with empty source string.
        ActivityScreen.A6(ctx, lastPlayed, null, null, null, false, (byte) 0, "");
    }

    /** Open-file result handler; Z=true is video_list_is_explicit (matches stock picker flow). */
    public static void playExplicit(Context ctx, Uri uri) {
        if (ctx == null || uri == null) return;
        ActivityScreen.A6(ctx, uri, null, null, null, true, (byte) 0, "");
    }

    // ------------------------------------------------------------------
    // Dialog actions
    // ------------------------------------------------------------------
    private static void play(Context ctx, String url) {
        ActivityScreen.A6(ctx, Uri.parse(url), new Uri[0], null, null, false, (byte) 0, "network_stream");
    }

    private static void openHistory(Context ctx) {
        ctx.startActivity(new Intent(ctx, NetworkStreamHistoryActivity.class));
    }

    private static boolean isValidUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        return url.startsWith("http://") || url.startsWith("https://");
    }

    // ------------------------------------------------------------------
    // Always-on chip rename (local/tiles/a.g)
    // ------------------------------------------------------------------
    public static void renameTiles(List<?> tiles) {
        if (tiles == null) return;
        for (Object entry : tiles) {
            if (!(entry instanceof TileResource)) continue;
            TileResource tile = (TileResource) entry;
            String url = tile.getUrl();
            String name = tile.getName();
            boolean isNetworkStream =
                    (url != null && url.toLowerCase(Locale.ROOT).contains("networkstream"))
                            || (name != null && name.equalsIgnoreCase("url stream"));
            if (isNetworkStream) {
                tile.setName("Network Stream");
            }
        }
    }
}
